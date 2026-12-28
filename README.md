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

*(Full community setup and templates will be added later, so feel free to start contributing in the meantime.)*

## How to Contribute

1. Fork this repository.
2. Create a new branch from `master`:
   ```bash
   git checkout -b my-feature
   ```
3. Make your changes and test the app in Android Studio or on a device.
4. Push your branch and open a Pull Request against `master`.
5. Once I review and merge your PR, the update will go out in the next Play Store release.

## What's in the App

- **College Portals:** Quick links to Saveetha Home, department Moodle/LMS sites, MyCamu, Events, Hostel, Food portal, Exam/Viva slot booking, Placements, Bus/Transport, and the SEC YouTube channel.
- **GPA & CGPA Calculator:** Calculate semester GPA and overall CGPA (`manualcalculation.java`).
- **Notes:** Save, view, edit, and delete personal notes locally using SQLite (`webviewnotes.java`).
- **Coding Profiles:** Track GitHub and LeetCode profiles (`Coding.java`), with GeeksforGeeks and Coding Ninjas still to be finished.
- **Contact & Help:** Direct college phone shortcut and support email option.

## Things You Can Work On

- Update any college or portal URLs that have changed.
- Finish GeeksforGeeks and Coding Ninjas support in `Coding.java`.
- Improve the UI, layouts, or dark mode support.
- Fix bugs or add new tools useful for students.

## Tech Stack

- **Language:** Java
- **Android SDK:** Min SDK 24, Compile & Target SDK 36
- **Build:** Gradle 9.7.1, Android Gradle Plugin 8.12.3
- **Libraries:** AndroidX (AppCompat, ConstraintLayout, CardView, Material, SwipeRefreshLayout, Room), Volley, Glide, Lottie, Google Play Services Maps, Firebase (Auth, Storage, Messaging)

## Running Locally

1. Clone your fork:
   ```bash
   git clone https://github.com/<your-username>/Saveetha-Engineering-College.git
   ```
2. Open the folder in **Android Studio** and let Gradle sync.
3. Run the `app` module on an emulator or Android phone (or build with `./gradlew assembleDebug`).

Please avoid committing personal `local.properties`, keystore files, or private keys in pull requests.

## Community & Contact

If you find a bug, have an idea, or need help getting started, open an [Issue](https://github.com/praveen2410-pk/Saveetha-Engineering-College/issues).

Email: `p2psystemsofficial@gmail.com`
