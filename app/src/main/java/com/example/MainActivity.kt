package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.PyronViewModel
import com.example.ui.components.BoostLaunchOverlay
import com.example.ui.screens.AppsBoostScreen
import com.example.ui.screens.BoosterScreen
import com.example.ui.screens.CustomizeLauncherScreen
import com.example.ui.screens.LauncherHomeView
import com.example.ui.screens.LauncherSettingsScreen
import com.example.ui.theme.PyronBoostTheme
import com.example.ui.theme.PyronEmber
import com.example.ui.theme.PyronEmberContainer
import com.example.ui.theme.PyronObsidian
import com.example.ui.theme.PyronSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_OPEN_TAB = "extra_open_tab"
        const val ROUTE_BOOSTER = "booster"
        const val ROUTE_APPS = "apps"
        const val ROUTE_LAUNCHER_SETTINGS = "launcher_settings"
        const val ROUTE_LAUNCHER_PREVIEW = "launcher_preview"
        const val ROUTE_LAUNCHER_CUSTOMIZE = "launcher_customize"
    }

    private val viewModel: PyronViewModel by viewModels()
    private val pendingRouteFlow = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialRoute = intent?.getStringExtra(EXTRA_OPEN_TAB) ?: ROUTE_BOOSTER

        setContent {
            PyronBoostTheme {
                val pendingRoute by pendingRouteFlow.collectAsStateWithLifecycle()
                PyronMainApp(
                    viewModel = viewModel,
                    initialRoute = initialRoute,
                    pendingExternalRoute = pendingRoute,
                    onConsumeExternalRoute = { pendingRouteFlow.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(EXTRA_OPEN_TAB)?.let { route ->
            pendingRouteFlow.value = route
        }
    }
}

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    TopLevelDestination(
        route = MainActivity.ROUTE_BOOSTER,
        labelRes = R.string.nav_booster,
        selectedIcon = Icons.Rounded.Bolt,
        unselectedIcon = Icons.Outlined.Bolt,
        testTag = "nav_tab_booster"
    ),
    TopLevelDestination(
        route = MainActivity.ROUTE_APPS,
        labelRes = R.string.nav_apps,
        selectedIcon = Icons.Rounded.Apps,
        unselectedIcon = Icons.Outlined.Apps,
        testTag = "nav_tab_apps"
    ),
    TopLevelDestination(
        route = MainActivity.ROUTE_LAUNCHER_SETTINGS,
        labelRes = R.string.nav_launcher,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_launcher"
    )
)

@Composable
fun PyronMainApp(
    viewModel: PyronViewModel,
    initialRoute: String = MainActivity.ROUTE_BOOSTER,
    pendingExternalRoute: String? = null,
    onConsumeExternalRoute: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Refresh real system launcher ON/OFF status and telemetry whenever app resumes
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val currentRoute = currentDestination?.route
    val showTopLevelChrome = currentRoute in topDestinations.map { it.route }
    val isExpandedWidth = LocalConfiguration.current.screenWidthDp >= 700

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(pendingExternalRoute) {
        if (pendingExternalRoute != null) {
            navigateTopLevel(pendingExternalRoute)
            onConsumeExternalRoute()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = PyronObsidian,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showTopLevelChrome && !isExpandedWidth) {
                    NavigationBar(
                        containerColor = PyronSurface,
                        contentColor = TextPrimary
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PyronEmber,
                                    selectedTextColor = PyronEmber,
                                    indicatorColor = PyronEmberContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelChrome && isExpandedWidth) {
                    NavigationRail(
                        containerColor = PyronSurface,
                        contentColor = TextPrimary
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PyronEmber,
                                    selectedTextColor = PyronEmber,
                                    indicatorColor = PyronEmberContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = initialRoute,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(MainActivity.ROUTE_BOOSTER) {
                        BoosterScreen(
                            uiState = uiState,
                            onRunBoost = { viewModel.runBoost() },
                            onSelectProfile = { viewModel.selectBoostProfile(it) },
                            onCheckRoot = { viewModel.checkAndRequestRoot() },
                            onUpdateRootSettings = { viewModel.updateRootSettings(it) },
                            onNavigateToLauncherSettings = {
                                navigateTopLevel(MainActivity.ROUTE_LAUNCHER_SETTINGS)
                            },
                            onOpenBatterySettings = { viewModel.getBatterySettingsIntent() },
                            onOpenDisplaySettings = { viewModel.getDisplaySettingsIntent() }
                        )
                    }

                    composable(MainActivity.ROUTE_APPS) {
                        AppsBoostScreen(
                            uiState = uiState,
                            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                            onTogglePin = { viewModel.togglePinnedApp(it) },
                            onBoostAndLaunch = { viewModel.boostAndLaunchApp(it) }
                        )
                    }

                    composable(MainActivity.ROUTE_LAUNCHER_SETTINGS) {
                        LauncherSettingsScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onPreviewLauncher = {
                                navController.navigate(MainActivity.ROUTE_LAUNCHER_PREVIEW)
                            },
                            onCustomizeLauncher = {
                                navController.navigate(MainActivity.ROUTE_LAUNCHER_CUSTOMIZE)
                            }
                        )
                    }

                    composable(MainActivity.ROUTE_LAUNCHER_PREVIEW) {
                        LauncherHomeView(
                            uiState = uiState,
                            isPreviewMode = true,
                            onExitPreview = { navController.popBackStack() },
                            onOpenPyronBoostApp = { navController.popBackStack() },
                            onRunQuickBoost = { viewModel.runBoost() },
                            onLaunchApp = { app -> viewModel.boostAndLaunchApp(app) }
                        )
                    }

                    composable(MainActivity.ROUTE_LAUNCHER_CUSTOMIZE) {
                        CustomizeLauncherScreen(
                            config = uiState.customization,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onOpenPreview = {
                                navController.navigate(MainActivity.ROUTE_LAUNCHER_PREVIEW)
                            }
                        )
                    }
                }
            }
        }

        BoostLaunchOverlay(
            boostingApp = uiState.boostingApp,
            progress = uiState.launchBoostProgress,
            phase = uiState.launchBoostPhase,
            onCancel = { viewModel.cancelAppLaunch() }
        )
    }
}
