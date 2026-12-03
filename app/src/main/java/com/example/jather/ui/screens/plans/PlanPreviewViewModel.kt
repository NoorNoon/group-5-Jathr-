package com.example.jather.ui.screens.plans

import androidx.lifecycle.SavedStateHandle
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlanPreviewUiState(
    val isLoading: Boolean = true,
    val plan: DietPlan? = null,
    val selectedDay: WeekDay? = null,
    val showPublishDialog: Boolean = false,
    val justPublished: Boolean = false
) {
    val currentDay: WeekDay?
        get() {
            val days = plan?.days().orEmpty()
            return selectedDay?.takeIf { it in days } ?: days.firstOrNull()
        }
}

private data class PreviewLocalState(
    val selectedDay: WeekDay? = null,
    val showPublishDialog: Boolean = false,
    val justPublished: Boolean = false
)

class PlanPreviewViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val clientId: Int = savedStateHandle.get<Int>("clientId") ?: 0
    private val localState = MutableStateFlow(PreviewLocalState())

    val uiState: StateFlow<PlanPreviewUiState> = combine(
        PlanRepository.plans,
        PlanRepository.isLoaded,
        localState
    ) { allPlans, loaded, local ->
        PlanPreviewUiState(
            isLoading = !loaded,
            plan = PlanRepository.latestPlanFor(clientId, allPlans),
            selectedDay = local.selectedDay,
            showPublishDialog = local.showPublishDialog,
            justPublished = local.justPublished
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlanPreviewUiState()
    )

    fun onDaySelected(day: WeekDay) {
        localState.update { it.copy(selectedDay = day) }
    }

    fun onPublishClick() {
        localState.update { it.copy(showPublishDialog = true) }
    }

    fun onDismissPublishDialog() {
        localState.update { it.copy(showPublishDialog = false) }
    }

    fun onConfirmPublish() {
        val plan = uiState.value.plan ?: return
        viewModelScope.launch {
            PlanRepository.publishPlan(plan.id)
            localState.update { it.copy(showPublishDialog = false, justPublished = true) }
        }
    }
}
