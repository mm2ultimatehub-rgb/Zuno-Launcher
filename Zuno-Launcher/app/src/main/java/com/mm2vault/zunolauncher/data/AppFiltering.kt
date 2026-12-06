package com.mm2vault.zunolauncher.data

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


/** Removes launcher-hidden apps without uninstalling them or changing system visibility. */
internal fun filterVisibleLauncherApps(
    apps: List<LauncherApp>,
    hiddenPackages: Set<String>
): List<LauncherApp> = apps.filterNot { it.packageName in hiddenPackages }


/** Returns a stable display-name order for the app drawer. */
internal fun sortLauncherApps(
    apps: List<LauncherApp>,
    descending: Boolean = false
): List<LauncherApp> {
    val sorted = apps.sortedWith(
        compareBy<LauncherApp> { it.label.trim().lowercase(Locale.ROOT) }
            .thenBy { it.packageName.lowercase(Locale.ROOT) }
    )
    return if (descending) sorted.asReversed() else sorted
}
