package com.atlassklad.app.data.model

data class Revision(
    val id: String,
    val profileId: String,
    val zone: String,
    val date: String,
    val discrepancyCount: Int,
    val totalDiff: Double,
    val actContent: String,
    val timestamp: Long = System.currentTimeMillis()
)
