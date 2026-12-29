# Saveetha Engineering College

[![Google Play](https://img.shields.io/badge/Google%20Play-Download%20App-34A853?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.saveetha.p2p&hl=en)
[![Latest Release](https://img.shields.io/github/v/release/praveen2410-pk/Saveetha-Engineering-College?label=Latest%20Version&color=blue)](https://github.com/praveen2410-pk/Saveetha-Engineering-College/releases/latest)
[![APK Downloads](https://img.shields.io/github/downloads/praveen2410-pk/Saveetha-Engineering-College/total?label=APK%20Downloads&color=brightgreen)](https://github.com/praveen2410-pk/Saveetha-Engineering-College/releases)
[![Config Check](https://github.com/praveen2410-pk/Saveetha-Engineering-College/actions/workflows/validate-app-config.yml/badge.svg)](https://github.com/praveen2410-pk/Saveetha-Engineering-College/actions/workflows/validate-app-config.yml)

**Play Store:** https://play.google.com/store/apps/details?id=com.saveetha.p2p&hl=en

### Live Project Dashboard

| Info | Status |
| --- | --- |
| **Latest Version** | [![Latest Release](https://img.shields.io/github/v/release/praveen2410-pk/Saveetha-Engineering-College?label=version&color=blue)](https://github.com/praveen2410-pk/Saveetha-Engineering-College/releases/latest) |
| **GitHub APK Downloads** | [![Downloads](https://img.shields.io/github/downloads/praveen2410-pk/Saveetha-Engineering-College/total?label=downloads&color=brightgreen)](https://github.com/praveen2410-pk/Saveetha-Engineering-College/releases) |
| **Config Validation** | [![Validate app-config.json](https://github.com/praveen2410-pk/Saveetha-Engineering-College/actions/workflows/validate-app-config.yml/badge.svg)](https://github.com/praveen2410-pk/Saveetha-Engineering-College/actions/workflows/validate-app-config.yml) |
| **Stars & Community** | [![Stars](https://img.shields.io/github/stars/praveen2410-pk/Saveetha-Engineering-College?style=social)](https://github.com/praveen2410-pk/Saveetha-Engineering-College/stargazers) [![Issues](https://img.shields.io/github/issues/praveen2410-pk/Saveetha-Engineering-College?label=open%20issues)](https://github.com/praveen2410-pk/Saveetha-Engineering-College/issues) [![PRs](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](https://github.com/praveen2410-pk/Saveetha-Engineering-College/pulls) |
| **Platform** | ![Android](https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white) ![Min SDK](https://img.shields.io/badge/Min%20SDK-24-blue) ![Java](https://img.shields.io/badge/Java-17-orange) |

---

## About

I built and published this app on the Google Play Store about 2 years ago before graduating from college.

Now that I have passed out, I am opening this repo to everyone. Students, alumni, or anyone interested can help keep the links updated and add useful features.

---

## Update URLs or Add a Card (No Coding Needed)

All college links and dashboard cards live in one file: **[`app-config.json`](app-config.json)**.

1. Click **[`app-config.json`](app-config.json)** and edit it right on GitHub.
2. Update a link or add a card (see the simple example below).
3. Open a **Pull Request** to `master`.
4. Once merged, the app picks up the change **automatically** — no new APK release needed!

*(Leave `app-config.schema.json` alone — GitHub uses it to check your edit for typos.)*

### Simple Example: Add a Card

```json
{
  "id": "library",
  "name": "Library",
  "icon": "saveethalogo",
  "type": "webview",
  "url": "https://saveetha.ac.in/",
  "enabled": true
}
```

- Set `"enabled": false` to hide a card without deleting it.
- Common `type` values: `"webview"` (opens inside app), `"external_url"` (opens in browser), `"dial"` (phone number), `"submenu"` (group of cards), `"coming_soon"`.
- New cards can reuse any existing icon name from `app/src/main/res/drawable/` (falls back to `saveethalogo` if missing).

---

## Change App Code (Submit a PR)

Want to fix a bug or build a new feature?

1. Fork this repo and make a branch from `master`.
2. Make your changes and test in Android Studio (or `./gradlew assembleDebug`).
3. Open a **Pull Request** against `master`.
4. Once reviewed and merged, GitHub automatically builds a new signed APK and AAB under **[Releases](https://github.com/praveen2410-pk/Saveetha-Engineering-College/releases)**.

Please don't commit `local.properties`, `.jks`/`.keystore` files, or passwords.

---

## What's in the App

- **College Portals** — Saveetha Home, LMS / Moodle, MyCamu, Events, Exam Slot Booking, Placements, SIMATS Foods, YouTube, and Phone (all managed via `app-config.json`).
- **CGPA / GPA Calculator** — quick semester GPA and overall CGPA tool.
- **Notes** — save, edit, and delete notes offline on your phone.
- **Coding Profiles** — look up GitHub and LeetCode profiles.

---

<details>
<summary><b>Maintainer Notes (Releases & Play Store)</b></summary>

- **Automatic GitHub Releases:** Every code merge to `master` runs unit tests, builds signed `.apk` + `.aab` files, and publishes them to Releases (config/README-only commits are skipped).
- **Version bumps:** Update `versionCode` and `versionName` in [`app/build.gradle`](app/build.gradle) before a new version. Same `versionName` replaces the existing release APK/AAB instead of creating duplicates.
- **Play Store deploy:** Run **Actions → Deploy to Google Play → Run workflow** to push the latest `.aab` to `internal`, `alpha`, `beta`, or `production`.
- **Required GitHub Secrets:** `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`, and `PLAY_STORE_SERVICE_ACCOUNT_JSON`.

</details>

## Contact

Found a bug or have an idea? Open an [Issue](https://github.com/praveen2410-pk/Saveetha-Engineering-College/issues) or email `p2psystemsofficial@gmail.com`.
