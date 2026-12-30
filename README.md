# Saveetha Engineering College

[![Google Play](https://img.shields.io/badge/Google%20Play-Download%20App-34A853?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.saveetha.p2p&hl=en)
[![Play Store Downloads](https://playbadges.pavi2410.com/badge/downloads?id=com.saveetha.p2p&pretty)](https://play.google.com/store/apps/details?id=com.saveetha.p2p&hl=en)
[![Play Store Version](https://playbadges.pavi2410.com/badge/version?id=com.saveetha.p2p)](https://play.google.com/store/apps/details?id=com.saveetha.p2p&hl=en)

**Play Store:** [https://play.google.com/store/apps/details?id=com.saveetha.p2p&hl=en](https://play.google.com/store/apps/details?id=com.saveetha.p2p&hl=en)

---

## About

The idea for the Saveetha Engineering College app was founded in **2021**. The basic version was proposed, built, and published on the Google Play Store by final-year student **[Praveen](https://www.linkedin.com/in/praveen-kumar-77827b212/)**, who continued to maintain the app, add web pages, and release major features after graduating. **[Prakash](https://www.linkedin.com/in/prakashm1/)** handled bug fixes, resolved issues, and released stable support updates.

In **2027**, we decided to release the app's source code publicly as a **non-profit, open-source project** to add more features and welcome new contributors. Students and developers with ideas are welcome to join, contribute, and keep the project useful and active for the student community.

---

## How Can You Contribute and Support?

### Update Dashboard WebView URLs

The app uses direct college and website links in the dashboard, configured in **[`app-config.json`](app-config.json)**.

1. Click **[`app-config.json`](app-config.json)** and edit it directly on GitHub.
2. Update an existing link or add a card (see the simple example below).
3. Open a **Pull Request** to `master`.
4. Once merged into `master` by a maintainer, the app picks up the change **automatically** and the update goes **LIVE**.

### Privacy & Credits

- **100% local execution** — the app does not store any student information.
- **No backend servers** — all data is loaded directly from official college websites.
- **Images & Assets** — all college images and assets are owned by Saveetha Engineering College (Copyright © 2025 Saveetha Engineering College).

### Simple Example: Add a Card

```json
{
  "id": "library",
  "name": "Library",
  "icon": "saveethalogo",
  "type": "webview",
  "url": "[https://saveetha.ac.in/](https://saveetha.ac.in/)",
  "enabled": true
}

```

* Set `"enabled": false` to hide a card without deleting it.
* Common `type` values: `"webview"` (opens inside the app), `"external_url"` (opens in a browser), `"dial"` (phone number), `"submenu"` (group of cards), `"coming_soon"`.
* New cards can reuse any existing icon name from `app/src/main/res/drawable/` (falls back to `saveethalogo` if missing).

---

## Want to Fix a Bug or Build a New Feature in the App?

1. **Fork** this repo and create a branch from `master`.
2. Make your changes and test them in **Android Studio**.
3. Open a **Pull Request** against `master`.
4. Once reviewed and merged, GitHub automatically builds a new signed APK and AAB under **[Releases](https://github.com/praveen2410-pk/Saveetha-Engineering-College/releases)**.
5. Selected app features and updates will also be released on the Google Play Store.

---

## Contact

Found a bug or have an idea? Open an [Issue](https://github.com/praveen2410-pk/Saveetha-Engineering-College/issues) or email `p2psystemsofficial@gmail.com`.
