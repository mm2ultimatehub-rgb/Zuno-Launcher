from pathlib import Path
import re

ROOT = Path("Zuno-Launcher")
if not (ROOT / "app/build.gradle.kts").is_file():
    ROOT = Path(".")
APP = ROOT / "app"
MAIN = APP / "src/main/java/com/mm2vault/zunolauncher/MainActivity.kt"
UI = APP / "src/main/java/com/mm2vault/zunolauncher/ui/ZunoLauncherScreen.kt"
REPO = APP / "src/main/java/com/mm2vault/zunolauncher/data/InstalledAppsRepository.kt"


def replace_required(text: str, old: str, new: str, label: str) -> str:
    if new in text:
        return text
    if old not in text:
        raise SystemExit(f"Cannot apply launcher source patch: {label}")
    return text.replace(old, new, 1)


main = MAIN.read_text(encoding="utf-8")
main = replace_required(
    main,
    "import android.os.Bundle\n",
    "import android.os.Bundle\nimport android.os.Handler\nimport android.os.Looper\n",
    "MainActivity handler imports",
)
if "import androidx.compose.runtime.mutableStateListOf\n" in main:
    main = main.replace(
        "import androidx.compose.runtime.mutableStateListOf\n",
        "import androidx.compose.runtime.getValue\nimport androidx.compose.runtime.mutableStateOf\nimport androidx.compose.runtime.setValue\n",
        1,
    )
elif "import androidx.compose.runtime.getValue\n" not in main:
    raise SystemExit("Cannot apply launcher source patch: MainActivity Compose state imports")
main = replace_required(
    main,
    "import com.mm2vault.zunolauncher.ui.ZunoLauncherScreen\n",
    "import com.mm2vault.zunolauncher.ui.ZunoLauncherScreen\nimport java.util.concurrent.Executors\nimport java.util.concurrent.atomic.AtomicInteger\n",
    "MainActivity executor imports",
)
main = replace_required(
    main,
    "    private val installedApps = mutableStateListOf<LauncherApp>()\n",
    """    private var installedApps by mutableStateOf<List<LauncherApp>>(emptyList())
    private val appRefreshExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "zuno-app-discovery").apply { priority = Thread.NORM_PRIORITY - 1 }
    }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val refreshGeneration = AtomicInteger(0)
""",
    "MainActivity app state",
)
main = replace_required(
    main,
    """    private fun refreshApps() {
        if (!::repository.isInitialized) return
        installedApps.clear()
        installedApps.addAll(repository.loadLaunchableApps())
    }
""",
    """    private fun refreshApps() {
        if (!::repository.isInitialized || isFinishing || isDestroyed) return
        val generation = refreshGeneration.incrementAndGet()
        appRefreshExecutor.execute {
            val latestApps = runCatching { repository.loadLaunchableApps() }.getOrDefault(emptyList())
            mainHandler.post {
                // Ignore an older query if a newer resume/refresh has already started.
                if (generation == refreshGeneration.get() && !isFinishing && !isDestroyed) {
                    installedApps = latestApps
                }
            }
        }
    }

    override fun onDestroy() {
        refreshGeneration.incrementAndGet()
        appRefreshExecutor.shutdownNow()
        mainHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
""",
    "MainActivity async refresh",
)
MAIN.write_text(main, encoding="utf-8")

