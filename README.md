# Urdu Qaida (اُردو قاعدہ)

An interactive, RTL-first **Urdu Qaida** Android app built with Kotlin and Jetpack Compose (Material 3) for young learners (Grade 1–2 foundational Urdu curriculum). Features Nastaleeq typography, offline-first phonics and practice, a calligraphy tracing slate, moral stories with comprehension checks, interactive quiz games, a kid-safe **Gup Shup** chat tutor, and PIN-protected parent controls.

## Features

### 1. Home (`گھر`)
- Welcoming Urdu Nastaleeq dashboard featuring **Mithu** the mascot, daily word highlight, star milestones, and quick progress tracking (letters learned, traced letters, and words built).
- Adaptive layout supporting phones, foldables, and tablets (`NavigationBar` on compact screens, `NavigationRail` on expanded screens).

### 2. Letters & Sounds (`حروف`)
- **Alphabet Board (`حروفِ تہجی`)**: Full Urdu letter board and detail cards with phonics audio, initial/medial/final half-shapes, letter families, and Qaida vocabulary words.
- **Sounds (`بھاری، حرکات و عِلّت`)**: Dedicated interactive practice for aspirated *Bhaari* letters (`بھ`, `پھ`, etc.), *Harkaat* (short vowels / diacritics), and long vowels (*Huroof-e-Illat*).

### 3. Reading (`پڑھیں`)
- **Word Building (`جوڑ توڑ`)**: Switch between *Jorh* (join letters to build a word) and *Torh* (break a word into its ordered letters) with hints and audio playback.
- **Sentences (`جملے`)**: Short, vocalized Urdu sentences with English translations (LTR-aligned punctuation) and read-tracking.
- **Moral Stories (`کہانیاں`)**: Multi-line stories with full playback, story morals, and end-of-story comprehension questions with an animated **Shabash (`شاباش!`)** star celebration on correct answers.

### 4. Basics Library (`خزانہ`)
- Contiguous reference library covering Urdu **Counting 1–20**, **Shapes**, **Colors**, **Days of the Week**, **Themed Vocabulary**, **Word Pairs & Rhyme Families**, and **Good Manners (`آداب`)**.

### 5. Practice & Gup Shup (`مشق`)
- **Interactive Games (`کھیل اور مشق`)**: Listen-and-pick quizzes, memory match, category sort, cloze fill-in-the-blank, sentence builder, count-and-pick, and more.
- **Gup Shup (`گپ شپ • بولنے اور لکھنے کی مشق`)**: RTL chat and speaking practice powered offline by a built-in Urdu engine, or optionally upgraded with a parent's own Gemini API key. Includes whole-word kid-safety filtering on inputs and outputs to reduce false positives.

### 6. Calligraphy Tracing Slate (`لکھائی کی تختی`)
- Full-screen slanted *Qalam* (calligraphy nib) and simple marker tracing canvas with optional guide overlays, undo, clear, audio playback, and completion stars.

## Voice, Caching & Offline-First Design

- **Bundled-First Static Lessons**: Pre-generated Gemini `Aoede` clips placed in `app/src/main/assets/qaida_audio/` always play **first** (0 ms, offline, 0 tokens) for all static lessons, stories, games, and `"شاباش!"`—even with no API key or with Device TTS selected.
- **Offline Core**: Every unbundled or fallback phrase also works completely offline using on-device Android Text-to-Speech (TTS).
- **Exclusive Live/Unbundled Voice Mode**: For dynamic speech (such as **Gup Shup** replies) or any unbundled clip, parents choose strictly between **Device TTS** or **Gemini AI Voice** (never both silently burning tokens).
- **Persistent Two-Tier Audio Cache**: When Gemini AI voice is enabled for dynamic speech, synthesized clips are cached in memory (24 MB LRU) and persistently on device disk (80 MB LRU under `cacheDir/gemini_tts_cache/`), keeping API usage conservative across app restarts.

## Parent Controls & Security

