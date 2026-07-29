package com.example.trabalhofinal.ui.screens.workout.create

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.trabalhofinal.MainUiState
import com.example.trabalhofinal.data.model.ExercicioSelecionado

@Composable
fun CriarTreinoScreen(
    uiState: MainUiState,
    onSalvarTreino: (String, Int, Int, Int, List<ExercicioSelecionado>) -> Unit,
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nomeTreino by remember { mutableStateOf("") }
    var duracaoTexto by remember { mutableStateOf("60") }
    var caloriasTexto by remember { mutableStateOf("300") }
    var tempoDescansoTexto by remember { mutableStateOf("60") }
    var categoriaSelecionada by remember { mutableStateOf("Todos") }
    var buscaTexto by remember { mutableStateOf("") }

    val exerciciosSelecionados = remember { mutableStateListOf<ExercicioSelecionado>() }

    val exerciciosFiltrados = remember(categoriaSelecionada, buscaTexto, uiState.exercicios) {
        filtrarExercicios(uiState.exercicios, categoriaSelecionada, buscaTexto)
    }

    Scaffold(
        modifier = modifier.fillMaxSize().imePadding(),
        topBar = {
            CriarTreinoTopBar(
                nomeTreino = nomeTreino,
                duracaoTexto = duracaoTexto,
                caloriasTexto = caloriasTexto,
                tempoDescansoTexto = tempoDescansoTexto,
                exerciciosSelecionados = exerciciosSelecionados,
                onSalvarTreino = onSalvarTreino,
                onVoltar = onVoltar
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                DadosBasicosSecao(
                    nomeTreino = nomeTreino,
                    onNomeChange = { nomeTreino = it },
                    duracaoTexto = duracaoTexto,
                    onDuracaoChange = { duracaoTexto = it },
                    caloriasTexto = caloriasTexto,
                    onCaloriasChange = { caloriasTexto = it },
                    tempoDescansoTexto = tempoDescansoTexto,
                    onDescansoChange = { tempoDescansoTexto = it }
                )
            }

            ExerciciosSelecionadosSecao(
                exerciciosSelecionados = exerciciosSelecionados
            )

            item {
                BuscaEFiltroSecao(
                    buscaTexto = buscaTexto,
                    onBuscaChange = { buscaTexto = it },
                    categoriaSelecionada = categoriaSelecionada,
                    onCategoriaChange = { categoriaSelecionada = it }
                )
            }

            ListaExerciciosDisponiveis(
                isLoading = uiState.isLoading,
                exerciciosFiltrados = exerciciosFiltrados,
                exerciciosSelecionados = exerciciosSelecionados
            )
        }
    }
}
