package com.claivemakes.customlauncher.domain.model

import androidx.compose.runtime.Immutable

enum class WeatherCondition {
    CLEAR,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    RAIN,
    SNOW,
    STORM
}

@Immutable
data class WeatherInfo(
    val temperatureCelsius: Double,
    val weatherCode: Int,
    val locationName: String,
    val updatedAtMillis: Long
) {
    val condition: WeatherCondition
        get() = when (weatherCode) {
            0, 1 -> WeatherCondition.CLEAR
            2 -> WeatherCondition.PARTLY_CLOUDY
            3 -> WeatherCondition.CLOUDY
            45, 48 -> WeatherCondition.FOG
            51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherCondition.RAIN
            71, 73, 75, 77, 85, 86 -> WeatherCondition.SNOW
            95, 96, 99 -> WeatherCondition.STORM
            else -> WeatherCondition.CLOUDY
        }

    val conditionLabel: String
        get() = when (condition) {
            WeatherCondition.CLEAR -> "Clear"
            WeatherCondition.PARTLY_CLOUDY -> "Partly cloudy"
            WeatherCondition.CLOUDY -> "Cloudy"
            WeatherCondition.FOG -> "Fog"
            WeatherCondition.RAIN -> "Rain"
            WeatherCondition.SNOW -> "Snow"
            WeatherCondition.STORM -> "Storm"
        }
}
