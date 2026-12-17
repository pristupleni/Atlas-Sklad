package com.atlassklad.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.atlassklad.app.data.model.Document
import com.atlassklad.app.data.model.Product
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.util.CurrencyUtil
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AutoPurchaseScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit
) {
    // Low stock items: quantity <= minStock
    val lowStockProducts = viewModel.products.filter { it.quantity <= it.minStock }
    val groupedBySupplier = lowStockProducts.groupBy { it.supplier }

    var createdMessage by remember { mutableStateOf("") }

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
            Text("Автоматический закуп", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (lowStockProducts.isEmpty()) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
            ) {
                Text(
                    text = "${lowStockProducts.size} позиций требуют закупа",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (createdMessage.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Text(createdMessage, modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
        }

        if (lowStockProducts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Все товары в достаточном количестве!", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    Text("Минимальные остатки под контролем.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(groupedBySupplier.keys.toList()) { supplierName ->
                    val products = groupedBySupplier[supplierName] ?: emptyList()
                    val totalOrderSum = products.sumOf { (it.minStock * 2 - it.quantity).coerceAtLeast(1.0) * if (it.buyPrice > 0) it.buyPrice else it.price * 0.6 }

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
                                Text(supplierName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text(
                                    CurrencyUtil.format(totalOrderSum, viewModel.activeCurrency),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            products.forEach { prod ->
                                val recommendQty = (prod.minStock * 2 - prod.quantity).coerceAtLeast(1.0).toInt()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${prod.name} (остаток: ${prod.quantity} ${prod.unit})", style = MaterialTheme.typography.bodySmall)
                                    Text("Заказать: $recommendQty ${prod.unit}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.error)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = {
                                    val docContent = "ЗАЯВКА НА АВТОЗАКУП\n" +
                                            "Поставщик: $supplierName\n" +
                                            "Дата: ${SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())}\n\n" +
                                            "Позиции к докупке:\n" +
                                            products.joinToString("\n") { "- ${it.name}: ${(it.minStock * 2 - it.quantity).toInt()} ${it.unit}" } +
                                            "\n\nПредполагаемая сумма закупки: $totalOrderSum KGS"

                                    val doc = Document(
                                        id = UUID.randomUUID().toString(),
                                        profileId = viewModel.activeProfile.id,
                                        title = "Заявка $supplierName",
                                        type = "Заявка",
                                        content = docContent,
                                        date = "Сегодня"
                                    )
                                    viewModel.addDocument(doc)
                                    createdMessage = "Заявка для $supplierName успешно сохранена в Документах!"
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Сформировать заявку в Документах")
                            }
                        }
                    }
                }
            }
        }
    }
}
