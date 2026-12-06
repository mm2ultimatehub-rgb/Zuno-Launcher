@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.mm2vault.zunolauncher.ui

import android.content.SharedPreferences
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.os.BatteryManager
import android.content.Intent
import android.net.Uri
import android.content.ComponentName
import android.text.format.DateFormat as AndroidDateFormat
import androidx.activity.compose.BackHandler
import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as listItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.core.content.ContextCompat
import com.mm2vault.zunolauncher.R
import com.mm2vault.zunolauncher.data.LauncherApp
import com.mm2vault.zunolauncher.data.HomeWorkspace
import com.mm2vault.zunolauncher.data.LauncherFolder
import com.mm2vault.zunolauncher.data.filterLauncherApps
import com.mm2vault.zunolauncher.data.sortLauncherApps
import com.mm2vault.zunolauncher.data.filterVisibleLauncherApps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private val Night = Color(0xFF0B1214)
private val SoftWhite = Color(0xFFE6F2F2)
private val Muted = Color(0xFF84A0A0)
private val Accents = listOf(
    Color(0xFFA3F0F0),
    Color(0xFFFFB454),
    Color(0xFFFF9DB8),
    Color(0xFF9CCAFF),
    Color(0xFFA6F0A6),
    Color(0xFFCCB4FF)
)

private val LocalLauncherIconShape = staticCompositionLocalOf { "star" }
private val LocalLiquidStyle = staticCompositionLocalOf { true }
private val LocalWaveStrength = staticCompositionLocalOf { 0.5f }
private val LocalAnimationSpeed = staticCompositionLocalOf { 1f }
private val LocalLauncherAccent = staticCompositionLocalOf { Color(0xFFA3F0F0) }

private class LauncherIconShape(private val kind: String) : androidx.compose.ui.graphics.Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): androidx.compose.ui.graphics.Outline {
        val bounds = androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height)
        if (kind == "circle") {
            val circle = Path().apply { addOval(bounds) }
            return androidx.compose.ui.graphics.Outline.Generic(circle)
        }
        if (kind == "pill") {
            val round = androidx.compose.ui.geometry.RoundRect(
                bounds,
                androidx.compose.ui.geometry.CornerRadius(size.minDimension / 2f)
            )
            return androidx.compose.ui.graphics.Outline.Rounded(round)
        }
        val points = when (kind) {
            "star" -> 10
            "sun" -> 16
            "pentagon" -> 5
            "hexagon" -> 6
            "triangle" -> 3
            "square" -> 4
            else -> 10
        }
        val path = Path()
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val radius = size.minDimension * 0.48f
        for (index in 0 until points) {
            val angle = -Math.PI / 2.0 + Math.PI * 2.0 * index / points
            val inner = when (kind) {
                "star" -> index % 2 == 1
                "sun" -> index % 2 == 1
                else -> false
            }
            val innerScale = if (kind == "star") 0.70f else 0.88f
            val r = radius * if (inner) innerScale else 1f
            val x = centerX + kotlin.math.cos(angle).toFloat() * r
            val y = centerY + kotlin.math.sin(angle).toFloat() * r
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return androidx.compose.ui.graphics.Outline.Generic(path)
    }
}

private data class HomeShortcut(
    val key: String,
    val app: LauncherApp? = null,
    val folder: LauncherFolder? = null
)

