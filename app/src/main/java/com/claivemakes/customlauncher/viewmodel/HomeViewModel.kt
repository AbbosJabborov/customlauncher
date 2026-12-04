package com.claivemakes.customlauncher.viewmodel

import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.claivemakes.customlauncher.data.AppRepository
import com.claivemakes.customlauncher.data.SettingsRepository
import com.claivemakes.customlauncher.data.WeatherRepository
import com.claivemakes.customlauncher.domain.model.AppInfo
import com.claivemakes.customlauncher.domain.model.HomeLayoutMode
import com.claivemakes.customlauncher.domain.model.IconSizeOption
import com.claivemakes.customlauncher.domain.model.ItemBackgroundColor
import com.claivemakes.customlauncher.domain.model.ItemHorizontalAlignment
import com.claivemakes.customlauncher.domain.model.ItemVerticalAlignment
import com.claivemakes.customlauncher.domain.model.LauncherSettings
import com.claivemakes.customlauncher.domain.model.TemperatureUnit
import com.claivemakes.customlauncher.domain.model.WallpaperMode
import com.claivemakes.customlauncher.domain.model.WeatherInfo
import com.claivemakes.customlauncher.domain.model.WeatherLocation
import com.claivemakes.customlauncher.util.LauncherUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class CustomWallpaperData(
    val bitmap: ImageBitmap? = null,
    val adaptivePillColor: Color? = null
)

@Immutable
data class HomeUiState(
    val favoriteApps: List<AppInfo> = emptyList(),
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.STACK,
    val gridColumns: Int = LauncherSettings.DEFAULT_GRID_COLUMNS,
    val iconSize: IconSizeOption = IconSizeOption.MEDIUM,
    val itemBackgroundColor: ItemBackgroundColor = ItemBackgroundColor.AUTO,
    val itemBackgroundOpacity: Int = LauncherSettings.DEFAULT_ITEM_BG_OPACITY,
    val itemVerticalAlignment: ItemVerticalAlignment = ItemVerticalAlignment.TOP,
    val itemHorizontalAlignment: ItemHorizontalAlignment = ItemHorizontalAlignment.LEFT,
    val showHomeIcons: Boolean = true,
    val showHomeLabels: Boolean = true,
    val showClock: Boolean = true,
    val showDate: Boolean = true,
    val showWeather: Boolean = true,
    val weatherValueOnly: Boolean = true,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val weatherLocation: WeatherLocation? = null,
    val weather: WeatherInfo? = null,
    val isRefreshingWeather: Boolean = false,
    val wallpaperMode: WallpaperMode = WallpaperMode.THEME_DEFAULT,
    val isAppsLoaded: Boolean = false
)

class HomeViewModel(
    private val appRepository: AppRepository,
    private val settingsRepository: SettingsRepository,
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val isRefreshingWeatherFlow = MutableStateFlow(false)

    val uiState: StateFlow<HomeUiState> = combine(
        appRepository.appsFlow,
        appRepository.isLoaded,
        settingsRepository.settingsFlow,
        settingsRepository.cachedWeatherFlow,
        isRefreshingWeatherFlow
    ) { apps, isLoaded, settings, cachedWeather, isRefreshing ->
        val appsByPkg = apps.associateBy { it.packageName }
        val favorites = settings.favoritePackages.mapNotNull { pkg -> appsByPkg[pkg] }
        HomeUiState(
            favoriteApps = favorites,
            homeLayoutMode = settings.homeLayoutMode,
            gridColumns = settings.gridColumns,
            iconSize = settings.iconSize,
            itemBackgroundColor = settings.itemBackgroundColor,
            itemBackgroundOpacity = settings.itemBackgroundOpacity,
            itemVerticalAlignment = settings.itemVerticalAlignment,
            itemHorizontalAlignment = settings.itemHorizontalAlignment,
            showHomeIcons = settings.showHomeIcons,
            showHomeLabels = settings.showHomeLabels,
            showClock = settings.showClock,
            showDate = settings.showDate,
            showWeather = settings.showWeather,
            weatherValueOnly = settings.weatherValueOnly,
            temperatureUnit = settings.temperatureUnit,
            weatherLocation = settings.weatherLocation,
            weather = cachedWeather,
            isRefreshingWeather = isRefreshing,
            wallpaperMode = settings.wallpaperMode,
            isAppsLoaded = isLoaded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    val customWallpaper: StateFlow<CustomWallpaperData> = settingsRepository.settingsFlow
        .map { settings ->
            if (settings.wallpaperMode == WallpaperMode.CUSTOM_IMAGE) {
                settings.customWallpaperPath
            } else {
                null
            }
        }
        .distinctUntilChanged()
        .map { path ->
            if (path == null) {
                CustomWallpaperData()
            } else {
                withContext(Dispatchers.IO) {
                    val bitmap = LauncherUtils.loadWallpaperBitmap(path)
                    val adaptive = bitmap?.let { LauncherUtils.computeAdaptiveItemBackground(it) }
                    CustomWallpaperData(bitmap = bitmap, adaptivePillColor = adaptive)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CustomWallpaperData()
        )

    fun refreshWeatherIfStale() {
        viewModelScope.launch {
            if (isRefreshingWeatherFlow.value) return@launch
            val settings = settingsRepository.settingsFlow.first()
            val location = settings.weatherLocation ?: return@launch
            if (!settings.showWeather) return@launch

            val cached = settingsRepository.cachedWeatherFlow.first()
            val isStale = cached == null ||
                cached.locationName != location.name ||
                (System.currentTimeMillis() - cached.updatedAtMillis) >= WeatherRepository.STALE_THRESHOLD_MS

            if (isStale) {
                fetchAndStoreWeather(location, showError = false)
            }
        }
    }

    fun forceRefreshWeather() {
        viewModelScope.launch {
            if (isRefreshingWeatherFlow.value) return@launch
            val location = settingsRepository.settingsFlow.first().weatherLocation ?: return@launch
            fetchAndStoreWeather(location, showError = true)
        }
    }

    private suspend fun fetchAndStoreWeather(location: WeatherLocation, showError: Boolean) {
        isRefreshingWeatherFlow.value = true
        weatherRepository.fetchWeather(location)
            .onSuccess { info ->
                settingsRepository.saveCachedWeather(info)
            }
            .onFailure {
                if (showError) {
                    _messages.tryEmit("Unable to refresh weather")
                }
            }
        isRefreshingWeatherFlow.value = false
    }

    fun launchApp(app: AppInfo) {
        appRepository.launchApp(app).onFailure {
            _messages.tryEmit("${app.label} is no longer available")
        }
    }

    fun removeFavorite(packageName: String) {
        viewModelScope.launch {
            settingsRepository.removeFavorite(packageName)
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
