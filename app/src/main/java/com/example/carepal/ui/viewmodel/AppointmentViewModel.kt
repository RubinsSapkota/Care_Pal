package com.example.carepal.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.carepal.data.database.MedicationDatabase
import com.example.carepal.data.model.Appointment
import com.example.carepal.data.repository.AppointmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class AppointmentUiState(
    val appointments: List<Appointment> = emptyList(),
    val upcomingAppointments: List<Appointment> = emptyList()
)

class AppointmentViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AppointmentRepository(
        MedicationDatabase.getInstance(application).appointmentDao()
    )

    private val _uiState = MutableStateFlow(AppointmentUiState())
    val uiState: StateFlow<AppointmentUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getAll().map { list ->
                AppointmentUiState(
                    appointments = list,
                    upcomingAppointments = list.filter { it.isUpcoming(withinHours = 48) }
                )
            }.collect { _uiState.value = it }
        }
    }

    fun addAppointment(appointment: Appointment) {
        viewModelScope.launch { repo.insert(appointment) }
    }

    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch { repo.delete(appointment) }
    }
}
