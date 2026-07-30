package com.example.trabalhofinal.data.model

import com.example.trabalhofinal.data.local.ExercicioEntity
import kotlinx.serialization.Serializable

@Serializable
data class ExercicioSelecionado(
    val exercicio: ExercicioEntity,
    val series: List<SerieSnapshot>
)

@Serializable
data class SerieSnapshot(
    val cargaKg: Float,
    val repeticoes: Int
)