ui = UI.read_text(encoding="utf-8")
ui = ui.replace("import androidx.compose.foundation.layout.weight\n", "")
ui = replace_required(ui, "import android.content.SharedPreferences\n", "import android.content.SharedPreferences\nimport android.content.ComponentName\nimport android.text.format.DateFormat as AndroidDateFormat\n", "UI platform imports")
ui = replace_required(ui, "import androidx.compose.material3.ExperimentalMaterial3Api\n", "import androidx.compose.material3.ExperimentalMaterial3Api\nimport androidx.compose.material3.FilterChip\n", "UI filter chip import")
ui = replace_required(ui, "import androidx.compose.runtime.mutableStateOf\n", "import androidx.compose.runtime.mutableStateOf\nimport androidx.compose.runtime.produceState\n", "UI produceState import")
ui = replace_required(ui, "import androidx.compose.ui.graphics.Brush\n", "import androidx.compose.ui.graphics.Brush\nimport androidx.compose.ui.graphics.ImageBitmap\n", "UI image bitmap import")
ui = replace_required(ui, "import kotlinx.coroutines.delay\n", "import kotlinx.coroutines.Dispatchers\nimport kotlinx.coroutines.delay\nimport kotlinx.coroutines.withContext\n", "UI coroutine imports")
ui = replace_required(ui, "import com.mm2vault.zunolauncher.data.LauncherApp\n", "import com.mm2vault.zunolauncher.data.LauncherApp\nimport com.mm2vault.zunolauncher.data.filterLauncherApps\n", "UI app filter import")
ui = replace_required(
    ui,
    """    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1_000)
        }
    }
    val locale = remember { Locale.getDefault() }
    val time = remember(now) { DateTimeFormatter.ofPattern("HH:mm", locale).format(now) }
    val date = remember(now) { DateTimeFormatter.ofPattern("EEEE, d MMMM", locale).format(now).uppercase(locale) }
""",
    """    val context = LocalContext.current
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        // The clock displays minutes, so update at the next minute boundary rather than
        // waking and recomposing the entire home screen every second.
        while (true) {
            now = LocalDateTime.now()
            val millisUntilNextMinute = 60_000L - (System.currentTimeMillis() % 60_000L)
            delay(millisUntilNextMinute.coerceAtLeast(1L))
        }
    }
    val locale = remember { Locale.getDefault() }
    val timePattern = remember(context) { if (AndroidDateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a" }
    val time = remember(now, timePattern, locale) { DateTimeFormatter.ofPattern(timePattern, locale).format(now) }
    val date = remember(now, locale) { DateTimeFormatter.ofPattern("EEEE, d MMMM", locale).format(now).uppercase(locale) }
""",
    "Home clock update",
)
ui = replace_required(
    ui,
    """    val appSnapshot = apps.toList()
    val filtered = remember(appSnapshot, query) {
        if (query.isBlank()) appSnapshot
        else appSnapshot.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }
""",
    """    val appSnapshot = apps.toList()
    var favoritesOnly by remember { mutableStateOf(false) }
    val filtered = remember(appSnapshot, query, favorites, favoritesOnly) {
        filterLauncherApps(appSnapshot, query, favoritesOnly, favorites)
    }
""",
    "App drawer filtering",
)
ui = ui.replace(
    'Text(stringResource(R.string.apps_count, apps.size), color = Muted, fontSize = 11.sp, letterSpacing = 0.8.sp)',
    'Text(stringResource(R.string.apps_count, filtered.size), color = Muted, fontSize = 11.sp, letterSpacing = 0.8.sp)',
)
ui = replace_required(
    ui,
    """        DrawerSearchField(value = query, accent = accent, onValueChange = onQueryChange)
        Spacer(Modifier.height(17.dp))
""",
    """        DrawerSearchField(value = query, accent = accent, onValueChange = onQueryChange)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            FilterChip(
                selected = !favoritesOnly,
                onClick = { favoritesOnly = false },
                label = { Text(stringResource(R.string.all_apps), fontSize = 11.sp) }
            )
            FilterChip(
                selected = favoritesOnly,
                onClick = { favoritesOnly = true },
                label = { Text(stringResource(R.string.favorites), fontSize = 11.sp) }
            )
        }
        Spacer(Modifier.height(12.dp))
""",
    "App drawer filter controls",
)
ui = ui.replace(
    'Text(stringResource(R.string.no_apps_found), color = Muted, fontSize = 14.sp)',
    'Text(stringResource(if (favoritesOnly) R.string.no_favorites_found else R.string.no_apps_found), color = Muted, fontSize = 14.sp)',
)
ui = replace_required(
    ui,
    """@Composable
private fun AppIconImage(app: LauncherApp, modifier: Modifier = Modifier, motionEnabled: Boolean) {
    val context = LocalContext.current
    val image = remember(app.packageName, app.activityName) {
        runCatching {
            val drawable: Drawable = context.packageManager.getActivityIcon(
                android.content.ComponentName(app.packageName, app.activityName)
            )
            drawable.toBitmap(width = 192, height = 192).asImageBitmap()
        }.getOrNull()
    }
""",
    """@Composable
private fun AppIconImage(app: LauncherApp, modifier: Modifier = Modifier, motionEnabled: Boolean) {
    val context = LocalContext.current
    val image by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = app.packageName,
        key2 = app.activityName
    ) {
        // PackageManager icon lookup and bitmap conversion can be expensive for large
        // app drawers. Keep that work off the main thread to avoid opening jank.
        value = withContext(Dispatchers.IO) {
            runCatching {
                val drawable: Drawable = context.packageManager.getActivityIcon(
                    ComponentName(app.packageName, app.activityName)
                )
                drawable.toBitmap(width = 128, height = 128).asImageBitmap()
            }.getOrNull()
        }
    }
""",
    "Async app icon loading",
)
ui = ui.replace('Text(label, color = Muted, fontSize = 8.sp, maxLines = 1)', 'Text(label, color = Muted, fontSize = 9.sp, maxLines = 1)')
if "val loadedImage = image" not in ui:
    ui = ui.replace(
        '    val transition = rememberInfiniteTransition(label = "appIconIdle")',
        '    val loadedImage = image' + chr(10) + '    val transition = rememberInfiniteTransition(label = "appIconIdle")',
        1,
    )
