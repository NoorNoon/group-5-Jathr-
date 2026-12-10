package com.example.jather.data.local.entity

data class UserAccountEntity(
    val userId: String,
    val email: String,
    val fullName: String,
    val phone: String,
    val role: String, // "CLIENT" or "SPECIALIST"
    val passwordHash: String,
    val passwordSalt: String,
    val createdAt: Long = System.currentTimeMillis()
)
