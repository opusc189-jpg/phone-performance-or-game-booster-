package com.example.data

import android.app.ActivityManager
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.provider.Settings
import android.view.Display
import android.view.WindowManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

class SystemTelemetryRepository(private val context: Context) {

    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

    fun getDeviceTelemetry(): DeviceTelemetry {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)

        val totalRamMb = memInfo.totalMem / (1024L * 1024L)
        val availRamMb = memInfo.availMem / (1024L * 1024L)
        val usedRamPercent = if (totalRamMb > 0L) {
            ((totalRamMb - availRamMb).toFloat() / totalRamMb.toFloat()).coerceIn(0f, 1f)
        } else 0f

        val statFs = StatFs(Environment.getDataDirectory().path)
        val totalBytes = statFs.totalBytes
        val availBytes = statFs.availableBytes
        val bytesPerGb = 1024f * 1024f * 1024f
        val totalStorageGb = totalBytes / bytesPerGb
        val freeStorageGb = availBytes / bytesPerGb
        val usedStoragePercent = if (totalBytes > 0L) {
            ((totalBytes - availBytes).toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
        } else 0f

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPercent = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempCelsius = tempTenths / 10f
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isPowerSave = powerManager?.isPowerSaveMode == true
        val displayInfo = getDisplayRefreshInfo()

        return DeviceTelemetry(
            totalRamMb = totalRamMb,
            availableRamMb = availRamMb,
            usedRamPercent = usedRamPercent,
            totalStorageGb = totalStorageGb,
            freeStorageGb = freeStorageGb,
            usedStoragePercent = usedStoragePercent,
            batteryPercent = batteryPercent,
            batteryTempCelsius = tempCelsius,
            isCharging = isCharging,
            isPowerSaveMode = isPowerSave,
            displayRefreshInfo = displayInfo
        )
    }

    @Suppress("DEPRECATION")
    fun getDisplayRefreshInfo(): DisplayRefreshInfo {
        val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching { context.display }.getOrNull()
                ?: (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay
        } else {
            (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay
        }

        if (display == null) {
            return DisplayRefreshInfo()
        }

        val currentHz = kotlin.math.round(display.refreshRate).toInt().coerceAtLeast(30)
        val supportedRates = runCatching {
            display.supportedModes
                .map { kotlin.math.round(it.refreshRate).toInt() }
                .filter { it >= 30 }
                .distinct()
                .sorted()
        }.getOrDefault(listOf(currentHz))

        val maxHz = supportedRates.maxOrNull() ?: currentHz
        return DisplayRefreshInfo(
            currentHz = currentHz,
            maxSupportedHz = maxOf(currentHz, maxHz),
            supportedRatesHz = if (supportedRates.isEmpty()) listOf(currentHz) else supportedRates
        )
    }

    /**
     * Checks whether PYRON Launcher is currently the system's active default Home app.
     * Defaults to false (OFF) unless the user manually selects PYRON Launcher in Android's
     * Home application selection flow.
     */
    fun getDefaultHomeInfo(): DefaultHomeInfo {
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val pm = context.packageManager
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.resolveActivity(homeIntent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }

        val resolvedPackage = resolveInfo?.activityInfo?.packageName
        val isPyronByPm = resolvedPackage == context.packageName

        val isPyronByRole = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            runCatching { roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true }.getOrDefault(false)
        } else {
            false
        }

        val isPyronDefault = isPyronByPm || isPyronByRole
        val label = when {
            isPyronDefault -> "PYRON Launcher"
            resolvedPackage == null || resolvedPackage == "android" -> "System Home (No default selected)"
            else -> runCatching { resolveInfo.loadLabel(pm).toString() }.getOrDefault(resolvedPackage)
        }

        return DefaultHomeInfo(
            isPyronDefault = isPyronDefault,
            currentDefaultPackage = resolvedPackage ?: "unknown",
            currentDefaultLabel = label
        )
    }

    /**
     * Creates an Intent for the Android-supported Home application selection flow.
     * Never changes the default launcher automatically; the user must confirm in Android UI.
     */
    fun createActivateLauncherIntent(): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return createDefaultHomeSettingsIntent()
    }

    /**
     * Opens Android's supported Default Home App settings so the user can manually switch back
     * to their previous launcher. Never silently modifies system defaults.
     */
    fun createDefaultHomeSettingsIntent(): Intent {
        val pm = context.packageManager
        val homeSettings = Intent(Settings.ACTION_HOME_SETTINGS)
        if (homeSettings.resolveActivity(pm) != null) {
            return homeSettings
        }
        val defaultApps = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
        if (defaultApps.resolveActivity(pm) != null) {
            return defaultApps
        }
        return Intent(Settings.ACTION_SETTINGS)
    }

    suspend fun loadInstalledLaunchableApps(pinnedPackages: Set<String>): List<InstalledAppInfo> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val activities = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(mainIntent, 0)
            }

            activities
                .asSequence()
                .filter { it.activityInfo.packageName != context.packageName }
                .distinctBy { it.activityInfo.packageName }
                .map { info ->
                    val pkg = info.activityInfo.packageName
                    val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
                    val iconBitmap = iconCache[pkg] ?: runCatching {
                        drawableToImageBitmap(info.loadIcon(pm)).also { iconCache[pkg] = it }
                    }.getOrNull()
                    InstalledAppInfo(
                        packageName = pkg,
                        label = label,
                        icon = iconBitmap,
                        isPinned = pkg in pinnedPackages
                    )
                }
                .sortedBy { it.label.lowercase() }
                .toList()
        }

    suspend fun trimAppCaches(): Long = withContext(Dispatchers.IO) {
        var freed = 0L
        freed += clearDirectoryContents(context.cacheDir)
        context.codeCacheDir?.let { freed += clearDirectoryContents(it) }
        System.gc()
        freed
    }

    fun launchApp(packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    fun openSystemBatterySettings(): Intent {
        val intent = Intent(Intent.ACTION_POWER_USAGE_SUMMARY)
        return if (intent.resolveActivity(context.packageManager) != null) {
            intent
        } else {
            Intent(Settings.ACTION_SETTINGS)
        }
    }

    fun openSystemDisplaySettings(): Intent {
        val intent = Intent(Settings.ACTION_DISPLAY_SETTINGS)
        return if (intent.resolveActivity(context.packageManager) != null) {
            intent
        } else {
            Intent(Settings.ACTION_SETTINGS)
        }
    }

    private fun clearDirectoryContents(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var freed = 0L
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) {
                freed += clearDirectoryContents(child)
                child.delete()
            } else {
                val len = child.length()
                if (child.delete()) {
                    freed += len
                }
            }
        }
        return freed
    }

    private fun drawableToImageBitmap(drawable: Drawable, sizePx: Int = 96): ImageBitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val scaled = Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
            return scaled.asImageBitmap()
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }
}
