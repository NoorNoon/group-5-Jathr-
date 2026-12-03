package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanDao {

    @Transaction
    @Query("SELECT * FROM nutrition_plan ORDER BY week")
    fun observePlans(): Flow<List<PlanWithMeals>>

    @Query("SELECT COUNT(*) FROM nutrition_plan")
    suspend fun countPlans(): Int

    @Upsert
    suspend fun upsertPlan(plan: NutritionPlanEntity)

    @Query("DELETE FROM meal WHERE planId = :planId")
    suspend fun deleteMealsForPlan(planId: Int)

    @Insert
    suspend fun insertMeals(meals: List<MealEntity>)

    @Query("UPDATE nutrition_plan SET status = :status WHERE id = :planId")
    suspend fun updateStatus(planId: Int, status: String)

    @Query("DELETE FROM nutrition_plan WHERE id = :planId")
    suspend fun deletePlan(planId: Int)

    @Transaction
    suspend fun savePlanWithMeals(plan: NutritionPlanEntity, meals: List<MealEntity>) {
        upsertPlan(plan)
        deleteMealsForPlan(plan.id)
        insertMeals(meals)
    }
}
