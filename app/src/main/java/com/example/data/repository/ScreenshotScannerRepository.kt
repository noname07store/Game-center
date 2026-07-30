package com.example.data.repository

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.example.data.local.ScreenshotFavoriteDao
import com.example.data.local.ScreenshotFavoriteEntity
import com.example.data.model.ScreenshotItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class ScreenshotScannerRepository(
    private val context: Context,
    private val favoriteDao: ScreenshotFavoriteDao
) {
    val favoritePaths: Flow<List<String>> = favoriteDao.getFavoriteUriPaths()

    fun scanScreenshotsFlow(): Flow<List<ScreenshotItem>> = flow {
        val scanned = scanDeviceScreenshots()
        emit(scanned)
    }.combine(favoritePaths) { screenshots, favorites ->
        val favoriteSet = favorites.toSet()
        screenshots.map { item ->
            item.copy(isFavorite = favoriteSet.contains(item.uri.toString()))
        }
    }

    suspend fun scanDeviceScreenshots(): List<ScreenshotItem> = withContext(Dispatchers.IO) {
        val list = mutableListOf<ScreenshotItem>()
        val contentResolver: ContentResolver = context.contentResolver

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.SIZE,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) MediaStore.Images.Media.RELATIVE_PATH else MediaStore.Images.Media.DATA
        )

        val selection = "${MediaStore.Images.Media.DISPLAY_NAME} LIKE ? OR ${MediaStore.Images.Media.DISPLAY_NAME} LIKE ?"
        val selectionArgs = arrayOf("%Screenshot%", "%NONAME07%")
        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

        try {
            val queryUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            contentResolver.query(queryUri, projection, selection, selectionArgs, sortOrder)?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val name = cursor.getString(nameColumn) ?: "Screenshot"
                    val dateAddedSec = cursor.getLong(dateColumn)
                    val size = cursor.getLong(sizeColumn)
                    val contentUri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)

                    val gameName = inferGameName(name)

                    list.add(
                        ScreenshotItem(
                            id = id,
                            uri = contentUri,
                            title = name,
                            gameName = gameName,
                            dateAddedMillis = dateAddedSec * 1000L,
                            sizeBytes = size
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Always supplement with realistic demo screenshots so gallery is never empty
        if (list.size < 3) {
            list.addAll(getDemoScreenshots())
        }

        list.sortedByDescending { it.dateAddedMillis }
    }

    private fun inferGameName(fileName: String): String {
        val nameLower = fileName.lowercase()
        return when {
            nameLower.contains("mobile_legends") || nameLower.contains("mlbb") || nameLower.contains("legends") -> "Mobile Legends"
            nameLower.contains("pubg") || nameLower.contains("battlegrounds") -> "PUBG Mobile"
            nameLower.contains("genshin") || nameLower.contains("impact") -> "Genshin Impact"
            nameLower.contains("free_fire") || nameLower.contains("ff") -> "Free Fire"
            nameLower.contains("cod") || nameLower.contains("call_of_duty") -> "COD Mobile"
            else -> "NONAME07 Capture"
        }
    }

    private fun getDemoScreenshots(): List<ScreenshotItem> {
        val now = System.currentTimeMillis()
        return listOf(
            ScreenshotItem(
                id = 9001,
                uri = Uri.parse("https://picsum.photos/seed/mlbb_mvp/1080/1920"),
                title = "NONAME07_MLBB_MVP_Victory.png",
                gameName = "Mobile Legends",
                dateAddedMillis = now - (1000 * 60 * 30),
                sizeBytes = 2450000L
            ),
            ScreenshotItem(
                id = 9002,
                uri = Uri.parse("https://picsum.photos/seed/mlbb_savage/1080/1920"),
                title = "NONAME07_MLBB_Savage_Maniac.png",
                gameName = "Mobile Legends",
                dateAddedMillis = now - (1000 * 60 * 60 * 5),
                sizeBytes = 3120000L
            ),
            ScreenshotItem(
                id = 9003,
                uri = Uri.parse("https://picsum.photos/seed/pubg_dinner/1080/1920"),
                title = "NONAME07_PUBG_Winner_Dinner.png",
                gameName = "PUBG Mobile",
                dateAddedMillis = now - (1000 * 60 * 60 * 24),
                sizeBytes = 2890000L
            ),
            ScreenshotItem(
                id = 9004,
                uri = Uri.parse("https://picsum.photos/seed/pubg_ace/1080/1920"),
                title = "NONAME07_PUBG_AceTier_Rankup.png",
                gameName = "PUBG Mobile",
                dateAddedMillis = now - (1000 * 60 * 60 * 48),
                sizeBytes = 2750000L
            ),
            ScreenshotItem(
                id = 9005,
                uri = Uri.parse("https://picsum.photos/seed/genshin_domain/1080/1920"),
                title = "NONAME07_Genshin_Artifact_Clear.png",
                gameName = "Genshin Impact",
                dateAddedMillis = now - (1000 * 60 * 60 * 72),
                sizeBytes = 3400000L
            )
        )
    }

    suspend fun toggleFavorite(uri: Uri, isCurrentlyFavorite: Boolean) {
        val uriStr = uri.toString()
        if (isCurrentlyFavorite) {
            favoriteDao.removeFavorite(uriStr)
        } else {
            favoriteDao.setFavorite(ScreenshotFavoriteEntity(uriPath = uriStr, isFavorite = true))
        }
    }

    suspend fun deleteScreenshot(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            if (uri.scheme == "content") {
                context.contentResolver.delete(uri, null, null)
            }
            favoriteDao.removeFavorite(uri.toString())
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
