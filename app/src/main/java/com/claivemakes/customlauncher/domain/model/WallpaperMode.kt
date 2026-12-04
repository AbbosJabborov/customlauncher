package com.claivemakes.customlauncher.domain.model

enum class WallpaperMode(val storageValue: String, val displayName: String) {
    THEME_DEFAULT("theme_default", "Minimal Solid"),
    SYSTEM_WALLPAPER("system_wallpaper", "System Wallpaper"),
    CUSTOM_IMAGE("custom_image", "Custom Image");

    companion object {
        fun fromStorage(value: String?): WallpaperMode {
            return entries.firstOrNull { it.storageValue == value } ?: THEME_DEFAULT
        }
    }
}
