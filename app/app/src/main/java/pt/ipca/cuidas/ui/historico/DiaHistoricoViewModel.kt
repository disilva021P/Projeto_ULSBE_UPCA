package pt.ipca.cuidas.ui.historico

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pt.ipca.cuidas.data.repository.TomaRepositorio
import pt.ipca.cuidas.models.TomaDoDia

data class DiaHistoricoViewState(
    val tomas: List<TomaDoDia> = emptyList(),
) {
    val feitas: Int get() = tomas.count { it.confirmada }
}

@HiltViewModel
class DiaHistoricoViewModel @Inject constructor(
    private val tomaRepositorio: TomaRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiaHistoricoViewState())
    val uiState: StateFlow<DiaHistoricoViewState> = _uiState.asStateFlow()

    // Carrega as tomas de um dia.
    fun fetchTomas(dia: LocalDate) {
        viewModelScope.launch {
            val tomas = withContext(Dispatchers.IO) { tomaRepositorio.tomasDoDia(dia) }
            _uiState.value = DiaHistoricoViewState(tomas = tomas)
        }
    }
}
