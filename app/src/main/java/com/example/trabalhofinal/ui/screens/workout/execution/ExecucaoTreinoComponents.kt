package com.example.trabalhofinal.ui.screens.workout.execution

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.trabalhofinal.data.local.ExercicioEntity
import com.example.trabalhofinal.data.local.SerieEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Biblioteca do Experimental instável/experimental
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExecucaoTopBar(titulo: String, onVoltar: () -> Unit) {
    TopAppBar(
        title = { Text(titulo) },
        navigationIcon = {
            IconButton(onClick = onVoltar) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
        }
    )
}

@Composable
fun TempoHeader(duracaoMinutos: Int) {
    val horaInicio = remember { System.currentTimeMillis() }
    val horaFimIdeal = remember { horaInicio + (duracaoMinutos * 60 * 1000L) }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("INÍCIO", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text(timeFormat.format(Date(horaInicio)), fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("FIM IDEAL ($duracaoMinutos min)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text(timeFormat.format(Date(horaFimIdeal)), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun ListaSelecaoExercicio(
    exercicios: List<ExercicioEntity>,
    series: List<SerieEntity>,
    itemTreinoIds: Map<Int, Long>,
    seriesConcluidas: SnapshotStateMap<Long, Boolean>,
    onExercicioSelected: (ExercicioEntity) -> Unit
) {
    Column {
        Text(
            "Selecione um exercício:",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.titleMedium
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(exercicios) { exercicio ->
                val itemTreinoId = itemTreinoIds[exercicio.id]
                val seriesDeste = series.filter { it.itemTreinoId == itemTreinoId }
                val concluidasDeste = seriesDeste.count { seriesConcluidas[it.id] == true }
                val totalDeste = seriesDeste.size
                val tudoConcluido = totalDeste > 0 && concluidasDeste == totalDeste
                
                CardExercicioExecucao(
                    exercicio = exercicio,
                    concluidas = concluidasDeste,
                    total = totalDeste,
                    tudoConcluido = tudoConcluido,
                    onClick = { onExercicioSelected(exercicio) }
                )
            }
        }
    }
}

@Composable
fun CardExercicioExecucao(
    exercicio: ExercicioEntity,
    concluidas: Int,
    total: Int,
    tudoConcluido: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (tudoConcluido) Color(0xFF1B5E20).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                AsyncImage(
                    model = exercicio.imagemUrl,
                    contentDescription = null,
                    modifier = Modifier.size(50.dp).clip(RoundedCornerShape(4.dp)).background(Color.White),
                    contentScale = ContentScale.Fit
                )
                if (tudoConcluido) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.align(Alignment.BottomEnd).size(20.dp).background(Color.Black, CircleShape)
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(exercicio.nome, fontWeight = FontWeight.Bold)
                Text("$concluidas/$total séries concluídas", fontSize = 12.sp, color = if (tudoConcluido) Color(0xFF81C784) else Color.Gray)
            }
            if (tudoConcluido) {
                Text("CONCLUÍDO", color = Color(0xFF81C784), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DetalheExercicioExecucao(
    exercicio: ExercicioEntity,
    series: List<SerieEntity>,
    seriesConcluidas: SnapshotStateMap<Long, Boolean>,
    tempoDescanso: Int,
    onSerieToggle: (Long, Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = exercicio.imagemUrl,
                contentDescription = exercicio.nome,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
        
        Spacer(Modifier.height(16.dp))
        Text(exercicio.nome, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(24.dp))
        
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(series) { index, serie ->
                val concluida = seriesConcluidas[serie.id] == true
                CardSerieExecucao(
                    index = index,
                    serie = serie,
                    concluida = concluida,
                    onToggle = { onSerieToggle(serie.id, it) }
                )
            }
        }
    }
}

@Composable
fun CardSerieExecucao(
    index: Int,
    serie: SerieEntity,
    concluida: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (concluida) Color(0xFF1B5E20) else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Série ${index + 1}", fontSize = 12.sp, color = if (concluida) Color.White.copy(alpha = 0.7f) else Color.Gray)
                Text("${serie.cargaKg.toInt()}kg x ${serie.repeticoes} reps", fontWeight = FontWeight.Bold)
            }
            
            IconButton(onClick = { onToggle(!concluida) }) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Concluir",
                    tint = if (concluida) Color.White else Color.Gray
                )
            }
        }
    }
}

@Composable
fun TimerOverlay(
    visible: Boolean,
    tempoRestante: Int,
    onPular: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.size(250.dp),
                shape = CircleShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.White)
                    Spacer(Modifier.height(8.dp))
                    Text("DESCANSO", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    Text("${tempoRestante}s", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Black)
                    TextButton(onClick = onPular) {
                        Text("PULAR", color = Color.White)
                    }
                }
            }
        }
    }
}
