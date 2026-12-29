# Saveetha Engineering College

[![Google Play](https://img.shields.io/badge/Google%20Play-Download%20App-green?logo=google-play)](https://play.google.com/store/apps/details?id=com.saveetha.p2p&hl=en)
[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24-blue)](https://developer.android.com/about/versions/nougat)
[![PRs Welcome](https://img.shields.io/badge/PRs-Welcome-brightgreen.svg)](https://github.com/praveen2410-pk/Saveetha-Engineering-College/pulls)

Play Store: https://play.google.com/store/apps/details?id=com.saveetha.p2p&hl=en

## About

I built and published this app on the Google Play Store about 2 years ago before graduating from college.

Now that I have passed out, I am pausing solo updates on this repo and opening it up to everyone. Instead of leaving the app unmaintained, I want to build a good community around it where students, alumni, or anyone interested can help keep it updated and add useful features.

Anyone can make changes and open a pull request to `master`. I will review the changes, merge them into `master`, and publish the updated app to the Play Store.

## Easy Card & URL Updates (`app-config.json`)

All dashboard cards, names, icons, contact details, default WebView options, and portal URLs (including nested sub-menus like **LMS / Moodle** and **Exam Slot Booking**) are configured in a single file at the root of this repo:

**[app-config.json](app-config.json)** *(validated with [app-config.schema.json](app-config.schema.json) for editor autocomplete and checks)*

You **do not need to edit any Java or XML code** to update URLs, rename cards, reorder cards, hide a card, or add a new link:

- **Live updates without an APK rebuild:** Once merged into `master`, the app automatically fetches the latest `app-config.json` from GitHub in the background (with a **6-hour cooldown** and **`ETag` / `304 Not Modified`** checks so unchanged files download 0 bytes).
- **Safe offline fallback:** Gradle still bundles `app-config.json` into the APK's `assets/` folder for first launch and offline use. The app also keeps the last validated remote copy in internal storage.
- **Automatic PR validation:** [`.github/workflows/validate-app-config.yml`](.github/workflows/validate-app-config.yml) validates JSON syntax, schema conformance, unique card IDs, and `http://`/`https://` URLs on every pull request and push to `master`. Keep JSON changes backward-compatible, and only increment `schema_version` for breaking structure changes so older app installs ignore incompatible configs safely.

*(Note: Adding brand-new drawable icons under `res/drawable/` still requires an app release; existing icons update live and missing icons fall back to `saveethalogo`.)*

### Structure Overview

- **`app`**: App title (`name`), `about_url`, and `help_email`.
- **`defaults.webview`**: Shared defaults for every WebView card (`swipe_refresh`, `enable_cookies`, `enable_zoom`, `no_cache`, `check_network`, `mixed_content`, `allow_http`).
- **`cards`**: Array of dashboard cards. Each card can override WebView settings inside its own `"webview": { ... }` object.

### Card Types

Every card in `"cards"` (and inside any submenu's `"items"`) uses the same structure:

| `type` | What it does | Key fields |
| --- | --- | --- |
| `"webview"` | Opens a URL inside the app | `"url"`, optional `"webview": { ... }` overrides |
| `"submenu"` | Opens a grid of nested cards | `"items": [...]` (optional `"header_icon"`, `"lottie_url"`) |
| `"activity"` | Opens a built-in screen | `"target"`: `"cgpa_calculator"`, `"notes"`, or `"coding_profiles"` |
| `"dial"` | Opens the phone dialer | `"phone"` |
| `"external_url"` | Opens a URL in the browser | `"url"` |
| `"coming_soon"` | Shows a placeholder message | `"message"` |

Set `"enabled": false` on any card to hide it without deleting it.

### Example: Add a New WebView Card

```json
{
  "id": "library",
  "name": "Library",
  "icon": "saveethalogo",
  "type": "webview",
  "url": "https://saveetha.ac.in/",
  "webview": {
    "enable_zoom": true,
    "swipe_refresh": true
  },
  "enabled": true
}
```

### Example: Submenu with Nested URLs

```json
{
  "id": "lms_moodle",
  "name": "LMS / Moodle",
  "icon": "moodle",
  "type": "submenu",
  "header_icon": "moodle1",
  "items": [
    {
      "id": "ai_2",
      "name": "AI 2",
      "icon": "ai2",
      "type": "webview",
      "url": "https://lms2.ai.saveetha.in/",
      "webview": {
        "enable_zoom": true,
        "no_cache": true
      },
      "enabled": true
    }
  ]
}
```

The `"icon"` value should match a drawable filename (without extension) in `app/src/main/res/drawable/` or `app/src/main/res/drawable-v24/`. If omitted or missing, the app falls back to `saveethalogo`.

## How to Contribute

1. Fork this repository.
2. Create a new branch from `master`:
   ```bash
   git checkout -b my-feature
   ```
3. Make your changes (for URL or card updates, edit `app-config.json`) and test the app in Android Studio or on a device.
4. Push your branch and open a Pull Request against `master`.
5. Once I review and merge your PR, the update will go out in the next Play Store release.

## What's in the App

- **College Portals:** Configured via `app-config.json` (Saveetha Home, department Moodle/LMS sites, MyCamu, Events, Hostel, Food portal, Exam/Viva slot booking, Placements, Bus/Transport, and the SEC YouTube channel).
- **GPA & CGPA Calculator:** Calculate semester GPA and overall CGPA (`manualcalculation.java`).
- **Notes:** Save, view, edit, and delete personal notes locally using SQLite (`webviewnotes.java`).
- **Coding Profiles:** Track GitHub and LeetCode profiles (`Coding.java`), with GeeksforGeeks and Coding Ninjas still to be finished.
- **Contact & Help:** Phone shortcut and support email configured in `app-config.json`.

## Tech Stack

- **Language:** Java (17)
- **Android SDK:** Min SDK 24, Compile & Target SDK 37
- **Build:** Gradle 9.7.1, Android Gradle Plugin 9.5.3
- **Libraries:** AndroidX (AppCompat, ConstraintLayout, CardView, Material, Activity, SwipeRefreshLayout), Volley, Glide, Lottie

## Running Locally

1. Clone your fork:
   ```bash
   git clone https://github.com/<your-username>/Saveetha-Engineering-College.git
   ```
2. Open the folder in **Android Studio** and let Gradle sync.
3. Run the `app` module on an emulator or Android phone (or build with `./gradlew assembleDebug`).

Please avoid committing personal `local.properties`, keystore files, or private keys in pull requests.

## Automated Release APKs (GitHub Actions)

Every code change merged into `master` automatically runs unit tests, builds a signed release APK, verifies its signature, and publishes it to [GitHub Releases](https://github.com/praveen2410-pk/Saveetha-Engineering-College/releases) via [`.github/workflows/release-apk.yml`](.github/workflows/release-apk.yml).

- **Skips config-only commits:** Changes limited to `app-config.json`, `app-config.schema.json`, `README.md`, `.github/workflows/validate-app-config.yml`, or `app/release/**` do **not** trigger an APK rebuild because URLs/cards update live in the app.
- **Manual run anytime:** You can also trigger a build from **Actions → Build & Release Signed APK → Run workflow**.
- **Version bumps:** Update `versionCode` and `versionName` in [`app/build.gradle`](app/build.gradle) before cutting a new release. If the `v<versionName>` release already exists (same commit or a new commit with the same `versionName`), the workflow updates that tag and **replaces the existing APK** instead of creating a duplicate release.

### One-Time Signing Secrets Setup

Add these 4 repository secrets under **Settings → Secrets and variables → Actions**:

| Secret Name | Value |
| --- | --- |
| `KEYSTORE_BASE64` | Base64-encoded `.jks` / `.keystore` file |
| `KEYSTORE_PASSWORD` | Store password |
| `KEY_ALIAS` | Key alias |
| `KEY_PASSWORD` | Key password |

Encode your keystore locally without committing it:

```bash
# Linux
base64 -w 0 my-release-key.jks

# macOS
base64 -i my-release-key.jks | tr -d '\n'
```

```powershell
# Windows (PowerShell)
[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-release-key.jks"))
```

Never commit `.jks`, `.keystore`, or `keystore.properties` files (they are ignored in `.gitignore`).

### Deploying to Google Play (Manual)

Each GitHub Release now includes **both** the signed `.apk` (direct install) and the signed `.aab` (Google Play App Bundle).

To publish a release to Google Play:

1. Bump `versionCode` and `versionName` in [`app/build.gradle`](app/build.gradle) and merge to `master` so a fresh `.aab` is attached to the latest GitHub Release.
2. Go to **Actions → Deploy to Google Play → Run workflow** ([`.github/workflows/deploy-playstore.yml`](.github/workflows/deploy-playstore.yml)).
3. Choose:
   - **`release_tag`**: `latest` (default) or a specific tag like `v11.0.2`
   - **`track`**: `internal`, `alpha`, `beta`, or `production`
   - **`status`**: `completed` or `draft`
4. Click **Run workflow** — it downloads the `.aab` from that GitHub Release and uploads it to Google Play using the `PLAY_STORE_SERVICE_ACCOUNT_JSON` repository secret.

## Community & Contact

If you find a bug, have an idea, or need help getting started, open an [Issue](https://github.com/praveen2410-pk/Saveetha-Engineering-College/issues).

Email: `p2psystemsofficial@gmail.com`
