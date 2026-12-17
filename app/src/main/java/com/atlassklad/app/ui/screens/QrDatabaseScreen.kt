package com.atlassklad.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.atlassklad.app.data.model.Product
import com.atlassklad.app.ui.AppViewModel
import com.atlassklad.app.util.QrBarcodeUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrDatabaseScreen(
    viewModel: AppViewModel
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedProductForQr by remember { mutableStateOf<Product?>(null) }

    val qrProducts = viewModel.products.filter {
        it.qrCode.isNotBlank() || it.sku.isNotBlank() || it.name.contains(searchQuery, ignoreCase = true)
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
            Text("Журнал QR и Штрихкодов", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Text("${qrProducts.size} кодов", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Поиск по названию или коду...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(qrProducts) { product ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(product.name, fontWeight = FontWeight.Bold)
                            Text("QR: ${product.qrCode.ifBlank { "Авто-код" }} | SKU: ${product.sku.ifBlank { "Н/Д" }}", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = { selectedProductForQr = product },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Показать")
                        }
                    }
                }
            }
        }
    }

    selectedProductForQr?.let { prod ->
        val bmp = remember(prod) { QrBarcodeUtil.generateQrBitmap(prod.qrCode.ifBlank { prod.name }) }
        AlertDialog(
            onDismissRequest = { selectedProductForQr = null },
            title = { Text(prod.name, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    bmp?.let {
                        Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(200.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("QR-код: ${prod.qrCode}", fontWeight = FontWeight.Bold)
                    Text("SKU: ${prod.sku}")
                }
            },
            confirmButton = { TextButton(onClick = { selectedProductForQr = null }) { Text("Закрыть") } }
        )
    }
}
