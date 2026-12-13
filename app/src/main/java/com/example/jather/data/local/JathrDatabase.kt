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
        UserAccountEntity::class,
        ClientProfileEntity::class,
        SpecialistProfileEntity::class,
        NotificationSettingEntity::class,
        CareAssignmentEntity::class,
        MedicalFileEntity::class,
        NotificationEntity::class,
        SpecialistConsultationSettingEntity::class,
        MessageEntity::class,
        SpecialistNoteEntity::class,
    ],
    version = 12,
    exportSchema = false
)
abstract class JathrDatabase : RoomDatabase() {

    abstract fun planDao(): PlanDao
    abstract fun userDao(): UserDao
    abstract fun userAccountDao(): UserAccountDao
    abstract fun availabilityDao(): AvailabilityDao
    abstract fun userDetailsDao(): UserDetailsDao
    abstract fun followUpDao(): FollowUpDao
    abstract fun subscriptionPackageDao(): SubscriptionPackageDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun careAssignmentDao(): CareAssignmentDao
    abstract fun medicalFileDao(): MedicalFileDao
    abstract fun notificationDao(): NotificationDao
    abstract fun specialistConsultationDao(): SpecialistConsultationDao
    abstract fun messageDao(): MessageDao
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

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `user_account` (
                        `user_id` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `full_name` TEXT NOT NULL,
                        `phone` TEXT NOT NULL,
                        `role` TEXT NOT NULL,
                        `auth_uid` TEXT,
                        `created_at` INTEGER NOT NULL,
                        `password_hash` TEXT NOT NULL,
                        `password_salt` TEXT NOT NULL,
                        PRIMARY KEY(`user_id`)
                    )
                """)
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_user_account_email` ON `user_account` (`email`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_user_account_auth_uid` ON `user_account` (`auth_uid`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `client_profile` (
                        `user_id` TEXT NOT NULL,
                        `age_years` INTEGER NOT NULL,
                        `gender` TEXT NOT NULL,
                        `height_cm` REAL NOT NULL,
                        `initial_weight_kg` REAL NOT NULL,
                        `target_weight_kg` REAL NOT NULL,
                        `health_goal` TEXT NOT NULL,
                        `conditions_text` TEXT NOT NULL,
                        `allergies` TEXT,
                        PRIMARY KEY(`user_id`),
                        FOREIGN KEY(`user_id`) REFERENCES `user_account`(`user_id`) ON DELETE RESTRICT
                    )
                """)

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `specialist_profile` (
                        `user_id` TEXT NOT NULL,
                        `license_number` TEXT NOT NULL,
                        `experience_years` INTEGER NOT NULL,
                        `specialty` TEXT NOT NULL,
                        `session_fee` REAL NOT NULL,
                        PRIMARY KEY(`user_id`),
                        FOREIGN KEY(`user_id`) REFERENCES `user_account`(`user_id`) ON DELETE RESTRICT
                    )
                """)
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_specialist_profile_license_number` ON `specialist_profile` (`license_number`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `notification_setting` (
                        `user_id` TEXT NOT NULL,
                        `in_app_enabled` INTEGER NOT NULL,
                        `email_enabled` INTEGER NOT NULL,
                        PRIMARY KEY(`user_id`),
                        FOREIGN KEY(`user_id`) REFERENCES `user_account`(`user_id`) ON DELETE CASCADE
                    )
                """)
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `care_assignment` (
                        `assignment_id` TEXT NOT NULL,
                        `client_id` TEXT NOT NULL,
                        `specialist_id` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `assigned_at` INTEGER NOT NULL,
                        PRIMARY KEY(`assignment_id`)
                    )
                """)
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `medical_file` (
                        `file_id` TEXT NOT NULL,
                        `client_id` TEXT NOT NULL,
                        `file_name` TEXT NOT NULL,
                        `file_uri` TEXT NOT NULL,
                        `file_type` TEXT NOT NULL,
                        `review_status` TEXT NOT NULL,
                        `uploaded_at` INTEGER NOT NULL,
                        PRIMARY KEY(`file_id`)
                    )
                """)
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `notification` (
                        `notification_id` TEXT NOT NULL,
                        `user_id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `message` TEXT NOT NULL,
                        `is_read` INTEGER NOT NULL,
                        `created_at` INTEGER NOT NULL,
                        PRIMARY KEY(`notification_id`)
                    )
                """)
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `specialist_consultation_setting` (
                        `user_id` TEXT NOT NULL,
                        `video_enabled` INTEGER NOT NULL,
                        `voice_enabled` INTEGER NOT NULL,
                        `text_enabled` INTEGER NOT NULL,
                        `fee` REAL NOT NULL,
                        `duration_minutes` INTEGER NOT NULL,
                        PRIMARY KEY(`user_id`)
                    )
                """)
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `message` (
                        `message_id` TEXT NOT NULL,
                        `sender_id` TEXT NOT NULL,
                        `receiver_id` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        `is_read` INTEGER NOT NULL,
                        PRIMARY KEY(`message_id`)
                    )
                """)
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `specialist_note` (
                        `note_id` TEXT NOT NULL,
                        `specialist_id` TEXT NOT NULL,
                        `client_id` TEXT NOT NULL,
                        `text` TEXT NOT NULL,
                        `created_at` INTEGER NOT NULL,
                        PRIMARY KEY(`note_id`)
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
                ).addMigrations(
                    MIGRATION_1_2, MIGRATION_2_3, MIGRATION_1_3,
                    MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6,
                    MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9,
                    MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12
                ).build().also { instance = it }
            }
        }
    }
}
