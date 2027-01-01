# Juntos es más fácil — Android

Android WebView wrapper for the published multiplayer game:
https://juntos-es-mas-facil.higgsfield.app

## Build

The GitHub Actions workflow builds a debug APK on every push to `main`, and can also be started manually from the Actions tab.

1. Open **Actions** in this repository.
2. Select **Build Android APK**.
3. Choose **Run workflow** if no build is already running.
4. When the run succeeds, open it and download the artifact named `juntos-es-mas-facil-android-debug`.
5. Extract the ZIP and install `app-debug.apk` on Android.

The app requires internet access. Android will ask for microphone permission when the game requests audio recording. Voice messages and multiplayer behavior depend on the published game's web implementation and browser support.

This first build is a debug-signed APK for testing, not a Play Store release.
