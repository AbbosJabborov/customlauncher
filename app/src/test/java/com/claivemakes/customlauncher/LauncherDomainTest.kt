package com.claivemakes.customlauncher

import com.claivemakes.customlauncher.domain.model.DuotonePalette
import com.claivemakes.customlauncher.domain.model.HomeLayoutMode
import com.claivemakes.customlauncher.domain.model.IconFilterMode
import com.claivemakes.customlauncher.domain.model.IconSizeOption
import com.claivemakes.customlauncher.domain.model.ItemBackgroundColor
import com.claivemakes.customlauncher.domain.model.LauncherFont
import com.claivemakes.customlauncher.domain.model.LauncherSettings
import com.claivemakes.customlauncher.domain.model.TemperatureUnit
import com.claivemakes.customlauncher.domain.model.ThemeMode
import com.claivemakes.customlauncher.domain.model.WallpaperMode
import com.claivemakes.customlauncher.domain.model.WeatherCondition
import com.claivemakes.customlauncher.domain.model.WeatherInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherDomainTest {

    @Test
    fun defaultSettings_useStackDarkDuotoneAndValueOnlyWeather() {
        val defaults = LauncherSettings()
        assertEquals(ThemeMode.DARK, defaults.themeMode)
        assertEquals(DuotonePalette.SLATE_ICE, defaults.duotonePalette)
        assertEquals(LauncherFont.SYSTEM, defaults.launcherFont)
        assertEquals(IconFilterMode.DUOTONE, defaults.iconFilterMode)
        assertFalse(defaults.pixelateIcons)
        assertEquals(24, defaults.iconCornerPercent)
        assertEquals(IconSizeOption.MEDIUM, defaults.iconSize)
        assertEquals(HomeLayoutMode.STACK, defaults.homeLayoutMode)
        assertEquals(4, defaults.gridColumns)
        assertTrue(defaults.showHomeIcons)
        assertTrue(defaults.showHomeLabels)
        assertTrue(defaults.showClock)
        assertTrue(defaults.showDate)
        assertTrue(defaults.showWeather)
        assertTrue(defaults.weatherValueOnly)
        assertEquals(TemperatureUnit.CELSIUS, defaults.temperatureUnit)
        assertNull(defaults.weatherLocation)
        assertEquals(WallpaperMode.THEME_DEFAULT, defaults.wallpaperMode)
        assertTrue(defaults.favoritePackages.isEmpty())
    }

    @Test
    fun enumStorageParsing_fallsBackSafely() {
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorage(null))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorage("light"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorage("system"))

        assertEquals(DuotonePalette.SLATE_ICE, DuotonePalette.fromStorage("unknown"))
        assertEquals(DuotonePalette.INK_AMBER, DuotonePalette.fromStorage("ink_amber"))
        assertEquals(DuotonePalette.PINE_SAGE, DuotonePalette.fromStorage("pine_sage"))
        assertEquals(DuotonePalette.DUSK_ROSE, DuotonePalette.fromStorage("dusk_rose"))
        assertEquals(DuotonePalette.CYBER_NEON, DuotonePalette.fromStorage("cyber_neon"))
        assertEquals(DuotonePalette.CUSTOM, DuotonePalette.fromStorage("custom"))

        assertEquals(ItemBackgroundColor.AUTO, ItemBackgroundColor.fromStorage(null))
        assertEquals(ItemBackgroundColor.ACCENT, ItemBackgroundColor.fromStorage("accent"))
        assertEquals(ItemBackgroundColor.SURFACE, ItemBackgroundColor.fromStorage("surface"))

        assertEquals(HomeLayoutMode.STACK, HomeLayoutMode.fromStorage(null))
        assertEquals(HomeLayoutMode.GRID, HomeLayoutMode.fromStorage("grid"))

        assertEquals(LauncherFont.SYSTEM, LauncherFont.fromStorage("unknown"))
        assertEquals(LauncherFont.CONDENSED, LauncherFont.fromStorage("condensed"))
        assertEquals(LauncherFont.SERIF, LauncherFont.fromStorage("serif"))
        assertEquals(LauncherFont.MONOSPACE, LauncherFont.fromStorage("mono"))

        assertEquals(IconFilterMode.DUOTONE, IconFilterMode.fromStorage(null))
        assertEquals(IconFilterMode.MONOCHROME, IconFilterMode.fromStorage("monochrome"))
        assertEquals(IconFilterMode.MUTED, IconFilterMode.fromStorage("muted"))
        assertEquals(IconFilterMode.ORIGINAL, IconFilterMode.fromStorage("original"))

        assertEquals(IconSizeOption.MEDIUM, IconSizeOption.fromStorage("invalid"))
        assertEquals(IconSizeOption.SMALL, IconSizeOption.fromStorage("small"))
        assertEquals(IconSizeOption.LARGE, IconSizeOption.fromStorage("large"))

        assertEquals(WallpaperMode.THEME_DEFAULT, WallpaperMode.fromStorage("bad"))
        assertEquals(WallpaperMode.SYSTEM_WALLPAPER, WallpaperMode.fromStorage("system_wallpaper"))
        assertEquals(WallpaperMode.CUSTOM_IMAGE, WallpaperMode.fromStorage("custom_image"))
    }

    @Test
    fun weatherFormattingAndConditionMapping_workCorrectly() {
        val clear = WeatherInfo(20.0, 0, "Tashkent", 0L)
        assertEquals(WeatherCondition.CLEAR, clear.condition)
        assertEquals("20°C", TemperatureUnit.CELSIUS.format(clear.temperatureCelsius))
        assertEquals("20°", TemperatureUnit.CELSIUS.format(clear.temperatureCelsius, valueOnly = true))
        assertEquals("68°F", TemperatureUnit.FAHRENHEIT.format(clear.temperatureCelsius))
        assertEquals("68°", TemperatureUnit.FAHRENHEIT.format(clear.temperatureCelsius, valueOnly = true))

        val rain = WeatherInfo(11.4, 63, "Tashkent", 0L)
        assertEquals(WeatherCondition.RAIN, rain.condition)
        assertEquals("11°", TemperatureUnit.CELSIUS.format(rain.temperatureCelsius, valueOnly = true))

        val storm = WeatherInfo(18.0, 95, "Tashkent", 0L)
        assertEquals(WeatherCondition.STORM, storm.condition)
    }
}
