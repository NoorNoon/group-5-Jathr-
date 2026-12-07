package com.example.jather.data.model

import androidx.annotation.StringRes
import com.example.jather.R

enum class WeekDay(@StringRes val labelRes: Int) {
    SUN(R.string.day_sun),
    MON(R.string.day_mon),
    TUE(R.string.day_tue),
    WED(R.string.day_wed),
    THU(R.string.day_thu),
    FRI(R.string.day_fri),
    SAT(R.string.day_sat)
}

enum class PlanStatus(@StringRes val labelRes: Int) {
    DRAFT(R.string.plan_status_draft),
    PUBLISHED(R.string.plan_status_published)
}

data class Client(
    val id: Int,
    val name: String
)

data class Meal(
    val id: Int,
    val name: String,
    val time: String,
    val calories: Int,
    val items: String,
    val alternatives: String
)

data class DietPlan(
    val id: Int,
    val clientId: Int,
    val clientName: String,
    val week: Int,
    val status: PlanStatus,
    val meals: Map<WeekDay, List<Meal>>,
    val notes: String
) {
    fun days(): List<WeekDay> {
        return WeekDay.entries.filter { meals.containsKey(it) }
    }

    fun mealsFor(day: WeekDay): List<Meal> {
        return meals[day] ?: emptyList()
    }

    fun caloriesFor(day: WeekDay): Int {
        return mealsFor(day).sumOf { it.calories }
    }

    fun weeklyCalories(): Int {
        return days().sumOf { caloriesFor(it) }
    }

    fun averageCalories(): Int {
        val days = days()
        if (days.isEmpty()) return 0
        return days.sumOf { caloriesFor(it) } / days.size
    }
}
