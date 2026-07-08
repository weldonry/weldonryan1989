package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DevotionalDao {
    @Query("SELECT * FROM saved_devotionals ORDER BY timestamp DESC")
    fun getAllSaved(): Flow<List<SavedDevotional>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(devotional: SavedDevotional): Long

    @Query("DELETE FROM saved_devotionals WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM saved_devotionals")
    suspend fun deleteAll()
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<JournalEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: JournalEntry): Long

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM journal_entries")
    suspend fun deleteAll()
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 'current_user' LIMIT 1")
    fun getProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(profile: UserProfile): Long
}

