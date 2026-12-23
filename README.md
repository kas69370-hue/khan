# DOST Technology

A minimal native Android dashboard built with Java. It provides shortcuts for WhatsApp, SMS, the Call Assistant, AI Chat, Voice Recognition, and the Message Center.

## Requirements

- Android Studio (current stable release)
- JDK 21
- Android SDK Platform 35

## Open and build

1. Open this project directory in Android Studio and allow Gradle sync to finish.
2. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
3. Find the debug APK at `app/build/outputs/apk/debug/app-debug.apk`.

Alternatively, from the project root run:

```bash
./gradlew assembleDebug
```

The same APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Every push to `main` also runs the Android APK workflow. The generated APK is downloadable from the completed workflow run under **Actions > Android APK > Artifacts**.

## Dashboard behavior

- WhatsApp opens the WhatsApp web entry point.
- SMS opens the device's SMS composer.
- Call Assistant listens for a spoken phone number, then opens the dialer for confirmation. It does not place calls.
- Voice Recognition displays the recognized speech.
- AI Chat is a UI placeholder; it does not connect to an AI service.
- Message Center opens the device's messaging app when one is available.

Microphone permission is requested only when using Call Assistant or Voice Recognition.
