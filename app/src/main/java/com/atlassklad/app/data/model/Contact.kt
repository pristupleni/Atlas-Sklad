package com.atlassklad.app.data.model

data class Contact(
    val id: String,
    val profileId: String,
    val name: String,
    val phone: String,
    val type: String = "Покупатель", // Покупатель, Поставщик, Партнер
    val telegram: String = "",
    val whatsapp: String = ""
)
