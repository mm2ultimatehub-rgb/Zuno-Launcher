package com.mm2vault.zunolauncher

import android.app.role.RoleManager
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
                onLaunchApp = ::launchApp,
                onSetDefaultLauncher = ::requestDefaultLauncher,
                onChooseWallpaper = ::chooseWallpaper
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refreshApps()
        configureWindowBlur()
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
        appRefreshExecutor.shutdownNow()
        mainHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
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
    }
}
