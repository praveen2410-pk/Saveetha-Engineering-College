# Saveetha Engineering College (SEC) — Community Android App

[![Google Play](https://img.shields.io/badge/Google%20Play-Download%20App-green?logo=google-play)](https://play.google.com/store/apps/details?id=com.saveetha.p2p&hl=en)
[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-blue)](https://developer.android.com/about/versions/nougat)
[![PRs Welcome](https://img.shields.io/badge/PRs-Welcome-brightgreen.svg)](https://github.com/praveen2410-pk/Saveetha-Engineering-College/pulls)

> **Official Play Store Listing:** [Saveetha Engineering College on Google Play](https://play.google.com/store/apps/details?id=com.saveetha.p2p&hl=en) (`com.saveetha.p2p`)

---

## Story & Current Status

This app was originally built and published on the **Google Play Store** about **2 years ago** while the creator was a student at Saveetha Engineering College.

Now that I have graduated from college, I am **pausing solo active development** on this repository — and **opening it up to the community**. Rather than letting the app become outdated, I want to build a friendly, active open-source community of Saveetha students, alumni, and Android developers who can keep improving it together.

- **Anyone can contribute:** Fix broken links, refresh the UI, add new campus tools, complete pending features, or squash bugs.
- **Reviewed & Published to Play Store:** Every Pull Request submitted to `master` will be reviewed. Once approved and merged into `master`, **I will publish the updated release directly to the Google Play Store** so all students can use your improvements!
- **Full Setup Coming Soon:** Issue templates, contribution workflows, and detailed project setup docs are still being finalized and will be added soon — in the meantime, feel free to explore the code, open issues, and send Pull Requests.

---

## How to Contribute (Workflow)

We want to make it easy for anyone—even first-time open-source contributors—to help improve the app:

1. **Fork** this repository to your GitHub account.
2. **Clone** your fork locally:
   ```bash
   git clone https://github.com/<your-username>/Saveetha-Engineering-College.git
   ```
3. **Create a new branch** from `master` for your change:
   ```bash
   git checkout -b feat/your-feature-name
   ```
   *(Examples: `fix/moodle-url`, `feat/coding-ninjas-profile`, `ui/improve-dashboard`)*
4. **Make your changes** and test them thoroughly on an Android emulator or physical device.
5. **Commit & push** to your branch:
   ```bash
   git add .
   git commit -m "Describe your change clearly"
   git push origin feat/your-feature-name
   ```
6. **Open a Pull Request (PR)** targeting the `master` branch of this repository.
   - Explain *what* you changed and *why*.
   - Include screenshots or short screen recordings for any UI/layout changes.
7. **Review & Play Store Release:**
   - Your PR will be reviewed.
   - Once merged into `master`, updates will be bundled and **published to the Google Play Store**!

---

## Current Features

- **Campus Portals Dashboard:** Quick access to Saveetha Home, department Moodle/LMS portals, MyCamu, Events, Hostel, Campus Food portal, Exam/Viva Slot Booking, Placements, Campus Bus/Transport, and SEC YouTube.
- **GPA & CGPA Calculator:** Semester GPA and overall CGPA calculation with subject/grade entry (`manualcalculation`).
- **Notes Manager:** Create, view, edit, and delete personal study notes stored locally with SQLite (`webviewnotes`).
- **Coding Profiles Tracker:** View coding profiles for GitHub and LeetCode (`Coding`, `UserInputActivity`, `ProfileActivity`), with GeeksforGeeks and Coding Ninjas marked for future support.
- **Quick Contact & Help:** Direct college contact dialer and help/feedback menu.

---

## Ideas Where You Can Help

Looking for something to work on? Here are great places to start:

- **Update Campus Links & Portals:** Check if any college, LMS, food, hostel, placement, or transport URLs have changed and update them.
- **Finish Pending Coding Platforms:** Implement GeeksforGeeks and Coding Ninjas profile support in `Coding.java` (currently marked *"available soon"*).
- **UI/UX & Modernization:** Refresh layouts, improve dark-mode/edge-to-edge support, and polish animations.
- **New Student Utilities:** Suggest or build helpful tools for SEC students (timetable helpers, CGPA enhancements, reminders, etc.).
- **Code Quality & Tests:** Refactor legacy activities, add unit/instrumentation tests, and clean up unused assets.

---

## Tech Stack

- **Language:** Java
- **Android SDK:** Min SDK `24` (Android 7.0) | Compile & Target SDK `36`
- **Build System:** Gradle `9.7.1` / Android Gradle Plugin `8.12.3`
- **Libraries & Services:**
  - AndroidX (`AppCompat`, `ConstraintLayout`, `CardView`, `Material Components`, `SwipeRefreshLayout`, `Room`)
  - Networking & Media: `Volley`, `Glide`, `Lottie`
  - Google & Firebase: `Firebase` (`Auth`, `Storage`, `Cloud Messaging`), `Google Play Services Maps`

---

## Local Development Setup

### Prerequisites
- [Android Studio](https://developer.android.com/studio) (recent version supporting AGP `8.12.3` and SDK `36`)
- JDK compatible with your Android Studio / Gradle setup
- Android SDK Platform 36 installed

### Steps
1. Open **Android Studio** and select **Open** -> choose the project root folder.
2. Wait for Gradle sync to finish (or run `./gradlew assembleDebug` / `gradlew.bat assembleDebug` from the terminal).
3. Run the `app` configuration on an emulator or USB-connected Android device.

> **Note for Contributors:** Please do not commit sensitive signing keys, personal `local.properties`, or private API credentials in Pull Requests.

---

## Community Guidelines & Contact

- **Be Kind & Collaborative:** This project is meant to help Saveetha students learn Android development, collaborate on real-world software, and build something useful together. All skill levels are welcome!
- **Questions or Suggestions?** Open a [GitHub Issue](https://github.com/praveen2410-pk/Saveetha-Engineering-College/issues) to discuss bugs, feature ideas, or setup help.
- **Maintainer Contact:** `p2psystemsofficial@gmail.com`

---

*Built for the Saveetha Engineering College community. Pull requests are always welcome!*
