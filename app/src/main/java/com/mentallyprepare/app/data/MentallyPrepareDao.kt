package com.mentallyprepare.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MentallyPrepareDao {

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserFlow(userId: Int): Flow<User?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserSync(userId: Int): User?

    @Query("SELECT * FROM users WHERE id != 1")
    suspend fun getAllPotentialPartners(): List<User>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT * FROM entries WHERE userId = :userId OR userId = :partnerId ORDER BY day ASC")
    fun getJournalEntriesFlow(userId: Int, partnerId: Int): Flow<List<JournalEntry>>

    @Query("SELECT * FROM entries WHERE userId = :userId ORDER BY day ASC")
    suspend fun getUserEntriesSync(userId: Int): List<JournalEntry>

    @Query("SELECT * FROM entries WHERE userId = :userId AND day = :day LIMIT 1")
    suspend fun getEntryForDay(userId: Int, day: Int): JournalEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: JournalEntry)

    // Silent Room lines disappear after 7 days
    @Query("SELECT * FROM silent_lines WHERE timestamp >= :cutoffTime ORDER BY timestamp DESC")
    fun getSilentLinesFlow(cutoffTime: Long): Flow<List<SilentLine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSilentLine(line: SilentLine)

    // Self Deletion
    @Query("DELETE FROM entries WHERE userId = :userId")
    suspend fun deleteEntriesForUser(userId: Int)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserRaw(userId: Int)

    @Transaction
    suspend fun deleteUserDataTx(userId: Int) {
        deleteEntriesForUser(userId)
        val user = getUserSync(userId)
        if (user != null && user.isMatched && user.matchedUserId != 0) {
            val partner = getUserSync(user.matchedUserId)
            if (partner != null) {
                updateUser(partner.copy(
                    isMatched = false, 
                    matchedUserId = 0,
                    revealChoice = "anonymous",
                    partnerRevealChoice = "anonymous"
                ))
            }
        }
        deleteUserRaw(userId)
    }

    @Query("DELETE FROM entries")
    suspend fun clearAllEntries()

    @Query("DELETE FROM silent_lines")
    suspend fun clearAllSilentLines()
}
