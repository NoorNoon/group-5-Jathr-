package com.example.jather.data.repository

import com.example.jather.data.local.dao.UserDao
import com.example.jather.data.local.entity.ClientProfileEntity
import com.example.jather.data.local.entity.NotificationSettingEntity
import com.example.jather.data.local.entity.SpecialistProfileEntity
import com.example.jather.data.local.entity.UserAccountEntity
import com.example.jather.data.security.PasswordHasher
import java.util.UUID

class UserRepository(private val userDao: UserDao) {

    suspend fun registerClient(
        email: String,
        fullName: String,
        phone: String,
        password: String
    ): Result<String> {
        return try {
            val existing = userDao.getUserByEmail(email.trim())
            if (existing != null) {
                return Result.failure(Exception("البريد الإلكتروني مستخدم مسبقاً"))
            }

            val userId = UUID.randomUUID().toString()
            val (hash, salt) = PasswordHasher.hashPassword(password)
            val user = UserAccountEntity(
                userId = userId,
                email = email.trim(),
                fullName = fullName.trim(),
                phone = phone.trim(),
                role = "CLIENT",
                passwordHash = hash,
                passwordSalt = salt
            )

            val clientProfile = ClientProfileEntity(userId = userId)
            val notificationSetting = NotificationSettingEntity(userId = userId)

            userDao.registerClient(user, clientProfile, notificationSetting)
            Result.success(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerSpecialist(
        email: String,
        fullName: String,
        phone: String,
        password: String,
        licenseNumber: String,
        specialty: String,
        sessionFee: Double
    ): Result<String> {
        return try {
            val existing = userDao.getUserByEmail(email.trim())
            if (existing != null) {
                return Result.failure(Exception("البريد الإلكتروني مستخدم مسبقاً"))
            }

            val userId = UUID.randomUUID().toString()
            val (hash, salt) = PasswordHasher.hashPassword(password)
            val user = UserAccountEntity(
                userId = userId,
                email = email.trim(),
                fullName = fullName.trim(),
                phone = phone.trim(),
                role = "SPECIALIST",
                passwordHash = hash,
                passwordSalt = salt
            )

            val specialistProfile = SpecialistProfileEntity(
                userId = userId,
                licenseNumber = licenseNumber.trim(),
                specialty = specialty.trim(),
                sessionFee = sessionFee
            )
            val notificationSetting = NotificationSettingEntity(userId = userId)

            userDao.registerSpecialist(user, specialistProfile, notificationSetting)
            Result.success(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<UserAccountEntity> {
        return try {
            val user = userDao.getUserByEmail(email.trim())
            if (user == null) {
                return Result.failure(Exception("البريد الإلكتروني غير مسجل"))
            }

            val isValid = PasswordHasher.verifyPassword(password, user.passwordHash, user.passwordSalt)
            if (!isValid) {
                return Result.failure(Exception("كلمة المرور غير صحيحة"))
            }

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserById(userId: String): UserAccountEntity? {
        return userDao.getUserById(userId)
    }
}
