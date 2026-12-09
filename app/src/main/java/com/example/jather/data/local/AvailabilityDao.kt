package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AvailabilityDao {

    @Query("SELECT * FROM availability WHERE specialistId = :specialistId ORDER BY dayOfWeek")
    fun getAvailability(specialistId: String): Flow<List<AvailabilityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(days: List<AvailabilityEntity>)
}
