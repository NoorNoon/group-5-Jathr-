package com.example.jather.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medical_file")
data class MedicalFileEntity(
    @PrimaryKey
    @ColumnInfo(name = "file_id")
    val fileId: String,

    @ColumnInfo(name = "client_id")
    val clientId: String,

    @ColumnInfo(name = "file_name")
    val fileName: String,

    @ColumnInfo(name = "file_uri")
    val fileUri: String,

    @ColumnInfo(name = "file_type")
    val fileType: String = "PDF",

    @ColumnInfo(name = "review_status")
    val reviewStatus: String = "PENDING",

    @ColumnInfo(name = "uploaded_at")
    val uploadedAt: Long = System.currentTimeMillis()
)
