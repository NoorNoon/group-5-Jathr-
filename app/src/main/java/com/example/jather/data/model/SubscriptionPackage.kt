package com.example.jather.data.model

data class SubscriptionPackage(
    val id: String,
    val title: String,
    val price: Double,
    val duration: String,
    val badge: String?,
    val isRecommended: Boolean,
    val description: String,
    val features: List<String>,
)
