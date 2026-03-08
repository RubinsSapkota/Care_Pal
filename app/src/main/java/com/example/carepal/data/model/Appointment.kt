package com.example.carepal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One appointment (e.g. doctor visit). I store it in the database and optionally sync to Firebase.
 * dateTimeMillis is when the appointment is (in milliseconds since 1970).
 */
@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /** When we sync to Firebase I store the document id here; otherwise it’s null. */
    val firestoreId: String? = null,
    val doctorName: String,
    val dateTimeMillis: Long,
    val notes: String? = null,
    val location: String? = null
) {
    /** True if the appointment is in the future and within [withinHours] hours (so we can show it as “upcoming”). */
    fun isUpcoming(withinHours: Int = 48): Boolean {
        val now = System.currentTimeMillis()
        return dateTimeMillis > now && (dateTimeMillis - now) <= withinHours * 60 * 60 * 1000L
    }
}
