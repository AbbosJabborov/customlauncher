package com.claivemakes.customlauncher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.claivemakes.customlauncher.domain.model.DuotonePalette
import com.claivemakes.customlauncher.domain.model.IconFilterMode
import com.claivemakes.customlauncher.domain.model.LauncherFont
import com.claivemakes.customlauncher.domain.model.LauncherSettings
import com.claivemakes.customlauncher.domain.model.ThemeMode

@Immutable
data class IconVisualStyle(
    val filterMode: IconFilterMode = IconFilterMode.DUOTONE,
    val pixelateIcons: Boolean = false,
    val cornerPercent: Int = LauncherSettings.DEFAULT_CORNER_PERCENT,
    val duotoneShadow: Color = DuotonePalette.SLATE_ICE.darkIconShadow,
    val duotoneHighlight: Color = DuotonePalette.SLATE_ICE.darkIconHighlight,
    val iconRevision: Int = 0
)

val LocalIconVisualStyle = staticCompositionLocalOf { IconVisualStyle() }

private fun DuotonePalette.toColorScheme(
    darkTheme: Boolean,
    customPrimary: Color? = null,
    customSecondary: Color? = null
): ColorScheme {
    val baseScheme = if (darkTheme) {
        darkColorScheme(
            primary = darkPrimary,
            onPrimary = darkOnPrimary,
            secondary = darkPrimary,
            onSecondary = darkOnPrimary,
            background = darkBackground,
            onBackground = darkOnSurface,
            surface = darkSurface,
            onSurface = darkOnSurface,
            surfaceVariant = darkSurfaceVariant,
            onSurfaceVariant = darkOnSurfaceMuted,
            outline = darkOutline
        )
    } else {
        lightColorScheme(
            primary = lightPrimary,
            onPrimary = lightOnPrimary,
            secondary = lightPrimary,
            onSecondary = lightOnPrimary,
            background = lightBackground,
            onBackground = lightOnSurface,
            surface = lightSurface,
            onSurface = lightOnSurface,
            surfaceVariant = lightSurfaceVariant,
            onSurfaceVariant = lightOnSurfaceMuted,
            outline = lightOutline
        )
    }

    if (this == DuotonePalette.CUSTOM && customPrimary != null) {
        return baseScheme.copy(
            primary = customPrimary,
            secondary = customSecondary ?: customPrimary
        )
    }

    return baseScheme
}

@Composable
fun shouldUseDarkTheme(themeMode: ThemeMode): Boolean {
    return when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
}

@Composable
fun CustomlauncherTheme(
    darkTheme: Boolean = true,
    duotonePalette: DuotonePalette = DuotonePalette.SLATE_ICE,
    customDuotonePrimary: Long = 0xFF7C4DFFL,
    customDuotoneSecondary: Long = 0xFF00E5FFL,
    launcherFont: LauncherFont = LauncherFont.SYSTEM,
    iconFilterMode: IconFilterMode = IconFilterMode.DUOTONE,
    pixelateIcons: Boolean = false,
    iconCornerPercent: Int = LauncherSettings.DEFAULT_CORNER_PERCENT,
    iconRevision: Int = 0,
    content: @Composable () -> Unit
) {
    val customPrimaryColor = remember(customDuotonePrimary) { Color(customDuotonePrimary) }
    val customSecondaryColor = remember(customDuotoneSecondary) { Color(customDuotoneSecondary) }

    val colorScheme = remember(duotonePalette, darkTheme, customPrimaryColor, customSecondaryColor) {
        duotonePalette.toColorScheme(darkTheme, customPrimaryColor, customSecondaryColor)
    }
    val typography = remember(launcherFont) {
        buildTypography(launcherFont.toFontFamily())
    }
    val iconStyle = remember(
        iconFilterMode,
        pixelateIcons,
        iconCornerPercent,
        duotonePalette,
        darkTheme,
        customPrimaryColor,
        customSecondaryColor,
        iconRevision
    ) {
        IconVisualStyle(
            filterMode = iconFilterMode,
            pixelateIcons = pixelateIcons,
            cornerPercent = iconCornerPercent,
            duotoneShadow = duotonePalette.iconShadow(darkTheme, customSecondaryColor),
            duotoneHighlight = duotonePalette.iconHighlight(darkTheme, customPrimaryColor),
            iconRevision = iconRevision
        )
    }

    CompositionLocalProvider(LocalIconVisualStyle provides iconStyle) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