ui = ui.replace("        if (image != null) {", "        if (loadedImage != null) {")
ui = ui.replace("                bitmap = image,", "                bitmap = loadedImage,")
UI.write_text(ui, encoding="utf-8")

repo = REPO.read_text(encoding="utf-8")
repo = repo.replace(
    """                val label = resolveInfo.loadLabel(packageManager)?.toString()
                    ?.trim()
                    ?.takeIf(String::isNotEmpty)
""",
    """                val label = resolveInfo.loadLabel(packageManager).toString()
                    .trim()
                    .takeIf(String::isNotEmpty)
""",
)
REPO.write_text(repo, encoding="utf-8")

filter_file = APP / "src/main/java/com/mm2vault/zunolauncher/data/AppFiltering.kt"
filter_file.parent.mkdir(parents=True, exist_ok=True)
filter_file.write_text("""package com.mm2vault.zunolauncher.data

import java.util.Locale

/** Pure app-drawer filtering so search and favorites behave consistently and are testable. */
internal fun filterLauncherApps(
    apps: List<LauncherApp>,
    query: String,
    favoritesOnly: Boolean,
    favoritePackages: Set<String>
): List<LauncherApp> {
    val normalizedQuery = query.trim().lowercase(Locale.ROOT)
    return apps.filter { app ->
        val matchesSearch = normalizedQuery.isBlank() ||
            app.label.lowercase(Locale.ROOT).contains(normalizedQuery) ||
            app.packageName.lowercase(Locale.ROOT).contains(normalizedQuery)
        val matchesFavoriteFilter = !favoritesOnly || app.packageName in favoritePackages
        matchesSearch && matchesFavoriteFilter
    }
}
""", encoding="utf-8")

test_file = APP / "src/test/java/com/mm2vault/zunolauncher/data/AppFilteringTest.kt"
test_file.parent.mkdir(parents=True, exist_ok=True)
test_file.write_text("""package com.mm2vault.zunolauncher.data

import org.junit.Assert.assertEquals
import org.junit.Test

class AppFilteringTest {
    private val apps = listOf(
        LauncherApp("com.example.camera", "com.example.camera.Main", "Camera"),
        LauncherApp("com.example.music", "com.example.music.Main", "Zuno Music"),
        LauncherApp("com.example.notes", "com.example.notes.Main", "Notes")
    )

    @Test
    fun searchMatchesDisplayNameIgnoringCase() {
        assertEquals(listOf("com.example.camera"), filterLauncherApps(apps, "cAmErA", false, emptySet()).map { it.packageName })
    }

    @Test
    fun searchAlsoMatchesPackageName() {
        assertEquals(listOf("com.example.music"), filterLauncherApps(apps, "EXAMPLE.MUSIC", false, emptySet()).map { it.packageName })
    }

    @Test
    fun favoritesFilterUsesPackageIdentity() {
        assertEquals(listOf("com.example.notes"), filterLauncherApps(apps, "", true, setOf("com.example.notes")).map { it.packageName })
    }

    @Test
    fun searchAndFavoritesFiltersAreCombined() {
        assertEquals(emptyList<LauncherApp>(), filterLauncherApps(apps, "camera", true, setOf("com.example.notes")))
    }

    @Test
    fun blankSearchReturnsAllAppsInOriginalOrder() {
        assertEquals(apps, filterLauncherApps(apps, "  ", false, emptySet()))
    }
}
""", encoding="utf-8")

