# Saveetha Engineering College

[![Google Play](https://img.shields.io/badge/Google%20Play-Download%20App-green?logo=google-play)](https://play.google.com/store/apps/details?id=com.saveetha.p2p&hl=en)
[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24-blue)](https://developer.android.com/about/versions/nougat)
[![PRs Welcome](https://img.shields.io/badge/PRs-Welcome-brightgreen.svg)](https://github.com/praveen2410-pk/Saveetha-Engineering-College/pulls)

Play Store: https://play.google.com/store/apps/details?id=com.saveetha.p2p&hl=en

## What's New in v12.0.0 (Daily Student Utility, No Login Required)

All core features run **100% locally and offline — no account, login, or backend server required**:

- **Today at a Glance Dashboard:** Pick your Department & Year locally (skippable) to pin your LMS portals at the top, view your next class, lowest attendance warning, upcoming exam/slot reminder, saved CGPA, and search across all portals & submenus.
- **Instant Launch:** Removed the artificial 1.5s splash delay and startup sound.
- **Attendance Tracker (Safe-Bunk Calculator):** One-tap `+ Present` / `+ Absent` with Undo, customizable target %, and exact safe-skip or classes-needed recovery guidance.
- **Weekly Timetable + Home Screen Widget:** Day-wise class schedule highlighting `NOW` / `NEXT`, quick attendance logging from a class card, and a compact home screen widget.
- **Exam & Slot-Drop Reminders:** Local notification alarms (Play Store compliant, no restricted exact-alarm permission) with one-tap `+ SEB Slot` / `+ VIVA Slot` reminders and boot rescheduling.
- **Upgraded GPA & CGPA Calculator:** Editable subject rows with live GPA preview, persistent semester history, add/edit past semesters, Target CGPA planner, and shareable summary.
- **Upgraded Notes + Offline Study Review:** Non-destructive DB migration (preserves existing notes), search, subject tags, pinning, checklists, Undo delete, and offline key-point / flashcard extraction (`Term: Definition`).
- **Upgraded Coding Profiles:** Displays saved profiles immediately with timestamps, Open-in-Browser links, real GitHub/LeetCode stats (removed fake LeetCode acceptance rate), and bookmark-only handle saving for GeeksforGeeks & Coding Ninjas.
- **Bus Routes & Hostel Hub:** Replaced `Coming Soon` placeholders with offline searchable personal bus routes (pin "My Bus"), local hostel room & warden dialer, maintenance email drafter, and editable weekly mess menu.
- **Smarter WebView & Remote Config:** Persistent cookies enabled by default, file upload/download support, inline error + retry screen, Chrome Custom Tabs option, and throttled remote `app-config.json` updates from GitHub so broken links can be fixed without a Play Store release.
- **App Shortcuts:** Long-press the app icon for instant access to Attendance, Timetable, CGPA, and Notes.

## Easy Card & URL Updates (`app-config.json`)

All dashboard cards, names, icons, contact details, default WebView options, remote sync URL, and portal URLs (including nested sub-menus like **LMS / Moodle** and **Exam Slot Booking**) live in:

**[`app-config.json`](app-config.json)** *(validated with [`app-config.schema.json`](app-config.schema.json))*

You do not need to edit Java or XML code to update URLs, rename cards, reorder cards, hide a card, or add a new link. Bump `config_version` when updating `app-config.json` on `master` so installed v12+ apps pick up link updates automatically.

### Card Types

| `type` | What it does | Key fields |
| --- | --- | --- |
| `"webview"` | Opens a URL inside the app (persistent cookies, upload/download, retry UI) | `"url"`, optional `"webview": { ... }` overrides |
| `"custom_tab"` | Opens a URL in Chrome Custom Tabs | `"url"` |
| `"submenu"` | Opens a grid of nested cards | `"items": [...]` (optional `"header_icon"`, `"lottie_url"`) |
| `"activity"` | Opens a built-in screen | `"target"`: `"attendance"`, `"timetable"`, `"reminders"`, `"cgpa_calculator"`, `"notes"`, `"coding_profiles"`, `"bus"`, or `"hostel"` |
| `"dial"` | Opens the phone dialer | `"phone"` |
| `"external_url"` | Opens a URL in the default browser | `"url"` |
| `"coming_soon"` | Shows a placeholder message | `"message"` |

## Tech Stack

- **Language:** Java (17)
- **Android SDK:** Min SDK 24, Compile & Target SDK 37
- **Version:** 12.0.0 (`versionCode = 27`)
- **Build:** Gradle 9.7.1, Android Gradle Plugin 9.5.3
- **Libraries:** AndroidX (AppCompat, Browser/Custom Tabs, ConstraintLayout, CardView, Material, Activity, SwipeRefreshLayout), Volley, Glide, Lottie

## Running & Testing Locally

```bash
./gradlew testDebugUnitTest assembleDebug
# With a connected device/emulator:
./gradlew connectedDebugAndroidTest
```

## How to Contribute

1. Fork this repository and create a branch from `master`.
2. Make your changes (for URL or card updates, edit `app-config.json` and increment `config_version`).
3. Run tests and open a Pull Request against `master`.

Please avoid committing personal `local.properties`, keystore files, or private keys in pull requests.

## Community & Contact

If you find a bug, have an idea, or want to contribute official bus routes / hostel menus, open an [Issue](https://github.com/praveen2410-pk/Saveetha-Engineering-College/issues).

Email: `p2psystemsofficial@gmail.com`
