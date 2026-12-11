# Learnify LMS

Reconstructed academic Android learning management demo using Kotlin and SQLite.

## Features
- Local demo admin and student access (not secure authentication)
- Add faculty and courses
- Enroll in courses and take a shared sample quiz
- Save results locally and view a demo completion certificate

## Run
Open the folder containing settings.gradle in Android Studio. Install Android SDK 35 and use JDK 17. Sync using Gradle 8.9 (configure a local Gradle distribution if needed; wrapper not included). Run the app on an API 23+ emulator or device.

## Test checklist
Add faculty and a course as admin; sign out; enter a student name; enroll; submit both quiz answers; check score and certificate; restart and verify persistence.

## Limitations
Reconstruction, not recovered original code. No real login, payments, remote sync, course-specific lessons or accredited certificates. Build and device testing pending.

## Developer
Hetvi Mistry — academic portfolio reconstruction.
