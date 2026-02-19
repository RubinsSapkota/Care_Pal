package com.example.carepal.data.repository

import com.example.carepal.data.database.AppointmentDao
import com.example.carepal.data.model.Appointment
import kotlinx.coroutines.flow.Flow

class AppointmentRepository(private val dao: AppointmentDao) {
    fun getAll(): Flow<List<Appointment>> = dao.getAll()

    suspend fun insert(appointment: Appointment): Long = dao.insert(appointment)

    suspend fun update(appointment: Appointment) = dao.update(appointment)

    suspend fun delete(appointment: Appointment) = dao.delete(appointment)

    suspend fun deleteById(id: Long) = dao.deleteById(id)
}
