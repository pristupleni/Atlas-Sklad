package com.atlassklad.app.data.model

data class OperationLog(
    val id: String,
    val profileId: String,
    val action: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)
