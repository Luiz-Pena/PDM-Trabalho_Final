package com.example.trabalhofinal.ui.screens.diet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trabalhofinal.data.model.*

@Composable
fun FormularioPerfil(onGerar: (PerfilUsuario) -> Unit) {
    var nome by remember { mutableStateOf("") }
    var idade by remember { mutableStateOf("25") }
    var peso by remember { mutableStateOf("70") }
    var altura by remember { mutableStateOf("170") }
    var sexo by remember { mutableStateOf(Sexo.MASCULINO) }
    var nivelAtividade by remember { mutableStateOf(NivelAtividade.MODERADO) }
    var objetivo by remember { mutableStateOf(Objetivo.MANTER) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Informe seus dados para gerar a dieta:", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = nome, onValueChange = { nome = it },
            label = { Text("Nome") }, modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = idade, onValueChange = { idade = it },
                label = { Text("Idade") }, modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = peso, onValueChange = { peso = it },
                label = { Text("Peso (kg)") }, modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = altura, onValueChange = { altura = it },
                label = { Text("Altura (cm)") }, modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }

        Text("Sexo:")
        Row {
            Sexo.values().forEach { s ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { sexo = s }) {
                    RadioButton(selected = (sexo == s), onClick = { sexo = s })
                    Text(if (s == Sexo.MASCULINO) "Masc" else "Fem")
                }
                Spacer(Modifier.width(8.dp))
            }
        }

        Text("Nível de Atividade:")
        NivelAtividade.values().forEach { nivel ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { nivelAtividade = nivel }) {
                RadioButton(selected = (nivelAtividade == nivel), onClick = { nivelAtividade = nivel })
                Text(nivel.label, fontSize = 14.sp)
            }
        }

        Text("Objetivo:")
        Objetivo.values().forEach { obj ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { objetivo = obj }) {
                RadioButton(selected = (objetivo == obj), onClick = { objetivo = obj })
                Text(obj.label)
            }
        }

        Button(
            onClick = {
                onGerar(
                    PerfilUsuario(
                        nome, idade.toIntOrNull() ?: 20, sexo,
                        altura.toDoubleOrNull() ?: 170.0, peso.toDoubleOrNull() ?: 70.0,
                        nivelAtividade, objetivo
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            enabled = nome.isNotBlank()
        ) {
            Text("Gerar Dieta Personalizada")
        }
    }
}

@Composable
fun ExibicaoPlano(
    plano: PlanoSemanal,
    listaCompras: List<ItemCompra>,
    diaSelecionadoIndex: Int,
    onSelecionarDia: (Int) -> Unit
) {
    var abaSelecionada by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = abaSelecionada) {
            Tab(selected = abaSelecionada == 0, onClick = { abaSelecionada = 0 }, text = { Text("Diário") })
            Tab(selected = abaSelecionada == 1, onClick = { abaSelecionada = 1 }, text = { Text("Compras") })
        }

        if (abaSelecionada == 0) {
            ScrollableTabRow(
                selectedTabIndex = diaSelecionadoIndex,
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                plano.dias.forEachIndexed { index, dia ->
                    Tab(
                        selected = diaSelecionadoIndex == index,
                        onClick = { onSelecionarDia(index) },
                        text = { Text(dia.diaSemana) }
                    )
                }
            }

            val diaAtual = plano.dias[diaSelecionadoIndex]
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    MetasHeader(plano.metas, diaAtual)
                }
                items(diaAtual.refeicoes) { refeicao ->
                    CardRefeicao(refeicao)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text("Lista de Compras Semanal", style = MaterialTheme.typography.titleLarge)
                    Text("Total para os 7 dias de plano", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                }
                items(listaCompras) { item ->
                    ListItem(
                        headlineContent = { Text(item.nomeAlimento) },
                        supportingContent = { Text("${item.quantidadeTotalG.toInt()}g - ${item.categoria}") },
                        leadingContent = { Icon(Icons.Default.ShoppingCart, null) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun MetasHeader(metas: MetasNutricionais, dia: PlanoDiario) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Metas Diárias", fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MetaItem("Calorias", "${metas.caloriasAlvo} kcal")
                MetaItem("Proteína", "${metas.proteinaG}g")
                MetaItem("Carbo", "${metas.carboidratoG}g")
                MetaItem("Gordura", "${metas.gorduraG}g")
            }
        }
    }
}

@Composable
fun MetaItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(label, fontSize = 10.sp)
    }
}

@Composable
fun CardRefeicao(refeicao: Refeicao) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(refeicao.nomeRefeicao, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("${refeicao.kcalTotal.toInt()} kcal", fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            refeicao.itens.forEach { item ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("• ${item.alimento.nome}", fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text("${item.quantidadeG.toInt()}g", fontSize = 14.sp)
                }
            }
        }
    }
}
