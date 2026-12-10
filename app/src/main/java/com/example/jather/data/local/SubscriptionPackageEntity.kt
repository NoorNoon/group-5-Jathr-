package com.example.jather.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subscription_package")
data class SubscriptionPackageEntity(
    @PrimaryKey val id: String,
    val title: String,
    val price: Double,
    val duration: String,
    val badge: String?,
    val isRecommended: Boolean,
    val description: String,
    val features: String,
)
