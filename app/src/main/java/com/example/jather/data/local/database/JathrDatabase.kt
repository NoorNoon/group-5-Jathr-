package com.example.jather.data.local.database

import android.content.Context
import com.example.jather.data.local.dao.UserDao
import com.example.jather.data.local.entity.ClientProfileEntity
import com.example.jather.data.local.entity.NotificationSettingEntity
import com.example.jather.data.local.entity.SpecialistProfileEntity
import com.example.jather.data.local.entity.UserAccountEntity

class JathrDatabase(private val context: Context) {
    companion object {
        private var INSTANCE: JathrDatabase? = null
        fun getDatabase(context: Context): JathrDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = JathrDatabase(context)
                INSTANCE = instance
                instance
            }
        }
    }

    fun userDao(): UserDao {
        return object : UserDao {
            override suspend fun insertUser(user: UserAccountEntity) {}
            override suspend fun insertClientProfile(profile: ClientProfileEntity) {}
            override suspend fun insertSpecialistProfile(profile: SpecialistProfileEntity) {}
            override suspend fun insertNotificationSetting(setting: NotificationSettingEntity) {}
            override suspend fun getUserByEmail(email: String): UserAccountEntity? = null
            override suspend fun getUserById(userId: String): UserAccountEntity? = null
            override suspend fun getClientProfile(userId: String): ClientProfileEntity? = null
            override suspend fun getSpecialistProfile(userId: String): SpecialistProfileEntity? = null
            override suspend fun getNotificationSetting(userId: String): NotificationSettingEntity? = null
        }
    }
}
