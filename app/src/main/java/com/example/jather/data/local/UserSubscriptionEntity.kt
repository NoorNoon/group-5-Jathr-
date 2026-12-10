package com.example.jather.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "user_subscription")
data class UserSubscriptionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val clientId: String,
    val packageId: String,
    val packageName: String,
    val startDate: String,
    val endDate: String,
    val price: Double,
    val status: String,
    val isActive: Boolean,
    val invoiceNumber: String,
    val createdAt: Long = System.currentTimeMillis(),
)
