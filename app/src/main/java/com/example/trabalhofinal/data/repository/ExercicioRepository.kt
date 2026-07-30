package com.example.trabalhofinal.data.repository

import android.util.Log
import com.example.trabalhofinal.data.local.ExercicioDao
import com.example.trabalhofinal.data.local.ExercicioEntity
import com.example.trabalhofinal.data.remote.WgerApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ExercicioRepository(
    private val apiService: WgerApiService,
    private val exercicioDao: ExercicioDao
) {
    suspend fun sincronizarExerciciosSeNecessario(forcar: Boolean = false) {
        // Thread não-principal pra nao travar
        withContext(Dispatchers.IO) {
            try {
                val totalNoBanco = exercicioDao.count()
                Log.d("ExercicioRepository", "Total de exercícios no banco: $totalNoBanco")

                if (totalNoBanco > 0 && !forcar) {
                    Log.d("ExercicioRepository", "Já existem dados, pulando sincronização.")
                    return@withContext
                    // Abortar ~Sincronização~ (é muito bom)
                }

                if (forcar) {
                    Log.d("ExercicioRepository", "Forçando sincronização. Limpando banco...")
                    exercicioDao.deletarTodos()
                }

                Log.d("ExercicioRepository", "Iniciando sincronização com API (exerciseinfo)...")

                // 7=PT, 2=EN, 1=DE, 12=FR
                val idiomasParaTentar = listOf(7, 2, null)
                var entidades = emptyList<ExercicioEntity>()

                for (idioma in idiomasParaTentar) {
                    Log.d("ExercicioRepository", "Tentando sincronizar idioma: $idioma")
                    try {
                        val response = apiService.getExerciseInfo(language = idioma, limit = 500)
                        Log.d("ExercicioRepository", "Exercícios recebidos para idioma $idioma: ${response.results.size}")

                        val mapped = response.results.mapNotNull { info ->
                            val translation = if (idioma != null) {
                                info.translations.find { it.language == idioma }
                            } else {
                                info.translations.firstOrNull()
                            }

                            if (translation == null || translation.name.isBlank()) {
                                null
                            } else {
                                ExercicioEntity(
                                    id = info.id,
                                    nome = translation.name,
                                    categoria = traduzirCategoria(info.category.name),
                                    imagemUrl = info.images.firstOrNull()?.imageUrl
                                )
                            }
                        }

                        val comImagem = mapped.filter { !it.imagemUrl.isNullOrEmpty() }
                        val resultadoFinal = if (comImagem.size >= 20) comImagem else mapped

                        if (resultadoFinal.size >= 30 || (idioma != 7 && resultadoFinal.isNotEmpty())) {
                            entidades = resultadoFinal
                            Log.d("ExercicioRepository", "Sucesso com idioma $idioma: ${entidades.size} exercícios válidos.")
                            break
                        }
                    } catch (e: Exception) {
                        Log.e("ExercicioRepository", "Erro ao buscar exercícios para idioma $idioma", e)
                    }
                }

                Log.d("ExercicioRepository", "Entidades mapeadas para salvar: ${entidades.size}")

                if (entidades.isNotEmpty()) {
                    exercicioDao.insertAll(entidades)
                    Log.d("ExercicioRepository", "Sincronização concluída! ${entidades.size} exercícios salvos.")
                } else {
                    Log.w("ExercicioRepository", "Nenhum exercício válido para salvar em nenhum dos idiomas tentados.")
                }

            } catch (e: Exception) {
                Log.e("ExercicioRepository", "Erro fatal na sincronização", e)
                throw e
            }
        }
    }

    private fun traduzirCategoria(nomeIngles: String): String {
        return when (nomeIngles) {
            "Arms" -> "Braços"
            "Legs" -> "Pernas"
            "Chest" -> "Peito"
            "Back" -> "Costas"
            "Shoulders" -> "Ombros"
            "Abdominals" -> "Abdômen"
            "Abs" -> "Abdômen"
            "Calves" -> "Panturrilhas"
            "Cardio" -> "Cardio"
            else -> nomeIngles
        }
    }
}