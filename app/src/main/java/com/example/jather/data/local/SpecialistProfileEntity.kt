package com.example.jather.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "specialist_profile",
    indices = [Index(value = ["license_number"], unique = true)],
    foreignKeys = [
        ForeignKey(
            entity = UserAccountEntity::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class SpecialistProfileEntity(
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    val userId: String,

    @ColumnInfo(name = "license_number")
    val licenseNumber: String,

    @ColumnInfo(name = "experience_years")
    val experienceYears: Int = 0,

    @ColumnInfo(name = "specialty")
    val specialty: String = "",

    @ColumnInfo(name = "session_fee")
    val sessionFee: Double = 0.0
)
