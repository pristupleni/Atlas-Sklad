package com.atlassklad.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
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
import com.atlassklad.app.data.model.Product
import com.atlassklad.app.data.model.Sale
import com.atlassklad.app.data.model.SaleItem
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.util.CurrencyUtil
import com.atlassklad.app.util.PdfUtil
import com.atlassklad.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0 = Новый чек, 1 = История чеков

    // Cart State
    val cartItems = remember { mutableStateListOf<SaleItem>() }
    var selectedCustomer by remember { mutableStateOf(viewModel.contacts.firstOrNull()?.name ?: "Розничный покупатель") }
    var discountPercent by remember { mutableStateOf("0") }
    var paymentMethod by remember { mutableStateOf("Наличные") } // Наличные, Карта, Перевод, В долг

    // Dialogs
    var showAddContactDialog by remember { mutableStateOf(false) }
    var showAddProductModal by remember { mutableStateOf(false) }

    val rawTotal = cartItems.sumOf { it.price * it.quantity }
    val disc = (discountPercent.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
    val finalTotal = rawTotal * (1 - disc / 100.0)

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("Новый чек / Оплата", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("История продаж (${viewModel.sales.size})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
        }

        if (selectedTab == 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Customer Selector Row + Quick Add Contact Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SpacingXS)
                ) {
                    OutlinedTextField(
                        value = selectedCustomer,
                        onValueChange = { selectedCustomer = it },
                        label = { Text("Покупатель") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    IconButton(
                        onClick = { showAddContactDialog = true },
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(RadiusM))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Добавить контакта", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(modifier = Modifier.height(SpacingM))

                // Cart Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Корзина товаров (${cartItems.size})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Button(onClick = { showAddProductModal = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(SpacingXS))
                        Text("+ Товар")
                    }
                }

                Spacer(modifier = Modifier.height(SpacingXS))

                // Cart Items List
                if (cartItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Корзина пуста", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(SpacingXS))
                            OutlinedButton(onClick = { showAddProductModal = true }) {
                                Text("Выбрать товар из склада")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(SpacingXS)
                    ) {
                        items(cartItems) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(RadiusM)
                            ) {
                                Row(
                                    modifier = Modifier.padding(SpacingM),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.productName, fontWeight = FontWeight.Bold)
                                        Text("${item.quantity} ${item.unit} x ${CurrencyUtil.format(item.price, viewModel.activeCurrency)}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(
                                        CurrencyUtil.format(item.price * item.quantity, viewModel.activeCurrency),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(onClick = { cartItems.remove(item) }) {
                                        Icon(Icons.Default.Close, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SpacingM))

                // Discount & Payment Method Controls
                Surface(
                    shape = RoundedCornerShape(RadiusM),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(SpacingM)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Скидка %:", fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = discountPercent,
                                onValueChange = { discountPercent = it },
                                modifier = Modifier.width(80.dp),
                                singleLine = true
                            )
                        }
                        Spacer(modifier = Modifier.height(SpacingXS))
                        Text("Способ оплаты:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(SpacingXS)) {
                            listOf("Наличные", "Карта", "Перевод", "В долг").forEach { mode ->
                                FilterChip(
                                    selected = paymentMethod == mode,
                                    onClick = { paymentMethod = mode },
                                    label = { Text(mode, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SpacingM))

                // Total Amount and Checkout Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Итого к оплате:", style = MaterialTheme.typography.labelMedium)
                        Text(
                            CurrencyUtil.format(finalTotal, viewModel.activeCurrency),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        )
                    }

                    Button(
                        onClick = {
                            if (cartItems.isNotEmpty()) {
                                val sale = Sale(
                                    id = UUID.randomUUID().toString(),
                                    profileId = viewModel.activeProfile.id,
                                    customerId = UUID.randomUUID().toString(),
                                    customerName = selectedCustomer.ifBlank { "Розничный покупатель" },
                                    items = cartItems.toList(),
                                    totalAmount = rawTotal,
                                    discountPercent = disc,
                                    finalAmount = finalTotal,
                                    paymentMethod = paymentMethod
                                )
                                viewModel.addSale(sale)
                                cartItems.clear()
                                selectedTab = 1 // Switch to history
                            }
                        },
                        enabled = cartItems.isNotEmpty(),
                        modifier = Modifier
                            .height(50.dp)
                            .width(160.dp),
                        shape = RoundedCornerShape(RadiusM)
                    ) {
                        Text("Провести чек", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Receipt History List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(SpacingM),
                verticalArrangement = Arrangement.spacedBy(SpacingM)
            ) {
                items(viewModel.sales) { sale ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(RadiusL)
                    ) {
                        Column(modifier = Modifier.padding(SpacingM)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Чек №${sale.id.takeLast(6)}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Surface(
                                    shape = RoundedCornerShape(SpacingXS),
                                    color = if (sale.isReturned) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = if (sale.isReturned) "ВОЗВРАТ" else sale.paymentMethod,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text("Покупатель: ${sale.customerName}", style = MaterialTheme.typography.bodySmall)
                            Text("Товары: ${sale.items.joinToString { "${it.productName} (${it.quantity} ${it.unit})" }}", style = MaterialTheme.typography.bodySmall)

                            Spacer(modifier = Modifier.height(SpacingS))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    CurrencyUtil.format(sale.finalAmount, viewModel.activeCurrency),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Row {
                                    // Print PDF invoice button
                                    IconButton(onClick = {
                                        val content = "ЧЕК ПРОДАЖИ №${sale.id.takeLast(6)}\n" +
                                                "Дата: ${SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(sale.timestamp))}\n" +
                                                "Покупатель: ${sale.customerName}\n" +
                                                "Оплата: ${sale.paymentMethod}\n\n" +
                                                "ТОВАРЫ:\n" +
                                                sale.items.joinToString("\n") { "- ${it.productName}: ${it.quantity} ${it.unit} x ${it.price} = ${it.quantity * it.price} KGS" } +
                                                "\n\nИтого: ${sale.finalAmount} KGS"
                                        PdfUtil.printOrSharePdf(context, "Накладная_${sale.id.takeLast(6)}", content)
                                    }) {
                                        Icon(Icons.Default.Print, contentDescription = "Печать", tint = MaterialTheme.colorScheme.primary)
                                    }

                                    if (!sale.isReturned) {
                                        IconButton(onClick = { viewModel.returnSale(sale.id) }) {
                                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Возврат", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal to pick products from warehouse into cart
    if (showAddProductModal) {
        AlertDialog(
            onDismissRequest = { showAddProductModal = false },
            title = { Text("Выберите товар", fontWeight = FontWeight.Bold) },
            text = {
                if (viewModel.products.isEmpty()) {
                    Text("На складе пока нет товаров.")
                } else {
                    LazyColumn(
                        modifier = Modifier.height(280.dp),
                        verticalArrangement = Arrangement.spacedBy(SpacingXS)
                    ) {
                        items(viewModel.products) { p ->
                            Surface(
                                shape = RoundedCornerShape(SpacingXS),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        cartItems.add(
                                            SaleItem(
                                                productId = p.id,
                                                productName = p.name,
                                                quantity = 1.0,
                                                price = p.price,
                                                unit = p.unit
                                            )
                                        )
                                        showAddProductModal = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(SpacingM),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(p.name, fontWeight = FontWeight.Bold)
                                    Text("${CurrencyUtil.format(p.price, viewModel.activeCurrency)} (${p.quantity} ${p.unit})")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAddProductModal = false }) { Text("Закрыть") } }
        )
    }

    // Modal to add a new Contact
    if (showAddContactDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddContactDialog = false },
            title = { Text("+ Новый контакт", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(SpacingXS)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Имя покупателя") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Телефон") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        val c = Contact(
                            id = UUID.randomUUID().toString(),
                            profileId = viewModel.activeProfile.id,
                            name = name,
                            phone = phone,
                            type = "Покупатель"
                        )
                        viewModel.saveContact(c)
                        selectedCustomer = name
                        showAddContactDialog = false
                    }
                }) { Text("Сохранить") }
            },
            dismissButton = { TextButton(onClick = { showAddContactDialog = false }) { Text("Отмена") } }
        )
    }
}
