package com.example.jather.data.local

import com.example.jather.data.model.DietPlan
import com.example.jather.data.model.Meal
import com.example.jather.data.model.PlanStatus
import com.example.jather.data.model.WeekDay
import org.junit.Assert.assertEquals
import org.junit.Test

class PlanMappersTest {

    private val plan = DietPlan(
        id = 5,
        clientId = 3,
        clientName = "هند الشهري",
        week = 2,
        status = PlanStatus.PUBLISHED,
        meals = mapOf(
            WeekDay.SUN to listOf(
                Meal(0, "الفطور", "8:00", 350, "شوفان", ""),
                Meal(0, "الغداء", "1:00", 600, "دجاج", "سمك")
            ),
            WeekDay.WED to emptyList()
        ),
        notes = "اشربي ماء"
    )

    @Test
    fun toEntity_storesDaysAndStatusAsText() {
        val entity = plan.toEntity()
        assertEquals("SUN,WED", entity.days)
        assertEquals("PUBLISHED", entity.status)
    }

    @Test
    fun toMealEntities_keepsMealOrderPerDay() {
        val meals = plan.toMealEntities()
        assertEquals(2, meals.size)
        assertEquals(listOf(0, 1), meals.map { it.position })
        assertEquals(listOf("الفطور", "الغداء"), meals.map { it.name })
    }

    @Test
    fun roundTrip_returnsSamePlan() {
        val restored = PlanWithMeals(plan.toEntity(), plan.toMealEntities().reversed()).toDietPlan()
        assertEquals(plan.days(), restored.days())
        assertEquals(plan.mealsFor(WeekDay.SUN).map { it.name }, restored.mealsFor(WeekDay.SUN).map { it.name })
        assertEquals(plan.notes, restored.notes)
        assertEquals(plan.status, restored.status)
    }
}
