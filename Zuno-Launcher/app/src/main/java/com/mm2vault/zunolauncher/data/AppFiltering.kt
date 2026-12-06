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
