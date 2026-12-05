package com.example.jather.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val uid: String,
    val email: String,
    val name: String,
    val isSpecialist: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)
