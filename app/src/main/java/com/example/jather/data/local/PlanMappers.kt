package com.example.jather.data.local

import com.example.jather.data.model.DietPlan
import com.example.jather.data.model.Meal
import com.example.jather.data.model.PlanStatus
import com.example.jather.data.model.WeekDay

fun PlanWithMeals.toDietPlan(): DietPlan {
    val planDays = plan.days
        .split(",")
        .filter { it.isNotBlank() }
        .map { WeekDay.valueOf(it) }
    val mealsByDay = meals
        .sortedBy { it.position }
        .groupBy { WeekDay.valueOf(it.day) }
        .mapValues { entry -> entry.value.map { it.toMeal() } }
    return DietPlan(
        id = plan.id,
        clientId = plan.clientId,
        clientName = plan.clientName,
        week = plan.week,
        status = PlanStatus.valueOf(plan.status),
        meals = planDays.associateWith { day -> mealsByDay[day] ?: emptyList() },
        notes = plan.notes
    )
}

fun MealEntity.toMeal(): Meal {
    return Meal(
        id = id,
        name = name,
        time = time,
        calories = calories,
        items = items,
        alternatives = alternatives
    )
}

fun DietPlan.toEntity(): NutritionPlanEntity {
    return NutritionPlanEntity(
        id = id,
        clientId = clientId,
        clientName = clientName,
        week = week,
        status = status.name,
        days = days().joinToString(",") { it.name },
        notes = notes
    )
}

fun DietPlan.toMealEntities(): List<MealEntity> {
    return days().flatMap { day ->
        mealsFor(day).mapIndexed { index, meal ->
            MealEntity(
                planId = id,
                day = day.name,
                position = index,
                name = meal.name,
                time = meal.time,
                calories = meal.calories,
                items = meal.items,
                alternatives = meal.alternatives
            )
        }
    }
}
