package com.mercy.estatehub.data.model


data class User(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "SEEKER",
    val profileImage: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
