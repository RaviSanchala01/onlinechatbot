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

## Get the APK from GitHub (recommended)

The workflow in `.github/workflows/android.yml` builds the APK on GitHub.

- **Newest test build:** push to `main`. The APK lands on the `test-build` release page: `github.com/RaviSanchala01/onlinechatbot/releases/tag/test-build`, file `onlinechat-test.apk`.
- **Versioned build:** create a tag such as `v0.1.0`. The APK is attached to that version's release page as `onlinechat-v0.1.0.apk`.
- **By hand:** Actions tab → Android APK → Run workflow.

On your moto g85, download the APK and install it. If an earlier build was installed from a different machine, uninstall that first, because Android refuses to install over a build signed with a different key.

## Fixed debug key (one-time setup)

GitHub creates a new debug key on every run unless you supply one. Phone sign-in depends on the key's fingerprint, so supply a fixed one:

```
keytool -genkeypair -v -keystore debug.keystore -storetype PKCS12 \
  -alias androiddebugkey -storepass android -keypass android \
  -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
base64 -w0 debug.keystore > debug.keystore.b64
```

1. In the repo: Settings → Secrets and variables → Actions → New repository secret. Name it `DEBUG_KEYSTORE_B64` and paste the contents of `debug.keystore.b64`.
2. Delete `debug.keystore` and `debug.keystore.b64` from your computer after you've pasted the secret. Don't commit them.
3. Run one build. Its log prints a `SHA256:` line. Add that value under Firebase Project settings → your Android app → SHA certificate fingerprints.

## Build locally (optional)

1. Install Android Studio (it bundles the Android SDK and Gradle).
2. Open this folder in Android Studio and let it sync. It will create the Gradle wrapper.
3. On your moto g85, turn on Developer options and USB debugging.
4. Press Run. Your local debug key has a different fingerprint, so add it to Firebase too.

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
