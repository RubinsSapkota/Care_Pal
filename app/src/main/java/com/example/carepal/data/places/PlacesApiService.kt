package com.example.carepal.data.places

import retrofit2.http.GET
import retrofit2.http.Query

interface PlacesApiService {
    @GET("nearbysearch/json")
    suspend fun nearbySearch(
        @Query("location") location: String,
        @Query("radius") radius: Int = 5000,
        @Query("type") type: String = "hospital",
        @Query("key") key: String
    ): NearbySearchResponse

    @GET("details/json")
    suspend fun placeDetails(
        @Query("place_id") placeId: String,
        @Query("fields") fields: String = "place_id,name,formatted_address,geometry,wheelchair_accessible_entrance,accessibility_options",
        @Query("key") key: String
    ): PlaceDetailsResponse
}
