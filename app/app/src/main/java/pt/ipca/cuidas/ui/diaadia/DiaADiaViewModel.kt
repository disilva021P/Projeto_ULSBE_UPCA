package pt.ipca.cuidas.ui.diaadia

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
import pt.ipca.cuidas.data.repository.ConteudoRepositorio
import pt.ipca.cuidas.models.Percurso

data class DiaADiaViewState(
    val percursos: List<Percurso> = emptyList(),
)

@HiltViewModel
class DiaADiaViewModel @Inject constructor(
    private val conteudoRepositorio: ConteudoRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiaADiaViewState())
    val uiState: StateFlow<DiaADiaViewState> = _uiState.asStateFlow()

    // Carrega os percursos do dia a dia.
    fun fetchPercursos() {
        viewModelScope.launch {
            val percursos = withContext(Dispatchers.IO) { conteudoRepositorio.percursos() }
            _uiState.value = _uiState.value.copy(percursos = percursos)
        }
    }
}
