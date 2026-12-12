package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CareAssignmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: CareAssignmentEntity)

    @Query("SELECT * FROM care_assignment WHERE specialist_id = :specialistId AND status = 'ACTIVE'")
    suspend fun getActiveAssignmentsForSpecialist(specialistId: String): List<CareAssignmentEntity>

    @Query("SELECT * FROM care_assignment WHERE client_id = :clientId AND status = 'ACTIVE' LIMIT 1")
    suspend fun getActiveAssignmentForClient(clientId: String): CareAssignmentEntity?
}
