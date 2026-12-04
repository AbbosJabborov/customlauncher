package com.claivemakes.customlauncher.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.claivemakes.customlauncher.MinimalLauncherApp

class LauncherViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val app = application as MinimalLauncherApp
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(
                    app.appRepository,
                    app.settingsRepository,
                    app.weatherRepository
                ) as T
            }
            modelClass.isAssignableFrom(AppDrawerViewModel::class.java) -> {
                AppDrawerViewModel(app.appRepository, app.settingsRepository) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(
                    app,
                    app.appRepository,
                    app.settingsRepository,
                    app.weatherRepository
                ) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
