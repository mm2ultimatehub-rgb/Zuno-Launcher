# Zuno Launcher

Zuno Launcher is an independent Android home-screen app built with Kotlin and Jetpack Compose.

## Project

- Application ID: `com.mm2vault.zunolauncher`
- Version: `0.13.0` (versionCode 14)
- Minimum Android: 8.0 (API 26)
- Target SDK: 36; compile SDK: 37
- Build: Android Gradle Plugin 9.5.0, Gradle 9.6.0, Kotlin/Compose compiler 2.5.0

## Features

- Android HOME role integration plus a normal launcher entry point.
- Live installed-app discovery, search, favorites and A–Z / Z–A sorting.
- Three persistent home pages with drag-and-drop shortcuts and smart folders.
- Hidden-app management without uninstalling applications.
- App context actions for launch, home pinning, favorites, app info, hide and system uninstall.
- Adaptive 3/4/5-column home grid and live favorite-app dock.
- Soft Liquid visual system with battery/clock card, animated wave surfaces, 8 icon silhouettes, liquid/flat style, accent colors, animation speed and wave-height controls.
- App drawer and folder surfaces styled to match the Liquid theme.
- Native Android widget hosting through AppWidgetHost, system picker and provider configuration screens.
- Turkish, Azerbaijani, Russian and English resources; system locale fallback for device time format.
- Debug APK workflow and unit tests.

## Build

Requirements: JDK 17+, Gradle 9.6.0, Android SDK Platform 37 and Build Tools 37.0.0.

```bash
./gradlew testDebugUnitTest assembleDebug
```

The Debug APK is written to `app/build/outputs/apk/debug/`.

Release APKs are signed only when configured with the same persistent release keystore used for future updates. Configure GitHub Actions secrets: `ZUNO_KEYSTORE_BASE64`, `ZUNO_KEYSTORE_PASSWORD`, `ZUNO_KEY_ALIAS` and `ZUNO_KEY_PASSWORD`. Never commit signing material.

Android continues to own system surfaces such as the status bar, navigation bar, recents screen, notifications and lock screen.
