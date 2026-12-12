package com.example.jather.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.PlanRepository
import com.example.jather.data.currentUserId
import com.example.jather.data.model.DietPlan
import com.example.jather.data.model.WeekDay
import com.example.jather.navigation.SessionRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class NutritionPlanUiState(
    val isLoading: Boolean = true,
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

    private val clientId: Flow<Int?> = flow {
        val userId = currentUserId()
        val id = if (SessionRole.hasDemoData || userId.startsWith("demo_")) {
            PlanRepository.CURRENT_CLIENT_ID
        } else {
            PlanRepository.clientIdForUser(userId)
        }
        emit(id)
    }

    val uiState: StateFlow<NutritionPlanUiState> = combine(
        PlanRepository.plans,
        PlanRepository.isLoaded,
        clientId,
        selectedDay
    ) { allPlans, loaded, id, day ->
        NutritionPlanUiState(
            isLoading = !loaded,
            plan = id?.let { PlanRepository.latestPublishedPlanFor(it, allPlans) },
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