@Composable
fun ZunoLauncherScreen(
    apps: List<LauncherApp>,
    preferences: SharedPreferences,
    widgetIds: List<Int>,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    onLaunchApp: (LauncherApp) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onChooseWallpaper: () -> Unit,
    onAddWidget: () -> Unit,
    onRemoveWidget: (Int) -> Unit
) {
    val context = LocalContext.current
    var drawerOpen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var hiddenAppsOpen by remember { mutableStateOf(false) }
    var selectedApp by remember { mutableStateOf<LauncherApp?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    BackHandler(enabled = drawerOpen) {
        drawerOpen = false
        searchQuery = ""
    }
    var hiddenPackages by remember { mutableStateOf(preferences.getStringSet(KEY_HIDDEN_APPS, null)?.toSet() ?: emptySet()) }
    var favorites by remember {
        mutableStateOf(preferences.getStringSet(KEY_FAVORITES, null)?.toSet() ?: emptySet())
    }
    var iconScale by remember { mutableFloatStateOf(preferences.getFloat(KEY_ICON_SCALE, 1f)) }
    var homeGridColumns by remember { mutableStateOf(preferences.getInt(KEY_HOME_GRID_COLUMNS, 4).coerceIn(3, 5)) }
    var drawerSortDescending by remember { mutableStateOf(preferences.getBoolean(KEY_DRAWER_SORT_DESCENDING, false)) }
    var liquidStyle by remember { mutableStateOf(preferences.getBoolean(KEY_LIQUID_STYLE, true)) }
    var iconShape by remember { mutableStateOf(preferences.getString(KEY_ICON_SHAPE, "star") ?: "star") }
    var animationSpeed by remember { mutableFloatStateOf(preferences.getFloat(KEY_ANIMATION_SPEED, 1f).coerceIn(0.5f, 2f)) }
    var waveStrength by remember { mutableFloatStateOf(preferences.getFloat(KEY_WAVE_STRENGTH, 0.5f).coerceIn(0f, 1f)) }
    var motionEnabled by remember { mutableStateOf(preferences.getBoolean(KEY_MOTION, true)) }
    var accentIndex by remember { mutableStateOf(preferences.getInt(KEY_ACCENT, 0).coerceIn(0, Accents.lastIndex)) }
    var currentHomePage by remember { mutableStateOf(preferences.getInt(KEY_CURRENT_HOME_PAGE, 0).coerceIn(0, HomeWorkspace.PAGE_COUNT - 1)) }
    var workspaceReady by remember {
        mutableStateOf(!preferences.getString(KEY_HOME_PAGES, null).isNullOrBlank())
    }
    var homePages by remember {
        mutableStateOf(
            HomeWorkspace.decodePages(
                preferences.getString(KEY_HOME_PAGES, null),
                preferences.getStringSet(KEY_FAVORITES, null)?.toList().orEmpty()
            )
        )
    }
    var homeFolders by remember {
        mutableStateOf(HomeWorkspace.decodeFolders(preferences.getString(KEY_HOME_FOLDERS, null)))
    }
    var openedFolderId by remember { mutableStateOf<String?>(null) }
    val accent by animateColorAsState(Accents[accentIndex], tween(500), label = "zunoAccent")

    LaunchedEffect(apps.size) {
        if (!preferences.contains(KEY_FAVORITES) && apps.isNotEmpty()) {
            favorites = apps.asSequence()
                .filterNot { it.packageName == context.packageName }
                .take(5)
                .map { it.packageName }
                .toSet()
        }
    }
    LaunchedEffect(favorites, apps.isNotEmpty()) {
        if (apps.isNotEmpty()) {
            preferences.edit().putStringSet(KEY_FAVORITES, favorites.toSet()).apply()
        }
    }
    LaunchedEffect(hiddenPackages) {
        preferences.edit().putStringSet(KEY_HIDDEN_APPS, hiddenPackages.toSet()).apply()
    }
    LaunchedEffect(iconScale) {
        preferences.edit().putFloat(KEY_ICON_SCALE, iconScale).apply()
    }
    LaunchedEffect(homeGridColumns) {
        preferences.edit().putInt(KEY_HOME_GRID_COLUMNS, homeGridColumns.coerceIn(3, 5)).apply()
    }
    LaunchedEffect(drawerSortDescending) {
        preferences.edit().putBoolean(KEY_DRAWER_SORT_DESCENDING, drawerSortDescending).apply()
    }
    LaunchedEffect(liquidStyle) {
        preferences.edit().putBoolean(KEY_LIQUID_STYLE, liquidStyle).apply()
    }
    LaunchedEffect(iconShape) {
        preferences.edit().putString(KEY_ICON_SHAPE, iconShape).apply()
    }
    LaunchedEffect(animationSpeed) {
        preferences.edit().putFloat(KEY_ANIMATION_SPEED, animationSpeed.coerceIn(0.5f, 2f)).apply()
    }
    LaunchedEffect(waveStrength) {
        preferences.edit().putFloat(KEY_WAVE_STRENGTH, waveStrength.coerceIn(0f, 1f)).apply()
    }
    LaunchedEffect(motionEnabled) {
        preferences.edit().putBoolean(KEY_MOTION, motionEnabled).apply()
    }
    LaunchedEffect(accentIndex) {
        preferences.edit().putInt(KEY_ACCENT, accentIndex).apply()
    }
    LaunchedEffect(homePages, workspaceReady) {
        if (workspaceReady) {
            preferences.edit().putString(KEY_HOME_PAGES, HomeWorkspace.encodePages(homePages)).apply()
        }
    }
    LaunchedEffect(homeFolders) {
        preferences.edit().putString(KEY_HOME_FOLDERS, HomeWorkspace.encodeFolders(homeFolders)).apply()
    }
    LaunchedEffect(currentHomePage) {
        preferences.edit().putInt(KEY_CURRENT_HOME_PAGE, currentHomePage).apply()
    }
    LaunchedEffect(apps) {
        if (apps.isNotEmpty()) {
            val installed = apps.mapTo(HashSet()) { it.packageName }
            hiddenPackages = hiddenPackages.intersect(installed)
            if (!workspaceReady) {
                val legacyFavorites = preferences.getStringSet(KEY_FAVORITES, null)
                    ?.filter { it in installed }
                    .orEmpty()
                val initialPackages = if (legacyFavorites.isNotEmpty()) {
                    legacyFavorites.take(HomeWorkspace.MAX_ITEMS_PER_PAGE)
                } else {
                    apps.asSequence()
                        .filterNot { it.packageName == context.packageName }
                        .take(HomeWorkspace.MAX_ITEMS_PER_PAGE)
                        .map { it.packageName }
                        .toList()
                }.map { HomeWorkspace.APP_PREFIX + it }
                homePages = listOf(initialPackages, emptyList(), emptyList())
                workspaceReady = true
            } else {
                homePages = HomeWorkspace.removeMissingApps(homePages, homeFolders, installed)
                homeFolders = HomeWorkspace.removeMissingFolderApps(homeFolders, installed)
            }
        }
    }

    val appsByPackage = remember(apps) { apps.associateBy { it.packageName } }
    val visibleApps = remember(apps, hiddenPackages) {
        filterVisibleLauncherApps(apps, hiddenPackages)
    }
    val dockApps = remember(favorites, appsByPackage, hiddenPackages) {
        val selected = favorites.asSequence()
            .filterNot { it in hiddenPackages }
            .mapNotNull { appsByPackage[it] }
            .toList()
        sortLauncherApps(selected).take(3)
    }
    val homeItems = remember(homePages, homeFolders, appsByPackage, currentHomePage, hiddenPackages) {
        HomeWorkspace.entriesForPage(homePages, currentHomePage).mapNotNull { token ->
            if (token.startsWith(HomeWorkspace.APP_PREFIX)) {
                val packageName = token.removePrefix(HomeWorkspace.APP_PREFIX)
                if (packageName in hiddenPackages) null else appsByPackage[packageName]?.let {
                    HomeShortcut(token, app = it)
                }
            } else {
                val folderId = token.removePrefix(HomeWorkspace.FOLDER_PREFIX)
                homeFolders.firstOrNull { it.id == folderId && it.packageNames.any { packageName -> packageName !in hiddenPackages } }?.let {
                    HomeShortcut(token, folder = it)
                }
            }
        }
    }
    val homePackages = remember(homePages, homeFolders) {
        HomeWorkspace.allAppPackages(homePages, homeFolders)
    }
    val toggleFavorite: (LauncherApp) -> Unit = { selected ->
        favorites = if (selected.packageName in favorites) {
            favorites - selected.packageName
        } else {
            favorites + selected.packageName
        }
    }
    val toggleHomePlacement: (LauncherApp) -> Unit = { selected ->
        homePages = HomeWorkspace.toggleApp(homePages, currentHomePage, selected.packageName)
    }
    val dropHomeItem: (String, String) -> Unit = { dragged, target ->
        val folderId = java.util.UUID.randomUUID().toString()
        val result = when {
            target.startsWith(HomeWorkspace.FOLDER_PREFIX) -> HomeWorkspace.dropIntoFolder(
                pages = homePages,
                folders = homeFolders,
                pageIndex = currentHomePage,
                draggedToken = dragged,
                targetFolderId = target.removePrefix(HomeWorkspace.FOLDER_PREFIX)
            )
            dragged.startsWith(HomeWorkspace.FOLDER_PREFIX) && target.startsWith(HomeWorkspace.APP_PREFIX) ->
                HomeWorkspace.dropFolderOnApp(
                    pages = homePages,
                    folders = homeFolders,
                    pageIndex = currentHomePage,
                    draggedFolderId = dragged.removePrefix(HomeWorkspace.FOLDER_PREFIX),
                    targetAppToken = target,
                    newFolderId = folderId,
                    folderName = context.getString(R.string.folder)
                )
            else -> HomeWorkspace.dropOnApp(
                pages = homePages,
                folders = homeFolders,
                pageIndex = currentHomePage,
                draggedToken = dragged,
                targetToken = target,
                folderId = folderId,
                folderName = context.getString(R.string.folder)
            )
        }
        homePages = result.first
        homeFolders = result.second
    }
    val reorderHomeItems: (String, String) -> Unit = { dragged, target ->
        homePages = HomeWorkspace.moveEntry(homePages, currentHomePage, dragged, target)
    }

    CompositionLocalProvider(
        LocalLauncherIconShape provides iconShape,
        LocalLiquidStyle provides liquidStyle,
        LocalWaveStrength provides waveStrength,
        LocalAnimationSpeed provides animationSpeed,
        LocalLauncherAccent provides accent
    ) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Transparent)) {
        AmbientBackground(accent = accent, motionEnabled = motionEnabled)

        AnimatedContent(
            targetState = drawerOpen,
            transitionSpec = {
                if (targetState) {
                    (fadeIn(tween(220)) + slideInVertically(tween(320, easing = FastOutSlowInEasing)) { it / 9 }) togetherWith
                        (fadeOut(tween(160)) + slideOutVertically(tween(220)) { it / 12 })
                } else {
                    (fadeIn(tween(220)) + slideInVertically(tween(280)) { it / 14 }) togetherWith
                        (fadeOut(tween(140)) + slideOutVertically(tween(220)) { it / 10 })
                }
            },
            label = "launcherPages"
        ) { showDrawer ->
            if (showDrawer) {
                AppDrawer(
                    apps = visibleApps,
                    favorites = favorites,
                    homePackages = homePackages,
                    query = searchQuery,
                    accent = accent,
                    motionEnabled = motionEnabled,
                    sortDescending = drawerSortDescending,
                    onSortDescendingChange = { drawerSortDescending = it },
                    onOpenSettings = { settingsOpen = true },
                    onQueryChange = { searchQuery = it },
                    onBack = { drawerOpen = false; searchQuery = "" },
                    onLaunch = onLaunchApp,
                    onToggleFavorite = { app -> selectedApp = app }
                )
            } else {
                HomePage(
                    items = homeItems,
                    dockApps = dockApps,
                    widgetIds = widgetIds,
                    appWidgetHost = appWidgetHost,
                    appWidgetManager = appWidgetManager,
                    onAddWidget = onAddWidget,
                    onRemoveWidget = onRemoveWidget,
                    pageIndex = currentHomePage,
                    pageCount = HomeWorkspace.PAGE_COUNT,
                    accent = accent,
                    iconScale = iconScale,
                    gridColumns = homeGridColumns,
                    motionEnabled = motionEnabled,
                    onOpenDrawer = { searchQuery = ""; drawerOpen = true },
                    onOpenSettings = { settingsOpen = true },
                    onChooseWallpaper = onChooseWallpaper,
                    onLaunch = onLaunchApp,
                    onPageChange = { currentHomePage = it.coerceIn(0, HomeWorkspace.PAGE_COUNT - 1) },
                    onDropOn = dropHomeItem,
                    onReorder = reorderHomeItems,
                    onOpenFolder = { openedFolderId = it }
                )
            }
        }

        val openedFolder = homeFolders.firstOrNull { it.id == openedFolderId }
        if (openedFolder != null) {
            FolderContentsSheet(
                folder = openedFolder,
                apps = openedFolder.packageNames.filterNot { it in hiddenPackages }.mapNotNull { appsByPackage[it] },
                accent = accent,
                motionEnabled = motionEnabled,
                onLaunch = { app ->
                    openedFolderId = null
                    onLaunchApp(app)
                },
                onRename = { name ->
                    homeFolders = HomeWorkspace.renameFolder(homeFolders, openedFolder.id, name)
                },
                onRemoveApp = { packageName ->
                    val result = HomeWorkspace.removeAppFromFolder(
                        homePages, homeFolders, openedFolder.id, packageName
                    )
                    homePages = result.first
                    homeFolders = result.second
                },
                onRemoveFolder = {
                    val result = HomeWorkspace.removeFolder(
                        homePages, homeFolders, currentHomePage, openedFolder.id
                    )
                    homePages = result.first
                    homeFolders = result.second
                    openedFolderId = null
                },
                onDismiss = { openedFolderId = null }
            )
        }

        if (settingsOpen) {
            LauncherSettingsSheet(
                iconScale = iconScale,
                widgetCount = widgetIds.size,
                onAddWidget = onAddWidget,
                onIconScaleChange = { iconScale = it },
                liquidStyle = liquidStyle,
                onLiquidStyleChange = { liquidStyle = it },
                iconShape = iconShape,
                onIconShapeChange = { iconShape = it },
                animationSpeed = animationSpeed,
                onAnimationSpeedChange = { animationSpeed = it },
                waveStrength = waveStrength,
                onWaveStrengthChange = { waveStrength = it },
                homeGridColumns = homeGridColumns,
                onHomeGridColumnsChange = { homeGridColumns = it.coerceIn(3, 5) },
                motionEnabled = motionEnabled,
                onMotionChange = { motionEnabled = it },
                accentIndex = accentIndex,
                onAccentChange = { accentIndex = it },
                onSetDefault = onSetDefaultLauncher,
                onChooseWallpaper = onChooseWallpaper,
                hiddenAppsCount = hiddenPackages.size,
                onManageHiddenApps = {
                    settingsOpen = false
                    hiddenAppsOpen = true
                },
                onDismiss = { settingsOpen = false }
            )
        }
        if (hiddenAppsOpen) {
            HiddenAppsSheet(
                apps = apps,
                hiddenPackages = hiddenPackages,
                accent = accent,
                motionEnabled = motionEnabled,
                onToggleHidden = { app ->
                    hiddenPackages = if (app.packageName in hiddenPackages) {
                        hiddenPackages - app.packageName
                    } else {
                        hiddenPackages + app.packageName
                    }
                },
                onDismiss = { hiddenAppsOpen = false }
            )
        }
        selectedApp?.let { app ->
            AppActionsSheet(
                app = app,
                accent = accent,
                isFavorite = app.packageName in favorites,
                isPinned = app.packageName in homePackages,
                onLaunch = {
                    selectedApp = null
                    onLaunchApp(app)
                },
                onToggleFavorite = {
                    toggleFavorite(app)
                    selectedApp = null
                },
                onToggleHome = {
                    toggleHomePlacement(app)
                    selectedApp = null
                },
                onAppInfo = {
                    selectedApp = null
                    runCatching {
                        context.startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:${app.packageName}")
                        })
                    }
                },
                onHide = {
                    hiddenPackages = hiddenPackages + app.packageName
                    selectedApp = null
                },
                onUninstall = {
                    selectedApp = null
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_DELETE).apply {
                            data = Uri.parse("package:${app.packageName}")
                        })
                    }
                },
                onDismiss = { selectedApp = null }
            )
        }
    }
    }
}

