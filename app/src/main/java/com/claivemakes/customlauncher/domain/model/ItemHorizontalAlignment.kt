package com.claivemakes.customlauncher.domain.model

enum class ItemHorizontalAlignment(
    val storageValue: String,
    val displayName: String
) {
    LEFT("left", "Left to right"),
    CENTER("center", "Center"),
    RIGHT("right", "Right to left");

    companion object {
        fun fromStorage(value: String?): ItemHorizontalAlignment {
            return entries.firstOrNull { it.storageValue == value } ?: LEFT
        }
    }
}
