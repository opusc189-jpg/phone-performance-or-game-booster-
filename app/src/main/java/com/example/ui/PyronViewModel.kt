package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccentPreset
import com.example.data.BoostProfile
import com.example.data.BoostResult
import com.example.data.DefaultHomeInfo
import com.example.data.DeviceTelemetry
import com.example.data.IconShapeStyle
import com.example.data.InstalledAppInfo
import com.example.data.LauncherCustomizationConfig
import com.example.data.LauncherGridSize
import com.example.data.PyronPreferencesRepository
import com.example.data.RootBoostEngine
import com.example.data.RootBoostSettings
import com.example.data.RootStatus
import com.example.data.SystemTelemetryRepository
import com.example.data.WallpaperStyle
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class PyronUiState(
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val defaultHomeInfo: DefaultHomeInfo = DefaultHomeInfo(isPyronDefault = false),
    val customization: LauncherCustomizationConfig = LauncherCustomizationConfig(),
    val boostProfile: BoostProfile = BoostProfile.BALANCED,
    val rootStatus: RootStatus = RootStatus.UNKNOWN,
    val rootStatusMessage: String = "Tap Check Root to request su access",
    val rootSettings: RootBoostSettings = RootBoostSettings(),
    val rootLogs: List<String> = emptyList(),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val appSearchQuery: String = "",
    val isAppsLoading: Boolean = true,
    val isBoosting: Boolean = false,
    val boostProgress: Float = 0f,
    val lastBoostResult: BoostResult? = null,
    val totalBoostCount: Int = 0,
    val boostingApp: InstalledAppInfo? = null,
    val launchBoostProgress: Float = 0f,
    val launchBoostPhase: String = "",
    val showActivateConfirmDialog: Boolean = false,
    val showDeactivateConfirmDialog: Boolean = false
)

class PyronViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PyronPreferencesRepository(application)
    private val telemetryRepo = SystemTelemetryRepository(application)
    private val rootEngine = RootBoostEngine(application.packageName)

    private val _uiState = MutableStateFlow(PyronUiState())
    val uiState: StateFlow<PyronUiState> = _uiState.asStateFlow()

    private var launchBoostJob: Job? = null

    init {
        detectSuBinaryPresence()
        refreshSystemState()
        observePreferences()
        startTelemetryTicker()
    }

    private fun detectSuBinaryPresence() {
        val suPaths = listOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/vendor/bin/su",
            "/su/bin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su"
        )
        val hasSuBinary = suPaths.any { runCatching { File(it).exists() }.getOrDefault(false) }
        _uiState.update {
            if (hasSuBinary) {
                it.copy(
                    rootStatus = RootStatus.UNKNOWN,
                    rootStatusMessage = "su binary found — tap Request Root to grant access"
                )
            } else {
                it.copy(
                    rootStatus = RootStatus.UNAVAILABLE,
                    rootStatusMessage = "No root (su) detected — Standard Safe Mode active"
                )
            }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            combine(
                prefsRepo.customizationFlow,
                prefsRepo.boostProfileFlow,
                prefsRepo.pinnedPackagesFlow,
                prefsRepo.boostStatsFlow,
                prefsRepo.rootSettingsFlow
            ) { customization, profile, pinned, stats, rootSettings ->
                Penta(customization, profile, pinned, stats, rootSettings)
            }.collectLatest { (customization, profile, pinned, stats, rootSettings) ->
                val currentApps = _uiState.value.installedApps
                if (currentApps.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            customization = customization,
                            boostProfile = profile,
                            totalBoostCount = stats.first,
                            rootSettings = rootSettings,
                            isAppsLoading = true
                        )
                    }
                    val loaded = telemetryRepo.loadInstalledLaunchableApps(pinned)
                    _uiState.update {
                        it.copy(
                            installedApps = loaded,
                            isAppsLoading = false
                        )
                    }
                } else {
                    val remapped = currentApps.map { app ->
                        app.copy(isPinned = app.packageName in pinned)
                    }
                    _uiState.update {
                        it.copy(
                            customization = customization,
                            boostProfile = profile,
                            totalBoostCount = stats.first,
                            rootSettings = rootSettings,
                            installedApps = remapped
                        )
                    }
                }
            }
        }
    }

    private fun startTelemetryTicker() {
        viewModelScope.launch {
            while (true) {
                val baseTelemetry = telemetryRepo.getDeviceTelemetry()
                val cpuTelemetry = rootEngine.readCpuTelemetry(
                    useRoot = _uiState.value.rootStatus == RootStatus.GRANTED
                )
                _uiState.update {
                    it.copy(telemetry = baseTelemetry.copy(cpuTelemetry = cpuTelemetry))
                }
                delay(2500L)
            }
        }
    }

    fun refreshSystemState() {
        val telemetry = telemetryRepo.getDeviceTelemetry()
        val homeInfo = telemetryRepo.getDefaultHomeInfo()
        _uiState.update {
            it.copy(
                telemetry = telemetry.copy(cpuTelemetry = it.telemetry.cpuTelemetry),
                defaultHomeInfo = homeInfo
            )
        }
    }

    fun checkAndRequestRoot() {
        if (_uiState.value.rootStatus == RootStatus.CHECKING) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    rootStatus = RootStatus.CHECKING,
                    rootStatusMessage = "Requesting root (su) verification..."
                )
            }
            val (status, message) = rootEngine.checkRootAccess()
            val cpu = rootEngine.readCpuTelemetry(useRoot = status == RootStatus.GRANTED)
            _uiState.update {
                it.copy(
                    rootStatus = status,
                    rootStatusMessage = message,
                    rootLogs = (listOf(message) + it.rootLogs).take(8),
                    telemetry = it.telemetry.copy(cpuTelemetry = cpu)
                )
            }
        }
    }

    fun updateRootSettings(transform: (RootBoostSettings) -> RootBoostSettings) {
        viewModelScope.launch {
            prefsRepo.updateRootSettings(transform)
        }
    }

    fun runBoost() {
        if (_uiState.value.isBoosting) return
        viewModelScope.launch {
            val beforeTelemetry = telemetryRepo.getDeviceTelemetry()
            val profile = _uiState.value.boostProfile
            val rootSettings = _uiState.value.rootSettings
            val isRootGranted = _uiState.value.rootStatus == RootStatus.GRANTED
            val candidatePackages = _uiState.value.installedApps
                .filter { !it.isPinned }
                .map { it.packageName }

            _uiState.update {
                it.copy(isBoosting = true, boostProgress = 0.08f)
            }

            val steps = listOf(0.24f, 0.48f, 0.72f, 0.90f)
            for (progress in steps) {
                delay(200L)
                _uiState.update { it.copy(boostProgress = progress) }
            }

            val freedBytes = telemetryRepo.trimAppCaches()
            val rootResult = if (isRootGranted) {
                rootEngine.executeRootBoost(
                    profile = profile,
                    settings = rootSettings,
                    targetPackage = null,
                    candidateUserPackages = candidatePackages
                )
            } else {
                null
            }

            delay(160L)
            val afterBase = telemetryRepo.getDeviceTelemetry()
            val cpu = rootEngine.readCpuTelemetry(useRoot = isRootGranted)
            val afterTelemetry = afterBase.copy(cpuTelemetry = cpu)
            val now = System.currentTimeMillis()
            prefsRepo.recordBoost(freedBytes, now)

            val combinedLogs = buildList {
                if (rootResult != null) {
                    addAll(rootResult.logs)
                } else {
                    add("Standard Mode: app cache trimmed (${freedBytes / 1024} KB)")
                }
            }

            _uiState.update {
                it.copy(
                    telemetry = afterTelemetry,
                    isBoosting = false,
                    boostProgress = 1f,
                    rootLogs = (combinedLogs + it.rootLogs).take(8),
                    lastBoostResult = BoostResult(
                        freedBytes = freedBytes,
                        memoryBeforePercent = beforeTelemetry.usedRamPercent,
                        memoryAfterPercent = afterTelemetry.usedRamPercent,
                        profileUsed = profile,
                        rootUsed = rootResult?.rootExecuted == true,
                        logs = combinedLogs,
                        timestampMillis = now
                    )
                )
            }
        }
    }

    fun selectBoostProfile(profile: BoostProfile) {
        viewModelScope.launch {
            prefsRepo.setBoostProfile(profile)
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(appSearchQuery = query) }
    }

    fun togglePinnedApp(packageName: String) {
        viewModelScope.launch {
            prefsRepo.togglePinnedPackage(packageName)
        }
    }

    /**
     * Runs a smooth 6-second pre-launch optimization sequence (5-10s window) with live
     * progress at the bottom and "THE ULTIMATE BOOSTER" banner at the top before launching.
     * Uses real RootBoostEngine commands when root uid=0 is granted.
     */
    fun boostAndLaunchApp(app: InstalledAppInfo) {
        launchBoostJob?.cancel()
        launchBoostJob = viewModelScope.launch {
            val isRootGranted = _uiState.value.rootStatus == RootStatus.GRANTED
            val profile = _uiState.value.boostProfile
            val rootSettings = _uiState.value.rootSettings
            val candidatePackages = _uiState.value.installedApps
                .filter { !it.isPinned && it.packageName != app.packageName }
                .map { it.packageName }

            _uiState.update {
                it.copy(
                    boostingApp = app,
                    launchBoostProgress = 0f,
                    launchBoostPhase = "Initializing Ultimate Booster..."
                )
            }

            val cacheTrimDeferred = async { telemetryRepo.trimAppCaches() }
            val rootExecDeferred = async {
                if (isRootGranted) {
                    rootEngine.executeRootBoost(
                        profile = profile,
                        settings = rootSettings,
                        targetPackage = app.packageName,
                        candidateUserPackages = candidatePackages
                    )
                } else {
                    null
                }
            }

            // 60 steps x 100ms = 6.0 seconds smooth loading sequence
            val totalSteps = 60
            for (step in 1..totalSteps) {
                delay(100L)
                val fraction = step / totalSteps.toFloat()
                val phase = when {
                    fraction < 0.25f -> if (isRootGranted) {
                        "Root: trimming system caches..."
                    } else {
                        "Clearing residual app caches..."
                    }
                    fraction < 0.55f -> if (isRootGranted) {
                        "Root: applying ${profile.title} performance hint..."
                    } else {
                        "Balancing RAM & thermal headroom..."
                    }
                    fraction < 0.85f -> if (isRootGranted) {
                        "Root: tuning Game Mode for ${app.label}..."
                    } else {
                        "Preparing ${profile.title} launch..."
                    }
                    else -> "Launching ${app.label}..."
                }
                _uiState.update {
                    it.copy(
                        launchBoostProgress = fraction,
                        launchBoostPhase = phase
                    )
                }
            }

            val freed = cacheTrimDeferred.await()
            val rootExec = rootExecDeferred.await()
            prefsRepo.recordBoost(freed, System.currentTimeMillis())

            _uiState.update {
                it.copy(
                    boostingApp = null,
                    launchBoostProgress = 0f,
                    launchBoostPhase = "",
                    rootLogs = if (rootExec != null) (rootExec.logs + it.rootLogs).take(8) else it.rootLogs
                )
            }
            telemetryRepo.launchApp(app.packageName)
        }
    }

    fun cancelAppLaunch() {
        launchBoostJob?.cancel()
        launchBoostJob = null
        _uiState.update {
            it.copy(
                boostingApp = null,
                launchBoostProgress = 0f,
                launchBoostPhase = ""
            )
        }
    }

    // Explicit user-controlled launcher activation & deactivation dialogs
    fun requestActivateLauncher() {
        _uiState.update { it.copy(showActivateConfirmDialog = true) }
    }

    fun dismissActivateDialog() {
        _uiState.update { it.copy(showActivateConfirmDialog = false) }
    }

    fun requestDeactivateLauncher() {
        _uiState.update { it.copy(showDeactivateConfirmDialog = true) }
    }

    fun dismissDeactivateDialog() {
        _uiState.update { it.copy(showDeactivateConfirmDialog = false) }
    }

    fun getActivateLauncherIntent(): Intent = telemetryRepo.createActivateLauncherIntent()

    fun getDefaultHomeSettingsIntent(): Intent = telemetryRepo.createDefaultHomeSettingsIntent()

    fun getBatterySettingsIntent(): Intent = telemetryRepo.openSystemBatterySettings()

    fun getDisplaySettingsIntent(): Intent = telemetryRepo.openSystemDisplaySettings()

    // Launcher Customization actions
    fun setGridSize(gridSize: LauncherGridSize) {
        viewModelScope.launch {
            prefsRepo.updateCustomization { it.copy(gridSize = gridSize) }
        }
    }

    fun setIconShape(iconShape: IconShapeStyle) {
        viewModelScope.launch {
            prefsRepo.updateCustomization { it.copy(iconShape = iconShape) }
        }
    }

    fun setWallpaperStyle(style: WallpaperStyle) {
        viewModelScope.launch {
            prefsRepo.updateCustomization { it.copy(wallpaperStyle = style) }
        }
    }

    fun setAccentPreset(preset: AccentPreset) {
        viewModelScope.launch {
            prefsRepo.updateCustomization { it.copy(accentPreset = preset) }
        }
    }

    fun setShowTelemetryWidget(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateCustomization { it.copy(showTelemetryWidget = show) }
        }
    }

    fun setShowDockBar(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateCustomization { it.copy(showDockBar = show) }
        }
    }

    fun setShowAppLabels(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateCustomization { it.copy(showAppLabels = show) }
        }
    }

    private data class Penta<A, B, C, D, E>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
        val fifth: E
    )
}
