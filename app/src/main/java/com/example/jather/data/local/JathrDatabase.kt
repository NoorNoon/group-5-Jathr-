package com.example.jather.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        NutritionPlanEntity::class,
        MealEntity::class,
        UserProfileEntity::class,
        AvailabilityEntity::class,
        UserDetailsEntity::class,
        FollowUpEntity::class,
        SubscriptionPackageEntity::class,
        AppointmentEntity::class,
        UserSubscriptionEntity::class,
        SpecialistNoteEntity::class,
    ],
    version = 9,
    exportSchema = false
)
abstract class JathrDatabase : RoomDatabase() {

    abstract fun planDao(): PlanDao
    abstract fun userDao(): UserDao
    abstract fun availabilityDao(): AvailabilityDao
    abstract fun userDetailsDao(): UserDetailsDao
    abstract fun followUpDao(): FollowUpDao
    abstract fun subscriptionPackageDao(): SubscriptionPackageDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun specialistNoteDao(): SpecialistNoteDao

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

        // Adds the specialist weekly availability table. Existing tables and rows are untouched.
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `availability` (
                        `id` TEXT NOT NULL,
                        `specialistId` TEXT NOT NULL,
                        `dayOfWeek` INTEGER NOT NULL,
                        `startTime` TEXT NOT NULL,
                        `endTime` TEXT NOT NULL,
                        `isEnabled` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                """)
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_availability_specialistId_dayOfWeek` ON `availability` (`specialistId`, `dayOfWeek`)")
            }
        }

        // Adds the extra profile data table (phone, health data, professional data). Nothing else changes.
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `user_details` (
                        `uid` TEXT NOT NULL,
                        `phone` TEXT NOT NULL,
                        `gender` TEXT NOT NULL,
                        `birthDate` TEXT NOT NULL,
                        `heightCm` TEXT NOT NULL,
                        `weightKg` TEXT NOT NULL,
                        `goal` TEXT NOT NULL,
                        `chronicConditions` TEXT NOT NULL,
                        `allergies` TEXT NOT NULL,
                        `specialization` TEXT NOT NULL,
                        `qualification` TEXT NOT NULL,
                        `certificates` TEXT NOT NULL,
                        `yearsOfExperience` TEXT NOT NULL,
                        `workplace` TEXT NOT NULL,
                        PRIMARY KEY(`uid`)
                    )
                """)
            }
        }

        // Adds the weekly follow-up table without changing existing tables.
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
            CREATE TABLE IF NOT EXISTS `weekly_followup` (
                `followUpId` TEXT NOT NULL,
                `clientId` TEXT NOT NULL,
                `careId` TEXT,
                `weekStartDate` TEXT NOT NULL,
                `weightKg` REAL NOT NULL,
                `waistCm` REAL,
                `adherenceLevel` TEXT NOT NULL,
                `waterIntakeBand` TEXT NOT NULL,
                `energyLevel` TEXT NOT NULL,
                `difficulty` TEXT NOT NULL,
                `clientNotes` TEXT NOT NULL,
                `requestPlanChange` INTEGER NOT NULL,
                `reviewStatus` TEXT NOT NULL,
                `submittedAt` INTEGER NOT NULL,
                PRIMARY KEY(`followUpId`)
            )
        """)

                db.execSQL("""
            CREATE UNIQUE INDEX IF NOT EXISTS
            `index_weekly_followup_clientId_weekStartDate`
            ON `weekly_followup` (`clientId`, `weekStartDate`)
        """)
            }
        }

        // Adds subscription package table.
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `subscription_package` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `price` REAL NOT NULL,
                        `duration` TEXT NOT NULL,
                        `badge` TEXT,
                        `isRecommended` INTEGER NOT NULL,
                        `description` TEXT NOT NULL,
                        `features` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                """)
            }
        }

        // Adds appointment and user_subscription tables.
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `appointment` (
                        `id` TEXT NOT NULL,
                        `referenceNumber` TEXT NOT NULL,
                        `clientId` TEXT NOT NULL,
                        `specialistId` TEXT NOT NULL,
                        `specialistName` TEXT NOT NULL,
                        `sessionType` TEXT NOT NULL,
                        `appointmentDate` TEXT NOT NULL,
                        `appointmentTime` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `price` REAL NOT NULL,
                        `vat` REAL NOT NULL,
                        `totalPrice` REAL NOT NULL,
                        `paymentStatus` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                """)
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `user_subscription` (
                        `id` TEXT NOT NULL,
                        `clientId` TEXT NOT NULL,
                        `packageId` TEXT NOT NULL,
                        `packageName` TEXT NOT NULL,
                        `startDate` TEXT NOT NULL,
                        `endDate` TEXT NOT NULL,
                        `price` REAL NOT NULL,
                        `status` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `invoiceNumber` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                """)
            }
        }

        // Adds specialist note table.
        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `specialist_note` (
                        `id` TEXT NOT NULL,
                        `clientUid` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                """)
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_specialist_note_clientUid` ON `specialist_note` (`clientUid`)")
            }
        }

        fun getInstance(context: Context): JathrDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    JathrDatabase::class.java,
                    "jathr.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_1_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9)
                 .build().also { instance = it }
            }
        }
    }
}
