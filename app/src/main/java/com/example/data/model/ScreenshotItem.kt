package com.example.data.model

import android.net.Uri

data class ScreenshotItem(
    val id: Long,
    val uri: Uri,
    val title: String,
    val gameName: String,
    val dateAddedMillis: Long,
    val isFavorite: Boolean = false,
    val sizeBytes: Long = 0L
)
