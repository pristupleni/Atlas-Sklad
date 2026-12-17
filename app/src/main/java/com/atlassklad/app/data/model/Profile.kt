package com.atlassklad.app.data.model

data class Profile(
    val id: String,
    val name: String,
    val email: String,
    val isGuest: Boolean = false,
    val activeRole: String = "Владелец" // Владелец, Продавец, Кладовщик, Бухгалтер
)