@Composable
private fun HomePage(
    items: List<HomeShortcut>,
    dockApps: List<LauncherApp>,
    widgetIds: List<Int>,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    onAddWidget: () -> Unit,
    onRemoveWidget: (Int) -> Unit,
    pageIndex: Int,
    pageCount: Int,
    accent: Color,
    iconScale: Float,
    gridColumns: Int,
    motionEnabled: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onChooseWallpaper: () -> Unit,
    onLaunch: (LauncherApp) -> Unit,
    onPageChange: (Int) -> Unit,
    onDropOn: (String, String) -> Unit,
    onReorder: (String, String) -> Unit,
    onOpenFolder: (String) -> Unit
) {
    val context = LocalContext.current
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var draggingKey by remember { mutableStateOf<String?>(null) }
    var itemCenters by remember { mutableStateOf<Map<String, Offset>>(emptyMap()) }
    LaunchedEffect(items) {
        val visibleKeys = items.take(HomeWorkspace.MAX_ITEMS_PER_PAGE).mapTo(HashSet()) { it.key }
        itemCenters = itemCenters.filterKeys { it in visibleKeys }
    }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp)
            .pointerInput(onOpenDrawer) {
                var dragDistance = 0f
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount -> dragDistance += dragAmount },
                    onDragEnd = {
                        if (dragDistance < -72f) onOpenDrawer()
                        dragDistance = 0f
                    },
                    onDragCancel = { dragDistance = 0f }
                )
            }
            .pointerInput(pageIndex, pageCount, onPageChange) {
                var dragDistance = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, amount ->
                        dragDistance += amount
                        change.consume()
                    },
                    onDragEnd = {
                        if (dragDistance < -72f && pageIndex < pageCount - 1) onPageChange(pageIndex + 1)
                        if (dragDistance > 72f && pageIndex > 0) onPageChange(pageIndex - 1)
                        dragDistance = 0f
                    },
                    onDragCancel = { dragDistance = 0f }
                )
            },
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ZunoWordmark(accent = accent, motionEnabled = motionEnabled)
            Spacer(Modifier.weight(1f))
            GlassIconButton(
                glyph = Glyph.SETTINGS,
                accent = accent,
                contentDescription = stringResource(R.string.open_settings),
                onClick = onOpenSettings
            )
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.your_space),
            color = accent.copy(alpha = 0.92f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.8.sp
        )
        Spacer(Modifier.height(10.dp))
        LiquidClockCard(time = time, date = date, accent = accent, motionEnabled = motionEnabled)

        Spacer(Modifier.height(30.dp))
        SearchSurface(accent = accent, onClick = onOpenDrawer)

        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.home_page_title, pageIndex + 1, pageCount),
                color = SoftWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.drag_to_arrange),
                color = Muted.copy(alpha = 0.8f),
                fontSize = 8.sp,
                maxLines = 1
            )
        }
        Spacer(Modifier.height(18.dp))
        if (items.isEmpty()) {
            GlassSurface(
                modifier = Modifier.fillMaxWidth().weight(1f).heightIn(min = 118.dp).clickable(onClick = onOpenDrawer),
                shape = RoundedCornerShape(26.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    GlyphIcon(Glyph.GRID, accent, Modifier.size(24.dp))
                    Text(
                        text = stringResource(R.string.empty_home_page),
                        color = Muted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(gridColumns.coerceIn(3, 5)),
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                if (pageIndex == 0 && widgetIds.isNotEmpty()) {
                    item(
                        key = "hosted_widgets_header",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        GlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(stringResource(R.string.home_widgets), color = SoftWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text(stringResource(R.string.widget_count, widgetIds.size), color = Muted, fontSize = 9.sp)
                                }
                                SoftChoiceChip(
                                    label = stringResource(R.string.add_widget),
                                    selected = true,
                                    onClick = onAddWidget,
                                    compact = true
                                )
                            }
                        }
                    }
                    items(
                        items = widgetIds,
                        key = { "hosted_widget_$it" },
                        span = { GridItemSpan(maxLineSpan) }
                    ) { widgetId ->
                        NativeWidgetCard(
                            widgetId = widgetId,
                            appWidgetHost = appWidgetHost,
                            appWidgetManager = appWidgetManager,
                            onRemove = { onRemoveWidget(widgetId) },
                            modifier = Modifier.fillMaxWidth().height(180.dp)
                        )
                    }
                }
                gridItems(items, key = { it.key }) { item ->
                    val scale by animateFloatAsState(
                        targetValue = if (draggingKey == item.key) 0.88f else 1f,
                        animationSpec = spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMedium),
                        label = "homeItemDragScale"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coordinates ->
                                val center = coordinates.positionInRoot() + Offset(
                                    coordinates.size.width / 2f,
                                    coordinates.size.height / 2f
                                )
                                itemCenters = itemCenters + (item.key to center)
                            }
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .pointerInput(item.key, pageIndex, items) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingKey = item.key
                                        dragOffset = Offset.Zero
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragOffset += amount
                                    },
                                    onDragEnd = {
                                        val origin = itemCenters[item.key]
                                        val destination = origin?.plus(dragOffset)
                                        if (destination != null) {
                                            val nearest = itemCenters.entries.minByOrNull { (_, center) ->
                                                (center - destination).getDistance()
                                            }
                                            if (nearest != null && nearest.key != item.key) {
                                                val distance = (nearest.value - destination).getDistance()
                                                if (distance <= 52.dp.toPx()) {
                                                    onDropOn(item.key, nearest.key)
                                                } else {
                                                    onReorder(item.key, nearest.key)
                                                }
                                            }
                                        }
                                        draggingKey = null
                                        dragOffset = Offset.Zero
                                    },
                                    onDragCancel = {
                                        draggingKey = null
                                        dragOffset = Offset.Zero
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.app != null) {
                            AppShortcut(
                                app = item.app,
                                accent = accent,
                                iconSize = (54 * iconScale).dp,
                                motionEnabled = motionEnabled,
                                onClick = { onLaunch(item.app) }
                            )
                        } else if (item.folder != null) {
                            FolderShortcut(
                                folder = item.folder,
                                accent = accent,
                                onClick = { onOpenFolder(item.folder.id) }
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(19.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(pageCount) { index ->
                val selected = index == pageIndex
                val indicatorWidth by animateFloatAsState(
                    targetValue = if (selected) 22f else 7f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                    label = "pageIndicatorWidth"
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .width(indicatorWidth.dp)
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(if (selected) accent else Color.White.copy(alpha = 0.22f))
                        .clickable { onPageChange(index) }
                )
            }
        }

        Spacer(Modifier.height(28.dp))
        GlassSurface(
            modifier = Modifier.fillMaxWidth().height(76.dp),
            shape = RoundedCornerShape(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                dockApps.forEach { app ->
                    DockAppAction(app = app, motionEnabled = motionEnabled) {
                        onLaunch(app)
                    }
                }
                DockAction(Glyph.GRID, accent, stringResource(R.string.all_apps), onOpenDrawer, motionEnabled)
                DockAction(Glyph.SETTINGS, accent, stringResource(R.string.open_settings), onOpenSettings, motionEnabled)
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun LiquidClockCard(
    time: String,
    date: String,
    accent: Color,
    motionEnabled: Boolean
) {
    val context = LocalContext.current
    var batteryPercent by remember { mutableIntStateOf(0) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: android.content.Context?, intent: Intent?) {
                if (intent == null) return
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                if (level >= 0 && scale > 0) {
                    batteryPercent = (level * 100 / scale).coerceIn(0, 100)
                }
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    val speed = LocalAnimationSpeed.current
    val waveStrength = LocalWaveStrength.current
    val liquidStyle = LocalLiquidStyle.current
    val transition = rememberInfiniteTransition(label = "liquidClockWave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            tween((4_600f / speed).toInt().coerceAtLeast(700), easing = FastOutSlowInEasing),
            RepeatMode.Restart
        ),
        label = "liquidClockPhase"
    )
    val cardShape = RoundedCornerShape(30.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(154.dp)
            .shadow(18.dp, cardShape, clip = false)
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF142629), Color(0xFF102023), Color(0xFF0D191B))
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.19f), Color.White.copy(alpha = 0.025f))),
                cardShape
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val level = (batteryPercent / 100f).coerceIn(0f, 1f)
            if (liquidStyle && level > 0.01f) {
                val baseY = size.height * (1f - level)
                val amplitude = size.height * 0.035f * waveStrength * if (motionEnabled) 1f else 0f
                val path = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, baseY)
                    for (step in 0..36) {
                        val u = step / 36f
                        lineTo(
                            size.width * u,
                            baseY + kotlin.math.sin(u * Math.PI * 2.0 + phase).toFloat() * amplitude
                        )
                    }
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(
                    path,
                    Brush.verticalGradient(
                        colors = listOf(accent.copy(alpha = 0.23f), accent.copy(alpha = 0.07f)),
                        startY = baseY.coerceAtLeast(0f),
                        endY = size.height
                    )
                )
                drawLine(
                    accent.copy(alpha = 0.48f),
                    Offset(0f, baseY),
                    Offset(size.width, baseY),
                    1.dp.toPx()
                )
            }
            drawCircle(
                Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.12f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.92f, size.height * 0.12f)
            )
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    date.uppercase(Locale.getDefault()),
                    color = Muted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                GlassSurface(
                    modifier = Modifier.height(29.dp),
                    shape = RoundedCornerShape(999.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        stringResource(R.string.battery_percent, batteryPercent),
                        color = SoftWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 11.dp)
                    )
                }
            }
            Text(
                time,
                color = SoftWhite,
                fontSize = 57.sp,
                lineHeight = 61.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-2.7).sp
            )
        }
    }
}

