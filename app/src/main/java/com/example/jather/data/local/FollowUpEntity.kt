package com.example.jather.data.local


import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import java.util.UUID

@Entity(
    tableName = "weekly_followup",
    indices = [
        Index(value = ["clientId", "weekStartDate"], unique = true)
    ]
)
data class FollowUpEntity(

    // Identification
    @PrimaryKey
    val followUpId: String = UUID.randomUUID().toString(),

    val clientId: String,
    val careId: String? = null,

    // Weekly information
    val weekStartDate: String,

    // Measurements
    val weightKg: Double,
    val waistCm: Double? = null,

    // Adherence
    val adherenceLevel: String,
    val waterIntakeBand: String,
    val energyLevel: String,

    // Client notes
    val difficulty: String = "",
    val clientNotes: String = "",
    val requestPlanChange: Boolean = false,

    // Submission and review
    val reviewStatus: String = "NEW",
    val submittedAt: Long = System.currentTimeMillis()
)