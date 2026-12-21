package com.atlassklad.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlassklad.app.data.model.Contact
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.ui.components.DemoDataBanner
import com.atlassklad.app.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTypeFilter by remember { mutableStateOf("Все") } // Все, Покупатель, Поставщик, Партнер
    var showContactDialog by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<Contact?>(null) }

    val filteredContacts = viewModel.contacts.filter {
        selectedTypeFilter == "Все" || it.type == selectedTypeFilter
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Контакты", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
            Button(
                onClick = {
                    editingContact = null
                    showContactDialog = true
                },
                shape = RoundedCornerShape(RadiusM)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(SpacingXS))
                Text("Контакт")
            }
        }

        Spacer(modifier = Modifier.height(SpacingM))

        // Type Filter Chips
        Row(horizontalArrangement = Arrangement.spacedBy(SpacingXS)) {
            listOf("Все", "Покупатель", "Поставщик", "Партнер").forEach { type ->
                FilterChip(
                    selected = selectedTypeFilter == type,
                    onClick = { selectedTypeFilter = type },
                    label = { Text(type) }
                )
            }
        }

        if (viewModel.demoDataEnabled) {
            DemoDataBanner(onRemoveDemoData = { viewModel.toggleDemoData(false) })
        }

        Spacer(modifier = Modifier.height(SpacingM))

        if (filteredContacts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Список контактов пуст", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(SpacingM)
            ) {
                items(filteredContacts) { contact ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(RadiusL)
                    ) {
                        Column(modifier = Modifier.padding(SpacingM)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        contact.name.take(1).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }

                                Spacer(modifier = Modifier.width(SpacingM))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(contact.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                    Text(contact.phone.ifBlank { "Телефон не указан" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                Surface(
                                    shape = RoundedCornerShape(SpacingXS),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        contact.type,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(SpacingM))

                            // Action Shortcuts: Call, Chat, Telegram, WhatsApp
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                // Phone Call
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phone}"))
                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(SpacingXS))
                                    Text("Звонок", fontSize = 11.sp)
                                }

                                // Open Chat
                                Button(
                                    onClick = { onNavigate("chats") },
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(SpacingXS))
                                    Text("Чат", fontSize = 11.sp)
                                }

                                // Telegram
                                IconButton(onClick = {
                                    val tgUser = contact.telegram.removePrefix("@")
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/$tgUser"))
                                    context.startActivity(intent)
                                }) {
                                    Icon(Icons.Default.Send, contentDescription = "Telegram", tint = Color(0xFF0088CC))
                                }

                                // WhatsApp
                                IconButton(onClick = {
                                    val cleanPhone = contact.phone.replace(Regex("[^0-9]"), "")
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$cleanPhone"))
                                    context.startActivity(intent)
                                }) {
                                    Icon(Icons.Default.Call, contentDescription = "WhatsApp", tint = Color(0xFF25D366))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showContactDialog) {
        ContactEditorDialog(
            initialContact = editingContact,
            onSave = { c ->
                viewModel.saveContact(c)
                showContactDialog = false
            },
            onDismiss = { showContactDialog = false }
        )
    }
}

@Composable
private fun ContactEditorDialog(
    initialContact: Contact?,
    onSave: (Contact) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialContact?.name ?: "") }
    var phone by remember { mutableStateOf(initialContact?.phone ?: "") }
    var type by remember { mutableStateOf(initialContact?.type ?: "Покупатель") }
    var tg by remember { mutableStateOf(initialContact?.telegram ?: "") }
    var wa by remember { mutableStateOf(initialContact?.whatsapp ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialContact == null) "Добавить контакт" else "Изменить контакт", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(SpacingXS)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Имя / Компания *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Номер телефона *") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(SpacingXS)) {
                    listOf("Покупатель", "Поставщик", "Партнер").forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t, fontSize = 11.sp) })
                    }
                }
                OutlinedTextField(value = tg, onValueChange = { tg = it }, label = { Text("Telegram (username)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = wa, onValueChange = { wa = it }, label = { Text("WhatsApp (номер)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank() && phone.isNotBlank()) {
                    onSave(
                        Contact(
                            id = initialContact?.id ?: UUID.randomUUID().toString(),
                            profileId = initialContact?.profileId ?: "",
                            name = name,
                            phone = phone,
                            type = type,
                            telegram = tg,
                            whatsapp = wa
                        )
                    )
                }
            }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