@Composable
private fun NativeWidgetCard(
    widgetId: Int,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val providerInfo = remember(widgetId) { appWidgetManager.getAppWidgetInfo(widgetId) }
    val accent = LocalLauncherAccent.current
    val removeDescription = stringResource(R.string.remove_widget)
    val cardShape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .shadow(18.dp, cardShape, clip = false)
            .clip(cardShape)
            .background(Brush.linearGradient(listOf(Color(0xFF173335), Color(0xFF102123), Color(0xFF0C191B))))
            .border(1.dp, Color.White.copy(alpha = 0.15f), cardShape)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.13f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.08f),
                    radius = size.maxDimension * 0.7f
                ),
                radius = size.maxDimension * 0.7f,
                center = Offset(size.width * 0.92f, size.height * 0.08f)
            )
        }
        if (providerInfo != null) {
            AndroidView(
                factory = { widgetContext ->
                    appWidgetHost.createView(widgetContext, widgetId, providerInfo)
                },
                modifier = Modifier.fillMaxSize().padding(5.dp)
            )
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.widget_unavailable), color = Muted, fontSize = 12.sp)
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(28.dp)
                .clip(CircleShape)
                .background(Color(0xCC102426))
                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                .clickable(onClick = onRemove)
                .semantics { contentDescription = removeDescription },
            contentAlignment = Alignment.Center
        ) {
            GlyphIcon(Glyph.CLOSE, SoftWhite, Modifier.size(11.dp))
        }
    }
}

@Composable
private fun SearchSurface(accent: Color, onClick: () -> Unit) {
    GlassSurface(
        modifier = Modifier.fillMaxWidth().height(58.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlyphIcon(Glyph.SEARCH, accent, Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.search_apps), color = Muted, fontSize = 13.sp)
            Spacer(Modifier.weight(1f))
            Text("⌘", color = accent.copy(alpha = 0.8f), fontSize = 15.sp, fontWeight = FontWeight.Light)
        }
    }
}

