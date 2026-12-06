# Zuno Launcher

Independent Android home-screen launcher built with Kotlin and Jetpack Compose.

- Application ID: `com.mm2vault.zunolauncher`
- Version: `0.1.0` (`versionCode = 1`)
- Minimum Android: 8.0 (API 26)
- Compile SDK: Android 37 (SDK package `android-37.0`)
- Target SDK: 36
- UI: custom Liquid Glass surfaces, Canvas-drawn artwork and Compose motion

## Build APK with GitHub Actions

1. Open **Actions → Android build**.
2. Choose **Run workflow**.
3. Leave **include_release** off for the first device test.
4. Open the successful run and download the **zuno-launcher-debug** artifact.

Pushing to `main` also starts a Debug APK build automatically. The debug APK is signed with the standard temporary Android debug key and is intended for first-device testing. It uses the distinct application ID `com.mm2vault.zunolauncher.debug`.

To build a Release APK as well, run the workflow with `include_release` enabled. Configure all four signing secrets listed below first; otherwise the release APK will be unsigned and cannot be installed as a normal update.

## Source archive

The Android Studio project is stored in `.source/part-*.b64` and verified by the workflow before it is unpacked. The workflow reconstructs the project under `Zuno-Launcher/` before building. Do not edit the encoded chunks manually.

## Local build

Requires JDK 17+, Gradle 9.6.0, Android SDK Platform 37.0 and Build Tools 37.0.0. Android SDK Manager publishes API 37 as `platforms;android-37.0`; some AGP versions also need the compatibility directory name `android-37`.

After extracting the source archive:

```bash
gradle assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`.

## Release signing

Never commit a keystore or passwords. Configure repository secrets:

- `ZUNO_KEYSTORE_BASE64`
- `ZUNO_KEYSTORE_PASSWORD`
- `ZUNO_KEY_ALIAS`
- `ZUNO_KEY_PASSWORD`

## First version scope

The initial version provides a real Android HOME activity, package-manager app discovery, app drawer search, favorites, configurable icon size/motion/accent, wallpaper picker and a Liquid Glass UI. Drag-and-drop placement, multiple home pages, folders, widgets and notification dots remain follow-up milestones.
