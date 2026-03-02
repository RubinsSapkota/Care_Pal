package com.example.carepal.data.api

import com.example.carepal.data.model.NewsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {
    /**
     * Uses top-headlines (free tier) with health category.
     * The "everything" endpoint is restricted on free NewsAPI keys.
     */
    @GET("top-headlines")
    suspend fun getMedicalNews(
        @Query("category") category: String = "health",
        @Query("country") country: String = "us",
        @Query("pageSize") pageSize: Int = 20,
        @Query("apiKey") apiKey: String
    ): NewsResponse
}
