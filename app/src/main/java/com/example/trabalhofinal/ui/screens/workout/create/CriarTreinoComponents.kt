package com.example.trabalhofinal.ui.screens.workout.create

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.trabalhofinal.data.local.ExercicioEntity
import com.example.trabalhofinal.data.model.ExercicioSelecionado
import com.example.trabalhofinal.data.model.SerieSnapshot
import com.example.trabalhofinal.ui.components.CardExercicioSelecionado

val categoriasMusculares = listOf(
    "Todos", "Peito", "Costas", "Perna", "Ombro", "Bíceps", "Tríceps", "Abdômen"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CriarTreinoTopBar(
    nomeTreino: String,
    duracaoTexto: String,
    caloriasTexto: String,
    tempoDescansoTexto: String,
    exerciciosSelecionados: List<ExercicioSelecionado>,
    onSalvarTreino: (String, Int, Int, Int, List<ExercicioSelecionado>) -> Unit,
    onVoltar: () -> Unit
) {
    TopAppBar(
        title = { Text("Novo Treino") },
        navigationIcon = {
            IconButton(onClick = onVoltar) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
        },
        actions = {
            Button(
                onClick = {
                    val duracao = duracaoTexto.toIntOrNull() ?: 0
                    val calorias = caloriasTexto.toIntOrNull() ?: 0
                    val descanso = tempoDescansoTexto.toIntOrNull() ?: 60
                    if (nomeTreino.isNotBlank() && exerciciosSelecionados.isNotEmpty()) {
                        onSalvarTreino(nomeTreino, duracao, calorias, descanso, exerciciosSelecionados)
                        onVoltar()
                    }
                },
                enabled = nomeTreino.isNotBlank() && exerciciosSelecionados.isNotEmpty()
            ) {
                Text("Salvar")
            }
        }
    )
}

@Composable
fun DadosBasicosSecao(
    nomeTreino: String,
    onNomeChange: (String) -> Unit,
    duracaoTexto: String,
    onDuracaoChange: (String) -> Unit,
    caloriasTexto: String,
    onCaloriasChange: (String) -> Unit,
    tempoDescansoTexto: String,
    onDescansoChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = nomeTreino,
            onValueChange = onNomeChange,
            label = { Text("Nome do Treino (ex: Treino A - Pernas)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = duracaoTexto,
                onValueChange = onDuracaoChange,
                label = { Text("Duração (min)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = caloriasTexto,
                onValueChange = onCaloriasChange,
                label = { Text("Calorias (kcal)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = tempoDescansoTexto,
                onValueChange = onDescansoChange,
                label = { Text("Descanso (s)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }
    }
}

// Função extensão
fun LazyListScope.ExerciciosSelecionadosSecao(
    exerciciosSelecionados: SnapshotStateList<ExercicioSelecionado>
) {
    if (exerciciosSelecionados.isNotEmpty()) {
        item {
            Text(
                text = "Gerenciar Séries (${exerciciosSelecionados.size} exercícios)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }

        items(exerciciosSelecionados, key = { "sel_${it.exercicio.id}" }) { item ->
            CardExercicioSelecionado(
                item = item,
                onUpdate = { novoItem ->
                    val index = exerciciosSelecionados.indexOfFirst { it.exercicio.id == item.exercicio.id }
                    if (index != -1) exerciciosSelecionados[index] = novoItem
                },
                onRemove = { exerciciosSelecionados.remove(item) }
            )
        }
    }
}

@Composable
fun BuscaEFiltroSecao(
    buscaTexto: String,
    onBuscaChange: (String) -> Unit,
    categoriaSelecionada: String,
    onCategoriaChange: (String) -> Unit
) {
    Column {
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        Text("Adicionar Exercícios:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = buscaTexto,
            onValueChange = onBuscaChange,
            label = { Text("Buscar exercício...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text("Filtrar por Categoria:", style = MaterialTheme.typography.titleSmall)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(categoriasMusculares) { cat ->
                FilterChip(
                    selected = categoriaSelecionada == cat,
                    onClick = { onCategoriaChange(cat) },
                    label = { Text(cat) },
                    leadingIcon = if (categoriaSelecionada == cat) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null
                )
            }
        }
    }
}

// Função Extensão
fun LazyListScope.ListaExerciciosDisponiveis(
    isLoading: Boolean,
    exerciciosFiltrados: List<ExercicioEntity>,
    exerciciosSelecionados: SnapshotStateList<ExercicioSelecionado>
) {
    if (isLoading) {
        item {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    } else {
        items(exerciciosFiltrados.filter { ex -> 
            exerciciosSelecionados.none { it.exercicio.id == ex.id } 
        }, key = { "add_${it.id}" }) { exercicio ->
            Card(
                onClick = {
                    exerciciosSelecionados.add(
                        ExercicioSelecionado(
                            exercicio = exercicio,
                            series = listOf(SerieSnapshot(0f, 10))
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(exercicio.nome, style = MaterialTheme.typography.bodyMedium)
                        Text(exercicio.categoria, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }
        }
    }
}

fun filtrarExercicios(
    exercicios: List<ExercicioEntity>,
    categoria: String,
    busca: String
): List<ExercicioEntity> {
    return exercicios.filter { exercicio ->
        val bateCategoria = when (categoria) {
            "Todos" -> true
            "Peito" -> exercicio.categoria.contains("Peito", true) || exercicio.categoria.contains("Chest", true) || exercicio.categoria == "10"
            "Costas" -> exercicio.categoria.contains("Costas", true) || exercicio.categoria.contains("Back", true) || exercicio.categoria == "12"
            "Perna" -> exercicio.categoria.contains("Perna", true) || exercicio.categoria.contains("Legs", true) || exercicio.categoria == "9"
            "Ombro" -> exercicio.categoria.contains("Ombro", true) || exercicio.categoria.contains("Shoulders", true) || exercicio.categoria == "13"
            "Bíceps" -> exercicio.categoria.contains("Bíceps", true) || exercicio.categoria.contains("Arms", true) || exercicio.categoria == "8"
            "Tríceps" -> exercicio.categoria.contains("Tríceps", true) || exercicio.categoria.contains("Arms", true) || exercicio.categoria == "8"
            "Abdômen" -> exercicio.categoria.contains("Abdômen", true) || exercicio.categoria.contains("Abs", true) || exercicio.categoria == "14"
            else -> exercicio.categoria.contains(categoria, ignoreCase = true)
        }
        val bateBusca = busca.isBlank() || exercicio.nome.contains(busca, ignoreCase = true)
        bateCategoria && bateBusca
    }
}
