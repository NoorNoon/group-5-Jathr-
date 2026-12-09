package com.example.jather.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Extra profile data of one user (name and email stay in user_profile).
 * Client fields: gender, birthDate, heightCm, weightKg, goal, chronicConditions, allergies.
 * Specialist fields: specialization, qualification, certificates, yearsOfExperience, workplace.
 */
@Entity(tableName = "user_details")
data class UserDetailsEntity(
    @PrimaryKey val uid: String,
    val phone: String = "",
    val gender: String = "",
    val birthDate: String = "",
    val heightCm: String = "",
    val weightKg: String = "",
    val goal: String = "",
    val chronicConditions: String = "",
    val allergies: String = "",
    val specialization: String = "",
    val qualification: String = "",
    val certificates: String = "",
    val yearsOfExperience: String = "",
    val workplace: String = ""
)
