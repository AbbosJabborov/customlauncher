package com.claivemakes.customlauncher.domain.model

enum class ItemVerticalAlignment(
    val storageValue: String,
    val displayName: String
) {
    TOP("top", "Top to bottom"),
    BOTTOM("bottom", "Bottom to top");

    companion object {
        fun fromStorage(value: String?): ItemVerticalAlignment {
            return entries.firstOrNull { it.storageValue == value } ?: TOP
        }
    }
}
