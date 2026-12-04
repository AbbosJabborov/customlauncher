package com.claivemakes.customlauncher.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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
import com.claivemakes.customlauncher.domain.model.WeatherInfo
import com.claivemakes.customlauncher.domain.model.WeatherLocation
import com.claivemakes.customlauncher.util.LauncherUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "minimal_launcher_settings"
)

class SettingsRepository(context: Context) {

    private val appContext = context.applicationContext

    val settingsFlow: Flow<LauncherSettings> = appContext.launcherDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val columns = (prefs[KEY_GRID_COLUMNS] ?: LauncherSettings.DEFAULT_GRID_COLUMNS)
                .coerceIn(LauncherSettings.MIN_GRID_COLUMNS, LauncherSettings.MAX_GRID_COLUMNS)

            val cornerPercent = (prefs[KEY_ICON_CORNER_PERCENT] ?: LauncherSettings.DEFAULT_CORNER_PERCENT)
                .coerceIn(LauncherSettings.MIN_CORNER_PERCENT, LauncherSettings.MAX_CORNER_PERCENT)

            val itemBgOpacity = (prefs[KEY_ITEM_BG_OPACITY] ?: LauncherSettings.DEFAULT_ITEM_BG_OPACITY)
                .coerceIn(LauncherSettings.MIN_ITEM_BG_OPACITY, LauncherSettings.MAX_ITEM_BG_OPACITY)

            var showIcons = prefs[KEY_SHOW_HOME_ICONS] ?: true
            val showLabels = prefs[KEY_SHOW_HOME_LABELS] ?: true
            if (!showIcons && !showLabels) {
                showIcons = true
            }

            val favorites = parseFavorites(prefs[KEY_FAVORITES].orEmpty())

            val locationName = prefs[KEY_WEATHER_LOC_NAME]
            val lat = prefs[KEY_WEATHER_LAT]
            val lon = prefs[KEY_WEATHER_LON]
            val weatherLocation = if (!locationName.isNullOrBlank() && lat != null && lon != null) {
                WeatherLocation(
                    name = locationName,
                    latitude = lat,
                    longitude = lon,
                    subtitle = prefs[KEY_WEATHER_LOC_SUBTITLE]
                )
            } else {
                null
            }

            val customPrimary = prefs[KEY_CUSTOM_DUOTONE_PRIMARY] ?: 0xFF7C4DFFL
            val customSecondary = prefs[KEY_CUSTOM_DUOTONE_SECONDARY] ?: 0xFF00E5FFL

