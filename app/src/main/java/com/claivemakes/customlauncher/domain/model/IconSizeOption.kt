package com.claivemakes.customlauncher.domain.model

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class IconSizeOption(
    val storageValue: String,
    val displayName: String,
    val homeIconDp: Dp,
    val drawerIconDp: Dp
) {
    SMALL("small", "Small", 40.dp, 36.dp),
    MEDIUM("medium", "Medium", 48.dp, 42.dp),
    LARGE("large", "Large", 56.dp, 48.dp);

    companion object {
        fun fromStorage(value: String?): IconSizeOption {
            return entries.firstOrNull { it.storageValue == value } ?: MEDIUM
        }
    }
}
