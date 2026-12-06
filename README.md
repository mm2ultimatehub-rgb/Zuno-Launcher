# Zuno Launcher

Independent Android launcher built with Kotlin and Jetpack Compose.

- Application ID: `com.mm2vault.zunolauncher`
- Version: `0.1.0` (`versionCode = 1`)
- Minimum Android: 8.0 (API 26)
- Compile SDK: 37 / Target SDK: 36
- UI: custom Liquid Glass design, Canvas artwork and Compose motion

## Build APK with GitHub Actions

Open **Actions → Android build → Run workflow** or push to `main`. The workflow builds a debug APK and a release APK, then uploads both as an artifact named `zuno-launcher-<run number>`. Download the debug APK for first-device testing; it is signed with Android's standard debug key. The release APK is unsigned unless persistent signing secrets are configured.

## Local build

Requires JDK 17+, Gradle 9.6.0, Android SDK Platform 37 and Build Tools 36.0.0.

```bash
gradle assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`.

## Release signing

Do not commit a keystore. Configure repository secrets `ZUNO_KEYSTORE_BASE64`, `ZUNO_KEYSTORE_PASSWORD`, `ZUNO_KEY_ALIAS` and `ZUNO_KEY_PASSWORD` to sign release builds.

## First version scope

The initial version provides a real Android HOME activity, package-manager app discovery, app drawer search, favorites, configurable icon size/motion/accent, wallpaper picker and a Liquid Glass UI. More advanced placement, multiple pages, folders, widgets and notification dots remain follow-up milestones.
