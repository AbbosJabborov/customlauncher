package com.claivemakes.customlauncher.domain.model

enum class HomeLayoutMode(val storageValue: String, val displayName: String) {
    STACK("stack", "Stack"),
    GRID("grid", "Grid");

    companion object {
        fun fromStorage(value: String?): HomeLayoutMode {
            return entries.firstOrNull { it.storageValue == value } ?: STACK
        }
    }
}
