package com.example.trabalhofinal.ui.screens.workout.list

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.trabalhofinal.data.local.ItemTreinoEntity
import com.example.trabalhofinal.data.local.SerieEntity
import com.example.trabalhofinal.data.local.TreinoEntity
import com.example.trabalhofinal.ui.components.TreinoCard

// Biblioteca do Experimental instável/experimental
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreinosListTopBar(
    onDietaClick: () -> Unit,
    onRetrySync: () -> Unit
) {
    TopAppBar(
        title = { Text("Meus Treinos") },
        actions = {
            IconButton(onClick = onDietaClick) {
                Icon(Icons.Default.Restaurant, contentDescription = "Plano de Dieta")
            }
            IconButton(onClick = onRetrySync) {
                Icon(Icons.Default.Refresh, contentDescription = "Sincronizar Exercícios")
            }
        }
    )
}

@Composable
fun TreinosListFAB(onCriarTreinoClick: () -> Unit) {
    FloatingActionButton(
        onClick = onCriarTreinoClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Icon(Icons.Default.Add, contentDescription = "Criar Novo Treino")
    }
}

@Composable
fun TreinosListContent(
    paddingValues: PaddingValues,
    treinos: List<TreinoEntity>,
    itensTreino: List<ItemTreinoEntity>,
    series: List<SerieEntity>,
    isLoading: Boolean,
    mensagemErro: String?,
    onTreinoSelected: (TreinoEntity) -> Unit,
    onDeletarTreino: (TreinoEntity) -> Unit,
    onRetrySync: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(horizontal = 16.dp)
    ) {
        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            mensagemErro != null -> {
                ErrorView(mensagemErro, onRetrySync)
            }
            treinos.isEmpty() -> {
                EmptyView()
            }
            else -> {
                TreinoLazyList(
                    treinos = treinos,
                    itensTreino = itensTreino,
                    series = series,
                    onTreinoSelected = onTreinoSelected,
                    onDeletarTreino = onDeletarTreino
                )
            }
        }
    }
}

@Composable
fun ErrorView(mensagem: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = mensagem, color = Color.Red, modifier = Modifier.padding(16.dp))
        Button(onClick = onRetry) {
            Text("Tentar Novamente")
        }
    }
}

@Composable
fun EmptyView() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Nenhum treino registrado ainda.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray
        )
    }
}

@Composable
fun TreinoLazyList(
    treinos: List<TreinoEntity>,
    itensTreino: List<ItemTreinoEntity>,
    series: List<SerieEntity>,
    onTreinoSelected: (TreinoEntity) -> Unit,
    onDeletarTreino: (TreinoEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = treinos,
            key = { treino -> treino.id }
        ) { treino ->
            val idsItensDoTreino = itensTreino
                .filter { it.treinoId == treino.id }
                .map { it.id }

            val seriesDoTreino = series.filter { serie ->
                idsItensDoTreino.contains(serie.itemTreinoId)
            }

            val qtdExercicios = idsItensDoTreino.size

            TreinoCard(
                treino = treino,
                seriesDoTreino = seriesDoTreino,
                quantidadeExercicios = qtdExercicios,
                onClick = { onTreinoSelected(treino) },
                onDelete = { onDeletarTreino(treino) }
            )
        }
    }
}
