#!/usr/bin/env python3
"""
One-time generator for English Urdu Stories for Kids bundled Gemini TTS audio clips.

Reads scripts/qaida_audio_manifest.json (exported directly from the Kotlin curriculum
using the exact same UrduPronunciationHelper + SHA-256 key function as the app) and
synthesizes compressed .m4a (AAC 32 kbps, 24 kHz mono) clips into:
    app/src/main/assets/qaida_audio/<hash>.m4a

Usage:
    export GEMINI_API_KEY="YOUR_OWN_KEY"
    python3 scripts/generate_qaida_audio.py --limit 5      # quick real-time test (5 clips)
    python3 scripts/generate_qaida_audio.py --batch        # RECOMMENDED: all clips in 1 Batch API job (50% cost, bypasses 100 RPD cap)
    python3 scripts/generate_qaida_audio.py --batch-resume # check & download a submitted batch job

Resumable: existing non-empty output files (in any supported audio format) are
automatically skipped unless --force is passed.
No API key is ever hardcoded or written to disk by this script.
"""

from __future__ import annotations

import argparse
import base64
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import time
import urllib.error
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_MANIFEST = ROOT / "scripts" / "qaida_audio_manifest.json"
DEFAULT_OUTPUT_DIR = ROOT / "app" / "src" / "main" / "assets" / "qaida_audio"
BATCH_STATE_FILE = ROOT / "scripts" / ".qaida_batch_job.json"
DEFAULT_MODEL = "gemini-3.8-flash-tts"
DEFAULT_VOICE = "Sulafat"
URDU_TTS_STYLE = (
    "Warm, gentle native Pakistani Urdu children's storyteller with soft unaspirated Urdu consonants"
)
ENGLISH_TTS_STYLE = "Warm, gentle, expressive children's storyteller"
SUPPORTED_EXTS = (".m4a", ".ogg", ".mp3", ".wav")
RATE_RE = re.compile(r"rate=(\d+)")
RETRY_SECONDS_RE = re.compile(r"(?:retry\s+in\s+|\"retryDelay\"\s*:\s*\")(\d+(?:\.\d+)?)s", re.IGNORECASE)


class QuotaExhaustedError(RuntimeError):
    """Raised when the API key has exhausted its daily or plan quota."""


class BatchUnsupportedError(RuntimeError):
    """Raised when the selected model does not support batchGenerateContent."""


PREFERRED_TTS_MODELS = (
    "gemini-3.8-flash-tts",
    "gemini-3.8-flash-lite-tts",
    "gemini-3.1-flash-tts-preview",
    "gemini-2.5-flash-preview-tts",
    "gemini-2.5-pro-preview-tts",
)


def list_available_tts_models(api_key: str) -> dict[str, set[str]]:
    """Query Gemini ListModels and return available TTS models mapped to supported methods."""
    url = "https://generativelanguage.googleapis.com/v1beta/models?pageSize=200"
    req = urllib.request.Request(
        url,
        method="GET",
        headers={"x-goog-api-key": api_key},
    )
    try:
        with urllib.request.urlopen(req, timeout=20) as resp:
            payload = json.loads(resp.read().decode("utf-8"))
    except Exception:
        return {}

    result: dict[str, set[str]] = {}
    for item in payload.get("models") or []:
        if not isinstance(item, dict):
            continue
        raw_name = str(item.get("name") or "")
        short_name = raw_name.removeprefix("models/").strip()
        if "tts" not in short_name.lower():
            continue
        methods = {str(m) for m in (item.get("supportedGenerationMethods") or []) if m}
        result[short_name] = methods
    return result


def resolve_tts_model(api_key: str, requested_model: str) -> tuple[str, list[str]]:
    """
    Validate requested TTS model against ListModels, fix common typos (e.g. stray '-preview'),
    and return (resolved_model, fallback_tts_models).
    """
    clean = requested_model.strip().removeprefix("models/")
    available = list_available_tts_models(api_key)
    if not available:
        fallbacks = [m for m in PREFERRED_TTS_MODELS if m != clean]
        return clean, fallbacks

    summary = ", ".join(
        f"{name} ({'/'.join(sorted(methods)) or 'unknown'})"
        for name, methods in sorted(available.items())
    )
    print(f"Available Gemini TTS models for this key: {summary}")

    if clean in available:
        resolved = clean
    else:
        # Auto-fix common naming variants like 'gemini-3.8-flash-preview-tts' -> 'gemini-3.8-flash-tts'.
        candidates = [
            clean.replace("-preview-tts", "-tts"),
            clean.replace("-tts-preview", "-tts"),
            clean.replace("-preview", ""),
            *PREFERRED_TTS_MODELS,
            *sorted(available.keys()),
        ]
        resolved = clean
        for candidate in candidates:
            if candidate in available:
                print(
                    f"WARNING: Model '{clean}' was not found in ListModels; "
                    f"using '{candidate}' instead."
                )
                resolved = candidate
                break

    ordered_fallbacks = [
        m for m in (*PREFERRED_TTS_MODELS, *sorted(available.keys()))
        if m in available and m != resolved
    ]
    # Deduplicate while preserving order
    seen: set[str] = set()
    unique_fallbacks = [m for m in ordered_fallbacks if not (m in seen or seen.add(m))]
    return resolved, unique_fallbacks


def tts_text_for_entry(entry: dict) -> str:
    """
    Return the exact spoken text to send to Gemini TTS for a manifest entry.
    - Urdu ('ur-PK') uses vocalized Urdu (diacritics/overrides).
    - English ('en-US') uses clean raw English (never the 'en_v1_en-US:...' cache key!).
    """
    explicit = entry.get("ttsText")
    if isinstance(explicit, str) and explicit.strip():
        return explicit.strip()
    lang = str(entry.get("lang") or "ur-PK").lower()
    if lang.startswith("ur"):
        return str(entry.get("vocalized") or entry.get("raw") or "").strip()
    return str(entry.get("raw") or "").strip()


