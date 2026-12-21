package com.example

import android.Manifest
import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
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
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.alerts.AgroAlertManager
import com.example.data.backup.FarmBackupManager
import com.example.data.export.FarmPdfReportGenerator
import com.example.data.local.AgroDatabase
import com.example.data.repository.AgroRepository
import com.example.preferences.FarmPreferences
import com.example.preferences.ThemeMode
import com.example.ui.AgroDashboardData
import com.example.ui.AgroScreenState
import com.example.ui.AgroViewModel
import com.example.ui.components.AdBanner
import com.example.ui.components.AlertCenterDialog
import com.example.ui.components.AppLockScreen
import com.example.ui.components.ContactsDialog
import com.example.ui.components.FarmSettingsDialog
import com.example.ui.components.LaunchSplashScreen
import com.example.ui.components.LocalFarmCurrency
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.RemindersDialog
import com.example.ui.navigation.AgroRoutes
import com.example.ui.navigation.agroDestinations
import com.example.ui.screens.CropsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.LivestockScreen
import com.example.ui.theme.AgroGestionTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val alertManager = remember(context) { AgroAlertManager(context.applicationContext) }
            val farmPreferences = remember(context) { FarmPreferences(context.applicationContext) }
            val repository = remember(context) { AgroRepository(AgroDatabase.getInstance(context).agroDao()) }
            val viewModel: AgroViewModel = viewModel(
                factory = AgroViewModel.Factory(
                    appContext = context.applicationContext,
                    repository = repository,
                    alertManager = alertManager,
                    farmPreferences = farmPreferences
                )
            )
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val currency by viewModel.currency.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            AgroGestionTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(LocalFarmCurrency provides currency) {
                    AgroGestionApp(
                        viewModel = viewModel,
                        alertManager = alertManager
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgroGestionApp(
    viewModel: AgroViewModel,
    alertManager: AgroAlertManager
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val screenState by viewModel.screenState.collectAsStateWithLifecycle()
    val selectedPlotStage by viewModel.selectedPlotStage.collectAsStateWithLifecycle()
    val selectedSpecies by viewModel.selectedSpecies.collectAsStateWithLifecycle()
    val selectedSupplyCategory by viewModel.selectedSupplyCategory.collectAsStateWithLifecycle()
    val selectedTransactionType by viewModel.selectedTransactionType.collectAsStateWithLifecycle()
    val soundAlertsEnabled by viewModel.soundAlertsEnabled.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val currency by viewModel.currency.collectAsStateWithLifecycle()
    val appLockEnabled by viewModel.appLockEnabled.collectAsStateWithLifecycle()

    val keyguardManager = remember(context) {
        context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
    }
    val isDeviceSecure = remember(keyguardManager) { keyguardManager?.isDeviceSecure == true }

    var showSplash by rememberSaveable { mutableStateOf(true) }
    var isAppUnlocked by rememberSaveable { mutableStateOf(!appLockEnabled || !isDeviceSecure) }
    var showAlertsDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showContactsDialog by remember { mutableStateOf(false) }
    var showRemindersDialog by remember { mutableStateOf(false) }
    var fullScreenMode by remember { mutableStateOf(false) }
    var hasNotificationPermission by remember { mutableStateOf(alertManager.hasNotificationPermission()) }

    val readyData = (screenState as? AgroScreenState.Ready)?.data ?: AgroDashboardData()

    val unlockLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            isAppUnlocked = true
        }
    }

    @Suppress("DEPRECATION")
    val launchUnlockPrompt: () -> Unit = {
        val intent = keyguardManager?.createConfirmDeviceCredentialIntent(
            "Finca en Orden",
            "Confirma tu huella, rostro o PIN para entrar."
        )
        if (intent != null) {
            unlockLauncher.launch(intent)
        } else {
            isAppUnlocked = true
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val json = FarmBackupManager.encodeJsonBackup(readyData)
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("No se pudo escribir el archivo.")
                    }
                }
                val msg = if (result.isSuccess) {
                    "Copia de seguridad guardada correctamente."
                } else {
                    "No se pudo guardar la copia: ${result.exceptionOrNull()?.message ?: "error"}"
                }
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val decodeResult = withContext(Dispatchers.IO) {
                    runCatching {
                        val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                            stream.bufferedReader(Charsets.UTF_8).readText()
                        } ?: error("No se pudo leer el archivo.")
                        FarmBackupManager.decodeJsonBackup(raw).getOrThrow()
                    }
                }
                decodeResult.onSuccess { restored ->
                    viewModel.restoreBackup(restored) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                "Respaldo restaurado: ${restored.plots.size} parcelas, ${restored.livestock.size} lotes y ${restored.transactions.size} movimientos."
                            )
                        }
                    }
                }.onFailure { err ->
                    snackbarHostState.showSnackbar(
                        err.message ?: "Archivo de respaldo no válido."
                    )
                }
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val csv = FarmBackupManager.encodeFinanceCsv(readyData.transactions, currency.code)
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(csv.toByteArray(Charsets.UTF_8))
                        } ?: error("No se pudo escribir el archivo CSV.")
                    }
                }
                val msg = if (result.isSuccess) {
                    "Reporte de finanzas exportado en formato CSV / Excel."
                } else {
                    "No se pudo exportar el CSV: ${result.exceptionOrNull()?.message ?: "error"}"
                }
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    val exportPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            FarmPdfReportGenerator.writeReport(stream, readyData, currency)
                        } ?: error("No se pudo crear el archivo PDF.")
                    }
                }
                val msg = if (result.isSuccess) {
                    "Reporte PDF guardado correctamente."
                } else {
                    "No se pudo generar el PDF: ${result.exceptionOrNull()?.message ?: "error"}"
                }
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    LaunchedEffect(showSplash) {
        if (showSplash) {
            delay(2000L)
            showSplash = false
        } else {
            if (appLockEnabled && isDeviceSecure && !isAppUnlocked) {
                launchUnlockPrompt()
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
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
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                            onClick = { showPrivacyDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("privacy_policy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = stringResource(R.string.cd_privacy_button)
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
                        IconButton(
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.cd_settings_button)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.primary
                    )
                )
            },
            bottomBar = {
                val showBanner = !showSplash && isAppUnlocked
                if (!useNavigationRail) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (showBanner) {
                            AdBanner(modifier = Modifier.fillMaxWidth())
                        }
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
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                } else if (showBanner) {
                    AdBanner(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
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
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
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
                                    onLoadDemoData = viewModel::loadDemoData,
                                    onOpenContacts = { showContactsDialog = true },
                                    onOpenReminders = { showRemindersDialog = true }
                                )
                            }
                            composable(AgroRoutes.CROPS) {
                                CropsScreen(
                                    plots = state.data.plots,
                                    events = state.data.events,
                                    selectedStage = selectedPlotStage,
                                    onStageSelected = viewModel::setPlotStageFilter,
                                    onSavePlot = viewModel::savePlot,
                                    onDeletePlot = viewModel::deletePlot,
                                    onAddEvent = viewModel::addRecordEvent,
                                    onDeleteEvent = viewModel::deleteRecordEvent
                                )
                            }
                            composable(AgroRoutes.LIVESTOCK) {
                                LivestockScreen(
                                    livestock = state.data.livestock,
                                    events = state.data.events,
                                    selectedSpecies = selectedSpecies,
                                    onSpeciesSelected = viewModel::setSpeciesFilter,
                                    onSaveLivestock = viewModel::saveLivestock,
                                    onDeleteLivestock = viewModel::deleteLivestock,
                                    onAddEvent = viewModel::addRecordEvent,
                                    onDeleteEvent = viewModel::deleteRecordEvent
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
                                    onSaveTransaction = viewModel::saveTransaction,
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

    if (showPrivacyDialog) {
        PrivacyPolicyDialog(
            onDismiss = { showPrivacyDialog = false }
        )
    }

    if (showSettingsDialog) {
        val summary = "Registros locales: ${readyData.plots.size} parcelas · ${readyData.livestock.size} lotes · ${readyData.supplies.size} insumos · ${readyData.transactions.size} movimientos"
        FarmSettingsDialog(
            themeMode = themeMode,
            currency = currency,
            fullScreenMode = fullScreenMode,
            appLockEnabled = appLockEnabled,
            isDeviceSecure = isDeviceSecure,
            recordSummaryText = summary,
            hasTransactions = readyData.transactions.isNotEmpty(),
            onSelectTheme = viewModel::setThemeMode,
            onSelectCurrency = viewModel::setCurrency,
            onToggleFullScreen = { fullScreenMode = it },
            onToggleAppLock = { enabled ->
                viewModel.setAppLockEnabled(enabled)
                if (!enabled) isAppUnlocked = true
            },
            onExportPdfReport = {
                showSettingsDialog = false
                exportPdfLauncher.launch("finca_en_orden_reporte.pdf")
            },
            onExportBackupJson = {
                showSettingsDialog = false
                exportBackupLauncher.launch("finca_en_orden_respaldo.json")
            },
            onRestoreBackupJson = {
                showSettingsDialog = false
                restoreBackupLauncher.launch(arrayOf("application/json", "text/*"))
            },
            onExportFinanceCsv = {
                showSettingsDialog = false
                exportCsvLauncher.launch("finca_en_orden_finanzas.csv")
            },
            onOpenPrivacyPolicy = {
                showSettingsDialog = false
                showPrivacyDialog = true
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showContactsDialog) {
        ContactsDialog(
            contacts = readyData.contacts,
            onSaveContact = viewModel::saveContact,
            onDeleteContact = viewModel::deleteContact,
            onDismiss = { showContactsDialog = false }
        )
    }

    if (showRemindersDialog) {
        RemindersDialog(
            reminders = readyData.reminders,
            onSaveReminder = viewModel::saveReminder,
            onToggleReminder = viewModel::toggleReminder,
            onDeleteReminder = viewModel::deleteReminder,
            onDismiss = { showRemindersDialog = false }
        )
    }

    if (!showSplash && appLockEnabled && isDeviceSecure && !isAppUnlocked) {
        AppLockScreen(onUnlockClick = launchUnlockPrompt)
    }

    AnimatedVisibility(
        visible = showSplash,
        exit = fadeOut(animationSpec = tween(durationMillis = 420))
    ) {
        LaunchSplashScreen(onDismiss = { showSplash = false })
    }
}
