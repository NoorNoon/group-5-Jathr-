package com.example.jather.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "specialist_note",
    indices = [Index(value = ["clientUid"])]
)
data class SpecialistNoteEntity(
    @PrimaryKey val id: String,
    val clientUid: String,
    val note: String,
    val createdAt: Long = System.currentTimeMillis()
)
