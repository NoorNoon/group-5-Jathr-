package com.example.jather.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class JathrDatabaseMigrationTest {

    private val TEST_DB = "migration-test"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        JathrDatabase::class.java.canonicalName,
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    @Throws(IOException::class)
    fun migrate1To2To3() {
        val db = helper.createDatabase(TEST_DB, 1).apply {
            execSQL("INSERT INTO nutrition_plan (id, clientId, clientName, week, status, days, notes) VALUES (1, 1, 'سارة', 1, 'PUBLISHED', 'SUN', 'ملاحظات')")
            close()
        }

        helper.runMigrationsAndValidate(TEST_DB, 3, true, JathrDatabase.MIGRATION_1_2, JathrDatabase.MIGRATION_2_3, JathrDatabase.MIGRATION_1_3).use { migratedDb ->
            migratedDb.query("SELECT * FROM nutrition_plan").use { cursor ->
                assertEquals(true, cursor.moveToFirst())
                assertEquals(1, cursor.getInt(cursor.getColumnIndexOrThrow("id")))
                assertEquals("سارة", cursor.getString(cursor.getColumnIndexOrThrow("clientName")))
            }
        }
    }

    @Test
    @Throws(IOException::class)
    fun migrate6To7() {
        helper.createDatabase(TEST_DB, 6).apply {
            execSQL("""
                INSERT INTO user_profile (uid, email, name, isSpecialist, createdAt)
                VALUES ('u1', 'test@jather.com', 'سارة', 0, 1000)
            """)
            execSQL("""
                INSERT INTO nutrition_plan (id, clientId, clientName, week, status, days, notes)
                VALUES (1, 1, 'سارة', 1, 'PUBLISHED', 'SUN', 'ملاحظات')
            """)
            execSQL("""
                INSERT INTO weekly_followup (
                    followUpId, clientId, weekStartDate, weightKg, adherenceLevel,
                    waterIntakeBand, energyLevel, difficulty, clientNotes, requestPlanChange,
                    reviewStatus, submittedAt
                ) VALUES (
                    'f1', 'u1', '2025-01-01', 70.0, 'HIGH',
                    '2L', 'HIGH', 'NONE', 'Notes', 0,
                    'NEW', 10000
                )
            """)
            close()
        }

        helper.runMigrationsAndValidate(
            TEST_DB,
            7,
            true,
            JathrDatabase.MIGRATION_6_7
        ).use { migratedDb ->
            migratedDb.query("SELECT * FROM user_profile WHERE uid = 'u1'").use { cursor ->
                assertEquals(true, cursor.moveToFirst())
                assertEquals("سارة", cursor.getString(cursor.getColumnIndexOrThrow("name")))
            }
            migratedDb.query("SELECT * FROM nutrition_plan WHERE id = 1").use { cursor ->
                assertEquals(true, cursor.moveToFirst())
                assertEquals("سارة", cursor.getString(cursor.getColumnIndexOrThrow("clientName")))
            }
            migratedDb.query("SELECT * FROM weekly_followup WHERE followUpId = 'f1'").use { cursor ->
                assertEquals(true, cursor.moveToFirst())
                assertEquals("u1", cursor.getString(cursor.getColumnIndexOrThrow("clientId")))
            }
            migratedDb.query("SELECT * FROM subscription_package").use { cursor ->
                assertEquals(false, cursor.moveToFirst())
            }
        }
    }

    @Test
    @Throws(IOException::class)
    fun migrate7To8() {
        helper.createDatabase(TEST_DB, 7).apply {
            execSQL("""
                INSERT INTO subscription_package (id, title, price, duration, badge, isRecommended, description, features)
                VALUES ('p1', 'الباقة الأساسية', 150.0, 'شهرياً', 'بداية', 0, 'وصف', 'ميزة1||ميزة2')
            """)
            close()
        }

        helper.runMigrationsAndValidate(
            TEST_DB,
            8,
            true,
            JathrDatabase.MIGRATION_7_8
        ).use { migratedDb ->
            migratedDb.query("SELECT * FROM subscription_package WHERE id = 'p1'").use { cursor ->
                assertEquals(true, cursor.moveToFirst())
                assertEquals("الباقة الأساسية", cursor.getString(cursor.getColumnIndexOrThrow("title")))
            }
            migratedDb.query("SELECT * FROM appointment").use { cursor ->
                assertEquals(false, cursor.moveToFirst())
            }
            migratedDb.query("SELECT * FROM user_subscription").use { cursor ->
                assertEquals(false, cursor.moveToFirst())
            }
        }
    }

    @Test
    @Throws(IOException::class)
    fun migrate8To9() {
        helper.createDatabase(TEST_DB, 8).apply {
            execSQL("""
                INSERT INTO appointment (id, referenceNumber, clientId, specialistId, specialistName, sessionType, appointmentDate, appointmentTime, notes, price, vat, totalPrice, paymentStatus, createdAt)
                VALUES ('a1', 'REF001', 'c1', 's1', 'د. أحمد', 'استشارة', '2025-01-10', '10:00', 'ملاحظات', 150.0, 22.5, 172.5, 'PAID', 1000)
            """)
            close()
        }

        helper.runMigrationsAndValidate(
            TEST_DB,
            9,
            true,
            JathrDatabase.MIGRATION_8_9
        ).use { migratedDb ->
            migratedDb.query("SELECT * FROM appointment WHERE id = 'a1'").use { cursor ->
                assertEquals(true, cursor.moveToFirst())
                assertEquals("REF001", cursor.getString(cursor.getColumnIndexOrThrow("referenceNumber")))
            }
            migratedDb.query("SELECT * FROM user_account").use { cursor ->
                assertEquals(false, cursor.moveToFirst())
            }
        }
    }
}
