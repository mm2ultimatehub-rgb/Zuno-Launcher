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
            (1..HomeWorkspace.MAX_ITEMS_PER_PAGE).map { "app:$it" },
            listOf("app:f"),
            emptyList()
        )
        assertEquals(pages, HomeWorkspace.toggleApp(pages, 0, "f"))
    }

    @Test
    fun homePageSupportsTwelveShortcutsAndRejectsTheThirteenth() {
        val fullPage = (1..HomeWorkspace.MAX_ITEMS_PER_PAGE).map { "app:com.app$it" }
        val pages = listOf(fullPage, emptyList(), emptyList())

        assertEquals(pages, HomeWorkspace.toggleApp(pages, 0, "com.extra"))
        val nextPage = HomeWorkspace.toggleApp(pages, 1, "com.extra")
        assertEquals(listOf("app:com.extra"), nextPage[1])
    }

    @Test
    fun appCanBeDroppedIntoAnExistingFolder() {
        val pages = listOf(listOf("app:extra", "folder:games"), emptyList(), emptyList())
        val folders = listOf(LauncherFolder("games", "Games", listOf("a", "b")))
        val result = HomeWorkspace.dropIntoFolder(pages, folders, 0, "app:extra", "games")

        assertEquals(listOf("folder:games"), result.first[0])
        assertEquals(listOf("a", "b", "extra"), result.second.single().packageNames)
    }

    @Test
    fun droppingFolderOntoFolderMergesContentsAndRemovesSourceFolder() {
        val pages = listOf(listOf("folder:games", "folder:media"), emptyList(), emptyList())
        val folders = listOf(
            LauncherFolder("games", "Games", listOf("a", "b")),
            LauncherFolder("media", "Media", listOf("c", "d"))
        )
        val result = HomeWorkspace.dropIntoFolder(pages, folders, 0, "folder:media", "games")

        assertEquals(listOf("folder:games"), result.first[0])
        assertEquals(listOf("a", "b", "c", "d"), result.second.single().packageNames)
        assertEquals("games", result.second.single().id)
    }

    @Test
    fun droppingFolderOntoAppCreatesCombinedFolder() {
        val pages = listOf(listOf("folder:games", "app:mail", "app:other"), emptyList(), emptyList())
        val folders = listOf(LauncherFolder("games", "Games", listOf("a", "b")))
        val result = HomeWorkspace.dropFolderOnApp(
            pages, folders, 0, "games", "app:mail", "combined", "Folder"
        )

        assertEquals(listOf("folder:combined", "app:other"), result.first[0])
        assertEquals(listOf("a", "b", "mail"), result.second.single().packageNames)
        assertEquals("combined", result.second.single().id)
    }

    @Test
    fun folderCanBeRenamedAndNameIsTrimmed() {
        val folders = listOf(LauncherFolder("games", "Folder", listOf("a", "b")))
        assertEquals("My Games", HomeWorkspace.renameFolder(folders, "games", "  My Games  ").single().name)
        assertEquals("Folder", HomeWorkspace.renameFolder(folders, "games", "   ").single().name)
    }

    @Test
    fun removingOneAppFromTwoAppFolderRestoresTheRemainingShortcut() {
        val pages = listOf(listOf("folder:games"), emptyList(), emptyList())
        val folders = listOf(LauncherFolder("games", "Games", listOf("a", "b")))
        val result = HomeWorkspace.removeAppFromFolder(pages, folders, "games", "a")
        assertEquals(listOf("app:b"), result.first[0])
        assertTrue(result.second.isEmpty())
    }

    @Test
    fun removingAnAppFromLargerFolderKeepsFolderAndUpdatesContents() {
        val pages = listOf(listOf("folder:games"), emptyList(), emptyList())
        val folders = listOf(LauncherFolder("games", "Games", listOf("a", "b", "c")))
        val result = HomeWorkspace.removeAppFromFolder(pages, folders, "games", "b")
        assertEquals(listOf("folder:games"), result.first[0])
        assertEquals(listOf("a", "c"), result.second.single().packageNames)
    }

    @Test
    fun removingFolderFromHomeLeavesAppsInstalledAndUnpinned() {
        val pages = listOf(listOf("folder:games", "app:other"), emptyList(), emptyList())
        val folders = listOf(LauncherFolder("games", "Games", listOf("a", "b")))
        val result = HomeWorkspace.removeFolder(pages, folders, 0, "games")
        assertEquals(listOf("app:other"), result.first[0])
        assertTrue(result.second.isEmpty())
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
