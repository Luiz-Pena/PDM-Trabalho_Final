package com.example.trabalhofinal.ui.screens.diet

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.trabalhofinal.data.model.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietaScreen(
    uiState: EstadoTelaDieta,
    onGerarPlano: (PerfilUsuario) -> Unit,
    onSelecionarDia: (Int) -> Unit,
    onReiniciar: () -> Unit,
    onVoltar: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Plano de Dieta") },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (uiState is EstadoTelaDieta.PlanoGerado) {
                        IconButton(onClick = onReiniciar) {
                            Icon(Icons.Default.Restaurant, contentDescription = "Novo Plano")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (uiState) {
                is EstadoTelaDieta.FormularioVazio -> FormularioPerfil(onGerarPlano)
                is EstadoTelaDieta.PlanoGerado -> ExibicaoPlano(
                    plano = uiState.plano,
                    listaCompras = uiState.listaCompras,
                    diaSelecionadoIndex = uiState.diaSelecionadoIndex,
                    onSelecionarDia = onSelecionarDia
                )
            }
        }
    }
}