@Composable
private fun SoftChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val accent = LocalLauncherAccent.current
    val chipShape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .clip(chipShape)
            .background(
                if (selected) Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.86f)))
                else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.065f), Color.White.copy(alpha = 0.025f)))
            )
            .border(
                1.dp,
                if (selected) Color.White.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.09f),
                chipShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 6.dp else 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF0B292A) else SoftWhite,
            fontSize = if (compact) 9.sp else 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun AppDrawer(
    apps: List<LauncherApp>,
    favorites: Set<String>,
    homePackages: Set<String>,
    query: String,
    accent: Color,
    motionEnabled: Boolean,
    sortDescending: Boolean,
    onSortDescendingChange: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onLaunch: (LauncherApp) -> Unit,
    onToggleFavorite: (LauncherApp) -> Unit
) {
    val appSnapshot = apps.toList()
    var favoritesOnly by remember { mutableStateOf(false) }
    val orderedApps = remember(appSnapshot, sortDescending) {
        sortLauncherApps(appSnapshot, descending = sortDescending)
    }
    val filtered = remember(orderedApps, query, favorites, favoritesOnly) {
        filterLauncherApps(orderedApps, query, favoritesOnly, favorites)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.all_apps), color = SoftWhite, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.apps_count, filtered.size), color = Muted, fontSize = 11.sp, letterSpacing = 0.8.sp)
            }
            GlassIconButton(Glyph.SETTINGS, accent, stringResource(R.string.open_settings), onOpenSettings)
            Spacer(Modifier.width(8.dp))
            GlassIconButton(Glyph.CLOSE, accent, stringResource(R.string.close), onBack)
        }
        Spacer(Modifier.height(20.dp))
        DrawerSearchField(value = query, accent = accent, onValueChange = onQueryChange)
        Spacer(Modifier.height(12.dp))
        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SoftChoiceChip(stringResource(R.string.all_apps), !favoritesOnly, { favoritesOnly = false })
                SoftChoiceChip(stringResource(R.string.favorites), favoritesOnly, { favoritesOnly = true })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.sort_apps), color = Muted, fontSize = 10.sp)
            SoftChoiceChip(stringResource(R.string.sort_a_z), !sortDescending, { onSortDescendingChange(false) }, compact = true)
            SoftChoiceChip(stringResource(R.string.sort_z_a), sortDescending, { onSortDescendingChange(true) }, compact = true)
        }
        Spacer(Modifier.height(12.dp))
        if (filtered.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(stringResource(if (favoritesOnly) R.string.no_favorites_found else R.string.no_apps_found), color = Muted, fontSize = 14.sp)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 78.dp),
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(17.dp)
            ) {
                items(filtered, key = { "${it.packageName}/${it.activityName}" }) { app ->
                    AppDrawerItem(
                        app = app,
                        isPinned = app.packageName in homePackages,
                        accent = accent,
                        motionEnabled = motionEnabled,
                        onClick = { onLaunch(app) },
                        onLongClick = { onToggleFavorite(app) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerSearchField(value: String, accent: Color, onValueChange: (String) -> Unit) {
    GlassSurface(modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(20.dp)) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlyphIcon(Glyph.SEARCH, accent, Modifier.size(18.dp))
            Spacer(Modifier.width(11.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = TextStyle(color = SoftWhite, fontSize = 14.sp),
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) Text(stringResource(R.string.search_apps), color = Muted, fontSize = 13.sp)
                        inner()
                    }
                }
            )
            if (value.isNotEmpty()) {
                TextButton(onClick = { onValueChange("") }) { Text("×", color = Muted, fontSize = 18.sp) }
            }
        }
    }
}

@Composable
private fun AppDrawerItem(
    app: LauncherApp,
    isPinned: Boolean,
    accent: Color,
    motionEnabled: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val tileShape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(tileShape)
            .background(Brush.linearGradient(listOf(Color(0xB21C3436), Color(0x78121F21))))
            .border(1.dp, Color.White.copy(alpha = 0.075f), tileShape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 3.dp, vertical = 11.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            AppIconImage(app, Modifier.size(56.dp), motionEnabled)
            if (isPinned) {
                Box(
                    modifier = Modifier.align(Alignment.BottomEnd).size(15.dp)
                        .clip(CircleShape).background(accent).border(2.dp, Color(0xFF102023), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.size(7.dp)) {
                        drawLine(Color(0xFF081019), Offset(size.width * 0.18f, size.height * 0.55f), Offset(size.width * 0.42f, size.height * 0.78f), 1.5.dp.toPx(), StrokeCap.Round)
                        drawLine(Color(0xFF081019), Offset(size.width * 0.42f, size.height * 0.78f), Offset(size.width * 0.86f, size.height * 0.2f), 1.5.dp.toPx(), StrokeCap.Round)
                    }
                }
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = app.label,
            color = SoftWhite.copy(alpha = 0.94f),
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AppShortcut(
    app: LauncherApp,
    accent: Color,
    iconSize: Dp,
    motionEnabled: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIconImage(app, Modifier.size(iconSize), motionEnabled = motionEnabled)
        Spacer(Modifier.height(8.dp))
        Text(
            text = app.label,
            color = SoftWhite.copy(alpha = 0.9f),
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}


@Composable
private fun FolderShortcut(
    folder: LauncherFolder,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val folderShape = RoundedCornerShape(21.dp)
        Box(
            modifier = Modifier
                .size(58.dp)
                .shadow(12.dp, folderShape, clip = false)
                .clip(folderShape)
                .background(Brush.linearGradient(listOf(Color(0xFF1A383A), Color(0xFF102426), Color(0xFF0D1B1D))))
                .border(1.dp, accent.copy(alpha = 0.27f), folderShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val base = size.height * 0.72f
                val wave = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, base)
                    for (step in 0..20) {
                        val u = step / 20f
                        lineTo(size.width * u, base + kotlin.math.sin(u * Math.PI * 2.0).toFloat() * size.height * 0.025f)
                    }
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(wave, accent.copy(alpha = 0.15f))
                drawCircle(
                    Brush.radialGradient(listOf(accent.copy(alpha = 0.19f), Color.Transparent)),
                    radius = size.minDimension * 0.52f,
                    center = Offset(size.width * 0.8f, size.height * 0.16f)
                )
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(2) { Box(Modifier.size(10.dp).clip(RoundedCornerShape(4.dp)).background(accent.copy(alpha = 0.92f))) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(2) { Box(Modifier.size(10.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.72f))) }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = folder.name,
            color = SoftWhite.copy(alpha = 0.9f),
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FolderContentsSheet(
    folder: LauncherFolder,
    apps: List<LauncherApp>,
    accent: Color,
    motionEnabled: Boolean,
    onLaunch: (LauncherApp) -> Unit,
    onRename: (String) -> Unit,
    onRemoveApp: (String) -> Unit,
    onRemoveFolder: () -> Unit,
    onDismiss: () -> Unit
) {
    var editingName by remember(folder.id) { mutableStateOf(false) }
    var nameDraft by remember(folder.id, folder.name) { mutableStateOf(folder.name) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF102023),
        contentColor = SoftWhite,
        dragHandle = {
            Box(
                Modifier.padding(top = 12.dp, bottom = 7.dp).size(width = 38.dp, height = 4.dp)
                    .clip(CircleShape).background(Color.White.copy(alpha = 0.26f))
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            if (editingName) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassSurface(
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        BasicTextField(
                            value = nameDraft,
                            onValueChange = { nameDraft = it.take(24) },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                            singleLine = true,
                            textStyle = TextStyle(color = SoftWhite, fontSize = 14.sp)
                        )
                    }
                    TextButton(onClick = {
                        onRename(nameDraft)
                        editingName = false
                    }) { Text(stringResource(R.string.save), color = accent) }
                    TextButton(onClick = {
                        nameDraft = folder.name
                        editingName = false
                    }) { Text(stringResource(R.string.cancel), color = Muted) }
                }
            } else {
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(folder.name, color = SoftWhite, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                            Text(stringResource(R.string.folder_apps_count, apps.size), color = Muted, fontSize = 10.sp)
                        }
                        SoftChoiceChip(stringResource(R.string.folder_rename), false, {
                            nameDraft = folder.name
                            editingName = true
                        }, compact = true)
                    }
                }
            }

            if (apps.isEmpty()) {
                Text(stringResource(R.string.no_apps_found), color = Muted, fontSize = 13.sp)
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 92.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    gridItems(apps, key = { it.packageName }) { app ->
                        FolderAppTile(
                            app = app,
                            motionEnabled = motionEnabled,
                            onLaunch = { onLaunch(app) },
                            onRemove = { onRemoveApp(app.packageName) }
                        )
                    }
                }
            }

            TextButton(onClick = onRemoveFolder, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.remove_folder), color = Color(0xFFFFA5B5))
            }
        }
    }
}

