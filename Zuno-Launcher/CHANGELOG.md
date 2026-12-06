# Changelog

## 0.6.0 — Hidden app management

- Added a settings screen to hide and restore installed apps inside Zuno Launcher.
- Hidden apps no longer appear in the app drawer, home shortcuts or folder contents.
- Hidden apps remain installed and can be restored at any time.
- Added localized controls and regression tests for visible-app filtering.


## 0.4.0 — Adaptive home workspace

- Replaced the fixed five-icon strip with a responsive, scrollable home-screen grid.
- Increased each of the three home pages to 12 shortcuts (36 positions total).
- Kept long-press drag sorting and app-to-app folder creation working across the grid.
- Preserved existing home-screen layouts and preferences during the upgrade.
- Added capacity regression tests and corrected the Actions version reporting.

## 0.3.0 — Multi-page workspace and folders

- Added three persistent home pages with swipe and page-indicator navigation.
- Added drag-to-reorder shortcuts and drag-one-app-onto-another folder creation.
- Added folder persistence and cleanup when apps are uninstalled.


## 0.2.0 — Performance and app-drawer polish

- Moved installed-app discovery off the main thread and prevented older refreshes from overwriting newer results.
- Loaded app icons asynchronously at a smaller size to reduce app-drawer opening jank.
- Added package-ID search and an All/Favorites drawer filter.
- Honored the device's 12/24-hour clock preference and updated the clock only once per minute.
- Added localized empty-favorites feedback and corrected the Turkish default-launcher string.
- Corrected the adaptive round icon reference and added app-filter unit tests.

## 0.1.0 — Foundation

- Initial native Android launcher project and HOME role declaration.
- Launcher activity discovery, app opening, searchable drawer and favorites.
- Persisted personalization settings and Liquid Glass-inspired Compose UI.
- Turkish, Azerbaijani, Russian and English strings.