def load_api_key() -> str:
    """Read GEMINI_TTS_BATCH_KEY or GEMINI_API_KEY from environment or workspace .env."""
    for env_name in ("GEMINI_TTS_BATCH_KEY", "GEMINI_API_KEY"):
        val = os.environ.get(env_name, "").strip()
        if val:
            return val
    env_file = ROOT / ".env"
    if env_file.is_file():
        for raw_line in env_file.read_text(encoding="utf-8", errors="ignore").splitlines():
            line = raw_line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            k, v = line.split("=", 1)
            k = k.strip()
            v = v.strip().strip('"').strip("'")
            if k in ("GEMINI_TTS_BATCH_KEY", "GEMINI_API_KEY") and v:
                return v
    return ""


def supports_speech_metadata(model: str) -> bool:
    return str(model or "").lower().startswith("gemini-3")


def build_tts_request_payload(
    voice: str,
    spoken_text: str,
    lang: str = "ur-PK",
    model: str = DEFAULT_MODEL,
) -> dict:
    is_urdu = str(lang or "ur-PK").lower().startswith("ur")
    part: dict = {"text": spoken_text}
    if supports_speech_metadata(model):
        part["speechMetadata"] = {
            "style": URDU_TTS_STYLE if is_urdu else ENGLISH_TTS_STYLE
        }
    return {
        "contents": [
            {
                "parts": [part]
            }
        ],
        "generationConfig": {
            "responseModalities": ["AUDIO"],
            "speechConfig": {
                "voiceConfig": {
                    "prebuiltVoiceConfig": {
                        "voiceName": voice,
                    }
                }
            },
        },
    }


def extract_pcm_from_response(raw: dict) -> tuple[bytes, int] | None:
    candidates = raw.get("candidates") or []
    parts = (((candidates[0] if candidates else {}).get("content") or {}).get("parts")) or []
    for part in parts:
        inline = part.get("inlineData") or part.get("inline_data")
        if inline and inline.get("data"):
            pcm = base64.b64decode(inline["data"])
            mime = inline.get("mimeType") or inline.get("mime_type") or ""
            match = RATE_RE.search(mime)
            sample_rate = int(match.group(1)) if match else 24000
            if pcm:
                return pcm, sample_rate
    return None


def parse_http_429(err_body: str) -> tuple[bool, float | None, str]:
    """
    Inspect a Gemini HTTP 429 JSON error body.
    Returns (is_hard_quota, retry_after_seconds, readable_message).
    """
    message = err_body.strip()
    retry_after: float | None = None
    is_hard_quota = False
    quota_ids: list[str] = []

    try:
        parsed = json.loads(err_body)
        err_obj = parsed.get("error") if isinstance(parsed, dict) else None
        if isinstance(err_obj, dict):
            message = str(err_obj.get("message") or message).strip()
            details = err_obj.get("details") or []
            for detail in details:
                if not isinstance(detail, dict):
                    continue
                if "retryDelay" in detail:
                    m = re.match(r"(\d+(?:\.\d+)?)s", str(detail["retryDelay"]).strip())
                    if m:
                        retry_after = float(m.group(1))
                for violation in detail.get("violations") or []:
                    if isinstance(violation, dict):
                        qid = str(violation.get("quotaId") or "")
                        if qid:
                            quota_ids.append(qid)
                        if "PerDay" in qid or "Daily" in qid:
                            is_hard_quota = True
    except Exception:
        pass

    if retry_after is None:
        m = RETRY_SECONDS_RE.search(err_body)
        if m:
            retry_after = float(m.group(1))

    lower_msg = message.lower()
    if "limit: 0" in lower_msg or "per day" in lower_msg or "free_tier" in " ".join(quota_ids).lower():
        if retry_after is None or retry_after > 120:
            is_hard_quota = True
    if "exceeded your current quota" in lower_msg and (retry_after is None or retry_after > 120):
        is_hard_quota = True

    summary = message.splitlines()[0] if message else "HTTP 429 quota/rate limit exceeded"
    if quota_ids:
        summary = f"{summary} [{', '.join(quota_ids)}]"
    return is_hard_quota, retry_after, summary


def synthesize_pcm(
    api_key: str,
    model: str,
    voice: str,
    vocalized_urdu: str,
    lang: str = "ur-PK",
    timeout_s: int = 35,
    max_retries: int = 3,
) -> tuple[bytes, int]:
    url = f"https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent"
    payload = build_tts_request_payload(voice, vocalized_urdu, lang=lang, model=model)
    data = json.dumps(payload, ensure_ascii=False).encode("utf-8")

    for attempt in range(max_retries + 1):
        req = urllib.request.Request(
            url,
            data=data,
            method="POST",
            headers={
                "Content-Type": "application/json; charset=UTF-8",
                "x-goog-api-key": api_key,
            },
        )
        try:
            with urllib.request.urlopen(req, timeout=timeout_s) as resp:
                raw = json.loads(resp.read().decode("utf-8"))
        except urllib.error.HTTPError as err:
            err_body = err.read().decode("utf-8", errors="replace")
            if err.code == 429:
                is_hard_quota, retry_after, summary = parse_http_429(err_body)
                if is_hard_quota:
                    raise QuotaExhaustedError(summary) from err
                if attempt < max_retries:
                    wait_s = (retry_after + 2.0) if retry_after is not None else min(65.0, 12.0 * (2 ** attempt))
                    print(f"\n  [rate limit {attempt + 1}/{max_retries}] waiting {wait_s:.0f}s...", end=" ", flush=True)
                    time.sleep(wait_s)
                    continue
                raise QuotaExhaustedError(summary) from err
            if err.code in (500, 502, 503, 504) and attempt < max_retries:
                backoff = min(20.0, 2.0 * (2 ** attempt))
                print(f"\n  [retry {attempt + 1}/{max_retries}] HTTP {err.code} — waiting {backoff:.0f}s...", end=" ", flush=True)
                time.sleep(backoff)
                continue
            raise RuntimeError(f"HTTP {err.code}: {err_body[:300]}") from err
        except Exception as err:
            if attempt < max_retries:
                backoff = min(12.0, 1.5 * (2 ** attempt))
                print(f"\n  [retry {attempt + 1}/{max_retries}] {err} — waiting {backoff:.1f}s...", end=" ", flush=True)
                time.sleep(backoff)
                continue
            raise

        extracted = extract_pcm_from_response(raw)
        if extracted is not None:
            return extracted

        if attempt < max_retries:
            time.sleep(1.5)
            continue
        raise RuntimeError("Empty audio response from Gemini TTS")

    raise RuntimeError("Exceeded retry limit")


