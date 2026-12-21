package com.atlassklad.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.ui.theme.*

@Composable
fun AtlasNavigationDrawer(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(300.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Profile Header Card
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(SpacingM)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpacingS)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = viewModel.activeProfile.name.take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = viewModel.activeProfile.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (viewModel.activeProfile.isGuest) "Режим Гостя" else viewModel.activeProfile.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(SpacingS))
                    Surface(
                        shape = RoundedCornerShape(SpacingXS),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        modifier = Modifier.clickable {
                            onCloseDrawer()
                            viewModel.showRoleSwitchDialog = true
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                Icons.Default.Badge,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Роль: ${viewModel.activeProfile.activeRole} (Сменить)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            Spacer(modifier = Modifier.height(SpacingXS))

            // Navigation Sections
            DrawerCategoryTitle("Разделы")

            DrawerItem(Icons.Default.Dashboard, "Итоги", "summary") { onNavigate("summary"); onCloseDrawer() }
            DrawerItem(Icons.Default.Inventory2, "Склад", "warehouse") { onNavigate("warehouse"); onCloseDrawer() }
            DrawerItem(Icons.Default.QrCode, "База QR", "qr_database") { onNavigate("qr_database"); onCloseDrawer() }
            DrawerItem(Icons.Default.ShoppingCart, "Продажи", "sales") { onNavigate("sales"); onCloseDrawer() }
            DrawerItem(Icons.Default.Contacts, "Контакты", "contacts") { onNavigate("contacts"); onCloseDrawer() }
            DrawerItem(Icons.AutoMirrored.Filled.Chat, "Чаты", "chats") { onNavigate("chats"); onCloseDrawer() }
            DrawerItem(Icons.Default.LocalShipping, "Автозакуп", "auto_purchase") { onNavigate("auto_purchase"); onCloseDrawer() }
            DrawerItem(Icons.Default.AccountBalanceWallet, "Долги", "debts") { onNavigate("debts"); onCloseDrawer() }
            DrawerItem(Icons.Default.TrackChanges, "Цели", "goals") { onNavigate("goals"); onCloseDrawer() }
            DrawerItem(Icons.Default.Description, "Документы", "documents") { onNavigate("documents"); onCloseDrawer() }
            DrawerItem(Icons.Default.BarChart, "Отчеты", "reports") { onNavigate("reports"); onCloseDrawer() }
            DrawerItem(Icons.Default.Settings, "Роли и настройки", "settings") { onNavigate("settings"); onCloseDrawer() }

            HorizontalDivider(modifier = Modifier.padding(vertical = SpacingXS))

            DrawerCategoryTitle("Быстрые действия")

            DrawerItem(Icons.Default.QrCodeScanner, "Сканировать QR-код", "") {
                onCloseDrawer()
                viewModel.showQrScanner = true
            }
            DrawerItem(Icons.Default.Security, "Доступы (Камера/Контакты)", "") {
                onCloseDrawer()
                onNavigate("settings")
            }
            DrawerItem(Icons.Default.SwitchAccount, "Сменить профиль", "") {
                onCloseDrawer()
                onNavigate("login")
            }
            DrawerItem(Icons.AutoMirrored.Filled.ExitToApp, "Выйти из приложения", "", isError = true) {
                onCloseDrawer()
                viewModel.showLogoutDialog = true
            }

            Spacer(modifier = Modifier.height(SpacingL))
        }
    }
}

@Composable
private fun DrawerCategoryTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary),
        modifier = Modifier.padding(horizontal = 20.dp, vertical = SpacingXS)
    )
}

@Composable
private fun DrawerItem(
    icon: ImageVector,
    label: String,
    route: String,
    isError: Boolean = false,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        icon = {
            Icon(
                icon,
                contentDescription = label,
                tint = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        label = {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            )
        },
        selected = false,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}
