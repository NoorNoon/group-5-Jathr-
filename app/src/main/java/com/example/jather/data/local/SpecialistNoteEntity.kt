package com.example.jather.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** A note the specialist wrote about one client. Only the specialist sees it. */
@Entity(
    tableName = "specialist_note",
    indices = [Index(value = ["specialist_id", "client_id"])]
)
data class SpecialistNoteEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "note_id")
    val noteId: Long = 0,

    @ColumnInfo(name = "specialist_id")
    val specialistId: String,

    @ColumnInfo(name = "client_id")
    val clientId: String,

    @ColumnInfo(name = "text")
    val text: String,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
