package com.example.carepal.data.places

import com.google.gson.annotations.SerializedName

data class NearbySearchResponse(
    @SerializedName("results") val results: List<PlaceResult>? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("error_message") val errorMessage: String? = null
)

data class PlaceResult(
    @SerializedName("place_id") val placeId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("vicinity") val vicinity: String? = null,
    @SerializedName("geometry") val geometry: PlaceGeometry? = null
)

data class PlaceGeometry(
    @SerializedName("location") val location: PlaceLocation? = null
)

data class PlaceLocation(
    @SerializedName("lat") val lat: Double = 0.0,
    @SerializedName("lng") val lng: Double = 0.0
)

data class PlaceDetailsResponse(
    @SerializedName("result") val result: PlaceDetailsResult? = null,
    @SerializedName("status") val status: String? = null
)

data class PlaceDetailsResult(
    @SerializedName("place_id") val placeId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("formatted_address") val formattedAddress: String? = null,
    @SerializedName("geometry") val geometry: PlaceGeometry? = null,
    @SerializedName("wheelchair_accessible_entrance") val wheelchairAccessibleEntrance: Boolean? = null,
    @SerializedName("accessibility_options") val accessibilityOptions: AccessibilityOptions? = null
)

data class AccessibilityOptions(
    @SerializedName("wheelchair_accessible_parking") val wheelchairAccessibleParking: Boolean? = null,
    @SerializedName("wheelchair_accessible_entrance") val wheelchairAccessibleEntrance: Boolean? = null,
    @SerializedName("wheelchair_accessible_restroom") val wheelchairAccessibleRestroom: Boolean? = null,
    @SerializedName("hearing_accessible") val hearingAccessible: Boolean? = null
)
