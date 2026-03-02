package com.example.carepal.data.repository

import com.example.carepal.data.api.NewsApiService
import com.example.carepal.data.api.RetrofitClient
import com.example.carepal.data.model.NewsArticle

class NewsRepository {
    private val apiService: NewsApiService = RetrofitClient.newsApiService
    
    suspend fun getMedicalNews(): Result<List<NewsArticle>> {
        return try {
            val response = apiService.getMedicalNews(apiKey = RetrofitClient.API_KEY)
            if (response.status == "ok") {
                Result.success(response.articles ?: emptyList())
            } else {
                Result.failure(Exception("API returned error status: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
