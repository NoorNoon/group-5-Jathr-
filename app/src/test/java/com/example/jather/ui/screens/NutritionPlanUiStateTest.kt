package com.example.jather.ui.screens.plans

import com.example.jather.data.model.DietPlan
import com.example.jather.data.model.PlanStatus
import com.example.jather.data.model.WeekDay
import com.example.jather.ui.screens.NutritionPlanUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionPlanUiStateTest {

    private val plan = DietPlan(
        id = 3,
        clientId = 2,
        clientName = "نورة القحطاني",
        week = 2,
        status = PlanStatus.PUBLISHED,
        meals = mapOf(WeekDay.TUE to emptyList(), WeekDay.THU to emptyList()),
        notes = ""
    )

    @Test
    fun startsLoadingWithNoPlan() {
        val state = NutritionPlanUiState()
        assertTrue(state.isLoading)
        assertNull(state.currentDay)
    }

    @Test
    fun currentDay_ignoresDayNotInPlan() {
        val state = NutritionPlanUiState(isLoading = false, plan = plan, selectedDay = WeekDay.SUN)
        assertEquals(WeekDay.TUE, state.currentDay)
    }

    @Test
    fun currentDay_usesSelectedDayFromPlan() {
        val state = NutritionPlanUiState(isLoading = false, plan = plan, selectedDay = WeekDay.THU)
        assertEquals(WeekDay.THU, state.currentDay)
    }
}
