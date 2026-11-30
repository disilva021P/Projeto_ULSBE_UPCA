package pt.ipca.cuidas.ui.diaadia

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pt.ipca.cuidas.Contentor
import pt.ipca.cuidas.models.Percurso

data class DiaADiaViewState(
    val percursos: List<Percurso> = emptyList(),
)

class DiaADiaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DiaADiaViewState())
    val uiState: StateFlow<DiaADiaViewState> = _uiState.asStateFlow()

    // Carrega os percursos do dia a dia.
    fun fetchPercursos() {
        viewModelScope.launch {
            val percursos = withContext(Dispatchers.IO) { Contentor.conteudos.percursos() }
            _uiState.value = _uiState.value.copy(percursos = percursos)
        }
    }
}
 