@Composable
private fun FolderAppTile(
    app: LauncherApp,
    motionEnabled: Boolean,
    onLaunch: () -> Unit,
    onRemove: () -> Unit
) {
    val removeLabel = stringResource(R.string.remove_from_folder)
    Box(modifier = Modifier.fillMaxWidth()) {
        val tileShape = RoundedCornerShape(22.dp)
        GlassSurface(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).clickable(onClick = onLaunch),
            shape = tileShape
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppIconImage(app, Modifier.size(54.dp), motionEnabled)
                Spacer(Modifier.height(7.dp))
                Text(
                    text = app.label,
                    color = SoftWhite.copy(alpha = 0.94f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
        Box(
            modifier = Modifier.align(Alignment.TopEnd)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color(0xFF234346))
                .border(1.dp, Color.White.copy(alpha = 0.20f), CircleShape)
                .clickable(onClick = onRemove)
                .semantics { contentDescription = removeLabel },
            contentAlignment = Alignment.Center
        ) {
            GlyphIcon(Glyph.CLOSE, SoftWhite, Modifier.size(10.dp))
        }
    }
}

@Composable
private fun AppIconImage(app: LauncherApp, modifier: Modifier = Modifier, motionEnabled: Boolean) {
    val iconShapeKind = LocalLauncherIconShape.current
    val frameShape = remember(iconShapeKind) { LauncherIconShape(iconShapeKind) }
    val liquidStyle = LocalLiquidStyle.current
    val waveStrength = LocalWaveStrength.current
    val animationSpeed = LocalAnimationSpeed.current
    val accent = LocalLauncherAccent.current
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
    val loadedImage = image
    val transition = rememberInfiniteTransition(label = "appIconIdle")
    val idleScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (motionEnabled) 1.025f else 1f,
        animationSpec = infiniteRepeatable(tween((2_700f / animationSpeed).toInt().coerceAtLeast(650), easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "appIconBreath"
    )
    val scale by animateFloatAsState(
        targetValue = idleScale,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow),
        label = "appIconScale"
    )

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(12.dp, frameShape, clip = false)
            .clip(frameShape)
            .background(
                if (liquidStyle) Brush.linearGradient(listOf(Color(0xFF1A3638), Color(0xFF102427), Color(0xFF0E1B1D)))
                else Brush.linearGradient(listOf(Color(0xFF172729), Color(0xFF101D1F)))
            )
            .border(0.9.dp, Color.White.copy(alpha = 0.17f), frameShape),
        contentAlignment = Alignment.Center
    ) {
        if (liquidStyle) {
            Canvas(Modifier.fillMaxSize()) {
                val phase = if (motionEnabled) System.nanoTime() / 1_000_000_000f * animationSpeed else 0f
                val baseY = size.height * 0.72f
                val amplitude = size.height * 0.035f * waveStrength
                val path = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, baseY)
                    for (step in 0..24) {
                        val u = step / 24f
                        lineTo(size.width * u, baseY + kotlin.math.sin(u * Math.PI * 2.0 + phase).toFloat() * amplitude)
                    }
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(path, accent.copy(alpha = 0.16f))
            }
        }
        if (loadedImage != null) {
            androidx.compose.foundation.Image(
                bitmap = loadedImage,
                contentDescription = app.label,
                modifier = Modifier.fillMaxSize(0.76f).clip(RoundedCornerShape(12.dp))
            )
        } else {
            Text(app.label.take(1).uppercase(), color = SoftWhite, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun DockAppAction(
    app: LauncherApp,
    motionEnabled: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.width(48.dp).clickable(onClick = onClick).padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIconImage(app, Modifier.size(34.dp), motionEnabled)
        Spacer(Modifier.height(3.dp))
        Text(
            text = app.label,
            color = Muted,
            fontSize = 8.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DockAction(
    glyph: Glyph,
    accent: Color,
    label: String,
    onClick: () -> Unit,
    motionEnabled: Boolean
) {
    Column(
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlyphIcon(glyph, accent, Modifier.size(22.dp), animated = motionEnabled)
        Spacer(Modifier.height(4.dp))
        Text(label, color = Muted, fontSize = 9.sp, maxLines = 1)
    }
}

@Composable
private fun GlassIconButton(
    glyph: Glyph,
    accent: Color,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier.size(44.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.055f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        GlyphIcon(glyph, accent, Modifier.size(19.dp), animated = true)
    }
}

@Composable
private fun ZunoWordmark(accent: Color, motionEnabled: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        ZunoBrandMark(accent, motionEnabled, Modifier.size(42.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text("ZUNO", color = SoftWhite, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.4.sp)
            Text("LAUNCHER", color = accent.copy(alpha = 0.86f), fontSize = 7.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.5.sp)
        }
    }
}

@Composable
private fun ZunoBrandMark(accent: Color, motionEnabled: Boolean, modifier: Modifier = Modifier) {
    val animationSpeed = LocalAnimationSpeed.current
    val transition = rememberInfiniteTransition(label = "brandOrbit")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (motionEnabled) 360f else 0f,
        animationSpec = infiniteRepeatable(tween((9_000f / animationSpeed).toInt().coerceAtLeast(900), easing = androidx.compose.animation.core.LinearEasing)),
        label = "brandRotation"
    )
    Canvas(modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.38f
        drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = 0.27f), Color.Transparent), center, radius * 1.65f), radius * 1.65f, center)
        rotate(angle, center) {
            drawArc(
                brush = Brush.sweepGradient(listOf(accent.copy(alpha = 0.04f), accent, Color.White.copy(alpha = 0.8f), accent.copy(alpha = 0.04f))),
                startAngle = 205f,
                sweepAngle = 285f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = size.minDimension * 0.035f, cap = StrokeCap.Round)
            )
        }
        val z = Path().apply {
            moveTo(size.width * 0.27f, size.height * 0.32f)
            lineTo(size.width * 0.73f, size.height * 0.32f)
            lineTo(size.width * 0.29f, size.height * 0.69f)
            lineTo(size.width * 0.73f, size.height * 0.69f)
        }
        drawPath(z, SoftWhite, style = Stroke(width = size.minDimension * 0.085f, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        drawCircle(accent, size.minDimension * 0.045f, Offset(size.width * 0.74f, size.height * 0.25f))
    }
}

@Composable
private fun OrbitalClockMark(accent: Color, motionEnabled: Boolean) {
    val animationSpeed = LocalAnimationSpeed.current
    val transition = rememberInfiniteTransition(label = "clockOrbit")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (motionEnabled) 360f else 0f,
        animationSpec = infiniteRepeatable(tween((18_000f / animationSpeed).toInt().coerceAtLeast(1_200), easing = androidx.compose.animation.core.LinearEasing)),
        label = "clockRotation"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = if (motionEnabled) 1.06f else 1f,
        animationSpec = infiniteRepeatable(tween((2_500f / animationSpeed).toInt().coerceAtLeast(500), easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "clockPulse"
    )
    Canvas(Modifier.size(118.dp).graphicsLayer { scaleX = pulse; scaleY = pulse }) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.36f
        drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = 0.18f), Color.Transparent), c, r * 1.9f), r * 1.9f, c)
        drawCircle(Color.White.copy(alpha = 0.1f), r, c, style = Stroke(width = 1.dp.toPx()))
        rotate(rotation, c) {
            drawArc(accent.copy(alpha = 0.85f), 210f, 105f, false, Offset(c.x - r, c.y - r), Size(r * 2, r * 2), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(Color.White, 3.2.dp.toPx(), Offset(c.x + r, c.y))
        }
        rotate(-rotation * 0.55f, c) {
            drawArc(Color.White.copy(alpha = 0.34f), 25f, 80f, false, Offset(c.x - r * 0.72f, c.y - r * 0.72f), Size(r * 1.44f, r * 1.44f), style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round))
        }
        drawCircle(accent, 3.dp.toPx(), c)
    }
}

