package com.example.carepal.data.repository

import com.example.carepal.data.database.MedicationDao
import com.example.carepal.data.model.Medication
import kotlinx.coroutines.flow.Flow

class MedicationRepository(private val dao: MedicationDao) {
    fun getAll(): Flow<List<Medication>> = dao.getAll()

    suspend fun insert(medication: Medication): Long = dao.insert(medication)

    suspend fun update(medication: Medication) = dao.update(medication)

    suspend fun delete(medication: Medication) = dao.delete(medication)

    suspend fun deleteById(id: Long) = dao.deleteById(id)
}
