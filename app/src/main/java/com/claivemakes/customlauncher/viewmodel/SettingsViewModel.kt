package com.claivemakes.customlauncher.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.claivemakes.customlauncher.data.AppRepository
import com.claivemakes.customlauncher.data.SettingsRepository
import com.claivemakes.customlauncher.data.WeatherRepository
import com.claivemakes.customlauncher.domain.model.AppInfo
import com.claivemakes.customlauncher.domain.model.DuotonePalette
import com.claivemakes.customlauncher.domain.model.HomeLayoutMode
import com.claivemakes.customlauncher.domain.model.IconFilterMode
import com.claivemakes.customlauncher.domain.model.IconSizeOption
import com.claivemakes.customlauncher.domain.model.ItemBackgroundColor
import com.claivemakes.customlauncher.domain.model.ItemHorizontalAlignment
import com.claivemakes.customlauncher.domain.model.ItemVerticalAlignment
import com.claivemakes.customlauncher.domain.model.LauncherFont
import com.claivemakes.customlauncher.domain.model.LauncherSettings
import com.claivemakes.customlauncher.domain.model.TemperatureUnit
import com.claivemakes.customlauncher.domain.model.ThemeMode
import com.claivemakes.customlauncher.domain.model.WallpaperMode
import com.claivemakes.customlauncher.domain.model.WeatherLocation
import com.claivemakes.customlauncher.util.LauncherUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
data class SettingsUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val allApps: List<AppInfo> = emptyList(),
    val isDefaultLauncher: Boolean = false,
    val isSavingWallpaper: Boolean = false,
    val cityQuery: String = "",
    val cityResults: List<WeatherLocation> = emptyList(),
    val isSearchingCity: Boolean = false,
    val isDetectingLocation: Boolean = false
)

