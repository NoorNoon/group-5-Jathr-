package com.example.jather.ui.screens.plans

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.PlanRepository
import com.example.jather.data.model.DietPlan
import com.example.jather.data.model.Meal
import com.example.jather.data.model.PlanStatus
import com.example.jather.data.model.WeekDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlanEditorUiState(
    val plan: DietPlan? = null,
    val savedPlan: DietPlan? = null,
    val selectedDay: WeekDay? = null,
    val editingMealId: Int? = null,
    val dayToRemove: WeekDay? = null,
    val mealToDelete: Meal? = null,
    val showUnsavedDialog: Boolean = false
) {
    val days: List<WeekDay>
        get() = plan?.days().orEmpty()

    val currentDay: WeekDay?
        get() = selectedDay?.takeIf { it in days } ?: days.firstOrNull()

    val dayMeals: List<Meal>
        get() {
            val day = currentDay ?: return emptyList()
            return plan?.mealsFor(day).orEmpty()
        }

    val hasChanges: Boolean
        get() = plan != savedPlan

    val canPreview: Boolean
        get() = plan?.meals?.values?.flatten()?.any { it.items.isNotBlank() } == true
}

class PlanEditorViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val clientId: Int = savedStateHandle.get<Int>("clientId") ?: 0

    private val _uiState = MutableStateFlow(PlanEditorUiState())
    val uiState: StateFlow<PlanEditorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            PlanRepository.isLoaded.first { it }
            val startPlan = PlanRepository.planForEditor(clientId)
            _uiState.update { it.copy(plan = startPlan, savedPlan = startPlan) }
        }
    }

    private fun updatePlan(change: (DietPlan) -> DietPlan) {
        _uiState.update { state ->
            val plan = state.plan ?: return@update state
            state.copy(plan = change(plan))
        }
    }

    private fun updateCurrentDayMeals(newMeals: List<Meal>) {
        val day = _uiState.value.currentDay ?: return
        updatePlan { it.copy(meals = it.meals + (day to newMeals)) }
    }

    fun onDayToggle(day: WeekDay) {
        val plan = _uiState.value.plan ?: return
        if (day in plan.days()) {
            if (plan.mealsFor(day).isEmpty()) {
                updatePlan { it.copy(meals = it.meals - day) }
            } else {
                _uiState.update { it.copy(dayToRemove = day) }
            }
        } else {
            updatePlan { it.copy(meals = it.meals + (day to emptyList())) }
            _uiState.update { it.copy(selectedDay = day) }
        }
    }

    fun onConfirmRemoveDay() {
        val day = _uiState.value.dayToRemove ?: return
        updatePlan { it.copy(meals = it.meals - day) }
        _uiState.update { it.copy(dayToRemove = null) }
    }

    fun onDismissRemoveDay() {
        _uiState.update { it.copy(dayToRemove = null) }
    }

    fun onDaySelected(day: WeekDay) {
        _uiState.update { it.copy(selectedDay = day) }
    }

    fun onEditMeal(mealId: Int) {
        _uiState.update { it.copy(editingMealId = mealId) }
    }

    fun onMealChange(meal: Meal) {
        val meals = _uiState.value.dayMeals.map { if (it.id == meal.id) meal else it }
        updateCurrentDayMeals(meals)
    }

    fun onMealDone() {
        _uiState.update { it.copy(editingMealId = null) }
    }

    fun onDeleteMeal(meal: Meal) {
        if (meal.items.isBlank()) {
            removeMeal(meal)
        } else {
            _uiState.update { it.copy(mealToDelete = meal) }
        }
    }

    fun onConfirmDeleteMeal() {
        val meal = _uiState.value.mealToDelete ?: return
        removeMeal(meal)
        _uiState.update { it.copy(mealToDelete = null) }
    }

    fun onDismissDeleteMeal() {
        _uiState.update { it.copy(mealToDelete = null) }
    }

    private fun removeMeal(meal: Meal) {
        val dayMeals = _uiState.value.dayMeals.filter { it.id != meal.id }
        updateCurrentDayMeals(dayMeals)
        _uiState.update { it.copy(editingMealId = null) }
    }

    fun onAddMeal(mealNames: List<String>, extraMealName: String) {
        val dayMeals = _uiState.value.dayMeals
        val name = mealNames.getOrNull(dayMeals.size) ?: extraMealName
        val newMeal = Meal(PlanRepository.newMealId(), name, "", 0, "", "")
        updateCurrentDayMeals(dayMeals + newMeal)
        _uiState.update { it.copy(editingMealId = newMeal.id) }
    }

    fun onNotesChange(notes: String) {
        updatePlan { it.copy(notes = notes) }
    }

    fun onDiscardChanges() {
        _uiState.update { state ->
            state.copy(plan = state.savedPlan, editingMealId = null, selectedDay = null)
        }
    }

    fun onShowUnsavedDialog() {
        _uiState.update { it.copy(showUnsavedDialog = true) }
    }

    fun onDismissUnsavedDialog() {
        _uiState.update { it.copy(showUnsavedDialog = false) }
    }

    fun saveDraft(onSaved: () -> Unit) {
        val plan = _uiState.value.plan ?: return
        val cleanMeals = plan.meals.mapValues { entry ->
            entry.value.filter { it.items.isNotBlank() }
        }
        val draft = plan.copy(meals = cleanMeals, status = PlanStatus.DRAFT)
        viewModelScope.launch {
            PlanRepository.savePlan(draft)
            _uiState.update { it.copy(plan = draft, savedPlan = draft, editingMealId = null) }
            onSaved()
        }
    }
}
