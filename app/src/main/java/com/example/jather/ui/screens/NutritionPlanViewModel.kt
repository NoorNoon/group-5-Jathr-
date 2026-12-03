package com.example.jather.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.PlanRepository
import com.example.jather.data.model.DietPlan
import com.example.jather.data.model.WeekDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class NutritionPlanUiState(
    val plan: DietPlan? = null,
    val selectedDay: WeekDay? = null
) {
    val currentDay: WeekDay?
        get() {
            val days = plan?.days().orEmpty()
            return selectedDay?.takeIf { it in days } ?: days.firstOrNull()
        }
}

class NutritionPlanViewModel : ViewModel() {

    private val selectedDay = MutableStateFlow<WeekDay?>(null)

    val uiState: StateFlow<NutritionPlanUiState> = combine(
        PlanRepository.plans,
        selectedDay
    ) { allPlans, day ->
        NutritionPlanUiState(
            plan = PlanRepository.latestPublishedPlanFor(PlanRepository.CURRENT_CLIENT_ID, allPlans),
            selectedDay = day
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NutritionPlanUiState()
    )

    fun onDaySelected(day: WeekDay) {
        selectedDay.value = day
    }
}
