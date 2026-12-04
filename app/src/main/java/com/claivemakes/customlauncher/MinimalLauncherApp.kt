package com.claivemakes.customlauncher

import android.app.Application
import com.claivemakes.customlauncher.data.AppRepository
import com.claivemakes.customlauncher.data.SettingsRepository
import com.claivemakes.customlauncher.data.WeatherRepository

class MinimalLauncherApp : Application() {

    val appRepository: AppRepository by lazy { AppRepository(this) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val weatherRepository: WeatherRepository by lazy { WeatherRepository(this) }
}
