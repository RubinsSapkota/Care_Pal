package com.example.carepal.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.carepal.data.database.MedicationDatabase
import com.example.carepal.data.model.Medication
import com.example.carepal.data.repository.MedicationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class MedicationUiState(
    val medications: List<Medication> = emptyList(),
    val upcomingMedications: List<Medication> = emptyList()
)

class MedicationViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = MedicationRepository(
        MedicationDatabase.getInstance(application).medicationDao()
    )

    private val _uiState = MutableStateFlow(MedicationUiState())
    val uiState: StateFlow<MedicationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getAll().map { list ->
                MedicationUiState(
                    medications = list,
                    upcomingMedications = list.filter { it.isUpcoming(withinHours = 12) }
                )
            }.collect { _uiState.value = it }
        }
    }

    fun addMedication(medication: Medication) {
        viewModelScope.launch { repo.insert(medication) }
    }

    fun deleteMedication(medication: Medication) {
        viewModelScope.launch { repo.delete(medication) }
    }
}
