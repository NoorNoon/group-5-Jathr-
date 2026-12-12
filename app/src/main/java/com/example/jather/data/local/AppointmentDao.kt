
package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {

    @Query("SELECT * FROM appointment WHERE clientId = :clientId ORDER BY createdAt DESC")
    fun observeAppointments(
        clientId: String
    ): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointment WHERE clientId = :clientId ORDER BY createdAt DESC LIMIT 1")
    fun observeLatestAppointment(
        clientId: String
    ): Flow<AppointmentEntity?>

    @Query("SELECT * FROM appointment WHERE id = :id LIMIT 1")
    suspend fun getAppointmentById(
        id: String
    ): AppointmentEntity?

    @Query("SELECT COUNT(*) FROM appointment")
    suspend fun countAppointments(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(
        appointment: AppointmentEntity
    )

    // Get appointments for a specific client
    @Query("SELECT * FROM appointment WHERE clientId = :clientId")
    suspend fun getClientAppointments(
        clientId: String
    ): List<AppointmentEntity>

    // Get appointments for a specific specialist
    @Query("SELECT * FROM appointment WHERE specialistId = :specialistId")
    suspend fun getSpecialistAppointments(
        specialistId: String
    ): List<AppointmentEntity>

    // Observe specialist appointments
    @Query("""
        SELECT * FROM appointment
        WHERE specialistId = :specialistId
        ORDER BY createdAt DESC
    """)
    fun observeSpecialistAppointments(
        specialistId: String
    ): Flow<List<AppointmentEntity>>

    // Observe appointment details
    @Query("""
        SELECT * FROM appointment
        WHERE id = :id
        LIMIT 1
    """)
    fun observeAppointmentById(
        id: String
    ): Flow<AppointmentEntity?>

    // Reschedule appointment
    @Query("""
        UPDATE appointment
        SET appointmentDate = :date,
            appointmentTime = :time
        WHERE id = :id
        AND appointmentStatus = 'CONFIRMED'
    """)
    suspend fun rescheduleAppointment(
        id: String,
        date: String,
        time: String
    ): Int

    // Cancel appointment
    @Query("""
        UPDATE appointment
        SET appointmentStatus = 'CANCELLED'
        WHERE id = :id
        AND appointmentStatus = 'CONFIRMED'
    """)
    suspend fun cancelAppointment(
        id: String
    ): Int

    // Mark appointment as completed
    @Query("""
        UPDATE appointment
        SET appointmentStatus = 'COMPLETED'
        WHERE id = :id
        AND specialistId = :specialistId
        AND appointmentStatus = 'CONFIRMED'
    """)
    suspend fun completeAppointment(
        id: String,
        specialistId: String
    ): Int

    // Update session meeting link
    @Query("""
        UPDATE appointment
        SET meetingLink = :link
        WHERE id = :id
        AND specialistId = :specialistId
        AND appointmentStatus = 'CONFIRMED'
    """)
    suspend fun updateMeetingLink(
        id: String,
        specialistId: String,
        link: String
    ): Int

    // Save client rating
    @Query("""
        UPDATE appointment
        SET rating = :rating,
            ratingComment = :comment
        WHERE id = :id
        AND clientId = :clientId
        AND appointmentStatus = 'COMPLETED'
        AND :rating BETWEEN 1 AND 5
    """)
    suspend fun saveRating(
        id: String,
        clientId: String,
        rating: Int,
        comment: String
    ): Int

    // Save specialist session summary
    @Query("""
        UPDATE appointment
        SET sessionSummary = :summary,
            sessionRecommendations = :recommendations
        WHERE id = :id
        AND specialistId = :specialistId
        AND appointmentStatus = 'COMPLETED'
    """)
    suspend fun saveSessionSummary(
        id: String,
        specialistId: String,
        summary: String,
        recommendations: String
    ): Int
}
