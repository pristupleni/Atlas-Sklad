package com.atlassklad.app.data.model

data class SaleItem(
    val productId: String,
    val productName: String,
    val quantity: Double,
    val price: Double,
    val unit: String
)

data class Sale(
    val id: String,
    val profileId: String,
    val customerId: String,
    val customerName: String,
    val items: List<SaleItem>,
    val totalAmount: Double,
    val discountPercent: Double,
    val finalAmount: Double,
    val paymentMethod: String, // Наличные, Карта, Перевод, В долг
    val timestamp: Long = System.currentTimeMillis(),
    val isReturned: Boolean = false
)
