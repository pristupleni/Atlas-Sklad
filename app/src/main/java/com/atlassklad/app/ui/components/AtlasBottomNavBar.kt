package com.atlassklad.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.atlassklad.app.ui.theme.*

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Summary : Screen("summary", "Итоги", Icons.Default.Dashboard)
    object Warehouse : Screen("warehouse", "Склад", Icons.Default.Inventory2)
    object Sales : Screen("sales", "Продажи", Icons.Default.ShoppingCart)
    object Chats : Screen("chats", "Чаты", Icons.AutoMirrored.Filled.Chat)
    object Menu : Screen("menu", "Меню", Icons.Default.GridView)
}

@Composable
fun AtlasBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        Screen.Summary,
        Screen.Warehouse,
        Screen.Sales,
        Screen.Chats,
        Screen.Menu
    )

    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        items.forEach { screen ->
            val selected = currentRoute == screen.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(screen.route) },
                icon = { Icon(screen.icon, contentDescription = screen.title) },
                label = { Text(screen.title, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}
