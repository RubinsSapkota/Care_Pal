package com.example.carepal.data.places

import com.google.gson.annotations.SerializedName

// ---- Nearby Search (New) request ----
data class SearchNearbyRequest(
    @SerializedName("includedTypes") val includedTypes: List<String> = listOf("hospital"),
    @SerializedName("maxResultCount") val maxResultCount: Int = 20,
    @SerializedName("locationRestriction") val locationRestriction: LocationRestriction
)

data class LocationRestriction(
    @SerializedName("circle") val circle: Circle
)

data class Circle(
    @SerializedName("center") val center: Center,
    @SerializedName("radius") val radius: Double
)

data class Center(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
)

// ---- Nearby Search (New) response ----
data class SearchNearbyResponseNew(
    @SerializedName("places") val places: List<PlaceNew>? = null
)

data class PlaceNew(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("displayName") val displayName: LocalizedText? = null,
    @SerializedName("formattedAddress") val formattedAddress: String? = null,
    @SerializedName("location") val location: LocationNew? = null,
    @SerializedName("accessibilityOptions") val accessibilityOptions: AccessibilityOptionsNew? = null
)

data class LocalizedText(
    @SerializedName("text") val text: String? = null
)

data class LocationNew(
    @SerializedName("latitude") val latitude: Double = 0.0,
    @SerializedName("longitude") val longitude: Double = 0.0
)

// Place Details (New) returns a single Place with same structure
data class AccessibilityOptionsNew(
    @SerializedName("wheelchairAccessibleEntrance") val wheelchairAccessibleEntrance: Boolean? = null,
    @SerializedName("wheelchairAccessibleParking") val wheelchairAccessibleParking: Boolean? = null,
    @SerializedName("wheelchairAccessibleRestroom") val wheelchairAccessibleRestroom: Boolean? = null,
    @SerializedName("hearingAccessible") val hearingAccessible: Boolean? = null
)
