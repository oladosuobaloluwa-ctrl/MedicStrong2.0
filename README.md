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


## Socratic AI API (Vercel)
The repository includes a server-side endpoint at `/api/socratic`. Deploy this repository to Vercel, then configure secrets in Vercel Project Settings → Environment Variables:

- `GEMINI_API_KEY` (optional primary provider)
- `GEMINI_MODEL` (optional; defaults to `gemini-3.8-flash`)
- `OPENROUTER_API_KEY` (optional fallback provider)
- `OPENROUTER_MODEL` (optional; defaults to `deepseek/deepseek-v3.2`)

At least one provider key is required. Never put provider keys in Android source code, GitHub, or a `NEXT_PUBLIC_` variable. The endpoint validates prompt size, uses request timeouts, and falls back from Gemini to OpenRouter. Provider availability and model access still need to be tested after deployment.


## Current implementation status
- Android starter navigation: committed.
- Offline CBT: interactive subject-filtered practice with answer checking and explanations (starter subset only).
- Study centre: quick-revision summaries for the three core subjects.
- Atlas: searchable upper-limb text catalogue with structure details. This is not yet a 3D viewer.
- Socratic AI: server endpoint is deployed, but provider secrets must be configured and the Android chat client still needs to be wired to it.
- 3D atlas: pending a proper embedded renderer and licensed glTF model assets.

The Android source has not yet been built and tested on an emulator/device in this workflow. A successful Vercel deployment only verifies the server-side deployment, not the Android APK.