class SettingsViewModel(
    private val application: Application,
    appRepository: AppRepository,
    private val settingsRepository: SettingsRepository,
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val isDefaultLauncherFlow = MutableStateFlow(LauncherUtils.isDefaultLauncher(application))
    private val isSavingWallpaperFlow = MutableStateFlow(false)
    private val cityQueryFlow = MutableStateFlow("")
    private val cityResultsFlow = MutableStateFlow<List<WeatherLocation>>(emptyList())
    private val isSearchingCityFlow = MutableStateFlow(false)
    private val isDetectingLocationFlow = MutableStateFlow(false)

    private var citySearchJob: Job? = null

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val weatherSearchStateFlow = combine(
        cityQueryFlow,
        cityResultsFlow,
        isSearchingCityFlow,
        isDetectingLocationFlow
    ) { query, results, searching, detecting ->
        WeatherSearchState(query, results, searching, detecting)
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settingsFlow,
        appRepository.appsFlow,
        isDefaultLauncherFlow,
        isSavingWallpaperFlow,
        weatherSearchStateFlow
    ) { settings, apps, isDefault, isSaving, searchState ->
        SettingsUiState(
            settings = settings,
            allApps = apps,
            isDefaultLauncher = isDefault,
            isSavingWallpaper = isSaving,
            cityQuery = searchState.query,
            cityResults = searchState.results,
            isSearchingCity = searchState.isSearching,
            isDetectingLocation = searchState.isDetecting
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(
            isDefaultLauncher = LauncherUtils.isDefaultLauncher(application)
        )
    )

    fun refreshDefaultLauncherStatus() {
        isDefaultLauncherFlow.value = LauncherUtils.isDefaultLauncher(application)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setDuotonePalette(palette: DuotonePalette) {
        viewModelScope.launch {
            settingsRepository.setDuotonePalette(palette)
        }
    }

    fun setCustomDuotoneColors(primary: Long, secondary: Long) {
        viewModelScope.launch {
            settingsRepository.setCustomDuotoneColors(primary, secondary)
        }
    }

    fun setLauncherFont(font: LauncherFont) {
        viewModelScope.launch {
            settingsRepository.setLauncherFont(font)
        }
    }

    fun setIconFilterMode(mode: IconFilterMode) {
        viewModelScope.launch {
            settingsRepository.setIconFilterMode(mode)
        }
    }

    fun setPixelateIcons(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setPixelateIcons(enabled)
        }
    }

    fun setIconCornerPercent(percent: Int) {
        viewModelScope.launch {
            settingsRepository.setIconCornerPercent(percent)
        }
    }

    fun setIconSize(size: IconSizeOption) {
        viewModelScope.launch {
            settingsRepository.setIconSize(size)
        }
    }

    fun setItemBackgroundColor(color: ItemBackgroundColor) {
        viewModelScope.launch {
            settingsRepository.setItemBackgroundColor(color)
        }
    }

    fun setItemBackgroundOpacity(opacity: Int) {
        viewModelScope.launch {
            settingsRepository.setItemBackgroundOpacity(opacity)
        }
    }

    fun setItemVerticalAlignment(alignment: ItemVerticalAlignment) {
        viewModelScope.launch {
            settingsRepository.setItemVerticalAlignment(alignment)
        }
    }

    fun setItemHorizontalAlignment(alignment: ItemHorizontalAlignment) {
        viewModelScope.launch {
            settingsRepository.setItemHorizontalAlignment(alignment)
        }
    }

    fun setHomeLayoutMode(mode: HomeLayoutMode) {
        viewModelScope.launch {
            settingsRepository.setHomeLayoutMode(mode)
        }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch {
            settingsRepository.setGridColumns(columns)
        }
    }

    fun setShowHomeIcons(visible: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowHomeIcons(visible)
        }
    }

    fun setShowHomeLabels(visible: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowHomeLabels(visible)
        }
    }

    fun setShowClock(visible: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowClock(visible)
        }
    }

    fun setShowDate(visible: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowDate(visible)
        }
    }

    fun setShowWeather(visible: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowWeather(visible)
        }
    }

    fun setWeatherValueOnly(valueOnly: Boolean) {
        viewModelScope.launch {
            settingsRepository.setWeatherValueOnly(valueOnly)
        }
    }

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch {
            settingsRepository.setTemperatureUnit(unit)
        }
    }

    fun updateCityQuery(query: String) {
        cityQueryFlow.value = query
        citySearchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            cityResultsFlow.value = emptyList()
            isSearchingCityFlow.value = false
            return
        }
        citySearchJob = viewModelScope.launch {
            isSearchingCityFlow.value = true
            delay(350L)
            weatherRepository.searchCities(trimmed)
                .onSuccess { results ->
                    cityResultsFlow.value = results
                }
                .onFailure {
                    cityResultsFlow.value = emptyList()
                    _messages.tryEmit("Unable to search cities")
                }
            isSearchingCityFlow.value = false
        }
    }

    fun clearCitySearch() {
        citySearchJob?.cancel()
        cityQueryFlow.value = ""
        cityResultsFlow.value = emptyList()
        isSearchingCityFlow.value = false
    }

    fun selectWeatherLocation(location: WeatherLocation) {
        viewModelScope.launch {
            settingsRepository.setWeatherLocation(location)
            clearCitySearch()
            weatherRepository.fetchWeather(location)
                .onSuccess { info -> settingsRepository.saveCachedWeather(info) }
                .onFailure { _messages.tryEmit("Location saved; weather will update when online") }
        }
    }

    fun detectCurrentLocation() {
        viewModelScope.launch {
            if (isDetectingLocationFlow.value) return@launch
            isDetectingLocationFlow.value = true
            weatherRepository.getCurrentCoarseLocation()
                .onSuccess { location ->
                    settingsRepository.setWeatherLocation(location)
                    clearCitySearch()
                    weatherRepository.fetchWeather(location)
                        .onSuccess { info -> settingsRepository.saveCachedWeather(info) }
                }
                .onFailure {
                    _messages.tryEmit("Could not read coarse location; try searching a city")
                }
            isDetectingLocationFlow.value = false
        }
    }

    fun clearWeatherLocation() {
        viewModelScope.launch {
            settingsRepository.clearWeatherLocation()
        }
    }

    fun setWallpaperMode(mode: WallpaperMode) {
        viewModelScope.launch {
            settingsRepository.setWallpaperMode(mode)
        }
    }

    fun importCustomWallpaper(uri: Uri) {
        viewModelScope.launch {
            isSavingWallpaperFlow.value = true
            val ok = settingsRepository.setCustomWallpaperFromUri(uri)
            isSavingWallpaperFlow.value = false
            if (!ok) {
                _messages.tryEmit("Could not load selected image")
            }
        }
    }

    fun clearCustomWallpaper() {
        viewModelScope.launch {
            settingsRepository.clearCustomWallpaper()
        }
    }

    fun toggleFavorite(packageName: String) {
        viewModelScope.launch {
            settingsRepository.toggleFavorite(packageName)
        }
    }

    private data class WeatherSearchState(
        val query: String,
        val results: List<WeatherLocation>,
        val isSearching: Boolean,
        val isDetecting: Boolean
    )
}
