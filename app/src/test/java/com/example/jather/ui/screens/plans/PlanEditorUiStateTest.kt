package com.example.jather.ui.screens.plans

import com.example.jather.data.model.DietPlan
import com.example.jather.data.model.Meal
import com.example.jather.data.model.PlanStatus
import com.example.jather.data.model.WeekDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanEditorUiStateTest {

    private val breakfast = Meal(1, "الفطور", "8:00", 350, "شوفان", "")

    private val plan = DietPlan(
        id = 1,
        clientId = 2,
        clientName = "نورة القحطاني",
        week = 1,
        status = PlanStatus.DRAFT,
        meals = mapOf(WeekDay.MON to listOf(breakfast), WeekDay.SUN to emptyList()),
        notes = ""
    )

    @Test
    fun currentDay_isFirstDayWhenNothingSelected() {
        val state = PlanEditorUiState(plan = plan, savedPlan = plan)
        assertEquals(WeekDay.SUN, state.currentDay)
    }

    @Test
    fun currentDay_followsSelectedDay() {
        val state = PlanEditorUiState(plan = plan, savedPlan = plan, selectedDay = WeekDay.MON)
        assertEquals(listOf(breakfast), state.dayMeals)
    }

    @Test
    fun hasChanges_isTrueOnlyWhenPlanDiffersFromSaved() {
        assertFalse(PlanEditorUiState(plan = plan, savedPlan = plan).hasChanges)
        assertTrue(PlanEditorUiState(plan = plan.copy(notes = "ماء"), savedPlan = plan).hasChanges)
    }

    @Test
    fun canPreview_needsAtLeastOneWrittenMeal() {
        assertTrue(PlanEditorUiState(plan = plan).canPreview)
        val empty = plan.copy(meals = mapOf(WeekDay.SUN to listOf(breakfast.copy(items = ""))))
        assertFalse(PlanEditorUiState(plan = empty).canPreview)
    }
}
