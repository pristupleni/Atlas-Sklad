package com.atlassklad.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.util.CurrencyUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtlasTopAppBar(
    title: String,
    viewModel: AppViewModel,
    onOpenDrawer: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.size(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.clickable { viewModel.showRoleSwitchDialog = true }
                ) {
                    Text(
                        text = viewModel.activeProfile.activeRole,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Default.Menu, contentDescription = "Открыть меню разделов")
            }
        },
        actions = {
            IconButton(onClick = { viewModel.showQrScanner = true }) {
                Icon(
                    Icons.Default.QrCodeScanner,
                    contentDescription = "Сканировать QR-код",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            androidx.compose.foundation.layout.Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Дополнительные действия")
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(if (viewModel.isDarkTheme) "Светлая тема" else "Тёмная тема") },
                        leadingIcon = {
                            Icon(
                                if (viewModel.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            viewModel.toggleTheme()
                            menuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Валюта: ${viewModel.activeCurrency}") },
                        onClick = { menuExpanded = false }
                    )
                    CurrencyUtil.currencies.forEach { currency ->
                        DropdownMenuItem(
                            text = { Text("  $currency (${CurrencyUtil.getSymbol(currency)})") },
                            onClick = {
                                viewModel.setCurrency(currency)
                                menuExpanded = false
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Калькулятор") },
                        leadingIcon = { Icon(Icons.Default.Calculate, contentDescription = null) },
                        onClick = {
                            viewModel.showCalculator = true
                            menuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("История операций") },
                        leadingIcon = { Icon(Icons.Default.History, contentDescription = null) },
                        onClick = {
                            viewModel.showHistoryLog = true
                            menuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Выйти") },
                        leadingIcon = {
                            Icon(
                                Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            viewModel.showLogoutDialog = true
                            menuExpanded = false
                        }
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}
