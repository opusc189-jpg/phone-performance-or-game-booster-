package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccentPreset
import com.example.data.IconShapeStyle
import com.example.data.InstalledAppInfo
import com.example.data.WallpaperStyle
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.PyronBorder
import com.example.ui.theme.PyronEmber
import com.example.ui.theme.PyronObsidian
import com.example.ui.theme.PyronSurface
import com.example.ui.theme.PyronSurfaceElevated
import com.example.ui.theme.PyronSurfaceHighest
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun accentColorFor(preset: AccentPreset): Color = when (preset) {
    AccentPreset.EMBER -> PyronEmber
    AccentPreset.VOLT -> VoltCyan
    AccentPreset.SOLAR -> SolarAmber
}

@Composable
fun LivelyPyronWallpaper(
    wallpaperStyle: WallpaperStyle,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "livelyWallpaper")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auroraPhase"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbPulse"
    )

    val secondaryGlow = when (wallpaperStyle) {
        WallpaperStyle.PYRON_VOLCANIC -> VoltCyan
        WallpaperStyle.EMBER_MESH -> SolarAmber
        WallpaperStyle.VOLT_CARBON -> PyronEmber
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PyronObsidian)
    ) {
        if (wallpaperStyle == WallpaperStyle.PYRON_VOLCANIC) {
            Image(
                painter = painterResource(id = R.drawable.img_pyron_wallpaper_1796652247792),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.58f)
            )
        }

        // Lively GPU-accelerated animated aurora orbs, light streaks, and floating sparks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val orb1Center = Offset(
                x = w * (0.25f + 0.18f * cos(phase)),
                y = h * (0.24f + 0.10f * sin(phase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.34f),
                        accentColor.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = orb1Center,
                    radius = w * 0.62f * pulse
                ),
                center = orb1Center,
                radius = w * 0.62f * pulse
            )

            val orb2Center = Offset(
                x = w * (0.76f + 0.16f * sin(phase + 1.4f)),
                y = h * (0.72f + 0.12f * cos(phase + 0.8f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryGlow.copy(alpha = 0.28f),
                        secondaryGlow.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = orb2Center,
                    radius = w * 0.56f
                ),
                center = orb2Center,
                radius = w * 0.56f
            )

            // Floating ember/volt energy sparks
            val particleCount = 18
            for (i in 0 until particleCount) {
                val seed = i * 0.6180339f
                val px = ((seed * 1.7f + sin(phase * 0.5f + i) * 0.06f) % 1f).let {
                    if (it < 0f) it + 1f else it
                } * w
                val progressY = ((seed * 2.3f - phase / (2f * PI.toFloat()) + i * 0.08f) % 1f).let {
                    if (it < 0f) it + 1f else it
                }
                val py = progressY * h
                val alpha = (0.18f + 0.32f * sin(phase + i).let { (it + 1f) / 2f })
                val radius = (1.8f + (i % 3) * 1.1f).dp.toPx()
                drawCircle(
                    color = if (i % 3 == 0) secondaryGlow.copy(alpha = alpha) else accentColor.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(px, py)
                )
            }
        }
    }
}

@Composable
fun LauncherStatusBadge(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (isActive) EmeraldContainer else PyronSurfaceHighest
    val fg = if (isActive) EmeraldActive else TextSecondary
    val border = if (isActive) EmeraldActive.copy(alpha = 0.55f) else PyronBorder
    val label = if (isActive) "ON" else "OFF"

    Surface(
        modifier = modifier.testTag("launcher_status_badge"),
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg
            )
        }
    }
}

