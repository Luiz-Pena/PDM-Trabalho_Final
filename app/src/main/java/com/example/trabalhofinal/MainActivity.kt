package com.example.trabalhofinal

import android.app.Application
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.trabalhofinal.data.local.*
import com.example.trabalhofinal.data.model.*
import com.example.trabalhofinal.data.remote.*
import com.example.trabalhofinal.data.repository.*
import com.example.trabalhofinal.ui.screens.workout.list.TreinosListScreen
import com.example.trabalhofinal.ui.screens.workout.details.TreinoScreen
import com.example.trabalhofinal.ui.screens.workout.create.CriarTreinoScreen
import com.example.trabalhofinal.ui.screens.workout.execution.ExecucaoTreinoScreen
import com.example.trabalhofinal.ui.screens.diet.*
import com.example.trabalhofinal.ui.theme.TrabalhoFinalTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// 1. Definição das Rotas de Navegação
sealed interface Rota {
    data object ListaTreinos : Rota
    data class DetalheTreino(val treino: TreinoEntity) : Rota
    data object CriarTreino : Rota
    data object Dieta : Rota
    data class ExecucaoTreino(val treino: TreinoEntity) : Rota
}

data class MainUiState(
    val isLoading: Boolean = true,
    val treinos: List<TreinoEntity> = emptyList(),
    val exercicios: List<ExercicioEntity> = emptyList(),
    val itensTreino: List<ItemTreinoEntity> = emptyList(),
    val series: List<SerieEntity> = emptyList(),
    val mensagemErro: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val db = MeuAppDatabase.getDatabase(application)
    val ktorClient = KtorClient.httpClient
    val apiService = WgerApiService(client = ktorClient)
    private val exercicioRepository: ExercicioRepository

    init {
        exercicioRepository = ExercicioRepository(
            apiService = apiService,
            exercicioDao = db.exercicioDao()
        )

        observarDadosBanco()
        sincronizarDados()
    }

    private fun observarDadosBanco() {
        viewModelScope.launch {
            combine(
                db.treinoDao().getAllTreinos(),
                db.exercicioDao().getAll(),
                db.itemTreinoDao().getAllItens(),
                db.serieDao().getAllSeries()
            ) { treinos, exercicios, itens, series ->
                _uiState.update { it.copy(
                    treinos = treinos,
                    exercicios = exercicios,
                    itensTreino = itens,
                    series = series
                ) }
            }.catch { e ->
                _uiState.update {
                    it.copy(mensagemErro = e.localizedMessage)
                }
            }.collect { }
        }
    }

    fun forcarSincronizacao() {
        sincronizarDados(forcar = true)
    }

    private fun sincronizarDados(forcar: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                exercicioRepository.sincronizarExerciciosSeNecessario(forcar = forcar)
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Erro ao sincronizar dados", e)
                _uiState.update { 
                    it.copy(isLoading = false, mensagemErro = "Falha ao baixar dados da API: ${e.message}") 
                }
            }
        }
    }

    fun criarTreinoComItens(
        nomeTreino: String,
        duracaoMinutos: Int,
        caloriasEstimadas: Int,
        tempoDescansoSegundos: Int,
        exerciciosSelecionados: List<ExercicioSelecionado>
    ) {
        viewModelScope.launch {
            val novoTreino = TreinoEntity(
                nome = nomeTreino,
                dataHoraTimestamp = System.currentTimeMillis(),
                duracaoMinutos = duracaoMinutos,
                caloriasEstimadas = caloriasEstimadas,
                tempoDescansoSegundos = tempoDescansoSegundos
            )
            val treinoIdGenerated = db.treinoDao().insertTreino(novoTreino)
            
            exerciciosSelecionados.forEach { selecionado ->
                val itemTreino = ItemTreinoEntity(
                    treinoId = treinoIdGenerated,
                    exercicioId = selecionado.exercicio.id
                )
                val itemIdGenerated = db.itemTreinoDao().insertItemTreino(itemTreino)
                
                selecionado.series.forEach { snapshot ->
                    db.serieDao().insertSerie(
                        SerieEntity(
                            itemTreinoId = itemIdGenerated,
                            cargaKg = snapshot.cargaKg,
                            repeticoes = snapshot.repeticoes
                        )
                    )
                }
            }
        }
    }

    fun deletarTreino(treino: TreinoEntity) {
        viewModelScope.launch {
            db.treinoDao().deleteTreino(treino)
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrabalhoFinalTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TelaNavegacao(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}



@Composable
fun TelaNavegacao(
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel = viewModel()
) {
    val backStack = remember { mutableStateListOf<Rota>(Rota.ListaTreinos) }
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        entryProvider = { rota ->
            when (rota) {
                is Rota.ListaTreinos -> NavEntry(rota) {
                    TreinosListScreen(
                        treinos = uiState.treinos,
                        itensTreino = uiState.itensTreino,
                        series = uiState.series,
                        isLoading = uiState.isLoading,
                        mensagemErro = uiState.mensagemErro,
                        onRetrySync = { mainViewModel.forcarSincronizacao() },
                        onTreinoSelected = { treinoSelecionado ->
                            backStack.add(Rota.DetalheTreino(treinoSelecionado))
                        },
                        onCriarTreinoClick = {
                            backStack.add(Rota.CriarTreino)
                        },
                        onDietaClick = {
                            backStack.add(Rota.Dieta)
                        },
                        onDeletarTreino = { treino ->
                            mainViewModel.deletarTreino(treino)
                        }
                    )
                }

                is Rota.CriarTreino -> NavEntry(rota) {
                    CriarTreinoScreen(
                        uiState = uiState,
                        onSalvarTreino = { nome, duracao, calorias, descanso, exercicios ->
                            mainViewModel.criarTreinoComItens(nome, duracao, calorias, descanso, exercicios)
                        },
                        onVoltar = { backStack.removeLastOrNull() }
                    )
                }

                is Rota.DetalheTreino -> NavEntry(rota) {
                    val idsItensTreino = uiState.itensTreino
                        .filter { it.treinoId == rota.treino.id }
                        .map { it.id }

                    val exerciciosDoTreino = uiState.exercicios.filter { exercicio ->
                        uiState.itensTreino.any { it.treinoId == rota.treino.id && it.exercicioId == exercicio.id }
                    }

                    val seriesDoTreino = uiState.series.filter { serie ->
                        idsItensTreino.contains(serie.itemTreinoId)
                    }

                    TreinoScreen(
                        treino = rota.treino,
                        exercicios = exerciciosDoTreino,
                        series = seriesDoTreino,
                        itensTreino = uiState.itensTreino,
                        onExercicioClick = { exercicio -> },
                        onIniciarTreino = {
                            backStack.add(Rota.ExecucaoTreino(rota.treino))
                        },
                        onVoltar = { backStack.removeLastOrNull() }
                    )
                }

                is Rota.Dieta -> NavEntry(rota) {
                    val dietaViewModel: DietaViewModel = viewModel()
                    val dietaUiState by dietaViewModel.uiState.collectAsStateWithLifecycle()
                    
                    DietaScreen(
                        uiState = dietaUiState,
                        onGerarPlano = { perfil -> dietaViewModel.gerarPlano(perfil) },
                        onSelecionarDia = { index -> dietaViewModel.selecionarDia(index) },
                        onReiniciar = { dietaViewModel.reiniciar() },
                        onVoltar = { backStack.removeLastOrNull() }
                    )
                }

                is Rota.ExecucaoTreino -> NavEntry(rota) {
                    val exerciciosDoTreino = uiState.exercicios.filter { exercicio ->
                        uiState.itensTreino.any { it.treinoId == rota.treino.id && it.exercicioId == exercicio.id }
                    }
                    val idsItensTreino = uiState.itensTreino
                        .filter { it.treinoId == rota.treino.id }
                        .associate { it.exercicioId to it.id }

                    ExecucaoTreinoScreen(
                        treino = rota.treino,
                        exercicios = exerciciosDoTreino,
                        series = uiState.series,
                        itemTreinoIds = idsItensTreino,
                        onVoltar = { backStack.removeLastOrNull() }
                    )
                }
            }
        }
    )
}
