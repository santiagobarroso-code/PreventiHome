# PreventiHome

**English** · [Español](README.es.md) · [📄 View technical documentation](docs/DOCUMENTATION.md)

PreventiHome is an Android app for home physiotherapy. It connects three roles: the patient books appointments and follows their exercises, the physiotherapist handles appointments and creates consultations, and the admin manages users.

Individual academic project for the Mobile App Development course, UDLAP (March – May 2026).

![Sign in, patient home and exercises](docs/screenshots/01.webp)

![Pending appointments, physiotherapist panel and admin panel](docs/screenshots/02.webp)

## Tech stack

Kotlin · MVVM · Hilt · Coroutines + StateFlow · Firebase Authentication (email and Google) · Cloud Firestore · Biometric · Navigation Component · ViewBinding · Coil

## How to run it

1. Open the project in Android Studio.
2. Create a Firebase project, register the app with the package `com.example.preventihome` and put your `google-services.json` in `app/`.
3. Turn on **Authentication** (email/password and Google) and **Cloud Firestore**.
4. Sync Gradle and run the app on an emulator or phone (Android 8 or later).

How to create the accounts for each role and the test data: [technical documentation](docs/DOCUMENTATION.md).

## Author

- **Santiago Barroso:** full development of the app. · [Portfolio](https://santiagobarroso-code.github.io/projects/preventihome)

---

© 2026 Santiago Barroso. All rights reserved. This code is shared only as a work sample.
