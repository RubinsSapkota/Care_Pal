package com.example.carepal.data.repository

import com.example.carepal.BuildConfig
import com.example.carepal.data.model.MedicalCentre
import com.example.carepal.data.places.Center
import com.example.carepal.data.places.Circle
import com.example.carepal.data.places.LocationRestriction
import com.example.carepal.data.places.PlacesClient
import com.example.carepal.data.places.SearchNearbyRequest
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

class MedicalCentreRepository {
    private val api = PlacesClient.api
    private val key = BuildConfig.MAPS_API_KEY
    private val detailsCache = mutableMapOf<String, MedicalCentre>()
    private val cacheMutex = Mutex()

    suspend fun getNearbyMedicalCentres(lat: Double, lng: Double): Result<List<MedicalCentre>> = withContext(Dispatchers.IO) {
        if (key.isBlank()) return@withContext Result.failure(IllegalStateException("Add MAPS_API_KEY to local.properties"))
        try {
            val request = SearchNearbyRequest(
                includedTypes = listOf("hospital"),
                maxResultCount = 20,
                locationRestriction = LocationRestriction(
                    circle = Circle(
                        center = Center(latitude = lat, longitude = lng),
                        radius = 5000.0
                    )
                )
            )
            val response = api.searchNearby(body = request)
            val list = response.places?.mapNotNull { place ->
                val loc = place.location ?: return@mapNotNull null
                MedicalCentre(
                    id = place.id ?: "${place.displayName?.text}_${loc.latitude}_${loc.longitude}",
                    name = place.displayName?.text ?: "Medical centre",
                    address = place.formattedAddress,
                    location = LatLng(loc.latitude, loc.longitude),
                    placeId = place.id,
                    wheelchairAccessibleEntrance = place.accessibilityOptions?.wheelchairAccessibleEntrance,
                    accessibleParking = place.accessibilityOptions?.wheelchairAccessibleParking,
                    hasAccessibleRestroom = place.accessibilityOptions?.wheelchairAccessibleRestroom,
                    hearingAccessible = place.accessibilityOptions?.hearingAccessible
                )
            } ?: emptyList()
            Result.success(list)
        } catch (e: Exception) {
            val message = when (e) {
                is HttpException -> when (e.code()) {
                    403 -> "Access denied (403). In Google Cloud: enable Places API (New) and Maps SDK for Android, and turn on Billing for the project."
                    401 -> "Invalid API key (401). Check MAPS_API_KEY in local.properties."
                    else -> e.message().ifEmpty { "Request failed (${e.code()})" }
                }
                else -> e.message ?: "Failed to load medical centres"
            }
            Result.failure(Exception(message))
        }
    }

    suspend fun fetchAccessibilityDetails(centre: MedicalCentre): MedicalCentre? = withContext(Dispatchers.IO) {
        val placeId = centre.placeId ?: return@withContext centre
        cacheMutex.withLock {
            detailsCache[placeId]?.let { return@withContext it }
        }
        if (key.isBlank()) return@withContext centre
        try {
            val place = api.getPlaceDetails(placeId = placeId)
            val loc = place.location
            val updated = centre.copy(
                address = place.formattedAddress ?: centre.address,
                wheelchairAccessibleEntrance = place.accessibilityOptions?.wheelchairAccessibleEntrance
                    ?: centre.wheelchairAccessibleEntrance,
                accessibleParking = place.accessibilityOptions?.wheelchairAccessibleParking
                    ?: centre.accessibleParking,
                hasAccessibleRestroom = place.accessibilityOptions?.wheelchairAccessibleRestroom
                    ?: centre.hasAccessibleRestroom,
                hearingAccessible = place.accessibilityOptions?.hearingAccessible ?: centre.hearingAccessible,
                location = if (loc != null) LatLng(loc.latitude, loc.longitude) else centre.location
            )
            cacheMutex.withLock { detailsCache[placeId] = updated }
            updated
        } catch (e: Exception) {
            centre
        }
    }
}
