package com.example

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.DeviceThermostat
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.CityPickerSheet
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.MonitorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalAppLocale
import com.example.ui.theme.LocalAppResources
import com.example.ui.theme.ThermoKlimatTheme
import com.example.ui.theme.appString
import com.example.ui.theme.asString
import com.example.ui.theme.rememberLocalizedResources
import com.example.ui.viewmodel.ThermoViewModel

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_HISTORY = "history"
const val ROUTE_SETTINGS = "settings"

private data class NavDestinationItem(
    val route: String,
    @StringRes val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavDestinationItem(
        route = ROUTE_DASHBOARD,
        labelResId = R.string.nav_monitor,
        selectedIcon = Icons.Filled.DeviceThermostat,
        unselectedIcon = Icons.Outlined.DeviceThermostat
    ),
    NavDestinationItem(
        route = ROUTE_HISTORY,
        labelResId = R.string.nav_history,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History
    ),
    NavDestinationItem(
        route = ROUTE_SETTINGS,
        labelResId = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ThermoKlimatTheme {
                ThermoKlimatApp()
            }
        }
    }
}

@Composable
fun ThermoKlimatApp(viewModel: ThermoViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val citySearchState by viewModel.citySearchState.collectAsStateWithLifecycle()
    val (localizedResources, activeLocale) = rememberLocalizedResources(uiState.settings.language)

    CompositionLocalProvider(
        LocalAppResources provides localizedResources,
        LocalAppLocale provides activeLocale
    ) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_DASHBOARD
        val snackbarHostState = remember { SnackbarHostState() }
        var showCityPicker by rememberSaveable { mutableStateOf(false) }

        val locationPermissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            viewModel.onLocationPermissionResult(granted)
        }

        val requestGpsOrFetch: () -> Unit = {
            if (uiState.hasLocationPermission) {
                viewModel.fetchOutdoorViaGps()
            } else {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }

        LaunchedEffect(localizedResources) {
            viewModel.events.collect { event ->
                snackbarHostState.showSnackbar(event.asString(localizedResources))
            }
        }

        if (showCityPicker) {
            CityPickerSheet(
                searchState = citySearchState,
                onSearchQueryChange = viewModel::searchCities,
                onCitySelected = viewModel::selectCity,
                onQuickCitySelected = viewModel::selectQuickCity,
                onUseGpsClicked = requestGpsOrFetch,
                onDismiss = {
                    showCityPicker = false
                    viewModel.clearCitySearch()
                }
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 680.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                val label = appString(item.labelResId)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(item.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("nav_${item.route}")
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
                    if (useNavRail) {
                        NavigationRail {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                val label = appString(item.labelResId)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(item.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("rail_${item.route}")
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_DASHBOARD,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(ROUTE_DASHBOARD) {
                            MonitorScreen(
                                uiState = uiState,
                                onToggleUnit = viewModel::toggleTemperatureUnit,
                                onRequestGps = requestGpsOrFetch,
                                onOpenCityPicker = { showCityPicker = true },
                                onRefreshOutdoor = viewModel::refreshOutdoorWeather,
                                onSaveSnapshot = viewModel::saveCurrentSnapshot,
                                onOpenCalibration = {
                                    navController.navigate(ROUTE_SETTINGS) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                        composable(ROUTE_HISTORY) {
                            HistoryScreen(
                                readings = uiState.history,
                                unit = uiState.settings.unit,
                                onDeleteItem = viewModel::deleteHistoryItem,
                                onClearAll = viewModel::clearHistory
                            )
                        }
                        composable(ROUTE_SETTINGS) {
                            SettingsScreen(
                                uiState = uiState,
                                onSelectLanguage = viewModel::setAppLanguage,
                                onSelectUnit = viewModel::setTemperatureUnit,
                                onCalibrationChange = viewModel::setCalibrationOffset,
                                onResetCalibration = viewModel::resetCalibration,
                                onRequestGps = requestGpsOrFetch,
                                onOpenCityPicker = { showCityPicker = true }
                            )
                        }
                    }
                }
            }
        }
    }
}
