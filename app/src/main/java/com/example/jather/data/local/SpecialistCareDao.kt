package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

data class CareClient(
    val id: String,
    val name: String,
    val goal: String,
    val age: Int,
    val gender: String,
    val height: String,
    val weight: String,
    val conditions: String,
    val allergies: String,
    val needsFollowUp: Boolean
)

@Entity(tableName = "specialist_client_note", indices = [Index("specialistId", "clientId")])
data class SpecialistClientNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val specialistId: String,
    val clientId: String,
    val note: String
)

@Entity(tableName = "medical_file", indices = [Index("clientId")])
data class MedicalFile(
    @PrimaryKey val id: String,
    val clientId: String,
    val name: String,
    val type: String,
    val uri: String,
    val mimeType: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "medical_file_review",
    primaryKeys = ["fileId", "specialistId"],
    foreignKeys = [
        ForeignKey(
            entity = MedicalFile::class,
            parentColumns = ["id"],
            childColumns = ["fileId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MedicalFileReview(
    val fileId: String,
    val specialistId: String,
    val status: String,
    val note: String
)

data class SpecialistDirectoryEntry(val id: String, val name: String, val specialty: String)

private const val CARE_CLIENTS = """
    SELECT account.user_id AS id, account.full_name AS name,
        COALESCE(NULLIF(profile.health_goal, ''), details.goal, '') AS goal,
        COALESCE(profile.age_years, 0) AS age,
        COALESCE(NULLIF(profile.gender, ''), details.gender, '') AS gender,
        COALESCE(CAST(NULLIF(profile.height_cm, 0) AS TEXT), details.heightCm, '') AS height,
        COALESCE(CAST(NULLIF(profile.initial_weight_kg, 0) AS TEXT), details.weightKg, '') AS weight,
        COALESCE(profile.conditions_text, details.chronicConditions, '') AS conditions,
        COALESCE(profile.allergies, details.allergies, '') AS allergies,
        COALESCE((SELECT requestPlanChange FROM weekly_followup
            WHERE clientId = account.user_id ORDER BY weekStartDate DESC LIMIT 1), 0) AS needsFollowUp
    FROM user_account AS account
    LEFT JOIN client_profile AS profile ON profile.user_id = account.user_id
    LEFT JOIN user_details AS details ON details.uid = account.user_id
    WHERE account.role = 'CLIENT' AND account.user_id IN (
        SELECT clientId FROM appointment WHERE specialistId = :specialistId AND paymentStatus = 'PAID'
    )
"""

@Dao
interface SpecialistCareDao {
    @Query(CARE_CLIENTS + " ORDER BY name, id")
    fun observeClients(specialistId: String): Flow<List<CareClient>>

    @Query(CARE_CLIENTS + " AND account.user_id = :clientId")
    fun observeClient(specialistId: String, clientId: String): Flow<CareClient?>

    @Query(CARE_CLIENTS + " AND account.user_id = :clientId")
    suspend fun getClient(specialistId: String, clientId: String): CareClient?

    @Query("""
        SELECT account.user_id AS id, account.full_name AS name, COALESCE(profile.specialty, '') AS specialty
        FROM user_account AS account LEFT JOIN specialist_profile AS profile ON profile.user_id = account.user_id
        WHERE account.role = 'SPECIALIST'
            AND (account.user_id = 'demo_specialist_uid') = :demo
        ORDER BY name, id
    """)
    fun observeSpecialists(demo: Boolean): Flow<List<SpecialistDirectoryEntry>>

    @Query("SELECT * FROM specialist_client_note WHERE specialistId = :specialistId AND clientId = :clientId ORDER BY id DESC")
    fun observeNotes(specialistId: String, clientId: String): Flow<List<SpecialistClientNote>>

    @Insert
    suspend fun addNote(note: SpecialistClientNote)

    @Query("SELECT * FROM medical_file WHERE clientId = :clientId ORDER BY addedAt DESC, id")
    fun observeFiles(clientId: String): Flow<List<MedicalFile>>

    @Query("""
        SELECT * FROM medical_file WHERE id = :fileId AND clientId IN (
            SELECT clientId FROM appointment WHERE specialistId = :specialistId AND paymentStatus = 'PAID'
        )
    """)
    fun observeFile(specialistId: String, fileId: String): Flow<MedicalFile?>

    @Insert
    suspend fun addFile(file: MedicalFile)

    @Query("DELETE FROM medical_file WHERE id = :fileId AND clientId = :clientId")
    suspend fun deleteFile(fileId: String, clientId: String)

    @Query("SELECT * FROM medical_file_review WHERE specialistId = :specialistId")
    fun observeReviews(specialistId: String): Flow<List<MedicalFileReview>>

    @Query("SELECT * FROM medical_file_review WHERE fileId = :fileId AND specialistId = :specialistId")
    fun observeReview(fileId: String, specialistId: String): Flow<MedicalFileReview?>

    @Upsert
    suspend fun saveReview(review: MedicalFileReview)
}
