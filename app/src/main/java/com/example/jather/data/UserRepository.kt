package com.example.jather.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.database.sqlite.SQLiteConstraintException
import com.example.jather.data.local.ClientProfileEntity
import com.example.jather.data.local.JathrDatabase
import com.example.jather.data.local.NotificationSettingEntity
import com.example.jather.data.local.SpecialistProfileEntity
import com.example.jather.data.local.UserAccountDao
import com.example.jather.data.local.UserAccountEntity
import com.example.jather.data.local.UserDetailsEntity
import com.example.jather.data.local.UserProfileEntity
import com.example.jather.data.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Repository handling local Room-only authentication, account creation, password hashing,
 * and session management, maintaining bidirectional consistency with team profile entities.
 */
object UserRepository {
    private var userDao: UserAccountDao? = null
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
        SessionManager.init(context)
        if (userDao == null) {
            userDao = JathrDatabase.getInstance(context).userAccountDao()
        }
    }

    private fun isDebugBuild(): Boolean {
        val ctx = appContext ?: return true
        return try {
            (ctx.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        } catch (_: Exception) {
            true
        }
    }

    /**
     * Registers a new client securely in Room using PBKDF2 hashing, setting up account,
     * notification settings, and synchronizing with team's user_profile and user_details.
     */
    suspend fun registerClient(
        email: String,
        fullName: String,
        phone: String,
        password: String
    ): Result<UserAccountEntity> = withContext(Dispatchers.IO) {
        try {
            val dao = userDao ?: return@withContext Result.failure(IllegalStateException("UserRepository not initialized"))
            val trimmedEmail = email.trim().lowercase()

            val existing = dao.getUserByEmail(trimmedEmail)
            if (existing != null) {
                return@withContext Result.failure(Exception("البريد الإلكتروني مستخدم مسبقاً"))
            }

            val userId = UUID.randomUUID().toString()
            val (hash, salt) = PasswordHasher.hashPassword(password)

            // auth_uid serves as the stable local identifier replacing Firebase Auth UID in offline Room-only mode
            val user = UserAccountEntity(
                userId = userId,
                email = trimmedEmail,
                fullName = fullName.trim(),
                phone = phone.trim(),
                role = "CLIENT",
                authUid = "local_auth_$userId",
                passwordHash = hash,
                passwordSalt = salt
            )

            val notificationSetting = NotificationSettingEntity(userId = userId)

            val legacyUser = UserProfileEntity(
                uid = userId,
                email = trimmedEmail,
                name = fullName.trim(),
                isSpecialist = false
            )
            val legacyDetails = UserDetailsEntity(
                uid = userId,
                phone = phone.trim()
            )

            dao.registerClient(user, notificationSetting, legacyUser, legacyDetails)
            SessionManager.saveSession(userId, "CLIENT")
            Result.success(user)
        } catch (e: SQLiteConstraintException) {
            Result.failure(Exception("البريد الإلكتروني مسجل بالفعل أو بيانات غير صالحة"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Registers a specialist. Preserves team's authorization policy: self-entered license numbers
     * do not automatically grant verified specialist status; isSpecialist defaults to false until approved.
     */
    suspend fun registerSpecialist(
        email: String,
        fullName: String,
        phone: String,
        password: String,
        licenseNumber: String,
        specialty: String,
        sessionFee: Double,
        experienceYears: Int = 0
    ): Result<UserAccountEntity> = withContext(Dispatchers.IO) {
        try {
            val dao = userDao ?: return@withContext Result.failure(IllegalStateException("UserRepository not initialized"))
            val trimmedEmail = email.trim().lowercase()
            val trimmedLicense = licenseNumber.trim()

            val existing = dao.getUserByEmail(trimmedEmail)
            if (existing != null) {
                return@withContext Result.failure(Exception("البريد الإلكتروني مستخدم مسبقاً"))
            }

            val userId = UUID.randomUUID().toString()
            val (hash, salt) = PasswordHasher.hashPassword(password)

            val user = UserAccountEntity(
                userId = userId,
                email = trimmedEmail,
                fullName = fullName.trim(),
                phone = phone.trim(),
                role = "SPECIALIST",
                authUid = "local_auth_$userId",
                passwordHash = hash,
                passwordSalt = salt
            )

            val specialistProfile = SpecialistProfileEntity(
                userId = userId,
                licenseNumber = trimmedLicense,
                experienceYears = experienceYears,
                specialty = specialty.trim(),
                sessionFee = sessionFee
            )
            val notificationSetting = NotificationSettingEntity(userId = userId)

            // Preserve team's authorization policy: self-entered license is pending verification
            val legacyUser = UserProfileEntity(
                uid = userId,
                email = trimmedEmail,
                name = fullName.trim(),
                isSpecialist = false
            )
            val legacyDetails = UserDetailsEntity(
                uid = userId,
                phone = phone.trim(),
                specialization = specialty.trim(),
                yearsOfExperience = experienceYears.toString()
            )

            dao.registerSpecialist(user, specialistProfile, notificationSetting, legacyUser, legacyDetails)
            SessionManager.saveSession(userId, "SPECIALIST")
            Result.success(user)
        } catch (e: SQLiteConstraintException) {
            Result.failure(Exception("البريد الإلكتروني أو رقم الترخيص المهني مسجل مسبقاً"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, password: String): Result<UserAccountEntity> = withContext(Dispatchers.IO) {
        try {
            val dao = userDao ?: return@withContext Result.failure(IllegalStateException("UserRepository not initialized"))
            val trimmedEmail = email.trim().lowercase()

            val user = dao.getUserByEmail(trimmedEmail)
            if (user == null) {
                return@withContext Result.failure(Exception("البريد الإلكتروني غير مسجل"))
            }

            val isValid = PasswordHasher.verifyPassword(password, user.passwordHash, user.passwordSalt)
            if (!isValid) {
                return@withContext Result.failure(Exception("كلمة المرور غير صحيحة"))
            }

            SessionManager.saveSession(user.userId, user.role)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Logs in with Demo accounts. Strictly restricted to debug builds. Retrieves existing demo accounts
     * rather than inserting them repeatedly.
     */
    suspend fun loginDemo(isSpecialist: Boolean, name: String = "مستخدم تجريبي (Demo)"): Result<UserAccountEntity> = withContext(Dispatchers.IO) {
        if (!isDebugBuild()) {
            return@withContext Result.failure(SecurityException("Demo mode is disabled in release builds"))
        }
        try {
            val dao = userDao ?: return@withContext Result.failure(IllegalStateException("UserRepository not initialized"))
            val userId = if (isSpecialist) "demo_specialist_uid" else "demo_client_uid"
            val email = if (isSpecialist) "specialist.demo@jather.com" else "client.demo@jather.com"
            val role = if (isSpecialist) "SPECIALIST" else "CLIENT"

            // Retrieve existing demo account rather than inserting repeatedly
            val existing = dao.getUserById(userId) ?: dao.getUserByEmail(email)
            if (existing != null) {
                SessionManager.saveSession(existing.userId, existing.role)
                return@withContext Result.success(existing)
            }

            val (hash, salt) = PasswordHasher.hashPassword("demo123456")
            val user = UserAccountEntity(
                userId = userId,
                email = email,
                fullName = name,
                phone = "0500000000",
                role = role,
                authUid = "local_auth_$userId",
                passwordHash = hash,
                passwordSalt = salt
            )
            dao.insertUser(user)

            val legacyUser = UserProfileEntity(
                uid = userId,
                email = email,
                name = name,
                isSpecialist = isSpecialist
            )
            dao.insertLegacyUser(legacyUser)

            SessionManager.saveSession(userId, role)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetPassword(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        Result.failure(Exception("استعادة كلمة المرور عبر البريد غير متاحة في النسخة المحلية (Room Only)."))
    }

    fun logout() {
        SessionManager.clear()
    }
}
