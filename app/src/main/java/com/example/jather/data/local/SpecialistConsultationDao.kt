package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SpecialistConsultationDao {
    @Query("SELECT * FROM specialist_consultation_setting WHERE user_id = :userId LIMIT 1")
    suspend fun getSetting(userId: String): SpecialistConsultationSettingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSetting(setting: SpecialistConsultationSettingEntity)
}
