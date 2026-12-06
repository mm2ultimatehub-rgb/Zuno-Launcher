package com.mm2vault.zunolauncher.data

import java.nio.charset.StandardCharsets
import java.util.Base64

data class LauncherFolder(
    val id: String,
    val name: String,
    val packageNames: List<String>
)

object HomeWorkspace {
    const val PAGE_COUNT = 3
    const val MAX_ITEMS_PER_PAGE = 12
    const val APP_PREFIX = "app:"
    const val FOLDER_PREFIX = "folder:"

    fun decodePages(encoded: String?, fallbackPackages: List<String>): List<List<String>> {
        if (encoded.isNullOrBlank()) {
            val initial = fallbackPackages.distinct().take(MAX_ITEMS_PER_PAGE).map { APP_PREFIX + it }
            return List(PAGE_COUNT) { index -> if (index == 0) initial else emptyList() }
        }
        val pageParts = encoded.split(';')
        return List(PAGE_COUNT) { index ->
            pageParts.getOrNull(index)
                .orEmpty()
                .split(',')
                .filter { token ->
                    token.startsWith(APP_PREFIX) || token.startsWith(FOLDER_PREFIX)
                }
                .distinct()
                .take(MAX_ITEMS_PER_PAGE)
        }
    }

    fun encodePages(pages: List<List<String>>): String =
        List(PAGE_COUNT) { index ->
            pages.getOrNull(index).orEmpty().distinct().take(MAX_ITEMS_PER_PAGE).joinToString(",")
        }.joinToString(";")

