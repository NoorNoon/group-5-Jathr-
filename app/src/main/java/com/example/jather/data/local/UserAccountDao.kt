package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAccountDao {
    @Query("SELECT * FROM user_account WHERE user_id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserAccountEntity?

    @Query("SELECT * FROM user_account WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserAccountEntity?

    @Query("SELECT * FROM user_account WHERE role = 'CLIENT' AND user_id NOT LIKE 'demo_%' ORDER BY full_name")
    fun observeRegisteredClients(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM user_account WHERE role = 'SPECIALIST' AND user_id NOT LIKE 'demo_%' ORDER BY full_name")
    fun observeRegisteredSpecialists(): Flow<List<UserAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClientProfile(profile: ClientProfileEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSpecialistProfile(profile: SpecialistProfileEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertNotificationSetting(setting: NotificationSettingEntity)

    @Query("SELECT * FROM client_profile WHERE user_id = :userId LIMIT 1")
    suspend fun getClientProfile(userId: String): ClientProfileEntity?

    @Query("SELECT * FROM specialist_profile WHERE user_id = :userId LIMIT 1")
    suspend fun getSpecialistProfile(userId: String): SpecialistProfileEntity?

    @Query("SELECT * FROM notification_setting WHERE user_id = :userId LIMIT 1")
    suspend fun getNotificationSetting(userId: String): NotificationSettingEntity?

    @Query("SELECT * FROM user_details WHERE uid = :userId LIMIT 1")
    suspend fun getLegacyDetails(userId: String): UserDetailsEntity?

    @Transaction
    suspend fun registerClient(
        user: UserAccountEntity,
        notificationSetting: NotificationSettingEntity,
        legacyUserProfile: UserProfileEntity,
        legacyUserDetails: UserDetailsEntity
    ) {
        insertUser(user)
        insertNotificationSetting(notificationSetting)
        insertLegacyUser(legacyUserProfile)
        insertLegacyDetails(legacyUserDetails)
    }

    @Transaction
    suspend fun registerSpecialist(
        user: UserAccountEntity,
        specialistProfile: SpecialistProfileEntity,
        notificationSetting: NotificationSettingEntity,
        legacyUserProfile: UserProfileEntity,
        legacyUserDetails: UserDetailsEntity
    ) {
        insertUser(user)
        insertSpecialistProfile(specialistProfile)
        insertNotificationSetting(notificationSetting)
        insertLegacyUser(legacyUserProfile)
        insertLegacyDetails(legacyUserDetails)
    }

    @Transaction
    suspend fun saveAssessmentAtomic(
        clientProfile: ClientProfileEntity,
        updatedDetails: UserDetailsEntity
    ) {
        insertClientProfile(clientProfile)
        insertLegacyDetails(updatedDetails)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLegacyUser(user: UserProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLegacyDetails(details: UserDetailsEntity)
}