def clean_tts_pcm(pcm: bytes, sample_rate: int) -> tuple[bytes, bool]:
    """
    Remove neural TTS end-of-sequence FM-radio static bursts (full-scale clipping /
    broadband noise at the very end of a clip) and apply gentle anti-click edge fades.
    Returns (cleaned_pcm_bytes, trimmed_static_burst).
    """
    import array
    import math

    even_len = len(pcm) & ~1
    if even_len < 4:
        return pcm[:even_len], False

    samples = array.array("h")
    samples.frombytes(pcm[:even_len])
    if sys.byteorder != "little":
        samples.byteswap()

    n = len(samples)
    trimmed_burst = False

    # Inspect the trailing window in 15ms frames for genuine EOS broadband static bursts.
    frame_len = max(1, int(sample_rate * 0.015))
    tail_frac = 0.55 if n < int(sample_rate * 0.50) else 0.40
    tail_samples = min(int(sample_rate * 0.65), int(n * tail_frac))
    if tail_samples >= frame_len * 3 and n >= int(sample_rate * 0.12):
        start_idx = n - tail_samples
        frames = []
        for pos in range(start_idx, n, frame_len):
            end = min(n, pos + frame_len)
            seg = samples[pos:end]
            seg_len = len(seg)
            if seg_len < 12:
                continue
            sq_sum = 0
            clipped = 0
            peak = 0
            crossings = 0
            prev = seg[0]
            for s in seg:
                a = abs(s)
                sq_sum += s * s
                if a >= 29000:
                    clipped += 1
                if a > peak:
                    peak = a
                if (prev >= 0) != (s >= 0):
                    crossings += 1
                prev = s
            rms = math.sqrt(sq_sum / seg_len)
            zcr = crossings / max(1, seg_len - 1)
            # Broadband static burst signature: requires high-frequency noise (zcr) alongside
            # heavy clipping or high loudness so pure vowels and quiet fricatives (س/ث/ش) never match.
            is_glitch = (
                (clipped >= 6 and zcr >= 0.18)
                or (rms >= 8500.0 and zcr >= 0.25 and peak >= 20000)
                or (rms >= 12000.0 and zcr >= 0.22)
            )
            frames.append((pos, rms, clipped, is_glitch))

        # Walk backwards from EOF: a trailing static burst can contain brief amplitude dips,
        # so stop only once we see >= 60ms (4 frames) of clean speech.
        glitch_start_fi = None
        clean_speech_run = 0
        for fi in range(len(frames) - 1, -1, -1):
            _, rms, _, is_glitch = frames[fi]
            if is_glitch:
                glitch_start_fi = fi
                clean_speech_run = 0
            elif rms >= 1500.0:
                clean_speech_run += 1
                if clean_speech_run >= 4:
                    break
            else:
                clean_speech_run = 0

        if glitch_start_fi is not None:
            burst_frames = [f for f in frames[glitch_start_fi:] if f[3]]
            max_burst_rms = max(f[1] for f in burst_frames)
            max_burst_clip = max(f[2] for f in burst_frames)
            pre_slice = frames[max(0, glitch_start_fi - 4) : glitch_start_fi]
            if pre_slice:
                min_pre_rms = min(f[1] for f in pre_slice)
                has_sharp_onset = (
                    (min_pre_rms < 1200.0 and max_burst_rms >= min_pre_rms * 2.5)
                    or (max_burst_rms >= min_pre_rms * 2.8)
                )
            else:
                has_sharp_onset = False
            has_heavy_clipping = (max_burst_clip >= 15) or (len(burst_frames) >= 2 and max_burst_clip >= 8)

            if has_sharp_onset or has_heavy_clipping:
                # Step back only across the immediate quiet valley right before the burst (up to ~60ms),
                # never stepping backwards into voiced speech (>= 1200 RMS).
                cut_fi = glitch_start_fi
                best_rms = frames[cut_fi][1]
                for back in range(1, min(5, glitch_start_fi + 1)):
                    cand_rms = frames[glitch_start_fi - back][1]
                    if cand_rms < best_rms and cand_rms < 1200.0:
                        best_rms = cand_rms
                        cut_fi = glitch_start_fi - back
                    if cand_rms < 400.0:
                        break
                cut_sample = frames[cut_fi][0]
                if cut_sample >= int(sample_rate * 0.08):
                    del samples[cut_sample:]
                    n = len(samples)
                    trimmed_burst = True

    # Apply 5ms cosine fade-in and 15ms cosine fade-out to prevent edge pops/clicks.
    fade_in = min(int(sample_rate * 0.005), n // 4)
    for i in range(fade_in):
        gain = 0.5 * (1.0 - math.cos(math.pi * i / fade_in))
        samples[i] = int(round(samples[i] * gain))

    fade_out = min(int(sample_rate * 0.015), n // 4)
    for i in range(fade_out):
        gain = 0.5 * (1.0 - math.cos(math.pi * i / fade_out))
        idx = n - 1 - i
        samples[idx] = int(round(samples[idx] * gain))

    if sys.byteorder != "little":
        samples.byteswap()
    return samples.tobytes(), trimmed_burst


def is_swallowed_pcm(pcm: bytes, sample_rate: int) -> bool:
    """Return True if a synthesized clip is abnormally quiet/swallowed (peak 30ms RMS < 1800)."""
    import array
    import math

    even_len = len(pcm) & ~1
    if even_len < 4:
        return True
    samples = array.array("h")
    samples.frombytes(pcm[:even_len])
    if sys.byteorder != "little":
        samples.byteswap()
    step = max(1, int(sample_rate * 0.03))
    max_rms = 0.0
    for i in range(0, len(samples), step):
        seg = samples[i : i + step]
        if not seg:
            continue
        rms = math.sqrt(sum(x * x for x in seg) / len(seg))
        if rms > max_rms:
            max_rms = rms
    return max_rms < 1800.0


def write_wav_file(path: Path, pcm: bytes, sample_rate: int) -> None:
    import wave

    with wave.open(str(path), "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(sample_rate)
        wf.writeframes(pcm)


def encode_audio(pcm: bytes, sample_rate: int, out_path: Path, fmt: str) -> None:
    out_path.parent.mkdir(parents=True, exist_ok=True)
    tmp_out = out_path.with_suffix(out_path.suffix + ".tmp")

    if fmt == "wav":
        write_wav_file(tmp_out, pcm, sample_rate)
        tmp_out.replace(out_path)
        return

    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tf:
        tmp_wav = Path(tf.name)
    try:
        write_wav_file(tmp_wav, pcm, sample_rate)
        if fmt == "m4a":
            cmd = [
                "ffmpeg", "-y", "-loglevel", "error",
                "-i", str(tmp_wav),
                "-ac", "1", "-ar", "24000",
                "-c:a", "aac", "-b:a", "48k",
                "-movflags", "+faststart",
                "-f", "ipod",
                str(tmp_out),
            ]
        elif fmt == "ogg":
            cmd = [
                "ffmpeg", "-y", "-loglevel", "error",
                "-i", str(tmp_wav),
                "-ac", "1", "-ar", "24000",
                "-c:a", "libopus", "-b:a", "24k",
                "-f", "ogg",
                str(tmp_out),
            ]
        else:
            raise ValueError(f"Unsupported format: {fmt}")

        subprocess.run(cmd, check=True)
        tmp_out.replace(out_path)
    finally:
        tmp_wav.unlink(missing_ok=True)
        tmp_out.unlink(missing_ok=True)


# ---------------------------------------------------------------------------
# Gemini Batch API (50% cost, bypasses synchronous RPM/RPD caps)
# ---------------------------------------------------------------------------

def upload_jsonl_for_batch(api_key: str, jsonl_bytes: bytes, display_name: str) -> str:
    """Upload a JSONL file via Gemini Files API resumable protocol and return its file resource name."""
    start_url = "https://generativelanguage.googleapis.com/upload/v1beta/files"
    meta = json.dumps({"file": {"display_name": display_name}}).encode("utf-8")
    start_req = urllib.request.Request(
        start_url,
        data=meta,
        method="POST",
        headers={
            "x-goog-api-key": api_key,
            "X-Goog-Upload-Protocol": "resumable",
            "X-Goog-Upload-Command": "start",
            "X-Goog-Upload-Header-Content-Length": str(len(jsonl_bytes)),
            "X-Goog-Upload-Header-Content-Type": "application/jsonl",
            "Content-Type": "application/json; charset=UTF-8",
        },
    )
    try:
        with urllib.request.urlopen(start_req, timeout=60) as resp:
            upload_url = resp.headers.get("X-Goog-Upload-URL") or resp.headers.get("x-goog-upload-url")
    except urllib.error.HTTPError as err:
        body = err.read().decode("utf-8", errors="replace")[:400]
        raise RuntimeError(f"Files API start failed (HTTP {err.code}): {body}") from err

    if not upload_url:
        raise RuntimeError("Files API did not return an X-Goog-Upload-URL header.")

    put_req = urllib.request.Request(
        upload_url,
        data=jsonl_bytes,
        method="POST",
        headers={
            "Content-Length": str(len(jsonl_bytes)),
            "X-Goog-Upload-Offset": "0",
            "X-Goog-Upload-Command": "upload, finalize",
            "Content-Type": "application/jsonl",
        },
    )
    try:
        with urllib.request.urlopen(put_req, timeout=180) as resp:
            info = json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as err:
        body = err.read().decode("utf-8", errors="replace")[:400]
        raise RuntimeError(f"Files API upload failed (HTTP {err.code}): {body}") from err

    file_obj = info.get("file") if isinstance(info, dict) else None
    file_name = (file_obj or {}).get("name") or (info.get("name") if isinstance(info, dict) else None)
    if not file_name:
        raise RuntimeError(f"Files API upload returned unexpected payload: {str(info)[:300]}")
    return str(file_name)


def submit_batch_job(api_key: str, model: str, file_name: str, display_name: str) -> str:
    """Create an async Gemini batchGenerateContent job and return its batch resource name."""
    url = f"https://generativelanguage.googleapis.com/v1beta/models/{model}:batchGenerateContent"
    payload = {
        "batch": {
            "displayName": display_name,
            "inputConfig": {
                "fileName": file_name,
            },
        }
    }
    req = urllib.request.Request(
        url,
        data=json.dumps(payload).encode("utf-8"),
        method="POST",
        headers={
            "Content-Type": "application/json; charset=UTF-8",
            "x-goog-api-key": api_key,
        },
    )
    try:
        with urllib.request.urlopen(req, timeout=60) as resp:
            raw = json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as err:
        body = err.read().decode("utf-8", errors="replace")[:500]
        if err.code == 404:
            raise BatchUnsupportedError(
                f"batchGenerateContent returned HTTP 404 for model '{model}': {body}"
            ) from err
        raise RuntimeError(f"batchGenerateContent failed (HTTP {err.code}): {body}") from err

    batch_name = raw.get("name")
    if not batch_name:
        raise RuntimeError(f"batchGenerateContent returned no job name: {str(raw)[:300]}")
    return str(batch_name)


def get_batch_status(api_key: str, batch_name: str) -> dict:
    clean_name = batch_name.lstrip("/")
    url = f"https://generativelanguage.googleapis.com/v1beta/{clean_name}"
    req = urllib.request.Request(
        url,
        method="GET",
        headers={
            "Content-Type": "application/json",
            "x-goog-api-key": api_key,
        },
    )
    try:
        with urllib.request.urlopen(req, timeout=60) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as err:
        body = err.read().decode("utf-8", errors="replace")[:400]
        raise RuntimeError(f"Batch status check failed (HTTP {err.code}): {body}") from err


def extract_batch_state_and_output(status: dict) -> tuple[str, str | None, list | None, str]:
    """
    Parse Gemini Batch API status response across both Operation and Batch representations.
    Returns (state_str, responses_file_name, inlined_responses, progress_text).
    """
    metadata = status.get("metadata") if isinstance(status.get("metadata"), dict) else {}
    response = status.get("response") if isinstance(status.get("response"), dict) else {}
    output = status.get("output") if isinstance(status.get("output"), dict) else {}
    meta_output = metadata.get("output") if isinstance(metadata.get("output"), dict) else {}

    state = str(
        metadata.get("state")
        or status.get("state")
        or ("JOB_STATE_SUCCEEDED" if status.get("done") and not status.get("error") else "")
        or ("JOB_STATE_FAILED" if status.get("error") else "JOB_STATE_PENDING")
    )

    stats = metadata.get("batchStats") or status.get("batchStats") or {}
    total = stats.get("requestCount")
    succeeded = stats.get("succeededRequestCount")
    pending_cnt = stats.get("pendingRequestCount")
    failed = stats.get("failedRequestCount")
    progress_parts = []
    if total is not None:
        progress_parts.append(f"total={total}")
    if succeeded is not None:
        progress_parts.append(f"ok={succeeded}")
    if pending_cnt is not None:
        progress_parts.append(f"pending={pending_cnt}")
    if failed is not None:
        progress_parts.append(f"failed={failed}")
    progress_text = f" ({', '.join(progress_parts)})" if progress_parts else ""

    responses_file = (
        response.get("responsesFile")
        or output.get("responsesFile")
        or meta_output.get("responsesFile")
    )

    inlined_container = (
        response.get("inlinedResponses")
        or output.get("inlinedResponses")
        or meta_output.get("inlinedResponses")
    )
    inlined = None
    if isinstance(inlined_container, dict):
        inlined = inlined_container.get("inlinedResponses")
    elif isinstance(inlined_container, list):
        inlined = inlined_container

    return state, responses_file, inlined, progress_text


def download_batch_responses_file(api_key: str, responses_file: str, dest_path: Path) -> None:
    clean_file = responses_file.lstrip("/")
    url = f"https://generativelanguage.googleapis.com/download/v1beta/{clean_file}:download?alt=media"
    req = urllib.request.Request(
        url,
        method="GET",
        headers={"x-goog-api-key": api_key},
    )
    try:
        with urllib.request.urlopen(req, timeout=300) as resp, dest_path.open("wb") as out_f:
            total = 0
            while True:
                chunk = resp.read(1024 * 256)
                if not chunk:
                    break
                out_f.write(chunk)
                total += len(chunk)
        print(f"Downloaded batch output ({total / (1024 * 1024):.1f} MB).")
    except urllib.error.HTTPError as err:
        body = err.read().decode("utf-8", errors="replace")[:400]
        raise RuntimeError(f"Failed downloading {responses_file} (HTTP {err.code}): {body}") from err


def max_expected_duration_sec(spoken_text: str | None) -> float:
    if not spoken_text:
        return 25.0
    words = max(1, len(spoken_text.split()))
    return min(25.0, max(6.0, words * 0.85 + 6.0))


def process_batch_result_item(
    item: dict,
    fallback_key: str | None,
    out_dir: Path,
    fmt: str,
    spoken_by_hash: dict[str, str] | None = None,
    delete_on_failure: bool = False,
) -> tuple[bool, int, bool, str]:
    """
    Decode, clean, and encode one batch response item.
    Returns (ok, output_bytes, trimmed_static, label_or_error).
    """
    clip_hash = (
        item.get("key")
        or (item.get("metadata") or {}).get("key")
        or fallback_key
    )
    if not clip_hash:
        return False, 0, False, "missing key/hash"

    out_path = out_dir / f"{clip_hash}.{fmt}"

    def fail(msg: str) -> tuple[bool, int, bool, str]:
        if delete_on_failure:
            out_path.unlink(missing_ok=True)
        return False, 0, False, msg

    if item.get("error"):
        return fail(f"{clip_hash[:10]}: {str(item['error'])[:180]}")

    resp_obj = item.get("response") if isinstance(item.get("response"), dict) else item
    extracted = extract_pcm_from_response(resp_obj)
    if extracted is None:
        return fail(f"{clip_hash[:10]}: empty audio response")

    pcm, sample_rate = extracted
    pcm, trimmed_burst = clean_tts_pcm(pcm, sample_rate)
    duration_sec = (len(pcm) // 2) / max(1, sample_rate)
    spoken = (spoken_by_hash or {}).get(clip_hash)
    max_dur = max_expected_duration_sec(spoken)
    if duration_sec > max_dur:
        return fail(
            f"{clip_hash[:10]}: runaway audio ({duration_sec:.1f}s > {max_dur:.1f}s max) — re-run to regenerate"
        )
    if is_swallowed_pcm(pcm, sample_rate):
        return fail(f"{clip_hash[:10]}: audio swallowed/too quiet — re-run to regenerate")
    encode_audio(pcm, sample_rate, out_path, fmt)
    return True, out_path.stat().st_size, trimmed_burst, clip_hash


def run_batch_mode(
    api_key: str,
    args: argparse.Namespace,
    pending: list[tuple[dict, Path]],
    skipped: int,
) -> int:
    batch_name: str | None = None
    ordered_keys: list[str] = []
    out_fmt = args.format

    if args.batch_resume is not None:
        saved: dict = {}
        if BATCH_STATE_FILE.exists():
            try:
                saved = json.loads(BATCH_STATE_FILE.read_text(encoding="utf-8"))
            except Exception:
                saved = {}
        batch_name = args.batch_resume if args.batch_resume != "__AUTO__" else saved.get("batch_name")
        ordered_keys = saved.get("keys") or []
        if not args.format_explicit and saved.get("format"):
            out_fmt = str(saved["format"])
        if not batch_name:
            print(
                f"ERROR: No saved batch job found at {BATCH_STATE_FILE}.\n"
                "Submit a new batch job with:  python3 scripts/generate_qaida_audio.py --batch\n"
                "Or specify a batch ID:        python3 scripts/generate_qaida_audio.py --batch-resume batches/<id>",
                file=sys.stderr,
            )
            return 1
        print(f"Resuming Gemini Batch job: {batch_name} (format={out_fmt})")
    else:
        if not pending:
            print("Nothing to do — all selected clips are already generated!")
            return 0
        lines = []
        ordered_keys = []
        spoken_by_hash: dict[str, str] = {}
        for entry, _ in pending:
            clip_hash = entry["hash"]
            spoken = tts_text_for_entry(entry)
            clip_lang = str(entry.get("lang") or "ur-PK")
            ordered_keys.append(clip_hash)
            spoken_by_hash[clip_hash] = spoken
            lines.append(
                json.dumps(
                    {
                        "key": clip_hash,
                        "request": build_tts_request_payload(
                            args.voice, spoken, lang=clip_lang, model=args.model
                        ),
                    },
                    ensure_ascii=False,
                )
            )
        jsonl_bytes = ("\n".join(lines) + "\n").encode("utf-8")
        display_name = f"bilingual-stories-{len(pending)}-clips"

        print(f"Uploading batch JSONL ({len(pending)} clip(s), {len(jsonl_bytes) / 1024:.1f} KB)...")
        file_name = upload_jsonl_for_batch(api_key, jsonl_bytes, display_name)
        print(f"Uploaded input file: {file_name}")

        batch_models_to_try = [args.model, *getattr(args, "fallback_models", [])]
        batch_name = None
        last_batch_err: Exception | None = None
        for candidate_model in batch_models_to_try:
            print(f"Submitting Gemini Batch API job on model={candidate_model} (50% cost, async)...")
            try:
                batch_name = submit_batch_job(api_key, candidate_model, file_name, display_name)
                args.model = candidate_model
                break
            except BatchUnsupportedError as err:
                last_batch_err = err
                print(
                    f"WARNING: Batch API rejected model '{candidate_model}' (HTTP 404); "
                    "checking next batch-capable TTS model...",
                    file=sys.stderr,
                )
        if not batch_name:
            raise RuntimeError(
                f"No available Gemini TTS model accepted batchGenerateContent. Last error: {last_batch_err}"
            )
        BATCH_STATE_FILE.write_text(
            json.dumps(
                {
                    "batch_name": batch_name,
                    "input_file": file_name,
                    "model": args.model,
                    "voice": args.voice,
                    "format": out_fmt,
                    "count": len(ordered_keys),
                    "keys": ordered_keys,
                    "submitted_at": time.strftime("%Y-%m-%d %H:%M:%S"),
                },
                indent=2,
            ),
            encoding="utf-8",
        )
        print(f"Batch job created: {batch_name}")
        print(f"Saved job state to: {BATCH_STATE_FILE} (gitignored)")
        if args.batch_no_wait:
            print("\nYou can check progress & download anytime with:")
            print("  python3 scripts/generate_qaida_audio.py --batch-resume")
            return 0

    print("Polling batch status (safe to press Ctrl+C anytime and resume later with --batch-resume)...")
    while True:
        status = get_batch_status(api_key, batch_name)
        state, responses_file, inlined, progress_text = extract_batch_state_and_output(status)
        now = time.strftime("%H:%M:%S")
        print(f"  [{now}] {state}{progress_text}", flush=True)

        if state in ("BATCH_STATE_SUCCEEDED", "JOB_STATE_SUCCEEDED", "STATE_SUCCEEDED") or (status.get("done") and not status.get("error")):
            break
        if state in (
            "BATCH_STATE_FAILED", "JOB_STATE_FAILED", "STATE_FAILED",
            "BATCH_STATE_CANCELLED", "JOB_STATE_CANCELLED", "STATE_CANCELLED",
            "BATCH_STATE_EXPIRED", "JOB_STATE_EXPIRED", "STATE_EXPIRED",
        ) or status.get("error"):
            err_detail = status.get("error") or status
            print(f"ERROR: Batch job ended in {state}: {str(err_detail)[:500]}", file=sys.stderr)
            return 1
        time.sleep(max(5.0, args.poll_interval))

    generated = 0
    trimmed_count = 0
    total_bytes = 0
    failed_items: list[str] = []

    manifest_spoken: dict[str, str] = {}
    if args.manifest.exists():
        try:
            m_data = json.loads(args.manifest.read_text(encoding="utf-8"))
            for e in m_data.get("entries", []):
                if "hash" in e:
                    manifest_spoken[e["hash"]] = tts_text_for_entry(e)
        except Exception:
            pass

    if responses_file:
        with tempfile.NamedTemporaryFile(suffix=".jsonl", delete=False) as tf:
            tmp_jsonl = Path(tf.name)
        try:
            print(f"Downloading results from {responses_file}...")
            download_batch_responses_file(api_key, responses_file, tmp_jsonl)
            print("Decoding, cleaning tail static, and encoding audio clips...")
            with tmp_jsonl.open("r", encoding="utf-8") as fh:
                for line_idx, raw_line in enumerate(fh):
                    line = raw_line.strip()
                    if not line:
                        continue
                    item = json.loads(line)
                    fb_key = ordered_keys[line_idx] if line_idx < len(ordered_keys) else None
                    ok, size, trimmed, msg = process_batch_result_item(
                        item,
                        fb_key,
                        args.out,
                        out_fmt,
                        spoken_by_hash=manifest_spoken,
                        delete_on_failure=args.force,
                    )
                    if ok:
                        generated += 1
                        total_bytes += size
                        if trimmed:
                            trimmed_count += 1
                        if generated % 50 == 0:
                            print(f"  Encoded {generated} clips ({total_bytes / (1024 * 1024):.2f} MB)...", flush=True)
                    else:
                        failed_items.append(msg)
        finally:
            tmp_jsonl.unlink(missing_ok=True)
    elif inlined is not None:
        for line_idx, item in enumerate(inlined):
            fb_key = ordered_keys[line_idx] if line_idx < len(ordered_keys) else None
            ok, size, trimmed, msg = process_batch_result_item(
                item,
                fb_key,
                args.out,
                out_fmt,
                spoken_by_hash=manifest_spoken,
                delete_on_failure=args.force,
            )
            if ok:
                generated += 1
                total_bytes += size
                if trimmed:
                    trimmed_count += 1
            else:
                failed_items.append(msg)
    else:
        print(f"ERROR: Batch succeeded but no responsesFile or inlinedResponses found: {str(status)[:400]}", file=sys.stderr)
        return 1

    print(
        f"\nBatch complete! Encoded {generated} new clip(s) ({total_bytes / (1024 * 1024):.2f} MB), "
        f"cleaned static tail on {trimmed_count}, skipped {skipped}, failed {len(failed_items)}."
    )
    if failed_items:
        for msg in failed_items[:10]:
            print(f"  FAILED: {msg}")
        if len(failed_items) > 10:
            print(f"  ... and {len(failed_items) - 10} more")
        print("Re-run with --batch (or normal mode) to retry only the missing clips.")
        return 1

    BATCH_STATE_FILE.unlink(missing_ok=True)
    return 0


def find_existing_clip(out_dir: Path, clip_hash: str) -> Path | None:
    """Return an existing non-empty bundled clip in any supported format, if present."""
    for ext in SUPPORTED_EXTS:
        candidate = out_dir / f"{clip_hash}{ext}"
        if candidate.exists() and candidate.stat().st_size > 128:
            return candidate
    return None


def clip_has_abrupt_ending(clip_path: Path, clip_hash: str) -> bool:
    """Detect clips whose final word/consonant was cut off abruptly by an older trimmer."""
    # Known legacy over-trimmed 'ثَ، بَحث' clip (lost its soft final '-s' fricative)
    if clip_hash.lower().startswith("2d6f921376") and clip_path.stat().st_size == 6170:
        return True
    if not shutil.which("ffmpeg"):
        return False
    try:
        import array
        import math

        res = subprocess.run(
            [
                "ffmpeg", "-v", "error", "-i", str(clip_path),
                "-f", "s16le", "-acodec", "pcm_s16le", "-ar", "24000", "-ac", "1", "pipe:1",
            ],
            capture_output=True,
            check=True,
        )
        samples = array.array("h")
        samples.frombytes(res.stdout[: len(res.stdout) & ~1])
        if sys.byteorder != "little":
            samples.byteswap()
        n = len(samples)
        f15 = int(24000 * 0.015)
        if n < f15 * 4:
            return False

        def frame_rms(start: int, end: int) -> float:
            seg = samples[max(0, start) : max(0, end)]
            if not seg:
                return 0.0
            return math.sqrt(sum(s * s for s in seg) / len(seg))

        r1 = frame_rms(n - f15, n)
        r2 = frame_rms(n - 2 * f15, n - f15)
        r3 = frame_rms(n - 3 * f15, n - 2 * f15)
        return r2 >= 2400 or (r3 >= 3000 and r2 >= 1800) or r1 >= 1500
    except Exception:
        return False


def refresh_manifest_via_gradle() -> bool:
    gradlew = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
    if not gradlew.exists():
        print(f"WARNING: Gradle wrapper not found at {gradlew}; using existing manifest.", file=sys.stderr)
        return False
    cmd = [
        str(gradlew),
        ":app:testDebugUnitTest",
        "--tests",
        "com.example.QaidaAudioManifestExporterTest",
    ]
    print("Refreshing manifest from Kotlin curriculum via Gradle...")
    res = subprocess.run(cmd, cwd=str(ROOT))
    if res.returncode != 0:
        print("WARNING: Gradle manifest refresh failed; continuing with existing manifest.", file=sys.stderr)
        return False
    return True


def main() -> int:
    parser = argparse.ArgumentParser(description="Generate bundled Gemini audio clips for English Urdu Stories for Kids.")
    parser.add_argument("--manifest", type=Path, default=DEFAULT_MANIFEST)
    parser.add_argument("--out", type=Path, default=DEFAULT_OUTPUT_DIR)
    parser.add_argument(
        "--model",
        default=DEFAULT_MODEL,
        help=f"Gemini TTS model ID (default: {DEFAULT_MODEL}; fast/cheaper option: gemini-3.8-flash-lite-tts)",
    )
    parser.add_argument("--voice", default=DEFAULT_VOICE)
    parser.add_argument("--format", choices=["m4a", "ogg", "wav"], default=None,
                        help="Output format (m4a = AAC 48kbps, universal on Android 7+; ogg = Opus 24kbps)")
    parser.add_argument("--category", action="append", default=None,
                        help="Only generate matching category (repeatable, e.g. --category praise --category letters)")
    parser.add_argument("--hash", action="append", dest="hashes", default=None,
                        help="Only generate clips matching hash prefix (repeatable)")
    parser.add_argument("--limit", type=int, default=0,
                        help="Max number of NEW clips to generate in this run (0 = all)")
    parser.add_argument("--delay", type=float, default=0.5,
                        help="Seconds to pause between synchronous API calls to stay polite with rate limits")
    parser.add_argument("--force", action="store_true",
                        help="Re-generate clips even if an audio file already exists for that hash")
    parser.add_argument("--recheck-clipped", action="store_true",
                        help="Also queue existing clips whose waveform ends abruptly (old over-trimming)")
    parser.add_argument("--refresh", action="store_true",
                        help="Re-export scripts/qaida_audio_manifest.json from the app curriculum via Gradle first")
    parser.add_argument("--prune", action="store_true",
                        help="Delete audio files in --out whose hash is no longer in the manifest")
    parser.add_argument("--dry-run", action="store_true",
                        help="List what would be generated without calling Gemini")
    parser.add_argument("--batch", action="store_true",
                        help="Submit all pending clips as ONE Gemini Batch API job (50%% cost, bypasses 100 RPD cap)")
    parser.add_argument("--batch-no-wait", action="store_true",
                        help="With --batch, submit the job and exit immediately (resume later with --batch-resume)")
    parser.add_argument("--batch-resume", nargs="?", const="__AUTO__", default=None, metavar="BATCH_NAME",
                        help="Poll & download a previously submitted Gemini Batch job (defaults to saved job)")
    parser.add_argument("--poll-interval", type=float, default=20.0,
                        help="Seconds between Batch API status checks (default: 20)")
    args = parser.parse_args()

    args.format_explicit = args.format is not None
    if args.format is None:
        args.format = "m4a"

    if args.refresh:
        refresh_manifest_via_gradle()

    if not args.manifest.exists():
        print(f"ERROR: Manifest not found at {args.manifest}", file=sys.stderr)
        return 1

    if args.format in ("m4a", "ogg") and not shutil.which("ffmpeg"):
        print(
            f"ERROR: ffmpeg is required for --format {args.format}.\n"
            "Install ffmpeg (e.g. 'brew install ffmpeg', 'winget install ffmpeg', or 'sudo apt install ffmpeg'),\n"
            "or run with '--format wav' (larger files, no ffmpeg needed).",
            file=sys.stderr,
        )
        return 1

    manifest = json.loads(args.manifest.read_text(encoding="utf-8"))
    all_entries = manifest.get("entries", [])
    valid_hashes = {e["hash"].lower() for e in all_entries if "hash" in e}

    if args.prune and args.out.exists():
        pruned = 0
        for p in args.out.iterdir():
            if p.is_file() and p.suffix.lower() in SUPPORTED_EXTS:
                if p.stem.lower() not in valid_hashes:
                    if args.dry_run:
                        print(f"  [would prune] {p.name}")
                    else:
                        p.unlink(missing_ok=True)
                    pruned += 1
        print(f"Orphaned clips {'found' if args.dry_run else 'pruned'}: {pruned}")

    entries = all_entries
    if args.category:
        wanted = set(args.category)
        entries = [e for e in entries if e.get("category") in wanted]
    if args.hashes:
        prefixes = tuple(h.lower() for h in args.hashes)
        entries = [e for e in entries if e.get("hash", "").lower().startswith(prefixes)]

    pending = []
    skipped = 0
    recheck_queued = 0
    for entry in entries:
        out_path = args.out / f"{entry['hash']}.{args.format}"
        existing = None if args.force else find_existing_clip(args.out, entry["hash"])
        if existing is not None and args.recheck_clipped and clip_has_abrupt_ending(existing, entry["hash"]):
            recheck_queued += 1
            existing = None
        if existing is not None:
            skipped += 1
        else:
            pending.append((entry, out_path))

    if args.limit > 0:
        pending = pending[: args.limit]

    print(f"Manifest entries selected: {len(entries)}")
    print(f"Already generated (skipped): {skipped}")
    if args.recheck_clipped:
        print(f"Re-queued from abrupt-tail scan: {recheck_queued}")
    mode_label = "BATCH API (50% cost)" if (args.batch or args.batch_resume is not None) else "sync"
    print(f"To generate now: {len(pending)}  (mode={mode_label}, model={args.model}, voice={args.voice}, format={args.format})")
    print(f"Output directory: {args.out}")

    if args.dry_run:
        for entry, out_path in pending[:15]:
            print(f"  [{entry.get('category', 'general')} / {entry.get('lang', 'ur-PK')}] {out_path.name}  <=  {tts_text_for_entry(entry)}")
        if len(pending) > 15:
            print(f"  ... and {len(pending) - 15} more")
        return 0

    api_key = load_api_key()
    if not api_key:
        print(
            "ERROR: GEMINI_API_KEY (or GEMINI_TTS_BATCH_KEY) is not set.\n"
            "Add GEMINI_TTS_BATCH_KEY in AI Studio Secrets or export GEMINI_API_KEY in your terminal:\n"
            "  macOS/Linux: export GEMINI_API_KEY=\"your_key\"\n"
            "  PowerShell:  $env:GEMINI_API_KEY=\"your_key\"",
            file=sys.stderr,
        )
        return 1

    args.fallback_models = []
    if args.batch_resume is None:
        args.model, args.fallback_models = resolve_tts_model(api_key, args.model)

    if args.batch or args.batch_resume is not None:
        return run_batch_mode(api_key, args, pending, skipped)

    return run_sync_mode(api_key, args, pending, skipped)


def run_sync_mode(
    api_key: str,
    args: argparse.Namespace,
    pending: list[tuple[dict, Path]],
    skipped: int,
) -> int:
    if not pending:
        print("Nothing to do — all selected clips are already generated!")
        return 0

    generated = 0
    failed = []
    total_bytes = 0
    stopped_by_quota = False
    for idx, (entry, out_path) in enumerate(pending, start=1):
        spoken = tts_text_for_entry(entry)
        label = f"[{idx}/{len(pending)}] ({entry.get('category', 'general')}) {spoken[:40]}"
        print(f"{label} ... ", end="", flush=True)
        try:
            clip_lang = str(entry.get("lang") or "ur-PK")
            pcm, sample_rate = synthesize_pcm(api_key, args.model, args.voice, spoken, lang=clip_lang)
            pcm, trimmed_burst = clean_tts_pcm(pcm, sample_rate)
            encode_audio(pcm, sample_rate, out_path, args.format)
            size = out_path.stat().st_size
            total_bytes += size
            generated += 1
            note = " [trimmed static tail]" if trimmed_burst else ""
            print(f"OK ({size / 1024:.1f} KB){note}")
        except QuotaExhaustedError as err:
            print(f"STOPPED (Quota exhausted: {err})")
            failed.append((entry["hash"], spoken, str(err)))
            stopped_by_quota = True
            break
        except Exception as err:
            print(f"FAILED ({err})")
            failed.append((entry["hash"], spoken, str(err)))
        if idx < len(pending) and args.delay > 0:
            time.sleep(args.delay)

    print(f"\nDone! Generated {generated} new clip(s) ({total_bytes / (1024 * 1024):.2f} MB), skipped {skipped}, failed {len(failed)}.")
    if stopped_by_quota:
        print(
            "\nStopped early because your Gemini API key hit its synchronous daily request cap (RPD).\n"
            "Any clips generated so far are saved! You can re-run later or try another TTS model:\n"
            "  python3 scripts/generate_qaida_audio.py --model gemini-3.8-flash-lite-tts"
        )
        return 2
    if failed:
        print("Re-run the same command to retry only the failed clips.")
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
