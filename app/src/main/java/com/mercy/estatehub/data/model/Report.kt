package com.mercy.estatehub.data.model

data class Report(
    val reportId: String = "",
    val reportedItemId: String = "",
    val reporterId: String = "",
    val reason: String = "",
    val description: String = "",
    val status: String = "OPEN",
    val createdAt: Long = System.currentTimeMillis()
)
