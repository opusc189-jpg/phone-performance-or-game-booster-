package com.example.ui.screens

import android.content.Intent
import android.text.format.Formatter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BoostProfile
import com.example.data.RootBoostSettings
import com.example.data.RootStatus
import com.example.ui.PyronUiState
import com.example.ui.components.LauncherStatusBadge
import com.example.ui.components.PyronReactorGauge
import com.example.ui.components.TelemetryMetricCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.PyronBorder
import com.example.ui.theme.PyronEmber
import com.example.ui.theme.PyronEmberContainer
import com.example.ui.theme.PyronObsidian
import com.example.ui.theme.PyronSurface
import com.example.ui.theme.PyronSurfaceElevated
import com.example.ui.theme.PyronSurfaceHighest
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SolarAmberContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltCyan
import java.util.Locale

@Composable
fun BoosterScreen(
    uiState: PyronUiState,
    onRunBoost: () -> Unit,
    onSelectProfile: (BoostProfile) -> Unit,
    onCheckRoot: () -> Unit,
    onUpdateRootSettings: ((RootBoostSettings) -> RootBoostSettings) -> Unit,
    onNavigateToLauncherSettings: () -> Unit,
    onOpenBatterySettings: () -> Intent,
    onOpenDisplaySettings: () -> Intent,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val telemetry = uiState.telemetry
    val isRootGranted = uiState.rootStatus == RootStatus.GRANTED

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PyronObsidian)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.booster_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.booster_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PyronSurfaceElevated,
                        border = BorderStroke(1.dp, PyronBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "${uiState.totalBoostCount}",
                                style = MaterialTheme.typography.titleLarge,
                                color = PyronEmber
                            )
                            Text(
                                text = "BOOSTS",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            // Hero Reactor Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = PyronSurface),
                    border = BorderStroke(1.dp, PyronBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        PyronEmberContainer.copy(alpha = 0.42f),
                                        PyronSurface
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            PyronReactorGauge(
                                ramUsedPercent = telemetry.usedRamPercent,
                                isBoosting = uiState.isBoosting,
                                boostProgress = uiState.boostProgress
                            )

                            Text(
                                text = "${telemetry.availableRamMb} MB free of ${telemetry.totalRamMb} MB RAM",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )

                            Button(
                                onClick = onRunBoost,
                                enabled = !uiState.isBoosting,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("boost_now_button"),
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PyronEmber,
                                    contentColor = TextPrimary,
                                    disabledContainerColor = PyronSurfaceHighest,
                                    disabledContentColor = VoltCyan
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (uiState.isBoosting) {
                                        stringResource(R.string.boosting)
                                    } else if (isRootGranted) {
                                        "ROOT BOOST NOW"
                                    } else {
                                        stringResource(R.string.boost_now)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            AnimatedVisibility(visible = uiState.lastBoostResult != null && !uiState.isBoosting) {
                                val result = uiState.lastBoostResult
                                if (result != null) {
                                    val freedLabel = if (result.freedBytes > 0L) {
                                        Formatter.formatShortFileSize(context, result.freedBytes) + " cache cleared"
                                    } else {
                                        "Cache clean • Memory tuned"
                                    }
                                    val modeSuffix = if (result.rootUsed) "Root Engine" else "Standard Mode"
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.small,
                                        color = EmeraldContainer,
                                        border = BorderStroke(1.dp, EmeraldActive.copy(alpha = 0.45f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = EmeraldActive,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = stringResource(R.string.boost_complete_title),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = EmeraldActive
                                                )
                                                Text(
                                                    text = "$freedLabel • ${result.profileUsed.title} ($modeSuffix)",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TextPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Boost Profile Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.boost_profiles),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BoostProfile.entries.forEach { profile ->
                            val selected = uiState.boostProfile == profile
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectProfile(profile) },
                                label = {
                                    Text(
                                        text = profile.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_chip_${profile.name.lowercase()}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = PyronSurfaceElevated,
                                    labelColor = TextSecondary,
                                    selectedContainerColor = PyronEmberContainer,
                                    selectedLabelColor = PyronEmber
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = PyronBorder,
                                    selectedBorderColor = PyronEmber
                                )
                            )
                        }
                    }
                    Text(
                        text = uiState.boostProfile.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }

            // Root Boost Engine & FPS Readiness Card
            item {
                val rootColor = when (uiState.rootStatus) {
                    RootStatus.GRANTED -> EmeraldActive
                    RootStatus.DENIED -> CrimsonAlert
                    RootStatus.CHECKING -> VoltCyan
                    else -> SolarAmber
                }
                val rootBg = when (uiState.rootStatus) {
                    RootStatus.GRANTED -> EmeraldContainer
                    RootStatus.DENIED -> CrimsonContainer
                    else -> PyronSurfaceHighest
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = PyronSurfaceElevated),
                    border = BorderStroke(
                        1.dp,
                        if (isRootGranted) EmeraldActive.copy(alpha = 0.55f) else PyronBorder
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = rootColor,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Root Boost Engine",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = rootBg,
                                border = BorderStroke(1.dp, rootColor.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = uiState.rootStatus.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = rootColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = uiState.rootStatusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Button(
                            onClick = onCheckRoot,
                            enabled = uiState.rootStatus != RootStatus.CHECKING,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("check_root_button"),
                            shape = MaterialTheme.shapes.small,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRootGranted) PyronSurfaceHighest else PyronEmber,
                                contentColor = TextPrimary
                            )
                        ) {
                            Text(
                                text = if (isRootGranted) "Re-Verify Root (su)" else "Check / Request Root (su)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        if (isRootGranted) {
                            HorizontalDivider(color = PyronBorder)
                            RootOptionSwitch(
                                title = "Fixed Performance Mode",
                                subtitle = "Enable Android Power HAL performance hint in Turbo Gaming",
                                checked = uiState.rootSettings.enableFixedPerformanceMode,
                                onCheckedChange = { checked ->
                                    onUpdateRootSettings { it.copy(enableFixedPerformanceMode = checked) }
                                }
                            )
                            RootOptionSwitch(
                                title = "Game Mode Performance",
                                subtitle = "Set cmd game mode performance when launching apps",
                                checked = uiState.rootSettings.enableGameModePerformance,
                                onCheckedChange = { checked ->
                                    onUpdateRootSettings { it.copy(enableGameModePerformance = checked) }
                                }
                            )
                            RootOptionSwitch(
                                title = "System Cache Trim",
                                subtitle = "Execute pm trim-caches via su during boost",
                                checked = uiState.rootSettings.enableSystemCacheTrim,
                                onCheckedChange = { checked ->
                                    onUpdateRootSettings { it.copy(enableSystemCacheTrim = checked) }
                                }
                            )
                            RootOptionSwitch(
                                title = "Stop Idle User Apps",
                                subtitle = "Force-stop unpinned non-system user apps on boost",
                                checked = uiState.rootSettings.enableBackgroundAppStop,
                                onCheckedChange = { checked ->
                                    onUpdateRootSettings { it.copy(enableBackgroundAppStop = checked) }
                                }
                            )
                        }

                        if (uiState.rootLogs.isNotEmpty()) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = PyronObsidian,
                                border = BorderStroke(1.dp, PyronBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Terminal,
                                            contentDescription = null,
                                            tint = VoltCyan,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Execution Log",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VoltCyan
                                        )
                                    }
                                    uiState.rootLogs.take(4).forEach { logLine ->
                                        Text(
                                            text = "• $logLine",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // FPS / Display Hz & CPU Telemetry Card
            item {
                val displayInfo = telemetry.displayRefreshInfo
                val cpuInfo = telemetry.cpuTelemetry
                val hasFpsCapWarning = telemetry.isPowerSaveMode ||
                    displayInfo.currentHz < displayInfo.maxSupportedHz

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = PyronSurfaceElevated),
                    border = BorderStroke(1.dp, PyronBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = null,
                                    tint = VoltCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Display Hz & CPU Telemetry",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "${displayInfo.currentHz} Hz",
                                style = MaterialTheme.typography.titleLarge,
                                color = VoltCyan
                            )
                        }

                        Text(
                            text = "Supported refresh rates: ${displayInfo.supportedRatesHz.joinToString(" / ") { "${it}Hz" }} • Max ${displayInfo.maxSupportedHz}Hz",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )

                        if (cpuInfo.curFreqMhz != null || cpuInfo.governor != null) {
                            Text(
                                text = "CPU0: ${cpuInfo.curFreqMhz ?: "--"} MHz • Governor: ${cpuInfo.governor ?: "protected"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldActive
                            )
                        }

                        if (hasFpsCapWarning) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = SolarAmberContainer,
                                border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = SolarAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (telemetry.isPowerSaveMode) {
                                            "Battery Saver is ON — this limits CPU & FPS. Disable it in Battery settings."
                                        } else {
                                            "Screen is at ${displayInfo.currentHz}Hz (supports ${displayInfo.maxSupportedHz}Hz). Adjust in Display settings."
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Telemetry Grid (RAM, Storage, Battery & Thermal)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TelemetryMetricCard(
                        title = stringResource(R.string.telemetry_ram),
                        primaryValue = "${telemetry.availableRamMb} MB",
                        secondaryValue = "Free / ${telemetry.totalRamMb} MB",
                        progress = telemetry.usedRamPercent,
                        icon = Icons.Rounded.Memory,
                        accentColor = PyronEmber,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryMetricCard(
                        title = stringResource(R.string.telemetry_storage),
                        primaryValue = String.format(Locale.US, "%.1f GB", telemetry.freeStorageGb),
                        secondaryValue = String.format(Locale.US, "Free / %.0f GB", telemetry.totalStorageGb),
                        progress = telemetry.usedStoragePercent,
                        icon = Icons.Rounded.Storage,
                        accentColor = VoltCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                val tempFormatted = String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius)
                val batteryStatus = buildString {
                    append(tempFormatted)
                    if (telemetry.isCharging) append(" • Charging")
                    if (telemetry.isPowerSaveMode) append(" • Saver ON")
                }
                TelemetryMetricCard(
                    title = stringResource(R.string.telemetry_battery),
                    primaryValue = "${telemetry.batteryPercent}%",
                    secondaryValue = batteryStatus,
                    progress = telemetry.batteryPercent / 100f,
                    icon = Icons.Rounded.BatteryChargingFull,
                    accentColor = SolarAmber,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // System Quick Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { context.startActivity(onOpenBatterySettings()) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_battery_settings_button"),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, PyronBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = null,
                            tint = SolarAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Battery", color = TextPrimary)
                    }
                    OutlinedButton(
                        onClick = { context.startActivity(onOpenDisplaySettings()) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_display_settings_button"),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, PyronBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DisplaySettings,
                            contentDescription = null,
                            tint = VoltCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Display", color = TextPrimary)
                    }
                }
            }

            // Optional Launcher Status strip (non-intrusive, always under user control)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onNavigateToLauncherSettings() }
                        .testTag("booster_launcher_status_card"),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = PyronSurfaceElevated),
                    border = BorderStroke(1.dp, PyronBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = PyronEmber,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = "PYRON Launcher (Optional)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (uiState.defaultHomeInfo.isPyronDefault) {
                                        "Active as default Home"
                                    } else {
                                        "Inactive — Tap for Launcher Settings"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LauncherStatusBadge(isActive = uiState.defaultHomeInfo.isPyronDefault)
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Go to Launcher Settings",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun RootOptionSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PyronObsidian,
                checkedTrackColor = EmeraldActive,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = PyronSurfaceHighest
            )
        )
    }
}
