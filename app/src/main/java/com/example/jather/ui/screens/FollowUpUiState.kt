package com.example.jather.ui.screens



data class FollowUpUiState(

    // 1. Screen steps
    val step: Int = 0,

    // 2. Weekly information
    val weekStartDate: String = "",
    val weekLabel: String = "",

    // 3. Weight measurements
    val previousWeight: Double? = null,
    val currentWeight: Double? = null,
    val weight: String = "",

    // 4. Adherence information
    val adherence: String = "جيد",
    val water: String = "٤–٦",
    val energy: String = "طبيعية",

    // 5. Client notes
    val difficulty: String = "",
    val notes: String = "",
    val requestPlanChange: Boolean = false,

    // 6. Validation and review dialog
    val error: String? = null,
    val showReview: Boolean = false,

    // 7. Submission and review status
    val isAlreadySubmitted: Boolean = false,
    val reviewStatus: String? = null,

    // 8. Operation states
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val submissionError: String? = null
)