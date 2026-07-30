package com.example.util

import android.content.Context
import com.example.data.local.AchievementEntity
import com.example.data.local.GameDatabase
import com.example.data.local.GameProfileEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object BackupManager {

    suspend fun exportBackupToJson(
        context: Context,
        database: GameDatabase,
        activeThemeName: String,
        overlayStyleName: String,
        showFpsOverlay: Boolean,
        autoDnd: Boolean
    ): String = withContext(Dispatchers.IO) {
        val rootJson = JSONObject()
        rootJson.put("app", "NONAME07 Game Center Pro")
        rootJson.put("version", "1.0.0")
        rootJson.put("export_timestamp", System.currentTimeMillis())

        // 1. Preferences
        val prefsJson = JSONObject().apply {
            put("active_theme", activeThemeName)
            put("overlay_style", overlayStyleName)
            put("show_fps_overlay", showFpsOverlay)
            put("auto_dnd", autoDnd)
        }
        rootJson.put("preferences", prefsJson)

        // 2. Game Profiles
        val profiles = database.gameProfileDao().getAllProfiles().first()
        val profilesArray = JSONArray()
        profiles.forEach { profile ->
            val pJson = JSONObject().apply {
                put("packageName", profile.packageName)
                put("gameTitle", profile.gameTitle)
                put("gamingModeEnabled", profile.gamingModeEnabled)
                put("overlayEnabled", profile.overlayEnabled)
                put("timerEnabled", profile.timerEnabled)
                put("notificationBlockEnabled", profile.notificationBlockEnabled)
                put("overlayTheme", profile.overlayTheme)
                put("overlaySize", profile.overlaySize)
            }
            profilesArray.put(pJson)
        }
        rootJson.put("game_profiles", profilesArray)

        // 3. Achievements
        val achievements = database.achievementDao().getAllAchievements().first()
        val achArray = JSONArray()
        achievements.forEach { ach ->
            val aJson = JSONObject().apply {
                put("id", ach.id)
                put("gameName", ach.gameName)
                put("rank", ach.rank)
                put("level", ach.level)
                put("winCount", ach.winCount)
                put("loseCount", ach.loseCount)
                put("notes", ach.notes)
                put("timestamp", ach.timestamp)
            }
            achArray.put(aJson)
        }
        rootJson.put("achievements", achArray)

        val jsonString = rootJson.toString(4)

        // Write to local file: noname07_backup.json
        try {
            val backupFile = File(context.getExternalFilesDir(null), "noname07_backup.json")
            backupFile.writeText(jsonString)
        } catch (_: Exception) {}

        jsonString
    }

    suspend fun exportEncryptedBackup(
        context: Context,
        database: GameDatabase,
        activeThemeName: String,
        overlayStyleName: String,
        showFpsOverlay: Boolean,
        autoDnd: Boolean,
        passphrase: String
    ): String {
        val rawJson = exportBackupToJson(
            context, database, activeThemeName, overlayStyleName, showFpsOverlay, autoDnd
        )
        val encryptedPayload = SecurityEncryption.encrypt(rawJson, passphrase)
        val encryptedWrapper = JSONObject().apply {
            put("app", "NONAME07 Game Center Pro")
            put("encrypted", true)
            put("payload", encryptedPayload)
            put("export_timestamp", System.currentTimeMillis())
        }
        val wrapperString = encryptedWrapper.toString(4)
        try {
            val file = File(context.getExternalFilesDir(null), "noname07_encrypted_backup.json")
            file.writeText(wrapperString)
        } catch (_: Exception) {}
        return wrapperString
    }

    suspend fun importEncryptedBackup(
        database: GameDatabase,
        encryptedWrapperContent: String,
        passphrase: String,
        onPreferencesRestored: (theme: String, overlayStyle: String, showFps: Boolean, autoDnd: Boolean) -> Unit
    ): Boolean {
        val rootObj = JSONObject(encryptedWrapperContent)
        val payload = if (rootObj.optBoolean("encrypted", false)) {
            val encPayload = rootObj.getString("payload")
            SecurityEncryption.decrypt(encPayload, passphrase)
        } else {
            encryptedWrapperContent
        }
        return importBackupFromJson(database, payload, onPreferencesRestored)
    }

    suspend fun importBackupFromJson(
        database: GameDatabase,
        jsonContent: String,
        onPreferencesRestored: (theme: String, overlayStyle: String, showFps: Boolean, autoDnd: Boolean) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val rootJson = JSONObject(jsonContent)

            // 1. Restore Preferences
            if (rootJson.has("preferences")) {
                val prefs = rootJson.getJSONObject("preferences")
                val theme = prefs.optString("active_theme", "Cyber Blue")
                val style = prefs.optString("overlay_style", "Full HUD")
                val fps = prefs.optBoolean("show_fps_overlay", true)
                val dnd = prefs.optBoolean("auto_dnd", true)
                onPreferencesRestored(theme, style, fps, dnd)
            }

            // 2. Restore Game Profiles
            if (rootJson.has("game_profiles")) {
                val profilesArray = rootJson.getJSONArray("game_profiles")
                val profileList = mutableListOf<GameProfileEntity>()
                for (i in 0 until profilesArray.length()) {
                    val pObj = profilesArray.getJSONObject(i)
                    profileList.add(
                        GameProfileEntity(
                            packageName = pObj.getString("packageName"),
                            gameTitle = pObj.optString("gameTitle", "Game"),
                            gamingModeEnabled = pObj.optBoolean("gamingModeEnabled", true),
                            overlayEnabled = pObj.optBoolean("overlayEnabled", true),
                            timerEnabled = pObj.optBoolean("timerEnabled", true),
                            notificationBlockEnabled = pObj.optBoolean("notificationBlockEnabled", true),
                            overlayTheme = pObj.optString("overlayTheme", "Cyber Blue"),
                            overlaySize = pObj.optString("overlaySize", "Medium")
                        )
                    )
                }
                if (profileList.isNotEmpty()) {
                    database.gameProfileDao().insertAll(profileList)
                }
            }

            // 3. Restore Achievements
            if (rootJson.has("achievements")) {
                val achArray = rootJson.getJSONArray("achievements")
                val achList = mutableListOf<AchievementEntity>()
                for (i in 0 until achArray.length()) {
                    val aObj = achArray.getJSONObject(i)
                    achList.add(
                        AchievementEntity(
                            id = aObj.optLong("id", 0L),
                            gameName = aObj.optString("gameName", "General"),
                            rank = aObj.optString("rank", "BRONZE"),
                            level = aObj.optInt("level", 1),
                            winCount = aObj.optInt("winCount", 0),
                            loseCount = aObj.optInt("loseCount", 0),
                            notes = aObj.optString("notes", ""),
                            timestamp = aObj.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
                if (achList.isNotEmpty()) {
                    database.achievementDao().insertAchievements(achList)
                }
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
