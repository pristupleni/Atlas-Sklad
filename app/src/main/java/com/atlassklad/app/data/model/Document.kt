package com.atlassklad.app.data.model

data class Document(
    val id: String,
    val profileId: String,
    val title: String,
    val type: String, // Накладная, Расписка, Заявка, Акт
    val content: String,
    val date: String,
    val timestamp: Long = System.currentTimeMillis()
)
