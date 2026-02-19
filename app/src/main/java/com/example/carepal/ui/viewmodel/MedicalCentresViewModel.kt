package com.example.carepal.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.carepal.data.model.AccessibilityFilters
import com.example.carepal.data.model.MedicalCentre
import com.example.carepal.data.repository.MedicalCentreRepository
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

data class MedicalCentresUiState(
    val centres: List<MedicalCentre> = emptyList(),
    val filteredCentres: List<MedicalCentre> = emptyList(),
    val filters: AccessibilityFilters = AccessibilityFilters(),
    val userLocation: LatLng? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedCentre: MedicalCentre? = null
)

class MedicalCentresViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = MedicalCentreRepository()

    private val _uiState = MutableStateFlow(MedicalCentresUiState())
    val uiState: StateFlow<MedicalCentresUiState> = _uiState.asStateFlow()

    fun setUserLocation(lat: Double, lng: Double) {
        _uiState.value = _uiState.value.copy(userLocation = LatLng(lat, lng))
    }

    fun loadNearby(lat: Double, lng: Double) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repo.getNearbyMedicalCentres(lat, lng)
                .onSuccess { list ->
                    _uiState.value = _uiState.value.copy(
                        centres = list,
                        filteredCentres = applyFilters(list, _uiState.value.filters),
                        isLoading = false
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load medical centres"
                    )
                }
        }
    }

    fun setFilters(filters: AccessibilityFilters) {
        val state = _uiState.value
        _uiState.value = state.copy(
            filters = filters,
            filteredCentres = applyFilters(state.centres, filters)
        )
    }

    private fun applyFilters(centres: List<MedicalCentre>, filters: AccessibilityFilters): List<MedicalCentre> {
        if (!filters.anyEnabled()) return centres
        return centres.filter { it.matchesFilters(filters) }
    }

    fun refreshWithAccessibilityDetails() {
        viewModelScope.launch {
            val centres = _uiState.value.centres
            if (centres.isEmpty()) return@launch
            val updated = centres.map { centre ->
                withContext(Dispatchers.IO) { repo.fetchAccessibilityDetails(centre) } ?: centre
            }
            val filters = _uiState.value.filters
            _uiState.value = _uiState.value.copy(
                centres = updated,
                filteredCentres = applyFilters(updated, filters)
            )
        }
    }

    fun selectCentre(centre: MedicalCentre?) {
        _uiState.value = _uiState.value.copy(selectedCentre = centre)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
