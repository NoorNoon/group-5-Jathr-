package com.example.jather.data.local.entity

data class SpecialistProfileEntity(
    val userId: String,
    val licenseNumber: String,
    val experienceYears: Int = 0,
    val specialty: String = "",
    val sessionFee: Double = 0.0
)
