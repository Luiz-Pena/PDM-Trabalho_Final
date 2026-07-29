package com.example.trabalhofinal.data.remote

import com.example.trabalhofinal.data.model.Category
import com.example.trabalhofinal.data.model.Exercise
import com.example.trabalhofinal.data.model.ExerciseImage
import com.example.trabalhofinal.data.model.ExerciseInfo
import com.example.trabalhofinal.data.model.PaginatedResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WgerApi {
    @GET("api/v2/exercisecategory/")
    suspend fun getCategories(): PaginatedResponse<Category>

    @GET("api/v2/exercise/")
    suspend fun getExercises(
        @Query("language") language: Int? = null,
        @Query("limit") limit: Int = 200,
        @Query("status") status: Int = 2
    ): PaginatedResponse<Exercise>

    @GET("api/v2/exerciseimage/")
    suspend fun getExerciseImages(
        @Query("limit") limit: Int = 200
    ): PaginatedResponse<ExerciseImage>

    @GET("api/v2/exerciseinfo/")
    suspend fun getExerciseInfo(
        @Query("language") language: Int? = null,
        @Query("limit") limit: Int = 200,
        @Query("status") status: Int = 2
    ): PaginatedResponse<ExerciseInfo>
}