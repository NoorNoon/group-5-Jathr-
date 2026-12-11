package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SpecialistNoteDao {
    @Query("SELECT * FROM specialist_note WHERE clientUid = :clientUid ORDER BY createdAt DESC")
    fun observeNotes(clientUid: String): Flow<List<SpecialistNoteEntity>>

    @Query("SELECT * FROM specialist_note WHERE clientUid = :clientUid ORDER BY createdAt DESC")
    suspend fun getNotes(clientUid: String): List<SpecialistNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: SpecialistNoteEntity)
}
