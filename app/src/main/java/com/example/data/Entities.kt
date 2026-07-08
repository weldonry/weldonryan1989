package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_devotionals")
data class SavedDevotional(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val scripture: String,
    val content: String,
    val prayer: String,
    val question: String,
    val timestamp: Long = System.currentTimeMillis(),
    val durationMinutes: Int = 5,
    val isAudio: Boolean = false
)

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val feeling: String, // e.g., "Peaceful", "Seeking Strength", "Joyful", "Restless"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: String = "current_user",
    val userName: String = "Sarah Johnson",
    val userStreak: Int = 12,
    val userPlan: String = "Free", // "Free", "Plus_Monthly", "Plus_Yearly", "Founding_Lifetime"
    val subscriptionStatus: String = "Inactive", // "Active", "Cancelled", "Expired", "Inactive"
    val subscriptionProvider: String = "None", // "GooglePlay", "Stripe", "None"
    val subscriptionStartDate: Long = 0L,
    val subscriptionEndDate: Long = 0L,
    val lifetimeMember: Boolean = false,
    val aiReflectionsUsedToday: Int = 0,
    val aiReflectionsUsedThisWeek: Int = 0,
    val lastAiReflectionReset: Long = System.currentTimeMillis(),
    val savedDevotionalCount: Int = 0,
    val journalBackupEnabled: Boolean = false,
    val isGroupLeader: Boolean = false,
    val groupId: String? = null
)

