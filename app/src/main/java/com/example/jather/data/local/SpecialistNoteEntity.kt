package com.example.jather.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "specialist_note")
data class SpecialistNoteEntity(
    @PrimaryKey
    @ColumnInfo(name = "note_id")
    val noteId: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "specialist_id")
    val specialistId: String,

    @ColumnInfo(name = "client_id")
    val clientId: String,

    @ColumnInfo(name = "text")
    val text: String,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
