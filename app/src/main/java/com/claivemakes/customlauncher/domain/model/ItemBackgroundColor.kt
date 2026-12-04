package com.claivemakes.customlauncher.domain.model

import androidx.compose.ui.graphics.Color

enum class ItemBackgroundColor(
    val storageValue: String,
    val displayName: String,
    val fixedColor: Color?
) {
    AUTO("auto", "Auto", null),
    ACCENT("accent", "Accent", null),
    SURFACE("surface", "Surface", null),
    DARK("dark", "Dark", Color(0xFF151921)),
    LIGHT("light", "Light", Color(0xFFEDEFF4)),
    AMBER("amber", "Amber", Color(0xFF2D2318)),
    SAGE("sage", "Sage", Color(0xFF182820)),
    ROSE("rose", "Rose", Color(0xFF2B1C27));

    companion object {
        fun fromStorage(value: String?): ItemBackgroundColor {
            return entries.firstOrNull { it.storageValue == value } ?: AUTO
        }
    }
}
