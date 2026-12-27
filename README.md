# MyBridge — starter source

A private Android/iOS companion-app starter for Samsung Galaxy A30s (Android 11) and iPhone 16.
This is an evolving private prototype. The Android app now includes a local SMS inbox reader after explicit runtime permission. It is not yet a phone-to-phone bridge.

## What is included
- Android app using Kotlin + Jetpack Compose.
- First Android milestone: request READ_SMS permission and display up to 100 latest inbox messages locally.
- iOS app shell using SwiftUI.
- Matching iOS-like visual direction and Persian/English language toggle.
- Architecture notes and a staged implementation plan.

## Important platform limits
- iOS apps cannot directly import Android SIM SMS into Apple's Messages app.
- A third-party iOS app cannot freely control another phone's cellular call or route that call's audio.
- CallKit can present/manage calls belonging to the app, but it does not by itself bridge a physical SIM call from Android.
- Bluetooth/Wi-Fi transport and SMS relay to iPhone are **not implemented yet**.
- Two-way call audio is not implemented and cannot be promised without a supported telephony/audio route and real-device testing.
- Android SMS/call-log permissions are sensitive and may be restricted by Google Play policy. For private sideloading, permissions still require explicit user approval and correct Android APIs.
- The A30s Android 11 call-audio path must be tested on-device; do not assume it works.

## Build
### Android
Open `android/` in Android Studio. Use a current Android Studio installation with JDK 17. The starter uses a conventional Gradle Android project.

### iOS
Open/create an iOS App project in Xcode on macOS and add the files under `ios/MyBridge/`. Windows alone cannot compile/sign an iOS app. A Mac or a macOS build service is required.

## Suggested next milestones
1. Pairing and authenticated device identity.
2. Encrypted local transport over Bluetooth LE or Wi-Fi LAN.
3. Android SMS relay with explicit consent and secure message storage.
4. iOS in-app message inbox (not Apple Messages).
5. Incoming-call notification relay.
6. Investigate lawful/technically supported call handoff options before implementing two-way audio.

Do not put real passwords, private keys, or personal messages in source control.


## Current prototype status
The SMS inbox screen is implemented for local testing on Android. Build and install it on the Galaxy A30s, grant SMS permission when prompted, and verify that the inbox loads. No SMS content is transmitted to the iPhone in this milestone.
