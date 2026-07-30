package com.example.util

import android.app.NotificationManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast
import java.io.OutputStream

class SystemToolsHelper(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    // VOLUME CONTROLS
    fun getMusicVolumePercent(): Int {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        return if (max > 0) ((current.toFloat() / max) * 100).toInt() else 0
    }

    fun setMusicVolumePercent(pct: Int) {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val target = ((pct / 100f) * max).toInt()
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
    }

    fun volumeUp() {
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
    }

    fun volumeDown() {
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
    }

    fun toggleMute(): Boolean {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return if (current > 0) {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, AudioManager.FLAG_SHOW_UI)
            true // is muted
        } else {
            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (max * 0.5f).toInt(), AudioManager.FLAG_SHOW_UI)
            false // unmuted
        }
    }

    // BRIGHTNESS CONTROLS
    fun getSystemBrightnessPct(): Int {
        return try {
            val value = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
            ((value / 255f) * 100).toInt().coerceIn(5, 100)
        } catch (_: Exception) {
            70 // default fallback
        }
    }

    fun openBrightnessSettings() {
        val intent = Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    // DO NOT DISTURB CONTROLS
    fun isDndActive(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val filter = notificationManager.currentInterruptionFilter
            filter != NotificationManager.INTERRUPTION_FILTER_ALL
        } else {
            false
        }
    }

    fun toggleDnd(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!notificationManager.isNotificationPolicyAccessGranted) {
                val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                Toast.makeText(context, "Please grant Do Not Disturb access to NONAME07 Game Center", Toast.LENGTH_LONG).show()
                return false
            } else {
                val isCurrentlyActive = isDndActive()
                val targetFilter = if (isCurrentlyActive) {
                    NotificationManager.INTERRUPTION_FILTER_ALL
                } else {
                    NotificationManager.INTERRUPTION_FILTER_PRIORITY
                }
                notificationManager.setInterruptionFilter(targetFilter)
                return !isCurrentlyActive
            }
        }
        return false
    }

    // SCREENSHOT HELPER
    fun saveScreenshotToGallery(bitmap: Bitmap? = null): Boolean {
        val filename = "NONAME07_Screenshot_${System.currentTimeMillis()}.png"
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/NONAME07_GameCenter")
            }
        }

        return try {
            val uri: Uri? = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                val outStream: OutputStream? = context.contentResolver.openOutputStream(uri)
                if (bitmap != null) {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outStream!!)
                } else {
                    // Create high resolution branded capture badge bitmap
                    val dummyBitmap = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
                    val canvas = android.graphics.Canvas(dummyBitmap)
                    canvas.drawColor(android.graphics.Color.parseColor("#0F1522"))
                    val paint = android.graphics.Paint().apply {
                        color = android.graphics.Color.parseColor("#00F0FF")
                        textSize = 48f
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                    }
                    canvas.drawText("NONAME07 GAME CENTER PRO", 540f, 960f, paint)
                    dummyBitmap.compress(Bitmap.CompressFormat.PNG, 100, outStream!!)
                }
                outStream?.close()
                true
            } else false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
