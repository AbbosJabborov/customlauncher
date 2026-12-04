package com.claivemakes.customlauncher.ui.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.claivemakes.customlauncher.R
import com.claivemakes.customlauncher.domain.model.AppInfo
import com.claivemakes.customlauncher.domain.model.HomeLayoutMode
import com.claivemakes.customlauncher.domain.model.ItemBackgroundColor
import com.claivemakes.customlauncher.domain.model.TemperatureUnit
import com.claivemakes.customlauncher.domain.model.WallpaperMode
import com.claivemakes.customlauncher.domain.model.WeatherCondition
import com.claivemakes.customlauncher.domain.model.WeatherInfo
import com.claivemakes.customlauncher.domain.model.WeatherLocation
import com.claivemakes.customlauncher.ui.components.AppContextMenuDialog
import com.claivemakes.customlauncher.ui.components.AppIconImage
import com.claivemakes.customlauncher.ui.components.AppItemContainer
import com.claivemakes.customlauncher.ui.theme.LocalIconVisualStyle
import com.claivemakes.customlauncher.util.LauncherUtils
import com.claivemakes.customlauncher.viewmodel.HomeUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    customWallpaper: ImageBitmap?,
    hasCustomIcon: (String) -> Boolean,
    getCachedIcon: (String) -> ImageBitmap?,
    loadIcon: suspend (String) -> ImageBitmap?,
    onLaunchApp: (AppInfo) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onSetCustomAppIcon: (String, Uri) -> Unit,
    onClearCustomAppIcon: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit,
    onRefreshWeatherIfStale: () -> Unit,
    onForceRefreshWeather: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var selectedApp by remember { mutableStateOf<AppInfo?>(null) }
    var pendingIconPackage by remember { mutableStateOf<String?>(null) }

    val customIconPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val targetPkg = pendingIconPackage
        pendingIconPackage = null
        if (uri != null && targetPkg != null) {
            onSetCustomAppIcon(targetPkg, uri)
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onRefreshWeatherIfStale()
    }

    LaunchedEffect(uiState.weatherLocation, uiState.showWeather) {
        if (uiState.showWeather && uiState.weatherLocation != null) {
            onRefreshWeatherIfStale()
        }
    }

    val hasWallpaperBackdrop = uiState.wallpaperMode == WallpaperMode.SYSTEM_WALLPAPER ||
        (uiState.wallpaperMode == WallpaperMode.CUSTOM_IMAGE && customWallpaper != null)

    val primaryTextColor = if (hasWallpaperBackdrop) {
        Color(0xFFF5F6F8)
    } else {
        MaterialTheme.colorScheme.onBackground
    }
    val secondaryTextColor = if (hasWallpaperBackdrop) {
        Color(0xFFD8DCE3)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val accentColor = if (hasWallpaperBackdrop) {
        Color(0xFFF5F6F8)
    } else {
        MaterialTheme.colorScheme.primary
    }
    val textShadow = remember(hasWallpaperBackdrop) {
        if (hasWallpaperBackdrop) {
            Shadow(
                color = Color.Black.copy(alpha = 0.55f),
                offset = Offset(0f, 1.5f),
                blurRadius = 4f
            )
        } else {
            null
        }
    }

    val backdropModifier = when (uiState.wallpaperMode) {
        WallpaperMode.THEME_DEFAULT -> Modifier.background(MaterialTheme.colorScheme.background)
        WallpaperMode.SYSTEM_WALLPAPER -> Modifier.background(Color.Black.copy(alpha = 0.34f))
        WallpaperMode.CUSTOM_IMAGE -> if (customWallpaper != null) {
            Modifier
        } else {
            Modifier.background(MaterialTheme.colorScheme.background)
        }
    }

    val adaptivePillColor = remember(uiState.wallpaperMode, customWallpaper, context) {
        when (uiState.wallpaperMode) {
            WallpaperMode.CUSTOM_IMAGE -> customWallpaper?.let { LauncherUtils.computeAdaptiveItemBackground(it) }
            WallpaperMode.SYSTEM_WALLPAPER -> LauncherUtils.computeSystemWallpaperItemBackground(context)
            WallpaperMode.THEME_DEFAULT -> null
        }
    }
    val iconCornerPercent = LocalIconVisualStyle.current.cornerPercent

    Box(
        modifier = modifier
            .fillMaxSize()
            .combinedClickable(
                interactionSource = null,
                indication = null,
                onClick = {},
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onOpenSettings()
                }
            )
    ) {
        if (uiState.wallpaperMode == WallpaperMode.CUSTOM_IMAGE && customWallpaper != null) {
            Image(
                bitmap = customWallpaper,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.36f))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(backdropModifier)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.showClock || uiState.showDate || uiState.showWeather) {
                ClockDateAndWeatherSection(
                    context = context,
                    showClock = uiState.showClock,
                    showDate = uiState.showDate,
                    showWeather = uiState.showWeather,
                    weatherValueOnly = uiState.weatherValueOnly,
                    weatherLocation = uiState.weatherLocation,
                    weather = uiState.weather,
                    temperatureUnit = uiState.temperatureUnit,
                    isRefreshingWeather = uiState.isRefreshingWeather,
                    primaryColor = primaryTextColor,
                    secondaryColor = secondaryTextColor,
                    accentColor = accentColor,
                    shadow = textShadow,
                    onWeatherClick = {
                        if (uiState.weatherLocation == null) {
                            onOpenSettings()
                        } else {
                            onForceRefreshWeather()
                        }
                    }
                )
                Spacer(modifier = Modifier.height(22.dp))
            } else {
                Spacer(modifier = Modifier.height(12.dp))
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (uiState.favoriteApps.isEmpty() && uiState.isAppsLoaded) {
                    EmptyFavoritesHint(
                        textColor = secondaryTextColor,
                        accentColor = accentColor,
                        onOpenDrawer = onOpenDrawer,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (uiState.homeLayoutMode == HomeLayoutMode.STACK) {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = uiState.favoriteApps,
                            key = { it.packageName },
                            contentType = { "favorite_stack_app" }
                        ) { app ->
                            FavoriteAppStackItem(
                                app = app,
                                iconSizeDp = uiState.iconSize.homeIconDp,
                                showIcon = uiState.showHomeIcons,
                                showLabel = uiState.showHomeLabels,
                                labelColor = primaryTextColor,
                                labelShadow = textShadow,
                                itemBackgroundColor = uiState.itemBackgroundColor,
                                itemBackgroundOpacity = uiState.itemBackgroundOpacity,
                                cornerPercent = iconCornerPercent,
                                adaptiveColor = adaptivePillColor,
                                getCachedIcon = getCachedIcon,
                                loadIcon = loadIcon,
                                onClick = { onLaunchApp(app) },
                                onLongClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selectedApp = app
                                }
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(uiState.gridColumns),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = uiState.favoriteApps,
                            key = { it.packageName },
                            contentType = { "favorite_grid_app" }
                        ) { app ->
                            FavoriteAppGridItem(
                                app = app,
                                iconSizeDp = uiState.iconSize.homeIconDp,
                                showIcon = uiState.showHomeIcons,
                                showLabel = uiState.showHomeLabels,
                                labelColor = primaryTextColor,
                                labelShadow = textShadow,
                                itemBackgroundColor = uiState.itemBackgroundColor,
                                itemBackgroundOpacity = uiState.itemBackgroundOpacity,
                                cornerPercent = iconCornerPercent,
                                adaptiveColor = adaptivePillColor,
                                getCachedIcon = getCachedIcon,
                                loadIcon = loadIcon,
                                onClick = { onLaunchApp(app) },
                                onLongClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selectedApp = app
                                }
                            )
                        }
                    }
                }
            }

            HomeBottomBar(
                contentColor = secondaryTextColor,
                onOpenDrawer = onOpenDrawer,
                onOpenSettings = onOpenSettings
            )
        }
    }

    val activeApp = selectedApp
    if (activeApp != null) {
        AppContextMenuDialog(
            app = activeApp,
            isFavorite = true,
            hasCustomIcon = hasCustomIcon(activeApp.packageName),
            getCachedIcon = getCachedIcon,
            loadIcon = loadIcon,
            onOpen = { onLaunchApp(activeApp) },
            onToggleFavorite = { onRemoveFavorite(activeApp.packageName) },
            onPickCustomIcon = {
                pendingIconPackage = activeApp.packageName
                customIconPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onResetCustomIcon = { onClearCustomAppIcon(activeApp.packageName) },
            onAppInfo = { onOpenAppInfo(activeApp.packageName) },
            onUninstall = { onUninstallApp(activeApp.packageName) },
            onDismiss = { selectedApp = null }
        )
    }
}

