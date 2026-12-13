package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SpecialistNoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: SpecialistNoteEntity)

    @Query("SELECT * FROM specialist_note WHERE specialist_id = :specialistId AND client_id = :clientId ORDER BY created_at DESC")
    fun observeNotes(specialistId: String, clientId: String): Flow<List<SpecialistNoteEntity>>
}
