package com.example.util

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.Log

data class InstalledGameInfo(
    val title: String,
    val packageName: String,
    val category: String,
    val isGame: Boolean,
    val iconDrawable: Drawable?
)

object InstalledAppScanner {

    fun scanInstalledGamesAndApps(context: Context): List<InstalledGameInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
        } catch (e: Exception) {
            Log.e("NONAME07", "Error querying intent activities: ${e.message}")
            emptyList()
        }

        val myPackageName = context.packageName

        return resolveInfos
            .mapNotNull { resolveInfo ->
                val pkgName = resolveInfo.activityInfo.packageName
                if (pkgName == myPackageName) return@mapNotNull null

                val appLabel = resolveInfo.loadLabel(pm).toString()
                val iconDrawable = try {
                    resolveInfo.loadIcon(pm)
                } catch (e: Exception) {
                    null
                }

                val appInfo = try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.getApplicationInfo(pkgName, PackageManager.ApplicationInfoFlags.of(0))
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getApplicationInfo(pkgName, 0)
                    }
                } catch (e: Exception) {
                    null
                }

                val isGameCategory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && appInfo != null) {
                    appInfo.category == ApplicationInfo.CATEGORY_GAME ||
                            (appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0
                } else false

                val categoryStr = when {
                    isGameCategory -> "Android Game"
                    appLabel.contains("game", ignoreCase = true) || pkgName.contains("game", ignoreCase = true) -> "Game"
                    else -> "Installed App"
                }

                InstalledGameInfo(
                    title = appLabel,
                    packageName = pkgName,
                    category = categoryStr,
                    isGame = isGameCategory,
                    iconDrawable = iconDrawable
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.title.lowercase() }
    }

    fun launchApp(context: Context, packageName: String): Boolean {
        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e("NONAME07", "Error launching package $packageName: ${e.message}")
            false
        }
    }
}
