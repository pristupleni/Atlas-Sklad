package com.atlassklad.app.ui.components

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun LogoutDialog(
    onSwitchAccount: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
        title = { Text("Выход из системы", fontWeight = FontWeight.Bold) },
        text = {
            Text("Выберите действие: сменить текущий профиль (Gmail / Гость) или полностью завершить работу приложения.")
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onSwitchAccount()
                }
            ) {
                Text("Сменить аккаунт")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = {
                    onDismiss()
                    (context as? Activity)?.finishAffinity()
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Выйти из приложения")
            }
        }
    )
}
