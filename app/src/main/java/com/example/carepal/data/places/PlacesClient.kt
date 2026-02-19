package com.example.carepal.data.places

import com.example.carepal.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object PlacesClient {
    private const val BASE_URL_NEW = "https://places.googleapis.com/v1/"
    /** Full URL for searchNearby to avoid Retrofit parsing "places:searchNearby" as scheme:path */
    const val URL_SEARCH_NEARBY = "https://places.googleapis.com/v1/places:searchNearby"

    private val apiKeyInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("X-Goog-Api-Key", BuildConfig.MAPS_API_KEY)
            .build()
        chain.proceed(request)
    }

    private val okHttpClientNew = OkHttpClient.Builder()
        .addInterceptor(apiKeyInterceptor)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofitNew = Retrofit.Builder()
        .baseUrl(BASE_URL_NEW)
        .client(okHttpClientNew)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: PlacesApiServiceNew = retrofitNew.create(PlacesApiServiceNew::class.java)

    fun apiKey(): String = BuildConfig.MAPS_API_KEY
}
