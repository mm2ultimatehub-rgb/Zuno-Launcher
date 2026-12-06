package com.mm2vault.zunolauncher

import android.app.role.RoleManager
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.mm2vault.zunolauncher.data.InstalledAppsRepository
import com.mm2vault.zunolauncher.data.LauncherApp
import com.mm2vault.zunolauncher.ui.ZunoLauncherScreen
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class MainActivity : ComponentActivity() {
    private var installedApps by mutableStateOf<List<LauncherApp>>(emptyList())
    private var installedWidgetIds by mutableStateOf<List<Int>>(emptyList())
    private lateinit var appWidgetHost: AppWidgetHost
    private lateinit var appWidgetManager: AppWidgetManager
    private var pendingWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID
    private var widgetHostListening = false
    private val appRefreshExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "zuno-app-discovery").apply { priority = Thread.NORM_PRIORITY - 1 }
    }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val refreshGeneration = AtomicInteger(0)
    private lateinit var repository: InstalledAppsRepository
    private val launcherPreferences by lazy {
        getSharedPreferences("zuno_launcher_preferences", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = InstalledAppsRepository(this)
        appWidgetManager = AppWidgetManager.getInstance(this)
        appWidgetHost = AppWidgetHost(this, WIDGET_HOST_ID)
        val storedWidgetIds = launcherPreferences.getString(KEY_WIDGET_IDS, null)
            ?.split(",")
            ?.mapNotNull { it.toIntOrNull() }
            .orEmpty()
        installedWidgetIds = storedWidgetIds.filter { appWidgetManager.getAppWidgetInfo(it) != null }
        if (installedWidgetIds.size != storedWidgetIds.size) persistWidgetIds()

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }

        setContent {
            ZunoLauncherScreen(
                apps = installedApps,
                preferences = launcherPreferences,
                widgetIds = installedWidgetIds,
                appWidgetHost = appWidgetHost,
                appWidgetManager = appWidgetManager,
                onLaunchApp = ::launchApp,
                onSetDefaultLauncher = ::requestDefaultLauncher,
                onChooseWallpaper = ::chooseWallpaper,
                onAddWidget = ::requestAddWidget,
                onRemoveWidget = ::removeWidget
            )
        }
    }

    override fun onResume() {
        super.onResume()
        if (!widgetHostListening) {
            runCatching { appWidgetHost.startListening() }
                .onSuccess { widgetHostListening = true }
        }
        refreshApps()
        configureWindowBlur()
    }

    override fun onPause() {
        if (widgetHostListening) {
            runCatching { appWidgetHost.stopListening() }
            widgetHostListening = false
        }
        super.onPause()
    }

    private fun configureWindowBlur() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val manager = getSystemService(WindowManager::class.java) ?: return
        val params = window.attributes
        val blurFlag = WindowManager.LayoutParams.FLAG_BLUR_BEHIND
        if (manager.isCrossWindowBlurEnabled) {
            params.flags = params.flags or blurFlag
            params.blurBehindRadius = (24f * resources.displayMetrics.density).toInt()
        } else {
            params.flags = params.flags and blurFlag.inv()
            params.blurBehindRadius = 0
        }
        window.attributes = params
    }

    private fun refreshApps() {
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
        if (widgetHostListening) runCatching { appWidgetHost.stopListening() }
        appRefreshExecutor.shutdownNow()
        mainHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun requestAddWidget() {
        if (pendingWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            discardWidgetId(pendingWidgetId)
        }
        val widgetId = appWidgetHost.allocateAppWidgetId()
        pendingWidgetId = widgetId
        val pickIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        }
        runCatching { startActivityForResult(pickIntent, REQUEST_PICK_WIDGET) }
            .onFailure {
                discardWidgetId(widgetId)
                Toast.makeText(this, getString(com.mm2vault.zunolauncher.R.string.add_widget), Toast.LENGTH_SHORT).show()
            }
    }

    private fun removeWidget(widgetId: Int) {
        installedWidgetIds = installedWidgetIds.filterNot { it == widgetId }
        persistWidgetIds()
        discardWidgetId(widgetId, removeFromState = false)
    }

    private fun discardWidgetId(widgetId: Int, removeFromState: Boolean = true) {
        if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            runCatching { appWidgetHost.deleteAppWidgetId(widgetId) }
        }
        if (removeFromState) {
            installedWidgetIds = installedWidgetIds.filterNot { it == widgetId }
            persistWidgetIds()
        }
        if (pendingWidgetId == widgetId) pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    }

    private fun persistWidgetIds() {
        launcherPreferences.edit()
            .putString(KEY_WIDGET_IDS, installedWidgetIds.distinct().joinToString(","))
            .apply()
    }

    private fun completeWidgetConfiguration(widgetId: Int) {
        if (appWidgetManager.getAppWidgetInfo(widgetId) != null) {
            installedWidgetIds = (installedWidgetIds + widgetId).distinct()
            persistWidgetIds()
            pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        } else {
            discardWidgetId(widgetId)
        }
    }

    @Deprecated("Uses the platform widget picker and configuration activities")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_PICK_WIDGET -> {
                val widgetId = data?.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    pendingWidgetId
                ) ?: pendingWidgetId
                if (resultCode != RESULT_OK || widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
                    discardWidgetId(widgetId)
                    return
                }
                pendingWidgetId = widgetId
                val provider = appWidgetManager.getAppWidgetInfo(widgetId)
                val configureComponent = provider?.configure
                if (configureComponent != null) {
                    val configureIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                        component = configureComponent
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    }
                    runCatching { startActivityForResult(configureIntent, REQUEST_CONFIGURE_WIDGET) }
                        .onFailure { discardWidgetId(widgetId) }
                } else {
                    completeWidgetConfiguration(widgetId)
                }
            }
            REQUEST_CONFIGURE_WIDGET -> {
                val widgetId = data?.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    pendingWidgetId
                ) ?: pendingWidgetId
                if (resultCode == RESULT_OK) completeWidgetConfiguration(widgetId)
                else discardWidgetId(widgetId)
            }
        }
    }

    private fun launchApp(app: LauncherApp) {
        try {
            val launchIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            startActivity(launchIntent)
        } catch (_: Exception) {
            Toast.makeText(this, getString(com.mm2vault.zunolauncher.R.string.no_apps_found), Toast.LENGTH_SHORT).show()
            refreshApps()
        }
    }

    private fun requestDefaultLauncher() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = getSystemService(RoleManager::class.java)
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                    !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
                ) {
                    @Suppress("DEPRECATION")
                    startActivityForResult(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME), REQUEST_HOME_ROLE)
                } else {
                    startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                }
            } else {
                startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
            }
        } catch (_: Exception) {
            Toast.makeText(this, getString(com.mm2vault.zunolauncher.R.string.default_requested), Toast.LENGTH_LONG).show()
        }
    }

    private fun chooseWallpaper() {
        try {
            startActivity(Intent(Intent.ACTION_SET_WALLPAPER))
        } catch (_: Exception) {
            Toast.makeText(this, getString(com.mm2vault.zunolauncher.R.string.wallpaper), Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val REQUEST_HOME_ROLE = 4107
        private const val REQUEST_PICK_WIDGET = 4108
        private const val REQUEST_CONFIGURE_WIDGET = 4109
        private const val WIDGET_HOST_ID = 0x5A554E4F
        private const val KEY_WIDGET_IDS = "hosted_app_widget_ids_v1"
    }
}
