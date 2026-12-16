package com.mercy.estatehub.data.model


data class Enquiry(
    val enquiryId: String = "",
    val propertyId: String = "",
    val seekerId: String = "",
    val agentId: String = "",
    val message: String = "",
    val status: String = "PENDING",
    val createdAt: Long = System.currentTimeMillis()
)