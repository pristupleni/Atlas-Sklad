package com.atlassklad.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.util.BackupUtil
import com.atlassklad.app.util.CsvUtil
import com.atlassklad.app.util.CurrencyUtil
import com.atlassklad.app.util.QrBarcodeUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current

    var showBackupCodeDialog by remember { mutableStateOf(false) }
    var showImportCodeDialog by remember { mutableStateOf(false) }
    var importCodeText by remember { mutableStateOf("") }
    var importStatusMessage by remember { mutableStateOf("") }
    var showAppQrDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Роли и Настройки", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))

        Spacer(modifier = Modifier.height(16.dp))

        // Profile Info Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            viewModel.activeProfile.name.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(viewModel.activeProfile.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text("PRO", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                        Text(if (viewModel.activeProfile.isGuest) "Режим Гостя (Локально)" else viewModel.activeProfile.email, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    OutlinedButton(onClick = { onNavigate("login") }) {
                        Icon(Icons.Default.SwitchAccount, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Сменить аккаунт")
                    }

                    Button(onClick = { viewModel.showRoleSwitchDialog = true }) {
                        Text("Роль: ${viewModel.activeProfile.activeRole}")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Demo Data Toggle Switch
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Учебные примеры данных", fontWeight = FontWeight.Bold)
                    Text("Отображать демонстрационные товары и продажи при пустой базе", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = viewModel.demoDataEnabled,
                    onCheckedChange = { viewModel.toggleDemoData(it) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Backup & Migration Section
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Резервное копирование и перенос", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showBackupCodeDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Код переноса", fontSize = 11.sp)
                    }

                    Button(
                        onClick = { showImportCodeDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Импорт кода", fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Client Export & Utilities
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Утилиты и экспорт", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        val file = CsvUtil.exportContactsCsv(context, viewModel.contacts)
                        CsvUtil.shareCsvFile(context, file, "Экспорт клиентов CSV")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Экспорт базы клиентов в CSV (UTF-8)")
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedButton(
                    onClick = { showAppQrDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("QR-код приложения для сотрудников")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Reset Data Action
        Button(
            onClick = { showResetConfirmDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.DeleteForever, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Сбросить базу текущего профиля", fontWeight = FontWeight.Bold)
        }
    }

    // Backup Code Dialog
    if (showBackupCodeDialog) {
        val code = remember { BackupUtil.exportBase64TransferCode(viewModel.repository, viewModel.activeProfile.id) }
        val qrBmp = remember { QrBarcodeUtil.generateQrBitmap(code) }

        AlertDialog(
            onDismissRequest = { showBackupCodeDialog = false },
            title = { Text("Код переноса профиля", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    qrBmp?.let { Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(180.dp)) }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = code, onValueChange = {}, label = { Text("Base64 Код переноса") }, modifier = Modifier.fillMaxWidth(), readOnly = true)
                }
            },
            confirmButton = { TextButton(onClick = { showBackupCodeDialog = false }) { Text("Закрыть") } }
        )
    }

    // Import Code Dialog
    if (showImportCodeDialog) {
        AlertDialog(
            onDismissRequest = { showImportCodeDialog = false },
            title = { Text("Импорт кода переноса", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = importCodeText,
                        onValueChange = { importCodeText = it },
                        label = { Text("Вставьте Base64 код") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (importStatusMessage.isNotEmpty()) {
                        Text(importStatusMessage, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (importCodeText.isNotBlank()) {
                        val success = viewModel.importBackupCode(importCodeText)
                        importStatusMessage = if (success) "Данные успешно импортированы!" else "Ошибка импорта кода"
                    }
                }) { Text("Импортировать") }
            },
            dismissButton = { TextButton(onClick = { showImportCodeDialog = false }) { Text("Отмена") } }
        )
    }

    // App QR Dialog
    if (showAppQrDialog) {
        val appQrBmp = remember { QrBarcodeUtil.generateQrBitmap("https://atlassklad.app/download") }
        AlertDialog(
            onDismissRequest = { showAppQrDialog = false },
            title = { Text("АтласСклад — QR Приложения", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    appQrBmp?.let { Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(200.dp)) }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Отсканируйте QR для загрузки приложения сотрудникам")
                }
            },
            confirmButton = { TextButton(onClick = { showAppQrDialog = false }) { Text("Закрыть") } }
        )
    }

    // Reset Data Confirmation Dialog
    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Очистить все данные?", fontWeight = FontWeight.Bold) },
            text = { Text("Все товары, чеки, расписки и контракты профиля '${viewModel.activeProfile.name}' будут безвозвратно удалены!") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllProfileData()
                        showResetConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Да, очистить") }
            },
            dismissButton = { TextButton(onClick = { showResetConfirmDialog = false }) { Text("Отмена") } }
        )
    }
}
