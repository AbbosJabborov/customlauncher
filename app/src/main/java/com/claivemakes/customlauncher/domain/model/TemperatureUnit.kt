package com.claivemakes.customlauncher.domain.model

import kotlin.math.round

enum class TemperatureUnit(val storageValue: String, val displayName: String, val symbol: String) {
    CELSIUS("celsius", "°C", "°C"),
    FAHRENHEIT("fahrenheit", "°F", "°F");

    fun format(tempCelsius: Double, valueOnly: Boolean = false): String {
        val value = if (this == FAHRENHEIT) {
            tempCelsius * 9.0 / 5.0 + 32.0
        } else {
            tempCelsius
        }
        val rounded = round(value).toInt()
        return if (valueOnly) "$rounded°" else "$rounded$symbol"
    }

    companion object {
        fun fromStorage(value: String?): TemperatureUnit {
            return entries.firstOrNull { it.storageValue == value } ?: CELSIUS
        }
    }
}
