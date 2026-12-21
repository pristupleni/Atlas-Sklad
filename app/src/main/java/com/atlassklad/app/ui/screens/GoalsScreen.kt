package com.atlassklad.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.atlassklad.app.data.model.Goal
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.util.CurrencyUtil
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    viewModel: AppViewModel
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var depositGoalItem by remember { mutableStateOf<Goal?>(null) }
    var depositAmountText by remember { mutableStateOf("5000") }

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
            Text("Финансовые цели", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Button(
                onClick = { showCreateDialog = true },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Цель")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (viewModel.goals.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Финансовые цели пока не созданы", fontWeight = FontWeight.Bold)
                    Text("Создайте цель на закупку оборудования или резерв.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(viewModel.goals) { goal ->
                    val progress = (goal.currentAmount / goal.targetAmount.coerceAtLeast(1.0)).coerceIn(0.0, 1.0).toFloat()

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(goal.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                    Text("Категория: ${goal.category} | Срок: ${goal.deadline.ifBlank { "Без срока" }}", style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { viewModel.deleteGoal(goal.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Собрано: ${CurrencyUtil.format(goal.currentAmount, viewModel.activeCurrency)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("Цель: ${CurrencyUtil.format(goal.targetAmount, viewModel.activeCurrency)}", fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = { depositGoalItem = goal },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Пополнить цель (+ KGS)")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Закупка") }
        var target by remember { mutableStateOf("100000") }
        var deadline by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Создать финансовую цель", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Название цели *") })
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Закупка", "Оборудование", "Резерв", "Расширение").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c, fontSize = 10.sp) })
                        }
                    }
                    OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Целевая сумма (KGS) *") })
                    OutlinedTextField(value = deadline, onValueChange = { deadline = it }, label = { Text("Срок (напр. 31.12.2025)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val tgt = target.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && tgt > 0) {
                        viewModel.saveGoal(
                            Goal(
                                id = UUID.randomUUID().toString(),
                                profileId = viewModel.activeProfile.id,
                                title = title,
                                category = category,
                                targetAmount = tgt,
                                deadline = deadline
                            )
                        )
                        showCreateDialog = false
                    }
                }) { Text("Создать") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Отмена") } }
        )
    }

    depositGoalItem?.let { goal ->
        AlertDialog(
            onDismissRequest = { depositGoalItem = null },
            title = { Text("Пополнение цели: ${goal.title}", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = depositAmountText,
                    onValueChange = { depositAmountText = it },
                    label = { Text("Сумма пополнения (KGS)") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    val amt = depositAmountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0) {
                        viewModel.depositGoal(goal.id, amt)
                        depositGoalItem = null
                    }
                }) { Text("Внести") }
            },
            dismissButton = { TextButton(onClick = { depositGoalItem = null }) { Text("Отмена") } }
        )
    }
}
