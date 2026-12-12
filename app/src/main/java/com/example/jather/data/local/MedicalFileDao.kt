package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MedicalFileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: MedicalFileEntity)

    @Query("SELECT * FROM medical_file WHERE client_id = :clientId")
    suspend fun getFilesForClient(clientId: String): List<MedicalFileEntity>
}
