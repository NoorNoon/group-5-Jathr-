package com.example.jather.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.jather.data.security.PasswordHasher
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RoomAuthInstrumentationTest {
    private lateinit var db: JathrDatabase
    private lateinit var dao: UserAccountDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, JathrDatabase::class.java).build()
        dao = db.userAccountDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun testClientRegistrationAndRetrieval() = runBlocking {
        val userId = UUID.randomUUID().toString()
        val (hash, salt) = PasswordHasher.hashPassword("Password123!")
        val user = UserAccountEntity(
            userId = userId,
            email = "client@jather.com",
            fullName = "سارة أحمد",
            phone = "0512345678",
            role = "CLIENT",
            authUid = "local_auth_$userId",
            passwordHash = hash,
            passwordSalt = salt
        )
        val clientProfile = ClientProfileEntity(userId = userId, ageYears = 26, gender = "أنثى", heightCm = 165.0, initialWeightKg = 70.0, targetWeightKg = 60.0, healthGoal = "إنقاص الوزن")
        val notificationSetting = NotificationSettingEntity(userId = userId)

        dao.insertUser(user)
        dao.insertClientProfile(clientProfile)
        dao.insertNotificationSetting(notificationSetting)

        val retrieved = dao.getUserByEmail("client@jather.com")
        assertNotNull(retrieved)
        assertEquals("سارة أحمد", retrieved?.fullName)
        assertEquals("CLIENT", retrieved?.role)

        val profile = dao.getClientProfile(userId)
        assertNotNull(profile)
        assertEquals(26, profile?.ageYears)
        assertEquals(70.0, profile?.initialWeightKg ?: 0.0, 0.01)
    }

    @Test
    fun testDuplicateEmailRejection() = runBlocking {
        val userId1 = UUID.randomUUID().toString()
        val (hash1, salt1) = PasswordHasher.hashPassword("Pass1")
        val user1 = UserAccountEntity(
            userId = userId1,
            email = "shared@jather.com",
            fullName = "محمد",
            phone = "0500000000",
            role = "CLIENT",
            passwordHash = hash1,
            passwordSalt = salt1
        )
        dao.insertUser(user1)

        val userId2 = UUID.randomUUID().toString()
        val (hash2, salt2) = PasswordHasher.hashPassword("Pass2")
        val user2 = UserAccountEntity(
            userId = userId2,
            email = "shared@jather.com",
            fullName = "خالد",
            phone = "0511111111",
            role = "CLIENT",
            passwordHash = hash2,
            passwordSalt = salt2
        )

        try {
            dao.insertUser(user2)
            fail("Expected SQLiteConstraintException due to duplicate email index")
        } catch (e: Exception) {
            assertTrue(true)
        }
    }
}
