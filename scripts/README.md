# Bundled Offline Bilingual Stories Audio Generator

Generate all static English & Urdu audio clips for the **18 built-in stories** (titles, pages, morals, learning words, example sentences, word origins, quiz questions, Talk Together prompts, Urdu & English letters, and praise) **once** via the Gemini TTS Batch API (`Aoede` voice) and bundle them directly inside `app/src/main/assets/qaida_audio/`.

- **18 built-in stories & words:** play **100% offline** (bundled `.m4a` clips first, instant on-device TTS fallback, zero API calls).
- **Today's New Story:** connects online only when a parent adds their own personal Gemini API key in Parent Settings, and caches its generated clips locally.

## Option 1: Zero-Laptop Cloud Bundling (GitHub Actions)
1. Push/sync this project to GitHub from AI Studio.
2. In your GitHub repo (even from a phone browser), copy `scripts/bundle_audio.workflow.yml` into a new file at `.github/workflows/bundle_audio.yml` (GitHub blocks third-party GitHub Apps from pushing `.github/workflows/` files directly).
3. Open **Settings → Secrets and variables → Actions** and add **`GEMINI_API_KEY`**.
4. Open the **Actions** tab → **Bundle Offline Story Audio (Gemini Batch TTS)** → tap **Run workflow**.
5. GitHub Actions runs `python3 scripts/generate_qaida_audio.py --batch --prune` in the cloud and commits all `.m4a` clips directly into `app/src/main/assets/qaida_audio/`.
6. Pull/sync back in AI Studio — your app now has all 960 clips bundled offline with zero API keys in the APK.

## Option 2: Running Locally (Terminal)
Prerequisites: **Python 3.9+** and **ffmpeg**.
```bash
export GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
python3 scripts/generate_qaida_audio.py --refresh --dry-run
python3 scripts/generate_qaida_audio.py --batch --prune
```
*(You can safely press `Ctrl+C` or pass `--batch-no-wait` after submitting, then run `python3 scripts/generate_qaida_audio.py --batch-resume` to download, clean, and encode every clip automatically.)*

All clips are saved to `app/src/main/assets/qaida_audio/<sha256-hash>.m4a` using the exact runtime hash function from `GeminiTtsCache`.
