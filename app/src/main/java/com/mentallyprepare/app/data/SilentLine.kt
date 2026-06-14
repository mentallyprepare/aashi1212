package com.mentallyprepare.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "silent_lines")
data class SilentLine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorName: String = "Someone",
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
