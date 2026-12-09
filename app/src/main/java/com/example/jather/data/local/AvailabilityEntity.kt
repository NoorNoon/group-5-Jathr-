package com.example.jather.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One row = one weekday of one specialist.
 * dayOfWeek: 0 = Sunday ... 6 = Saturday. Times are "HH:mm" text (as in the Firebase data plan).
 * id = "<specialistId>-<dayOfWeek>", so saving a day again replaces the old row.
 */
@Entity(
    tableName = "availability",
    indices = [Index(value = ["specialistId", "dayOfWeek"], unique = true)]
)
data class AvailabilityEntity(
    @PrimaryKey val id: String,
    val specialistId: String,
    val dayOfWeek: Int,
    val startTime: String,
    val endTime: String,
    val isEnabled: Boolean
)
