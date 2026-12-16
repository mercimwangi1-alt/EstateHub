package com.mercy.estatehub.data.model


data class Appointment(
    val appointmentId: String = "",
    val propertyId: String = "",
    val seekerId: String = "",
    val agentId: String = "",
    val requestedDate: String = "",
    val requestedTime: String = "",
    val status: String = "PENDING",
    val createdAt: Long = System.currentTimeMillis()
)