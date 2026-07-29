package com.example.trabalhofinal.ui.screens.workout.details

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.trabalhofinal.data.local.ExercicioEntity
import com.example.trabalhofinal.data.local.SerieEntity
import com.example.trabalhofinal.data.local.TreinoEntity
import com.example.trabalhofinal.data.local.ItemTreinoEntity

@Composable
fun TreinoScreen(
    treino: TreinoEntity,
    exercicios: List<ExercicioEntity>,
    series: List<SerieEntity>,
    itensTreino: List<ItemTreinoEntity>,
    onExercicioClick: (ExercicioEntity) -> Unit,
    onIniciarTreino: () -> Unit,
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TreinoTopBar(onVoltar) },
        floatingActionButton = { TreinoFAB(onIniciarTreino) }
    ) { paddingValues ->
        TreinoContent(
            paddingValues = paddingValues,
            treino = treino,
            exercicios = exercicios,
            series = series,
            itensTreino = itensTreino,
            onExercicioClick = onExercicioClick
        )
    }
}
