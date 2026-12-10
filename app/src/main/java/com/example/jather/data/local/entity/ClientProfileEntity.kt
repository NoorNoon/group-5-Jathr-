package com.example.jather.data.local.entity

data class ClientProfileEntity(
    val userId: String,
    val ageYears: Int = 0,
    val gender: String = "",
    val heightCm: Float = 0f,
    val initialWeightKg: Float = 0f,
    val targetWeightKg: Float = 0f,
    val healthGoal: String = "",
    val conditionsText: String = "",
    val allergies: String = ""
)
