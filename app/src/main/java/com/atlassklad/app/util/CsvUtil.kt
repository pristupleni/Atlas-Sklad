package com.atlassklad.app.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.atlassklad.app.data.model.Contact
import com.atlassklad.app.data.model.Product
import com.atlassklad.app.data.model.Sale
import java.io.File
import java.io.FileOutputStream

object CsvUtil {

    // UTF-8 BOM byte array
    private val UTF8_BOM = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())

    fun exportAbcAnalysisCsv(context: Context, products: List<Product>, sales: List<Sale>): File {
        val file = File(context.cacheDir, "abc_analysis_report.csv")
        val fos = FileOutputStream(file)
        fos.write(UTF8_BOM) // Add BOM for Excel compatibility

        val sb = StringBuilder()
        sb.append("Товар;Категория ABC;Выручка (KGS);Остаток на складе;Ед. изм.;SKU\n")

        // Group revenue per product
        val revenueMap = mutableMapOf<String, Double>()
        sales.filterNot { it.isReturned }.forEach { sale ->
            sale.items.forEach { item ->
                val current = revenueMap.getOrDefault(item.productId, 0.0)
                revenueMap[item.productId] = current + (item.price * item.quantity)
            }
        }

        val totalRevenue = revenueMap.values.sum().coerceAtLeast(1.0)
        val sortedProducts = products.sortedByDescending { revenueMap[it.id] ?: 0.0 }

        var cumulativeRevenue = 0.0
        sortedProducts.forEach { product ->
            val rev = revenueMap[product.id] ?: 0.0
            cumulativeRevenue += rev
            val share = cumulativeRevenue / totalRevenue

            val category = when {
                share <= 0.80 -> "А (Высокий доход)"
                share <= 0.95 -> "В (Средний доход)"
                else -> "С (Низкий доход)"
            }

            sb.append("${product.name.replace(";", ",")};$category;${rev.toInt()};${product.quantity};${product.unit};${product.sku}\n")
        }

        fos.write(sb.toString().toByteArray(Charsets.UTF_8))
        fos.close()
        return file
    }

    fun exportContactsCsv(context: Context, contacts: List<Contact>): File {
        val file = File(context.cacheDir, "contacts_export.csv")
        val fos = FileOutputStream(file)
        fos.write(UTF8_BOM)

        val sb = StringBuilder()
        sb.append("Имя / Компания;Телефон;Тип контакта;Telegram;WhatsApp\n")

        contacts.forEach { c ->
            sb.append("${c.name.replace(";", ",")};${c.phone};${c.type};${c.telegram};${c.whatsapp}\n")
        }

        fos.write(sb.toString().toByteArray(Charsets.UTF_8))
        fos.close()
        return file
    }

    fun shareCsvFile(context: Context, file: File, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Отправить CSV-отчет: $title"))
    }
}
