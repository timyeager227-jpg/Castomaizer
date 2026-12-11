package com.custom.launcher.theme

import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.Base64
import org.json.JSONObject
import java.io.IOException

data class InstalledAppItem(
    val label: String,
    val packageName: String,
    val defaultIcon: Bitmap
)

class ThemePackManager(private val context: Context) {

    fun loadInstalledApps(): List<InstalledAppItem> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)

        return resolveInfos
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                val bitmap = drawableToBitmap(info.loadIcon(pm))
                InstalledAppItem(label = label, packageName = pkg, defaultIcon = bitmap)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    fun applySystemWallpaper(bitmap: Bitmap): Boolean {
        return try {
            val manager = WallpaperManager.getInstance(context)
            manager.setBitmap(bitmap)
            true
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    fun parseThemeJson(jsonString: String): Result<LauncherTheme> {
        return runCatching {
            val obj = JSONObject(jsonString)
            val id = obj.optString("id", "custom_${System.currentTimeMillis()}")
            val name = obj.optString("name", "Стиль Nano Banana")
            val stylePrompt = obj.optString("stylePrompt", "")
            val fontName = obj.optString("fontPreset", "SANS").uppercase()
            val fontPreset = FontStylePreset.entries.firstOrNull { it.name == fontName }
                ?: FontStylePreset.SANS

            val labelColor = parseHexColor(obj.optString("labelColor", "#FFFFFF"), androidx.compose.ui.graphics.Color.White)
            val badgeColor = parseHexColor(obj.optString("iconBadgeColor", "#CC1E2430"), androidx.compose.ui.graphics.Color(0xCC1E2430))
            val accentColor = parseHexColor(obj.optString("accentColor", "#4FC3F7"), androidx.compose.ui.graphics.Color(0xFF4FC3F7))
            val snowEffect = obj.optBoolean("snowEffectEnabled", false)
            val wallpaperBase64 = obj.optString("wallpaperBitmapBase64", "").takeIf { it.isNotBlank() }

            val iconsMap = mutableMapOf<String, String>()
            val iconsObj = obj.optJSONObject("iconOverridesBase64")
            if (iconsObj != null) {
                val keys = iconsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val value = iconsObj.optString(key, "")
                    if (value.isNotBlank()) {
                        iconsMap[key] = value
                    }
                }
            }

            LauncherTheme(
                id = id,
                name = name,
                stylePrompt = stylePrompt,
                fontPreset = fontPreset,
                labelColor = labelColor,
                iconBadgeColor = badgeColor,
                accentColor = accentColor,
                snowEffectEnabled = snowEffect,
                wallpaperBitmapBase64 = wallpaperBase64,
                iconOverridesBase64 = iconsMap
            )
        }
    }

    fun decodeBase64Bitmap(base64Str: String): Bitmap? {
        return runCatching {
            val cleaned = base64Str.substringAfter(",")
            val bytes = Base64.decode(cleaned, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }

    fun buildNanoBananaPrompt(userStyleDescription: String): String {
        val cleanDesc = userStyleDescription.trim().ifEmpty {
            "Winter holiday snow style with soft cyan and warm gold lighting"
        }
        return """
Create a strictly unified mobile phone theme kit for style: "$cleanDesc".
Rules:
1. Keep identical color palette, lighting direction, material finish, and corner radius across all icons and wallpaper.
2. Output a clean 4x4 grid of 16 square icons on a solid #00FF00 background (no text inside icons): Phone, Messages, Browser, Camera, Gallery, Music, Settings, Calendar, Clock, Maps, Mail, Files, Calculator, Weather, Notes, Store.
3. Match typography mood: clean, legible, high contrast against the wallpaper.
        """.trimIndent()
    }

    private fun parseHexColor(hex: String, fallback: androidx.compose.ui.graphics.Color): androidx.compose.ui.graphics.Color {
        return runCatching {
            val normalized = if (hex.startsWith("#")) hex else "#$hex"
            androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(normalized))
        }.getOrDefault(fallback)
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return drawable.bitmap
        }
        val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 128
        val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 128
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
