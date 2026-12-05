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
}
