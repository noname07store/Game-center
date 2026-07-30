package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri

data class SocialItem(
    val id: String,
    val title: String,
    val username: String,
    val url: String,
    val appPackage: String? = null
)

object SocialConfig {
    const val DEVELOPER_NAME = "NONAME07"
    const val APP_NAME = "NONAME07 Game Center Pro"
    const val WEBSITE_URL = "https://noname07store.my.id"
    const val GITHUB_URL = "https://github.com/noname07store"
    const val YOUTUBE_URL = "https://www.youtube.com/@NONAME07_WEB"
    const val TIKTOK_URL = "https://tiktok.com/@noname07web"
    const val INSTAGRAM_URL = "https://www.instagram.com/noname07_web"
    const val THREADS_URL = "https://www.threads.com/@noname07_web"
    const val FACEBOOK_URL = "https://www.facebook.com/share/1913VdvqP7/"
    const val DISCORD_URL = ""
    const val TELEGRAM_URL = ""
    const val WHATSAPP_URL = ""
    const val EMAIL_ADDRESS = ""
    const val COPYRIGHT = "© 2026 NONAME07"
    const val VERSION_NAME = "1.0.0"
    const val BUILD_NUMBER = "20260730.01"

    val socialList = listOf(
        SocialItem(
            id = "website",
            title = "Website Store",
            username = "noname07store.my.id",
            url = WEBSITE_URL
        ),
        SocialItem(
            id = "github",
            title = "GitHub",
            username = "@noname07store",
            url = GITHUB_URL,
            appPackage = "com.github.android"
        ),
        SocialItem(
            id = "youtube",
            title = "YouTube",
            username = "@NONAME07_WEB",
            url = YOUTUBE_URL,
            appPackage = "com.google.android.youtube"
        ),
        SocialItem(
            id = "tiktok",
            title = "TikTok",
            username = "@noname07web",
            url = TIKTOK_URL,
            appPackage = "com.zhiliaoapp.musically"
        ),
        SocialItem(
            id = "instagram",
            title = "Instagram",
            username = "@noname07_web",
            url = INSTAGRAM_URL,
            appPackage = "com.instagram.android"
        ),
        SocialItem(
            id = "threads",
            title = "Threads",
            username = "@noname07_web",
            url = THREADS_URL,
            appPackage = "com.instagram.barcelona"
        ),
        SocialItem(
            id = "facebook",
            title = "Facebook",
            username = "NONAME07 Official",
            url = FACEBOOK_URL,
            appPackage = "com.facebook.katana"
        )
    )

    fun openUrl(context: Context, url: String, appPackage: String? = null) {
        if (url.isBlank()) return
        var success = false
        if (!appPackage.isNullOrBlank()) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    setPackage(appPackage)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                success = true
            } catch (_: Exception) {
                // Native app not installed or refused intent
            }
        }
        if (!success) {
            try {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(browserIntent)
            } catch (_: Exception) {}
        }
    }
}
