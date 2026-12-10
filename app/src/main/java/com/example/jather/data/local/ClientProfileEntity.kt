package com.example.jather.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "client_profile",
    foreignKeys = [
        ForeignKey(
            entity = UserAccountEntity::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class ClientProfileEntity(
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    val userId: String,

    @ColumnInfo(name = "age_years")
    val ageYears: Int = 0,

    @ColumnInfo(name = "gender")
    val gender: String = "",

    @ColumnInfo(name = "height_cm")
    val heightCm: Double = 0.0,

    @ColumnInfo(name = "initial_weight_kg")
    val initialWeightKg: Double = 0.0,

    @ColumnInfo(name = "target_weight_kg")
    val targetWeightKg: Double = 0.0,

    @ColumnInfo(name = "health_goal")
    val healthGoal: String = "",

    @ColumnInfo(name = "conditions_text")
    val conditionsText: String = "",

    @ColumnInfo(name = "allergies")
    val allergies: String? = null
)
