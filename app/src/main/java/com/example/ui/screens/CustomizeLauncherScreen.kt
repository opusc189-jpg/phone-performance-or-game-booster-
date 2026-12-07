package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccentPreset
import com.example.data.IconShapeStyle
import com.example.data.LauncherCustomizationConfig
import com.example.data.LauncherGridSize
import com.example.data.WallpaperStyle
import com.example.ui.PyronViewModel
import com.example.ui.components.accentColorFor
import com.example.ui.theme.PyronBorder
import com.example.ui.theme.PyronEmber
import com.example.ui.theme.PyronObsidian
import com.example.ui.theme.PyronSurface
import com.example.ui.theme.PyronSurfaceElevated
import com.example.ui.theme.PyronSurfaceHighest
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizeLauncherScreen(
    config: LauncherCustomizationConfig,
    viewModel: PyronViewModel,
    onBack: () -> Unit,
    onOpenPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val accent = accentColorFor(config.accentPreset)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = PyronObsidian,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.customize_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("customize_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PyronObsidian)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Live Mini Preview Card
                item {
                    val previewBg = when (config.wallpaperStyle) {
                        WallpaperStyle.PYRON_VOLCANIC -> Brush.linearGradient(
                            listOf(PyronObsidian, accent.copy(alpha = 0.25f), PyronSurface)
                        )
                        WallpaperStyle.EMBER_MESH -> Brush.verticalGradient(
                            listOf(PyronEmber.copy(alpha = 0.24f), PyronObsidian)
                        )
                        WallpaperStyle.VOLT_CARBON -> Brush.verticalGradient(
                            listOf(VoltCyan.copy(alpha = 0.2f), PyronObsidian)
                        )
                    }
                    val iconShape = when (config.iconShape) {
                        IconShapeStyle.CIRCLE -> CircleShape
                        IconShapeStyle.SQUIRCLE -> RoundedCornerShape(12.dp)
                        IconShapeStyle.ANGULAR -> RoundedCornerShape(4.dp)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(previewBg)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "12:45",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary
                                )
                                if (config.showTelemetryWidget) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(PyronSurfaceElevated)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Bolt,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "PYRON READY",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                repeat(config.gridSize.columns) { idx ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(iconShape)
                                                .background(PyronSurfaceElevated),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Apps,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        if (config.showAppLabels) {
                                            Text(
                                                text = "App ${idx + 1}",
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

                // Grid Size
                item {
                    CustomizationChoiceGroup(
                        title = "App Grid Density",
                        options = LauncherGridSize.entries.map { it to it.label },
                        selected = config.gridSize,
                        accent = accent,
                        onSelect = { viewModel.setGridSize(it) }
                    )
                }

                // Icon Shape
                item {
                    CustomizationChoiceGroup(
                        title = "Icon Style",
                        options = IconShapeStyle.entries.map { it to it.label },
                        selected = config.iconShape,
                        accent = accent,
                        onSelect = { viewModel.setIconShape(it) }
                    )
                }

                // Wallpaper Style
                item {
                    CustomizationChoiceGroup(
                        title = "Wallpaper Backdrop",
                        options = WallpaperStyle.entries.map { it to it.label },
                        selected = config.wallpaperStyle,
                        accent = accent,
                        onSelect = { viewModel.setWallpaperStyle(it) }
                    )
                }

                // Accent Theme
                item {
                    CustomizationChoiceGroup(
                        title = "Accent Glow",
                        options = AccentPreset.entries.map { it to it.label },
                        selected = config.accentPreset,
                        accent = accent,
                        onSelect = { viewModel.setAccentPreset(it) }
                    )
                }

                // Toggle Switches
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = PyronSurfaceElevated),
                        border = BorderStroke(1.dp, PyronBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CustomizationToggleRow(
                                title = "Booster Telemetry Pill",
                                subtitle = "Show live RAM & quick boost badge on Home",
                                checked = config.showTelemetryWidget,
                                accent = accent,
                                onCheckedChange = { viewModel.setShowTelemetryWidget(it) }
                            )
                            CustomizationToggleRow(
                                title = "Bottom Dock Bar",
                                subtitle = "Pin favorite apps & app drawer shortcut",
                                checked = config.showDockBar,
                                accent = accent,
                                onCheckedChange = { viewModel.setShowDockBar(it) }
                            )
                            CustomizationToggleRow(
                                title = "Show App Labels",
                                subtitle = "Display app titles below grid icons",
                                checked = config.showAppLabels,
                                accent = accent,
                                onCheckedChange = { viewModel.setShowAppLabels(it) }
                            )
                        }
                    }
                }

                // Launch Preview directly
                item {
                    Button(
                        onClick = onOpenPreview,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("customize_open_preview_button"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = PyronObsidian
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_preview_launcher),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun <T> CustomizationChoiceGroup(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    accent: androidx.compose.ui.graphics.Color,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (value, label) ->
                val isSelected = value == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(value) },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = PyronSurfaceElevated,
                        labelColor = TextSecondary,
                        selectedContainerColor = accent.copy(alpha = 0.2f),
                        selectedLabelColor = accent
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = PyronBorder,
                        selectedBorderColor = accent
                    )
                )
            }
        }
    }
}

@Composable
private fun CustomizationToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PyronObsidian,
                checkedTrackColor = accent,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = PyronSurfaceHighest
            )
        )
    }
}
