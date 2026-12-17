package com.atlassklad.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlassklad.app.data.model.Expense
import com.atlassklad.app.data.model.Goal
import com.atlassklad.app.data.model.Product
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.ui.components.DemoDataBanner
import com.atlassklad.app.util.CurrencyUtil
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit
) {
    var chartDays by remember { mutableStateOf(7) } // 7, 14, 30 days
    var selectedMonth by remember { mutableStateOf("Текущий месяц") }

    // Dialog states for quick buttons
    var showAddProductDialog by remember { mutableStateOf(false) }
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var showAddDebtDialog by remember { mutableStateOf(false) }
    var showAddGoalDialog by remember { mutableStateOf(false) }

    // Collapsible states
    var expensesExpanded by remember { mutableStateOf(false) }
    var zonesExpanded by remember { mutableStateOf(false) }
    var goalsExpanded by remember { mutableStateOf(false) }

    // Financial calculations
    val totalTurnoverKgs = viewModel.sales.filterNot { it.isReturned }.sumOf { it.finalAmount }
    val totalExpensesKgs = viewModel.expenses.sumOf { it.amount }
    val totalProfitKgs = totalTurnoverKgs - totalExpensesKgs
    val totalDebtsKgs = viewModel.debts.sumOf { it.amount - it.paidAmount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Demo Data Banner
        if (viewModel.demoDataEnabled) {
            DemoDataBanner(onRemoveDemoData = { viewModel.toggleDemoData(false) })
        }

        // Header & Month Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Сводка показателей",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            AssistChip(
                onClick = { /* Select month */ },
                label = { Text(selectedMonth) },
                leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
        }

        // 4 Key Summary Metric Cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                title = "Оборот",
                value = CurrencyUtil.format(totalTurnoverKgs, viewModel.activeCurrency),
                icon = Icons.Default.TrendingUp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Расходы",
                value = CurrencyUtil.format(totalExpensesKgs, viewModel.activeCurrency),
                icon = Icons.Default.TrendingDown,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                title = "Чистая прибыль",
                value = CurrencyUtil.format(totalProfitKgs, viewModel.activeCurrency),
                icon = Icons.Default.AttachMoney,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Долги",
                value = CurrencyUtil.format(totalDebtsKgs, viewModel.activeCurrency),
                icon = Icons.Default.AccountBalanceWallet,
                color = Color(0xFFEAB308), // Amber
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 5 Quick Action Buttons
        Text(
            text = "Быстрые операции",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            QuickActionButton("+ Товар", Icons.Default.AddBox) { showAddProductDialog = true }
            QuickActionButton("+ Чек", Icons.Default.PointOfSale) { onNavigate("sales") }
            QuickActionButton("+ Расход", Icons.Default.RemoveCircleOutline) { showAddExpenseDialog = true }
            QuickActionButton("+ Долг", Icons.Default.ReceiptLong) { showAddDebtDialog = true }
            QuickActionButton("+ Цель", Icons.Default.Flag) { showAddGoalDialog = true }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3 Module Shortcut Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onNavigate("auto_purchase") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Автозакуп", fontSize = 12.sp)
            }
            Button(
                onClick = { viewModel.showQrScanner = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("QR-скан", fontSize = 12.sp)
            }
            Button(
                onClick = { onNavigate("qr_database") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("База QR", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Chart Section (Revenue & Profit over 7/14/30 days)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Динамика выручки и прибыли",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(7, 14, 30).forEach { days ->
                            FilterChip(
                                selected = chartDays == days,
                                onClick = { chartDays = days },
                                label = { Text("$days дн") }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Custom Compose Canvas Chart
                RevenueProfitCanvasChart(
                    days = chartDays,
                    sales = viewModel.sales,
                    expenses = viewModel.expenses
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Выручка", fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.secondary, CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Чистая прибыль", fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Collapsible Block 1: Expenses breakdown
        CollapsibleCard(
            title = "Раскрыть структуру расходов (${viewModel.expenses.size})",
            expanded = expensesExpanded,
            onToggle = { expensesExpanded = !expensesExpanded }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                viewModel.expenses.forEach { exp ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${exp.category}: ${exp.description}", style = MaterialTheme.typography.bodySmall)
                        Text(CurrencyUtil.format(exp.amount, viewModel.activeCurrency), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Collapsible Block 2: Warehouse Zones
        CollapsibleCard(
            title = "Обзор зон склада",
            expanded = zonesExpanded,
            onToggle = { zonesExpanded = !zonesExpanded }
        ) {
            val zones = viewModel.products.groupBy { it.zone }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                zones.forEach { (zoneName, prods) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(zoneName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text("${prods.size} товаров (${prods.sumOf { it.quantity }.toInt()} ед)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Collapsible Block 3: Goals progress
        CollapsibleCard(
            title = "Прогресс финансовых целей (${viewModel.goals.size})",
            expanded = goalsExpanded,
            onToggle = { goalsExpanded = !goalsExpanded }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                viewModel.goals.forEach { goal ->
                    val progress = (goal.currentAmount / goal.targetAmount.coerceAtLeast(1.0)).coerceIn(0.0, 1.0).toFloat()
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(goal.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }
        }
    }

    // --- DIALOGS FOR QUICK BUTTONS ---
    if (showAddProductDialog) {
        QuickAddProductDialog(viewModel = viewModel, onDismiss = { showAddProductDialog = false })
    }
    if (showAddExpenseDialog) {
        QuickAddExpenseDialog(viewModel = viewModel, onDismiss = { showAddExpenseDialog = false })
    }
    if (showAddDebtDialog) {
        QuickAddDebtDialog(viewModel = viewModel, onDismiss = { showAddDebtDialog = false })
    }
    if (showAddGoalDialog) {
        QuickAddGoalDialog(viewModel = viewModel, onDismiss = { showAddGoalDialog = false })
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color, maxLines = 1)
        }
    }
}

@Composable
private fun RowScope.QuickActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier
            .weight(1f)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1)
        }
    }
}

@Composable
private fun CollapsibleCard(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
            }
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun RevenueProfitCanvasChart(
    days: Int,
    sales: List<com.atlassklad.app.data.model.Sale>,
    expenses: List<Expense>
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        val width = size.width
        val height = size.height

        // Draw background grid lines
        for (i in 1..4) {
            val y = height * (i / 4f)
            drawLine(gridColor, start = Offset(0f, y), end = Offset(width, y), strokeWidth = 1.dp.toPx())
        }

        // Dummy data points for graph demo
        val pointsCount = days
        val revenuePoints = List(pointsCount) { idx -> (1000..5000).random().toFloat() }
        val profitPoints = revenuePoints.map { it * 0.4f }

        val maxVal = (revenuePoints.maxOrNull() ?: 5000f).coerceAtLeast(100f)

        // Draw Revenue Line
        val revPath = Path()
        revenuePoints.forEachIndexed { i, valY ->
            val x = width * (i.toFloat() / (pointsCount - 1).coerceAtLeast(1))
            val y = height - (height * (valY / maxVal))
            if (i == 0) revPath.moveTo(x, y) else revPath.lineTo(x, y)
        }
        drawPath(revPath, color = primaryColor, style = Stroke(width = 3.dp.toPx()))

        // Draw Profit Line
        val profPath = Path()
        profitPoints.forEachIndexed { i, valY ->
            val x = width * (i.toFloat() / (pointsCount - 1).coerceAtLeast(1))
            val y = height - (height * (valY / maxVal))
            if (i == 0) profPath.moveTo(x, y) else profPath.lineTo(x, y)
        }
        drawPath(profPath, color = secondaryColor, style = Stroke(width = 2.dp.toPx()))
    }
}

// Dialog Helpers for Quick Buttons
@Composable
private fun QuickAddProductDialog(viewModel: AppViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("10") }
    var price by remember { mutableStateOf("1000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("+ Быстро добавить товар", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Название товара") })
                OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Количество") })
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Цена (KGS)") })
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    viewModel.saveProduct(
                        Product(
                            id = UUID.randomUUID().toString(),
                            profileId = viewModel.activeProfile.id,
                            name = name,
                            quantity = qty.toDoubleOrNull() ?: 1.0,
                            price = price.toDoubleOrNull() ?: 0.0
                        )
                    )
                    onDismiss()
                }
            }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun QuickAddExpenseDialog(viewModel: AppViewModel, onDismiss: () -> Unit) {
    var category by remember { mutableStateOf("Прочее") }
    var amount by remember { mutableStateOf("1000") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("+ Добавить расход", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Категория (Аренда/Зарплата/Логистика)") })
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Сумма (KGS)") })
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Описание") })
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amount.toDoubleOrNull() ?: 0.0
                if (amt > 0) {
                    viewModel.addExpense(
                        Expense(
                            id = UUID.randomUUID().toString(),
                            profileId = viewModel.activeProfile.id,
                            category = category,
                            amount = amt,
                            description = desc,
                            date = "Текущая дата"
                        )
                    )
                    onDismiss()
                }
            }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun QuickAddDebtDialog(viewModel: AppViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("5000") }
    var isOwedToMe by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("+ Запись долга", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("ФИО / Контрагент") })
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Сумма (KGS)") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = isOwedToMe, onClick = { isOwedToMe = true })
                    Text("Мне должны", modifier = Modifier.clickable { isOwedToMe = true })
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(selected = !isOwedToMe, onClick = { isOwedToMe = false })
                    Text("Я должен", modifier = Modifier.clickable { isOwedToMe = false })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amount.toDoubleOrNull() ?: 0.0
                if (name.isNotBlank() && amt > 0) {
                    viewModel.addDebt(
                        com.atlassklad.app.data.model.Debt(
                            id = UUID.randomUUID().toString(),
                            profileId = viewModel.activeProfile.id,
                            personName = name,
                            amount = amt,
                            isOwedToMe = isOwedToMe
                        )
                    )
                    onDismiss()
                }
            }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun QuickAddGoalDialog(viewModel: AppViewModel, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("100000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("+ Создать цель", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Название цели") })
                OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Целевая сумма (KGS)") })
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
                            category = "Закупка",
                            targetAmount = tgt
                        )
                    )
                    onDismiss()
                }
            }) { Text("Создать") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
