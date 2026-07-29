package com.example.trabalhofinal.data.model

import com.example.trabalhofinal.data.local.ExercicioEntity

data class ExercicioSelecionado(
    val exercicio: ExercicioEntity,
    val series: List<SerieSnapshot>
)

data class SerieSnapshot(
    val cargaKg: Float,
    val repeticoes: Int
)
