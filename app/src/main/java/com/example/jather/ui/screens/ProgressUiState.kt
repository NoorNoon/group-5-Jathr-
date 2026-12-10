package com.example.jather.ui.screens



// 1. One weight measurement in the chart
data class ProgressWeightPoint(
    val weekStartDate: String,
    val weightKg: Double
)

// 2. Progress screen state
data class ProgressUiState(

    // Weight information
    val initialWeight: Double? = null,
    val currentWeight: Double? = null,
    val targetWeight: Double? = null,

    // Progress calculations
    val progressFraction: Float? = null,
    val totalWeightChange: Double? = null,
    val targetWeightChange: Double? = null,

    // Weight chart
    val weightHistory: List<ProgressWeightPoint> =
        emptyList(),

    // Weekly statistics
    val weeklyChange: Double? = null,
    val adherenceLevel: String? = null,
    val latestWeekStartDate: String? = null,
    val weeksCount: Int = 0,

    // Screen status
    val isLoading: Boolean = true,
    val isDemo: Boolean = false,
    val error: String? = null
)