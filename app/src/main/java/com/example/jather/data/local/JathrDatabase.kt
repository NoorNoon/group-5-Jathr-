package com.example.jather.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [NutritionPlanEntity::class, MealEntity::class, UserProfileEntity::class],
    version = 3,
    exportSchema = false
)
abstract class JathrDatabase : RoomDatabase() {

    abstract fun planDao(): PlanDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var instance: JathrDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `user_profile` (
                        `email` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `passwordHash` TEXT NOT NULL,
                        `isSpecialist` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`email`)
                    )
                """)
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `user_profile`")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `user_profile` (
                        `uid` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `isSpecialist` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`uid`)
                    )
                """)
            }
        }

        val MIGRATION_1_3 = object : Migration(1, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `user_profile` (
                        `uid` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `isSpecialist` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`uid`)
                    )
                """)
            }
        }

        fun getInstance(context: Context): JathrDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    JathrDatabase::class.java,
                    "jathr.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_1_3)
                 .build().also { instance = it }
            }
        }
    }
}