All parent settings live inside a **PIN-protected** dialog (always rendered LTR English for smooth key/PIN entry):
- **Bring-Your-Own-Key (BYOK) Gemini Setup**: No developer API key is bundled in the app or APK. Parents can optionally enter their own Gemini API key, which is:
  - Encrypted at rest with **Android Keystore (`AES/GCM/NoPadding`)**
  - Excluded from Android cloud backup and device transfer (`backup_rules.xml` & `data_extraction_rules.xml`)
  - Sent exclusively via the `x-goog-api-key` HTTP header (never in URLs or logs)
- **Parent PIN Protection**: 4–8 digit PIN stored as a salted `PBKDF2WithHmacSHA256` hash with attempt limiting and temporary lockout. Biometric authentication support is available where supported by the device.
- **Daily App Screen Timer**: Parents can set a daily foreground usage limit (presets: Off, 15, 30, 45, 60 min), monitor time used, and reset today's timer at any time. When time is up, a calm break screen pauses audio and prompts for parent unlock.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material Design 3 (M3), **Mehr Nastaliq Web v2.0** (Urdu) & **Nunito** (English) bundled fonts
- **Architecture**: MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`)
- **Navigation**: Jetpack Navigation Compose (5-tab hub + full-screen Tracing Slate)
- **Persistence**: `SharedPreferences` (progress, timer, Android Keystore-encrypted BYOK config) and DataStore Preferences
- **Testing**: JUnit 4, Kotlinx Coroutines Test, Robolectric

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt              # 5-tab adaptive shell, lifecycle timer hook & overlays
├── audio/                       # Gemini BYOK REST client, 2-tier TTS cache, offline Urdu engine, pronunciation & voice recorder
├── data/                        # Curriculum repositories, progress store, daily timer store & encrypted key/PIN store
└── ui/
    ├── QaidaViewModel.kt        # Central state & business logic
    ├── components/              # Gup Shup chat, Parent settings dialog, break overlay, games & RTL helpers
    ├── screens/                 # Home, Letters & Sounds, Reading, Library, Practice & Tracing screens
    └── theme/                   # Material 3 color schemes, typography & shapes
```

## Running Locally & Building a Signed APK

