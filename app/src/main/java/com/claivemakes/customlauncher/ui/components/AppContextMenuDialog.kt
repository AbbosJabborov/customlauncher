package com.claivemakes.customlauncher.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.claivemakes.customlauncher.R
import com.claivemakes.customlauncher.domain.model.AppInfo

@Composable
fun AppContextMenuDialog(
    app: AppInfo,
    isFavorite: Boolean,
    hasCustomIcon: Boolean,
    getCachedIcon: (String) -> ImageBitmap?,
    loadIcon: suspend (String) -> ImageBitmap?,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPickCustomIcon: () -> Unit,
    onResetCustomIcon: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    AppIconImage(
                        packageName = app.packageName,
                        contentDescription = null,
                        size = 36.dp,
                        getCachedIcon = getCachedIcon,
                        loadIcon = loadIcon
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = app.packageName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(4.dp))

                ContextActionRow(
                    iconRes = R.drawable.ic_apps,
                    label = "Open",
                    onClick = {
                        onDismiss()
                        onOpen()
                    }
                )

                ContextActionRow(
                    iconRes = if (isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline,
                    label = if (isFavorite) "Remove from favorites" else "Add to favorites",
                    onClick = {
                        onDismiss()
                        onToggleFavorite()
                    }
                )

                ContextActionRow(
                    iconRes = R.drawable.ic_image,
                    label = if (hasCustomIcon) "Change custom icon" else "Custom icon",
                    onClick = {
                        onDismiss()
                        onPickCustomIcon()
                    }
                )

                if (hasCustomIcon) {
                    ContextActionRow(
                        iconRes = R.drawable.ic_refresh,
                        label = "Reset custom icon",
                        onClick = {
                            onDismiss()
                            onResetCustomIcon()
                        }
                    )
                }

                ContextActionRow(
                    iconRes = R.drawable.ic_info,
                    label = "App info",
                    onClick = {
                        onDismiss()
                        onAppInfo()
                    }
                )

                if (!app.isSystemApp) {
                    ContextActionRow(
                        iconRes = R.drawable.ic_delete,
                        label = "Uninstall",
                        onClick = {
                            onDismiss()
                            onUninstall()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ContextActionRow(
    iconRes: Int,
    label: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
