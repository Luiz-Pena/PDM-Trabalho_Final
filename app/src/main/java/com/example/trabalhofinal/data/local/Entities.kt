package com.example.trabalhofinal.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "exercicios")
@Serializable
data class ExercicioEntity(
    @PrimaryKey
    val id: Int,
    val nome: String,
    val categoria: String,
    val imagemUrl: String?
)

@Entity(tableName = "treinos")
data class TreinoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nome: String,
    val dataHoraTimestamp: Long,
    val duracaoMinutos: Int,
    val caloriasEstimadas: Int,
    val tempoDescansoSegundos: Int = 60
)

@Entity(
    tableName = "itens_treino",
    foreignKeys = [
        ForeignKey(
            entity = TreinoEntity::class,
            parentColumns = ["id"],
            childColumns = ["treinoId"],
            onDelete = CASCADE
        ),
        ForeignKey(
            entity = ExercicioEntity::class,
            parentColumns = ["id"],
            childColumns = ["exercicioId"],
            onDelete = CASCADE
        )
    ]
)
data class ItemTreinoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val treinoId: Long,
    val exercicioId: Int
)

@Entity(
    tableName = "series",
    foreignKeys = [
        ForeignKey(
            entity = ItemTreinoEntity::class,
            parentColumns = ["id"],
            childColumns = ["itemTreinoId"],
            onDelete = CASCADE
        )
    ]
)
data class SerieEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val itemTreinoId: Long,
    val cargaKg: Float,
    val repeticoes: Int
)