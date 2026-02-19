package com.example.carepal.data.places

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Url

/**
 * Places API (New) - uses POST for searchNearby and GET for place details.
 * API key is added via interceptor (X-Goog-Api-Key). Field mask per request.
 * Full URL used for searchNearby because "places:searchNearby" is parsed as scheme:path and produces malformed URL.
 */
interface PlacesApiServiceNew {
    @POST
    suspend fun searchNearby(
        @Url url: String = PlacesClient.URL_SEARCH_NEARBY,
        @Header("X-Goog-FieldMask") fieldMask: String = "places.id,places.displayName,places.formattedAddress,places.location",
        @Body body: SearchNearbyRequest
    ): SearchNearbyResponseNew

    @GET("places/{placeId}")
    suspend fun getPlaceDetails(
        @Path("placeId") placeId: String,
        @Header("X-Goog-FieldMask") fieldMask: String = "id,displayName,formattedAddress,location,accessibilityOptions"
    ): PlaceNew
}
