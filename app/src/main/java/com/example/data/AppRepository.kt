package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val devotionalDao: DevotionalDao,
    private val journalDao: JournalDao,
    private val profileDao: ProfileDao
) {
    val savedDevotionals: Flow<List<SavedDevotional>> = devotionalDao.getAllSaved()
    val journalEntries: Flow<List<JournalEntry>> = journalDao.getAllEntries()
    val userProfile: Flow<UserProfile?> = profileDao.getProfile()

    suspend fun saveDevotional(devotional: SavedDevotional): Long {
        return devotionalDao.insert(devotional)
    }

    suspend fun deleteDevotionalById(id: Int) {
        devotionalDao.deleteById(id)
    }

    suspend fun deleteAllDevotionals() {
        devotionalDao.deleteAll()
    }

    suspend fun saveJournalEntry(entry: JournalEntry): Long {
        return journalDao.insert(entry)
    }

    suspend fun deleteJournalEntryById(id: Int) {
        journalDao.deleteById(id)
    }

    suspend fun deleteAllJournalEntries() {
        journalDao.deleteAll()
    }

    suspend fun saveUserProfile(profile: UserProfile): Long {
        return profileDao.insertOrUpdate(profile)
    }
}
