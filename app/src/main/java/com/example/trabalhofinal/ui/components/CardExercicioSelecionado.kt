package com.example.trabalhofinal.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trabalhofinal.data.model.ExercicioSelecionado
import com.example.trabalhofinal.data.model.SerieSnapshot

@Composable
fun CardExercicioSelecionado(
    item: ExercicioSelecionado,
    onUpdate: (ExercicioSelecionado) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.exercicio.nome, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.Delete, contentDescription = "Remover", tint = MaterialTheme.colorScheme.error)
                }
            }

            item.series.forEachIndexed { index, serie ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("${index + 1}", modifier = Modifier.width(20.dp), fontSize = 12.sp)

                    OutlinedTextField(
                        value = if (serie.cargaKg == 0f) "" else serie.cargaKg.toInt().toString(),
                        onValueChange = {
                            val v = it.toFloatOrNull() ?: 0f
                            val novas = item.series.toMutableList()
                            novas[index] = novas[index].copy(cargaKg = v)
                            onUpdate(item.copy(series = novas))
                        },
                        modifier = Modifier.weight(1f),
                        label = { Text("kg", fontSize = 10.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = if (serie.repeticoes == 0) "" else serie.repeticoes.toString(),
                        onValueChange = {
                            val v = it.toIntOrNull() ?: 0
                            val novas = item.series.toMutableList()
                            novas[index] = novas[index].copy(repeticoes = v)
                            onUpdate(item.copy(series = novas))
                        },
                        modifier = Modifier.weight(1f),
                        label = { Text("reps", fontSize = 10.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    IconButton(onClick = {
                        val novas = item.series.toMutableList()
                        novas.removeAt(index)
                        onUpdate(item.copy(series = novas))
                    }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Gray)
                    }
                }
            }

            TextButton(
                onClick = {
                    val ultimaSerie = item.series.lastOrNull()
                    val novaSerie = if (ultimaSerie != null) {
                        SerieSnapshot(ultimaSerie.cargaKg, ultimaSerie.repeticoes)
                    } else {
                        SerieSnapshot(0f, 10)
                    }
                    val novas = item.series + novaSerie
                    onUpdate(item.copy(series = novas))
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Adicionar Série", fontSize = 12.sp)
            }
        }
    }
}