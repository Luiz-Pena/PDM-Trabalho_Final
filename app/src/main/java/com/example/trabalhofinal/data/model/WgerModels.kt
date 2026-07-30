package com.example.trabalhofinal.data.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PaginatedResponse<T>(
    val count: Int,
    val next: String?,
    val results: List<T>
)

@Serializable
data class Category(
    val id: Int,
    val name: String
)

@Serializable
data class Exercise(
    val id: Int,
    val name: String?,
    val category: Int,
    val language: Int
)

@Serializable
data class ExerciseImage(
    val id: Int,
    val exercise: Int?,
    @SerialName("image") val imageUrl: String
)

@Serializable
data class ExerciseInfo(
    val id: Int,
    val category: Category,
    val translations: List<ExerciseTranslation>,
    val images: List<ExerciseImageInfo>
)

@Serializable
data class ExerciseTranslation(
    val name: String,
    val language: Int
)

@Serializable
data class ExerciseImageInfo(
    @SerialName("image") val imageUrl: String
)
