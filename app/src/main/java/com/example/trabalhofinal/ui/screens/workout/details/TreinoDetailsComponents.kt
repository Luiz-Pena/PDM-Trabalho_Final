package com.example.trabalhofinal.ui.screens.workout.details

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trabalhofinal.ui.components.WorkoutSummary
import com.example.trabalhofinal.ui.components.TreinoItem
import com.example.trabalhofinal.data.local.ExercicioEntity
import com.example.trabalhofinal.data.local.SerieEntity
import com.example.trabalhofinal.data.local.TreinoEntity
import com.example.trabalhofinal.data.local.ItemTreinoEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Biblioteca do Experimental instável/experimental
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreinoTopBar(onVoltar: () -> Unit) {
    TopAppBar(
        title = { Text("Detalhes do Treino") },
        navigationIcon = {
            IconButton(onClick = onVoltar) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
        }
    )
}

@Composable
fun TreinoFAB(onIniciarTreino: () -> Unit) {
    ExtendedFloatingActionButton(
        onClick = onIniciarTreino,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        text = { Text("Iniciar Treino") },
        icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) }
    )
}

@Composable
fun TreinoContent(
    paddingValues: PaddingValues,
    treino: TreinoEntity,
    exercicios: List<ExercicioEntity>,
    series: List<SerieEntity>,
    itensTreino: List<ItemTreinoEntity>,
    onExercicioClick: (ExercicioEntity) -> Unit
) {
    val dateFormat = SimpleDateFormat("dd 'de' MMMM, yyyy", Locale.forLanguageTag("pt-BR"))
    val dataFormatada = dateFormat.format(Date(treino.dataHoraTimestamp))

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            TreinoHeader(nome = treino.nome, dataFormatada = dataFormatada)
        }

        item {
            WorkoutSummary(
                treino = treino,
                series = series,
                totalExercicios = exercicios.size
            )
        }

        items(
            items = exercicios,
            key = { exercicio -> exercicio.id }
        ) { exercicio ->
            val itemTreino = itensTreino.find { it.exercicioId == exercicio.id && it.treinoId == treino.id }
            val seriesDoExercicio = series.filter { serie ->
                serie.itemTreinoId == itemTreino?.id
            }

            TreinoItem(
                exercicio = exercicio,
                series = seriesDoExercicio,
                onClick = { onExercicioClick(exercicio) }
            )
        }
    }
}

@Composable
fun TreinoHeader(nome: String, dataFormatada: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = nome,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = dataFormatada,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            letterSpacing = 1.sp
        )
    }
}
