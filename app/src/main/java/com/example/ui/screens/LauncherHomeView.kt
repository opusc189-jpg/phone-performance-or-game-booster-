package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.IconShapeStyle
import com.example.data.InstalledAppInfo
import com.example.ui.PyronUiState
import com.example.ui.components.AppIconAvatar
import com.example.ui.components.LivelyPyronWallpaper
import com.example.ui.components.accentColorFor
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.PyronBorder
import com.example.ui.theme.PyronEmber
import com.example.ui.theme.PyronObsidian
import com.example.ui.theme.PyronSurface
import com.example.ui.theme.PyronSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltCyan
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun LauncherHomeView(
    uiState: PyronUiState,
    isPreviewMode: Boolean,
    onExitPreview: () -> Unit,
    onOpenPyronBoostApp: () -> Unit,
    onRunQuickBoost: () -> Unit,
    onLaunchApp: (InstalledAppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    if (isPreviewMode) {
        BackHandler { onExitPreview() }
    }

    val config = uiState.customization
    val accent = accentColorFor(config.accentPreset)

    var searchQuery by remember { mutableStateOf("") }

    val queryTrimmed = searchQuery.trim()
    val showPyronAppTile = queryTrimmed.isEmpty() ||
        "pyron boost".contains(queryTrimmed, ignoreCase = true) ||
        "launcher settings".contains(queryTrimmed, ignoreCase = true)

    val visibleApps = remember(uiState.installedApps, queryTrimmed) {
        if (queryTrimmed.isEmpty()) {
            uiState.installedApps
        } else {
            uiState.installedApps.filter { it.label.contains(queryTrimmed, ignoreCase = true) }
        }
    }

    val dockApps = remember(uiState.installedApps) {
        val pinned = uiState.installedApps.filter { it.isPinned }
        (if (pinned.isNotEmpty()) pinned else uiState.installedApps).take(4)
    }

    val iconShape = remember(config.iconShape) {
        when (config.iconShape) {
            IconShapeStyle.CIRCLE -> CircleShape
            IconShapeStyle.SQUIRCLE -> RoundedCornerShape(16.dp)
            IconShapeStyle.ANGULAR -> RoundedCornerShape(8.dp)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PyronObsidian)
    ) {
        // Lively Animated GPU Wallpaper
        LivelyPyronWallpaper(
            wallpaperStyle = config.wallpaperStyle,
            accentColor = accent
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Status Bar: Preview Exit OR Active Launcher Quick Switch-Back Bar
            if (isPreviewMode) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("launcher_preview_banner"),
                    shape = MaterialTheme.shapes.medium,
                    color = PyronSurfaceElevated.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, VoltCyan.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.preview_banner),
                            style = MaterialTheme.typography.labelSmall,
                            color = VoltCyan,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = onExitPreview,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PyronEmber,
                                contentColor = TextPrimary
                            ),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("exit_preview_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.exit_preview),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = PyronSurfaceElevated.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, EmeraldActive.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PYRON LAUNCHER ACTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldActive,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = onOpenPyronBoostApp,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PyronEmber,
                                contentColor = TextPrimary
                            ),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("active_launcher_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Settings / Deactivate",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            // Isolated Clock + Optional Glassmorphic Telemetry Pill (prevents grid recomposition)
            ClockAndTelemetryHeader(
                showTelemetryWidget = config.showTelemetryWidget,
                isBoosting = uiState.isBoosting,
                ramPercent = (uiState.telemetry.usedRamPercent * 100).roundToInt(),
                batteryPercent = uiState.telemetry.batteryPercent,
                accent = accent,
                onRunQuickBoost = onRunQuickBoost
            )

            // Frosted Glass Search Pill
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text("Search apps (incl. Pyron Boost)...", color = TextMuted)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = accent
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PyronSurface.copy(alpha = 0.72f),
                    unfocusedContainerColor = PyronSurface.copy(alpha = 0.56f),
                    focusedBorderColor = accent,
                    unfocusedBorderColor = PyronBorder.copy(alpha = 0.75f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Smooth App Grid with Spring Press Animation
            LazyVerticalGrid(
                columns = GridCells.Fixed(config.gridSize.columns),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (showPyronAppTile) {
                    item(key = "home_pyron_boost_app", contentType = "pyron_tile") {
                        SpringAppTile(
                            onClick = onOpenPyronBoostApp,
                            modifier = Modifier.testTag("launcher_grid_pyron_boost_app")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(iconShape)
                                    .background(PyronObsidian)
                                    .border(1.5.dp, accent, iconShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.pyron_icon_fg_1796652247221),
                                    contentDescription = stringResource(R.string.app_name),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(iconShape)
                                )
                            }
                            if (config.showAppLabels) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                items(
                    items = visibleApps,
                    key = { "home_${it.packageName}" },
                    contentType = { "app_tile" }
                ) { app ->
                    SpringAppTile(onClick = { onLaunchApp(app) }) {
                        AppIconAvatar(
                            app = app,
                            iconShape = config.iconShape,
                            accentColor = accent,
                            sizeDp = 52
                        )
                        if (config.showAppLabels) {
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Sleek Glass Floating Dock Bar
            if (config.showDockBar) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        PyronSurfaceElevated.copy(alpha = 0.80f),
                                        PyronSurface.copy(alpha = 0.85f),
                                        PyronSurfaceElevated.copy(alpha = 0.80f)
                                    )
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dockApps.forEach { app ->
                            SpringAppTile(onClick = { onLaunchApp(app) }) {
                                AppIconAvatar(
                                    app = app,
                                    iconShape = config.iconShape,
                                    accentColor = accent,
                                    sizeDp = 46
                                )
                            }
                        }

                        // Dedicated Pyron Boost / Launcher Settings shortcut inside the Dock
                        SpringAppTile(
                            onClick = onOpenPyronBoostApp,
                            modifier = Modifier.testTag("dock_pyron_settings_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accent.copy(alpha = 0.22f))
                                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = stringResource(R.string.open_pyron_boost),
                                    tint = accent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockAndTelemetryHeader(
    showTelemetryWidget: Boolean,
    isBoosting: Boolean,
    ramPercent: Int,
    batteryPercent: Int,
    accent: Color,
    onRunQuickBoost: () -> Unit
) {
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val timeStr = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateStr = remember(nowMillis) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMillis))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = timeStr,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 42.sp,
                    letterSpacing = (-1).sp
                ),
                color = TextPrimary
            )
            Text(
                text = dateStr.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }

        if (showTelemetryWidget) {
            Card(
                onClick = onRunQuickBoost,
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PyronSurfaceElevated.copy(alpha = 0.72f)
                ),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "Quick Boost",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = if (isBoosting) "BOOSTING..." else "RAM $ramPercent%",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "$batteryPercent% BAT • TAP BOOST",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpringAppTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tileScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(MaterialTheme.shapes.small)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = true),
                onClick = onClick
            )
            .padding(vertical = 4.dp)
    ) {
        content()
    }
}
