# English Urdu Stories for Kids

An illustrated, offline-first **bilingual English & Urdu storybook** Android app built with Kotlin and Jetpack Compose (Material 3) for young readers. Features **19 handcrafted Classic, Family & Islamic stories**, authentic **Mehr Nastaliq** Urdu typography, bundled offline **Gemini TTS** narration, interactive vocabulary & word-origin cards, post-story activities, and PIN-protected Parent Controls.

## Features

### 1. Bilingual Story Library (19 Offline Stories)
- **10 General & Family Stories** (e.g., *Three Homes in One Heart*, *The Thirsty Crow*, *The Greedy Dog*, *Unity Is Strength*, *The Lion and the Mouse*, *The Truthful Boy*, *The Ant and the Dove*, *The Honest Woodcutter*, and more).
- **9 Islamic Stories** (e.g., *Starting with Bismillah*, *Saying Alhamdulillah*, *Kindness to a Thirsty Dog*, *Prophet Yunus & the Whale*, *Prophet Nuh's Ark*, *The Spring of Zamzam*, *Helping Parents*, and more).
- **Instant Category & Language Switching**: Filter between **All**, **General**, and **Islamic** stories, and read in **Both (English + Urdu)**, **English Only**, or **Urdu Only** mode.
- **Optional Aerab (`اِعراب`) Toggle**: Show or hide Urdu short-vowel diacritics while reading in Urdu or Bilingual mode.

### 2. Illustrated Page-by-Page Story Reader
- Custom watercolor illustrations for every story scene.
- **Full Story Read-Aloud** with synchronized page highlighting, adjustable speed (**Slow**, **Normal**, **Fast**), and tap-to-hear narration on every English line, Urdu line, and illustration.
- **Moral of the Story** page at the end of every tale.

### 3. Interactive Word Learning & Post-Story Activities
- **Story Vocabulary Cards**: Expandable 3-tab learning cards (**Origin**, **Letters**, **Example**) with tappable English A–Z and Urdu letter tiles, audio pronunciation, and personal bookmarking (**Saved Words**).
- **Match the Words Mini-Game**: Connect English and Urdu story words with instant audio feedback.
- **Story Quiz**: Bilingual comprehension check with star rewards and praise audio.
- **Talk Together**: Parent–child reflection questions with read-aloud narration.

### 4. Offline-First Audio Architecture
- **100% Offline Built-In Stories**: Pre-generated **Gemini TTS (`Aoede` voice)** `.m4a` clips are bundled directly inside `app/src/main/assets/qaida_audio/` for the built-in stories, vocabulary words, example sentences, word origins, letters, quiz prompts, Talk Together prompts, and praise—playing instantly offline with zero network calls.
- **On-Device Fallback**: Any unbundled phrase gracefully falls back to on-device Android Text-to-Speech (`en-US` / `ur-PK`).
- **Optional "Today's New Story" (Parent BYOK)**: Parents can optionally add their own Gemini API key in Parent Controls to create fresh kid-safe bilingual stories on demand. Newly generated stories use the parent's key for story text, cached Gemini TTS audio, and optional modest watercolor scene drawings (strictly kid-safe, never depicting Prophets or God, displayed completely unobstructed with a parent-only redraw option at the bottom of the story).

### 5. Parent Controls & Kid-Safety
All parent settings live inside a **PIN-protected** dialog (with optional Biometric unlock):
- **Bring-Your-Own-Key (BYOK) Gemini Setup**: No developer API key is bundled in the APK. Parent keys are encrypted at rest with **Android Keystore (`AES/GCM/NoPadding`)**, excluded from cloud backup (`backup_rules.xml` & `data_extraction_rules.xml`), and sent exclusively in the `x-goog-api-key` HTTP header.
- **Parent PIN**: 4–8 digit PIN stored as a salted `PBKDF2WithHmacSHA256` hash with lockout protection.
- **Reading Stats & Cache Management**: View stories read, stars earned, saved words, toggle AI voice/drawings, and clear cached AI-story media at any time.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material Design 3 (M3), **Mehr Nastaliq Web v2.0** (Urdu) & **Nunito** (English) bundled fonts
- **Architecture**: MVVM (`StoriesViewModel`, `StateFlow`, `collectAsStateWithLifecycle`)
- **Media & Images**: Coil Compose, Android `MediaPlayer`, `AudioTrack`, and `TextToSpeech`
- **Persistence**: DataStore Preferences (progress, saved words, reading settings) and Android Keystore-encrypted `SharedPreferences` (parent PIN & optional BYOK key)
- **Testing**: JUnit 4, Kotlinx Coroutines Test, Robolectric

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt              # Top-level scaffold, top bar & story shell
├── audio/                       # Bundled .m4a player, UnifiedSpeechPlayer, Gemini BYOK client, TTS cache & Urdu vocalizer
├── data/                        # 19 bilingual stories, word origins, models, DataStore progress & encrypted parent store
└── ui/
    ├── StoriesViewModel.kt      # Central state, playback sequencing, quiz/vocab logic & parent actions
    ├── components/              # Top bar, Parent Controls dialog, biometric auth & RTL/Nastaliq helpers
    ├── screens/                 # Story library, page-by-page reader, vocab cards, activities & illustrations
    └── theme/                   # Material 3 color schemes, typography & shapes
```

## Running Locally & Building for Release

**Prerequisites:** [Android Studio](https://developer.android.com/studio) (AGP 9.x / JDK 11+)

1. Open the project root in Android Studio and let Gradle sync (no `.env` or `google-services.json` is required).
2. **Debug run:** Click **Run (▶)** on an emulator or device (`minSdk 24`, `targetSdk 36`).
3. **Signed Release APK / App Bundle:**
   - Open **Build → Generate Signed App Bundle / APK…**, choose **Android App Bundle** (for Google Play) or **APK**, select your `.jks` keystore, choose the **`release`** build variant, and click **Finish**.
   - Or via CLI/CI: export `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` (alias `upload`), then run `./gradlew :app:bundleRelease` or `./gradlew :app:assembleRelease`.

### Running Tests & Manifest Audit

```bash
./gradlew :app:testDebugUnitTest
```

`QaidaAudioManifestExporterTest` automatically regenerates `scripts/qaida_audio_manifest.json` from the Kotlin curriculum and prints an `AUDIO_AUDIT` summary verifying bundled `.m4a` coverage.

### Regenerating or Updating Bundled Offline Audio

- **GitHub Actions (Recommended):** Add `GEMINI_API_KEY` in GitHub **Settings → Secrets and variables → Actions**, then run **Actions → Bundle Offline Story Audio (Gemini Batch TTS)** (uses `gemini-3.8-flash-tts` via Gemini Batch API at 50% cost and commits new `.m4a` clips automatically).
- **Local Terminal:** See [`scripts/README.md`](scripts/README.md) for Python/ffmpeg usage.

## Permissions Used

- `INTERNET` — Used strictly when a parent adds their own Gemini API key to generate a new story ("Today's New Story") and stream/cache its narration. All 19 built-in stories work 100% offline.
- `USE_BIOMETRIC` — Optional convenience unlock for Parent Controls.

## Typography & Licenses

- **Mehr Nastaliq Web (v2.0)** (`app/src/main/res/font/mehr_nastaliq_web.ttf`) — Used for Urdu script across the app. Calligraphy by **Nasrullah Mher**, OpenType development by **M. Zeeshan Nasar** ([Mehr Type](https://mehrtype.blogspot.com/)) in collaboration with the **Center for Speech and Language Technologies (CSaLT), Information Technology University (ITU), Lahore, Pakistan**. Licensed under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).
- **Nunito** (`app/src/main/res/font/nunito.ttf`) — Used for English UI labels and story text, licensed under the SIL Open Font License 1.1.
