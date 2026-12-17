package com.atlassklad.app.data.model

data class Debt(
    val id: String,
    val profileId: String,
    val personName: String,
    val phone: String = "",
    val amount: Double,
    val paidAmount: Double = 0.0,
    val isOwedToMe: Boolean = true, // true = Мне должны, false = Я должен
    val dueDate: String = "",
    val description: String = "",
    val date: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
