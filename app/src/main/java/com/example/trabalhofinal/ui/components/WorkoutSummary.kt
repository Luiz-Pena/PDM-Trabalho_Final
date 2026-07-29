package com.example.trabalhofinal.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.trabalhofinal.data.local.SerieEntity
import com.example.trabalhofinal.data.local.TreinoEntity

@Composable
fun WorkoutSummary(
    treino: TreinoEntity,
    series: List<SerieEntity>,
    totalExercicios: Int,
    modifier: Modifier = Modifier
) {

    val totalSets = series.size

    var repTotal = 0
    var volumeTotalKg = 0f

    series.forEach { serie ->
        repTotal += serie.repeticoes
        volumeTotalKg += (serie.cargaKg * serie.repeticoes)
    }

    val intensidade = if (treino.duracaoMinutos > 0) {
        (volumeTotalKg / treino.duracaoMinutos).toInt()
    } else {
        0
    }

    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            SummaryText(
                value = "${treino.caloriasEstimadas}",
                label = "KCAL",
                modifier = Modifier.weight(1f)
            )
            SummaryText(
                value = "${treino.duracaoMinutos}",
                label = "DURATION",
                modifier = Modifier.weight(1f)
            )
            SummaryText(
                value = "${volumeTotalKg.toInt()}",
                label = "VOLUME",
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(color = Color.DarkGray, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            SummaryText(
                value = "$totalExercicios",
                label = "EXERCISES",
                modifier = Modifier.weight(1f),
                valueColor = Color(0xFFBB86FC)
            )
            SummaryText(
                value = "$totalSets",
                label = "SETS",
                modifier = Modifier.weight(1f),
                valueColor = Color(0xFFBB86FC)
            )
            SummaryText(
                value = "$repTotal",
                label = "REPS",
                modifier = Modifier.weight(1f),
                valueColor = Color(0xFFBB86FC)
            )
            SummaryText(
                value = "$intensidade",
                label = "INTENSITY",
                modifier = Modifier.weight(1f),
                valueColor = Color(0xFFBB86FC)
            )
        }
    }
}
