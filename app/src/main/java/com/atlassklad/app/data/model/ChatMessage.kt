package com.atlassklad.app.data.model

data class ChatMessage(
    val id: String,
    val profileId: String,
    val contactId: String,
    val sender: String, // "me" or contact name
    val text: String,
    val imageUri: String = "",
    val voiceUri: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
