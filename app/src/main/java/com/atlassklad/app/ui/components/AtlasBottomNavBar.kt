package com.atlassklad.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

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
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        items.forEach { screen ->
            val selected = currentRoute == screen.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(screen.route) },
                icon = { Icon(screen.icon, contentDescription = screen.title) },
                label = { Text(screen.title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}
