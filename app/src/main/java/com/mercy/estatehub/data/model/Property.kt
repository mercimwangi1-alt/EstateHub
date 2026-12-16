package com.mercy.estatehub.data.model


data class Property(
    val propertyId: String = "",
    val ownerId: String = "",
    val title: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val purpose: String = "RENT",
    val category: String = "APARTMENT",
    val location: String = "",
    val bedrooms: Int = 0,
    val bathrooms: Int = 0,
    val amenities: List<String> = emptyList(),
    val imageUrls: List<String> = emptyList(),
    val status: String = "PENDING",
    val active: Boolean = true,
    val rejectionReason: String ="",
    val createdAt: Long = System.currentTimeMillis()
)