            LauncherSettings(
                themeMode = ThemeMode.fromStorage(prefs[KEY_THEME_MODE]),
                duotonePalette = DuotonePalette.fromStorage(prefs[KEY_DUOTONE_PALETTE]),
                customDuotonePrimary = customPrimary,
                customDuotoneSecondary = customSecondary,
                launcherFont = LauncherFont.fromStorage(prefs[KEY_LAUNCHER_FONT]),
                iconFilterMode = IconFilterMode.fromStorage(prefs[KEY_ICON_FILTER_MODE]),
                pixelateIcons = prefs[KEY_PIXELATE_ICONS] ?: false,
                iconCornerPercent = cornerPercent,
                iconSize = IconSizeOption.fromStorage(prefs[KEY_ICON_SIZE]),
                itemBackgroundColor = ItemBackgroundColor.fromStorage(prefs[KEY_ITEM_BG_COLOR]),
                itemBackgroundOpacity = itemBgOpacity,
                itemVerticalAlignment = ItemVerticalAlignment.fromStorage(prefs[KEY_ITEM_VERT_ALIGN]),
                itemHorizontalAlignment = ItemHorizontalAlignment.fromStorage(prefs[KEY_ITEM_HORIZ_ALIGN]),
                homeLayoutMode = HomeLayoutMode.fromStorage(prefs[KEY_HOME_LAYOUT_MODE]),
                gridColumns = columns,
                showHomeIcons = showIcons,
                showHomeLabels = showLabels,
                showClock = prefs[KEY_SHOW_CLOCK] ?: true,
                showDate = prefs[KEY_SHOW_DATE] ?: true,
                showWeather = prefs[KEY_SHOW_WEATHER] ?: true,
                weatherValueOnly = prefs[KEY_WEATHER_VALUE_ONLY] ?: true,
                temperatureUnit = TemperatureUnit.fromStorage(prefs[KEY_TEMP_UNIT]),
                weatherLocation = weatherLocation,
                wallpaperMode = WallpaperMode.fromStorage(prefs[KEY_WALLPAPER_MODE]),
                customWallpaperPath = prefs[KEY_CUSTOM_WALLPAPER_PATH],
                favoritePackages = favorites
            )
        }

    val cachedWeatherFlow: Flow<WeatherInfo?> = appContext.launcherDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val temp = prefs[KEY_CACHED_WEATHER_TEMP]
            val code = prefs[KEY_CACHED_WEATHER_CODE]
            val name = prefs[KEY_CACHED_WEATHER_LOC]
            val updated = prefs[KEY_CACHED_WEATHER_TIME]
            if (temp != null && code != null && !name.isNullOrBlank() && updated != null) {
                WeatherInfo(
                    temperatureCelsius = temp,
                    weatherCode = code,
                    locationName = name,
                    updatedAtMillis = updated
                )
            } else {
                null
            }
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.storageValue
        }
    }

    suspend fun setDuotonePalette(palette: DuotonePalette) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_DUOTONE_PALETTE] = palette.storageValue
        }
    }

    suspend fun setCustomDuotoneColors(primary: Long, secondary: Long) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_CUSTOM_DUOTONE_PRIMARY] = primary
            prefs[KEY_CUSTOM_DUOTONE_SECONDARY] = secondary
            prefs[KEY_DUOTONE_PALETTE] = DuotonePalette.CUSTOM.storageValue
        }
    }

    suspend fun setLauncherFont(font: LauncherFont) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_LAUNCHER_FONT] = font.storageValue
        }
    }

    suspend fun setIconFilterMode(mode: IconFilterMode) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_ICON_FILTER_MODE] = mode.storageValue
        }
    }

    suspend fun setPixelateIcons(enabled: Boolean) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_PIXELATE_ICONS] = enabled
        }
    }

    suspend fun setIconCornerPercent(percent: Int) {
        val clamped = percent.coerceIn(
            LauncherSettings.MIN_CORNER_PERCENT,
            LauncherSettings.MAX_CORNER_PERCENT
        )
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_ICON_CORNER_PERCENT] = clamped
        }
    }

    suspend fun setIconSize(size: IconSizeOption) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_ICON_SIZE] = size.storageValue
        }
    }

    suspend fun setItemBackgroundColor(color: ItemBackgroundColor) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_ITEM_BG_COLOR] = color.storageValue
        }
    }

    suspend fun setItemBackgroundOpacity(opacity: Int) {
        val clamped = opacity.coerceIn(
            LauncherSettings.MIN_ITEM_BG_OPACITY,
            LauncherSettings.MAX_ITEM_BG_OPACITY
        )
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_ITEM_BG_OPACITY] = clamped
        }
    }

    suspend fun setItemVerticalAlignment(alignment: ItemVerticalAlignment) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_ITEM_VERT_ALIGN] = alignment.storageValue
        }
    }

    suspend fun setItemHorizontalAlignment(alignment: ItemHorizontalAlignment) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_ITEM_HORIZ_ALIGN] = alignment.storageValue
        }
    }

    suspend fun setHomeLayoutMode(mode: HomeLayoutMode) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_HOME_LAYOUT_MODE] = mode.storageValue
        }
    }

    suspend fun setGridColumns(columns: Int) {
        val clamped = columns.coerceIn(
            LauncherSettings.MIN_GRID_COLUMNS,
            LauncherSettings.MAX_GRID_COLUMNS
        )
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_GRID_COLUMNS] = clamped
        }
    }

    suspend fun setShowHomeIcons(visible: Boolean) {
        appContext.launcherDataStore.edit { prefs ->
            val labelsVisible = prefs[KEY_SHOW_HOME_LABELS] ?: true
            if (!visible && !labelsVisible) {
                return@edit
            }
            prefs[KEY_SHOW_HOME_ICONS] = visible
        }
    }

    suspend fun setShowHomeLabels(visible: Boolean) {
        appContext.launcherDataStore.edit { prefs ->
            val iconsVisible = prefs[KEY_SHOW_HOME_ICONS] ?: true
            if (!visible && !iconsVisible) {
                return@edit
            }
            prefs[KEY_SHOW_HOME_LABELS] = visible
        }
    }

    suspend fun setShowClock(visible: Boolean) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_SHOW_CLOCK] = visible
        }
    }

    suspend fun setShowDate(visible: Boolean) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_SHOW_DATE] = visible
        }
    }

    suspend fun setShowWeather(visible: Boolean) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_SHOW_WEATHER] = visible
        }
    }

    suspend fun setWeatherValueOnly(valueOnly: Boolean) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_WEATHER_VALUE_ONLY] = valueOnly
        }
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_TEMP_UNIT] = unit.storageValue
        }
    }

    suspend fun setWeatherLocation(location: WeatherLocation) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_WEATHER_LOC_NAME] = location.name
            prefs[KEY_WEATHER_LAT] = location.latitude
            prefs[KEY_WEATHER_LON] = location.longitude
            if (location.subtitle != null) {
                prefs[KEY_WEATHER_LOC_SUBTITLE] = location.subtitle
            } else {
                prefs.remove(KEY_WEATHER_LOC_SUBTITLE)
            }
            prefs[KEY_SHOW_WEATHER] = true
        }
    }

    suspend fun clearWeatherLocation() {
        appContext.launcherDataStore.edit { prefs ->
            prefs.remove(KEY_WEATHER_LOC_NAME)
            prefs.remove(KEY_WEATHER_LAT)
            prefs.remove(KEY_WEATHER_LON)
            prefs.remove(KEY_WEATHER_LOC_SUBTITLE)
            prefs.remove(KEY_CACHED_WEATHER_TEMP)
            prefs.remove(KEY_CACHED_WEATHER_CODE)
            prefs.remove(KEY_CACHED_WEATHER_LOC)
            prefs.remove(KEY_CACHED_WEATHER_TIME)
        }
    }

    suspend fun saveCachedWeather(info: WeatherInfo) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_CACHED_WEATHER_TEMP] = info.temperatureCelsius
            prefs[KEY_CACHED_WEATHER_CODE] = info.weatherCode
            prefs[KEY_CACHED_WEATHER_LOC] = info.locationName
            prefs[KEY_CACHED_WEATHER_TIME] = info.updatedAtMillis
        }
    }

    suspend fun setWallpaperMode(mode: WallpaperMode) {
        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_WALLPAPER_MODE] = mode.storageValue
        }
    }

    suspend fun setCustomWallpaperFromUri(uri: Uri): Boolean {
        val savedPath = withContext(Dispatchers.IO) {
            LauncherUtils.saveDownsampledWallpaper(appContext, uri)
        } ?: return false

        appContext.launcherDataStore.edit { prefs ->
            prefs[KEY_CUSTOM_WALLPAPER_PATH] = savedPath
            prefs[KEY_WALLPAPER_MODE] = WallpaperMode.CUSTOM_IMAGE.storageValue
        }
        return true
    }

    suspend fun clearCustomWallpaper() {
        var existingPath: String? = null
        appContext.launcherDataStore.edit { prefs ->
            existingPath = prefs[KEY_CUSTOM_WALLPAPER_PATH]
            prefs.remove(KEY_CUSTOM_WALLPAPER_PATH)
            if (prefs[KEY_WALLPAPER_MODE] == WallpaperMode.CUSTOM_IMAGE.storageValue) {
                prefs[KEY_WALLPAPER_MODE] = WallpaperMode.THEME_DEFAULT.storageValue
            }
        }
        withContext(Dispatchers.IO) {
            LauncherUtils.deleteCustomWallpaper(existingPath)
        }
    }

    suspend fun removeFavorite(packageName: String) {
        appContext.launcherDataStore.edit { prefs ->
            val current = parseFavorites(prefs[KEY_FAVORITES])
            if (packageName in current) {
                prefs[KEY_FAVORITES] = current.filterNot { it == packageName }
                    .joinToString(FAVORITES_SEPARATOR)
            }
        }
    }

    suspend fun toggleFavorite(packageName: String) {
        appContext.launcherDataStore.edit { prefs ->
            val current = parseFavorites(prefs[KEY_FAVORITES])
            val updated = if (packageName in current) {
                current.filterNot { it == packageName }
            } else {
                current + packageName
            }
            prefs[KEY_FAVORITES] = updated.joinToString(FAVORITES_SEPARATOR)
        }
    }

    private fun parseFavorites(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(FAVORITES_SEPARATOR)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    companion object {
        private const val FAVORITES_SEPARATOR = "|"

        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_DUOTONE_PALETTE = stringPreferencesKey("duotone_palette")
        private val KEY_CUSTOM_DUOTONE_PRIMARY = longPreferencesKey("custom_duotone_primary")
        private val KEY_CUSTOM_DUOTONE_SECONDARY = longPreferencesKey("custom_duotone_secondary")
        private val KEY_LAUNCHER_FONT = stringPreferencesKey("launcher_font")
        private val KEY_ICON_FILTER_MODE = stringPreferencesKey("icon_filter_mode")
        private val KEY_PIXELATE_ICONS = booleanPreferencesKey("pixelate_icons")
        private val KEY_ICON_CORNER_PERCENT = intPreferencesKey("icon_corner_percent")
        private val KEY_ICON_SIZE = stringPreferencesKey("icon_size")
        private val KEY_ITEM_BG_COLOR = stringPreferencesKey("item_bg_color")
        private val KEY_ITEM_BG_OPACITY = intPreferencesKey("item_bg_opacity")
        private val KEY_ITEM_VERT_ALIGN = stringPreferencesKey("item_vert_align")
        private val KEY_ITEM_HORIZ_ALIGN = stringPreferencesKey("item_horiz_align")
        private val KEY_HOME_LAYOUT_MODE = stringPreferencesKey("home_layout_mode")
        private val KEY_GRID_COLUMNS = intPreferencesKey("grid_columns")
        private val KEY_SHOW_HOME_ICONS = booleanPreferencesKey("show_home_icons")
        private val KEY_SHOW_HOME_LABELS = booleanPreferencesKey("show_home_labels")
        private val KEY_SHOW_CLOCK = booleanPreferencesKey("show_clock")
        private val KEY_SHOW_DATE = booleanPreferencesKey("show_date")
        private val KEY_SHOW_WEATHER = booleanPreferencesKey("show_weather")
        private val KEY_WEATHER_VALUE_ONLY = booleanPreferencesKey("weather_value_only")
        private val KEY_TEMP_UNIT = stringPreferencesKey("temperature_unit")
        private val KEY_WEATHER_LOC_NAME = stringPreferencesKey("weather_loc_name")
        private val KEY_WEATHER_LOC_SUBTITLE = stringPreferencesKey("weather_loc_subtitle")
        private val KEY_WEATHER_LAT = doublePreferencesKey("weather_lat")
        private val KEY_WEATHER_LON = doublePreferencesKey("weather_lon")
        private val KEY_CACHED_WEATHER_TEMP = doublePreferencesKey("cached_weather_temp")
        private val KEY_CACHED_WEATHER_CODE = intPreferencesKey("cached_weather_code")
        private val KEY_CACHED_WEATHER_LOC = stringPreferencesKey("cached_weather_loc")
        private val KEY_CACHED_WEATHER_TIME = longPreferencesKey("cached_weather_time")
        private val KEY_WALLPAPER_MODE = stringPreferencesKey("wallpaper_mode")
        private val KEY_CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        private val KEY_FAVORITES = stringPreferencesKey("favorite_packages")
    }
}
