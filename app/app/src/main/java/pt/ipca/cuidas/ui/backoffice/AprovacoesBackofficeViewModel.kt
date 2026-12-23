package pt.ipca.cuidas.ui.backoffice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pt.ipca.cuidas.data.repository.SessaoBackoffice
import pt.ipca.cuidas.models.backoffice.Pendente
import pt.ipca.cuidas.models.backoffice.Profissional
import pt.ipca.cuidas.ui.backoffice.components.Carga
import pt.ipca.cuidas.ui.backoffice.components.carregarPedido

data class AprovacoesBackofficeViewState(
    val profissional: Profissional? = null,
    val pendentes: Carga<List<Pendente>> = Carga.ACarregar,
)

@HiltViewModel
class AprovacoesBackofficeViewModel @Inject constructor(
    private val sessaoBackoffice: SessaoBackoffice,
) : ViewModel() {

    private val sessao = sessaoBackoffice

    private val _uiState = MutableStateFlow(AprovacoesBackofficeViewState(profissional = sessao.profissional.value))
    val uiState: StateFlow<AprovacoesBackofficeViewState> = _uiState.asStateFlow()

    // Lê o profissional com sessão iniciada.
    fun fetchSessao() {
        _uiState.value = _uiState.value.copy(profissional = sessao.profissional.value)
    }

    // Carrega as versões pendentes.
    fun fetchPendentes() {
        _uiState.value = _uiState.value.copy(pendentes = Carga.ACarregar)
        viewModelScope.launch {
            val pendentes = carregarPedido { sessao.api.pendentes() }
            _uiState.value = _uiState.value.copy(pendentes = pendentes)
        }
    }
}
