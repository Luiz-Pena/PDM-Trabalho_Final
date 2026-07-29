package com.example.trabalhofinal.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://wger.de/"

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "TrabalhoFinalApp/1.0 (Android; luizh@example.com)")
                .header("Accept", "application/json")
                .build()
            chain.proceed(request)
        }
        .build()

    val wgerApi: WgerApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WgerApi::class.java)
    }
}
