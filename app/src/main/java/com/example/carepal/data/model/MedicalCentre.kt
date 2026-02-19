package com.example.carepal.data.model

import com.google.android.gms.maps.model.LatLng

/**
 * UI model for a medical centre (hospital/clinic) with optional accessibility info.
 */
data class MedicalCentre(
    val id: String,
    val name: String,
    val address: String?,
    val location: LatLng,
    val placeId: String? = null,
    val wheelchairAccessibleEntrance: Boolean? = null,
    val accessibleParking: Boolean? = null,
    val hasAccessibleRestroom: Boolean? = null,
    val hearingAccessible: Boolean? = null,
) {
    fun matchesFilters(filters: AccessibilityFilters): Boolean {
        if (!filters.anyEnabled()) return true
        if (filters.wheelchairAccessible && (wheelchairAccessibleEntrance != true)) return false
        if (filters.accessibleParking && (accessibleParking != true)) return false
        if (filters.accessibleRestroom && (hasAccessibleRestroom != true)) return false
        if (filters.hearingAccessible && (hearingAccessible != true)) return false
        return true
    }
}

data class AccessibilityFilters(
    val wheelchairAccessible: Boolean = false,
    val accessibleParking: Boolean = false,
    val accessibleRestroom: Boolean = false,
    val hearingAccessible: Boolean = false,
) {
    fun anyEnabled(): Boolean =
        wheelchairAccessible || accessibleParking || accessibleRestroom || hearingAccessible
}
