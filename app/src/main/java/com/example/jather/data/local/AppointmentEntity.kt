package com.example.jather.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "appointment")
data class AppointmentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val referenceNumber: String,
    val clientId: String,
    val specialistId: String,
    val specialistName: String,
    val sessionType: String,
    val appointmentDate: String,
    val appointmentTime: String,
    val notes: String = "",
    val price: Double,
    val vat: Double,
    val totalPrice: Double,
    val paymentStatus: String = "PAID",
    val createdAt: Long = System.currentTimeMillis(),
)