@Composable
private fun ClockDateAndWeatherSection(
    context: Context,
    showClock: Boolean,
    showDate: Boolean,
    showWeather: Boolean,
    weatherValueOnly: Boolean,
    weatherLocation: WeatherLocation?,
    weather: WeatherInfo?,
    temperatureUnit: TemperatureUnit,
    isRefreshingWeather: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    shadow: Shadow?,
    onWeatherClick: () -> Unit
) {
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        currentTimeMillis = System.currentTimeMillis()
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                currentTimeMillis = System.currentTimeMillis()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    val dateObj = remember(currentTimeMillis) { Date(currentTimeMillis) }
    val is24Hour = DateFormat.is24HourFormat(context)
    val timeText = remember(currentTimeMillis, is24Hour) {
        val pattern = if (is24Hour) "HH:mm" else "h:mm"
        SimpleDateFormat(pattern, Locale.getDefault()).format(dateObj)
    }
    val dateText = remember(currentTimeMillis) {
        val pattern = DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEEMMMMd")
        SimpleDateFormat(pattern, Locale.getDefault()).format(dateObj)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        if (showClock) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayLarge.copy(shadow = shadow),
                    color = primaryColor
                )

                if (showWeather) {
                    Spacer(modifier = Modifier.width(12.dp))
                    WeatherBadge(
                        weatherLocation = weatherLocation,
                        weather = weather,
                        weatherValueOnly = weatherValueOnly,
                        temperatureUnit = temperatureUnit,
                        isRefreshing = isRefreshingWeather,
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        accentColor = accentColor,
                        shadow = shadow,
                        alignEnd = true,
                        onClick = onWeatherClick
                    )
                }
            }
        }

        if (showDate || (!showClock && showWeather)) {
            if (showClock) {
                Spacer(modifier = Modifier.height(4.dp))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (showDate) {
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.bodyLarge.copy(shadow = shadow),
                        color = secondaryColor
                    )
                }
                if (!showClock && showWeather) {
                    WeatherBadge(
                        weatherLocation = weatherLocation,
                        weather = weather,
                        weatherValueOnly = weatherValueOnly,
                        temperatureUnit = temperatureUnit,
                        isRefreshing = isRefreshingWeather,
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        accentColor = accentColor,
                        shadow = shadow,
                        alignEnd = showDate,
                        onClick = onWeatherClick
                    )
                }
            }
        }
    }
}

