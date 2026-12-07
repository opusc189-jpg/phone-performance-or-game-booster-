package com.example.data

import androidx.compose.ui.graphics.ImageBitmap

enum class LauncherGridSize(val columns: Int, val rows: Int, val label: String) {
    COMPACT_4X5(4, 5, "4 × 5"),
    BALANCED_5X5(5, 5, "5 × 5"),
    DENSE_5X6(5, 6, "5 × 6")
}

enum class IconShapeStyle(val label: String, val cornerRadiusDp: Int) {
    SQUIRCLE("Squircle", 16),
    CIRCLE("Circle", 50),
    ANGULAR("Angular", 6)
}

enum class WallpaperStyle(val label: String) {
    PYRON_VOLCANIC("Obsidian Live"),
    EMBER_MESH("Ember Aurora"),
    VOLT_CARBON("Volt Pulse")
}

enum class AccentPreset(val label: String) {
    EMBER("Pyron Ember"),
    VOLT("Volt Cyan"),
    SOLAR("Solar Amber")
}

enum class BoostProfile(
    val title: String,
    val description: String,
    val badge: String
) {
    BALANCED(
        title = "Balanced",
        description = "Smart cache trim & thermal balance for daily apps",
        badge = "BAL"
    ),
    TURBO_GAMING(
        title = "Turbo Gaming",
        description = "Maximum performance mode & aggressive boost prep",
        badge = "MAX"
    ),
    ULTRA_BATTERY(
        title = "Ultra Battery",
        description = "Low-overhead telemetry & power-aware launch prep",
        badge = "ECO"
    )
}

enum class RootStatus(val label: String) {
    UNKNOWN("Not Checked"),
    CHECKING("Checking su..."),
    GRANTED("ROOTED (uid=0)"),
    DENIED("Root Denied"),
    UNAVAILABLE("No Root (Standard Mode)")
}

data class RootBoostSettings(
    val enableFixedPerformanceMode: Boolean = true,
    val enableGameModePerformance: Boolean = true,
    val enableSystemCacheTrim: Boolean = true,
    val enableBackgroundAppStop: Boolean = false
)

data class DisplayRefreshInfo(
    val currentHz: Int = 60,
    val maxSupportedHz: Int = 60,
    val supportedRatesHz: List<Int> = listOf(60)
)

data class CpuTelemetry(
    val curFreqMhz: Int? = null,
    val governor: String? = null
)

data class LauncherCustomizationConfig(
    val gridSize: LauncherGridSize = LauncherGridSize.COMPACT_4X5,
    val iconShape: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val wallpaperStyle: WallpaperStyle = WallpaperStyle.PYRON_VOLCANIC,
    val accentPreset: AccentPreset = AccentPreset.EMBER,
    val showTelemetryWidget: Boolean = true,
    val showDockBar: Boolean = true,
    val showAppLabels: Boolean = true
)

data class DeviceTelemetry(
    val totalRamMb: Long = 0L,
    val availableRamMb: Long = 0L,
    val usedRamPercent: Float = 0f,
    val totalStorageGb: Float = 0f,
    val freeStorageGb: Float = 0f,
    val usedStoragePercent: Float = 0f,
    val batteryPercent: Int = 0,
    val batteryTempCelsius: Float = 0f,
    val isCharging: Boolean = false,
    val isPowerSaveMode: Boolean = false,
    val displayRefreshInfo: DisplayRefreshInfo = DisplayRefreshInfo(),
    val cpuTelemetry: CpuTelemetry = CpuTelemetry()
)

data class DefaultHomeInfo(
    val isPyronDefault: Boolean = false,
    val currentDefaultPackage: String = "",
    val currentDefaultLabel: String = "System Default"
)

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
    val isPinned: Boolean = false
)

data class BoostResult(
    val freedBytes: Long,
    val memoryBeforePercent: Float,
    val memoryAfterPercent: Float,
    val profileUsed: BoostProfile,
    val rootUsed: Boolean,
    val logs: List<String>,
    val timestampMillis: Long
)
