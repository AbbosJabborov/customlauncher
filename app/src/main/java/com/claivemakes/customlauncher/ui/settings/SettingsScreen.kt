package com.claivemakes.customlauncher.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.claivemakes.customlauncher.R
import com.claivemakes.customlauncher.domain.model.AppInfo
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
import com.claivemakes.customlauncher.domain.model.WeatherLocation
import com.claivemakes.customlauncher.ui.components.AppIconImage
import com.claivemakes.customlauncher.ui.theme.shouldUseDarkTheme
import com.claivemakes.customlauncher.util.LauncherUtils
import com.claivemakes.customlauncher.viewmodel.SettingsUiState
import kotlin.math.roundToInt

private enum class SettingsSubPage {
    MAIN,
    FAVORITES,
    WEATHER_LOCATION
}

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    getCachedIcon: (String) -> ImageBitmap?,
    loadIcon: suspend (String) -> ImageBitmap?,
    onRefreshDefaultLauncher: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDuotonePaletteChange: (DuotonePalette) -> Unit,
    onCustomDuotoneColorsChange: (Long, Long) -> Unit = { _, _ -> },
    onItemBackgroundColorChange: (ItemBackgroundColor) -> Unit = {},
    onItemBackgroundOpacityChange: (Int) -> Unit = {},
    onLauncherFontChange: (LauncherFont) -> Unit,
    onIconFilterModeChange: (IconFilterMode) -> Unit,
    onPixelateIconsChange: (Boolean) -> Unit,
    onIconCornerPercentChange: (Int) -> Unit,
    onIconSizeChange: (IconSizeOption) -> Unit,
    onHomeLayoutModeChange: (HomeLayoutMode) -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onShowHomeIconsChange: (Boolean) -> Unit,
    onShowHomeLabelsChange: (Boolean) -> Unit,
    onShowClockChange: (Boolean) -> Unit,
    onShowDateChange: (Boolean) -> Unit,
    onShowWeatherChange: (Boolean) -> Unit,
    onWeatherValueOnlyChange: (Boolean) -> Unit,
    onTemperatureUnitChange: (TemperatureUnit) -> Unit,
    onCityQueryChange: (String) -> Unit,
    onClearCitySearch: () -> Unit,
    onSelectWeatherLocation: (WeatherLocation) -> Unit,
    onDetectCurrentLocation: () -> Unit,
    onClearWeatherLocation: () -> Unit,
    onWallpaperModeChange: (WallpaperMode) -> Unit,
    onImportWallpaperUri: (Uri) -> Unit,
    onClearCustomWallpaper: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    var subPage by remember { mutableStateOf(SettingsSubPage.MAIN) }
    val isDark = shouldUseDarkTheme(uiState.settings.themeMode)

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onRefreshDefaultLauncher()
    }

    val defaultRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        onRefreshDefaultLauncher()
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportWallpaperUri(uri)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onDetectCurrentLocation()
        }
    }

    when (subPage) {
        SettingsSubPage.FAVORITES -> {
            BackHandler { subPage = SettingsSubPage.MAIN }
            FavoritesEditorScreen(
                allApps = uiState.allApps,
                favoritePackages = uiState.settings.favoritePackages.toSet(),
                getCachedIcon = getCachedIcon,
                loadIcon = loadIcon,
                onToggleFavorite = onToggleFavorite,
                onBack = { subPage = SettingsSubPage.MAIN },
                modifier = modifier
            )
            return
        }

        SettingsSubPage.WEATHER_LOCATION -> {
            BackHandler {
                onClearCitySearch()
                subPage = SettingsSubPage.MAIN
            }
            WeatherLocationPickerScreen(
                currentLocation = uiState.settings.weatherLocation,
                query = uiState.cityQuery,
                results = uiState.cityResults,
                isSearching = uiState.isSearchingCity,
                isDetecting = uiState.isDetectingLocation,
                onQueryChange = onCityQueryChange,
                onClearQuery = onClearCitySearch,
                onSelectLocation = { loc ->
                    onSelectWeatherLocation(loc)
                    subPage = SettingsSubPage.MAIN
                },
                onUseCurrentLocation = {
                    val hasPermission = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasPermission) {
                        onDetectCurrentLocation()
                    } else {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                onClearSavedLocation = {
                    onClearWeatherLocation()
                    subPage = SettingsSubPage.MAIN
                },
                onBack = {
                    onClearCitySearch()
                    subPage = SettingsSubPage.MAIN
                },
                modifier = modifier
            )
            return
        }

        SettingsSubPage.MAIN -> Unit
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    start = innerPadding.calculateLeftPadding(layoutDirection),
                    end = innerPadding.calculateRightPadding(layoutDirection)
                )
        ) {
            SettingsTopBar(
                title = "Settings",
                onBack = onBack
            )

            LazyColumn(
                contentPadding = PaddingValues(
                    top = 4.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp
                ),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                item(key = "section_launcher") {
                    SectionHeader("Default launcher")
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.isDefaultLauncher) {
                                    "MinimalLauncher is default"
                                } else {
                                    "Not set as default home app"
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (uiState.isDefaultLauncher) {
                                    "Home button opens MinimalLauncher."
                                } else {
                                    "Select MinimalLauncher in system Home settings."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!uiState.isDefaultLauncher) {
                            Spacer(modifier = Modifier.width(12.dp))
                            TextButton(
                                onClick = {
                                    val roleIntent =
                                        LauncherUtils.createRequestDefaultLauncherIntent(context)
                                    if (roleIntent != null) {
                                        runCatching { defaultRoleLauncher.launch(roleIntent) }
                                            .onFailure { LauncherUtils.openHomeSettings(context) }
                                    } else {
                                        LauncherUtils.openHomeSettings(context)
                                    }
                                }
                            ) {
                                Text("Set default")
                            }
                        }
                    }

                    SettingsActionRow(
                        title = "Open system home settings",
                        subtitle = "Switch default launcher on OriginOS / Android",
                        onClick = { LauncherUtils.openHomeSettings(context) }
                    )
                    SectionDivider()
                }

                item(key = "section_appearance") {
                    SectionHeader("Appearance & Duotone")
                    SettingsOptionSelector(
                        title = "Theme",
                        options = ThemeMode.entries,
                        selectedOption = uiState.settings.themeMode,
                        labelOf = { it.displayName },
                        onSelect = onThemeModeChange
                    )
                    DuotonePaletteSelector(
                        selectedPalette = uiState.settings.duotonePalette,
                        customPrimary = uiState.settings.customDuotonePrimary,
                        customSecondary = uiState.settings.customDuotoneSecondary,
                        isDarkTheme = isDark,
                        onSelect = onDuotonePaletteChange,
                        onSelectCustomColors = onCustomDuotoneColorsChange
                    )
                    SettingsOptionSelector(
                        title = "Font",
                        options = LauncherFont.entries,
                        selectedOption = uiState.settings.launcherFont,
                        labelOf = { it.displayName },
                        onSelect = onLauncherFontChange
                    )
                    SettingsOptionSelector(
                        title = "Icon filter",
                        options = IconFilterMode.entries,
                        selectedOption = uiState.settings.iconFilterMode,
                        labelOf = { it.displayName },
                        onSelect = onIconFilterModeChange
                    )
                    SettingsSwitchRow(
                        title = "Pixelated icons",
                        subtitle = "Applies crisp pixel grid to all icons",
                        checked = uiState.settings.pixelateIcons,
                        onCheckedChange = onPixelateIconsChange
                    )
                    IconCornerSliderRow(
                        percent = uiState.settings.iconCornerPercent,
                        onValueChange = onIconCornerPercentChange
                    )
                    SettingsOptionSelector(
                        title = "Icon size",
                        options = IconSizeOption.entries,
                        selectedOption = uiState.settings.iconSize,
                        labelOf = { it.displayName },
                        onSelect = onIconSizeChange
                    )
                    SectionHeader("Item Background Shape (Clickable)")
                    SettingsOptionSelector(
                        title = "Background shape color",
                        options = ItemBackgroundColor.entries,
                        selectedOption = uiState.settings.itemBackgroundColor,
                        labelOf = { it.displayName },
                        onSelect = onItemBackgroundColorChange
                    )
                    ItemBgOpacitySliderRow(
                        opacity = uiState.settings.itemBackgroundOpacity,
                        onValueChange = onItemBackgroundOpacityChange
                    )
                    SectionDivider()
                }

                item(key = "section_home") {
                    SectionHeader("Home screen")
                    SettingsOptionSelector(
                        title = "Favorites layout",
                        options = HomeLayoutMode.entries,
                        selectedOption = uiState.settings.homeLayoutMode,
                        labelOf = { it.displayName },
                        onSelect = onHomeLayoutModeChange
                    )
                    if (uiState.settings.homeLayoutMode == HomeLayoutMode.GRID) {
                        val columnOptions = remember {
                            (LauncherSettings.MIN_GRID_COLUMNS..LauncherSettings.MAX_GRID_COLUMNS).toList()
                        }
                        SettingsOptionSelector(
                            title = "Grid columns",
                            options = columnOptions,
                            selectedOption = uiState.settings.gridColumns,
                            labelOf = { "$it" },
                            onSelect = onGridColumnsChange
                        )
                    }
                    val canDisableIcons = uiState.settings.showHomeLabels
                    val canDisableLabels = uiState.settings.showHomeIcons
                    SettingsSwitchRow(
                        title = "Show app icons",
                        subtitle = if (canDisableIcons) {
                            "Display icons for favorite apps"
                        } else {
                            "Enable app names before hiding icons"
                        },
                        checked = uiState.settings.showHomeIcons,
                        enabled = !uiState.settings.showHomeIcons || canDisableIcons,
                        onCheckedChange = onShowHomeIconsChange
                    )
                    SettingsSwitchRow(
                        title = "Show app names",
                        subtitle = if (canDisableLabels) {
                            "Display text labels for favorite apps"
                        } else {
                            "Enable app icons before hiding text"
                        },
                        checked = uiState.settings.showHomeLabels,
                        enabled = !uiState.settings.showHomeLabels || canDisableLabels,
                        onCheckedChange = onShowHomeLabelsChange
                    )
                    SettingsSwitchRow(
                        title = "Digital clock",
                        subtitle = "Show time at the top of home screen",
                        checked = uiState.settings.showClock,
                        onCheckedChange = onShowClockChange
                    )
                    SettingsSwitchRow(
                        title = "Current date",
                        subtitle = "Show weekday and date",
                        checked = uiState.settings.showDate,
                        onCheckedChange = onShowDateChange
                    )
                    SettingsActionRow(
                        title = "Favorite apps",
                        subtitle = "${uiState.settings.favoritePackages.size} pinned to home screen",
                        onClick = { subPage = SettingsSubPage.FAVORITES }
                    )
                    SectionDivider()
                }

                item(key = "section_weather") {
                    SectionHeader("Weather")
                    SettingsSwitchRow(
                        title = "Show weather near clock",
                        subtitle = "Refreshes only when stale, no background polling",
                        checked = uiState.settings.showWeather,
                        onCheckedChange = onShowWeatherChange
                    )
                    SettingsSwitchRow(
                        title = "Temperature value only",
                        subtitle = "Hide city name, condition text, and C/F",
                        checked = uiState.settings.weatherValueOnly,
                        onCheckedChange = onWeatherValueOnlyChange
                    )
                    SettingsActionRow(
                        title = "Weather location",
                        subtitle = uiState.settings.weatherLocation?.let { loc ->
                            listOfNotNull(loc.name, loc.subtitle).joinToString(", ")
                        } ?: "Tap to choose a city or use location",
                        onClick = { subPage = SettingsSubPage.WEATHER_LOCATION }
                    )
                    SettingsOptionSelector(
                        title = "Temperature unit",
                        options = TemperatureUnit.entries,
                        selectedOption = uiState.settings.temperatureUnit,
                        labelOf = { it.displayName },
                        onSelect = onTemperatureUnitChange
                    )
                    SectionDivider()
                }

                item(key = "section_wallpaper") {
                    SectionHeader("Wallpaper")
                    SettingsOptionSelector(
                        title = "Home background",
                        options = WallpaperMode.entries,
                        selectedOption = uiState.settings.wallpaperMode,
                        labelOf = { it.displayName },
                        onSelect = { mode ->
                            if (mode == WallpaperMode.CUSTOM_IMAGE &&
                                uiState.settings.customWallpaperPath == null
                            ) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            } else {
                                onWallpaperModeChange(mode)
                            }
                        }
                    )
                    SettingsActionRow(
                        title = if (uiState.isSavingWallpaper) {
                            "Importing wallpaper..."
                        } else {
                            "Choose custom image"
                        },
                        subtitle = if (uiState.settings.customWallpaperPath != null) {
                            "Replace custom home wallpaper"
                        } else {
                            "Select an image from your device"
                        },
                        onClick = {
                            if (!uiState.isSavingWallpaper) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            }
                        }
                    )
                    if (uiState.settings.customWallpaperPath != null) {
                        SettingsActionRow(
                            title = "Remove custom image",
                            subtitle = "Delete saved wallpaper copy",
                            onClick = onClearCustomWallpaper
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IconCornerSliderRow(
    percent: Int,
    onValueChange: (Int) -> Unit
) {
    val label = when {
        percent <= 0 -> "Square (0%)"
        percent >= 50 -> "Circle (50%)"
        else -> "$percent%"
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Icon corner roundness",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            value = percent.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = LauncherSettings.MIN_CORNER_PERCENT.toFloat()..LauncherSettings.MAX_CORNER_PERCENT.toFloat(),
            steps = 9
        )
    }
}

@Composable
private fun DuotonePaletteSelector(
    selectedPalette: DuotonePalette,
    customPrimary: Long,
    customSecondary: Long,
    isDarkTheme: Boolean,
    onSelect: (DuotonePalette) -> Unit,
    onSelectCustomColors: (Long, Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Text(
            text = "Duotone palette",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(DuotonePalette.entries) { palette ->
                val isSelected = palette == selectedPalette
                val containerColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                }
                val borderColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(96.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(containerColor)
                        .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                        .clickable { onSelect(palette) }
                        .padding(vertical = 10.dp, horizontal = 4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(
                                    palette.previewBase(
                                        isDarkTheme,
                                        if (palette == DuotonePalette.CUSTOM) Color(customSecondary) else null
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(
                                    palette.previewAccent(
                                        isDarkTheme,
                                        if (palette == DuotonePalette.CUSTOM) Color(customPrimary) else null
                                    )
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = palette.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onBackground
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (selectedPalette == DuotonePalette.CUSTOM) {
            Spacer(modifier = Modifier.height(14.dp))
            CustomDuotoneColorSwatches(
                currentPrimary = customPrimary,
                currentSecondary = customSecondary,
                onSelectColors = onSelectCustomColors
            )
        }
    }
}

@Composable
private fun CustomDuotoneColorSwatches(
    currentPrimary: Long,
    currentSecondary: Long,
    onSelectColors: (Long, Long) -> Unit
) {
    val presets = remember {
        listOf(
            "Neon Violet" to (0xFF7C4DFFL to 0xFF00E5FFL),
            "Cyber Yellow" to (0xFFFFD600L to 0xFF00E676L),
            "Sunset Coral" to (0xFFFF6D00L to 0xFFFF1744L),
            "Electric Mint" to (0xFF1DE9B6L to 0xFF00B0FFL),
            "Deep Rose" to (0xFFFF4081L to 0xFF7C4DFFL),
            "Crimson Gold" to (0xFFFF1744L to 0xFFFFD600L),
            "Royal Indigo" to (0xFF3D5AFEL to 0xFF00E5FFL),
            "Lime Electric" to (0xFFAEEA00L to 0xFF00E676L),
            "Monochrome White" to (0xFFFFFFFFL to 0xFF90A4AEL)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(14.dp)
    ) {
        Text(
            text = "Custom Duotone Theme Colors",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(presets) { (name, colors) ->
                val (pri, sec) = colors
                val isSelected = currentPrimary == pri && currentSecondary == sec
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectColors(pri, sec) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color(sec))
                        )
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color(pri))
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ItemBgOpacitySliderRow(
    opacity: Int,
    onValueChange: (Int) -> Unit
) {
    val label = when {
        opacity <= 0 -> "0% (Invisible)"
        opacity >= 100 -> "100% (Solid)"
        else -> "$opacity%"
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Background shape opacity",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            value = opacity.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = LauncherSettings.MIN_ITEM_BG_OPACITY.toFloat()..LauncherSettings.MAX_ITEM_BG_OPACITY.toFloat(),
            steps = 19
        )
    }
}

@Composable
private fun WeatherLocationPickerScreen(
    currentLocation: WeatherLocation?,
    query: String,
    results: List<WeatherLocation>,
    isSearching: Boolean,
    isDetecting: Boolean,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onSelectLocation: (WeatherLocation) -> Unit,
    onUseCurrentLocation: () -> Unit,
    onClearSavedLocation: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    start = innerPadding.calculateLeftPadding(layoutDirection),
                    end = innerPadding.calculateRightPadding(layoutDirection)
                )
        ) {
            SettingsTopBar(
                title = "Weather location",
                onBack = onBack
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .height(46.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_search),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search city (e.g. Tashkent)",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = onClearQuery,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_close),
                                contentDescription = "Clear",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isDetecting, onClick = onUseCurrentLocation)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_location),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isDetecting) "Detecting location..." else "Use current location",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Uses coarse network location once",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (currentLocation != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Current: ${currentLocation.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onClearSavedLocation) {
                        Text("Clear")
                    }
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                modifier = Modifier.padding(top = 4.dp)
            )

            LazyColumn(
                contentPadding = PaddingValues(
                    top = 4.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp
                ),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (isSearching) {
                    item(key = "searching") {
                        Text(
                            text = "Searching...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                        )
                    }
                } else if (query.trim().length >= 2 && results.isEmpty()) {
                    item(key = "empty") {
                        Text(
                            text = "No matching cities found",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                        )
                    }
                } else {
                    items(
                        items = results,
                        key = { "${it.name}_${it.latitude}_${it.longitude}" }
                    ) { location ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectLocation(location) }
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = location.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (!location.subtitle.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = location.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoritesEditorScreen(
    allApps: List<AppInfo>,
    favoritePackages: Set<String>,
    getCachedIcon: (String) -> ImageBitmap?,
    loadIcon: suspend (String) -> ImageBitmap?,
    onToggleFavorite: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    start = innerPadding.calculateLeftPadding(layoutDirection),
                    end = innerPadding.calculateRightPadding(layoutDirection)
                )
        ) {
            SettingsTopBar(
                title = "Favorite apps (${favoritePackages.size})",
                onBack = onBack
            )

            LazyColumn(
                contentPadding = PaddingValues(
                    top = 4.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp
                ),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(
                    items = allApps,
                    key = { it.packageName },
                    contentType = { "favorite_picker" }
                ) { app ->
                    val isFav = app.packageName in favoritePackages
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleFavorite(app.packageName) }
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        AppIconImage(
                            packageName = app.packageName,
                            contentDescription = null,
                            size = 38.dp,
                            getCachedIcon = getCachedIcon,
                            loadIcon = loadIcon
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(
                            painter = painterResource(
                                id = if (isFav) R.drawable.ic_check else R.drawable.ic_add
                            ),
                            contentDescription = if (isFav) "Pinned" else "Pin",
                            tint = if (isFav) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTopBar(
    title: String,
    onBack: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_back),
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp)
    )
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.55f)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun <T> SettingsOptionSelector(
    title: String,
    options: List<T>,
    selectedOption: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                val containerColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                }
                val contentColor = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(containerColor)
                        .clickable { onSelect(option) }
                        .padding(vertical = 10.dp, horizontal = 6.dp)
                ) {
                    Text(
                        text = labelOf(option),
                        style = MaterialTheme.typography.labelMedium,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
