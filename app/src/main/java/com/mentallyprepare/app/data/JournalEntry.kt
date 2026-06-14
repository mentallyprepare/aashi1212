package com.mentallyprepare.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int, 
    val day: Int,    // 1 to 21
    val content: String,
    val mood: String, // Silent Calm, Overwhelmed, Seeking Connection, Deep Reflection
    val prompt: String,
    val timestamp: Long = System.currentTimeMillis()
)
