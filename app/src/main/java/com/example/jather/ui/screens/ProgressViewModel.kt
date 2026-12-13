package com.example.jather.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.DemoHomeData
import com.example.jather.data.FollowUpRepository
import com.example.jather.data.currentUserId
import com.example.jather.data.local.JathrDatabase
import com.example.jather.navigation.SessionRole
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class ProgressViewModel(
    application: Application
) : AndroidViewModel(application) {

    // 1. Database and Repository
    private val database =
        JathrDatabase.getInstance(application)

    private val repository = FollowUpRepository(
        database.followUpDao(),
        database.userDetailsDao()
    )

    // 2. Current user
    private val clientId = currentUserId()

    private val isDemo =
        SessionRole.hasDemoData &&
                clientId == "demo_client_uid"

    // 3. Screen State
    private val _uiState = MutableStateFlow(
        ProgressUiState(isDemo = isDemo)
    )

    val uiState: StateFlow<ProgressUiState> =
        _uiState.asStateFlow()

    // 4. Load data when ViewModel starts
    init {
        loadProgressData()
    }

    // 5. Observe database data
    private fun loadProgressData() {

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            try {

                // The assessment (client_profile) has the first weight and the target weight.
                val clientProfile = if (isDemo) null else database.userAccountDao().getClientProfile(clientId)
                val assessmentWeight = clientProfile?.initialWeightKg?.takeIf { it > 0 }
                val assessmentTarget = clientProfile?.targetWeightKg?.takeIf { it > 0 }

                combine(
                    repository.observeFollowUps(clientId),
                    repository.observeProfileWeight(clientId)
                ) { followUps, profileWeight ->

                    // 6. Sort and validate follow-ups
                    val records = followUps
                        .filter {
                            it.weightKg.isFinite() &&
                                    it.weightKg > 0
                        }
                        .sortedByDescending {
                            it.weekStartDate
                        }

                    val latest = records.firstOrNull()
                    val oldest = records.lastOrNull()

                    // 7. Weight information
                    val currentWeight =
                        latest?.weightKg ?: profileWeight

                    val initialWeight =
                        if (isDemo) {
                            DemoHomeData.START_WEIGHT
                        } else {
                            // The first weight is the weight of the assessment; without it, the oldest follow-up.
                            assessmentWeight ?: oldest?.weightKg
                        }

                    val targetWeight =
                        if (isDemo) {
                            DemoHomeData.GOAL_WEIGHT
                        } else {
                            assessmentTarget
                        }

                    // 8. Total weight change
                    val totalWeightChange =
                        if (
                            initialWeight != null &&
                            currentWeight != null
                        ) {
                            currentWeight - initialWeight
                        } else {
                            null
                        }

                    // 9. Target weight change
                    val targetWeightChange =
                        if (
                            initialWeight != null &&
                            targetWeight != null
                        ) {
                            targetWeight - initialWeight
                        } else {
                            null
                        }

                    // 10. Calculate progress
                    val progressFraction =
                        if (
                            totalWeightChange != null &&
                            targetWeightChange != null &&
                            targetWeightChange != 0.0
                        ) {
                            (totalWeightChange /
                                    targetWeightChange)
                                .coerceIn(0.0, 1.0)
                                .toFloat()
                        } else {
                            null
                        }

                    // 11. Identify current and previous week
                    val currentWeek =
                        getWeekStartDate(0)

                    val previousWeek =
                        getWeekStartDate(1)

                    val currentRecord =
                        records.firstOrNull {
                            it.weekStartDate == currentWeek
                        }

                    val previousRecord =
                        records.firstOrNull {
                            it.weekStartDate == previousWeek
                        }

                    // 12. Weekly weight change
                    val weeklyChange =
                        if (
                            currentRecord != null &&
                            previousRecord != null
                        ) {
                            currentRecord.weightKg -
                                    previousRecord.weightKg
                        } else {
                            null
                        }

                    // 13. Prepare chart data
                    val sixWeeksAgo =
                        getWeekStartDate(5)

                    val weightHistory = records
                        .filter {
                            it.weekStartDate >= sixWeeksAgo &&
                                    it.weekStartDate <= currentWeek
                        }
                        .sortedBy {
                            it.weekStartDate
                        }
                        .map {
                            ProgressWeightPoint(
                                weekStartDate =
                                    it.weekStartDate,
                                weightKg = it.weightKg
                            )
                        }

                    // 14. Return the new UI State
                    ProgressUiState(

                        initialWeight = initialWeight,
                        currentWeight = currentWeight,
                        targetWeight = targetWeight,

                        progressFraction = progressFraction,
                        totalWeightChange = totalWeightChange,
                        targetWeightChange = targetWeightChange,

                        weightHistory = weightHistory,

                        weeklyChange = weeklyChange,
                        adherenceLevel =
                            currentRecord?.adherenceLevel,

                        latestWeekStartDate =
                            latest?.weekStartDate,

                        weeksCount = records.size,

                        isLoading = false,
                        isDemo = isDemo,
                        error = null
                    )

                }.collect { newState ->

                    // 15. Update the screen
                    _uiState.value = newState
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                // 16. Handle errors
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "تعذر تحميل بيانات التقدم"
                    )
                }
            }
        }
    }

    // 17. Calculate the start date of a week
    private fun getWeekStartDate(
        weeksAgo: Int
    ): String {

        val calendar = Calendar.getInstance()

        calendar.add(
            Calendar.DAY_OF_MONTH,
            -(calendar.get(Calendar.DAY_OF_WEEK) -
                    Calendar.SUNDAY)
        )

        calendar.add(
            Calendar.DAY_OF_MONTH,
            -(weeksAgo * 7)
        )

        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(calendar.time)
    }
}