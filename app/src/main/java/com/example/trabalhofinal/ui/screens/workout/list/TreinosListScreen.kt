package com.example.trabalhofinal.ui.screens.workout.list

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.trabalhofinal.data.local.ItemTreinoEntity
import com.example.trabalhofinal.data.local.SerieEntity
import com.example.trabalhofinal.data.local.TreinoEntity

@Composable
fun TreinosListScreen(
    treinos: List<TreinoEntity>,
    itensTreino: List<ItemTreinoEntity>,
    series: List<SerieEntity>,
    onTreinoSelected: (TreinoEntity) -> Unit,
    onCriarTreinoClick: () -> Unit,
    onDietaClick: () -> Unit,
    onDeletarTreino: (TreinoEntity) -> Unit,
    isLoading: Boolean = false,
    mensagemErro: String? = null,
    onRetrySync: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TreinosListTopBar(onDietaClick, onRetrySync)
        },
        floatingActionButton = {
            TreinosListFAB(onCriarTreinoClick)
        }
    ) { paddingValues ->
        TreinosListContent(
            paddingValues = paddingValues,
            treinos = treinos,
            itensTreino = itensTreino,
            series = series,
            isLoading = isLoading,
            mensagemErro = mensagemErro,
            onTreinoSelected = onTreinoSelected,
            onDeletarTreino = onDeletarTreino,
            onRetrySync = onRetrySync
        )
    }
}
