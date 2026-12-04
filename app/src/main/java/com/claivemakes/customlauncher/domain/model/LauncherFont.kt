package com.claivemakes.customlauncher.domain.model

import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily

enum class LauncherFont(val storageValue: String, val displayName: String) {
    SYSTEM("system", "System"),
    CONDENSED("condensed", "Condensed"),
    SERIF("serif", "Serif"),
    MONOSPACE("mono", "Mono");

    fun toFontFamily(): FontFamily {
        return when (this) {
            SYSTEM -> FontFamily.Default
            CONDENSED -> FontFamily(
                Typeface.create("sans-serif-condensed", Typeface.NORMAL)
            )
            SERIF -> FontFamily.Serif
            MONOSPACE -> FontFamily.Monospace
        }
    }

    companion object {
        fun fromStorage(value: String?): LauncherFont {
            return entries.firstOrNull { it.storageValue == value } ?: SYSTEM
        }
    }
}
