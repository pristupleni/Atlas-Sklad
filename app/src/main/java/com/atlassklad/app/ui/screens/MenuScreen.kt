package com.atlassklad.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlassklad.app.ui.AppViewModel

private data class MenuItem(val title: String, val route: String, val icon: ImageVector)

@Composable
fun MenuScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        MenuItem("Итоги", "summary", Icons.Default.Dashboard),
        MenuItem("Склад", "warehouse", Icons.Default.Inventory2),
        MenuItem("База QR", "qr_database", Icons.Default.QrCode),
        MenuItem("Продажи", "sales", Icons.Default.ShoppingCart),
        MenuItem("Контакты", "contacts", Icons.Default.Contacts),
        MenuItem("Чаты", "chats", Icons.AutoMirrored.Filled.Chat),
        MenuItem("Автозакуп", "auto_purchase", Icons.Default.LocalShipping),
        MenuItem("Долги", "debts", Icons.Default.AccountBalanceWallet),
        MenuItem("Цели", "goals", Icons.Default.TrackChanges),
        MenuItem("Документы", "documents", Icons.Default.Description),
        MenuItem("Отчеты", "reports", Icons.Default.BarChart),
        MenuItem("Настройки", "settings", Icons.Default.Settings)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Все разделы системы", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(items) { item ->
                Card(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clickable { onNavigate(item.route) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = item.title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            item.title,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Exit Card
        OutlinedButton(
            onClick = { viewModel.showLogoutDialog = true },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Сменить аккаунт / Выйти из приложения", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        }
    }
}
