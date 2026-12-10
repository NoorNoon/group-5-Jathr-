package com.example.jather.data.local.dao

import com.example.jather.data.local.entity.ClientProfileEntity
import com.example.jather.data.local.entity.NotificationSettingEntity
import com.example.jather.data.local.entity.SpecialistProfileEntity
import com.example.jather.data.local.entity.UserAccountEntity

interface UserDao {
    suspend fun insertUser(user: UserAccountEntity)
    suspend fun insertClientProfile(profile: ClientProfileEntity)
    suspend fun insertSpecialistProfile(profile: SpecialistProfileEntity)
    suspend fun insertNotificationSetting(setting: NotificationSettingEntity)
    suspend fun getUserByEmail(email: String): UserAccountEntity?
    suspend fun getUserById(userId: String): UserAccountEntity?
    suspend fun getClientProfile(userId: String): ClientProfileEntity?
    suspend fun getSpecialistProfile(userId: String): SpecialistProfileEntity?
    suspend fun getNotificationSetting(userId: String): NotificationSettingEntity?

    suspend fun registerClient(
        user: UserAccountEntity,
        clientProfile: ClientProfileEntity,
        notificationSetting: NotificationSettingEntity
    ) {
        insertUser(user)
        insertClientProfile(clientProfile)
        insertNotificationSetting(notificationSetting)
    }

    suspend fun registerSpecialist(
        user: UserAccountEntity,
        specialistProfile: SpecialistProfileEntity,
        notificationSetting: NotificationSettingEntity
    ) {
        insertUser(user)
        insertSpecialistProfile(specialistProfile)
        insertNotificationSetting(notificationSetting)
    }
}
