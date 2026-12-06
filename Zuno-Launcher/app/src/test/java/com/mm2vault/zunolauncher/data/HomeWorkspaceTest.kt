package com.mm2vault.zunolauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeWorkspaceTest {
    @Test
    fun emptyWorkspaceMigratesLegacyFavoritesToFirstPage() {
        val pages = HomeWorkspace.decodePages(null, listOf("com.alpha", "com.beta"))
        assertEquals(listOf("app:com.alpha", "app:com.beta"), pages[0])
        assertEquals(3, pages.size)
        assertTrue(pages[1].isEmpty())
    }

    @Test
    fun pagesRoundTripThroughPreferencesFormat() {
        val pages = listOf(
            listOf("app:com.alpha", "folder:one"),
            listOf("app:com.beta"),
            emptyList()
        )
        assertEquals(pages, HomeWorkspace.decodePages(HomeWorkspace.encodePages(pages), emptyList()))
    }

    @Test
    fun pinMovesAppToSelectedPageAndCanUnpinIt() {
        val initial = HomeWorkspace.decodePages(null, listOf("com.alpha"))
        val moved = HomeWorkspace.toggleApp(initial, 2, "com.beta")
        assertEquals(listOf("app:com.beta"), moved[2])
        val unpinned = HomeWorkspace.toggleApp(moved, 2, "com.beta")
        assertTrue(unpinned[2].isEmpty())
    }

    @Test
    fun fullPageDoesNotUnpinAppFromAnotherPage() {
        val pages = listOf(
            listOf("app:a", "app:b", "app:c", "app:d", "app:e"),
            listOf("app:f"),
            emptyList()
        )
        assertEquals(pages, HomeWorkspace.toggleApp(pages, 0, "f"))
    }

    @Test
    fun dragReordersShortcutsWithinPage() {
        val pages = listOf(listOf("app:a", "app:b", "app:c"), emptyList(), emptyList())
        val reordered = HomeWorkspace.moveEntry(pages, 0, "app:a", "app:c")
        assertEquals(listOf("app:b", "app:c", "app:a"), reordered[0])
    }

    @Test
    fun droppingAppOnAppCreatesPersistentFolder() {
        val pages = listOf(listOf("app:a", "app:b"), emptyList(), emptyList())
        val result = HomeWorkspace.dropOnApp(
            pages, emptyList(), 0, "app:a", "app:b", "folder-1", "Folder"
        )
        assertEquals(listOf("folder:folder-1"), result.first[0])
        assertEquals(listOf("b", "a"), result.second.single().packageNames)
        assertEquals(result.second, HomeWorkspace.decodeFolders(HomeWorkspace.encodeFolders(result.second)))
    }
}
