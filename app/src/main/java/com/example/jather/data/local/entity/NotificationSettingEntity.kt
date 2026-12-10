package com.example.jather.data.local.entity

data class NotificationSettingEntity(
    val userId: String,
    val inAppEnabled: Boolean = true,
    val emailEnabled: Boolean = true
)
