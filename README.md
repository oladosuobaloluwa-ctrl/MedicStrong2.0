# MedicStrong 2.0

Android-first rebuild of MedicStrong, with a shared backend planned for a later web client.

## Current foundation
- Native Android app using Kotlin and Jetpack Compose
- Material 3 interface
- Starter navigation for Home, Atlas, Socratic AI, and Study
- Configuration placeholders only; no API secrets are committed

## Build
Open this repository in Android Studio (Hedgehog or newer), allow Gradle sync, then run the `app` configuration on an Android device or emulator.

## Planned modules
1. Interactive 3D anatomy atlas using locally bundled, properly licensed glTF assets
2. Socratic learning assistant through a secure server-side API
3. Notes, question bank, CBT practice, and progress tracking
4. Supabase-backed authentication and student data

## Security
Never commit Gemini, OpenRouter, DeepSeek, Supabase service-role, or other private keys. Mobile clients must not contain privileged backend secrets.
