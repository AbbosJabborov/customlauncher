package com.claivemakes.customlauncher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import com.claivemakes.customlauncher.domain.model.IconFilterMode
import com.claivemakes.customlauncher.ui.theme.LocalIconVisualStyle
import com.claivemakes.customlauncher.util.LauncherUtils

@Composable
fun AppIconImage(
    packageName: String,
    contentDescription: String?,
    size: Dp,
    getCachedIcon: (String) -> ImageBitmap?,
    loadIcon: suspend (String) -> ImageBitmap?,
    modifier: Modifier = Modifier
) {
    val visualStyle = LocalIconVisualStyle.current

    var iconBitmap by remember(packageName, visualStyle.iconRevision) {
        mutableStateOf(getCachedIcon(packageName))
    }

    LaunchedEffect(packageName, visualStyle.iconRevision) {
        if (iconBitmap == null) {
            iconBitmap = loadIcon(packageName)
        }
    }

    val colorFilter = remember(
        visualStyle.filterMode,
        visualStyle.duotoneShadow,
        visualStyle.duotoneHighlight
    ) {
        buildIconColorFilter(
            mode = visualStyle.filterMode,
            shadow = visualStyle.duotoneShadow,
            highlight = visualStyle.duotoneHighlight
        )
    }

    val shape = remember(visualStyle.cornerPercent) {
        if (visualStyle.cornerPercent <= 0) {
            RectangleShape
        } else {
            RoundedCornerShape(percent = visualStyle.cornerPercent)
        }
    }

    val currentBitmap = iconBitmap
    val displayBitmap = remember(currentBitmap, visualStyle.pixelateIcons) {
        if (currentBitmap == null || !visualStyle.pixelateIcons) {
            currentBitmap
        } else {
            LauncherUtils.pixelateImageBitmap(currentBitmap, gridSize = 18)
        }
    }

    if (displayBitmap != null) {
        Image(
            bitmap = displayBitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            colorFilter = colorFilter,
            filterQuality = if (visualStyle.pixelateIcons) FilterQuality.None else FilterQuality.Low,
            modifier = modifier
                .size(size)
                .clip(shape)
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
        )
    }
}

private fun buildIconColorFilter(
    mode: IconFilterMode,
    shadow: Color,
    highlight: Color
): ColorFilter? {
    return when (mode) {
        IconFilterMode.ORIGINAL -> null
        IconFilterMode.MONOCHROME -> {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
        }
        IconFilterMode.MUTED -> {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.32f) })
        }
        IconFilterMode.DUOTONE -> {
            val dr = shadow.red
            val dg = shadow.green
            val db = shadow.blue
            val rDiff = highlight.red - dr
            val gDiff = highlight.green - dg
            val bDiff = highlight.blue - db

            val matrix = ColorMatrix(
                floatArrayOf(
                    rDiff * 0.2126f, rDiff * 0.7152f, rDiff * 0.0722f, dr, 0f,
                    gDiff * 0.2126f, gDiff * 0.7152f, gDiff * 0.0722f, dg, 0f,
                    bDiff * 0.2126f, bDiff * 0.7152f, bDiff * 0.0722f, db, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            ColorFilter.colorMatrix(matrix)
        }
    }
}
