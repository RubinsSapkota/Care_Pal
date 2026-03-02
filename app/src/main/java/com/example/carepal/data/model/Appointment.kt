package com.example.carepal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /** Firestore document id when synced from Firebase; null for Room-only. */
    val firestoreId: String? = null,
    val doctorName: String,
    val dateTimeMillis: Long,
    val notes: String? = null,
    val location: String? = null
) {
    fun isUpcoming(withinHours: Int = 48): Boolean {
        val now = System.currentTimeMillis()
        return dateTimeMillis > now && (dateTimeMillis - now) <= withinHours * 60 * 60 * 1000L
    }
}
