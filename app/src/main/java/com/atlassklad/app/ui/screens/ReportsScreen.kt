package com.atlassklad.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.util.CsvUtil
import com.atlassklad.app.util.CurrencyUtil

@Composable
fun ReportsScreen(
    viewModel: AppViewModel
) {
    val context = LocalContext.current

    val totalRevenue = viewModel.sales.filterNot { it.isReturned }.sumOf { it.finalAmount }
    val totalExpenses = viewModel.expenses.sumOf { it.amount }
    val netProfit = totalRevenue - totalExpenses
    val marginPercent = if (totalRevenue > 0) (netProfit / totalRevenue * 100) else 0.0

    // ABC Analysis Data Calculation
    val revenueMap = remember(viewModel.sales) {
        val map = mutableMapOf<String, Double>()
        viewModel.sales.filterNot { it.isReturned }.forEach { sale ->
            sale.items.forEach { item ->
                val current = map.getOrDefault(item.productId, 0.0)
                map[item.productId] = current + (item.price * item.quantity)
            }
        }
        map
    }

    val totalRevForAbc = revenueMap.values.sum().coerceAtLeast(1.0)
    val sortedProducts = viewModel.products.sortedByDescending { revenueMap[it.id] ?: 0.0 }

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
            Text("Финансовые отчеты", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Button(
                onClick = {
                    val file = CsvUtil.exportAbcAnalysisCsv(context, viewModel.products, viewModel.sales)
                    CsvUtil.shareCsvFile(context, file, "Отчет ABC анализа")
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Экспорт CSV (BOM)")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Summary Performance Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Ключевые результаты", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer))
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Выручка:", style = MaterialTheme.typography.bodyMedium)
                    Text(CurrencyUtil.format(totalRevenue, viewModel.activeCurrency), fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Расходы:", style = MaterialTheme.typography.bodyMedium)
                    Text(CurrencyUtil.format(totalExpenses, viewModel.activeCurrency), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Чистая прибыль:", style = MaterialTheme.typography.bodyMedium)
                    Text(CurrencyUtil.format(netProfit, viewModel.activeCurrency), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Маржинальность %:", style = MaterialTheme.typography.bodyMedium)
                    Text("%.1f %%".format(marginPercent), fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("ABC-Анализ товаров", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        Text("Группа A (80% выручки), B (15%), C (5%)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(8.dp))

        var cum = 0.0
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sortedProducts) { prod ->
                val rev = revenueMap[prod.id] ?: 0.0
                cum += rev
                val share = cum / totalRevForAbc

                val (catName, catColor) = when {
                    share <= 0.80 -> "Группа A" to MaterialTheme.colorScheme.primary
                    share <= 0.95 -> "Группа B" to MaterialTheme.colorScheme.secondary
                    else -> "Группа C" to MaterialTheme.colorScheme.error
                }

                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, fontWeight = FontWeight.Bold)
                            Text("Выручка: ${CurrencyUtil.format(rev, viewModel.activeCurrency)}", style = MaterialTheme.typography.bodySmall)
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = catColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                catName,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = catColor),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
