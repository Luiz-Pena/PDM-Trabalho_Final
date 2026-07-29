package com.example.trabalhofinal.ui.screens.diet

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.trabalhofinal.util.GeradorPlanoDieta
import com.example.trabalhofinal.util.GerenciadorPersistencia
import com.example.trabalhofinal.data.model.ItemCompra
import com.example.trabalhofinal.data.model.PerfilUsuario
import com.example.trabalhofinal.data.model.PlanoSemanal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class EstadoTelaDieta {
    object FormularioVazio : EstadoTelaDieta()
    data class PlanoGerado(
        val plano: PlanoSemanal,
        val listaCompras: List<ItemCompra>,
        val diaSelecionadoIndex: Int = 0
    ) : EstadoTelaDieta()
}

class DietaViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<EstadoTelaDieta>(EstadoTelaDieta.FormularioVazio)
    val uiState: StateFlow<EstadoTelaDieta> = _uiState.asStateFlow()

    init {
        carregarPlanoSalvo()
    }

    private fun carregarPlanoSalvo() {
        val plano = GerenciadorPersistencia.carregarPlano(getApplication())
        if (plano != null) {
            val listaCompras = GeradorPlanoDieta.gerarListaDeCompras(plano)
            _uiState.value = EstadoTelaDieta.PlanoGerado(plano, listaCompras)
        }
    }

    fun gerarPlano(perfil: PerfilUsuario) {
        viewModelScope.launch {
            val plano = GeradorPlanoDieta.gerarPlanoSemanal(perfil)
            val listaCompras = GeradorPlanoDieta.gerarListaDeCompras(plano)
            _uiState.value = EstadoTelaDieta.PlanoGerado(plano, listaCompras)
            GerenciadorPersistencia.salvarPlano(getApplication(), plano)
        }
    }

    fun selecionarDia(index: Int) {
        val estadoAtual = _uiState.value
        if (estadoAtual is EstadoTelaDieta.PlanoGerado) {
            _uiState.value = estadoAtual.copy(diaSelecionadoIndex = index)
        }
    }

    fun reiniciar() {
        GerenciadorPersistencia.limparPlano(getApplication())
        _uiState.value = EstadoTelaDieta.FormularioVazio
    }
}
