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

    @Test
    fun toMealEntities_startsPositionsAgainForEachDay() {
        val twoDays = plan.copy(
            meals = mapOf(
                WeekDay.SUN to listOf(Meal(0, "الفطور", "8:00", 300, "شوفان", "")),
                WeekDay.MON to listOf(
                    Meal(0, "الفطور", "8:00", 300, "بيض", ""),
                    Meal(0, "الغداء", "1:00", 500, "أرز", "")
                )
            )
        )
        val meals = twoDays.toMealEntities()
        assertEquals(listOf("SUN", "MON", "MON"), meals.map { it.day })
        assertEquals(listOf(0, 0, 1), meals.map { it.position })
    }

    @Test
    fun roundTrip_keepsEmptyDays() {
        val restored = PlanWithMeals(plan.toEntity(), plan.toMealEntities()).toDietPlan()
        assertEquals(emptyList<Meal>(), restored.mealsFor(WeekDay.WED))
        assertEquals(true, WeekDay.WED in restored.days())
    }
}
