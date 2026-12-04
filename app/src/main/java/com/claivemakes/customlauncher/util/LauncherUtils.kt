package com.claivemakes.customlauncher.util

import android.app.WallpaperManager
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.core.graphics.createBitmap
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object LauncherUtils {

    private const val CUSTOM_ICONS_DIR = "custom_icons"

    fun isDefaultLauncher(context: Context): Boolean {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
            if (roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                return true
            }
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(
                homeIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun createRequestDefaultLauncherIntent(context: Context): Intent? {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager != null &&
            roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
            !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
        ) {
            return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
        }
        return null
    }

    fun openHomeSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_HOME_SETTINGS),
            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val resolved = intent.resolveActivity(context.packageManager)
            if (resolved != null) {
                return runCatching {
                    context.startActivity(intent)
                    true
                }.getOrDefault(false)
            }
        }
        return false
    }

    fun drawableToImageBitmap(drawable: Drawable, targetSizePx: Int): ImageBitmap {
        val size = targetSizePx.coerceIn(48, 192)
        val bitmap = createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, size, size)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }

    fun pixelateImageBitmap(source: ImageBitmap, gridSize: Int = 18): ImageBitmap {
        val safeGrid = gridSize.coerceIn(8, 36)
        val androidBitmap = source.asAndroidBitmap()
        if (androidBitmap.width <= safeGrid && androidBitmap.height <= safeGrid) {
            return source
        }
        return Bitmap.createScaledBitmap(androidBitmap, safeGrid, safeGrid, true).asImageBitmap()
    }

    fun computeAdaptiveItemBackground(bitmap: ImageBitmap): Color {
        val androidBitmap = bitmap.asAndroidBitmap()
        val width = androidBitmap.width
        val height = androidBitmap.height
        if (width <= 0 || height <= 0) return Color(0xFF1B2330)

        val stepX = max(1, width / 24)
        val stepY = max(1, height / 24)
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0L

        var y = 0
        while (y < height) {
            var x = 0
            while (x < width) {
                val pixel = androidBitmap.getPixel(x, y)
                rSum += (pixel shr 16) and 0xFF
                gSum += (pixel shr 8) and 0xFF
                bSum += pixel and 0xFF
                count++
                x += stepX
            }
            y += stepY
        }
        if (count == 0L) return Color(0xFF1B2330)

        val avgColor = Color(
            red = (rSum / count).toInt(),
            green = (gSum / count).toInt(),
            blue = (bSum / count).toInt()
        )
        return adaptToneForClickablePill(avgColor)
    }

    fun computeSystemWallpaperItemBackground(context: Context): Color? {
        return runCatching {
            val wm = WallpaperManager.getInstance(context)
            val colors = wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM) ?: return@runCatching null
            val primary = Color(colors.primaryColor.toArgb())
            adaptToneForClickablePill(primary)
        }.getOrNull()
    }

    private fun adaptToneForClickablePill(backdropTone: Color): Color {
        // Keep contrast clear against both dark and bright wallpapers while keeping light text legible
        return if (backdropTone.luminance() < 0.42f) {
            lerp(backdropTone, Color(0xFFD8E2F2), 0.30f)
        } else {
            lerp(backdropTone, Color(0xFF10151E), 0.72f)
        }
    }

    private fun customIconFile(context: Context, packageName: String): File {
        val dir = File(context.filesDir, CUSTOM_ICONS_DIR)
        val safeName = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(dir, "$safeName.png")
    }

    fun hasCustomAppIcon(context: Context, packageName: String): Boolean {
        return customIconFile(context, packageName).exists()
    }

    fun saveCustomAppIcon(
        context: Context,
        packageName: String,
        sourceUri: Uri,
        targetSizePx: Int = 144
    ): Boolean {
        return runCatching {
            val source = ImageDecoder.createSource(context.contentResolver, sourceUri)
            val decoded = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val width = info.size.width
                val height = info.size.height
                val largest = max(width, height)
                if (largest > targetSizePx && width > 0 && height > 0) {
                    val scale = targetSizePx.toFloat() / largest.toFloat()
                    decoder.setTargetSize(
                        (width * scale).roundToInt().coerceAtLeast(1),
                        (height * scale).roundToInt().coerceAtLeast(1)
                    )
                }
            }
            val square = createBitmap(targetSizePx, targetSizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(square)
            val scale = max(
                targetSizePx.toFloat() / decoded.width.coerceAtLeast(1),
                targetSizePx.toFloat() / decoded.height.coerceAtLeast(1)
            )
            val drawW = (decoded.width * scale).roundToInt()
            val drawH = (decoded.height * scale).roundToInt()
            val left = (targetSizePx - drawW) / 2
            val top = (targetSizePx - drawH) / 2
            val scaled = Bitmap.createScaledBitmap(decoded, drawW, drawH, true)
            canvas.drawBitmap(scaled, left.toFloat(), top.toFloat(), null)
            if (scaled !== decoded) scaled.recycle()
            decoded.recycle()

            val file = customIconFile(context, packageName)
            file.parentFile?.mkdirs()
            FileOutputStream(file).use { out ->
                square.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            square.recycle()
            true
        }.getOrDefault(false)
    }

    fun loadCustomAppIcon(context: Context, packageName: String): ImageBitmap? {
        val file = customIconFile(context, packageName)
        if (!file.exists()) return null
        return runCatching {
            val source = ImageDecoder.createSource(file)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }.asImageBitmap()
        }.getOrNull()
    }

    fun deleteCustomAppIcon(context: Context, packageName: String) {
        runCatching {
            val file = customIconFile(context, packageName)
            if (file.exists()) {
                file.delete()
            }
        }
    }

    fun saveDownsampledWallpaper(
        context: Context,
        sourceUri: Uri,
        maxDimensionPx: Int = 1440
    ): String? {
        return runCatching {
            val source = ImageDecoder.createSource(context.contentResolver, sourceUri)
            val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val width = info.size.width
                val height = info.size.height
                val largest = max(width, height)
                if (largest > maxDimensionPx && width > 0 && height > 0) {
                    val scale = maxDimensionPx.toFloat() / largest.toFloat()
                    val targetW = (width * scale).roundToInt().coerceAtLeast(1)
                    val targetH = (height * scale).roundToInt().coerceAtLeast(1)
                    decoder.setTargetSize(targetW, targetH)
                }
            }
            val file = File(context.filesDir, "custom_wallpaper.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            bitmap.recycle()
            file.absolutePath
        }.getOrNull()
    }

    fun loadWallpaperBitmap(path: String?): ImageBitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            val source = ImageDecoder.createSource(file)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }.asImageBitmap()
        }.getOrNull()
    }

    fun deleteCustomWallpaper(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        }
    }
}
