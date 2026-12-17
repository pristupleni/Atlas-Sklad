package com.atlassklad.app.data.model

data class Product(
    val id: String,
    val profileId: String,
    val name: String,
    val quantity: Double,
    val unit: String = "шт",
    val price: Double, // Продажная цена
    val sku: String = "",
    val buyPrice: Double = 0.0,
    val minStock: Double = 5.0,
    val dailyExpense: Double = 1.0,
    val supplier: String = "Общий поставщик",
    val zone: String = "Зона А (Основной склад)",
    val qrCode: String = "",
    val description: String = "",
    val restockDate: String = "" // Рассчитанная дата дозакупа
)