**Prerequisites:** [Android Studio](https://developer.android.com/studio) (AGP 9.x / JDK 11+)

1. Open the exported project root folder in Android Studio and let Gradle sync (no `google-services.json` or `.env` key is required; `googleServices.missing.passthrough=true` is already enabled).
2. **Debug run:** Click **Run (▶)** on an emulator or device (`minSdk 24`, `targetSdk 36`, `versionCode 31`).
3. **Signed Release APK / Play Store Bundle (minimal effort):**
   - **Recommended (Android Studio UI):** Open **Build → Generate Signed App Bundle / APK…**, choose **APK** (for direct install) or **Android App Bundle** (for Play Store), select your `.jks` keystore (or click **Create new…**), pick the **`release`** build variant, and click **Finish**. Android Studio signs the output directly without modifying `app/build.gradle.kts`.
   - **Or CLI / CI:** Export `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` (alias `upload`), then run `./gradlew :app:assembleRelease` or `./gradlew :app:bundleRelease`.
4. **Keystores & security:** Keystores (`debug.keystore`, `*.jks`) and `local.properties` stay excluded from Git. All static offline audio (1,017 `.m4a` clips) is already bundled in `app/src/main/assets/qaida_audio/`.
5. *(Optional)* Parents can enter their own Gemini API key inside the app's **Parent Settings** dialog (encrypted at rest via Android Keystore).

### Running Tests

```bash
./gradlew :app:testDebugUnitTest
```

### Bundled Offline Audio (Build Voices Inside Android Studio)

Static Urdu lessons, stories, games, and `"شاباش!"` can be pre-generated once with your own Gemini API key (`Aoede` voice) and committed into `app/src/main/assets/qaida_audio/` so they play instantly offline with **0 tokens** while keeping live Gemini for **Gup Shup chat**.

**You do not need to install Gradle separately** — Android Studio already includes it, and `scripts/qaida_audio_manifest.json` is already kept up to date in the repo.

#### Prerequisites
- **Python 3.9+** (standard library only — no `pip install` needed)
- **ffmpeg** (compresses audio into tiny `.m4a` files; optional if you pass `--format wav`):
  - macOS: `brew install ffmpeg`
  - Windows: `winget install ffmpeg`
  - Ubuntu/Debian: `sudo apt install ffmpeg`
- Your own **Gemini API key** (kept only in your terminal environment — never committed to Git)

#### Step 1 (Only when lessons change): Refresh the Sound Manifest
If you added or edited Urdu text in the Kotlin curriculum:
- **Inside Android Studio (Windows, macOS, or Linux):** Open `app/src/test/java/com/example/QaidaAudioManifestExporterTest.kt` and click the green **Run (▶)** button next to the class name. Android Studio runs its built-in Gradle and updates `scripts/qaida_audio_manifest.json`.
- **Or on macOS / Linux terminal:** Pass `--refresh` to the Python command below (which runs `./gradlew` automatically; Windows users should use the green **Run (▶)** button in Android Studio since this repo does not include `gradlew.bat`).

#### Step 2: Generate the Voices in Android Studio's Terminal
Open the **Terminal** tab at the bottom of Android Studio and run:

- **macOS / Linux:**
  ```bash
  export GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
  python3 scripts/generate_qaida_audio.py --dry-run        # preview count (0 API calls)
  python3 scripts/generate_qaida_audio.py --limit 5        # quick sync test of 5 clips
  python3 scripts/generate_qaida_audio.py --batch          # RECOMMENDED: generate ALL remaining clips in 1 Batch API job (50% cost, bypasses 100 RPD cap)
  ```

- **Windows (PowerShell):**
  ```powershell
  $env:GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
  python3 scripts/generate_qaida_audio.py --dry-run        # preview count (0 API calls)
  python3 scripts/generate_qaida_audio.py --limit 5        # quick sync test of 5 clips
  python3 scripts/generate_qaida_audio.py --batch          # RECOMMENDED: generate ALL remaining clips in 1 Batch API job (50% cost, bypasses 100 RPD cap)
  ```

- **Resuming a Batch Job:** You can press `Ctrl+C` (or pass `--batch-no-wait`) after submitting, then come back anytime and run `python3 scripts/generate_qaida_audio.py --batch-resume` to download, clean, and encode all finished `.m4a` clips automatically.

#### Useful Options & Updating Later
- **Resumable:** Already-generated files in `app/src/main/assets/qaida_audio/` are skipped automatically, so if you add new lessons later, re-running only generates missing or new clips (pass `--force` to regenerate existing clips).
- **Models & Formats:** Defaults to `gemini-3.8-flash-tts` and `.m4a` (AAC 32 kbps) with automatic end-of-clip static-burst trimming; use `--model gemini-3.8-flash-lite-tts`, `--format ogg` (Opus 24 kbps), or `--format wav` (no `ffmpeg` needed) if desired.
- **Categories & Cleanup:** Filter with `--category praise --category letters`, or pass `--prune` to remove audio files whose phrases were removed or edited.
- **Sync back:** Commit and push `app/src/main/assets/qaida_audio/` (and `scripts/qaida_audio_manifest.json` if refreshed) to GitHub — **never** commit your API key — then sync in AI Studio or rebuild in Android Studio. See [`scripts/README.md`](scripts/README.md) for the script reference.

## Permissions Used

- `INTERNET` — Used only when a parent explicitly configures their own Gemini API key for Gup Shup chat or Gemini AI voice.
- `RECORD_AUDIO` — Requested at runtime only when a user taps the microphone for voice practice in Gup Shup.
- `USE_BIOMETRIC` — Optional convenience unlock for parent settings.

## Typography & Licenses

- **Mehr Nastaliq Web (v2.0)** (`app/src/main/res/font/mehr_nastaliq_web.ttf`) — Used for Urdu script across the app. Calligraphy by **Nasrullah Mher**, OpenType development by **M. Zeeshan Nasar** ([Mehr Type](https://mehrtype.blogspot.com/)) in collaboration with the **Center for Speech and Language Technologies (CSaLT), Information Technology University (ITU), Lahore, Pakistan**. Licensed under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).
- **Nunito** (`app/src/main/res/font/nunito.ttf`) — Used for English UI labels and embedded Latin text inside Urdu strings, licensed under the SIL Open Font License 1.1.

