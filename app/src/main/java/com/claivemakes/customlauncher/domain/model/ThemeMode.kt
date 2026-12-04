package com.claivemakes.customlauncher.domain.model

enum class ThemeMode(val storageValue: String, val displayName: String) {
    DARK("dark", "Dark"),
    LIGHT("light", "Light"),
    SYSTEM("system", "System");

    companion object {
        fun fromStorage(value: String?): ThemeMode {
            return entries.firstOrNull { it.storageValue == value } ?: DARK
        }
    }
}
