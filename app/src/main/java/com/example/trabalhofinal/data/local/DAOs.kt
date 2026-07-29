package com.example.trabalhofinal.data.local
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExercicioDao {
    @Query("SELECT * FROM exercicios")
    fun getAll(): Flow<List<ExercicioEntity>>

    @Query("SELECT * FROM exercicios WHERE categoria = :categoria")
    fun getByCategoria(categoria: String): Flow<List<ExercicioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exercicios: List<ExercicioEntity>)

    @Query("DELETE FROM exercicios")
    suspend fun deletarTodos()

    @Query("SELECT COUNT(*) FROM exercicios")
    suspend fun count(): Int
}

@Dao
interface TreinoDao {
    @Query("SELECT * FROM treinos ORDER BY dataHoraTimestamp DESC")
    fun getAllTreinos(): Flow<List<TreinoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTreino(treino: TreinoEntity): Long

    @Delete
    suspend fun deleteTreino(treino: TreinoEntity)
}

@Dao
interface ItemTreinoDao {
    @Query("SELECT * FROM itens_treino")
    fun getAllItens(): Flow<List<ItemTreinoEntity>>

    @Query("SELECT * FROM itens_treino WHERE treinoId = :treinoId")
    fun getItensDoTreino(treinoId: Long): Flow<List<ItemTreinoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItemTreino(item: ItemTreinoEntity): Long
}

@Dao
interface SerieDao {
    @Query("SELECT * FROM series")
    fun getAllSeries(): Flow<List<SerieEntity>>

    @Query("SELECT * FROM series WHERE itemTreinoId = :itemTreinoId")
    fun getSeriesDoItem(itemTreinoId: Long): Flow<List<SerieEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSerie(serie: SerieEntity)

    @Update
    suspend fun updateSerie(serie: SerieEntity)

    @Delete
    suspend fun deleteSerie(serie: SerieEntity)
}