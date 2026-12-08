package com.example.jather.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DietPlanTest {

    private fun meal(id: Int, calories: Int) = Meal(
        id = id,
        name = "meal $id",
        time = "8:00",
        calories = calories,
        items = "",
        alternatives = ""
    )

    private val plan = DietPlan(
        id = 1,
        clientId = 2,
        clientName = "نورة القحطاني",
        week = 1,
        status = PlanStatus.DRAFT,
        meals = mapOf(
            WeekDay.MON to listOf(meal(3, 500)),
            WeekDay.SUN to listOf(meal(1, 300), meal(2, 400))
        ),
        notes = ""
    )

    @Test
    fun days_areSortedByWeekOrder() {
        assertEquals(listOf(WeekDay.SUN, WeekDay.MON), plan.days())
    }

    @Test
    fun caloriesFor_sumsMealsOfThatDay() {
        assertEquals(700, plan.caloriesFor(WeekDay.SUN))
        assertEquals(0, plan.caloriesFor(WeekDay.TUE))
    }

    @Test
    fun weeklyCalories_sumsAllDays() {
        assertEquals(1200, plan.weeklyCalories())
    }

    @Test
    fun averageCalories_dividesTotalByDays() {
        assertEquals(600, plan.averageCalories())
    }

    @Test
    fun averageCalories_isZeroForEmptyPlan() {
        assertEquals(0, plan.copy(meals = emptyMap()).averageCalories())
    }
}
