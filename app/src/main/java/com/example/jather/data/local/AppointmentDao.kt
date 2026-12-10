package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {

    @Query("SELECT * FROM appointment WHERE clientId = :clientId ORDER BY createdAt DESC")
    fun observeAppointments(clientId: String): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointment WHERE clientId = :clientId ORDER BY createdAt DESC LIMIT 1")
    fun observeLatestAppointment(clientId: String): Flow<AppointmentEntity?>

    @Query("SELECT * FROM appointment WHERE id = :id LIMIT 1")
    suspend fun getAppointmentById(id: String): AppointmentEntity?

    @Query("SELECT COUNT(*) FROM appointment")
    suspend fun countAppointments(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: AppointmentEntity)
}
