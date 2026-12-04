package com.claivemakes.customlauncher.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val duotonePalette: DuotonePalette = DuotonePalette.SLATE_ICE,
    val customDuotonePrimary: Long = 0xFF7C4DFFL,
    val customDuotoneSecondary: Long = 0xFF00E5FFL,
    val launcherFont: LauncherFont = LauncherFont.SYSTEM,
    val iconFilterMode: IconFilterMode = IconFilterMode.DUOTONE,
    val pixelateIcons: Boolean = false,
    val iconCornerPercent: Int = DEFAULT_CORNER_PERCENT,
    val iconSize: IconSizeOption = IconSizeOption.MEDIUM,
    val itemBackgroundColor: ItemBackgroundColor = ItemBackgroundColor.AUTO,
    val itemBackgroundOpacity: Int = DEFAULT_ITEM_BG_OPACITY,
    val itemVerticalAlignment: ItemVerticalAlignment = ItemVerticalAlignment.TOP,
    val itemHorizontalAlignment: ItemHorizontalAlignment = ItemHorizontalAlignment.LEFT,
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.STACK,
    val gridColumns: Int = DEFAULT_GRID_COLUMNS,
    val showHomeIcons: Boolean = true,
    val showHomeLabels: Boolean = true,
    val showClock: Boolean = true,
    val showDate: Boolean = true,
    val showWeather: Boolean = true,
    val weatherValueOnly: Boolean = true,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val weatherLocation: WeatherLocation? = null,
    val wallpaperMode: WallpaperMode = WallpaperMode.THEME_DEFAULT,
    val customWallpaperPath: String? = null,
    val favoritePackages: List<String> = emptyList()
) {
    companion object {
        const val MIN_GRID_COLUMNS = 3
        const val MAX_GRID_COLUMNS = 5
        const val DEFAULT_GRID_COLUMNS = 4
        const val MIN_CORNER_PERCENT = 0
        const val MAX_CORNER_PERCENT = 50
        const val DEFAULT_CORNER_PERCENT = 24
        const val MIN_ITEM_BG_OPACITY = 0
        const val MAX_ITEM_BG_OPACITY = 100
        const val DEFAULT_ITEM_BG_OPACITY = 32
    }
}
