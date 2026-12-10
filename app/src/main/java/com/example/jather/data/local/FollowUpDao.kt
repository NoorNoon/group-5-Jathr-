package com.example.jather.data.local



import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FollowUpDao {

    // 1. Save a new weekly follow-up
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFollowUp(followUp: FollowUpEntity)


    // 2. Observe all follow-ups for a client
    @Query("""
        SELECT * FROM weekly_followup
        WHERE clientId = :clientId
        ORDER BY weekStartDate DESC
    """)
    fun observeFollowUps(clientId: String): Flow<List<FollowUpEntity>>


    // 3. Get the latest follow-up
    @Query("""
        SELECT * FROM weekly_followup
        WHERE clientId = :clientId
        ORDER BY weekStartDate DESC
        LIMIT 1
    """)
    suspend fun getLatestFollowUp(clientId: String): FollowUpEntity?


    // 4. Check if a follow-up exists for this week
    @Query("""
        SELECT * FROM weekly_followup
        WHERE clientId = :clientId
        AND weekStartDate = :weekStartDate
        LIMIT 1
    """)
    suspend fun getFollowUpByWeek(
        clientId: String,
        weekStartDate: String
    ): FollowUpEntity?


    // 5. Observe the latest follow-up
    @Query("""
        SELECT * FROM weekly_followup
        WHERE clientId = :clientId
        ORDER BY weekStartDate DESC
        LIMIT 1
    """)
    fun observeLatestFollowUp(
        clientId: String
    ): Flow<FollowUpEntity?>
}