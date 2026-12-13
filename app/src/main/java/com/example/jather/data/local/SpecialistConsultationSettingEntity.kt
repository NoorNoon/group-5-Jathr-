package com.example.jather.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "specialist_consultation_setting")
data class SpecialistConsultationSettingEntity(
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    val userId: String,

    @ColumnInfo(name = "video_enabled")
    val videoEnabled: Boolean = true,

    @ColumnInfo(name = "voice_enabled")
    val voiceEnabled: Boolean = true,

    @ColumnInfo(name = "text_enabled")
    val textEnabled: Boolean = true,

    @ColumnInfo(name = "fee")
    val fee: Double = 150.0,

    @ColumnInfo(name = "duration_minutes")
    val durationMinutes: Int = 45
)
