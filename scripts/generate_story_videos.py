#!/usr/bin/env python3
"""
Studio-grade YouTube Story Video & Thumbnail Generator for English Urdu Stories for Kids.

Turns the app's bundled watercolor scene illustrations (`app/src/main/res/drawable/`),
authentic Urdu Nastaliq font (`app/src/main/res/font/mehr_nastaliq_web.ttf`), and
1,214 pre-bundled Gemini Sulafat audio clips (`app/src/main/assets/qaida_audio/`) into:
  - 1080p (or 720p) YouTube-ready `.mp4` videos with Ken Burns camera motion, smooth
    `xfade` scene transitions, large TV-readable Urdu Nastaliq captions, an interactive
    letter-by-letter "نئے الفاظ اور حروف" (Words & Urdu Letters) spelling segment, and
    a fun TV "چھوٹا سوال" (Quick Quiz) finale!
  - High-impact 1280x720 YouTube `.jpg` thumbnails for every story (and compilations).
  - Ready-to-paste YouTube titles, chapter timestamps, and descriptions.

Zero third-party Python dependencies required — uses only Python 3 stdlib + `ffmpeg`/`ffprobe`
(with libass/HarfBuzz for authentic Urdu Nastaliq shaping).

Usage examples:
    python3 scripts/generate_story_videos.py --story story_three_homes
    python3 scripts/generate_story_videos.py --category GENERAL
    python3 scripts/generate_story_videos.py --all --compilation
    python3 scripts/generate_story_videos.py --all --aerab --resolution 1080p
"""

from __future__ import annotations

import argparse
import json
import math
import os
import shutil
import struct
import subprocess
import sys
import tempfile
import wave
from dataclasses import dataclass
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_MANIFEST = ROOT / "scripts" / "story_video_manifest.json"
DEFAULT_DRAWABLES = ROOT / "app" / "src" / "main" / "res" / "drawable"
DEFAULT_AUDIO_DIR = ROOT / "app" / "src" / "main" / "assets" / "qaida_audio"
DEFAULT_FONTS_DIR = ROOT / "app" / "src" / "main" / "res" / "font"
DEFAULT_VIDEO_ASSETS = ROOT / "scripts" / "video_assets"
DEFAULT_OUTPUT_DIR = ROOT / "video_exports"

URDU_FONT_FAMILY = "Mehr Nastaliq Web"
ENGLISH_FONT_FAMILY = "DejaVu Sans"

AUDIO_SAMPLE_RATE = 48000
VIDEO_FPS = 30
XFADE_SEC = 0.55

URDU_DIGITS = str.maketrans("0123456789", "۰۱۲۳۴۵۶۷۸۹")

# Tasteful storybook transitions cycled across pages
PAGE_TRANSITIONS = [
    "fade",
    "dissolve",
    "smoothleft",
    "fade",
    "smoothright",
    "dissolve",
    "fade",
]

# Virtual ASS canvas (scales automatically to 1920x1080 or 1280x720)
PLAY_W = 1920
PLAY_H = 1080


def to_urdu_digits(value: int | str) -> str:
    return str(value).translate(URDU_DIGITS)


def hex_to_ass_bgr(hex_color: str, alpha_hex: str = "00") -> str:
    """Convert '#RRGGBB' to ASS '&HAABBGGRR' color tag."""
    clean = hex_color.strip().lstrip("#")
    if len(clean) != 6:
        clean = "0284C7"
    rr, gg, bb = clean[0:2], clean[2:4], clean[4:6]
    return f"&H{alpha_hex.upper()}{bb.upper()}{gg.upper()}{rr.upper()}"


def ass_escape(text: str) -> str:
    return (
        text.replace("\\", r"\\")
        .replace("{", r"\{")
        .replace("}", r"\}")
        .replace("\r", " ")
        .replace("\n", r"\N")
        .strip()
    )


def ass_urdu(text: str) -> str:
    """Escape Urdu text and wrap in Unicode RLE/PDF so FriBidi/libass always uses RTL base direction."""
    escaped = ass_escape(text)
    if not escaped:
        return ""
    return f"\u202B{escaped}\u202C"


def ass_time(seconds: float) -> str:
    sec = max(0.0, seconds)
    cs = int(round(sec * 100.0))
    h = cs // 360000
    cs %= 360000
    m = cs // 6000
    cs %= 6000
    s = cs // 100
    centi = cs % 100
    return f"{h}:{m:02d}:{s:02d}.{centi:02d}"


def yt_timestamp(seconds: float) -> str:
    total = max(0, int(round(seconds)))
    m, s = divmod(total, 60)
    h, m = divmod(m, 60)
    if h > 0:
        return f"{h}:{m:02d}:{s:02d}"
    return f"{m:02d}:{s:02d}"


def wrap_text(text: str, max_chars: int, max_lines: int = 2) -> list[str]:
    words = text.strip().split()
    if not words:
        return []
    if len(text.strip()) <= max_chars or max_lines <= 1:
        return [text.strip()]

    # Aim for visually balanced lines rather than one huge line + 1 orphan word
    total_len = len(text.strip())
    if max_lines == 2 and total_len <= max_chars * 2:
        target = total_len / 2.0
        best_idx = 1
        best_diff = 1e9
        cur = 0
        for idx in range(1, len(words)):
            cur += len(words[idx - 1]) + (1 if idx > 1 else 0)
            left_len = cur
            right_len = total_len - cur - 1
            if left_len <= max_chars + 6 and right_len <= max_chars + 6:
                diff = abs(left_len - target)
                if diff < best_diff:
                    best_diff = diff
                    best_idx = idx
        line1 = " ".join(words[:best_idx]).strip()
        line2 = " ".join(words[best_idx:]).strip()
        if line1 and line2:
            return [line1, line2]

    lines: list[str] = []
    current: list[str] = []
    cur_len = 0
    for w in words:
        add_len = len(w) + (1 if current else 0)
        if current and cur_len + add_len > max_chars and len(lines) < max_lines - 1:
            lines.append(" ".join(current))
            current = [w]
            cur_len = len(w)
        else:
            current.append(w)
            cur_len += add_len
    if current:
        lines.append(" ".join(current))
    return lines


