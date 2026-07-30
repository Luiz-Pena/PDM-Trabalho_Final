package com.example.trabalhofinal.ui.screens.workout.execution

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.trabalhofinal.data.local.ExercicioEntity
import com.example.trabalhofinal.data.local.SerieEntity
import com.example.trabalhofinal.data.local.TreinoEntity
import kotlinx.coroutines.delay

@Composable
fun ExecucaoTreinoScreen(
    treino: TreinoEntity,
    exercicios: List<ExercicioEntity>,
    series: List<SerieEntity>,
    itemTreinoIds: Map<Int, Long>,
    onVoltar: () -> Unit
) {
    var exercicioSelecionado by remember { mutableStateOf<ExercicioEntity?>(null) }
    var tempoRestante by remember { mutableIntStateOf(0) }
    var mostrarTimer by remember { mutableStateOf(false) }
    
    val seriesConcluidas = remember { mutableStateMapOf<Long, Boolean>() }

    // Corrotina, quando os parametros muda executa o codigo
    LaunchedEffect(mostrarTimer, tempoRestante) {
        if (mostrarTimer && tempoRestante > 0) {
            delay(1000)
            tempoRestante--
            if (tempoRestante == 0) mostrarTimer = false
        }
    }

    Scaffold(
        topBar = {
            ExecucaoTopBar(
                titulo = exercicioSelecionado?.nome ?: "Executando: ${treino.nome}",
                onVoltar = {
                    if (exercicioSelecionado != null) exercicioSelecionado = null
                    else onVoltar()
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TempoHeader(duracaoMinutos = treino.duracaoMinutos)

            if (exercicioSelecionado == null) {
                ListaSelecaoExercicio(
                    exercicios = exercicios,
                    series = series,
                    itemTreinoIds = itemTreinoIds,
                    seriesConcluidas = seriesConcluidas,
                    onExercicioSelected = { exercicioSelecionado = it }
                )
            } else {
                DetalheExercicioExecucao(
                    exercicio = exercicioSelecionado!!,
                    series = series.filter { it.itemTreinoId == itemTreinoIds[exercicioSelecionado!!.id] },
                    seriesConcluidas = seriesConcluidas,
                    tempoDescanso = treino.tempoDescansoSegundos,
                    onSerieToggle = { serieId, concluida ->
                        seriesConcluidas[serieId] = concluida
                        if (concluida) {
                            tempoRestante = treino.tempoDescansoSegundos
                            mostrarTimer = true
                        }
                    }
                )
            }
        }

        TimerOverlay(
            visible = mostrarTimer,
            tempoRestante = tempoRestante,
            onPular = { mostrarTimer = false }
        )
    }
}
