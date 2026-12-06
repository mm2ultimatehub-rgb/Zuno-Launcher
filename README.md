# Zuno Launcher

Independent Android home-screen launcher built with Kotlin and Jetpack Compose.

- Application ID: `com.mm2vault.zunolauncher`
- Version: `0.2.0` (`versionCode = 2`)
- Minimum Android: 8.0 (API 26)
- Compile SDK: Android 37 (SDK package `android-37.0`)
- Target SDK: 36
- UI: custom Liquid Glass surfaces, Zuno Canvas artwork and animated motion

## Build APK with GitHub Actions

1. Open **Actions → Android build**.
2. Choose **Run workflow**.
3. Leave **include_release** off for a Debug APK test.
4. Open the successful run and download **zuno-launcher-debug**.

Pushes to `main` and pull requests run unit tests and create a Debug APK automatically. The workflow also produces a Gradle 9.6.0 wrapper JAR for a complete Android Studio project snapshot.

The debug APK uses the distinct application ID `com.mm2vault.zunolauncher.debug` and is signed with Android's debug key. It is suitable for first installation, not for a trusted release update.

To build a Release APK, run the workflow with `include_release` enabled and configure the four signing secrets below. Without them the release output is unsigned.

## Current features

- HOME role integration with normal app-drawer entry.
- App discovery on a background thread, latest-refresh-wins updates.
- Search by app label or package name.
- All apps / Favorites drawer filter.
- Persistent favorites and icon-size, motion and accent preferences.
- Asynchronous app icon loading, localized Turkish/Azerbaijani/Russian strings and system locale fallback.
- Device-aware 12/24-hour clock.
- Wallpaper picker and native Android 12+ blur-behind fallback.

## Source and local builds

The Android Studio project is stored in `.source/part-*.b64`. CI verifies and restores the source archive under `Zuno-Launcher/`. The complete project snapshot is also available as a workflow artifact.

Requirements: JDK 17+, Gradle 9.6.0, Android SDK Platform 37.0 and Build Tools 37.0.0. The project includes the Gradle wrapper JAR.

```bash
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`.

## Release signing

Never commit a keystore or passwords. Configure repository secrets:

- `ZUNO_KEYSTORE_BASE64`
- `ZUNO_KEYSTORE_PASSWORD`
- `ZUNO_KEY_ALIAS`
- `ZUNO_KEY_PASSWORD`