    fun decodeFolders(encoded: String?): List<LauncherFolder> {
        if (encoded.isNullOrBlank()) return emptyList()
        return encoded.split(';').mapNotNull { record ->
            val parts = record.split('~')
            if (parts.size != 3 || parts[0].isBlank()) return@mapNotNull null
            val name = runCatching {
                String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8)
            }.getOrDefault("Folder")
            val packages = parts[2].split(',').filter(String::isNotBlank).distinct()
            if (packages.size < 2) null else LauncherFolder(parts[0], name, packages)
        }
    }

    fun encodeFolders(folders: List<LauncherFolder>): String =
        folders.joinToString(";") { folder ->
            val encodedName = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(folder.name.toByteArray(StandardCharsets.UTF_8))
            "${folder.id}~$encodedName~${folder.packageNames.distinct().joinToString(",")}"
        }

    fun entriesForPage(pages: List<List<String>>, pageIndex: Int): List<String> =
        pages.getOrNull(pageIndex).orEmpty()

    fun allAppPackages(pages: List<List<String>>, folders: List<LauncherFolder>): Set<String> {
        val folderMap = folders.associateBy { it.id }
        return pages.flatten().flatMap { token ->
            when {
                token.startsWith(APP_PREFIX) -> listOf(token.removePrefix(APP_PREFIX))
                token.startsWith(FOLDER_PREFIX) -> folderMap[token.removePrefix(FOLDER_PREFIX)]?.packageNames.orEmpty()
                else -> emptyList()
            }
        }.toSet()
    }

    fun toggleApp(pages: List<List<String>>, pageIndex: Int, packageName: String): List<List<String>> {
        val token = APP_PREFIX + packageName
        val mutable = normalizedPages(pages).map { it.toMutableList() }
        if (pageIndex !in 0 until PAGE_COUNT) return mutable.map { it.toList() }
        val alreadyOnCurrent = token in mutable[pageIndex]
        if (!alreadyOnCurrent && mutable[pageIndex].size >= MAX_ITEMS_PER_PAGE) {
            return mutable.map { it.toList() }
        }
        mutable.forEach { it.remove(token) }
        if (!alreadyOnCurrent && mutable[pageIndex].size < MAX_ITEMS_PER_PAGE) mutable[pageIndex].add(token)
        return mutable.map { it.toList() }
    }

    fun removeEntry(pages: List<List<String>>, pageIndex: Int, token: String): List<List<String>> {
        val mutable = normalizedPages(pages).map { it.toMutableList() }
        if (pageIndex in 0 until PAGE_COUNT) mutable[pageIndex].remove(token)
        return mutable.map { it.toList() }
    }

    fun moveEntry(
        pages: List<List<String>>,
        pageIndex: Int,
        draggedToken: String,
        targetToken: String
    ): List<List<String>> {
        val mutable = normalizedPages(pages).map { it.toMutableList() }
        if (pageIndex !in 0 until PAGE_COUNT) return mutable.map { it.toList() }
        val page = mutable[pageIndex]
        val from = page.indexOf(draggedToken)
        val to = page.indexOf(targetToken)
        if (from < 0 || to < 0 || from == to) return mutable.map { it.toList() }
        val value = page.removeAt(from)
        page.add(to.coerceIn(0, page.size), value)
        return mutable.map { it.toList() }
    }

    fun dropOnApp(
        pages: List<List<String>>,
        folders: List<LauncherFolder>,
        pageIndex: Int,
        draggedToken: String,
        targetToken: String,
        folderId: String,
        folderName: String
    ): Pair<List<List<String>>, List<LauncherFolder>> {
        val mutable = normalizedPages(pages).map { it.toMutableList() }
        if (pageIndex !in 0 until PAGE_COUNT || draggedToken == targetToken) {
            return mutable.map { it.toList() } to folders
        }
        val page = mutable[pageIndex]
        if (!draggedToken.startsWith(APP_PREFIX) || !targetToken.startsWith(APP_PREFIX)) {
            return mutable.map { it.toList() } to folders
        }
        val draggedPackage = draggedToken.removePrefix(APP_PREFIX)
        val targetPackage = targetToken.removePrefix(APP_PREFIX)
        val draggedIndex = page.indexOf(draggedToken)
        val targetIndex = page.indexOf(targetToken)
        if (draggedIndex < 0 || targetIndex < 0 || draggedPackage == targetPackage) {
            return mutable.map { it.toList() } to folders
        }

        page.removeAt(draggedIndex)
        val adjustedTargetIndex = page.indexOf(targetToken)
        if (adjustedTargetIndex < 0) return mutable.map { it.toList() } to folders
        page[adjustedTargetIndex] = FOLDER_PREFIX + folderId
        val newFolder = LauncherFolder(folderId, folderName, listOf(targetPackage, draggedPackage))
        return mutable.map { it.toList() } to (folders.filterNot { it.id == folderId } + newFolder)
    }


    fun dropIntoFolder(
        pages: List<List<String>>,
        folders: List<LauncherFolder>,
        pageIndex: Int,
        draggedToken: String,
        targetFolderId: String
    ): Pair<List<List<String>>, List<LauncherFolder>> {
        val mutable = normalizedPages(pages).map { it.toMutableList() }
        if (pageIndex !in 0 until PAGE_COUNT) return mutable.map { it.toList() } to folders
        val page = mutable[pageIndex]
        val targetToken = FOLDER_PREFIX + targetFolderId
        if (draggedToken == targetToken) return mutable.map { it.toList() } to folders

        val targetFolder = folders.firstOrNull { it.id == targetFolderId }
            ?: return mutable.map { it.toList() } to folders
        if (targetToken !in page || draggedToken !in page) return mutable.map { it.toList() } to folders

        val incomingPackages = when {
            draggedToken.startsWith(APP_PREFIX) -> listOf(draggedToken.removePrefix(APP_PREFIX))
            draggedToken.startsWith(FOLDER_PREFIX) -> {
                val sourceId = draggedToken.removePrefix(FOLDER_PREFIX)
                if (sourceId == targetFolderId) return mutable.map { it.toList() } to folders
                folders.firstOrNull { it.id == sourceId }?.packageNames.orEmpty()
            }
            else -> emptyList()
        }
        if (incomingPackages.isEmpty()) return mutable.map { it.toList() } to folders

        page.remove(draggedToken)
        val updatedFolders = folders.map { folder ->
            if (folder.id == targetFolderId) {
                folder.copy(packageNames = (folder.packageNames + incomingPackages).distinct())
            } else {
                folder
            }
        }.filterNot { folder ->
            draggedToken == FOLDER_PREFIX + folder.id
        }
        return mutable.map { it.toList() } to updatedFolders
    }

    fun dropFolderOnApp(
        pages: List<List<String>>,
        folders: List<LauncherFolder>,
        pageIndex: Int,
        draggedFolderId: String,
        targetAppToken: String,
        newFolderId: String,
        folderName: String
    ): Pair<List<List<String>>, List<LauncherFolder>> {
        val mutable = normalizedPages(pages).map { it.toMutableList() }
        if (pageIndex !in 0 until PAGE_COUNT) return mutable.map { it.toList() } to folders
        val page = mutable[pageIndex]
        val draggedToken = FOLDER_PREFIX + draggedFolderId
        if (draggedToken !in page || targetAppToken !in page || !targetAppToken.startsWith(APP_PREFIX)) {
            return mutable.map { it.toList() } to folders
        }
        val sourceFolder = folders.firstOrNull { it.id == draggedFolderId }
            ?: return mutable.map { it.toList() } to folders
        val targetPackage = targetAppToken.removePrefix(APP_PREFIX)
        if (targetPackage in sourceFolder.packageNames) return mutable.map { it.toList() } to folders

        val sourceIndex = page.indexOf(draggedToken)
        val targetIndex = page.indexOf(targetAppToken)
        page.removeAt(sourceIndex)
        val adjustedTargetIndex = if (sourceIndex < targetIndex) targetIndex - 1 else targetIndex
        page[adjustedTargetIndex] = FOLDER_PREFIX + newFolderId

        val mergedFolder = LauncherFolder(
            id = newFolderId,
            name = folderName,
            packageNames = (sourceFolder.packageNames + targetPackage).distinct()
        )
        val updatedFolders = folders.filterNot { it.id == draggedFolderId } + mergedFolder
        return mutable.map { it.toList() } to updatedFolders
    }

    fun renameFolder(folders: List<LauncherFolder>, folderId: String, newName: String): List<LauncherFolder> {
        val normalizedName = newName.trim().take(24)
        if (normalizedName.isBlank()) return folders
        return folders.map { folder ->
            if (folder.id == folderId) folder.copy(name = normalizedName) else folder
        }
    }

    fun removeAppFromFolder(
        pages: List<List<String>>,
        folders: List<LauncherFolder>,
        folderId: String,
        packageName: String
    ): Pair<List<List<String>>, List<LauncherFolder>> {
        val folder = folders.firstOrNull { it.id == folderId }
            ?: return normalizedPages(pages) to folders
        if (packageName !in folder.packageNames) return normalizedPages(pages) to folders

        val remaining = folder.packageNames.filterNot { it == packageName }
        if (remaining.size < 2) {
            val mutable = normalizedPages(pages).map { it.toMutableList() }
            val token = FOLDER_PREFIX + folderId
            mutable.forEach { page ->
                val index = page.indexOf(token)
                if (index >= 0) {
                    if (remaining.size == 1) page[index] = APP_PREFIX + remaining.single()
                    else page.removeAt(index)
                }
            }
            return mutable.map { it.toList() } to folders.filterNot { it.id == folderId }
        }

        val updatedFolders = folders.map { current ->
            if (current.id == folderId) current.copy(packageNames = remaining) else current
        }
        return normalizedPages(pages) to updatedFolders
    }

    fun removeFolder(
        pages: List<List<String>>,
        folders: List<LauncherFolder>,
        pageIndex: Int,
        folderId: String
    ): Pair<List<List<String>>, List<LauncherFolder>> {
        val updatedPages = removeEntry(pages, pageIndex, FOLDER_PREFIX + folderId)
        return updatedPages to folders.filterNot { it.id == folderId }
    }

    fun removeMissingApps(
        pages: List<List<String>>,
        folders: List<LauncherFolder>,
        installedPackages: Set<String>
    ): List<List<String>> {
        val folderIds = folders
            .filter { folder -> folder.packageNames.count { it in installedPackages } >= 2 }
            .mapTo(HashSet()) { it.id }
        return normalizedPages(pages).map { page ->
            page.filter { token ->
                when {
                    token.startsWith(APP_PREFIX) -> token.removePrefix(APP_PREFIX) in installedPackages
                    token.startsWith(FOLDER_PREFIX) -> token.removePrefix(FOLDER_PREFIX) in folderIds
                    else -> false
                }
            }
        }
    }

    fun removeMissingFolderApps(
        folders: List<LauncherFolder>,
        installedPackages: Set<String>
    ): List<LauncherFolder> = folders.mapNotNull { folder ->
        val remaining = folder.packageNames.filter { it in installedPackages }
        if (remaining.size < 2) null else folder.copy(packageNames = remaining)
    }

    private fun normalizedPages(pages: List<List<String>>): List<List<String>> =
        List(PAGE_COUNT) { index -> pages.getOrNull(index).orEmpty().distinct().take(12) }
}
