package com.example.jather.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [NutritionPlanEntity::class, MealEntity::class],
    version = 1,
    exportSchema = false
)
abstract class JathrDatabase : RoomDatabase() {

    abstract fun planDao(): PlanDao

    companion object {
        @Volatile
        private var instance: JathrDatabase? = null

        fun getInstance(context: Context): JathrDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    JathrDatabase::class.java,
                    "jathr.db"
                ).build().also { instance = it }
            }
        }
    }
}
