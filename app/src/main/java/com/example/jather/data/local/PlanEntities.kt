package com.example.jather.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "nutrition_plan")
data class NutritionPlanEntity(
    @PrimaryKey val id: Int,
    val clientId: Int,
    val clientName: String,
    val week: Int,
    val status: String,
    val days: String,
    val notes: String
)

@Entity(
    tableName = "meal",
    foreignKeys = [
        ForeignKey(
            entity = NutritionPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("planId")]
)
data class MealEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val planId: Int,
    val day: String,
    val position: Int,
    val name: String,
    val time: String,
    val calories: Int,
    val items: String,
    val alternatives: String
)

data class PlanWithMeals(
    @Embedded val plan: NutritionPlanEntity,
    @Relation(parentColumn = "id", entityColumn = "planId")
    val meals: List<MealEntity>
)
