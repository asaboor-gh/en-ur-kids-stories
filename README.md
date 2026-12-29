# English Urdu Stories for Kids

An illustrated, offline-first **bilingual English & Urdu storybook** for young readers—available both as a **Progressive Web App (PWA)** (works on Android, iPhone, iPad, Chromebook & Desktop with no sideloading) and a native **Android App** built with Kotlin & Jetpack Compose.

---

## Use It Now (Web App / PWA — Recommended)

**[Open Live Storybook App → https://asaboor-gh.github.io/en-ur-kids-stories/](https://asaboor-gh.github.io/en-ur-kids-stories/)**

Works on **Android child accounts (Family Link)**, **Android 17+**, **iPhone/iPad**, **Chromebooks**, and **desktops**—no sideloading needed.

### Install to Home Screen & Enable Offline Mode
- **Android (Chrome):**
  1. Open [asaboor-gh.github.io/en-ur-kids-stories](https://asaboor-gh.github.io/en-ur-kids-stories/) in Chrome (make sure **⋮ → Desktop site** is unchecked).
  2. Tap **Install App** on the home banner (or tap **⋮ → Add to Home screen / Install app**).
  3. Open **Settings (⚙)** inside the app and tap **Save All Stories Offline** to cache all 19 stories, illustrations, and 1,213 voice clips for offline reading.
- **iPhone & iPad (Safari):**
  1. Open [asaboor-gh.github.io/en-ur-kids-stories](https://asaboor-gh.github.io/en-ur-kids-stories/) in Safari.
  2. Tap **Share** → **Add to Home Screen**.
  3. Open **Settings (⚙)** → **Save All Stories Offline**.
- **Desktop / Chromebook (Chrome or Edge):**
  - Click the **Install** icon in the address bar to run it as a standalone app.

### Download Native Android APK
- **[Download Latest Android APK (`English-Urdu-Stories-for-Kids.apk`)](https://github.com/asaboor-gh/en-ur-kids-stories/releases/latest)** — built and updated automatically on every Android commit with persistent signing so newer releases update smoothly in-place.
- **In-App Update Checker:** Inside the Android app, open **Parent Settings** (shield/cloud icon in the top bar) and tap **Check for Updates** to see if a newer GitHub Release is available and download it directly.

---

## Features

### 1. Bilingual Story Library (19 Built-In Offline Stories)
- **10 General & Family Tales** (*Three Homes in One Heart*, *The Thirsty Crow*, *The Greedy Dog*, *Unity Is Strength*, *The Lion and the Mouse*, *The Truthful Boy*, *The Ant and the Dove*, *The Honest Woodcutter*, and more).
- **9 Islamic Stories** (*Starting with Bismillah*, *Saying Alhamdulillah*, *Kindness to a Thirsty Dog*, *Prophet Yunus & the Whale*, *Prophet Nuh's Ark*, *The Spring of Zamzam*, *Helping Parents*, and more).
- **Instant Language & Category Switching**: Filter by **All**, **Islamic**, **Moral Tales**, or **Saved Words**, and read in **Both (`EN•اُ`)**, **English Only (`EN`)**, or **Urdu Only (`اُردو`)**.
- **Optional Aerab (`اعراب`)**: One-tap vowel diacritics toggle in the top bar for beginner Urdu readers.

### 2. Illustrated Page-by-Page Picture Book
- Custom watercolor illustrations with feathered edges on every scene.
- **Read to Me**: Synchronized full-story narration with automatic page turning, sentence highlighting, adjustable voice speed (**Slow**, **Normal**, **Fast**), and tap-to-hear on every sentence or illustration.
- **Calm Dark & Warm Cream Light Themes**: Matches automatically to device theme or toggles inside Settings.

### 3. Interactive Vocabulary, Spelling & 4 Mini-Games
- **Expandable Word Cards**: Tap any word for RTL **Urdu letter tiles** and **English A–Z letter tiles** (every letter speaks aloud), example sentences, **Word Story & Meaning**, and personal bookmarking (**Saved Words**).
- **Play & Learn Hub (4 Mini-Games)**: **Match**, **Listen**, **Build** (letter-by-letter spelling), and **Flip** (memory cards), playable for every story and for your Saved Words collection.
- **Quick Quiz & Talk Together**: Bilingual comprehension check with star rewards plus parent–child conversation prompts with spoken reactions.

### 4. Offline-First Audio & Optional Parent Controls (Android)
- **100% Offline Built-In Audio**: 1,213+ pre-generated **Gemini TTS (`Sulafat` voice)** `.m4a` clips bundled in `app/src/main/assets/qaida_audio/`—shared as a single source of truth by both the Android app and the PWA.
- **Android Parent Controls**: PIN-protected (with optional Biometric unlock) settings including optional Bring-Your-Own-Key (BYOK) Gemini story generation encrypted via Android Keystore (`AES/GCM/NoPadding`).

---

## Automatic GitHub Actions

Both the Web App (PWA) and the Android APK stay automatically in sync with your Kotlin source code—no manual duplication of stories, artwork, or audio:

| Workflow | Trigger | What It Does |
| --- | --- | --- |
| **Deploy Kids Stories PWA to GitHub Pages** (`.github/workflows/deploy_pwa.yml`) | Every push to `main`/`master` (or manual) | Runs `PwaDataExporterTest` to export the latest Kotlin stories to `pwa/data/stories.json`, runs `scripts/build_pwa.py`, and publishes to **GitHub Pages**. |
| **Build Android APK** (`.github/workflows/build_android_apk.yml`) | Push to `main`/`master` touching Android code (or manual) | Builds `:app:assembleDebug`, uploads `English-Urdu-Stories-for-Kids.apk` as an artifact, and updates the **Latest Android APK** GitHub Release. |
| **Bundle Offline Story Audio** (`.github/workflows/bundle_audio.yml`) | Manual (`workflow_dispatch`) | Uses `GEMINI_API_KEY` secret to batch-generate any missing offline `.m4a` voice clips. |

### One-Time Repository Setup
1. **GitHub Pages (PWA):** Go to **Settings → Pages** and set **Source** to **GitHub Actions**.
2. **Updateable Android APKs:** Add your base64 signing keystore under **Settings → Secrets and variables → Actions** as **`DEBUG_KEYSTORE_BASE64`** (or `RELEASE_KEYSTORE_BASE64` + `STORE_PASSWORD` + `KEY_PASSWORD` for Play Store upload keys). Every CI build automatically increments `versionCode` so new APKs update smoothly over previous installs.

---

## Project Structure

```text
├── app/src/main/
│   ├── java/com/example/        # Kotlin & Jetpack Compose Android app (stories, audio, UI, games)
│   ├── assets/qaida_audio/      # Single-source-of-truth bundled .m4a Gemini voice clips
│   └── res/                     # Watercolor illustrations, Mehr Nastaliq & Nunito fonts, icons
├── pwa/                         # Offline-ready Progressive Web App (HTML, CSS, JS, Service Worker)
├── scripts/build_pwa.py         # Zero-dependency bundler that assembles pwa_dist/ from Android assets
└── .github/workflows/           # Auto-deploy PWA, auto-build Android APK, and batch TTS bundler
```

## Local Development

**Prerequisites:** [Android Studio](https://developer.android.com/studio) (AGP 9.x / JDK 21) and Python 3 (for local PWA testing).

- **Run Android tests & export latest PWA JSON:**
  ```bash
  ./gradlew :app:testDebugUnitTest
  ```
- **Preview the PWA locally:**
  ```bash
  python3 scripts/build_pwa.py --out pwa_dist
  python3 -m http.server 8080 --directory pwa_dist
  ```
- **Build a signed Play Store bundle (`release`):** Export `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` (alias `upload`), then run `./gradlew :app:bundleRelease`.

## Permissions (Android)

- `INTERNET` — Used only if a parent adds their own Gemini API key in Parent Controls for optional AI stories. All 19 built-in stories work 100% offline.
- `USE_BIOMETRIC` — Optional convenience unlock for Parent Controls.

## Typography & Licenses

- **Mehr Nastaliq Web (v2.0)** (`app/src/main/res/font/mehr_nastaliq_web.ttf`) — Calligraphy by **Nasrullah Mher**, OpenType development by **M. Zeeshan Nasar** ([Mehr Type](https://mehrtype.blogspot.com/)) in collaboration with **CSaLT, ITU Lahore, Pakistan**. Licensed under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).
- **Nunito** (`app/src/main/res/font/nunito.ttf`) — Licensed under the SIL Open Font License 1.1.
