package com.atlassklad.app.data.model

data class GoalHistoryItem(
    val id: String,
    val amount: Double,
    val isDeposit: Boolean,
    val date: String
)

data class Goal(
    val id: String,
    val profileId: String,
    val title: String,
    val category: String, // Закупка, Оборудование, Резерв, Расширение
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val deadline: String = "",
    val history: List<GoalHistoryItem> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)
