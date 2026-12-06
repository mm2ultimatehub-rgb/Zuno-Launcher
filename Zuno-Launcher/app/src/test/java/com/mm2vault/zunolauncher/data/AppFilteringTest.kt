package com.mm2vault.zunolauncher.data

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
    fun hiddenAppsAreExcludedWithoutChangingRemainingOrder() {
        assertEquals(
            listOf("com.example.camera", "com.example.notes"),
            filterVisibleLauncherApps(apps, setOf("com.example.music")).map { it.packageName }
        )
    }

    @Test
    fun emptyHiddenSetKeepsEveryInstalledAppVisible() {
        assertEquals(apps, filterVisibleLauncherApps(apps, emptySet()))
    }

    @Test
    fun blankSearchReturnsAllAppsInOriginalOrder() {
        assertEquals(apps, filterLauncherApps(apps, "  ", false, emptySet()))
    }

    @Test
    fun sortLauncherAppsOrdersByLabelAscending() {
        assertEquals(
            listOf("com.example.camera", "com.example.notes", "com.example.music"),
            sortLauncherApps(apps).map { it.packageName }
        )
    }

    @Test
    fun sortLauncherAppsCanReverseLabelOrder() {
        assertEquals(
            listOf("com.example.music", "com.example.notes", "com.example.camera"),
            sortLauncherApps(apps, descending = true).map { it.packageName }
        )
    }
}
