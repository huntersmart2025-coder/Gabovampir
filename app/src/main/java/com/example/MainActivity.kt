package com.example

import android.Manifest
import android.app.Activity
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ads.AdMobManager
import com.example.alerts.AgroAlertManager
import com.example.data.local.AgroDatabase
import com.example.data.repository.AgroRepository
import com.example.ui.AgroScreenState
import com.example.ui.AgroViewModel
import com.example.ui.components.AdBannerBar
import com.example.ui.components.AlertCenterDialog
import com.example.ui.components.LaunchSplashScreen
import com.example.ui.navigation.AgroRoutes
import com.example.ui.navigation.agroDestinations
import com.example.ui.screens.CropsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.LivestockScreen
import com.example.ui.theme.AgroGestionTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AdMobManager.initializeAsync(this)

        setContent {
            val adsSdkReady by AdMobManager.isInitialized.collectAsStateWithLifecycle()
            AgroGestionTheme {
                AgroGestionApp(adsSdkReady = adsSdkReady)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgroGestionApp(adsSdkReady: Boolean = false) {
    val context = LocalContext.current
    val alertManager = remember(context) { AgroAlertManager(context.applicationContext) }
    val repository = remember(context) { AgroRepository(AgroDatabase.getInstance(context).agroDao()) }
    val viewModel: AgroViewModel = viewModel(factory = AgroViewModel.Factory(repository, alertManager))

    val screenState by viewModel.screenState.collectAsStateWithLifecycle()
    val selectedPlotStage by viewModel.selectedPlotStage.collectAsStateWithLifecycle()
    val selectedSpecies by viewModel.selectedSpecies.collectAsStateWithLifecycle()
    val selectedSupplyCategory by viewModel.selectedSupplyCategory.collectAsStateWithLifecycle()
    val selectedTransactionType by viewModel.selectedTransactionType.collectAsStateWithLifecycle()
    val soundAlertsEnabled by viewModel.soundAlertsEnabled.collectAsStateWithLifecycle()

    var showSplash by rememberSaveable { mutableStateOf(true) }
    var showAlertsDialog by remember { mutableStateOf(false) }
    var fullScreenMode by remember { mutableStateOf(false) }
    var hasNotificationPermission by remember { mutableStateOf(alertManager.hasNotificationPermission()) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    LaunchedEffect(showSplash) {
        if (showSplash) {
            delay(2000L)
            showSplash = false
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    DisposableEffect(fullScreenMode) {
        val window = (context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (fullScreenMode) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {}
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AgroRoutes.DASHBOARD

    val navigateToRoute: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val activeAlerts = (screenState as? AgroScreenState.Ready)?.activeAlerts.orEmpty()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = { fullScreenMode = !fullScreenMode },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("fullscreen_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (fullScreenMode) {
                                    Icons.Filled.FullscreenExit
                                } else {
                                    Icons.Filled.Fullscreen
                                },
                                contentDescription = stringResource(R.string.cd_fullscreen_toggle)
                            )
                        }
                        IconButton(
                            onClick = { showAlertsDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("alerts_center_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (activeAlerts.isNotEmpty()) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.error,
                                            contentColor = MaterialTheme.colorScheme.onError
                                        ) {
                                            Text(text = activeAlerts.size.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (activeAlerts.isNotEmpty()) {
                                        Icons.Filled.NotificationsActive
                                    } else {
                                        Icons.Filled.Notifications
                                    },
                                    contentDescription = stringResource(R.string.cd_alerts_button)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.primary
                    )
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AdBannerBar(isSdkReady = adsSdkReady && !showSplash)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            agroDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                val label = stringResource(dest.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToRoute(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(text = label, maxLines = 1) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                } else {
                    AdBannerBar(
                        isSdkReady = adsSdkReady && !showSplash,
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        agroDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToRoute(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(text = label, maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                when (val state = screenState) {
                    AgroScreenState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    is AgroScreenState.Ready -> {
                        NavHost(
                            navController = navController,
                            startDestination = AgroRoutes.DASHBOARD,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(AgroRoutes.DASHBOARD) {
                                DashboardScreen(
                                    data = state.data,
                                    onNavigate = navigateToRoute,
                                    onToggleTask = viewModel::toggleTaskCompleted,
                                    onSaveTask = viewModel::saveTask,
                                    onDeleteTask = viewModel::deleteTask,
                                    onSavePlot = viewModel::savePlot,
                                    onLoadDemoData = viewModel::loadDemoData
                                )
                            }
                            composable(AgroRoutes.CROPS) {
                                CropsScreen(
                                    plots = state.data.plots,
                                    selectedStage = selectedPlotStage,
                                    onStageSelected = viewModel::setPlotStageFilter,
                                    onSavePlot = viewModel::savePlot,
                                    onDeletePlot = viewModel::deletePlot
                                )
                            }
                            composable(AgroRoutes.LIVESTOCK) {
                                LivestockScreen(
                                    livestock = state.data.livestock,
                                    selectedSpecies = selectedSpecies,
                                    onSpeciesSelected = viewModel::setSpeciesFilter,
                                    onSaveLivestock = viewModel::saveLivestock,
                                    onDeleteLivestock = viewModel::deleteLivestock
                                )
                            }
                            composable(AgroRoutes.SUPPLIES) {
                                InventoryScreen(
                                    supplies = state.data.supplies,
                                    selectedCategory = selectedSupplyCategory,
                                    onCategorySelected = viewModel::setSupplyCategoryFilter,
                                    onAdjustStock = viewModel::adjustSupplyStock,
                                    onSaveSupply = viewModel::saveSupply,
                                    onDeleteSupply = viewModel::deleteSupply
                                )
                            }
                            composable(AgroRoutes.FINANCE) {
                                FinanceScreen(
                                    transactions = state.data.transactions,
                                    selectedType = selectedTransactionType,
                                    onTypeSelected = viewModel::setTransactionTypeFilter,
                                    onAddTransaction = viewModel::addTransaction,
                                    onDeleteTransaction = viewModel::deleteTransaction
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAlertsDialog) {
        AlertCenterDialog(
            alerts = activeAlerts,
            soundEnabled = soundAlertsEnabled,
            hasNotificationPermission = hasNotificationPermission,
            onToggleSound = viewModel::setSoundAlertsEnabled,
            onRequestNotificationPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onTestSoundAlert = viewModel::testSoundAlert,
            onNavigateToAlert = { alert ->
                showAlertsDialog = false
                navigateToRoute(alert.targetRoute)
            },
            onDismiss = { showAlertsDialog = false }
        )
    }

    AnimatedVisibility(
        visible = showSplash,
        exit = fadeOut(animationSpec = tween(durationMillis = 420))
    ) {
        LaunchSplashScreen(onDismiss = { showSplash = false })
    }
}
