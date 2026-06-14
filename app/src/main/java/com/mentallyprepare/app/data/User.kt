package com.mentallyprepare.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Int = 1,
    val email: String,
    val name: String = "",
    val college: String = "",
    val year: String = "",
    val gender: String = "",
    val matchPreference: String = "",
    val archetype: String = "", // Protector, Connector, Performer, Disconnector
    val isVerified: Boolean = false,
    val isOnboarded: Boolean = false,
    val isMatched: Boolean = false,
    val matchedUserId: Int = 0,
    val currentDay: Int = 1,
    val revealChoice: String = "anonymous", // anonymous, firstName, nameCollege, socialHandles
    val partnerRevealChoice: String = "anonymous"
)
