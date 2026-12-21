package com.atlassklad.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlassklad.app.data.model.Product
import com.atlassklad.app.data.model.Revision
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.ui.components.DemoDataBanner
import com.atlassklad.app.util.CurrencyUtil
import com.atlassklad.app.util.QrBarcodeUtil
import com.atlassklad.app.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarehouseScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Склад, 1 = Ревизия

    // Dialog states
    var showProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var qrDialogProduct by remember { mutableStateOf<Product?>(null) }
    var restockProduct by remember { mutableStateOf<Product?>(null) }
    var restockAddQty by remember { mutableStateOf("10") }

    // Pre-filled QR code when scanned
    var prefilledQrCode by remember { mutableStateOf("") }

    // Filter products
    val filteredProducts = viewModel.products.filter { p ->
        p.name.contains(searchQuery, ignoreCase = true) ||
                p.sku.contains(searchQuery, ignoreCase = true) ||
                p.qrCode.contains(searchQuery, ignoreCase = true)
    }

Column(modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
        ) {
            // Tab Row (Склад vs Ревизия)
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                    Text("Товары и остатки (${filteredProducts.size})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                    Text("Ревизия по зонам", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                }
            }

            if (viewModel.demoDataEnabled) {
                DemoDataBanner(onRemoveDemoData = { viewModel.toggleDemoData(false) })
            }

            if (selectedTab == 0) {
                // Search Bar & Action Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Поиск...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier
                            .width(220.dp)
                            .height(44.dp),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                    )

                    // QR Scan Button
                    IconButton(
                        onClick = {
                            viewModel.scannedQrCodeResult = null
                            viewModel.showQrScanner = true
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "QR Сканер", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }

                    // Add Product Button
                    if (viewModel.canManageProducts()) {
                        Button(
                            onClick = {
                                editingProduct = null
                                prefilledQrCode = ""
                                showProductDialog = true
                            },
                            modifier = Modifier.height(44.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Товар", fontSize = 14.sp)
                        }
                    }
                }

            // Products List
            if (filteredProducts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Товары не найдены", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredProducts) { product ->
                        ProductItemCard(
                            product = product,
                            currency = viewModel.activeCurrency,
                            canManage = viewModel.canManageProducts(),
                            onEdit = {
                                editingProduct = product
                                showProductDialog = true
                            },
                            onDelete = { viewModel.deleteProduct(product.id) },
                            onShowQr = { qrDialogProduct = product },
                            onRestock = { restockProduct = product }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        } else {
            // "Ревизия" Mode Screen
            RevisionScreen(viewModel = viewModel)
        }
    }

    // Handle scanned QR code result
    LaunchedEffect(viewModel.scannedQrCodeResult) {
        val code = viewModel.scannedQrCodeResult
        if (!code.isNull_or_blank_safe()) {
            val match = viewModel.products.find { it.qrCode == code || it.sku == code }
            if (match != null) {
                // If product found, open quick restock
                restockProduct = match
            } else {
                // If new product, prefill QR in creation dialog
                prefilledQrCode = code!!
                editingProduct = null
                showProductDialog = true
            }
            viewModel.scannedQrCodeResult = null
        }
    }

    // Product Add/Edit Dialog
    if (showProductDialog) {
        ProductEditorDialog(
            initialProduct = editingProduct,
            initialQr = prefilledQrCode,
            onSave = { prod ->
                viewModel.saveProduct(prod)
                showProductDialog = false
            },
            onDismiss = { showProductDialog = false }
        )
    }

    // Product QR Code View Dialog
    qrDialogProduct?.let { prod ->
        ProductQrViewDialog(product = prod, onDismiss = { qrDialogProduct = null })
    }

    // Quick Restock Dialog
    restockProduct?.let { prod ->
        AlertDialog(
            onDismissRequest = { restockProduct = null },
            title = { Text("Пополнение товара: ${prod.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Текущий остаток: ${prod.quantity} ${prod.unit}")
                    OutlinedTextField(
                        value = restockAddQty,
                        onValueChange = { restockAddQty = it },
                        label = { Text("Добавить количество") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val add = restockAddQty.toDoubleOrNull() ?: 0.0
                    if (add > 0) {
                        viewModel.saveProduct(prod.copy(quantity = prod.quantity + add))
                        restockProduct = null
                    }
                }) { Text("Пополнить") }
            },
            dismissButton = { TextButton(onClick = { restockProduct = null }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun ProductItemCard(
    product: Product,
    currency: String,
    canManage: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onShowQr: () -> Unit,
    onRestock: () -> Unit
) {
    val isLowStock = product.quantity <= product.minStock

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(RadiusM)
    ) {
        Column(modifier = Modifier.padding(SpacingM)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Зона: ${product.zone} | SKU: ${product.sku.ifBlank { "Н/Д" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Stock Badge
                Surface(
                    shape = RoundedCornerShape(SpacingXS),
                    color = if (isLowStock) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${product.quantity} ${product.unit}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isLowStock) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = SpacingXS, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpacingS))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Продажа: ${CurrencyUtil.format(product.price, currency)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    )
                    if (product.buyPrice > 0) {
                        Text(
                            text = "Закуп: ${CurrencyUtil.format(product.buyPrice, currency)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(SpacingXS)) {
                    // QR button on card
                    IconButton(onClick = onShowQr) {
                        Icon(Icons.Default.QrCode, contentDescription = "Показать QR", tint = MaterialTheme.colorScheme.primary)
                    }
                    if (canManage) {
                        IconButton(onClick = onRestock) {
                            Icon(Icons.Default.AddShoppingCart, contentDescription = "Пополнить", tint = MaterialTheme.colorScheme.secondary)
                        }
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, contentDescription = "Изменить", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

// Product Creator/Editor with Main fields top & Extra fields spoiler
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductEditorDialog(
    initialProduct: Product?,
    initialQr: String,
    onSave: (Product) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialProduct?.name ?: "") }
    var qty by remember { mutableStateOf(initialProduct?.quantity?.toString() ?: "10") }
    var unit by remember { mutableStateOf(initialProduct?.unit ?: "шт") }
    var price by remember { mutableStateOf(initialProduct?.price?.toString() ?: "1000") }

    // Spoiler / Extra fields
    var extraFieldsExpanded by remember { mutableStateOf(false) }
    var sku by remember { mutableStateOf(initialProduct?.sku ?: "") }
    var buyPrice by remember { mutableStateOf(initialProduct?.buyPrice?.toString() ?: "") }
    var minStock by remember { mutableStateOf(initialProduct?.minStock?.toString() ?: "5") }
    var dailyExpense by remember { mutableStateOf(initialProduct?.dailyExpense?.toString() ?: "1") }
    var supplier by remember { mutableStateOf(initialProduct?.supplier ?: "Общий поставщик") }
    var zone by remember { mutableStateOf(initialProduct?.zone ?: "Зона А (Основной склад)") }
    var qrCode by remember { mutableStateOf(initialProduct?.qrCode ?: initialQr.ifBlank { "QR-${System.currentTimeMillis().toString().takeLast(6)}" }) }
    var description by remember { mutableStateOf(initialProduct?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialProduct == null) "Создание товара" else "Редактирование товара", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(SpacingXS)
            ) {
                // MAIN FIELDS TOP
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Название товара *") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(SpacingXS)) {
                    OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Кол-во *") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Ед. изм.") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Цена продажи (KGS) *") }, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(SpacingXS))

                // SPOILER FOR EXTRA FIELDS
                Surface(
                    shape = RoundedCornerShape(SpacingXS),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { extraFieldsExpanded = !extraFieldsExpanded }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(SpacingM),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Дополнительные поля (SKU, Зона, QR...)", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                        Icon(if (extraFieldsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                    }
                }

                AnimatedVisibility(visible = extraFieldsExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(SpacingXS)) {
                        OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("SKU / Артикул") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = buyPrice, onValueChange = { buyPrice = it }, label = { Text("Цена закупки") }, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(SpacingXS)) {
                            OutlinedTextField(value = minStock, onValueChange = { minStock = it }, label = { Text("Мин. остаток") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = dailyExpense, onValueChange = { dailyExpense = it }, label = { Text("Расход в день") }, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = supplier, onValueChange = { supplier = it }, label = { Text("Поставщик") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = zone, onValueChange = { zone = it }, label = { Text("Зона склада") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = qrCode, onValueChange = { qrCode = it }, label = { Text("QR / Штрихкод") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Описание товара") }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val q = qty.toDoubleOrNull() ?: 1.0
                val p = price.toDoubleOrNull() ?: 0.0
                val de = dailyExpense.toDoubleOrNull() ?: 1.0
                val daysLeft = (q / de.coerceAtLeast(0.1)).toInt()

                if (name.isNotBlank()) {
                    val prod = Product(
                        id = initialProduct?.id ?: UUID.randomUUID().toString(),
                        profileId = initialProduct?.profileId ?: "",
                        name = name,
                        quantity = q,
                        unit = unit,
                        price = p,
                        sku = sku,
                        buyPrice = buyPrice.toDoubleOrNull() ?: 0.0,
                        minStock = minStock.toDoubleOrNull() ?: 5.0,
                        dailyExpense = de,
                        supplier = supplier,
                        zone = zone,
                        qrCode = qrCode,
                        description = description,
                        restockDate = "Через $daysLeft дн"
                    )
                    onSave(prod)
                }
            }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun ProductQrViewDialog(product: Product, onDismiss: () -> Unit) {
    val qrBmp = remember(product.qrCode) { QrBarcodeUtil.generateQrBitmap(product.qrCode.ifBlank { product.name }) }
    val barcodeBmp = remember(product.sku) { QrBarcodeUtil.generateBarcodeBitmap(product.sku.ifBlank { product.qrCode }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(product.name, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(SpacingM)
            ) {
                qrBmp?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "QR-код",
                        modifier = Modifier.size(180.dp)
                    )
                }
                Text("QR: ${product.qrCode}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)

                barcodeBmp?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Штрихкод",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                    )
                }
                Text("SKU: ${product.sku.ifBlank { "Н/Д" }}", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } }
    )
}

// "Ревизия" Mode Screen
@Composable
private fun RevisionScreen(viewModel: AppViewModel) {
    val zones = listOf("Зона А (Основной склад)", "Зона B (Одежда)", "Зона C (Обувь)", "Зона D (Аксессуары)")
    var selectedZone by remember { mutableStateOf(zones[0]) }

    val zoneProducts = viewModel.products.filter { it.zone == selectedZone }
    val actualCounts = remember(zoneProducts) { mutableStateMapOf<String, String>() }

    var revisionSuccessMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Проведение ревизии по зонам", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(8.dp))

        // Zone selector chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            zones.forEach { z ->
                FilterChip(
                    selected = selectedZone == z,
                    onClick = { selectedZone = z },
                    label = { Text(z.split(" ")[0]) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(zoneProducts) { prod ->
                val actual = actualCounts[prod.id] ?: prod.quantity.toInt().toString()
                val diff = (actual.toDoubleOrNull() ?: 0.0) - prod.quantity

                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(SpacingM),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, fontWeight = FontWeight.Bold)
                            Text("По базе: ${prod.quantity} ${prod.unit}", style = MaterialTheme.typography.bodySmall)
                        }
                        OutlinedTextField(
                            value = actual,
                            onValueChange = { actualCounts[prod.id] = it },
                            label = { Text("Факт") },
                            modifier = Modifier.width(90.dp),
                            singleLine = true
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (revisionSuccessMessage.isNotEmpty()) {
            Text(revisionSuccessMessage, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                var discCount = 0
                var totalDiffVal = 0.0
                val actContentBuilder = StringBuilder("Акт ревизии зоны: $selectedZone\nДата: Сегодня\n\n")

                zoneProducts.forEach { prod ->
                    val actual = (actualCounts[prod.id] ?: prod.quantity.toInt().toString()).toDoubleOrNull() ?: prod.quantity
                    val diff = actual - prod.quantity
                    if (diff != 0.0) {
                        discCount++
                        totalDiffVal += diff * prod.price
                        actContentBuilder.append("${prod.name}: Расхождение $diff ${prod.unit}\n")
                    }
                }

                val rev = Revision(
                    id = UUID.randomUUID().toString(),
                    profileId = viewModel.activeProfile.id,
                    zone = selectedZone,
                    date = "Сегодня",
                    discrepancyCount = discCount,
                    totalDiff = totalDiffVal,
                    actContent = actContentBuilder.toString()
                )
                viewModel.addRevision(rev)
                revisionSuccessMessage = "Ревизия завершена! Сформирован Акт №${rev.id.takeLast(4)}"
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(RadiusM)
        ) {
            Icon(Icons.Default.Verified, contentDescription = null)
            Spacer(modifier = Modifier.width(SpacingXS))
            Text("Сформировать Акт ревизии в Документах")
        }
    }
}

private fun String?.isNull_or_blank_safe(): Boolean = this == null || this.isBlank()

