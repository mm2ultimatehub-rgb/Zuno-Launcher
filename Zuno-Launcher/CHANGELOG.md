# Changelog

## 0.13.0 — Native Android widget hosting

- Added an Android `AppWidgetHost` with the system widget picker and provider configuration flow.
- Persisted hosted widget IDs and restored valid widgets across launcher restarts.
- Displayed real provider `AppWidgetHostView` content in full-width home-screen cards.
- Added widget removal and lifecycle-aware host listening.
- Added localized widget management controls in settings.


## 0.12.0 — Unified soft-liquid surfaces

- Applied the petrol-glass and seafoam liquid treatment to the app drawer, its filter controls and app tiles.
- Reworked folder previews and folder contents into matching glass surfaces.
- Restyled folder app removal affordances to match launcher controls.
- Added subtle accent light and a restrained liquid wave to shared glass cards.
- Replaced default Material filter chips with matching soft segmented controls.


## 0.11.1 — Layout and motion refinement

- Made the expanded settings sheet vertically scrollable on smaller screens.
- Applied the animation-speed preference to the ambient background, Zuno mark and clock orbit.
- Added a spring-animated active page indicator.


## 0.11.0 — Soft Liquid visual direction

- Adopted the deep petrol / seafoam palette from the supplied Yumuşak Launcher reference.
- Added a live battery-and-clock card with animated liquid level on the home screen.
- Added selectable liquid/flat icon frames and eight icon silhouettes.
- Added persisted wave-height and animation-speed controls with a reset action.
- Preserved real installed app icons, launcher actions, folders and Android system flows.


## 0.10.0 — Favorite app dock

- Added a compact dock with up to three live favorite-app shortcuts.
- Favorite dock shortcuts update automatically when favorites or hidden-app settings change.
- Kept app drawer and launcher settings one tap away; wallpaper remains available in settings.


## 0.9.0 — Adaptive layout and app drawer controls

- Fixed the Turkish `hide_app` string that blocked Android resource compilation.
- Added persistent 3, 4 or 5-column home screen layouts.
- Added persistent A–Z / Z–A app drawer sorting.
- Added a settings shortcut directly inside the app drawer.
- Added unit tests for app sorting.


## 0.8.0 — App action menu and launcher controls

- Long-press an app in the drawer to open a contextual action sheet.
- Added launch, add/remove home shortcut, favorite, app information, hide and uninstall actions.
- App information and uninstall actions open Android's own system screens; Zuno does not silently remove apps.
- Added localized action labels in English, Turkish, Azerbaijani and Russian.


## 0.7.0 — Smart folder interactions

- Added drag-to-folder to move apps into existing folders.
- Added folder-to-folder merging while preserving all app shortcuts.
- Added folder-to-app merging, creating a new combined folder.
- Added regression tests for each folder drop interaction.

## 0.5.0 — Folder management

- Added folder renaming with a 24-character limit.
- Added per-app removal from folders and automatic folder dissolution when only one app remains.
- Added a remove-folder action that never uninstalls the apps inside it.
- Added localized folder management controls.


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
