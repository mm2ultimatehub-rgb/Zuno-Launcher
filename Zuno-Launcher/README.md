# Zuno Launcher

Zuno Launcher is an independent Android home-screen app built with Kotlin and Jetpack Compose. Its visual language is a dark Liquid Glass interface with custom-drawn Zuno artwork, moving orbital details and animated icon glyphs.

## Project identity

- Application ID: com.mm2vault.zunolauncher
- Version: 0.3.0 (versionCode = 3)
- Minimum Android: 8.0 (API 26)
- Target SDK: API 36; compile SDK: API 37
- Build: Android Gradle Plugin 9.5.0, Gradle 9.6.0, Kotlin/Compose compiler 2.5.0

## Implemented

- Real Android HOME role plus a normal app-drawer entry point.
- Background app discovery with protection against stale refresh results.
- App drawer search by app name or package ID, with All/Favorites filters.
- Three persistent home pages with page dots, horizontal swiping and saved current page.
- Long-press an app in the drawer to pin or unpin it on the current home page.
- Drag home shortcuts to reorder them or drop one app onto another to create a folder.
- Folder contents open in a dedicated liquid-glass sheet.
- Persistent favorites, icon scale, motion preference and accent color.
- Asynchronous icon loading to reduce drawer opening stutter.
- Turkish, Azerbaijani, Russian and system-locale fallback.
- Device-aware 12/24-hour clock, wallpaper picker and native blur-behind fallback.
- Debug/release APK workflow and five pure app-filtering unit tests.

## Build

Requirements: JDK 17+, Gradle 9.6.0, Android SDK Platform 37 and Build Tools 37.0.0.

Build with: ./gradlew testDebugUnitTest assembleDebug

The Debug APK is written to app/build/outputs/apk/debug/. Release APKs are installable as trusted updates only when signed with a persistent release keystore.

## Release signing

Set these environment variables locally or matching GitHub repository secrets:

- ZUNO_KEYSTORE_PATH / ZUNO_KEYSTORE_BASE64
- ZUNO_KEYSTORE_PASSWORD
- ZUNO_KEY_ALIAS
- ZUNO_KEY_PASSWORD

Never commit a keystore or passwords.

## Next milestones

Android widgets, icon packs, notification dots, app hiding and backup/restore remain follow-up work. Android continues to own the status bar, navigation bar, recents screen, notifications and lock screen.
