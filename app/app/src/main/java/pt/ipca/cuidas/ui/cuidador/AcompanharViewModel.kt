package pt.ipca.cuidas.ui.cuidador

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
import pt.ipca.cuidas.data.local.Preferencias
import pt.ipca.cuidas.data.repository.CompreensaoRepositorio
import pt.ipca.cuidas.data.repository.RegistoDiasRepositorio
import pt.ipca.cuidas.models.Duvida
import pt.ipca.cuidas.models.ResumoCompreensao
import pt.ipca.cuidas.models.ResumoRegisto

data class AcompanharViewState(
    val autorizado: Boolean = false,
    val registo: ResumoRegisto = ResumoRegisto(emptyList(), null),
    val compreensao: ResumoCompreensao = ResumoCompreensao(0, 0, 0),
    val duvidas: List<Duvida> = emptyList(),
)

@HiltViewModel
class AcompanharViewModel @Inject constructor(
    private val preferencias: Preferencias,
    private val registoDiasRepositorio: RegistoDiasRepositorio,
    private val compreensaoRepositorio: CompreensaoRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AcompanharViewState())
    val uiState: StateFlow<AcompanharViewState> = _uiState.asStateFlow()

    // Carrega o resumo da última semana: tomas, perguntas e dúvidas.
    fun fetchResumo() {
        _uiState.value = _uiState.value.copy(autorizado = preferencias.cuidadorAutorizado.value)
        viewModelScope.launch {
            val registo = withContext(Dispatchers.IO) { registoDiasRepositorio.resumo(dias = 7) }
            val compreensao = withContext(Dispatchers.IO) { compreensaoRepositorio.resumo() }
            val duvidas = withContext(Dispatchers.IO) { compreensaoRepositorio.duvidasAbertas() }
            _uiState.value = _uiState.value.copy(registo = registo, compreensao = compreensao, duvidas = duvidas)
        }
    }
}