@Composable
private fun WeatherBadge(
    weatherLocation: WeatherLocation?,
    weather: WeatherInfo?,
    weatherValueOnly: Boolean,
    temperatureUnit: TemperatureUnit,
    isRefreshing: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    shadow: Shadow?,
    alignEnd: Boolean,
    onClick: () -> Unit
) {
    val alignment = if (alignEnd) Alignment.End else Alignment.Start
    Column(
        horizontalAlignment = alignment,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .alpha(if (isRefreshing) 0.6f else 1f)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        when {
            weatherLocation == null -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_weather_partly_cloudy),
                        contentDescription = "Set weather",
                        tint = secondaryColor,
                        modifier = Modifier.size(18.dp)
                    )
                    if (!weatherValueOnly) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Set weather",
                            style = MaterialTheme.typography.bodyMedium.copy(shadow = shadow),
                            color = secondaryColor
                        )
                    }
                }
            }
            weather == null -> {
                Text(
                    text = if (weatherValueOnly) "--°" else if (isRefreshing) "..." else weatherLocation.name,
                    style = MaterialTheme.typography.titleMedium.copy(shadow = shadow),
                    color = secondaryColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            else -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = weatherIconRes(weather.condition)),
                        contentDescription = weather.conditionLabel,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = temperatureUnit.format(
                            tempCelsius = weather.temperatureCelsius,
                            valueOnly = weatherValueOnly
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(shadow = shadow),
                        color = primaryColor
                    )
                }
                if (!weatherValueOnly) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${weather.conditionLabel} · ${weather.locationName}",
                        style = MaterialTheme.typography.labelMedium.copy(shadow = shadow),
                        color = secondaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun weatherIconRes(condition: WeatherCondition): Int {
    return when (condition) {
        WeatherCondition.CLEAR -> R.drawable.ic_weather_clear
        WeatherCondition.PARTLY_CLOUDY -> R.drawable.ic_weather_partly_cloudy
        WeatherCondition.CLOUDY -> R.drawable.ic_weather_cloudy
        WeatherCondition.FOG -> R.drawable.ic_weather_fog
        WeatherCondition.RAIN -> R.drawable.ic_weather_rain
        WeatherCondition.SNOW -> R.drawable.ic_weather_snow
        WeatherCondition.STORM -> R.drawable.ic_weather_storm
    }
}

