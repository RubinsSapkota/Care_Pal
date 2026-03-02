package com.example.carepal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val email: String,
    val passwordHash: String = "",
    val fullName: String,
    /** Firebase Auth UID when using Firebase; null for legacy Room-only. */
    val uid: String? = null,
    val dateOfBirth: String? = null,
    val bloodType: String? = null,
    val allergies: String? = null,
    val chronicConditions: String? = null,
    val currentMedications: String? = null,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
    val height: String? = null,
    val weight: String? = null,
)
