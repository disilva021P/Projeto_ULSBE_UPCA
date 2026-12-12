package pt.ipca.cuidas.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pt.ipca.cuidas.data.repository.RegistoDiasRepositorio
import pt.ipca.cuidas.data.repository.TomaRepositorio
import pt.ipca.cuidas.models.RegistoDia
import pt.ipca.cuidas.models.TomaDoDia

data class HomeViewState(
    val proximaToma: TomaDoDia? = null,
    val semana: List<RegistoDia> = emptyList(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val tomaRepositorio: TomaRepositorio,
    private val registoDiasRepositorio: RegistoDiasRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeViewState())
    val uiState: StateFlow<HomeViewState> = _uiState.asStateFlow()

    // Carrega a próxima toma e a última semana.
    fun fetchResumo() {
        viewModelScope.launch {
            val proxima = withContext(Dispatchers.IO) { tomaRepositorio.tomasDoDia().firstOrNull { !it.confirmada } }
            val semana = withContext(Dispatchers.IO) { registoDiasRepositorio.ultimosDias(7) }
            _uiState.value = _uiState.value.copy(proximaToma = proxima, semana = semana)
        }
    }

    // Confirma a toma e atualiza o resumo.
    fun confirmarToma(toma: TomaDoDia) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { tomaRepositorio.confirmar(toma.horario.id) }
            fetchResumo()
        }
    }
}
