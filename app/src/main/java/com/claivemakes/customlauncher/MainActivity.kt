package com.claivemakes.customlauncher

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.claivemakes.customlauncher.domain.model.ThemeMode
import com.claivemakes.customlauncher.domain.model.WallpaperMode
import com.claivemakes.customlauncher.ui.drawer.AppDrawerScreen
import com.claivemakes.customlauncher.ui.home.HomeScreen
import com.claivemakes.customlauncher.ui.settings.SettingsScreen
import com.claivemakes.customlauncher.ui.theme.CustomlauncherTheme
import com.claivemakes.customlauncher.ui.theme.shouldUseDarkTheme
import com.claivemakes.customlauncher.viewmodel.AppDrawerViewModel
import com.claivemakes.customlauncher.viewmodel.HomeViewModel
import com.claivemakes.customlauncher.viewmodel.LauncherViewModelFactory
import com.claivemakes.customlauncher.viewmodel.SettingsViewModel
import kotlinx.coroutines.flow.merge

private enum class LauncherDestination {
    HOME,
    DRAWER,
    SETTINGS
}

class MainActivity : ComponentActivity() {

    private var homeNavigationSignal by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        val factory = LauncherViewModelFactory(application)

        setContent {
            val homeViewModel: HomeViewModel = viewModel(factory = factory)
            val drawerViewModel: AppDrawerViewModel = viewModel(factory = factory)
            val settingsViewModel: SettingsViewModel = viewModel(factory = factory)

            MinimalLauncherRoot(
                homeSignal = homeNavigationSignal,
                homeViewModel = homeViewModel,
                drawerViewModel = drawerViewModel,
                settingsViewModel = settingsViewModel,
                onUpdateSystemBars = { useLightIcons ->
                    val style = if (useLightIcons) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                    enableEdgeToEdge(
                        statusBarStyle = style,
                        navigationBarStyle = style
                    )
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_MAIN) {
            homeNavigationSignal++
        }
    }
}

@Composable
private fun MinimalLauncherRoot(
    homeSignal: Int,
    homeViewModel: HomeViewModel,
    drawerViewModel: AppDrawerViewModel,
    settingsViewModel: SettingsViewModel,
    onUpdateSystemBars: (useLightIcons: Boolean) -> Unit
) {
    val context = LocalContext.current
    var destination by remember { mutableStateOf(LauncherDestination.HOME) }

    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val customWallpaper by homeViewModel.customWallpaper.collectAsStateWithLifecycle()
    val drawerState by drawerViewModel.uiState.collectAsStateWithLifecycle()
    val iconRevision by drawerViewModel.iconRevision.collectAsStateWithLifecycle()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    val themeMode: ThemeMode = settingsState.settings.themeMode
    val darkTheme = shouldUseDarkTheme(themeMode)

    val useLightSystemBarIcons = when {
        destination == LauncherDestination.HOME &&
            (homeState.wallpaperMode == WallpaperMode.SYSTEM_WALLPAPER ||
                (homeState.wallpaperMode == WallpaperMode.CUSTOM_IMAGE && customWallpaper != null)) -> true
        else -> darkTheme
    }

    LaunchedEffect(useLightSystemBarIcons) {
        onUpdateSystemBars(useLightSystemBarIcons)
    }

    LaunchedEffect(homeSignal) {
        if (homeSignal > 0) {
            destination = LauncherDestination.HOME
            drawerViewModel.clearSearch()
        }
    }

    LaunchedEffect(Unit) {
        merge(
            homeViewModel.messages,
            drawerViewModel.messages,
            settingsViewModel.messages
        ).collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler(enabled = destination == LauncherDestination.HOME) {
        // Consume back press on home screen so launcher remains active
    }
    BackHandler(enabled = destination != LauncherDestination.HOME) {
        if (destination == LauncherDestination.DRAWER) {
            drawerViewModel.clearSearch()
        }
        destination = LauncherDestination.HOME
    }

    CustomlauncherTheme(
        darkTheme = darkTheme,
        duotonePalette = settingsState.settings.duotonePalette,
        customDuotonePrimary = settingsState.settings.customDuotonePrimary,
        customDuotoneSecondary = settingsState.settings.customDuotoneSecondary,
        launcherFont = settingsState.settings.launcherFont,
        iconFilterMode = settingsState.settings.iconFilterMode,
        pixelateIcons = settingsState.settings.pixelateIcons,
        iconCornerPercent = settingsState.settings.iconCornerPercent,
        iconRevision = iconRevision
    ) {
        AnimatedContent(
            targetState = destination,
            transitionSpec = {
                fadeIn(animationSpec = tween(160)) togetherWith fadeOut(animationSpec = tween(140))
            },
            label = "launcher_destination"
        ) { target ->
            when (target) {
                LauncherDestination.HOME -> {
                    HomeScreen(
                        uiState = homeState,
                        customWallpaper = customWallpaper.bitmap,
                        hasCustomIcon = homeViewModel::hasCustomIcon,
                        getCachedIcon = homeViewModel::getCachedIcon,
                        loadIcon = homeViewModel::loadIcon,
                        onLaunchApp = homeViewModel::launchApp,
                        onRemoveFavorite = homeViewModel::removeFavorite,
                        onSetCustomAppIcon = homeViewModel::setCustomAppIcon,
                        onClearCustomAppIcon = homeViewModel::clearCustomAppIcon,
                        onOpenAppInfo = homeViewModel::openAppInfo,
                        onUninstallApp = homeViewModel::uninstallApp,
                        onRefreshWeatherIfStale = homeViewModel::refreshWeatherIfStale,
                        onForceRefreshWeather = homeViewModel::forceRefreshWeather,
                        onOpenDrawer = { destination = LauncherDestination.DRAWER },
                        onOpenSettings = { destination = LauncherDestination.SETTINGS }
                    )
                }

                LauncherDestination.DRAWER -> {
                    AppDrawerScreen(
                        uiState = drawerState,
                        hasCustomIcon = drawerViewModel::hasCustomIcon,
                        getCachedIcon = drawerViewModel::getCachedIcon,
                        loadIcon = drawerViewModel::loadIcon,
                        onSearchQueryChange = drawerViewModel::updateSearchQuery,
                        onClearSearch = drawerViewModel::clearSearch,
                        onLaunchApp = drawerViewModel::launchApp,
                        onToggleFavorite = drawerViewModel::toggleFavorite,
                        onSetCustomAppIcon = drawerViewModel::setCustomAppIcon,
                        onClearCustomAppIcon = drawerViewModel::clearCustomAppIcon,
                        onOpenAppInfo = drawerViewModel::openAppInfo,
                        onUninstallApp = drawerViewModel::uninstallApp,
                        onOpenSettings = { destination = LauncherDestination.SETTINGS },
                        onBack = {
                            drawerViewModel.clearSearch()
                            destination = LauncherDestination.HOME
                        }
                    )
                }

                LauncherDestination.SETTINGS -> {
                    SettingsScreen(
                        uiState = settingsState,
                        getCachedIcon = drawerViewModel::getCachedIcon,
                        loadIcon = drawerViewModel::loadIcon,
                        onRefreshDefaultLauncher = settingsViewModel::refreshDefaultLauncherStatus,
                        onThemeModeChange = settingsViewModel::setThemeMode,
                        onDuotonePaletteChange = settingsViewModel::setDuotonePalette,
                        onCustomDuotoneColorsChange = settingsViewModel::setCustomDuotoneColors,
                        onItemBackgroundColorChange = settingsViewModel::setItemBackgroundColor,
                        onItemBackgroundOpacityChange = settingsViewModel::setItemBackgroundOpacity,
                        onLauncherFontChange = settingsViewModel::setLauncherFont,
                        onIconFilterModeChange = settingsViewModel::setIconFilterMode,
                        onPixelateIconsChange = settingsViewModel::setPixelateIcons,
                        onIconCornerPercentChange = settingsViewModel::setIconCornerPercent,
                        onIconSizeChange = settingsViewModel::setIconSize,
                        onHomeLayoutModeChange = settingsViewModel::setHomeLayoutMode,
                        onGridColumnsChange = settingsViewModel::setGridColumns,
                        onShowHomeIconsChange = settingsViewModel::setShowHomeIcons,
                        onShowHomeLabelsChange = settingsViewModel::setShowHomeLabels,
                        onShowClockChange = settingsViewModel::setShowClock,
                        onShowDateChange = settingsViewModel::setShowDate,
                        onShowWeatherChange = settingsViewModel::setShowWeather,
                        onWeatherValueOnlyChange = settingsViewModel::setWeatherValueOnly,
                        onTemperatureUnitChange = settingsViewModel::setTemperatureUnit,
                        onCityQueryChange = settingsViewModel::updateCityQuery,
                        onClearCitySearch = settingsViewModel::clearCitySearch,
                        onSelectWeatherLocation = settingsViewModel::selectWeatherLocation,
                        onDetectCurrentLocation = settingsViewModel::detectCurrentLocation,
                        onClearWeatherLocation = settingsViewModel::clearWeatherLocation,
                        onWallpaperModeChange = settingsViewModel::setWallpaperMode,
                        onImportWallpaperUri = settingsViewModel::importCustomWallpaper,
                        onClearCustomWallpaper = settingsViewModel::clearCustomWallpaper,
                        onToggleFavorite = settingsViewModel::toggleFavorite,
                        onBack = { destination = LauncherDestination.HOME }
                    )
                }
            }
        }
    }
}
