#!/usr/bin/env python3
"""
Assemble the self-contained Progressive Web App (PWA) static bundle from the
Android app's single source of truth (zero external dependencies — stdlib only).

Usage:
    python3 scripts/build_pwa.py --out pwa_dist

Works on GitHub Actions, Cloudflare Pages, Netlify, and local machines without
duplicating watercolor artwork, fonts, or Gemini voice clips in git.
"""

from __future__ import annotations

import argparse
import json
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PWA_SRC = ROOT / "pwa"
RES_DIR = ROOT / "app" / "src" / "main" / "res"
FONT_DIR = RES_DIR / "font"
AUDIO_DIR = ROOT / "app" / "src" / "main" / "assets" / "qaida_audio"

REQUIRED_FONTS = ("mehr_nastaliq_web.ttf", "nunito.ttf")
REQUIRED_ICONS = ("icon-192.png", "icon-512.png", "apple-touch-icon.png")


def collect_referenced_media(data: dict) -> tuple[set[str], set[str]]:
    images: set[str] = set()
    audios: set[str] = set()

    if data.get("heroImage"):
        images.add(data["heroImage"])

    for h in (data.get("praise") or {}).values():
        if h:
            audios.add(h)

    for h in (data.get("englishLetters") or {}).values():
        if h:
            audios.add(h)

    for item in data.get("urduLetters") or []:
        if item.get("audio"):
            audios.add(item["audio"])

    for story in data.get("stories") or []:
        if story.get("coverImage"):
            images.add(story["coverImage"])
        for k in ("titleAudioEn", "titleAudioUr"):
            if story.get(k):
                audios.add(story[k])

        for line in story.get("lines") or []:
            if line.get("image"):
                images.add(line["image"])
            for k in ("audioEn", "audioUr"):
                if line.get(k):
                    audios.add(line[k])

        moral = story.get("moral") or {}
        if moral.get("image"):
            images.add(moral["image"])
        for k in ("audioEn", "audioUr"):
            if moral.get(k):
                audios.add(moral[k])

        for vocab in story.get("vocabulary") or []:
            for k in (
                "audioEn",
                "audioUr",
                "exampleAudioEn",
                "exampleAudioUr",
                "originAudioEn",
                "originAudioUr",
            ):
                if vocab.get(k):
                    audios.add(vocab[k])

        quiz = story.get("quiz") or {}
        for k in ("promptAudioEn", "promptAudioUr"):
            if quiz.get(k):
                audios.add(quiz[k])

        spark = story.get("spark") or {}
        for k in ("questionAudioEn", "questionAudioUr"):
            if spark.get(k):
                audios.add(spark[k])
        for choice in spark.get("choices") or []:
            for k in ("reactionAudioEn", "reactionAudioUr"):
                if choice.get(k):
                    audios.add(choice[k])

    return images, audios


def index_drawables() -> dict[str, Path]:
    index: dict[str, Path] = {}
    if not RES_DIR.is_dir():
        return index
    for sub in sorted(RES_DIR.iterdir()):
        if sub.is_dir() and sub.name.startswith("drawable"):
            for f in sub.iterdir():
                if f.is_file() and f.name not in index:
                    index[f.name] = f
    return index


def build(out_dir: Path) -> None:
    stories_json = PWA_SRC / "data" / "stories.json"
    if not stories_json.is_file():
        sys.exit(
            f"ERROR: {stories_json} not found. Run "
            "'./gradlew :app:testDebugUnitTest --tests com.example.PwaDataExporterTest' first."
        )

    with stories_json.open("r", encoding="utf-8") as fh:
        data = json.load(fh)

    if out_dir.exists():
        shutil.rmtree(out_dir)
    shutil.copytree(PWA_SRC, out_dir)

    # GitHub Pages marker so files/folders are served verbatim
    (out_dir / ".nojekyll").write_text("", encoding="utf-8")

    images_out = out_dir / "images"
    fonts_out = out_dir / "fonts"
    audio_out = out_dir / "audio"
    images_out.mkdir(parents=True, exist_ok=True)
    fonts_out.mkdir(parents=True, exist_ok=True)
    audio_out.mkdir(parents=True, exist_ok=True)

    # Verify icons exist
    missing_icons = [ic for ic in REQUIRED_ICONS if not (out_dir / "icons" / ic).is_file()]
    if missing_icons:
        sys.exit(f"ERROR: Missing PWA icons in pwa/icons/: {missing_icons}")

    # Copy fonts
    missing_fonts = []
    for fname in REQUIRED_FONTS:
        src = FONT_DIR / fname
        if src.is_file():
            shutil.copy2(src, fonts_out / fname)
        else:
            missing_fonts.append(fname)
    if missing_fonts:
        sys.exit(f"ERROR: Missing fonts in {FONT_DIR}: {missing_fonts}")

    # Collect & copy images + audio referenced in stories.json
    images, audios = collect_referenced_media(data)
    drawable_map = index_drawables()

    missing_images = []
    for img_name in sorted(images):
        src = drawable_map.get(img_name)
        if src and src.is_file():
            shutil.copy2(src, images_out / img_name)
        else:
            missing_images.append(img_name)

    missing_audio = []
    for h in sorted(audios):
        fname = f"{h}.m4a"
        src = AUDIO_DIR / fname
        if src.is_file():
            shutil.copy2(src, audio_out / fname)
        else:
            missing_audio.append(fname)

    if missing_images:
        sys.exit(f"ERROR: Missing {len(missing_images)} images: {missing_images[:10]}")
    if missing_audio:
        sys.exit(f"ERROR: Missing {len(missing_audio)} audio clips: {missing_audio[:10]}")

    total_bytes = sum(p.stat().st_size for p in out_dir.rglob("*") if p.is_file())
    total_mb = total_bytes / (1024 * 1024)
    print(
        f"PWA built successfully -> {out_dir}\n"
        f"  Stories : {len(data.get('stories') or [])}\n"
        f"  Images  : {len(images)}\n"
        f"  Audio   : {len(audios)} clips\n"
        f"  Fonts   : {len(REQUIRED_FONTS)}\n"
        f"  Size    : {total_mb:.1f} MB"
    )


def main() -> None:
    parser = argparse.ArgumentParser(description="Build the Kids Stories PWA static bundle.")
    parser.add_argument(
        "--out",
        default=str(ROOT / "pwa_dist"),
        help="Output directory for the static PWA bundle (default: pwa_dist)",
    )
    args = parser.parse_args()
    build(Path(args.out).resolve())


if __name__ == "__main__":
    main()