@Composable
private fun FavoriteAppStackItem(
    app: AppInfo,
    iconSizeDp: Dp,
    showIcon: Boolean,
    showLabel: Boolean,
    labelColor: Color,
    labelShadow: Shadow?,
    itemBackgroundColor: ItemBackgroundColor,
    itemBackgroundOpacity: Int,
    cornerPercent: Int,
    adaptiveColor: Color?,
    getCachedIcon: (String) -> ImageBitmap?,
    loadIcon: suspend (String) -> ImageBitmap?,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    AppItemContainer(
        itemBackgroundColor = itemBackgroundColor,
        itemBackgroundOpacity = itemBackgroundOpacity,
        cornerPercent = cornerPercent,
        adaptiveColor = adaptiveColor,
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            if (showIcon) {
                AppIconImage(
                    packageName = app.packageName,
                    contentDescription = if (showLabel) null else app.label,
                    size = iconSizeDp,
                    getCachedIcon = getCachedIcon,
                    loadIcon = loadIcon
                )
            }
            if (showIcon && showLabel) {
                Spacer(modifier = Modifier.width(16.dp))
            }
            if (showLabel) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium.copy(shadow = labelShadow),
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FavoriteAppGridItem(
    app: AppInfo,
    iconSizeDp: Dp,
    showIcon: Boolean,
    showLabel: Boolean,
    labelColor: Color,
    labelShadow: Shadow?,
    itemBackgroundColor: ItemBackgroundColor,
    itemBackgroundOpacity: Int,
    cornerPercent: Int,
    adaptiveColor: Color?,
    getCachedIcon: (String) -> ImageBitmap?,
    loadIcon: suspend (String) -> ImageBitmap?,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    AppItemContainer(
        itemBackgroundColor = itemBackgroundColor,
        itemBackgroundOpacity = itemBackgroundOpacity,
        cornerPercent = cornerPercent,
        adaptiveColor = adaptiveColor,
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 6.dp)
        ) {
            if (showIcon) {
                AppIconImage(
                    packageName = app.packageName,
                    contentDescription = if (showLabel) null else app.label,
                    size = iconSizeDp,
                    getCachedIcon = getCachedIcon,
                    loadIcon = loadIcon
                )
            }
            if (showIcon && showLabel) {
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (showLabel) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelMedium.copy(shadow = labelShadow),
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun EmptyFavoritesHint(
    textColor: Color,
    accentColor: Color,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(horizontal = 24.dp)
    ) {
        Text(
            text = "No favorite apps pinned",
            style = MaterialTheme.typography.bodyLarge,
            color = textColor,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Open all apps and long-press an app to pin it here.",
            style = MaterialTheme.typography.bodyMedium,
            color = textColor.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = onOpenDrawer) {
                Text(text = "All apps", color = accentColor)
            }
            TextButton(onClick = onOpenSettings) {
                Text(text = "Settings", color = accentColor)
            }
        }
    }
}

@Composable
private fun HomeBottomBar(
    contentColor: Color,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                var totalDragY = 0f
                var triggered = false
                detectVerticalDragGestures(
                    onDragStart = {
                        totalDragY = 0f
                        triggered = false
                    },
                    onVerticalDrag = { _, dragAmount ->
                        totalDragY += dragAmount
                        if (!triggered && totalDragY < -48f) {
                            triggered = true
                            onOpenDrawer()
                        }
                    }
                )
            }
            .padding(vertical = 6.dp)
    ) {
        IconButton(onClick = onOpenDrawer) {
            Icon(
                painter = painterResource(id = R.drawable.ic_apps),
                contentDescription = "All apps",
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
        }

        IconButton(onClick = onOpenSettings) {
            Icon(
                painter = painterResource(id = R.drawable.ic_settings),
                contentDescription = "Settings",
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
