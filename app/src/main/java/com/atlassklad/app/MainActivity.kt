package com.atlassklad.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.ui.components.*
import com.atlassklad.app.ui.screens.*
import com.atlassklad.app.ui.theme.AtlasSkladTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    // Permission launcher
    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Permissions granted status
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        checkPermissions()

        setContent {
            AtlasSkladTheme(darkTheme = viewModel.isDarkTheme) {
                var showSplash by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) { delay(800); showSplash = false }
                Box(modifier = Modifier.fillMaxSize()) {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: "summary"

                // Active section title mapper
                val sectionTitle = when (currentRoute) {
                    "login" -> "Вход в систему"
                    "summary" -> "Итоги"
                    "warehouse" -> "Склад"
                    "qr_database" -> "База QR"
                    "sales" -> "Продажи"
                    "contacts" -> "Контакты"
                    "chats" -> "Чаты"
                    "auto_purchase" -> "Автозакуп"
                    "debts" -> "Долги"
                    "goals" -> "Цели"
                    "documents" -> "Документы"
                    "reports" -> "Отчеты"
                    "settings" -> "Роли и настройки"
                    "menu" -> "Меню"
                    else -> "АтласСклад"
                }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        AtlasNavigationDrawer(
                            viewModel = viewModel,
                            onNavigate = { route -> navController.navigate(route) },
                            onCloseDrawer = { scope.launch { drawerState.close() } }
                        )
                    }
                ) {
                    Scaffold(
                        topBar = {
                            if (currentRoute != "login") {
                                AtlasTopAppBar(
                                    title = sectionTitle,
                                    viewModel = viewModel,
                                    onOpenDrawer = { scope.launch { drawerState.open() } }
                                )
                            }
                        },
                        bottomBar = {
                            if (currentRoute != "login") {
                                AtlasBottomNavBar(
                                    currentRoute = currentRoute,
                                    onNavigate = { route -> navController.navigate(route) }
                                )
                            }
                        }
                    ) { paddingValues ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = if (viewModel.activeProfile.id.isBlank()) "login" else "summary"
                            ) {
                                composable("login") {
                                    LoginScreen(
                                        viewModel = viewModel,
                                        onLoginSuccess = { navController.navigate("summary") }
                                    )
                                }
                                composable("summary") { SummaryScreen(viewModel, onNavigate = { navController.navigate(it) }) }
                                composable("warehouse") { WarehouseScreen(viewModel, onNavigate = { navController.navigate(it) }) }
                                composable("qr_database") { QrDatabaseScreen(viewModel) }
                                composable("sales") { SalesScreen(viewModel, onNavigate = { navController.navigate(it) }) }
                                composable("contacts") { ContactsScreen(viewModel, onNavigate = { navController.navigate(it) }) }
                                composable("chats") { ChatsScreen(viewModel) }
                                composable("auto_purchase") { AutoPurchaseScreen(viewModel, onNavigate = { navController.navigate(it) }) }
                                composable("debts") { DebtsScreen(viewModel) }
                                composable("goals") { GoalsScreen(viewModel) }
                                composable("documents") { DocumentsScreen(viewModel) }
                                composable("reports") { ReportsScreen(viewModel) }
                                composable("settings") { SettingsScreen(viewModel, onNavigate = { navController.navigate(it) }) }
                                composable("menu") { MenuScreen(viewModel, onNavigate = { navController.navigate(it) }) }
                            }
                        }
                    }
                }

                // Global Dialog Overlays
                if (viewModel.showCalculator) {
                    CalculatorDialog(onDismiss = { viewModel.showCalculator = false })
                }

                if (viewModel.showHistoryLog) {
                    HistoryLogDialog(
                        logs = viewModel.operationLogs,
                        onDismiss = { viewModel.showHistoryLog = false }
                    )
                }

                if (viewModel.showQrScanner) {
                    QrScannerDialog(
                        onCodeScanned = { code ->
                            viewModel.scannedQrCodeResult = code
                            viewModel.showQrScanner = false
                        },
                        onDismiss = { viewModel.showQrScanner = false }
                    )
                }

                if (viewModel.showRoleSwitchDialog) {
                    RoleSwitchDialog(
                        currentRole = viewModel.activeProfile.activeRole,
                        onRoleSelected = { role -> viewModel.setRole(role) },
                        onDismiss = { viewModel.showRoleSwitchDialog = false }
                    )
                }

                if (viewModel.showLogoutDialog) {
                    LogoutDialog(
                        onSwitchAccount = { navController.navigate("login") },
                        onDismiss = { viewModel.showLogoutDialog = false }
                    )
                }

                if (showSplash) {
                    AtlasSplashScreen(modifier = Modifier.fillMaxSize())
                }
                }
            }
        }
    }

    private fun checkPermissions() {
        val permissionsToRequest = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.CAMERA)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.RECORD_AUDIO)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.READ_CONTACTS)
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionsLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }
}
