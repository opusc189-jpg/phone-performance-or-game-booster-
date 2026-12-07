package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.PyronUiState
import com.example.ui.PyronViewModel
import com.example.ui.components.LauncherStatusBadge
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.PyronBorder
import com.example.ui.theme.PyronEmber
import com.example.ui.theme.PyronObsidian
import com.example.ui.theme.PyronSurface
import com.example.ui.theme.PyronSurfaceElevated
import com.example.ui.theme.PyronSurfaceHighest
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltCyan

@Composable
fun LauncherSettingsScreen(
    uiState: PyronUiState,
    viewModel: PyronViewModel,
    onPreviewLauncher: () -> Unit,
    onCustomizeLauncher: () -> Unit,
    modifier: Modifier = Modifier
) {
    val homeSelectionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemState()
    }

    val isLauncherOn = uiState.defaultHomeInfo.isPyronDefault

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
            // Section Title
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.launcher_settings_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.launcher_settings_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // 1. Launcher Status Card (ON / OFF)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("launcher_status_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = PyronSurface),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isLauncherOn) EmeraldActive.copy(alpha = 0.6f) else PyronBorder
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Home,
                                    contentDescription = null,
                                    tint = if (isLauncherOn) EmeraldActive else PyronEmber,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = stringResource(R.string.launcher_status_label),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                            }

                            LauncherStatusBadge(isActive = isLauncherOn)
                        }

                        Text(
                            text = if (isLauncherOn) {
                                stringResource(R.string.launcher_status_on_desc)
                            } else {
                                stringResource(R.string.launcher_status_off_desc)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Text(
                            text = "Current system Home app: ${uiState.defaultHomeInfo.currentDefaultLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }

            // 2 & 3. Manual Activate / Deactivate Controls
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = PyronSurfaceElevated),
                    border = BorderStroke(1.dp, PyronBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Default Home Control",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Choose manually whether to enable or disable PYRON Launcher as your Android Home screen.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        // Activate Launcher Button
                        Button(
                            onClick = { viewModel.requestActivateLauncher() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("activate_launcher_button"),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isLauncherOn) PyronEmber else PyronSurfaceHighest,
                                contentColor = TextPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RocketLaunch,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.btn_activate_launcher),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Deactivate Launcher Button
                        OutlinedButton(
                            onClick = { viewModel.requestDeactivateLauncher() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("deactivate_launcher_button"),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isLauncherOn) CrimsonContainer.copy(alpha = 0.45f) else PyronSurface,
                                contentColor = if (isLauncherOn) CrimsonAlert else TextPrimary
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isLauncherOn) CrimsonAlert.copy(alpha = 0.65f) else PyronBorder
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LayersClear,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.btn_deactivate_launcher),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (isLauncherOn) {
                            Text(
                                text = "How to switch back: tap Deactivate Launcher -> Open Home Settings -> choose your previous launcher (e.g., Pixel Launcher or Quickstep).",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // 4 & 5. Preview & Customize Launcher
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = PyronSurfaceElevated),
                    border = BorderStroke(1.dp, PyronBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Appearance & Preview",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Grid ${uiState.customization.gridSize.label} • ${uiState.customization.iconShape.label} icons • ${uiState.customization.wallpaperStyle.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = VoltCyan
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onPreviewLauncher,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("preview_launcher_button"),
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, VoltCyan.copy(alpha = 0.6f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    tint = VoltCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.btn_preview_launcher),
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                            }

                            Button(
                                onClick = onCustomizeLauncher,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("customize_launcher_button"),
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PyronSurfaceHighest,
                                    contentColor = TextPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = null,
                                    tint = PyronEmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.btn_customize_launcher),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Explicit User Control Transparency Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = PyronSurface),
                    border = BorderStroke(1.dp, PyronBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = EmeraldActive,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Always Under Your Control",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "PYRON BOOST never replaces your existing launcher automatically, never forces a Home screen prompt on startup, and keeps all boost tools working even while Launcher Status is OFF.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }

    // 6. Confirmation dialog before activation
    if (uiState.showActivateConfirmDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissActivateDialog() },
            containerColor = PyronSurfaceElevated,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.RocketLaunch,
                    contentDescription = null,
                    tint = PyronEmber
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.dialog_activate_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_activate_body),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissActivateDialog()
                        homeSelectionLauncher.launch(viewModel.getActivateLauncherIntent())
                    },
                    modifier = Modifier.testTag("confirm_activate_dialog_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PyronEmber,
                        contentColor = TextPrimary
                    )
                ) {
                    Text(stringResource(R.string.dialog_activate_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.dismissActivateDialog() },
                    modifier = Modifier.testTag("cancel_activate_dialog_button")
                ) {
                    Text(stringResource(R.string.dialog_cancel), color = TextSecondary)
                }
            }
        )
    }

    // 7. Confirmation dialog before deactivation
    if (uiState.showDeactivateConfirmDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDeactivateDialog() },
            containerColor = PyronSurfaceElevated,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.LayersClear,
                    contentDescription = null,
                    tint = CrimsonAlert
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.dialog_deactivate_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_deactivate_body),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissDeactivateDialog()
                        homeSelectionLauncher.launch(viewModel.getDefaultHomeSettingsIntent())
                    },
                    modifier = Modifier.testTag("confirm_deactivate_dialog_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAlert,
                        contentColor = TextPrimary
                    )
                ) {
                    Text(stringResource(R.string.dialog_deactivate_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.dismissDeactivateDialog() },
                    modifier = Modifier.testTag("cancel_deactivate_dialog_button")
                ) {
                    Text(stringResource(R.string.dialog_cancel), color = TextSecondary)
                }
            }
        )
    }
}
