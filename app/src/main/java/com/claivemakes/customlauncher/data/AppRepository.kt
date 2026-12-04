package com.claivemakes.customlauncher.data

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.core.content.ContextCompat
import com.claivemakes.customlauncher.domain.model.AppInfo
import com.claivemakes.customlauncher.util.LauncherUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Collator

class AppRepository(context: Context) {

    private val appContext = context.applicationContext
    private val packageManager: PackageManager = appContext.packageManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _appsFlow = MutableStateFlow<List<AppInfo>>(emptyList())
    val appsFlow: StateFlow<List<AppInfo>> = _appsFlow.asStateFlow()

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    private val _iconRevision = MutableStateFlow(0)
    val iconRevision: StateFlow<Int> = _iconRevision.asStateFlow()

    // Bounded in-memory icon cache tuned for 4 GB RAM / 720p entry-level devices
    private val iconCache = LruCache<String, ImageBitmap>(MAX_CACHED_ICONS)

    private val packageChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val packageName = intent?.data?.schemeSpecificPart
            if (!packageName.isNullOrBlank()) {
                iconCache.remove(packageName)
            }
            refreshApps()
        }
    }

    init {
        registerPackageReceiver()
        refreshApps()
    }

    private fun registerPackageReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(
            appContext,
            packageChangeReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    fun refreshApps() {
        scope.launch {
            val apps = queryLauncherApps()
            _appsFlow.value = apps
            _isLoaded.value = true
        }
    }

    private fun queryLauncherApps(): List<AppInfo> {
        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                mainIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(mainIntent, 0)
        }

        val selfPackage = appContext.packageName
        val collator = Collator.getInstance().apply {
            strength = Collator.PRIMARY
        }

        val uniqueByPackage = LinkedHashMap<String, AppInfo>(resolveInfos.size)
        for (info in resolveInfos) {
            val activityInfo = info.activityInfo ?: continue
            val pkg = activityInfo.packageName ?: continue
            if (pkg == selfPackage) continue

            // Avoid duplicate entries for packages with multiple launcher aliases
            val existing = uniqueByPackage[pkg]
            val preferredLaunchActivity = packageManager.getLaunchIntentForPackage(pkg)?.component?.className
            if (existing != null && activityInfo.name != preferredLaunchActivity) {
                continue
            }

            val label = runCatching { info.loadLabel(packageManager).toString().trim() }
                .getOrDefault("")
                .ifEmpty { pkg }

            val appFlags = activityInfo.applicationInfo?.flags ?: 0
            val isSystem = (appFlags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                (appFlags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0

            uniqueByPackage[pkg] = AppInfo(
                packageName = pkg,
                activityName = activityInfo.name,
                label = label,
                isSystemApp = isSystem
            )
        }

        return uniqueByPackage.values.sortedWith { a, b ->
            collator.compare(a.label, b.label)
        }
    }

    fun getCachedIcon(packageName: String): ImageBitmap? = iconCache.get(packageName)

    fun hasCustomIcon(packageName: String): Boolean =
        LauncherUtils.hasCustomAppIcon(appContext, packageName)

    suspend fun loadIcon(packageName: String, targetSizePx: Int = DEFAULT_ICON_PX): ImageBitmap? {
        iconCache.get(packageName)?.let { return it }
        return withContext(Dispatchers.IO) {
            iconCache.get(packageName)?.let { return@withContext it }
            val custom = LauncherUtils.loadCustomAppIcon(appContext, packageName)
            if (custom != null) {
                iconCache.put(packageName, custom)
                return@withContext custom
            }
            runCatching {
                val drawable = packageManager.getApplicationIcon(packageName)
                val bitmap = LauncherUtils.drawableToImageBitmap(drawable, targetSizePx)
                iconCache.put(packageName, bitmap)
                bitmap
            }.getOrNull()
        }
    }

    suspend fun setCustomIcon(packageName: String, uri: Uri): Boolean {
        val ok = withContext(Dispatchers.IO) {
            LauncherUtils.saveCustomAppIcon(appContext, packageName, uri, DEFAULT_ICON_PX)
        }
        if (ok) {
            iconCache.remove(packageName)
            _iconRevision.value++
        }
        return ok
    }

    suspend fun clearCustomIcon(packageName: String) {
        withContext(Dispatchers.IO) {
            LauncherUtils.deleteCustomAppIcon(appContext, packageName)
        }
        iconCache.remove(packageName)
        _iconRevision.value++
    }

    fun launchApp(app: AppInfo): Result<Unit> {
        return runCatching {
            val componentIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            try {
                appContext.startActivity(componentIntent)
            } catch (_: Exception) {
                val fallback = packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                } ?: throw IllegalStateException("App is unavailable")
                appContext.startActivity(fallback)
            }
        }.onFailure {
            // App may have been uninstalled or disabled; refresh list immediately
            iconCache.remove(app.packageName)
            refreshApps()
        }
    }

    fun openAppInfo(packageName: String): Boolean {
        return runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun uninstallApp(packageName: String): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    companion object {
        private const val MAX_CACHED_ICONS = 160
        private const val DEFAULT_ICON_PX = 144
    }
}
