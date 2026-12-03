# Study Summarizer (DevFest GDG Giza 2026)

Demo Android app from **From Idea to Working App: Building Smart Android Apps with Compose and Firebase**.

## What It Does
1. Paste lecture notes in a Jetpack Compose input screen.
2. Generate 5 concise bullet points using Gemini (`gemini-4-hydrogen`) via the Firebase AI Logic SDK.
3. Save notes and summaries to Cloud Firestore (`notes` collection).
4. Stream saved history into a `LazyColumn` in real time using Firestore `snapshots()` Flow.
5. Protect Gemini requests with Firebase App Check (`DebugAppCheckProviderFactory` in debug builds, `PlayIntegrityAppCheckProviderFactory` in release builds).

## Connecting Your Firebase Project
The repository includes a placeholder `app/google-services.json` so Gradle sync and unit tests run locally. To run against live Gemini and Cloud Firestore:

1. Create or open a project in the [Firebase Console](https://console.firebase.google.com/).
2. Register an Android app with package name `com.alimansour.studysummarizer` and download `google-services.json` into `app/google-services.json`.
3. Enable **AI Services > AI Logic** and choose **Gemini Developer API**.
4. Enable **Cloud Firestore** (start in test mode during workshop/dev, then lock down rules).
5. Run the debug build on an emulator or device, copy the App Check debug secret from Logcat (`DebugAppCheckProvider`), and register it under **App Check > Apps > Manage debug tokens** in Firebase Console.

## Verification Commands
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew lintDebug
```
