# Online Chat (POC)

Android chat app, proof of concept. Phone-number sign-in via Firebase Authentication.

- Package: `com.snug.onlinechat`
- Firebase project: `snug-online-chat`
- Stack: Kotlin, Jetpack Compose (Material 3), Firebase Auth

## Current status

- [x] Project skeleton (Gradle, Compose, Firebase config)
- [x] Phone-number sign-in screen (enter number, enter code, sign out)
- [ ] Display name after first sign-in
- [ ] Chat list and one-to-one chat screen (Stream Chat)
- [ ] Ticks, online status, delete chat
- [ ] Voice and video calls (Agora)
- [ ] Media sharing and end-to-end encryption

## Build and run

1. Install Android Studio (it bundles the Android SDK and Gradle).
2. Open this folder in Android Studio and let it sync. It will create the Gradle wrapper.
3. On your moto g85, turn on Developer options and USB debugging.
4. Press Run.

## Phone sign-in setup (Firebase console)

- Authentication, Sign-in method: **Phone** is enabled.
- Project uses the Blaze plan, with a $5 budget alert.
- For development, add test phone numbers with fixed codes under the Phone provider. They send no SMS.
- Add the app's **SHA-256 fingerprint** under Project settings, Your apps, Android app. Phone sign-in on Android needs it.

Get the debug SHA-256 with:

```
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

## Secrets

Never commit these. They are already ignored in `.gitignore`.

- Stream API secret
- Agora App Certificate
- Keystores (`*.keystore`, `*.jks`)

`app/google-services.json` is client configuration, and Firebase documents it as safe to commit.