string_values = {
    "values/strings.xml": {
        "default_requested": "Choose Zuno Launcher in the system dialog",
        "no_favorites_found": "No favorite apps yet",
    },
    "values-tr/strings.xml": {
        "default_requested": "Sistem penceresinden Zuno Launcher seçeneğini seç",
        "no_favorites_found": "Henüz favori uygulama yok",
    },
    "values-az/strings.xml": {
        "default_requested": "Sistem pəncərəsindən Zuno Launcher seçimini et",
        "no_favorites_found": "Hələ seçilmiş tətbiq yoxdur",
    },
    "values-ru/strings.xml": {
        "default_requested": "Выберите Zuno Launcher в системном окне",
        "no_favorites_found": "Пока нет избранных приложений",
    },
}
for relative, entries in string_values.items():
    path = APP / "src/main/res" / relative
    content = path.read_text(encoding="utf-8")
    for key, value in entries.items():
        line = f'    <string name="{key}">{value}</string>'
        pattern = rf'    <string name="{key}">.*?</string>'
        if re.search(pattern, content):
            content = re.sub(pattern, line, content)
        else:
            content = content.replace("</resources>", line + "\n</resources>")
    path.write_text(content, encoding="utf-8")

build = APP / "build.gradle.kts"
content = build.read_text(encoding="utf-8")
content = content.replace("compose-bom:2026.09.00", "compose-bom:2026.06.01")
content = content.replace("versionCode = 1", "versionCode = 2")
content = content.replace('versionName = "0.1.0"', 'versionName = "0.2.0"')
build.write_text(content, encoding="utf-8")

manifest = APP / "src/main/AndroidManifest.xml"
content = manifest.read_text(encoding="utf-8").replace('android:roundIcon="@mipmap/ic_launcher"', 'android:roundIcon="@mipmap/ic_launcher_round"')
manifest.write_text(content, encoding="utf-8")

(ROOT / "README.md").write_text("""# Zuno Launcher

Zuno Launcher is an independent Android home-screen app built with Kotlin and Jetpack Compose. Its visual language is a dark Liquid Glass interface with custom-drawn Zuno artwork, moving orbital details and animated icon glyphs.

## Project identity

- Application ID: com.mm2vault.zunolauncher
- Version: 0.2.0 (versionCode = 2)
- Minimum Android: 8.0 (API 26)
- Target SDK: API 36; compile SDK: API 37
- Build: Android Gradle Plugin 9.5.0, Gradle 9.6.0, Kotlin/Compose compiler 2.5.0

## Implemented

- Real Android HOME role plus a normal app-drawer entry point.
- Background app discovery with protection against stale refresh results.
- App drawer search by app name or package ID, with All/Favorites filters.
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

Widget hosting, multi-page layouts, persistent drag-and-drop positions, folders, icon packs, notification dots and backup/restore remain follow-up work. Android continues to own the status bar, navigation bar, recents screen, notifications and lock screen.
""", encoding="utf-8")

(ROOT / "CHANGELOG.md").write_text("""# Changelog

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
""", encoding="utf-8")

(ROOT / ".gitignore").write_text("""# Gradle and Android build output
.gradle/
**/build/
local.properties

# Android Studio
.idea/
*.iml

# Local signing material
*.jks
*.keystore
""", encoding="utf-8")

print("Prepared Zuno Launcher 0.2.0 source.")
