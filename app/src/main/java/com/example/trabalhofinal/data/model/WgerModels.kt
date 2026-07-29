package com.example.trabalhofinal.data.model

import com.google.gson.annotations.SerializedName

data class PaginatedResponse<T>(
    val count: Int,
    val next: String?,
    val results: List<T>
)

data class Category(
    val id: Int,
    val name: String
)

data class Exercise(
    val id: Int,
    val name: String?,
    val category: Int,
    val language: Int
)

data class ExerciseImage(
    val id: Int,
    val exercise: Int?,
    @SerializedName("image") val imageUrl: String
)

data class ExerciseInfo(
    val id: Int,
    val category: Category,
    val translations: List<ExerciseTranslation>, // documentation says 'exercises' sometimes, but read_url said 'translations'
    val images: List<ExerciseImageInfo>
)

data class ExerciseTranslation(
    val name: String,
    val language: Int
)

data class ExerciseImageInfo(
    @SerializedName("image") val imageUrl: String
)