def rounded_rect_ass(x: int, y: int, w: int, h: int, r: int) -> str:
    """Return an ASS vector drawing path (\p1) for a smooth rounded rectangle."""
    r = max(0, min(r, w // 2, h // 2))
    k = int(round(r * 0.55228475))
    x0, y0 = x, y
    x1, y1 = x + w, y + h
    return (
        f"m {x0 + r} {y0} "
        f"l {x1 - r} {y0} "
        f"b {x1 - r + k} {y0} {x1} {y0 + r - k} {x1} {y0 + r} "
        f"l {x1} {y1 - r} "
        f"b {x1} {y1 - r + k} {x1 - r + k} {y1} {x1 - r} {y1} "
        f"l {x0 + r} {y1} "
        f"b {x0 + r - k} {y1} {x0} {y1 - r + k} {x0} {y1 - r} "
        f"l {x0} {y0 + r} "
        f"b {x0} {y0 + r - k} {x0 + r - k} {y0} {x0 + r} {y0}"
    )


def ass_vector_event(
    start: float,
    end: float,
    layer: int,
    path: str,
    fill_bgr: str,
    fill_alpha: str = "00",
    border_size: float = 0.0,
    border_bgr: str = "000000",
    border_alpha: str = "00",
    fade_in_ms: int = 250,
    fade_out_ms: int = 250,
) -> str:
    tags = [
        r"\an7",
        r"\pos(0,0)",
        f"\\1c&H{fill_bgr}&",
        f"\\1a&H{fill_alpha}&",
        f"\\bord{border_size:.1f}",
        r"\shad0",
    ]
    if border_size > 0:
        tags.append(f"\\3c&H{border_bgr}&")
        tags.append(f"\\3a&H{border_alpha}&")
    if fade_in_ms > 0 or fade_out_ms > 0:
        tags.append(f"\\fad({fade_in_ms},{fade_out_ms})")
    tags.append(r"\p1")
    return (
        f"Dialogue: {layer},{ass_time(start)},{ass_time(end)},Shape,,0,0,0,,"
        f"{{{''.join(tags)}}}{path}{{\\p0}}"
    )


def hex_to_bgr6(hex_color: str) -> str:
    clean = hex_color.strip().lstrip("#")
    if len(clean) != 6:
        clean = "0284C7"
    return f"{clean[4:6]}{clean[2:4]}{clean[0:2]}".upper()


# ---------------------------------------------------------------------------
# Pure-Python Royalty-Free Audio Synthesis & Assembly (48 kHz Stereo PCM)
# ---------------------------------------------------------------------------

def decode_audio_to_stereo_pcm(path: Path, sample_rate: int = AUDIO_SAMPLE_RATE) -> bytes:
    """Decode any audio file (.m4a/.wav/.mp3) into 16-bit signed LE stereo PCM."""
    cmd = [
        "ffmpeg", "-v", "error",
        "-i", str(path),
        "-ac", "2",
        "-ar", str(sample_rate),
        "-f", "s16le",
        "-acodec", "pcm_s16le",
        "pipe:1",
    ]
    res = subprocess.run(cmd, capture_output=True, check=True)
    pcm = res.stdout
    return pcm[: len(pcm) - (len(pcm) % 4)]


def pcm_duration_sec(pcm: bytes, sample_rate: int = AUDIO_SAMPLE_RATE) -> float:
    return (len(pcm) // 4) / float(sample_rate)


def silence_pcm(duration_sec: float, sample_rate: int = AUDIO_SAMPLE_RATE) -> bytes:
    frames = max(0, int(round(duration_sec * sample_rate)))
    return b"\x00" * (frames * 4)


def synth_notes_pcm(
    notes: list[tuple[float, float, float]],
    volume: float = 0.14,
    sample_rate: int = AUDIO_SAMPLE_RATE,
) -> bytes:
    """
    Synthesize gentle marimba/music-box chime notes into 48 kHz stereo PCM.
    Each note is (start_sec, duration_sec, freq_hz). 100% royalty-free!
    """
    if not notes:
        return b""
    total_sec = max(s + d for s, d, _ in notes) + 0.08
    total_frames = int(round(total_sec * sample_rate))
    buf = [0.0] * total_frames

    for start_s, dur_s, freq in notes:
        s_idx = int(round(start_s * sample_rate))
        count = int(round(dur_s * sample_rate))
        for i in range(count):
            idx = s_idx + i
            if idx >= total_frames:
                break
            t = i / float(sample_rate)
            prog = i / float(max(1, count))
            attack = min(1.0, prog / 0.04)
            decay = math.exp(-5.0 * prog)
            # Warm harp/music-box overtones
            wave_val = (
                1.00 * math.sin(2.0 * math.pi * freq * t)
                + 0.28 * math.sin(4.0 * math.pi * freq * t) * math.exp(-3.0 * prog)
                + 0.10 * math.sin(6.0 * math.pi * freq * t) * math.exp(-6.0 * prog)
            )
            buf[idx] += wave_val * attack * decay * volume

    out = bytearray(total_frames * 4)
    pack = struct.pack_into
    for i, val in enumerate(buf):
        sample = max(-32767, min(32767, int(round(val * 32767.0))))
        pack("<hh", out, i * 4, sample, sample)
    return bytes(out)


def mix_pcm(base: bytes, overlay: bytes, offset_sec: float = 0.0) -> bytes:
    """Mix overlay PCM into base PCM at offset_sec without clipping."""
    offset_frames = max(0, int(round(offset_sec * AUDIO_SAMPLE_RATE)))
    base_frames = len(base) // 4
    over_frames = len(overlay) // 4
    out_frames = max(base_frames, offset_frames + over_frames)

    out = bytearray(out_frames * 4)
    out[: len(base)] = base

    unpack = struct.unpack_from
    pack = struct.pack_into
    for i in range(over_frames):
        dst = (offset_frames + i) * 4
        bl, br = unpack("<hh", out, dst)
        ol, or_ = unpack("<hh", overlay, i * 4)
        nl = max(-32767, min(32767, bl + ol))
        nr = max(-32767, min(32767, br + or_))
        pack("<hh", out, dst, nl, nr)
    return bytes(out)


def chime_opening() -> bytes:
    # Warm dreamy storybook arpeggio: C5 -> E5 -> G5 -> B5 -> C6
    return synth_notes_pcm([
        (0.00, 0.45, 523.25),
        (0.14, 0.45, 659.25),
        (0.28, 0.48, 783.99),
        (0.42, 0.55, 987.77),
        (0.56, 0.85, 1046.50),
    ], volume=0.11)


def chime_page_turn() -> bytes:
    # Delicate soft bell transition
    return synth_notes_pcm([
        (0.00, 0.28, 659.25),
        (0.09, 0.36, 783.99),
    ], volume=0.07)


def chime_letter_pop(step_index: int) -> bytes:
    scale = [523.25, 587.33, 659.25, 783.99, 880.00, 1046.50]
    freq = scale[step_index % len(scale)]
    return synth_notes_pcm([(0.0, 0.22, freq)], volume=0.09)


def chime_tick() -> bytes:
    return synth_notes_pcm([(0.0, 0.16, 740.0)], volume=0.07)


def chime_celebration() -> bytes:
    return synth_notes_pcm([
        (0.00, 0.35, 523.25),
        (0.10, 0.35, 659.25),
        (0.20, 0.40, 783.99),
        (0.32, 0.75, 1046.50),
        (0.32, 0.75, 659.25),
    ], volume=0.12)


def write_wav(path: Path, pcm: bytes, sample_rate: int = AUDIO_SAMPLE_RATE) -> None:
    with wave.open(str(path), "wb") as wf:
        wf.setnchannels(2)
        wf.setsampwidth(2)
        wf.setframerate(sample_rate)
        wf.writeframes(pcm)


# ---------------------------------------------------------------------------
# Story Timeline Builder
# ---------------------------------------------------------------------------

@dataclass
class VisualSegment:
    kind: str               # "title", "page", "moral", "vocab_word", "quiz"
    image_path: Path
    start_sec: float        # Exact start on final timeline
    duration_sec: float     # Nominal slot duration on timeline
    motion_index: int       # Determines Ken Burns pan/zoom preset
    blurred: bool = False   # Soft darkened watercolor backdrop for vocab/quiz
    transition: str = "fade"


class AssBuilder:
    def __init__(self, accent_hex: str):
        self.accent_hex = accent_hex
        self.accent_bgr = hex_to_bgr6(accent_hex)
        self.events: list[str] = []

    def add(self, line: str) -> None:
        self.events.append(line)

    def build(self) -> str:
        header = f"""[Script Info]
ScriptType: v4.00+
PlayResX: {PLAY_W}
PlayResY: {PLAY_H}
ScaledBorderAndShadow: yes
WrapStyle: 2

[V4+ Styles]
Format: Name, Fontname, Fontsize, PrimaryColour, SecondaryColour, OutlineColour, BackColour, Bold, Italic, Underline, StrikeOut, ScaleX, ScaleY, Spacing, Angle, BorderStyle, Outline, Shadow, Alignment, MarginL, MarginR, MarginV, Encoding
Style: Shape,{ENGLISH_FONT_FAMILY},20,&H00FFFFFF,&H00FFFFFF,&H00000000,&H00000000,0,0,0,0,100,100,0,0,1,0,0,7,0,0,0,1
Style: UrduTitle,{URDU_FONT_FAMILY},168,&H00FFFFFF,&H00FFFFFF,&H00121826,&H90000000,0,0,0,0,100,100,0,0,1,5.0,3.5,5,80,80,40,1
Style: UrduSubtitle,{URDU_FONT_FAMILY},80,&H00B5E8FF,&H00FFFFFF,&H00121826,&H80000000,0,0,0,0,100,100,0,0,1,3.0,2,5,80,80,40,1
Style: UrduCaption,{URDU_FONT_FAMILY},96,&H00FAF6EE,&H00FFFFFF,&H00101622,&H80000000,0,0,0,0,100,100,0,0,1,3.0,2,5,90,90,30,1
Style: UrduCaptionSmall,{URDU_FONT_FAMILY},80,&H00E8DFCF,&H00FFFFFF,&H00101622,&H80000000,0,0,0,0,100,100,0,0,1,2.5,1.5,5,90,90,30,1
Style: UrduBadge,{URDU_FONT_FAMILY},66,&H00FFFFFF,&H00FFFFFF,&H00101622,&H80000000,0,0,0,0,100,100,0,0,1,2.2,1.5,5,40,40,20,1
Style: UrduWordBig,{URDU_FONT_FAMILY},192,&H00FFFFFF,&H00FFFFFF,&H00121826,&H90000000,0,0,0,0,100,100,0,0,1,4.5,3,5,60,60,20,1
Style: UrduLetter,{URDU_FONT_FAMILY},168,&H00FFFFFF,&H00FFFFFF,&H00121826,&H70000000,0,0,0,0,100,100,0,0,1,3.5,2.5,5,20,20,10,1
Style: UrduLetterName,{URDU_FONT_FAMILY},78,&H006CE0FF,&H00FFFFFF,&H00121826,&H70000000,0,0,0,0,100,100,0,0,1,2.5,1.5,5,20,20,10,1
Style: UrduQuizOpt,{URDU_FONT_FAMILY},84,&H00FFFFFF,&H00FFFFFF,&H00101622,&H70000000,0,0,0,0,100,100,0,0,1,2.5,1.5,5,60,60,10,1
Style: EnglishTitle,{ENGLISH_FONT_FAMILY},60,&H00FFFFFF,&H00FFFFFF,&H00121826,&H90000000,1,0,0,0,100,100,0,0,1,3.5,2.5,5,80,80,30,1
Style: EnglishCaption,{ENGLISH_FONT_FAMILY},36,&H00F2ECE0,&H00FFFFFF,&H00101622,&H80000000,1,0,0,0,100,100,0,0,1,2.2,1.5,5,90,90,20,1
Style: EnglishBadge,{ENGLISH_FONT_FAMILY},28,&H00FFFFFF,&H00FFFFFF,&H00101622,&H80000000,1,0,0,0,100,100,0,0,1,1.5,1,5,30,30,10,1

[Events]
Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
"""
        return header + "\n".join(self.events) + "\n"


def build_story_timeline(
    story: dict,
    praise_audio: dict,
    drawables_dir: Path,
    audio_dir: Path,
    lang: str = "ur",
    include_vocab: bool = True,
    include_quiz: bool = True,
    show_aerab: bool = False,
) -> tuple[
    list[VisualSegment],
    bytes,
    str,
    list[tuple[float, str]],
    list[tuple[float, float]],
    list[tuple[float, float]],
]:
    """
    Build exact visual segments, full 48kHz stereo PCM audio track, ASS overlay script,
    and YouTube chapter markers for one story.
    """
    show_ur = lang in ("ur", "both")
    show_en = lang in ("en", "both")
    accent_hex = story.get("accentHex", "#0284C7")
    accent_bgr = hex_to_bgr6(accent_hex)
    gold_bgr = "36C7FA"       # Warm storybook gold (#FAC736 in BGR)
    amber_bgr = "0B9EF5"      # Rich amber (#F59E0B in BGR)
    green_bgr = "69B910"      # Fresh emerald (#10B969 in BGR)
    dark_card_bgr = "1D1714"  # Warm deep espresso-navy glass
    cream_bgr = "EEFAFC"

    ass = AssBuilder(accent_hex)
    segments: list[VisualSegment] = []
    audio_chunks: list[bytes] = []
    chapters: list[tuple[float, str]] = []
    voice_windows: list[tuple[float, float]] = []
    cheer_windows: list[tuple[float, float]] = []
    cursor = 0.0

    def load_clip(audio_hash: str) -> bytes:
        if not audio_hash:
            return b""
        p = audio_dir / f"{audio_hash}.m4a"
        if not p.is_file():
            return b""
        return decode_audio_to_stereo_pcm(p)

    def pick_urdu(obj: dict, plain_key: str, aerab_key: str) -> str:
        if show_aerab and obj.get(aerab_key):
            return str(obj[aerab_key]).strip()
        return str(obj.get(plain_key, "")).strip()

    # -----------------------------------------------------------------------
    # 1. CINEMATIC OPENING TITLE CARD
    # -----------------------------------------------------------------------
    chapters.append((0.0, "کہانی کا آغاز" if lang == "ur" else "Story Intro"))
    title_start = cursor
    title_pcm = silence_pcm(0.65)
    title_pcm = mix_pcm(title_pcm, chime_opening(), 0.08)

    if show_en:
        en_clip = load_clip(story.get("titleAudioEn", ""))
        if en_clip:
            vs_t = title_start + pcm_duration_sec(title_pcm)
            title_pcm += en_clip
            voice_windows.append((vs_t, title_start + pcm_duration_sec(title_pcm)))
            title_pcm += silence_pcm(0.30)
    if show_ur:
        ur_clip = load_clip(story.get("titleAudioUr", ""))
        if ur_clip:
            vs_t = title_start + pcm_duration_sec(title_pcm)
            title_pcm += ur_clip
            voice_windows.append((vs_t, title_start + pcm_duration_sec(title_pcm)))
    title_pcm += silence_pcm(0.90)
    title_dur = max(3.6, pcm_duration_sec(title_pcm))
    if pcm_duration_sec(title_pcm) < title_dur:
        title_pcm += silence_pcm(title_dur - pcm_duration_sec(title_pcm))

    cover_path = drawables_dir / story["coverImage"]
    segments.append(
        VisualSegment(
            kind="title",
            image_path=cover_path,
            start_sec=title_start,
            duration_sec=title_dur,
            motion_index=0,
            blurred=False,
            transition="fade",
        )
    )

    t0 = title_start + 0.15
    t1 = title_start + title_dur - 0.15

    # Soft golden storybook frame border
    ass.add(
        ass_vector_event(
            t0, t1, layer=1,
            path=rounded_rect_ass(44, 44, PLAY_W - 88, PLAY_H - 88, 36),
            fill_bgr="000000", fill_alpha="FF",
            border_size=3.0, border_bgr=gold_bgr, border_alpha="55",
            fade_in_ms=400, fade_out_ms=350,
        )
    )

    # Lower-third storybook glass title card (keeps watercolor character faces visible above!)
    card_w, card_h = 1540, 440 if lang == "both" else 370
    card_x = (PLAY_W - card_w) // 2
    card_y = PLAY_H - card_h - 62
    ass.add(
        ass_vector_event(
            t0, t1, layer=2,
            path=rounded_rect_ass(card_x, card_y, card_w, card_h, 42),
            fill_bgr=dark_card_bgr, fill_alpha="26",
            border_size=3.5, border_bgr=gold_bgr, border_alpha="28",
            fade_in_ms=450, fade_out_ms=350,
        )
    )

    # Top category pill badge
    pill_w, pill_h = 620, 86
    pill_x = (PLAY_W - pill_w) // 2
    pill_y = card_y - 46
    ass.add(
        ass_vector_event(
            t0, t1, layer=3,
            path=rounded_rect_ass(pill_x, pill_y, pill_w, pill_h, 43),
            fill_bgr=accent_bgr, fill_alpha="0A",
            border_size=2.5, border_bgr=gold_bgr, border_alpha="20",
            fade_in_ms=450, fade_out_ms=350,
        )
    )
    story_num_ur = to_urdu_digits(story["index"])
    if lang == "ur":
        badge_txt = f"کہانی {story_num_ur}  •  {story['categoryUrdu']}"
        ass.add(
            f"Dialogue: 4,{ass_time(t0)},{ass_time(t1)},UrduBadge,,0,0,0,,"
            f"{{\\an5\\pos({PLAY_W // 2},{pill_y + pill_h // 2 - 6})\\fs68\\fad(450,350)}}{ass_urdu(badge_txt)}"
        )
    elif lang == "en":
        badge_txt = f"Story {story['index']}  •  {story['categoryEnglish']}"
        ass.add(
            f"Dialogue: 4,{ass_time(t0)},{ass_time(t1)},EnglishBadge,,0,0,0,,"
            f"{{\\an5\\pos({PLAY_W // 2},{pill_y + pill_h // 2})\\fad(450,350)}}{ass_escape(badge_txt)}"
        )
    else:
        badge_txt = f"{story['categoryUrdu']}  •  Story {story['index']}"
        ass.add(
            f"Dialogue: 4,{ass_time(t0)},{ass_time(t1)},UrduBadge,,0,0,0,,"
            f"{{\\an5\\pos({PLAY_W // 2},{pill_y + pill_h // 2 - 6})\\fs64\\fad(450,350)}}{ass_urdu(badge_txt)}"
        )

    title_ur = pick_urdu(story, "titleUrdu", "titleUrduAerab")
    sub_ur = story.get("subtitleUrdu", "")
    title_en = story.get("titleEnglish", "")
    sub_en = story.get("subtitleEnglish", "")

    if lang == "ur":
        ass.add(
            f"Dialogue: 5,{ass_time(t0)},{ass_time(t1)},UrduTitle,,0,0,0,,"
            f"{{\\an5\\pos({PLAY_W // 2},{card_y + 165})\\fs168\\fad(500,350)}}{ass_urdu(title_ur)}"
        )
        if sub_ur:
            ass.add(
                f"Dialogue: 5,{ass_time(t0)},{ass_time(t1)},UrduSubtitle,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{card_y + 298})\\fs76\\fad(650,350)}}{ass_urdu(sub_ur)}"
            )
    elif lang == "en":
        ass.add(
            f"Dialogue: 5,{ass_time(t0)},{ass_time(t1)},EnglishTitle,,0,0,0,,"
            f"{{\\an5\\pos({PLAY_W // 2},{card_y + 160})\\fs76\\fad(500,350)}}{ass_escape(title_en)}"
        )
        if sub_en:
            ass.add(
                f"Dialogue: 5,{ass_time(t0)},{ass_time(t1)},EnglishCaption,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{card_y + 275})\\1c&H{gold_bgr}&\\fad(650,350)}}{ass_escape(sub_en)}"
            )
    else:
        ass.add(
            f"Dialogue: 5,{ass_time(t0)},{ass_time(t1)},UrduTitle,,0,0,0,,"
            f"{{\\an5\\pos({PLAY_W // 2},{card_y + 150})\\fs150\\fad(500,350)}}{ass_urdu(title_ur)}"
        )
        ass.add(
            f"Dialogue: 5,{ass_time(t0)},{ass_time(t1)},EnglishTitle,,0,0,0,,"
            f"{{\\an5\\pos({PLAY_W // 2},{card_y + 286})\\fs52\\1c&H{gold_bgr}&\\fad(600,350)}}{ass_escape(title_en)}"
        )
        if sub_ur:
            ass.add(
                f"Dialogue: 5,{ass_time(t0)},{ass_time(t1)},UrduSubtitle,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{card_y + 372})\\fs66\\fad(700,350)}}{ass_urdu(sub_ur)}"
            )

    audio_chunks.append(title_pcm)
    cursor += title_dur

    # -----------------------------------------------------------------------
    # 2. ILLUSTRATED STORY PAGES (Read-Along with Smooth Ken Burns & Captions)
    # -----------------------------------------------------------------------
    lines = story.get("lines", [])
    total_pages = len(lines)
    chapters.append((cursor, "کہانی" if lang == "ur" else "Story"))

    for idx, line in enumerate(lines):
        seg_start = cursor
        lead_in = 0.48
        seg_pcm = silence_pcm(lead_in)
        if idx > 0:
            seg_pcm = mix_pcm(seg_pcm, chime_page_turn(), 0.05)

        en_active_start = seg_start + lead_in
        en_active_end = en_active_start
        ur_active_start = seg_start + lead_in
        ur_active_end = ur_active_start

        if show_en:
            en_clip = load_clip(line.get("audioEn", ""))
            en_dur = pcm_duration_sec(en_clip)
            if en_dur > 0:
                voice_windows.append((en_active_start, en_active_start + en_dur))
            seg_pcm += en_clip
            en_active_end = en_active_start + en_dur
            if show_ur:
                seg_pcm += silence_pcm(0.32)
                ur_active_start = en_active_end + 0.32

        if show_ur:
            ur_clip = load_clip(line.get("audioUr", ""))
            ur_dur = pcm_duration_sec(ur_clip)
            if ur_dur > 0:
                voice_windows.append((ur_active_start, ur_active_start + ur_dur))
            seg_pcm += ur_clip
            ur_active_end = ur_active_start + ur_dur

        seg_pcm += silence_pcm(0.62)
        seg_dur = max(3.0, pcm_duration_sec(seg_pcm))
        if pcm_duration_sec(seg_pcm) < seg_dur:
            seg_pcm += silence_pcm(seg_dur - pcm_duration_sec(seg_pcm))

        scene_path = drawables_dir / line["sceneImage"]
        segments.append(
            VisualSegment(
                kind="page",
                image_path=scene_path,
                start_sec=seg_start,
                duration_sec=seg_dur,
                motion_index=idx + 1,
                blurred=False,
                transition=PAGE_TRANSITIONS[idx % len(PAGE_TRANSITIONS)],
            )
        )

        p0 = seg_start + 0.20
        p1 = seg_start + seg_dur - 0.12

        # Top-right sleek page counter badge
        badge_w, badge_h = 290, 78
        badge_x = PLAY_W - badge_w - 52
        badge_y = 42
        ass.add(
            ass_vector_event(
                p0, p1, layer=2,
                path=rounded_rect_ass(badge_x, badge_y, badge_w, badge_h, 39),
                fill_bgr=dark_card_bgr, fill_alpha="32",
                border_size=2.5, border_bgr=gold_bgr, border_alpha="38",
                fade_in_ms=260, fade_out_ms=220,
            )
        )
        if lang == "en":
            page_lbl = f"Page {idx + 1} / {total_pages}"
            ass.add(
                f"Dialogue: 3,{ass_time(p0)},{ass_time(p1)},EnglishBadge,,0,0,0,,"
                f"{{\\an5\\pos({badge_x + badge_w // 2},{badge_y + badge_h // 2})\\fad(260,220)}}{ass_escape(page_lbl)}"
            )
        else:
            page_lbl = f"صفحہ {to_urdu_digits(idx + 1)} از {to_urdu_digits(total_pages)}"
            ass.add(
                f"Dialogue: 3,{ass_time(p0)},{ass_time(p1)},UrduBadge,,0,0,0,,"
                f"{{\\an5\\pos({badge_x + badge_w // 2},{badge_y + badge_h // 2 - 6})\\fs64\\fad(260,220)}}{ass_urdu(page_lbl)}"
            )

        # Warm storybook lower-third caption panel
        ur_text = pick_urdu(line, "urdu", "urduAerab")
        en_text = line.get("english", "").strip()

        if lang == "ur":
            ur_lines = wrap_text(ur_text, max_chars=54, max_lines=2)
            box_h = 276 if len(ur_lines) >= 2 else 190
            box_w = PLAY_W - 120
            box_x = 60
            box_y = PLAY_H - box_h - 36
            ass.add(
                ass_vector_event(
                    p0, p1, layer=2,
                    path=rounded_rect_ass(box_x, box_y, box_w, box_h, 34),
                    fill_bgr=dark_card_bgr, fill_alpha="22",
                    border_size=2.8, border_bgr=gold_bgr, border_alpha="34",
                    fade_in_ms=280, fade_out_ms=220,
                )
            )
            # Accent top strip inside caption card
            ass.add(
                ass_vector_event(
                    p0, p1, layer=3,
                    path=rounded_rect_ass(box_x + 48, box_y + 10, box_w - 96, 6, 3),
                    fill_bgr=accent_bgr, fill_alpha="10",
                    fade_in_ms=280, fade_out_ms=220,
                )
            )
            if len(ur_lines) == 1:
                ass.add(
                    f"Dialogue: 4,{ass_time(p0)},{ass_time(p1)},UrduCaption,,0,0,0,,"
                    f"{{\\an5\\pos({PLAY_W // 2},{box_y + box_h // 2 - 6})\\fs102\\fad(280,220)}}"
                    f"{ass_urdu(ur_lines[0])}"
                )
            else:
                ass.add(
                    f"Dialogue: 4,{ass_time(p0)},{ass_time(p1)},UrduCaption,,0,0,0,,"
                    f"{{\\an5\\pos({PLAY_W // 2},{box_y + 92})\\fs92\\fad(280,220)}}"
                    f"{ass_urdu(ur_lines[0])}"
                )
                ass.add(
                    f"Dialogue: 4,{ass_time(p0)},{ass_time(p1)},UrduCaption,,0,0,0,,"
                    f"{{\\an5\\pos({PLAY_W // 2},{box_y + 198})\\fs92\\fad(280,220)}}"
                    f"{ass_urdu(ur_lines[1])}"
                )
        elif lang == "en":
            en_lines = wrap_text(en_text, max_chars=74, max_lines=2)
            box_h = 195 if len(en_lines) >= 2 else 140
            box_w = PLAY_W - 140
            box_x = 70
            box_y = PLAY_H - box_h - 42
            ass.add(
                ass_vector_event(
                    p0, p1, layer=2,
                    path=rounded_rect_ass(box_x, box_y, box_w, box_h, 30),
                    fill_bgr=dark_card_bgr, fill_alpha="28",
                    border_size=2.5, border_bgr=gold_bgr, border_alpha="38",
                    fade_in_ms=280, fade_out_ms=220,
                )
            )
            joined_en = r"\N".join(ass_escape(l) for l in en_lines)
            ass.add(
                f"Dialogue: 4,{ass_time(p0)},{ass_time(p1)},EnglishCaption,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{box_y + box_h // 2})\\fs42\\fad(280,220)}}{joined_en}"
            )
        else:
            # Bilingual mode: English on top half, Urdu Nastaliq below, highlighting active speaker
            ur_lines = wrap_text(ur_text, max_chars=56, max_lines=2)
            en_lines = wrap_text(en_text, max_chars=82, max_lines=2)
            box_h = 335 if len(ur_lines) >= 2 else 265
            box_w = PLAY_W - 120
            box_x = 60
            box_y = PLAY_H - box_h - 32
            ass.add(
                ass_vector_event(
                    p0, p1, layer=2,
                    path=rounded_rect_ass(box_x, box_y, box_w, box_h, 32),
                    fill_bgr=dark_card_bgr, fill_alpha="24",
                    border_size=2.5, border_bgr=gold_bgr, border_alpha="38",
                    fade_in_ms=280, fade_out_ms=220,
                )
            )
            joined_en = r"\N".join(ass_escape(l) for l in en_lines)
            en_y = box_y + 56
            ass.add(
                f"Dialogue: 4,{ass_time(p0)},{ass_time(min(en_active_end + 0.15, p1))},EnglishCaption,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{en_y})\\fs34\\1c&H{gold_bgr}&\\fad(250,150)}}{joined_en}"
            )
            if en_active_end + 0.15 < p1:
                ass.add(
                    f"Dialogue: 4,{ass_time(en_active_end + 0.15)},{ass_time(p1)},EnglishCaption,,0,0,0,,"
                    f"{{\\an5\\pos({PLAY_W // 2},{en_y})\\fs34\\1c&HCFC7B8&\\fad(120,220)}}{joined_en}"
                )
            ur_y1 = box_y + (164 if len(ur_lines) >= 2 else 184)
            for li, uline in enumerate(ur_lines):
                yy = ur_y1 + li * 98
                ass.add(
                    f"Dialogue: 4,{ass_time(p0)},{ass_time(p1)},UrduCaption,,0,0,0,,"
                    f"{{\\an5\\pos({PLAY_W // 2},{yy})\\fs84\\fad(260,220)}}{ass_urdu(uline)}"
                )

        audio_chunks.append(seg_pcm)
        cursor += seg_dur

    # -----------------------------------------------------------------------
    # 3. GOLDEN MORAL / LESSON FINALE CARD
    # -----------------------------------------------------------------------
    moral = story.get("moral") or {}
    chapters.append((cursor, "کہانی کا سبق" if lang == "ur" else "Story Lesson"))
    moral_start = cursor
    moral_pcm = silence_pcm(0.55)
    moral_pcm = mix_pcm(moral_pcm, chime_opening(), 0.06)

    if show_en:
        m_en = load_clip(moral.get("audioEn", ""))
        if m_en:
            ms_t = moral_start + pcm_duration_sec(moral_pcm)
            moral_pcm += m_en
            voice_windows.append((ms_t, moral_start + pcm_duration_sec(moral_pcm)))
            moral_pcm += silence_pcm(0.30)
    if show_ur:
        m_ur = load_clip(moral.get("audioUr", ""))
        if m_ur:
            ms_t = moral_start + pcm_duration_sec(moral_pcm)
            moral_pcm += m_ur
            voice_windows.append((ms_t, moral_start + pcm_duration_sec(moral_pcm)))
    moral_voice_end = moral_start + pcm_duration_sec(moral_pcm)
    moral_pcm += silence_pcm(0.95)
    moral_dur = max(4.2, pcm_duration_sec(moral_pcm))
    if pcm_duration_sec(moral_pcm) < moral_dur:
        moral_pcm += silence_pcm(moral_dur - pcm_duration_sec(moral_pcm))
    cheer_windows.append((moral_voice_end, moral_start + moral_dur))

    moral_scene_path = drawables_dir / moral.get("sceneImage", story["coverImage"])
    segments.append(
        VisualSegment(
            kind="moral",
            image_path=moral_scene_path,
            start_sec=moral_start,
            duration_sec=moral_dur,
            motion_index=total_pages + 2,
            blurred=False,
            transition="dissolve",
        )
    )

    m0 = moral_start + 0.22
    m1 = moral_start + moral_dur - 0.14
    ass.add(
        ass_vector_event(
            m0, m1, layer=1,
            path=rounded_rect_ass(44, 44, PLAY_W - 88, PLAY_H - 88, 36),
            fill_bgr="000000", fill_alpha="FF",
            border_size=4.0, border_bgr=gold_bgr, border_alpha="35",
            fade_in_ms=350, fade_out_ms=300,
        )
    )
    m_ur_lines = wrap_text(pick_urdu(moral, "urdu", "urduAerab"), max_chars=46, max_lines=2)
    m_card_w, m_card_h = 1560, (360 if lang == "ur" else 420)
    m_card_x = (PLAY_W - m_card_w) // 2
    m_card_y = PLAY_H - m_card_h - 64
    ass.add(
        ass_vector_event(
            m0, m1, layer=2,
            path=rounded_rect_ass(m_card_x, m_card_y, m_card_w, m_card_h, 38),
            fill_bgr=dark_card_bgr, fill_alpha="22",
            border_size=4.0, border_bgr=gold_bgr, border_alpha="18",
            fade_in_ms=380, fade_out_ms=300,
        )
    )
    mpill_w, mpill_h = 480, 88
    mpill_x = (PLAY_W - mpill_w) // 2
    mpill_y = m_card_y - 46
    ass.add(
        ass_vector_event(
            m0, m1, layer=3,
            path=rounded_rect_ass(mpill_x, mpill_y, mpill_w, mpill_h, 44),
            fill_bgr=amber_bgr, fill_alpha="08",
            border_size=2.5, border_bgr=cream_bgr, border_alpha="25",
            fade_in_ms=380, fade_out_ms=300,
        )
    )
    if lang == "en":
        ass.add(
            f"Dialogue: 4,{ass_time(m0)},{ass_time(m1)},EnglishBadge,,0,0,0,,"
            f"{{\\an5\\pos({PLAY_W // 2},{mpill_y + mpill_h // 2})\\fs34\\fad(380,300)}}Story Lesson"
        )
        m_en_lines = wrap_text(moral.get("english", ""), max_chars=58, max_lines=2)
        joined_m_en = r"\N".join(ass_escape(l) for l in m_en_lines)
        ass.add(
            f"Dialogue: 5,{ass_time(m0)},{ass_time(m1)},EnglishTitle,,0,0,0,,"
            f"{{\\an5\\pos({PLAY_W // 2},{m_card_y + 205})\\fs48\\fad(420,300)}}"
            f"{joined_m_en}"
        )
    else:
        ass.add(
            f"Dialogue: 4,{ass_time(m0)},{ass_time(m1)},UrduBadge,,0,0,0,,"
            f"{{\\an5\\pos({PLAY_W // 2},{mpill_y + mpill_h // 2 - 6})\\fs76\\fad(380,300)}}{ass_urdu('کہانی کا سبق')}"
        )
        if len(m_ur_lines) == 1:
            ass.add(
                f"Dialogue: 5,{ass_time(m0)},{ass_time(m1)},UrduCaption,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{m_card_y + 195})\\fs108\\1c&H{cream_bgr}&\\fad(420,300)}}"
                f"{ass_urdu(m_ur_lines[0])}"
            )
        else:
            ass.add(
                f"Dialogue: 5,{ass_time(m0)},{ass_time(m1)},UrduCaption,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{m_card_y + 138})\\fs94\\1c&H{cream_bgr}&\\fad(420,300)}}"
                f"{ass_urdu(m_ur_lines[0])}"
            )
            ass.add(
                f"Dialogue: 5,{ass_time(m0)},{ass_time(m1)},UrduCaption,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{m_card_y + 250})\\fs94\\1c&H{cream_bgr}&\\fad(420,300)}}"
                f"{ass_urdu(m_ur_lines[1])}"
            )
        if show_en and moral.get("english"):
            ass.add(
                f"Dialogue: 5,{ass_time(m0)},{ass_time(m1)},EnglishCaption,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{m_card_y + 345})\\fs32\\1c&H{gold_bgr}&\\fad(480,300)}}"
                f"{ass_escape(moral['english'])}"
            )

    audio_chunks.append(moral_pcm)
    cursor += moral_dur

    # -----------------------------------------------------------------------
    # 4. INTERACTIVE "نئے الفاظ اور حروف سیکھیں" (WORDS & URDU LETTERS SPELLING!)
    # -----------------------------------------------------------------------
    vocab_list = story.get("vocabulary", [])
    if include_vocab and vocab_list and show_ur:
        chapters.append((cursor, "نئے الفاظ اور اُردو حروف" if lang == "ur" else "New Words & Urdu Letters"))
        total_vocab = len(vocab_list)

        for v_idx, vocab in enumerate(vocab_list):
            v_start = cursor
            v_pcm = silence_pcm(0.45)
            v_pcm = mix_pcm(v_pcm, chime_page_turn(), 0.05)

            # Step A: Speak full Urdu word
            word_clip = load_clip(vocab.get("audioUr", ""))
            word_speak_start = v_start + pcm_duration_sec(v_pcm)
            v_pcm += word_clip
            word_speak_end = v_start + pcm_duration_sec(v_pcm)
            if word_speak_end > word_speak_start:
                voice_windows.append((word_speak_start, word_speak_end))
            v_pcm += silence_pcm(0.45)

            # Step B: Speak each Urdu letter one-by-one (Right-to-Left!)
            letters = vocab.get("urduLetters", [])
            letter_timings: list[tuple[float, float, dict]] = []
            for l_idx, letter_obj in enumerate(letters):
                l_clip = load_clip(letter_obj.get("audioUr", ""))
                l_dur = max(0.55, pcm_duration_sec(l_clip))
                l_start = v_start + pcm_duration_sec(v_pcm)
                chunk = silence_pcm(0.08) + l_clip
                if pcm_duration_sec(l_clip) > 0:
                    voice_windows.append((l_start + 0.08, l_start + 0.08 + pcm_duration_sec(l_clip)))
                if pcm_duration_sec(chunk) < l_dur:
                    chunk += silence_pcm(l_dur - pcm_duration_sec(chunk))
                chunk = mix_pcm(chunk, chime_letter_pop(l_idx), 0.0)
                v_pcm += chunk
                l_end = v_start + pcm_duration_sec(v_pcm)
                letter_timings.append((l_start, l_end, letter_obj))
                v_pcm += silence_pcm(0.24)

            # Step C: Blend back into full word + example sentence!
            blend_start = v_start + pcm_duration_sec(v_pcm)
            v_pcm = mix_pcm(v_pcm, chime_celebration(), pcm_duration_sec(v_pcm))
            v_pcm += silence_pcm(0.28)
            cheer_windows.append((blend_start, blend_start + 0.95))
            if word_clip:
                ws2 = v_start + pcm_duration_sec(v_pcm)
                v_pcm += word_clip
                voice_windows.append((ws2, v_start + pcm_duration_sec(v_pcm)))
                v_pcm += silence_pcm(0.32)
            ex_clip = load_clip(vocab.get("exampleAudioUr", ""))
            if ex_clip:
                es = v_start + pcm_duration_sec(v_pcm)
                v_pcm += ex_clip
                voice_windows.append((es, v_start + pcm_duration_sec(v_pcm)))
            v_pcm += silence_pcm(0.75)

            v_dur = max(4.5, pcm_duration_sec(v_pcm))
            segments.append(
                VisualSegment(
                    kind="vocab_word",
                    image_path=cover_path,
                    start_sec=v_start,
                    duration_sec=v_dur,
                    motion_index=total_pages + 4 + v_idx,
                    blurred=True,
                    transition="fade" if v_idx == 0 else "smoothleft",
                )
            )

            vs = v_start + 0.18
            ve = v_start + v_dur - 0.12

            # Outer subtle golden frame
            ass.add(
                ass_vector_event(
                    vs, ve, layer=1,
                    path=rounded_rect_ass(48, 48, PLAY_W - 96, PLAY_H - 96, 36),
                    fill_bgr="000000", fill_alpha="FF",
                    border_size=3.0, border_bgr=gold_bgr, border_alpha="45",
                    fade_in_ms=260, fade_out_ms=240,
                )
            )

            # Header pill ("نئے الفاظ اور حروف سیکھیں") + counter pill
            hdr_w, hdr_h = 760, 86
            hdr_x = (PLAY_W - hdr_w) // 2
            hdr_y = 62
            ass.add(
                ass_vector_event(
                    vs, ve, layer=2,
                    path=rounded_rect_ass(hdr_x, hdr_y, hdr_w, hdr_h, 43),
                    fill_bgr=accent_bgr, fill_alpha="10",
                    border_size=2.5, border_bgr=gold_bgr, border_alpha="28",
                    fade_in_ms=260, fade_out_ms=220,
                )
            )
            hdr_txt = f"نئے الفاظ اور اُردو حروف  •  {to_urdu_digits(v_idx + 1)} از {to_urdu_digits(total_vocab)}"
            ass.add(
                f"Dialogue: 3,{ass_time(vs)},{ass_time(ve)},UrduBadge,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{hdr_y + hdr_h // 2 - 6})\\fs70\\fad(260,220)}}"
                f"{ass_urdu(hdr_txt)}"
            )

            # Big Featured Urdu Word Card (upper-center)
            wcard_w, wcard_h = 760, 224
            wcard_x = (PLAY_W - wcard_w) // 2
            wcard_y = 178
            word_display = pick_urdu(vocab, "urdu", "urduAerab")

            # Normal state card
            ass.add(
                ass_vector_event(
                    vs, ve, layer=2,
                    path=rounded_rect_ass(wcard_x, wcard_y, wcard_w, wcard_h, 36),
                    fill_bgr=dark_card_bgr, fill_alpha="22",
                    border_size=3.5, border_bgr=gold_bgr, border_alpha="40",
                    fade_in_ms=260, fade_out_ms=220,
                )
            )
            # Highlight glow during initial pronunciation and final blend
            for glow_s, glow_e, glow_col in [
                (word_speak_start, word_speak_end + 0.15, gold_bgr),
                (blend_start, ve, green_bgr),
            ]:
                if glow_e > glow_s:
                    ass.add(
                        ass_vector_event(
                            glow_s, glow_e, layer=3,
                            path=rounded_rect_ass(wcard_x, wcard_y, wcard_w, wcard_h, 36),
                            fill_bgr=glow_col, fill_alpha="C8",
                            border_size=6.0, border_bgr=glow_col, border_alpha="00",
                            fade_in_ms=140, fade_out_ms=180,
                        )
                    )

            ass.add(
                f"Dialogue: 4,{ass_time(vs)},{ass_time(ve)},UrduWordBig,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{wcard_y + wcard_h // 2 - 14})\\fs196\\fad(280,220)}}"
                f"{ass_urdu(word_display)}"
            )

            # Row of Big Urdu Letter Tiles (RIGHT-TO-LEFT!)
            n_letters = len(letters)
            if n_letters > 0:
                tile_w = 192 if n_letters <= 6 else 156
                tile_h = 198
                gap = 38 if n_letters <= 6 else 24
                total_row_w = n_letters * tile_w + (n_letters - 1) * gap
                row_left = (PLAY_W - total_row_w) // 2
                row_y = 446

                for l_idx, (l_start, l_end, letter_obj) in enumerate(letter_timings):
                    # RTL placement: index 0 is rightmost!
                    rtl_slot = (n_letters - 1) - l_idx
                    tx = row_left + rtl_slot * (tile_w + gap)
                    ty = row_y
                    cx = tx + tile_w // 2
                    cy = ty + tile_h // 2
                    glyph = letter_obj["letter"]
                    spoken_name = letter_obj["spokenName"]

                    # Base resting tile (soft dark glass)
                    ass.add(
                        ass_vector_event(
                            vs, ve, layer=2,
                            path=rounded_rect_ass(tx, ty, tile_w, tile_h, 32),
                            fill_bgr="2E2620", fill_alpha="24",
                            border_size=3.0, border_bgr="9CA3AF", border_alpha="55",
                            fade_in_ms=260, fade_out_ms=220,
                        )
                    )

                    # Bright Golden Active Tile while this letter is being spoken!
                    ass.add(
                        ass_vector_event(
                            l_start, l_end + 0.12, layer=4,
                            path=rounded_rect_ass(tx - 6, ty - 8, tile_w + 12, tile_h + 16, 36),
                            fill_bgr=amber_bgr, fill_alpha="0E",
                            border_size=5.0, border_bgr="FFFFFF", border_alpha="10",
                            fade_in_ms=90, fade_out_ms=140,
                        )
                    )

                    # Emerald Completed Tile after it has been spoken (stays lit during blend!)
                    if l_end + 0.12 < ve:
                        ass.add(
                            ass_vector_event(
                                l_end + 0.12, ve, layer=3,
                                path=rounded_rect_ass(tx, ty, tile_w, tile_h, 32),
                                fill_bgr=green_bgr, fill_alpha="48",
                                border_size=3.5, border_bgr=green_bgr, border_alpha="15",
                                fade_in_ms=120, fade_out_ms=220,
                            )
                        )

                    # The Urdu letter glyph itself (big & unmistakable!)
                    ass.add(
                        f"Dialogue: 5,{ass_time(vs)},{ass_time(ve)},UrduLetter,,0,0,0,,"
                        f"{{\\an5\\pos({cx},{cy - 10})\\fs172\\fad(260,220)}}{ass_urdu(glyph)}"
                    )

                    # Spoken Urdu letter name pill underneath while active (e.g., "پے", "اَلِف", "ڑے")
                    npill_w, npill_h = 186, 78
                    ass.add(
                        ass_vector_event(
                            l_start, l_end + 0.16, layer=5,
                            path=rounded_rect_ass(cx - npill_w // 2, ty + tile_h + 24, npill_w, npill_h, 39),
                            fill_bgr=dark_card_bgr, fill_alpha="1A",
                            border_size=3.0, border_bgr=gold_bgr, border_alpha="18",
                            fade_in_ms=80, fade_out_ms=140,
                        )
                    )
                    ass.add(
                        f"Dialogue: 6,{ass_time(l_start)},{ass_time(l_end + 0.16)},UrduLetterName,,0,0,0,,"
                        f"{{\\an5\\pos({cx},{ty + tile_h + 24 + npill_h // 2 - 6})\\fs76\\fad(80,140)}}{ass_urdu(spoken_name)}"
                    )

                    # Plus sign between tiles (visual spelling cue)
                    if l_idx < n_letters - 1:
                        plus_x = tx - gap // 2
                        ass.add(
                            f"Dialogue: 3,{ass_time(vs)},{ass_time(ve)},EnglishBadge,,0,0,0,,"
                            f"{{\\an5\\pos({plus_x},{cy})\\fs42\\1c&H{gold_bgr}&\\fad(260,220)}}+"
                        )

            # Bottom Urdu example sentence card (appears cleanly when word blends back!)
            ex_urdu = vocab.get("exampleUrdu", "").strip()
            if ex_urdu:
                ex_w, ex_h = PLAY_W - 180, 174
                ex_x = 90
                ex_y = PLAY_H - ex_h - 68
                ass.add(
                    ass_vector_event(
                        blend_start, ve, layer=2,
                        path=rounded_rect_ass(ex_x, ex_y, ex_w, ex_h, 32),
                        fill_bgr=dark_card_bgr, fill_alpha="20",
                        border_size=3.0, border_bgr=green_bgr, border_alpha="25",
                        fade_in_ms=260, fade_out_ms=220,
                    )
                )
                ass.add(
                    f"Dialogue: 5,{ass_time(blend_start)},{ass_time(ve)},UrduCaption,,0,0,0,,"
                    f"{{\\an5\\pos({PLAY_W // 2},{ex_y + ex_h // 2 - 8})\\fs92\\fad(280,220)}}"
                    f"{ass_urdu(ex_urdu)}"
                )

            audio_chunks.append(v_pcm)
            cursor += v_dur

    # -----------------------------------------------------------------------
    # 5. INTERACTIVE "چھوٹا سوال!" (FUN TV QUIZ MOMENT WITH 3-2-1 COUNTDOWN!)
    # -----------------------------------------------------------------------
    quiz = story.get("quiz")
    if include_quiz and quiz and show_ur:
        chapters.append((cursor, "چھوٹا سوال" if lang == "ur" else "Quick Quiz"))
        q_start = cursor
        q_pcm = silence_pcm(0.45)
        q_pcm = mix_pcm(q_pcm, chime_page_turn(), 0.05)

        q_clip = load_clip(quiz.get("promptAudioUr", ""))
        if q_clip:
            qs_v = q_start + pcm_duration_sec(q_pcm)
            q_pcm += q_clip
            voice_windows.append((qs_v, q_start + pcm_duration_sec(q_pcm)))
        q_pcm += silence_pcm(0.45)

        # 3-second playful thinking pause (kids shout the answer at the TV!)
        think_start = q_start + pcm_duration_sec(q_pcm)
        think_pcm = silence_pcm(3.0)
        think_pcm = mix_pcm(think_pcm, chime_tick(), 0.05)
        think_pcm = mix_pcm(think_pcm, chime_tick(), 1.05)
        think_pcm = mix_pcm(think_pcm, chime_tick(), 2.05)
        q_pcm += think_pcm

        # Reveal green answer + Shabash celebration!
        reveal_start = q_start + pcm_duration_sec(q_pcm)
        q_pcm = mix_pcm(q_pcm, chime_celebration(), pcm_duration_sec(q_pcm))
        q_pcm += silence_pcm(0.35)
        shabash_clip = load_clip(praise_audio.get("shabashCorrectUr", ""))
        if shabash_clip:
            q_pcm += shabash_clip
        q_pcm += silence_pcm(1.10)

        q_dur = max(6.5, pcm_duration_sec(q_pcm))
        cheer_windows.append((reveal_start, q_start + q_dur))
        segments.append(
            VisualSegment(
                kind="quiz",
                image_path=moral_scene_path,
                start_sec=q_start,
                duration_sec=q_dur,
                motion_index=total_pages + 12,
                blurred=True,
                transition="dissolve",
            )
        )

        qs = q_start + 0.18
        qe = q_start + q_dur - 0.12

        ass.add(
            ass_vector_event(
                qs, qe, layer=1,
                path=rounded_rect_ass(48, 48, PLAY_W - 96, PLAY_H - 96, 36),
                fill_bgr="000000", fill_alpha="FF",
                border_size=3.5, border_bgr=gold_bgr, border_alpha="40",
                fade_in_ms=260, fade_out_ms=280,
            )
        )

        # Header pill
        qpill_w, qpill_h = 460, 86
        qpill_x = (PLAY_W - qpill_w) // 2
        qpill_y = 66
        ass.add(
            ass_vector_event(
                qs, qe, layer=2,
                path=rounded_rect_ass(qpill_x, qpill_y, qpill_w, qpill_h, 43),
                fill_bgr=amber_bgr, fill_alpha="08",
                border_size=2.5, border_bgr="FFFFFF", border_alpha="30",
                fade_in_ms=260, fade_out_ms=260,
            )
        )
        ass.add(
            f"Dialogue: 3,{ass_time(qs)},{ass_time(qe)},UrduBadge,,0,0,0,,"
            f"{{\\an5\\pos({PLAY_W // 2},{qpill_y + qpill_h // 2 - 6})\\fs76\\fad(260,260)}}{ass_urdu('چھوٹا سوال!')}"
        )

        # Question box (sized cleanly so top-left storyteller medallion has breathing room)
        q_lines = wrap_text(quiz.get("promptUrdu", ""), max_chars=44, max_lines=2)
        qbox_w, qbox_h = 1280, 190
        qbox_x = (PLAY_W - qbox_w) // 2
        qbox_y = 176
        ass.add(
            ass_vector_event(
                qs, qe, layer=2,
                path=rounded_rect_ass(qbox_x, qbox_y, qbox_w, qbox_h, 30),
                fill_bgr=dark_card_bgr, fill_alpha="20",
                border_size=3.0, border_bgr=gold_bgr, border_alpha="38",
                fade_in_ms=260, fade_out_ms=260,
            )
        )
        if len(q_lines) == 1:
            ass.add(
                f"Dialogue: 4,{ass_time(qs)},{ass_time(qe)},UrduCaption,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{qbox_y + qbox_h // 2 - 8})\\fs92\\fad(280,260)}}"
                f"{ass_urdu(q_lines[0])}"
            )
        else:
            ass.add(
                f"Dialogue: 4,{ass_time(qs)},{ass_time(qe)},UrduCaption,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{qbox_y + 58})\\fs82\\fad(280,260)}}"
                f"{ass_urdu(q_lines[0])}"
            )
            ass.add(
                f"Dialogue: 4,{ass_time(qs)},{ass_time(qe)},UrduCaption,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{qbox_y + 138})\\fs82\\fad(280,260)}}"
                f"{ass_urdu(q_lines[1])}"
            )

        # 3 Answer Option Cards with dedicated golden RTL number circles on the RIGHT!
        opts_ur = list(quiz.get("optionsUrdu", []))
        correct_idx = int(quiz.get("correctIndex", 0))
        shift = (story["index"] * 2 + 1) % max(1, len(opts_ur))
        display_order = [(i + shift) % len(opts_ur) for i in range(len(opts_ur))]

        opt_w, opt_h = 1280, 126
        opt_x = (PLAY_W - opt_w) // 2
        opt_start_y = 392
        opt_gap = 24

        for pos_idx, orig_idx in enumerate(display_order):
            oy = opt_start_y + pos_idx * (opt_h + opt_gap)
            is_correct = orig_idx == correct_idx
            num_badge_d = 80
            num_badge_x = opt_x + opt_w - num_badge_d - 28
            num_badge_y = oy + (opt_h - num_badge_d) // 2

            ass.add(
                ass_vector_event(
                    qs, qe, layer=2,
                    path=rounded_rect_ass(opt_x, oy, opt_w, opt_h, 30),
                    fill_bgr="24201C", fill_alpha="22",
                    border_size=2.5, border_bgr="9CA3AF", border_alpha="48",
                    fade_in_ms=260, fade_out_ms=260,
                )
            )
            if is_correct:
                ass.add(
                    ass_vector_event(
                        reveal_start, qe, layer=3,
                        path=rounded_rect_ass(opt_x - 6, oy - 4, opt_w + 12, opt_h + 8, 32),
                        fill_bgr=green_bgr, fill_alpha="14",
                        border_size=5.0, border_bgr="FFFFFF", border_alpha="12",
                        fade_in_ms=180, fade_out_ms=260,
                    )
                )
            # Dedicated golden number circle on the right (clean RTL TV game-show style!)
            ass.add(
                ass_vector_event(
                    qs, qe, layer=4,
                    path=rounded_rect_ass(num_badge_x, num_badge_y, num_badge_d, num_badge_d, num_badge_d // 2),
                    fill_bgr=amber_bgr, fill_alpha="10",
                    border_size=2.5, border_bgr="FFFFFF", border_alpha="20",
                    fade_in_ms=260, fade_out_ms=260,
                )
            )
            ass.add(
                f"Dialogue: 5,{ass_time(qs)},{ass_time(qe)},UrduBadge,,0,0,0,,"
                f"{{\\an5\\pos({num_badge_x + num_badge_d // 2},{num_badge_y + num_badge_d // 2 - 6})\\fs76\\fad(260,260)}}"
                f"{to_urdu_digits(pos_idx + 1)}"
            )
            ass.add(
                f"Dialogue: 5,{ass_time(qs)},{ass_time(qe)},UrduQuizOpt,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2 - 36},{oy + opt_h // 2 - 8})\\fs84\\fad(260,260)}}"
                f"{ass_urdu(opts_ur[orig_idx])}"
            )

        # Countdown badge (۳ ... ۲ ... ۱) during thinking pause
        for c_i, digit_ur in enumerate(["۳", "۲", "۱"]):
            cs = think_start + c_i * 1.0
            ce = cs + 0.96
            ass.add(
                ass_vector_event(
                    cs, ce, layer=5,
                    path=rounded_rect_ass(PLAY_W // 2 - 64, 854, 128, 128, 64),
                    fill_bgr=amber_bgr, fill_alpha="0E",
                    border_size=4.0, border_bgr="FFFFFF", border_alpha="15",
                    fade_in_ms=80, fade_out_ms=120,
                )
            )
            ass.add(
                f"Dialogue: 6,{ass_time(cs)},{ass_time(ce)},UrduWordBig,,0,0,0,,"
                f"{{\\an5\\pos({PLAY_W // 2},{912})\\fs118\\fad(80,120)}}{digit_ur}"
            )

        # Shabash celebration banner on reveal!
        ass.add(
            ass_vector_event(
                reveal_start, qe, layer=5,
                path=rounded_rect_ass(PLAY_W // 2 - 380, 860, 760, 114, 57),
                fill_bgr=green_bgr, fill_alpha="10",
                border_size=3.5, border_bgr=gold_bgr, border_alpha="15",
                fade_in_ms=200, fade_out_ms=260,
            )
        )
        ass.add(
            f"Dialogue: 6,{ass_time(reveal_start)},{ass_time(qe)},UrduCaption,,0,0,0,,"
            f"{{\\an5\\pos({PLAY_W // 2},{910})\\fs88\\fad(200,260)}}{ass_urdu('شاباش! بالکل درست جواب!')}"
        )

        audio_chunks.append(q_pcm)
        cursor += q_dur

    full_pcm = b"".join(audio_chunks)
    return segments, full_pcm, ass.build(), chapters, voice_windows, cheer_windows


# ---------------------------------------------------------------------------
# FFmpeg Rendering Engine (Ken Burns + xfade + libass + Thumbnails)
# ---------------------------------------------------------------------------

def ken_burns_filter(
    width: int,
    height: int,
    duration_sec: float,
    motion_index: int,
    blurred: bool = False,
) -> str:
    """
    Smooth oversampled Ken Burns zoom/pan filter for a 16:9 watercolor painting.
    Uses 25% oversample so pan/zoom motion stays butter-smooth without jitter.
    """
    frames = max(1, int(round(duration_sec * VIDEO_FPS)))
    over_w = int(round(width * 1.25))
    over_h = int(round(height * 1.25))
    # Force even dimensions
    over_w += over_w % 2
    over_h += over_h % 2

    mode = motion_index % 4
    zoom_span = 0.065 if not blurred else 0.045
    denom = max(1, frames - 1)

    if mode == 0:
        # Gentle slow zoom-in centered
        z_expr = f"1.0+{zoom_span:.4f}*on/{denom}"
        x_expr = "iw/2-(iw/zoom/2)"
        y_expr = "ih/2-(ih/zoom/2)"
    elif mode == 1:
        # Gentle slow zoom-out centered
        z_expr = f"{1.0 + zoom_span:.4f}-{zoom_span:.4f}*on/{denom}"
        x_expr = "iw/2-(iw/zoom/2)"
        y_expr = "ih/2-(ih/zoom/2)"
    elif mode == 2:
        # Slow pan left -> right at slight zoom
        z_expr = f"1.06"
        x_expr = f"(iw-iw/zoom)*on/{denom}"
        y_expr = "ih/2-(ih/zoom/2)"
    else:
        # Slow pan right -> left at slight zoom
        z_expr = f"1.06"
        x_expr = f"(iw-iw/zoom)*(1-on/{denom})"
        y_expr = "ih/2-(ih/zoom/2)"

    chain = [
        f"scale={over_w}:{over_h}:force_original_aspect_ratio=increase",
        f"crop={over_w}:{over_h}",
        f"zoompan=z='{z_expr}':x='{x_expr}':y='{y_expr}':d={frames}:s={width}x{height}:fps={VIDEO_FPS}",
        "setsar=1",
        "format=yuv420p",
    ]
    if blurred:
        chain.append("boxblur=16:2")
        chain.append("eq=brightness=-0.16:saturation=1.12")
    else:
        # Warm storybook color vibrance + subtle cinematic edge vignette
        chain.append("eq=contrast=1.04:saturation=1.08")
        chain.append("vignette=angle=PI/5")
    return ",".join(chain)


def prepare_kid_medallion_png(
    src_jpg: Path,
    dst_png: Path,
    size: int,
    ring_rgb: tuple[int, int, int] = (250, 199, 54),
) -> None:
    """
    Turn a square watercolor kid portrait into a 2x-supersampled anti-aliased circular
    storybook medallion PNG with cream inner rim, warm golden ring, and soft drop shadow.
    Runs on a single frame (<0.15s) so video compositing stays blazing fast.
    """
    ss = size * 2
    c = ss / 2.0
    r_img = ss * 0.415
    r_rim = ss * 0.432
    r_ring = ss * 0.466
    r_shad = ss * 0.498
    rr, rg, rb = ring_rgb
    d = f"hypot(X-{c:.1f},Y-{c:.1f})"
    geq = (
        f"format=rgba,"
        f"scale={ss}:{ss}:flags=lanczos,"
        f"geq="
        f"r='if(lte({d},{r_img:.2f}),r(X,Y),if(lte({d},{r_rim:.2f}),255,if(lte({d},{r_ring:.2f}),{rr},18)))':"
        f"g='if(lte({d},{r_img:.2f}),g(X,Y),if(lte({d},{r_rim:.2f}),248,if(lte({d},{r_ring:.2f}),{rg},14)))':"
        f"b='if(lte({d},{r_img:.2f}),b(X,Y),if(lte({d},{r_rim:.2f}),234,if(lte({d},{r_ring:.2f}),{rb},10)))':"
        f"a='if(lte({d},{r_ring:.2f}),255,if(lte({d},{r_shad:.2f}),clip(145*(1-({d}-{r_ring:.2f})/{(r_shad - r_ring):.2f}),0,255),0))',"
        f"scale={size}:{size}:flags=lanczos"
    )
    subprocess.run(
        [
            "ffmpeg", "-y", "-loglevel", "error",
            "-i", str(src_jpg),
            "-vf", geq,
            "-frames:v", "1",
            str(dst_png),
        ],
        check=True,
    )


def build_kid_animation_concat(
    full_pcm: bytes,
    voice_windows: list[tuple[float, float]],
    cheer_windows: list[tuple[float, float]],
    reading_png: Path,
    speaking_png: Path,
    cheering_png: Path,
    concat_path: Path,
) -> None:
    """
    Build an audio-reactive concat sequence driving the tiny kid storyteller:
      - Cheering pose (raised hand + golden stars) on Moral finale, Word Blend, & Quiz Shabash
      - Animated speaking <-> reading mouth rhythm synced to actual narrator PCM energy
      - Calm smiling reading pose during pauses, chimes, and quiz countdown
    """
    total_dur = pcm_duration_sec(full_pcm)
    step = 0.12  # ~8.3 Hz mouth-movement check (natural storybook syllable cadence)
    n_steps = max(1, int(math.ceil(total_dur / step)))
    frames_per_step = int(round(step * AUDIO_SAMPLE_RATE))

    def in_windows(t: float, windows: list[tuple[float, float]]) -> bool:
        for ws, we in windows:
            if ws <= t <= we:
                return True
        return False

    states: list[tuple[Path, float]] = []
    consec_open = 0

    for i in range(n_steps):
        t0 = i * step
        t1 = min(total_dur, (i + 1) * step)
        dur = max(0.02, t1 - t0)
        mid = (t0 + t1) * 0.5

        if in_windows(mid, cheer_windows):
            pose = cheering_png
            consec_open = 0
        elif in_windows(mid, voice_windows):
            # Measure RMS loudness in this 120ms audio slice (downsample every 8th sample for speed)
            s_frame = i * frames_per_step
            e_frame = min(len(full_pcm) // 4, s_frame + frames_per_step)
            acc = 0.0
            cnt = 0
            for f in range(s_frame, e_frame, 8):
                sample = struct.unpack_from("<h", full_pcm, f * 4)[0]
                acc += float(sample * sample)
                cnt += 1
            rms = math.sqrt(acc / max(1, cnt))
            if rms > 720.0:
                # Subtle natural syllable bounce: close briefly after 2 open ticks
                if consec_open >= 2:
                    pose = reading_png
                    consec_open = 0
                else:
                    pose = speaking_png
                    consec_open += 1
            else:
                pose = reading_png
                consec_open = 0
        else:
            pose = reading_png
            consec_open = 0

        if states and states[-1][0] == pose:
            states[-1] = (pose, states[-1][1] + dur)
        else:
            states.append((pose, dur))

    lines: list[str] = []
    for pose_path, dur in states:
        esc = str(pose_path.resolve()).replace("'", r"'\''")
        lines.append(f"file '{esc}'")
        lines.append(f"duration {dur:.3f}")
    # FFmpeg concat demuxer requires repeating the final image without duration
    last_esc = str(states[-1][0].resolve()).replace("'", r"'\''")
    lines.append(f"file '{last_esc}'")
    concat_path.write_text("\n".join(lines) + "\n", encoding="utf-8")


def render_story_video(
    story: dict,
    praise_audio: dict,
    drawables_dir: Path,
    audio_dir: Path,
    fonts_dir: Path,
    video_assets_dir: Path,
    out_dir: Path,
    lang: str = "ur",
    width: int = 1920,
    height: int = 1080,
    include_vocab: bool = True,
    include_quiz: bool = True,
    include_kid: bool = True,
    show_aerab: bool = False,
) -> dict:
    out_dir.mkdir(parents=True, exist_ok=True)
    slug = f"{story['index']:02d}_{story['id']}_{lang}"
    video_path = out_dir / f"{slug}.mp4"
    thumb_path = out_dir / f"{slug}_thumbnail.jpg"

    segments, full_pcm, ass_content, chapters, voice_windows, cheer_windows = build_story_timeline(
        story=story,
        praise_audio=praise_audio,
        drawables_dir=drawables_dir,
        audio_dir=audio_dir,
        lang=lang,
        include_vocab=include_vocab,
        include_quiz=include_quiz,
        show_aerab=show_aerab,
    )

    kid_reading_src = video_assets_dir / "kid_reading.jpg"
    kid_speaking_src = video_assets_dir / "kid_speaking.jpg"
    kid_cheering_src = video_assets_dir / "kid_cheering.jpg"
    use_kid = (
        include_kid
        and kid_reading_src.is_file()
        and kid_speaking_src.is_file()
        and kid_cheering_src.is_file()
    )

    with tempfile.TemporaryDirectory(prefix="story_vid_") as tmp:
        tmp_dir = Path(tmp)
        wav_path = tmp_dir / "narration.wav"
        ass_path = tmp_dir / "overlays.ass"
        write_wav(wav_path, full_pcm)
        ass_path.write_text(ass_content, encoding="utf-8")

        kid_concat_path = tmp_dir / "kid_anim.txt"
        medallion_px = int(round(width * 218 / PLAY_W))
        medallion_px += medallion_px % 2
        if use_kid:
            kid_read_png = tmp_dir / "kid_reading.png"
            kid_speak_png = tmp_dir / "kid_speaking.png"
            kid_cheer_png = tmp_dir / "kid_cheering.png"
            prepare_kid_medallion_png(kid_reading_src, kid_read_png, medallion_px, ring_rgb=(250, 199, 54))
            prepare_kid_medallion_png(kid_speaking_src, kid_speak_png, medallion_px, ring_rgb=(255, 214, 78))
            prepare_kid_medallion_png(kid_cheering_src, kid_cheer_png, medallion_px, ring_rgb=(52, 211, 153))
            build_kid_animation_concat(
                full_pcm=full_pcm,
                voice_windows=voice_windows,
                cheer_windows=cheer_windows,
                reading_png=kid_read_png,
                speaking_png=kid_speak_png,
                cheering_png=kid_cheer_png,
                concat_path=kid_concat_path,
            )

        # Build ffmpeg filter_complex chaining all segments with smooth xfade transitions
        cmd: list[str] = ["ffmpeg", "-y", "-loglevel", "error"]
        for seg in segments:
            cmd.extend(["-i", str(seg.image_path)])
        audio_input_idx = len(segments)
        cmd.extend(["-i", str(wav_path)])
        kid_input_idx = None
        if use_kid:
            kid_input_idx = audio_input_idx + 1
            cmd.extend(["-f", "concat", "-safe", "0", "-i", str(kid_concat_path)])

        filter_parts: list[str] = []
        for i, seg in enumerate(segments):
            # Pad every segment except the last by XFADE_SEC so xfade overlaps align
            # millisecond-perfectly with seg.start_sec!
            seg_vid_dur = seg.duration_sec + (XFADE_SEC if i < len(segments) - 1 else 0.0)
            kb = ken_burns_filter(width, height, seg_vid_dur, seg.motion_index, seg.blurred)
            filter_parts.append(f"[{i}:v]{kb},setpts=PTS-STARTPTS[v{i}]")

        if len(segments) == 1:
            last_label = "v0"
        else:
            prev_label = "v0"
            for i in range(1, len(segments)):
                out_label = f"xf{i}"
                offset = max(0.0, segments[i].start_sec)
                trans = segments[i].transition
                filter_parts.append(
                    f"[{prev_label}][v{i}]xfade=transition={trans}:duration={XFADE_SEC:.2f}:offset={offset:.3f}[{out_label}]"
                )
                prev_label = out_label
            last_label = prev_label

        # Apply libass Urdu Nastaliq overlays + optional animated tiny kid narrator + fade in/out
        esc_ass = str(ass_path).replace("\\", "/").replace(":", r"\:")
        esc_fonts = str(fonts_dir).replace("\\", "/").replace(":", r"\:")
        total_dur = pcm_duration_sec(full_pcm)
        fade_out_start = max(0.0, total_dur - 0.65)

        if use_kid and kid_input_idx is not None:
            kid_x = int(round(width * 54 / PLAY_W))
            kid_y = int(round(height * 46 / PLAY_H))
            bob_px = max(2, int(round(height * 4.5 / PLAY_H)))
            filter_parts.append(
                f"[{last_label}]ass=filename='{esc_ass}':fontsdir='{esc_fonts}'[v_ass]"
            )
            filter_parts.append(
                f"[{kid_input_idx}:v]fps={VIDEO_FPS},format=rgba[kid_v]"
            )
            filter_parts.append(
                f"[v_ass][kid_v]overlay=x={kid_x}:y='{kid_y}+sin(t*2.6)*{bob_px}':shortest=1:format=auto,"
                f"fade=t=in:st=0:d=0.45,fade=t=out:st={fade_out_start:.3f}:d=0.60[vout]"
            )
        else:
            filter_parts.append(
                f"[{last_label}]ass=filename='{esc_ass}':fontsdir='{esc_fonts}',"
                f"fade=t=in:st=0:d=0.45,fade=t=out:st={fade_out_start:.3f}:d=0.60[vout]"
            )

        # Gentle broadcast loudness polish on audio
        filter_parts.append(
            f"[{audio_input_idx}:a]aresample=48000,alimiter=limit=0.95[aout]"
        )

        cmd.extend([
            "-filter_complex", ";".join(filter_parts),
            "-map", "[vout]",
            "-map", "[aout]",
            "-c:v", "libx264",
            "-preset", "medium",
            "-crf", "19",
            "-pix_fmt", "yuv420p",
            "-c:a", "aac",
            "-b:a", "128k",
            "-ar", "48000",
            "-movflags", "+faststart",
            "-shortest",
            str(video_path),
        ])

        subprocess.run(cmd, check=True)

        # Also generate crisp 1280x720 YouTube Thumbnail!
        render_youtube_thumbnail(
            story=story,
            drawables_dir=drawables_dir,
            fonts_dir=fonts_dir,
            video_assets_dir=video_assets_dir,
            out_path=thumb_path,
            lang=lang,
            include_kid=use_kid,
            show_aerab=show_aerab,
        )

    yt_info = build_youtube_metadata(story, chapters, total_dur, lang)
    return {
        "storyId": story["id"],
        "index": story["index"],
        "videoFile": video_path.name,
        "thumbnailFile": thumb_path.name,
        "durationSec": round(total_dur, 1),
        "sizeMB": round(video_path.stat().st_size / (1024 * 1024), 2),
        "youtube": yt_info,
    }


def render_youtube_thumbnail(
    story: dict,
    drawables_dir: Path,
    fonts_dir: Path,
    video_assets_dir: Path,
    out_path: Path,
    lang: str = "ur",
    include_kid: bool = True,
    show_aerab: bool = False,
) -> None:
    """
    Generate a bright, high-contrast 1280x720 YouTube thumbnail using the story's
    watercolor cover, big readable Urdu Nastaliq title, story badge, featured
    Urdu letter tiles, and the cheerful tiny kid storyteller medallion.
    """
    accent_hex = story.get("accentHex", "#0284C7")
    accent_bgr = hex_to_bgr6(accent_hex)
    gold_bgr = "36C7FA"
    amber_bgr = "0B9EF5"
    dark_bgr = "1A1411"

    kid_src = video_assets_dir / "kid_speaking.jpg"
    has_kid = include_kid and kid_src.is_file()

    ass = AssBuilder(accent_hex)

    # Subtle outer golden storybook frame
    ass.add(
        ass_vector_event(
            0.0, 2.0, layer=1,
            path=rounded_rect_ass(28, 28, PLAY_W - 56, PLAY_H - 56, 36),
            fill_bgr="000000", fill_alpha="FF",
            border_size=8.0, border_bgr=gold_bgr, border_alpha="18",
            fade_in_ms=0, fade_out_ms=0,
        )
    )

    # Top-right vibrant badge ("اُردو کہانی + حروف" / "اسلامی اُردو کہانی")
    badge_w, badge_h = 620, 102
    badge_x = PLAY_W - badge_w - 64
    badge_y = 62
    ass.add(
        ass_vector_event(
            0.0, 2.0, layer=2,
            path=rounded_rect_ass(badge_x, badge_y, badge_w, badge_h, 51),
            fill_bgr=amber_bgr, fill_alpha="05",
            border_size=5.0, border_bgr="FFFFFF", border_alpha="10",
            fade_in_ms=0, fade_out_ms=0,
        )
    )
    badge_text = (
        "اسلامی اُردو کہانی + حروف" if story.get("category") == "ISLAMIC" else "اُردو کہانی + حروف"
    )
    if lang == "en":
        badge_text = "Kids Storybook"
        ass.add(
            f"Dialogue: 3,0:00:00.00,0:00:02.00,EnglishBadge,,0,0,0,,"
            f"{{\\an5\\pos({badge_x + badge_w // 2},{badge_y + badge_h // 2})\\fs42}}{badge_text}"
        )
    else:
        ass.add(
            f"Dialogue: 3,0:00:00.00,0:00:02.00,UrduBadge,,0,0,0,,"
            f"{{\\an5\\pos({badge_x + badge_w // 2},{badge_y + badge_h // 2 - 8})\\fs82\\bord3.5}}{ass_urdu(badge_text)}"
        )

    # Bottom title card (sits cleanly with huge contrast)
    banner_w, banner_h = PLAY_W - 120, 326
    banner_x = 60
    banner_y = PLAY_H - banner_h - 54
    ass.add(
        ass_vector_event(
            0.0, 2.0, layer=2,
            path=rounded_rect_ass(banner_x, banner_y, banner_w, banner_h, 40),
            fill_bgr=dark_bgr, fill_alpha="1C",
            border_size=5.0, border_bgr=gold_bgr, border_alpha="10",
            fade_in_ms=0, fade_out_ms=0,
        )
    )

    # Accent bar at top of banner
    ass.add(
        ass_vector_event(
            0.0, 2.0, layer=3,
            path=rounded_rect_ass(banner_x + 60, banner_y + 12, banner_w - 120, 10, 5),
            fill_bgr=accent_bgr, fill_alpha="00",
            fade_in_ms=0, fade_out_ms=0,
        )
    )

    # Featured Urdu Letter Tiles in top-left corner (shows kids & parents it's reading + letters!)
    vocab = story.get("vocabulary", [])
    if vocab and lang != "en":
        sample_letters = [l["letter"] for l in vocab[0].get("urduLetters", [])][:4]
        tile_s = 122
        t_gap = 16
        start_lx = 68
        start_ly = 60
        for i, glyph in enumerate(sample_letters):
            # RTL inside the mini tile cluster
            slot = (len(sample_letters) - 1) - i
            tx = start_lx + slot * (tile_s + t_gap)
            ass.add(
                ass_vector_event(
                    0.0, 2.0, layer=2,
                    path=rounded_rect_ass(tx, start_ly, tile_s, tile_s, 28),
                    fill_bgr=accent_bgr if i == 0 else dark_bgr,
                    fill_alpha="10",
                    border_size=4.5,
                    border_bgr=gold_bgr,
                    border_alpha="10",
                    fade_in_ms=0, fade_out_ms=0,
                )
            )
            ass.add(
                f"Dialogue: 3,0:00:00.00,0:00:02.00,UrduLetter,,0,0,0,,"
                f"{{\\an5\\pos({tx + tile_s // 2},{start_ly + tile_s // 2 - 8})\\fs122}}{ass_urdu(glyph)}"
            )

    # Big Urdu Nastaliq Title (shifted slightly right when kid medallion sits on left of banner)
    title_cx = (PLAY_W // 2 + 125) if has_kid else (PLAY_W // 2)
    title_ur = story["titleUrduAerab"] if (show_aerab and story.get("titleUrduAerab")) else story["titleUrdu"]
    title_en = story.get("titleEnglish", "")
    if lang == "en":
        ass.add(
            f"Dialogue: 4,0:00:00.00,0:00:02.00,EnglishTitle,,0,0,0,,"
            f"{{\\an5\\pos({title_cx},{banner_y + 155})\\fs88\\bord6}}{ass_escape(title_en)}"
        )
    else:
        ass.add(
            f"Dialogue: 4,0:00:00.00,0:00:02.00,UrduTitle,,0,0,0,,"
            f"{{\\an5\\pos({title_cx},{banner_y + 144})\\fs194\\1c&HFFFFFF&\\3c&H101420&\\bord7\\shad4}}"
            f"{ass_urdu(title_ur)}"
        )
        # Subtle subtitle below (clean Urdu subtitle)
        sub_ur = story.get("subtitleUrdu", "")
        if sub_ur:
            ass.add(
                f"Dialogue: 4,0:00:00.00,0:00:02.00,UrduSubtitle,,0,0,0,,"
                f"{{\\an5\\pos({title_cx},{banner_y + 266})\\fs76\\1c&H{gold_bgr}&\\bord3.5}}"
                f"{ass_urdu(sub_ur)}"
            )

    cover_path = drawables_dir / story["coverImage"]
    with tempfile.TemporaryDirectory(prefix="story_thumb_") as tmp:
        tmp_dir = Path(tmp)
        ass_path = tmp_dir / "thumb.ass"
        ass_path.write_text(ass.build(), encoding="utf-8")
        esc_ass = str(ass_path).replace("\\", "/").replace(":", r"\:")
        esc_fonts = str(fonts_dir).replace("\\", "/").replace(":", r"\:")
        base_vf = (
            "scale=1280:720:force_original_aspect_ratio=increase,"
            "crop=1280:720,"
            "eq=contrast=1.08:saturation=1.18:brightness=0.02,"
            "vignette=angle=PI/4.5,"
            f"ass=filename='{esc_ass}':fontsdir='{esc_fonts}'"
        )
        if has_kid:
            kid_thumb_png = tmp_dir / "kid_thumb.png"
            prepare_kid_medallion_png(kid_src, kid_thumb_png, 200, ring_rgb=(250, 199, 54))
            cmd = [
                "ffmpeg", "-y", "-loglevel", "error",
                "-i", str(cover_path),
                "-i", str(kid_thumb_png),
                "-filter_complex",
                f"[0:v]{base_vf}[bg];[bg][1:v]overlay=x=56:y=476:format=auto[out]",
                "-map", "[out]",
                "-frames:v", "1",
                "-q:v", "2",
                str(out_path),
            ]
        else:
            cmd = [
                "ffmpeg", "-y", "-loglevel", "error",
                "-i", str(cover_path),
                "-vf", base_vf,
                "-frames:v", "1",
                "-q:v", "2",
                str(out_path),
            ]
        subprocess.run(cmd, check=True)


def build_youtube_metadata(
    story: dict,
    chapters: list[tuple[float, str]],
    duration_sec: float,
    lang: str,
) -> dict:
    title_ur = story["titleUrdu"]
    title_en = story["titleEnglish"]
    words_ur = "، ".join(v["urdu"] for v in story.get("vocabulary", []))

    if lang == "ur":
        yt_title = f"{title_ur} | بچوں کی اُردو کہانی اور حروف | {title_en}"
    elif lang == "en":
        yt_title = f"{title_en} | Illustrated Kids Moral Story"
    else:
        yt_title = f"{title_ur} - {title_en} | Bilingual Urdu & English Kids Story"

    chapter_lines = "\n".join(f"{yt_timestamp(ts)} {label}" for ts, label in chapters)
    description = (
        f"{title_ur} — {story.get('subtitleUrdu', '')}\n"
        f"({title_en})\n\n"
        f"بچوں کے لیے خوبصورت تصویری اُردو کہانی، سننے اور پڑھنے کے ساتھ نئے الفاظ اور اُردو حروف کی پہچان!\n"
        f"نئے الفاظ: {words_ur}\n\n"
        f"کہانی کا سبق: {story.get('moral', {}).get('urdu', '')}\n\n"
        f"Chapters:\n{chapter_lines}\n\n"
        f"#UrduStoriesForKids #بچوں_کی_کہانیاں #UrduLearning #UrduHuroof #KidsStorytime"
    )
    tags = [
        "Urdu stories for kids",
        "بچوں کی اردو کہانیاں",
        "Urdu letters for kids",
        "Learn Urdu reading",
        "Urdu bedtime stories",
        title_ur,
        title_en,
    ]
    return {
        "title": yt_title[:100],
        "description": description,
        "tags": tags,
        "durationFormatted": yt_timestamp(duration_sec),
    }


def stitch_compilation(
    rendered_items: list[dict],
    out_dir: Path,
    drawables_dir: Path,
    fonts_dir: Path,
    lang: str,
    label: str = "all_stories",
) -> dict | None:
    """Concatenate rendered story MP4s into one long cozy YouTube Storytime compilation."""
    if len(rendered_items) < 2:
        return None
    comp_mp4 = out_dir / f"00_compilation_{label}_{lang}.mp4"
    comp_thumb = out_dir / f"00_compilation_{label}_{lang}_thumbnail.jpg"

    with tempfile.TemporaryDirectory(prefix="story_comp_") as tmp:
        list_file = Path(tmp) / "concat.txt"
        lines = []
        for item in rendered_items:
            p = (out_dir / item["videoFile"]).resolve()
            esc = str(p).replace("'", r"'\''")
            lines.append(f"file '{esc}'")
        list_file.write_text("\n".join(lines) + "\n", encoding="utf-8")

        subprocess.run(
            [
                "ffmpeg", "-y", "-loglevel", "error",
                "-f", "concat", "-safe", "0",
                "-i", str(list_file),
                "-c", "copy",
                "-movflags", "+faststart",
                str(comp_mp4),
            ],
            check=True,
        )

    # Build compilation chapters & thumbnail using first story's cover
    chapters: list[str] = []
    offset = 0.0
    for item in rendered_items:
        chapters.append(f"{yt_timestamp(offset)} {item['youtube']['title'].split('|')[0].strip()}")
        offset += float(item["durationSec"])

    first_thumb = out_dir / rendered_items[0]["thumbnailFile"]
    if first_thumb.is_file():
        shutil.copyfile(first_thumb, comp_thumb)

    return {
        "videoFile": comp_mp4.name,
        "thumbnailFile": comp_thumb.name,
        "storyCount": len(rendered_items),
        "durationFormatted": yt_timestamp(offset),
        "sizeMB": round(comp_mp4.stat().st_size / (1024 * 1024), 2),
        "chaptersText": "\n".join(chapters),
    }


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Render 1080p Urdu Storybook YouTube videos and 1280x720 thumbnails."
    )
    parser.add_argument("--manifest", type=Path, default=DEFAULT_MANIFEST)
    parser.add_argument("--drawables", type=Path, default=DEFAULT_DRAWABLES)
    parser.add_argument("--audio-dir", type=Path, default=DEFAULT_AUDIO_DIR)
    parser.add_argument("--fonts-dir", type=Path, default=DEFAULT_FONTS_DIR)
    parser.add_argument("--video-assets", type=Path, default=DEFAULT_VIDEO_ASSETS)
    parser.add_argument("--out", type=Path, default=DEFAULT_OUTPUT_DIR)
    parser.add_argument(
        "--lang",
        choices=["ur", "both", "en"],
        default="ur",
        help="Narration & subtitle language (default: ur = pure Urdu + Urdu letters)",
    )
    parser.add_argument(
        "--story",
        action="append",
        dest="stories",
        default=None,
        help="Render only specific story ID(s) (repeatable, e.g. --story story_three_homes)",
    )
    parser.add_argument(
        "--category",
        choices=["GENERAL", "ISLAMIC"],
        default=None,
        help="Render only GENERAL or ISLAMIC stories",
    )
    parser.add_argument(
        "--all",
        action="store_true",
        help="Render all 19 stories",
    )
    parser.add_argument(
        "--resolution",
        choices=["1080p", "720p"],
        default="1080p",
        help="Output resolution (default: 1080p)",
    )
    parser.add_argument(
        "--no-vocab",
        action="store_true",
        help="Skip the Words & Urdu Letters spelling segment",
    )
    parser.add_argument(
        "--no-quiz",
        action="store_true",
        help="Skip the ending Quick Quiz countdown segment",
    )
    parser.add_argument(
        "--no-kid",
        action="store_true",
        help="Hide the animated tiny kid storyteller medallion",
    )
    parser.add_argument(
        "--aerab",
        action="store_true",
        help="Show Urdu Aerab (diacritics) on story sentences for beginner readers",
    )
    parser.add_argument(
        "--compilation",
        action="store_true",
        help="Also stitch all rendered stories into one long YouTube compilation MP4",
    )
    args = parser.parse_args()

    if not shutil.which("ffmpeg"):
        print("ERROR: ffmpeg is required but was not found on PATH.", file=sys.stderr)
        return 1
    if not args.manifest.is_file():
        print(
            f"ERROR: Manifest not found at {args.manifest}. Run:\n"
            "  ./gradlew :app:testDebugUnitTest --tests com.example.StoryVideoManifestExporterTest",
            file=sys.stderr,
        )
        return 1

    data = json.loads(args.manifest.read_text(encoding="utf-8"))
    all_stories = data.get("stories", [])
    praise_audio = data.get("praiseAudio", {})

    selected = all_stories
    if args.stories:
        wanted = set(args.stories)
        selected = [s for s in selected if s["id"] in wanted]
    if args.category:
        selected = [s for s in selected if s["category"] == args.category]
    if not args.stories and not args.category and not args.all:
        # Default to all stories if invoked directly without filter
        selected = all_stories

    if not selected:
        print("No matching stories found.", file=sys.stderr)
        return 1

    width, height = (1920, 1080) if args.resolution == "1080p" else (1280, 720)
    print(
        f"Rendering {len(selected)} story video(s) at {width}x{height} "
        f"[lang={args.lang}, vocab={not args.no_vocab}, quiz={not args.no_quiz}, "
        f"kid={not args.no_kid}, aerab={args.aerab}]..."
    )

    rendered: list[dict] = []
    for idx, story in enumerate(selected, start=1):
        print(
            f"  [{idx}/{len(selected)}] {story['index']:02d} {story['id']} "
            f"({story['titleEnglish']} / {story['titleUrdu']})...",
            flush=True,
        )
        info = render_story_video(
            story=story,
            praise_audio=praise_audio,
            drawables_dir=args.drawables,
            audio_dir=args.audio_dir,
            fonts_dir=args.fonts_dir,
            video_assets_dir=args.video_assets,
            out_dir=args.out,
            lang=args.lang,
            width=width,
            height=height,
            include_vocab=not args.no_vocab,
            include_quiz=not args.no_quiz,
            include_kid=not args.no_kid,
            show_aerab=args.aerab,
        )
        rendered.append(info)
        print(
            f"      -> {info['videoFile']} ({info['durationSec']}s, {info['sizeMB']} MB) "
            f"+ {info['thumbnailFile']}",
            flush=True,
        )

    compilation_info = None
    if args.compilation and len(rendered) >= 2:
        label = args.category.lower() if args.category else "all_stories"
        print(f"Stitching compilation movie ({len(rendered)} stories)...", flush=True)
        compilation_info = stitch_compilation(
            rendered, args.out, args.drawables, args.fonts_dir, args.lang, label=label
        )
        if compilation_info:
            print(
                f"  -> {compilation_info['videoFile']} "
                f"({compilation_info['durationFormatted']}, {compilation_info['sizeMB']} MB)",
                flush=True,
            )

    # Save YouTube upload kit (JSON + easy copy-paste TXT)
    meta_json = args.out / "youtube_metadata.json"
    meta_json.write_text(
        json.dumps(
            {
                "language": args.lang,
                "resolution": args.resolution,
                "videos": rendered,
                "compilation": compilation_info,
            },
            ensure_ascii=False,
            indent=2,
        ),
        encoding="utf-8",
    )

    desc_lines: list[str] = []
    if compilation_info:
        desc_lines.append("=" * 72)
        desc_lines.append(f"COMPILATION: {compilation_info['videoFile']} ({compilation_info['durationFormatted']})")
        desc_lines.append("YouTube Chapters:")
        desc_lines.append(compilation_info["chaptersText"])
        desc_lines.append("")
    for item in rendered:
        yt = item["youtube"]
        desc_lines.append("=" * 72)
        desc_lines.append(f"FILE:      {item['videoFile']} ({item['sizeMB']} MB, {yt['durationFormatted']})")
        desc_lines.append(f"THUMBNAIL: {item['thumbnailFile']}")
        desc_lines.append(f"TITLE:     {yt['title']}")
        desc_lines.append("DESCRIPTION:")
        desc_lines.append(yt["description"])
        desc_lines.append("TAGS: " + ", ".join(yt["tags"]))
        desc_lines.append("")
    (args.out / "youtube_descriptions.txt").write_text("\n".join(desc_lines), encoding="utf-8")

    print(f"\nDone! All videos, thumbnails, and YouTube descriptions saved to: {args.out}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
