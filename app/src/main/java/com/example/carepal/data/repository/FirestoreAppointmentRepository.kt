package com.example.carepal.data.repository

import com.example.carepal.data.model.Appointment
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

private const val APPOINTMENTS = "appointments"

class FirestoreAppointmentRepository(private val userId: String) {
    private val firestore = FirebaseFirestore.getInstance()
    private val collection get() = firestore.collection("users").document(userId).collection(APPOINTMENTS)

    fun getAll(): Flow<List<Appointment>> = callbackFlow {
        val listener = collection.orderBy("dateTimeMillis").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc -> doc.toAppointment() } ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    suspend fun insert(appointment: Appointment): Long {
        val data = hashMapOf(
            "doctorName" to appointment.doctorName,
            "dateTimeMillis" to appointment.dateTimeMillis,
            "notes" to appointment.notes,
            "location" to appointment.location
        )
        val ref = collection.add(data).await()
        return ref.id.hashCode().toLong().and(0x7FFFFFFF)
    }

    suspend fun update(appointment: Appointment) {
        val docId = appointment.firestoreId ?: return
        val data = hashMapOf(
            "doctorName" to appointment.doctorName,
            "dateTimeMillis" to appointment.dateTimeMillis,
            "notes" to appointment.notes,
            "location" to appointment.location
        )
        collection.document(docId).set(data).await()
    }

    suspend fun delete(appointment: Appointment) {
        appointment.firestoreId?.let { collection.document(it).delete().await() }
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toAppointment(): Appointment? {
        val doctorName = getString("doctorName") ?: return null
        val dateTimeMillis = getLong("dateTimeMillis") ?: return null
        return Appointment(
            id = 0,
            firestoreId = id,
            doctorName = doctorName,
            dateTimeMillis = dateTimeMillis,
            notes = getString("notes"),
            location = getString("location")
        )
    }
}
