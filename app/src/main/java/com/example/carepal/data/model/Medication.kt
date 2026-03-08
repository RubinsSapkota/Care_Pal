package com.example.carepal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One medication the user is taking. I store it in the database (Room) and optionally sync to Firebase.
 * times is a list of reminder times in 24h format, e.g. ["08:00", "14:00", "20:00"].
 */
@Entity(tableName = "medications")
data class Medication(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /** When we sync to Firebase I store the document id here; otherwise it’s null. */
    val firestoreId: String? = null,
    val name: String,
    val dosage: String,
    val times: List<String>
) {
    /** I figure out the next time we should remind the user (today or tomorrow). Returns milliseconds or null. */
    fun getNextReminderTimeMillis(): Long? {
        val now = java.util.Calendar.getInstance()
        val currentMinutes = now.get(java.util.Calendar.HOUR_OF_DAY) * 60 + now.get(java.util.Calendar.MINUTE)
        for (timeStr in times) {
            val parts = timeStr.split(":")
            if (parts.size < 2) continue
            val hour = parts[0].toIntOrNull() ?: continue
            val minute = parts[1].toIntOrNull() ?: continue
            val timeMinutes = hour * 60 + minute
            if (timeMinutes > currentMinutes) {
                val cal = java.util.Calendar.getInstance()
                cal.set(java.util.Calendar.HOUR_OF_DAY, hour)
                cal.set(java.util.Calendar.MINUTE, minute)
                cal.set(java.util.Calendar.SECOND, 0)
                cal.set(java.util.Calendar.MILLISECOND, 0)
                return cal.timeInMillis
            }
        }
        if (times.isNotEmpty()) {
            val parts = times[0].split(":")
            if (parts.size >= 2) {
                val hour = parts[0].toIntOrNull() ?: return null
                val minute = parts[1].toIntOrNull() ?: return null
                val cal = java.util.Calendar.getInstance()
                cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
                cal.set(java.util.Calendar.HOUR_OF_DAY, hour)
                cal.set(java.util.Calendar.MINUTE, minute)
                cal.set(java.util.Calendar.SECOND, 0)
                cal.set(java.util.Calendar.MILLISECOND, 0)
                return cal.timeInMillis
            }
        }
        return null
    }

    /** True if the next reminder is in the next [withinHours] hours (so we can show it as “upcoming”). */
    fun isUpcoming(withinHours: Int = 4): Boolean {
        val next = getNextReminderTimeMillis() ?: return false
        val now = System.currentTimeMillis()
        return next > now && (next - now) <= withinHours * 60 * 60 * 1000L
    }
}
