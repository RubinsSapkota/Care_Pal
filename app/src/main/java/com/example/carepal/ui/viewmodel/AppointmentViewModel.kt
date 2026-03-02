package com.example.carepal.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.carepal.data.database.MedicationDatabase
import com.example.carepal.data.model.Appointment
import com.example.carepal.data.repository.AppointmentRepository
import com.example.carepal.data.repository.FirestoreAppointmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class AppointmentUiState(
    val appointments: List<Appointment> = emptyList(),
    val upcomingAppointments: List<Appointment> = emptyList()
)

class AppointmentViewModel(
    application: Application,
    private val authViewModel: AuthViewModel
) : AndroidViewModel(application) {
    private val roomRepo = AppointmentRepository(
        MedicationDatabase.getInstance(application).appointmentDao()
    )

    private val _uiState = MutableStateFlow(AppointmentUiState())
    val uiState: StateFlow<AppointmentUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authViewModel.currentUser.flatMapLatest { user ->
                if (user?.uid != null) {
                    FirestoreAppointmentRepository(user.uid).getAll()
                } else {
                    roomRepo.getAll()
                }
            }.map { list ->
                AppointmentUiState(
                    appointments = list,
                    upcomingAppointments = list.filter { it.isUpcoming(withinHours = 48) }
                )
            }.collect { _uiState.value = it }
        }
    }

    fun addAppointment(appointment: Appointment) {
        viewModelScope.launch {
            val user = authViewModel.currentUser.value
            if (user?.uid != null) {
                FirestoreAppointmentRepository(user.uid).insert(appointment)
            } else {
                roomRepo.insert(appointment)
            }
        }
    }

    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            val user = authViewModel.currentUser.value
            if (user?.uid != null && appointment.firestoreId != null) {
                FirestoreAppointmentRepository(user.uid).delete(appointment)
            } else {
                roomRepo.delete(appointment)
            }
        }
    }
}
