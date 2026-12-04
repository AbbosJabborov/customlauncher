package com.claivemakes.customlauncher.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class WeatherLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val subtitle: String? = null
)
