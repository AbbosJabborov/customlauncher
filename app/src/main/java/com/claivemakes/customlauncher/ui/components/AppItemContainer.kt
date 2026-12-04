package com.claivemakes.customlauncher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.claivemakes.customlauncher.domain.model.ItemBackgroundColor

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppItemContainer(
    itemBackgroundColor: ItemBackgroundColor,
    itemBackgroundOpacity: Int,
    cornerPercent: Int,
    adaptiveColor: Color?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val shape = remember(cornerPercent) {
        val safeCorner = cornerPercent.coerceAtLeast(14)
        RoundedCornerShape(percent = safeCorner)
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant

    val rawBaseColor = remember(itemBackgroundColor, adaptiveColor, primaryColor, surfaceVariantColor) {
        when (itemBackgroundColor) {
            ItemBackgroundColor.AUTO -> {
                adaptiveColor ?: lerp(surfaceVariantColor, primaryColor, 0.18f)
            }
            ItemBackgroundColor.ACCENT -> primaryColor
            ItemBackgroundColor.SURFACE -> surfaceVariantColor
            else -> itemBackgroundColor.fixedColor ?: surfaceVariantColor
        }
    }

    val baseAlpha = (itemBackgroundOpacity / 100f).coerceIn(0f, 1f)
    val effectiveAlpha = if (isPressed) {
        (baseAlpha + 0.32f).coerceIn(0.24f, 1f)
    } else {
        baseAlpha
    }

    val effectiveBgColor = if (isPressed) {
        lerp(rawBaseColor, primaryColor, 0.28f).copy(alpha = effectiveAlpha)
    } else {
        rawBaseColor.copy(alpha = effectiveAlpha)
    }

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "item_press_scale"
    )

    val outlineColor = if (baseAlpha > 0.05f) {
        primaryColor.copy(alpha = (baseAlpha * 0.25f).coerceAtMost(0.35f))
    } else {
        Color.Transparent
    }

    Box(
        modifier = modifier
            .scale(pressScale)
            .clip(shape)
            .background(effectiveBgColor, shape)
            .then(
                if (outlineColor != Color.Transparent) {
                    Modifier.border(1.dp, outlineColor, shape)
                } else {
                    Modifier
                }
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        content()
    }
}
