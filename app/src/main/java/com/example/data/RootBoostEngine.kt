package com.example.data

import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.DataOutputStream
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

data class RootCommandResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String
)

data class RootBoostExecutionResult(
    val rootExecuted: Boolean,
    val logs: List<String>
)

/**
 * Handles real root (`su`) detection, CPU telemetry reading, and safe Android root commands
 * (e.g., `pm trim-caches`, `cmd power set-fixed-performance-mode-enabled`, `cmd game mode`,
 * and optional user-app `am force-stop`).
 * Gracefully reports UNAVAILABLE/DENIED on non-rooted devices without faking results.
 */
class RootBoostEngine(private val selfPackageName: String) {

    private val safePackageRegex = Regex("^[a-zA-Z0-9._]+$")

    private val protectedPackages = setOf(
        "android",
        "com.android.systemui",
        "com.android.settings",
        "com.google.android.gms",
        "com.google.android.gsf",
        "com.android.phone",
        "com.android.launcher3",
        "com.google.android.apps.nexuslauncher"
    )

    suspend fun checkRootAccess(): Pair<RootStatus, String> = withContext(Dispatchers.IO) {
        val result = runSuCommand("id")
        when {
            result == null -> RootStatus.UNAVAILABLE to "su binary not found on this device (Standard Mode)"
            result.exitCode == 0 && result.stdout.contains("uid=0") ->
                RootStatus.GRANTED to "Root verified: ${result.stdout.trim()}"
            result.exitCode != 0 && result.stderr.contains("not found", ignoreCase = true) ->
                RootStatus.UNAVAILABLE to "su binary not available (Standard Mode)"
            else ->
                RootStatus.DENIED to "Root access denied or rejected (${result.stderr.ifBlank { "exit ${result.exitCode}" }.trim()})"
        }
    }

    suspend fun readCpuTelemetry(useRoot: Boolean): CpuTelemetry = withContext(Dispatchers.IO) {
        val freqPath = "/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq"
        val govPath = "/sys/devices/system/cpu/cpu0/cpufreq/scaling_governor"

        var freqKhz: Int? = runCatching {
            File(freqPath).takeIf { it.canRead() }?.readText()?.trim()?.toIntOrNull()
        }.getOrNull()

        var governor: String? = runCatching {
            File(govPath).takeIf { it.canRead() }?.readText()?.trim()
        }.getOrNull()

        if (useRoot && (freqKhz == null || governor == null)) {
            if (freqKhz == null) {
                val r = runSuCommand("cat $freqPath 2>/dev/null")
                freqKhz = r?.stdout?.trim()?.toIntOrNull()
            }
            if (governor == null) {
                val r = runSuCommand("cat $govPath 2>/dev/null")
                governor = r?.stdout?.trim()?.takeIf { it.isNotBlank() }
            }
        }

        CpuTelemetry(
            curFreqMhz = freqKhz?.let { it / 1000 },
            governor = governor
        )
    }

    suspend fun executeRootBoost(
        profile: BoostProfile,
        settings: RootBoostSettings,
        targetPackage: String? = null,
        candidateUserPackages: List<String> = emptyList()
    ): RootBoostExecutionResult = withContext(Dispatchers.IO) {
        val logs = mutableListOf<String>()
        val (status, idMsg) = checkRootAccess()
        if (status != RootStatus.GRANTED) {
            logs.add(idMsg)
            return@withContext RootBoostExecutionResult(rootExecuted = false, logs = logs)
        }

        logs.add("Root uid=0 active (${profile.title})")

        // 1. System-wide cache trim via PackageManager shell
        if (settings.enableSystemCacheTrim) {
            val trimRes = runSuCommand("pm trim-caches 512M")
            if (trimRes?.exitCode == 0) {
                logs.add("pm trim-caches 512M -> OK")
            } else {
                logs.add("pm trim-caches -> skipped (${trimRes?.stderr?.trim().orEmpty()})")
            }
        }

        // 2. Android 11+ Fixed Performance Mode (power HAL hint)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && settings.enableFixedPerformanceMode) {
            val enablePerf = profile == BoostProfile.TURBO_GAMING
            val cmd = "cmd power set-fixed-performance-mode-enabled $enablePerf"
            val perfRes = runSuCommand(cmd)
            if (perfRes?.exitCode == 0) {
                logs.add("Fixed Performance Mode ($enablePerf) -> OK")
            } else {
                logs.add("Fixed Performance Mode -> unsupported on this HAL")
            }
        }

        // 3. Android 12+ Game Mode Performance hint for target app
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            settings.enableGameModePerformance &&
            targetPackage != null &&
            safePackageRegex.matches(targetPackage)
        ) {
            val gameMode = when (profile) {
                BoostProfile.TURBO_GAMING -> "performance"
                BoostProfile.ULTRA_BATTERY -> "battery"
                BoostProfile.BALANCED -> "standard"
            }
            val gameRes = runSuCommand("cmd game mode $gameMode $targetPackage")
            if (gameRes?.exitCode == 0) {
                logs.add("cmd game mode $gameMode $targetPackage -> OK")
            } else {
                logs.add("cmd game mode -> fallback standard")
            }
        }

        // 4. Optional stop of idle user apps (excludes system apps, Pyron Boost, and target app)
        if (settings.enableBackgroundAppStop && candidateUserPackages.isNotEmpty()) {
            val toStop = candidateUserPackages
                .asSequence()
                .filter { it != selfPackageName && it != targetPackage && it !in protectedPackages }
                .filter { safePackageRegex.matches(it) }
                .take(8)
                .toList()

            if (toStop.isNotEmpty()) {
                val batchCmd = toStop.joinToString("; ") { "am force-stop $it" }
                val stopRes = runSuCommand(batchCmd)
                if (stopRes?.exitCode == 0) {
                    logs.add("Stopped ${toStop.size} idle background user apps -> OK")
                } else {
                    logs.add("Background stop partial/skipped")
                }
            }
        }

        RootBoostExecutionResult(rootExecuted = true, logs = logs)
    }

    private fun runSuCommand(command: String): RootCommandResult? {
        return try {
            val process = ProcessBuilder("su").start()
            DataOutputStream(process.outputStream).use { os ->
                os.writeBytes("$command\n")
                os.writeBytes("exit\n")
                os.flush()
            }

            val completed = process.waitFor(3, TimeUnit.SECONDS)
            if (!completed) {
                process.destroyForcibly()
                return RootCommandResult(-1, "", "Command timed out")
            }

            val stdout = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
            val stderr = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText() }
            RootCommandResult(process.exitValue(), stdout, stderr)
        } catch (_: Exception) {
            null
        }
    }
}
