package com.claivemakes.customlauncher.domain.model

enum class IconFilterMode(val storageValue: String, val displayName: String) {
    DUOTONE("duotone", "Duotone"),
    MONOCHROME("monochrome", "Mono"),
    MUTED("muted", "Muted"),
    ORIGINAL("original", "Original");

    companion object {
        fun fromStorage(value: String?): IconFilterMode {
            return entries.firstOrNull { it.storageValue == value } ?: DUOTONE
        }
    }
}
