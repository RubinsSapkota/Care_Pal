package com.example.carepal.data.model

import com.google.gson.annotations.SerializedName

data class NewsResponse(
    @SerializedName("status") val status: String,
    @SerializedName("totalResults") val totalResults: Int = 0,
    @SerializedName("articles") val articles: List<NewsArticle>? = null
)

data class NewsArticle(
    @SerializedName("source") val source: NewsSource?,
    @SerializedName("author") val author: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("url") val url: String?,
    @SerializedName("urlToImage") val urlToImage: String?,
    @SerializedName("publishedAt") val publishedAt: String?,
    @SerializedName("content") val content: String?
) {
    /** Display title; never null for UI. */
    fun displayTitle(): String = title?.takeIf { it.isNotBlank() } ?: "Untitled"
}

data class NewsSource(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String?
) {
    fun displayName(): String = name?.takeIf { it.isNotBlank() } ?: "Unknown"
}
