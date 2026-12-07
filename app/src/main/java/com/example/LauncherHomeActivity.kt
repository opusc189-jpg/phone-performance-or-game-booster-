package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.PyronViewModel
import com.example.ui.components.BoostLaunchOverlay
import com.example.ui.screens.LauncherHomeView
import com.example.ui.theme.PyronBoostTheme

/**
 * Optional PYRON Launcher Home Activity.
 * This activity is NEVER forced or auto-activated on install or app launch.
 * It only handles HOME events if the user explicitly selects PYRON Launcher in Android Settings.
 */
class LauncherHomeActivity : ComponentActivity() {

    private val viewModel: PyronViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PyronBoostTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                Box(modifier = Modifier.fillMaxSize()) {
                    LauncherHomeView(
                        uiState = uiState,
                        isPreviewMode = false,
                        onExitPreview = {},
                        onOpenPyronBoostApp = {
                            val intent = Intent(this@LauncherHomeActivity, MainActivity::class.java).apply {
                                putExtra(MainActivity.EXTRA_OPEN_TAB, MainActivity.ROUTE_LAUNCHER_SETTINGS)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            startActivity(intent)
                        },
                        onRunQuickBoost = { viewModel.runBoost() },
                        onLaunchApp = { app -> viewModel.boostAndLaunchApp(app) }
                    )
                    BoostLaunchOverlay(
                        boostingApp = uiState.boostingApp,
                        progress = uiState.launchBoostProgress,
                        phase = uiState.launchBoostPhase,
                        onCancel = { viewModel.cancelAppLaunch() }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemState()
    }
}
