package com.mm2vault.zunolauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

class InstalledAppsRepository(context: Context) {
    private val packageManager = context.applicationContext.packageManager

    fun loadLaunchableApps(): List<LauncherApp> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        // MATCH_DEFAULT_ONLY is intentionally not used: many real launcher activities
        // declare CATEGORY_LAUNCHER without CATEGORY_DEFAULT.
        val results = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(launcherIntent, 0)
        }

        return results
            .mapNotNull { resolveInfo ->
                val activity = resolveInfo.activityInfo ?: return@mapNotNull null
                val label = resolveInfo.loadLabel(packageManager).toString()
                    .trim()
                    .takeIf(String::isNotEmpty)
                    ?: activity.packageName

                LauncherApp(
                    packageName = activity.packageName,
                    activityName = activity.name,
                    label = label
                )
            }
            .distinctBy { "${it.packageName}/${it.activityName}" }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
    }
}