@Composable
private fun AmbientBackground(accent: Color, motionEnabled: Boolean) {
    val animationSpeed = LocalAnimationSpeed.current
    val transition = rememberInfiniteTransition(label = "ambientFlow")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (motionEnabled) 1f else 0f,
        animationSpec = infiniteRepeatable(tween((16_000f / animationSpeed).toInt().coerceAtLeast(1_500), easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ambientPhase"
    )
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Color.Black.copy(alpha = 0.34f))
        val first = Offset(w * (0.06f + phase * 0.08f), h * 0.22f)
        val second = Offset(w * (0.93f - phase * 0.1f), h * 0.66f)
        drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = 0.16f), Color.Transparent), first, w * 0.7f), w * 0.7f, first)
        drawCircle(Brush.radialGradient(listOf(Color(0xFF314D78).copy(alpha = 0.18f), Color.Transparent), second, w * 0.52f), w * 0.52f, second)
        val orbitCenter = Offset(w * 0.78f, h * 0.23f)
        rotate(phase * 24f, orbitCenter) {
            drawArc(Color.White.copy(alpha = 0.045f), 18f, 125f, false, Offset(orbitCenter.x - 100.dp.toPx(), orbitCenter.y - 100.dp.toPx()), Size(200.dp.toPx(), 200.dp.toPx()), style = Stroke(width = 1.dp.toPx()))
        }
        // Fine highlight strokes make the background feel layered without expensive real-time blur.
        drawLine(Color.White.copy(alpha = 0.025f), Offset(0f, h * 0.47f), Offset(w, h * 0.47f), 1.dp.toPx())
    }
}

private enum class Glyph { SEARCH, GRID, SETTINGS, WALLPAPER, CLOSE, SPARK }

@Composable
private fun GlyphIcon(
    glyph: Glyph,
    accent: Color,
    modifier: Modifier = Modifier,
    animated: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "glyphMotion")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (animated && glyph == Glyph.SPARK) 360f else 0f,
        animationSpec = infiniteRepeatable(tween(12_000, easing = androidx.compose.animation.core.LinearEasing)),
        label = "glyphRotation"
    )
    Canvas(modifier) {
        val sw = (size.minDimension * 0.075f).coerceAtLeast(1.5.dp.toPx())
        val c = Offset(size.width / 2f, size.height / 2f)
        when (glyph) {
            Glyph.SEARCH -> {
                drawCircle(accent, size.minDimension * 0.27f, Offset(size.width * 0.42f, size.height * 0.42f), style = Stroke(sw))
                drawLine(accent, Offset(size.width * 0.62f, size.height * 0.62f), Offset(size.width * 0.84f, size.height * 0.84f), sw, StrokeCap.Round)
            }
            Glyph.GRID -> {
                val cell = size.minDimension * 0.19f
                val gap = size.minDimension * 0.1f
                for (row in 0..2) for (col in 0..2) {
                    drawRoundRect(
                        color = accent.copy(alpha = if (row == 1 && col == 1) 1f else 0.72f),
                        topLeft = Offset(c.x - cell * 1.5f - gap + col * (cell + gap), c.y - cell * 1.5f - gap + row * (cell + gap)),
                        size = Size(cell, cell),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(cell * 0.22f)
                    )
                }
            }
            Glyph.SETTINGS -> {
                drawCircle(accent, size.minDimension * 0.24f, c, style = Stroke(sw))
                for (i in 0 until 8) {
                    val angle = i * Math.PI / 4.0
                    val inner = size.minDimension * 0.31f
                    val outer = size.minDimension * 0.43f
                    drawLine(
                        accent,
                        Offset(c.x + cos(angle).toFloat() * inner, c.y + sin(angle).toFloat() * inner),
                        Offset(c.x + cos(angle).toFloat() * outer, c.y + sin(angle).toFloat() * outer),
                        sw,
                        StrokeCap.Round
                    )
                }
            }
            Glyph.WALLPAPER -> {
                val left = size.width * 0.13f
                val top = size.height * 0.18f
                val boxSize = Size(size.width * 0.74f, size.height * 0.64f)
                drawRoundRect(accent, Offset(left, top), boxSize, androidx.compose.ui.geometry.CornerRadius(size.minDimension * 0.13f), style = Stroke(sw))
                val path = Path().apply {
                    moveTo(size.width * 0.2f, size.height * 0.69f)
                    lineTo(size.width * 0.42f, size.height * 0.45f)
                    lineTo(size.width * 0.55f, size.height * 0.58f)
                    lineTo(size.width * 0.68f, size.height * 0.38f)
                    lineTo(size.width * 0.81f, size.height * 0.69f)
                }
                drawPath(path, accent, style = Stroke(sw, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                drawCircle(accent, size.minDimension * 0.045f, Offset(size.width * 0.34f, size.height * 0.34f))
            }
            Glyph.CLOSE -> {
                drawLine(accent, Offset(size.width * 0.25f, size.height * 0.25f), Offset(size.width * 0.75f, size.height * 0.75f), sw, StrokeCap.Round)
                drawLine(accent, Offset(size.width * 0.75f, size.height * 0.25f), Offset(size.width * 0.25f, size.height * 0.75f), sw, StrokeCap.Round)
            }
            Glyph.SPARK -> rotate(rotation, c) {
                val path = Path().apply {
                    moveTo(c.x, size.height * 0.08f)
                    quadraticTo(c.x + size.width * 0.08f, c.y - size.height * 0.08f, size.width * 0.92f, c.y)
                    quadraticTo(c.x + size.width * 0.08f, c.y + size.height * 0.08f, c.x, size.height * 0.92f)
                    quadraticTo(c.x - size.width * 0.08f, c.y + size.height * 0.08f, size.width * 0.08f, c.y)
                    quadraticTo(c.x - size.width * 0.08f, c.y - size.height * 0.08f, c.x, size.height * 0.08f)
                    close()
                }
                drawPath(path, accent, style = Stroke(sw, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
            }
        }
    }
}

@Composable
private fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = LocalLauncherAccent.current
    val liquidStyle = LocalLiquidStyle.current
    val waveStrength = LocalWaveStrength.current
    Box(
        modifier = modifier
            .shadow(22.dp, shape, clip = false)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xD01A3032), Color(0xB0142426), Color(0xCC0D191B))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.025f), Color.White.copy(alpha = 0.11f))),
                shape = shape
            ),
        contentAlignment = contentAlignment
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.08f),
                    radius = size.maxDimension * 0.72f
                ),
                radius = size.maxDimension * 0.72f,
                center = Offset(size.width * 0.92f, size.height * 0.08f)
            )
            if (liquidStyle && waveStrength > 0.01f) {
                val baseY = size.height * 0.88f
                val amplitude = size.height * 0.022f * waveStrength
                val wave = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, baseY)
                    for (step in 0..24) {
                        val u = step / 24f
                        lineTo(
                            size.width * u,
                            baseY + kotlin.math.sin(u * Math.PI * 2.0).toFloat() * amplitude
                        )
                    }
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(wave, accent.copy(alpha = 0.055f))
            }
        }
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LauncherSettingsSheet(
    iconScale: Float,
    widgetCount: Int,
    onAddWidget: () -> Unit,
    onIconScaleChange: (Float) -> Unit,
    liquidStyle: Boolean,
    onLiquidStyleChange: (Boolean) -> Unit,
    iconShape: String,
    onIconShapeChange: (String) -> Unit,
    animationSpeed: Float,
    onAnimationSpeedChange: (Float) -> Unit,
    waveStrength: Float,
    onWaveStrengthChange: (Float) -> Unit,
    homeGridColumns: Int,
    onHomeGridColumnsChange: (Int) -> Unit,
    motionEnabled: Boolean,
    onMotionChange: (Boolean) -> Unit,
    accentIndex: Int,
    onAccentChange: (Int) -> Unit,
    onSetDefault: () -> Unit,
    onChooseWallpaper: () -> Unit,
    hiddenAppsCount: Int,
    onManageHiddenApps: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF102023),
        contentColor = SoftWhite,
        dragHandle = {
            Box(Modifier.padding(top = 12.dp, bottom = 7.dp).size(width = 38.dp, height = 4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.26f)))
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 25.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.settings_title), color = SoftWhite, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Text("ZUNO / PERSONALIZATION", color = Muted, fontSize = 9.sp, letterSpacing = 1.8.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.icon_size), color = SoftWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.weight(1f))
                    Text("${(iconScale * 100).toInt()}%", color = Accents[accentIndex], fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Slider(value = iconScale, onValueChange = onIconScaleChange, valueRange = 0.82f..1.22f)
            }

            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(stringResource(R.string.visual_style), color = SoftWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SoftChoiceChip(stringResource(R.string.liquid_style), liquidStyle, { onLiquidStyleChange(true) })
                    SoftChoiceChip(stringResource(R.string.flat_style), !liquidStyle, { onLiquidStyleChange(false) })
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(stringResource(R.string.icon_shape), color = SoftWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                val shapeOptions = listOf(
                    "star" to R.string.shape_star,
                    "sun" to R.string.shape_sun,
                    "pentagon" to R.string.shape_pentagon,
                    "hexagon" to R.string.shape_hexagon,
                    "square" to R.string.shape_square,
                    "triangle" to R.string.shape_triangle,
                    "pill" to R.string.shape_pill,
                    "circle" to R.string.shape_circle
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxWidth().height(104.dp),
                    userScrollEnabled = false,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    gridItems(shapeOptions, key = { it.first }) { option ->
                        SoftChoiceChip(
                            label = stringResource(option.second),
                            selected = iconShape == option.first,
                            onClick = { onIconShapeChange(option.first) },
                            modifier = Modifier.fillMaxWidth(),
                            compact = true
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.animation_speed), color = SoftWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.weight(1f))
                    Text(String.format(Locale.ROOT, "%.2fx", animationSpeed), color = Accents[accentIndex], fontSize = 11.sp)
                }
                Slider(value = animationSpeed, onValueChange = onAnimationSpeedChange, valueRange = 0.5f..2f)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.wave_height), color = SoftWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.weight(1f))
                    Text("${(waveStrength * 100).toInt()}%", color = Accents[accentIndex], fontSize = 11.sp)
                }
                Slider(value = waveStrength, onValueChange = onWaveStrengthChange, valueRange = 0f..1f)
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.home_grid), color = SoftWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    (3..5).forEach { columns ->
                        SoftChoiceChip(
                            label = stringResource(R.string.columns_count, columns),
                            selected = homeGridColumns == columns,
                            onClick = { onHomeGridColumnsChange(columns) },
                            compact = true
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(stringResource(R.string.motion_effects), color = SoftWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text(stringResource(R.string.motion_description), color = Muted, fontSize = 10.sp)
                }
                Switch(checked = motionEnabled, onCheckedChange = onMotionChange)
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.accent_color), color = SoftWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Accents.forEachIndexed { index, color ->
                        Box(
                            modifier = Modifier.size(38.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(if (index == accentIndex) 2.dp else 0.dp, Color.White, CircleShape)
                                .clickable { onAccentChange(index) }
                        )
                    }
                }
            }

            GlassSurface(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onAddWidget),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(stringResource(R.string.home_widgets), color = SoftWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(stringResource(R.string.widget_management_description), color = Muted, fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.widget_count, widgetCount), color = Accents[accentIndex], fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        Text(stringResource(R.string.add_widget), color = SoftWhite, fontSize = 10.sp)
                    }
                }
            }

            GlassSurface(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onManageHiddenApps),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(stringResource(R.string.hidden_apps), color = SoftWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(stringResource(R.string.hidden_apps_description), color = Muted, fontSize = 10.sp)
                    }
                    Text(stringResource(R.string.hidden_apps_count, hiddenAppsCount), color = Accents[accentIndex], fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Button(
                onClick = onSetDefault,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accents[accentIndex], contentColor = Color(0xFF081019))
            ) {
                Text(stringResource(R.string.set_default), fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = onChooseWallpaper, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.wallpaper), color = SoftWhite)
            }
            TextButton(
                onClick = {
                    onIconScaleChange(1f)
                    onLiquidStyleChange(true)
                    onIconShapeChange("star")
                    onAnimationSpeedChange(1f)
                    onWaveStrengthChange(0.5f)
                    onHomeGridColumnsChange(4)
                    onMotionChange(true)
                    onAccentChange(0)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.reset_settings), color = Muted)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppActionsSheet(
    app: LauncherApp,
    accent: Color,
    isFavorite: Boolean,
    isPinned: Boolean,
    onLaunch: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleHome: () -> Unit,
    onAppInfo: () -> Unit,
    onHide: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF102023),
        contentColor = SoftWhite,
        dragHandle = {
            Box(Modifier.padding(top = 12.dp, bottom = 7.dp).size(width = 38.dp, height = 4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.26f)))
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 22.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIconImage(app, Modifier.size(54.dp), motionEnabled = false)
                Spacer(Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(app.label, color = SoftWhite, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(app.packageName, color = Muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(5.dp))
            ActionRow(stringResource(R.string.open_app), accent, onLaunch)
            ActionRow(stringResource(if (isPinned) R.string.remove_from_home else R.string.add_to_home), accent, onToggleHome)
            ActionRow(stringResource(if (isFavorite) R.string.remove_favorite else R.string.add_favorite), accent, onToggleFavorite)
            ActionRow(stringResource(R.string.app_info), accent, onAppInfo)
            ActionRow(stringResource(R.string.hide_app), accent, onHide)
            ActionRow(stringResource(R.string.uninstall_app), Color(0xFFFF9EAE), onUninstall)
        }
    }
}

