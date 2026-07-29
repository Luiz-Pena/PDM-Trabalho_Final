package com.example.trabalhofinal.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class Sexo { MASCULINO, FEMININO }

@Serializable
enum class NivelAtividade(val fator: Double, val label: String) {
    SEDENTARIO(1.2, "Sedentário (pouco ou nenhum exercício)"),
    LEVE(1.375, "Leve (1-3x por semana)"),
    MODERADO(1.55, "Moderado (3-5x por semana)"),
    ALTO(1.725, "Alto (6-7x por semana)"),
    MUITO_ALTO(1.9, "Muito alto (atleta / trabalho físico)")
}

@Serializable
enum class Objetivo(val label: String) {
    EMAGRECER("Emagrecer"),
    MANTER("Manter peso"),
    GANHAR_MASSA("Ganhar massa")
}

@Serializable
data class PerfilUsuario(
    val nome: String,
    val idade: Int,
    val sexo: Sexo,
    val alturaCm: Double,
    val pesoKg: Double,
    val nivelAtividade: NivelAtividade,
    val objetivo: Objetivo
)

@Serializable
data class MetasNutricionais(
    val caloriasAlvo: Int,
    val proteinaG: Int,
    val carboidratoG: Int,
    val gorduraG: Int
)

@Serializable
data class Alimento(
    val nome: String,
    val categoria: String, // "proteina", "carboidrato", "gordura", "vegetal", "fruta"
    val kcalPor100g: Double,
    val proteinaPor100g: Double,
    val carboPor100g: Double,
    val gorduraPor100g: Double
)

@Serializable
data class ItemRefeicao(
    val alimento: Alimento,
    val quantidadeG: Double
) {
    val kcal get() = alimento.kcalPor100g * quantidadeG / 100
    val proteina get() = alimento.proteinaPor100g * quantidadeG / 100
    val carbo get() = alimento.carboPor100g * quantidadeG / 100
    val gordura get() = alimento.gorduraPor100g * quantidadeG / 100
}

@Serializable
data class Refeicao(
    val nomeRefeicao: String, // Café da manhã, Almoço, Lanche, Jantar
    val itens: List<ItemRefeicao>
) {
    val kcalTotal get() = itens.sumOf { it.kcal }
    val proteinaTotal get() = itens.sumOf { it.proteina }
    val carboTotal get() = itens.sumOf { it.carbo }
    val gorduraTotal get() = itens.sumOf { it.gordura }
}

@Serializable
data class PlanoDiario(
    val diaSemana: String, // Seg, Ter, Qua...
    val refeicoes: List<Refeicao>
) {
    val kcalTotal get() = refeicoes.sumOf { it.kcalTotal }
    val proteinaTotal get() = refeicoes.sumOf { it.proteinaTotal }
    val carboTotal get() = refeicoes.sumOf { it.carboTotal }
    val gorduraTotal get() = refeicoes.sumOf { it.gorduraTotal }
}

@Serializable
data class PlanoSemanal(
    val perfil: PerfilUsuario,
    val metas: MetasNutricionais,
    val dias: List<PlanoDiario>
)

@Serializable
data class ItemCompra(
    val nomeAlimento: String,
    val quantidadeTotalG: Double,
    val categoria: String
)
