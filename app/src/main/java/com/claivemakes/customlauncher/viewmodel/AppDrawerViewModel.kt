package com.claivemakes.customlauncher.viewmodel

import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.claivemakes.customlauncher.data.AppRepository
import com.claivemakes.customlauncher.data.SettingsRepository
import com.claivemakes.customlauncher.domain.model.AppInfo
import com.claivemakes.customlauncher.domain.model.IconSizeOption
import com.claivemakes.customlauncher.domain.model.ItemBackgroundColor
import com.claivemakes.customlauncher.domain.model.LauncherSettings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class AppDrawerUiState(
    val apps: List<AppInfo> = emptyList(),
    val favoritePackages: Set<String> = emptySet(),
    val searchQuery: String = "",
    val iconSize: IconSizeOption = IconSizeOption.MEDIUM,
    val itemBackgroundColor: ItemBackgroundColor = ItemBackgroundColor.AUTO,
    val itemBackgroundOpacity: Int = LauncherSettings.DEFAULT_ITEM_BG_OPACITY,
    val isLoading: Boolean = true
)

class AppDrawerViewModel(
    private val appRepository: AppRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val iconRevision: StateFlow<Int> = appRepository.iconRevision

    val uiState: StateFlow<AppDrawerUiState> = combine(
        appRepository.appsFlow,
        appRepository.isLoaded,
        settingsRepository.settingsFlow,
        searchQueryFlow
    ) { allApps, isLoaded, settings, query ->
        val trimmed = query.trim()
        val filtered = if (trimmed.isEmpty()) {
            allApps
        } else {
            allApps.filter { app ->
                app.label.contains(trimmed, ignoreCase = true)
            }
        }
        AppDrawerUiState(
            apps = filtered,
            favoritePackages = settings.favoritePackages.toSet(),
            searchQuery = query,
            iconSize = settings.iconSize,
            itemBackgroundColor = settings.itemBackgroundColor,
            itemBackgroundOpacity = settings.itemBackgroundOpacity,
            isLoading = !isLoaded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppDrawerUiState()
    )

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun clearSearch() {
        searchQueryFlow.value = ""
    }

    fun launchApp(app: AppInfo) {
        appRepository.launchApp(app).onFailure {
            _messages.tryEmit("${app.label} is no longer available")
        }
    }

    fun toggleFavorite(packageName: String) {
        viewModelScope.launch {
            settingsRepository.toggleFavorite(packageName)
        }
    }

    fun openAppInfo(packageName: String) {
        if (!appRepository.openAppInfo(packageName)) {
            _messages.tryEmit("Unable to open app info")
        }
    }

    fun uninstallApp(packageName: String) {
        if (!appRepository.uninstallApp(packageName)) {
            _messages.tryEmit("Unable to start uninstall")
        }
    }

    fun hasCustomIcon(packageName: String): Boolean =
        appRepository.hasCustomIcon(packageName)

    fun setCustomAppIcon(packageName: String, uri: Uri) {
        viewModelScope.launch {
            val ok = appRepository.setCustomIcon(packageName, uri)
            if (!ok) {
                _messages.tryEmit("Could not load selected icon image")
            }
        }
    }

    fun clearCustomAppIcon(packageName: String) {
        viewModelScope.launch {
            appRepository.clearCustomIcon(packageName)
        }
    }

    fun getCachedIcon(packageName: String): ImageBitmap? =
        appRepository.getCachedIcon(packageName)

    suspend fun loadIcon(packageName: String): ImageBitmap? =
        appRepository.loadIcon(packageName)
}