@Composable
private fun ActionRow(label: String, accent: Color, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(15.dp)
    ) {
        Text(label, color = accent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HiddenAppsSheet(
    apps: List<LauncherApp>,
    hiddenPackages: Set<String>,
    accent: Color,
    motionEnabled: Boolean,
    onToggleHidden: (LauncherApp) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredApps = remember(apps, query) {
        filterLauncherApps(apps, query, favoritesOnly = false, favoritePackages = emptySet())
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF102023),
        contentColor = SoftWhite,
        dragHandle = {
            Box(Modifier.padding(top = 12.dp, bottom = 7.dp).size(width = 38.dp, height = 4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.26f)))
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 22.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.hidden_apps), color = SoftWhite, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.hidden_apps_count, hiddenPackages.size), color = accent, fontSize = 11.sp)
            }
            DrawerSearchField(value = query, accent = accent, onValueChange = { query = it })
            if (filteredApps.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.no_apps_found), color = Muted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listItems(filteredApps, key = { "${it.packageName}/${it.activityName}" }) { app ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(17.dp))
                                .background(Color.White.copy(alpha = 0.045f))
                                .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(17.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIconImage(app, Modifier.size(42.dp), motionEnabled)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(app.label, color = SoftWhite, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(app.packageName, color = Muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Switch(
                                checked = app.packageName in hiddenPackages,
                                onCheckedChange = { onToggleHidden(app) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private const val KEY_FAVORITES = "favorite_packages"
private const val KEY_HIDDEN_APPS = "hidden_packages_v1"
private const val KEY_HOME_PAGES = "home_pages_v1"
private const val KEY_HOME_FOLDERS = "home_folders_v1"
private const val KEY_CURRENT_HOME_PAGE = "current_home_page"
private const val KEY_ICON_SCALE = "icon_scale"
private const val KEY_LIQUID_STYLE = "liquid_style_v1"
private const val KEY_ICON_SHAPE = "icon_shape_v1"
private const val KEY_ANIMATION_SPEED = "animation_speed_v1"
private const val KEY_WAVE_STRENGTH = "wave_strength_v1"
private const val KEY_HOME_GRID_COLUMNS = "home_grid_columns_v1"
private const val KEY_DRAWER_SORT_DESCENDING = "drawer_sort_descending_v1"
private const val KEY_MOTION = "motion_enabled"
private const val KEY_ACCENT = "accent_index"
