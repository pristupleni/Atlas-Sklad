package com.atlassklad.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.util.CurrencyUtil
import com.atlassklad.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtlasTopAppBar(
    title: String,
    viewModel: AppViewModel,
    onOpenDrawer: () -> Unit
) {
    var currencyDropdownExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SpacingS)
            ) {
                // Online dot
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF22C55E))
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // Clickable active role badge
                Surface(
                    shape = RoundedCornerShape(RadiusS),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.clickable { viewModel.showRoleSwitchDialog = true }
                ) {
                    Text(
                        text = viewModel.activeProfile.activeRole,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Default.Menu, contentDescription = "Меню")
            }
        },
        actions = {
            // QR Scanner
            IconButton(onClick = { viewModel.showQrScanner = true }) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = "QR Сканер", tint = MaterialTheme.colorScheme.primary)
            }

            // Theme toggle
            IconButton(onClick = { viewModel.toggleTheme() }) {
                Icon(
                    imageVector = if (viewModel.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Тема"
                )
            }

            // Currency Selector
            Box {
                Surface(
                    shape = RoundedCornerShape(SpacingXS),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.clickable { currencyDropdownExpanded = true }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = viewModel.activeCurrency,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = "Выбор валюты",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                DropdownMenu(
                    expanded = currencyDropdownExpanded,
                    onDismissRequest = { currencyDropdownExpanded = false }
                ) {
                    CurrencyUtil.currencies.forEach { cur ->
                        DropdownMenuItem(
                            text = { Text("$cur (${CurrencyUtil.getSymbol(cur)})") },
                            onClick = {
                                viewModel.setCurrency(cur)
                                currencyDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Calculator
            IconButton(onClick = { viewModel.showCalculator = true }) {
                Icon(Icons.Default.Calculate, contentDescription = "Калькулятор")
            }

            // Operations History Log
            IconButton(onClick = { viewModel.showHistoryLog = true }) {
                Icon(Icons.Default.History, contentDescription = "История операций")
            }

            // Logout Button
            IconButton(onClick = { viewModel.showLogoutDialog = true }) {
                Icon(
                    Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Выйти",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}
