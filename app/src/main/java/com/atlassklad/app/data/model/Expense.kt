package com.atlassklad.app.data.model

data class Expense(
    val id: String,
    val profileId: String,
    val category: String, // Аренда, Логистика, Закупка, Зарплата, Коммунальные, Прочее
    val amount: Double,
    val description: String,
    val date: String,
    val timestamp: Long = System.currentTimeMillis()
)