@Composable
fun PyronReactorGauge(
    ramUsedPercent: Float,
    isBoosting: Boolean,
    boostProgress: Float,
    modifier: Modifier = Modifier
) {
    val animatedRam by animateFloatAsState(
        targetValue = ramUsedPercent.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "ramSweep"
    )
    val animatedBoost by animateFloatAsState(
        targetValue = if (isBoosting) boostProgress else animatedRam,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "boostSweep"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier.size(188.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val inset = strokeWidth / 2f + 10.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isBoosting) VoltCyan else PyronEmber).copy(alpha = if (isBoosting) 0.24f else pulseAlpha * 0.16f),
                        Color.Transparent
                    )
                ),
                radius = size.minDimension / 2f
            )

            drawArc(
                color = PyronSurfaceHighest,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            val activeSweep = 260f * animatedBoost.coerceIn(0.03f, 1f)
            val sweepBrush = if (isBoosting) {
                Brush.sweepGradient(listOf(VoltCyan, PyronEmber, SolarAmber, VoltCyan))
            } else {
                Brush.sweepGradient(listOf(PyronEmber, SolarAmber, PyronEmber))
            }
            drawArc(
                brush = sweepBrush,
                startAngle = 140f,
                sweepAngle = activeSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            val innerInset = inset + 18.dp.toPx()
            drawArc(
                color = PyronBorder.copy(alpha = 0.7f),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(innerInset, innerInset),
                size = Size(size.width - innerInset * 2f, size.height - innerInset * 2f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (isBoosting) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Boosting",
                    tint = VoltCyan,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "${(boostProgress * 100).roundToInt()}%",
                    style = MaterialTheme.typography.displayLarge,
                    color = VoltCyan
                )
                Text(
                    text = "OPTIMIZING",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            } else {
                Text(
                    text = "${(ramUsedPercent * 100).roundToInt()}%",
                    style = MaterialTheme.typography.displayLarge,
                    color = TextPrimary
                )
                Text(
                    text = "RAM LOAD",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun TelemetryMetricCard(
    title: String,
    primaryValue: String,
    secondaryValue: String,
    progress: Float,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = PyronSurfaceElevated),
        border = BorderStroke(1.dp, PyronBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = primaryValue,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accentColor,
                trackColor = PyronSurfaceHighest
            )

            Text(
                text = secondaryValue,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AppIconAvatar(
    app: InstalledAppInfo,
    iconShape: IconShapeStyle,
    accentColor: Color,
    modifier: Modifier = Modifier,
    sizeDp: Int = 52
) {
    val shape = when (iconShape) {
        IconShapeStyle.CIRCLE -> CircleShape
        IconShapeStyle.SQUIRCLE -> RoundedCornerShape(16.dp)
        IconShapeStyle.ANGULAR -> RoundedCornerShape(8.dp)
    }

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(shape)
            .background(PyronSurfaceElevated.copy(alpha = 0.92f))
            .border(1.dp, accentColor.copy(alpha = 0.35f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
                    .clip(shape)
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = app.label,
                tint = accentColor,
                modifier = Modifier.size((sizeDp * 0.55f).dp)
            )
        }
    }
}

/**
 * Full-screen pre-launch overlay displayed for 6 seconds before opening any app:
 * - Top: "THE ULTIMATE BOOSTER" title + optimization status
 * - Center: Pulsing target app icon & name
 * - Bottom: Smooth animated loading bar with percentage
 */
@Composable
fun BoostLaunchOverlay(
    boostingApp: InstalledAppInfo?,
    progress: Float,
    phase: String,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = boostingApp != null,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(180)),
        modifier = modifier
    ) {
        BackHandler(enabled = boostingApp != null) {
            onCancel()
        }

        val animatedProgress by animateFloatAsState(
            targetValue = progress.coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 120, easing = LinearEasing),
            label = "launchProgress"
        )

        val infiniteTransition = rememberInfiniteTransition(label = "boosterRing")
        val ringScale by infiniteTransition.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ringScale"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PyronObsidian.copy(alpha = 0.97f),
                            PyronSurface.copy(alpha = 0.96f),
                            PyronObsidian.copy(alpha = 0.98f)
                        )
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .testTag("ultimate_booster_launch_overlay")
        ) {
            // TOP HEADER: "THE ULTIMATE BOOSTER"
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = PyronEmber.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, PyronEmber.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = SolarAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "PYRON ENGINE ACTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolarAmber,
                            letterSpacing = 1.4.sp
                        )
                    }
                }

                Text(
                    text = "THE ULTIMATE BOOSTER",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("ultimate_booster_title")
                )

                Text(
                    text = "Optimizing runtime headroom before launch",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            // CENTER: Pulsing App Core Preview
            if (boostingApp != null) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(136.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        PyronEmber.copy(alpha = 0.35f),
                                        VoltCyan.copy(alpha = 0.12f),
                                        Color.Transparent
                                    )
                                ),
                                radius = (size.minDimension / 2f) * ringScale
                            )
                            drawCircle(
                                color = PyronEmber.copy(alpha = 0.5f),
                                radius = size.minDimension / 2.25f,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                        AppIconAvatar(
                            app = boostingApp,
                            iconShape = IconShapeStyle.SQUIRCLE,
                            accentColor = PyronEmber,
                            sizeDp = 76
                        )
                    }

                    Text(
                        text = boostingApp.label,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = phase,
                        style = MaterialTheme.typography.labelMedium,
                        color = VoltCyan,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // BOTTOM: 6-Second Loading Bar & Percentage
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .testTag("launch_bottom_loader_card"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = PyronSurfaceElevated.copy(alpha = 0.92f)),
                border = BorderStroke(1.dp, PyronBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LOADING & BOOSTING...",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "${(animatedProgress * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = PyronEmber
                        )
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("launch_bottom_progress_bar"),
                        color = PyronEmber,
                        trackColor = PyronSurfaceHighest
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val secondsRemaining = ((1f - animatedProgress) * 6f).coerceAtLeast(0f)
                        Text(
                            text = "Opening in ${secondsRemaining.roundToInt()}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        TextButton(
                            onClick = onCancel,
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cancel launch",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.size(4.dp))
                            Text(
                                text = "Cancel",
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
