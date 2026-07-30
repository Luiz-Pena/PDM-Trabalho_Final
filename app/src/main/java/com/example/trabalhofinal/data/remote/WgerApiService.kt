package com.example.trabalhofinal.data.remote

import com.example.trabalhofinal.data.model.ExerciseInfo
import com.example.trabalhofinal.data.model.PaginatedResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class WgerApiService(private val client: HttpClient = KtorClient.httpClient) {

    suspend fun getExerciseInfo(
        language: Int? = null,
        limit: Int = 500
    ): PaginatedResponse<ExerciseInfo> {
        return client.get("api/v2/exerciseinfo/") {
            language?.let { parameter("language", it) }
            parameter("limit", limit)
        }.body()
    }
}