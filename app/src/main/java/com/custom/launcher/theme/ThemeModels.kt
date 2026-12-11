package com.custom.launcher.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

enum class FontStylePreset(val displayName: String, val fontFamily: FontFamily) {
    SANS("Современный Sans", FontFamily.SansSerif),
    SERIF("Классический Serif", FontFamily.Serif),
    MONO("Техно / Код Mono", FontFamily.Monospace),
    CURSIVE("Декоративный Cursive", FontFamily.Cursive)
}

data class LauncherTheme(
    val id: String,
    val name: String,
    val stylePrompt: String,
    val fontPreset: FontStylePreset,
    val labelColor: Color,
    val iconBadgeColor: Color,
    val accentColor: Color,
    val snowEffectEnabled: Boolean,
    val wallpaperResId: Int? = null,
    val wallpaperBitmapBase64: String? = null,
    val iconOverridesBase64: Map<String, String> = emptyMap()
)

object BuiltInThemes {
    val defaultTheme = LauncherTheme(
        id = "default_clean",
        name = "Базовый стиль",
        stylePrompt = "Clean minimalist glassmorphism launcher theme with soft light highlights",
        fontPreset = FontStylePreset.SANS,
        labelColor = Color.White,
        iconBadgeColor = Color(0xCC1E2430),
        accentColor = Color(0xFF4FC3F7),
        snowEffectEnabled = false
    )

    val winterSnowTheme = LauncherTheme(
        id = "winter_snow",
        name = "Зимний снег",
        stylePrompt = "Cozy winter snow style, icy cyan and warm amber accents, frosted glass icons, gentle falling snowflakes",
        fontPreset = FontStylePreset.SERIF,
        labelColor = Color(0xFFF3FAFF),
        iconBadgeColor = Color(0xCC13293D),
        accentColor = Color(0xFFFFB74D),
        snowEffectEnabled = true
    )

    val cyberNeonTheme = LauncherTheme(
        id = "cyber_neon",
        name = "Кибер-неон",
        stylePrompt = "Dark cyberpunk neon style, electric cyan and magenta highlights, sharp monospace typography",
        fontPreset = FontStylePreset.MONO,
        labelColor = Color(0xFF80DEEA),
        iconBadgeColor = Color(0xDD11131F),
        accentColor = Color(0xFFFF4081),
        snowEffectEnabled = false
    )

    val all: List<LauncherTheme> = listOf(defaultTheme, winterSnowTheme, cyberNeonTheme)
}
