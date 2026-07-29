package com.example.trabalhofinal.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

@Composable
fun TreinoItem(
    exercicio: ExercicioEntity,
    series: List<SerieEntity>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cargaMaxima = series.maxOfOrNull { it.cargaKg } ?: 0f
    val serieMax = series.maxByOrNull { it.cargaKg }
    val estimativa1RM = if (serieMax != null && serieMax.repeticoes > 0) {
        if (serieMax.repeticoes == 1) serieMax.cargaKg
        else serieMax.cargaKg * (1f + serieMax.repeticoes / 30f)
    } else 0f

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = exercicio.nome,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 18.sp
            )
            
            Text(
                text = "Máx: ${cargaMaxima.toInt()}kg  |  1RM: ${estimativa1RM.toInt()}kg",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                itemsIndexed(series) { index, serie ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(45.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF6200EE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (serie.cargaKg % 1f == 0f) serie.cargaKg.toInt().toString() else serie.cargaKg.toString(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${serie.repeticoes}x",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF2C2C2C)),
            contentAlignment = Alignment.Center
        ) {
            if (!exercicio.imagemUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = exercicio.imagemUrl,
                    contentDescription = exercicio.nome,
                    modifier = Modifier.fillMaxSize().background(Color.White),
                    contentScale = ContentScale.Fit
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Image,
                        contentDescription = null,
                        tint = Color.DarkGray,
                        modifier = Modifier.size(32.dp)
                    )
                    Text("No Image", fontSize = 10.sp, color = Color.DarkGray)
                }
            }
        }
    }
}
