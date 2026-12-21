package com.atlassklad.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.atlassklad.app.data.model.Debt
import com.atlassklad.app.data.model.Document
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.util.CurrencyUtil
import com.atlassklad.app.util.PdfUtil
import com.atlassklad.app.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtsScreen(
    viewModel: AppViewModel
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0 = Мне должны, 1 = Я должен

    var payingDebt by remember { mutableStateOf<Debt?>(null) }
    var payAmountText by remember { mutableStateOf("") }

    val filteredDebts = viewModel.debts.filter {
        if (selectedTab == 0) it.isOwedToMe else !it.isOwedToMe
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("Мне должны (${viewModel.debts.count { it.isOwedToMe }})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("Я должен (${viewModel.debts.count { !it.isOwedToMe }})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
        }

        if (filteredDebts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("В этом разделе записей нет", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(SpacingM),
                verticalArrangement = Arrangement.spacedBy(SpacingM)
            ) {
                items(filteredDebts) { debt ->
                    val remaining = debt.amount - debt.paidAmount
                    val isPaid = remaining <= 0

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(RadiusL)
                    ) {
                        Column(modifier = Modifier.padding(SpacingM)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(debt.personName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Surface(
                                    shape = RoundedCornerShape(SpacingXS),
                                    color = if (isPaid) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                                ) {
                                    Text(
                                        text = if (isPaid) "ПОГАШЕНО" else "Остаток: ${CurrencyUtil.format(remaining, viewModel.activeCurrency)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text("Срок возврата: ${debt.dueDate.ifBlank { "Без срока" }}", style = MaterialTheme.typography.bodySmall)
                            Text("Всего долг: ${CurrencyUtil.format(debt.amount, viewModel.activeCurrency)} | Внесено: ${CurrencyUtil.format(debt.paidAmount, viewModel.activeCurrency)}", style = MaterialTheme.typography.bodySmall)

                            Spacer(modifier = Modifier.height(SpacingS))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Create Receipt Document
                                OutlinedButton(onClick = {
                                    val receiptContent = "РАСПИСКА ОБ ОБЯЗАТЕЛЬСТВЕ\n" +
                                            "Контрагент: ${debt.personName}\n" +
                                            "Сумма: ${debt.amount} KGS\n" +
                                            "Срок возврата: ${debt.dueDate}\n" +
                                            "Описание: ${debt.description}\n" +
                                            "Статус: Внесено ${debt.paidAmount} KGS, остаток ${remaining} KGS"

                                    val doc = Document(
                                        id = UUID.randomUUID().toString(),
                                        profileId = viewModel.activeProfile.id,
                                        title = "Расписка: ${debt.personName}",
                                        type = "Расписка",
                                        content = receiptContent,
                                        date = "Сегодня"
                                    )
                                    viewModel.addDocument(doc)
                                    PdfUtil.printOrSharePdf(context, "Расписка_${debt.personName}", receiptContent)
                                }) {
                                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(SpacingXS))
                                    Text("Расписка")
                                }

                                Spacer(modifier = Modifier.width(SpacingS))

                                if (!isPaid) {
                                    Button(onClick = {
                                        payingDebt = debt
                                        payAmountText = remaining.toInt().toString()
                                    }) {
                                        Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(SpacingXS))
                                        Text("Внести платёж")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Payment Dialog
    payingDebt?.let { d ->
        AlertDialog(
            onDismissRequest = { payingDebt = null },
            title = { Text("Внесение оплаты: ${d.personName}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(SpacingXS)) {
                    Text("Остаток по долгу: ${d.amount - d.paidAmount} KGS")
                    OutlinedTextField(
                        value = payAmountText,
                        onValueChange = { payAmountText = it },
                        label = { Text("Сумма платежа (KGS)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val p = payAmountText.toDoubleOrNull() ?: 0.0
                    if (p > 0) {
                        viewModel.payDebt(d.id, p)
                        payingDebt = null
                    }
                }) { Text("Внести") }
            },
            dismissButton = { TextButton(onClick = { payingDebt = null }) { Text("Отмена") } }
        )
    }
}
