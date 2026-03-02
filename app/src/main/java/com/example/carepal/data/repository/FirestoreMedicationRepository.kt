package com.example.carepal.data.repository

import com.example.carepal.data.model.Medication
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

private const val MEDICATIONS = "medications"

class FirestoreMedicationRepository(private val userId: String) {
    private val firestore = FirebaseFirestore.getInstance()
    private val collection get() = firestore.collection("users").document(userId).collection(MEDICATIONS)

    fun getAll(): Flow<List<Medication>> = callbackFlow {
        val listener = collection.orderBy("name").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc -> doc.toMedication() } ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    suspend fun insert(medication: Medication): Long {
        val data = hashMapOf(
            "name" to medication.name,
            "dosage" to medication.dosage,
            "times" to medication.times
        )
        val ref = collection.add(data).await()
        return ref.id.hashCode().toLong().and(0x7FFFFFFF)
    }

    suspend fun update(medication: Medication) {
        val docId = medication.firestoreId ?: return
        val data = hashMapOf(
            "name" to medication.name,
            "dosage" to medication.dosage,
            "times" to medication.times
        )
        collection.document(docId).set(data).await()
    }

    suspend fun delete(medication: Medication) {
        medication.firestoreId?.let { collection.document(it).delete().await() }
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toMedication(): Medication? {
        val name = getString("name") ?: return null
        val dosage = getString("dosage") ?: return null
        @Suppress("UNCHECKED_CAST")
        val times = (get("times") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
        return Medication(id = 0, firestoreId = id, name = name, dosage = dosage, times = times)
    }
}
