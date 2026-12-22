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
import pt.ipca.cuidas.models.backoffice.Profissional
import pt.ipca.cuidas.models.backoffice.ResumoBackoffice
import pt.ipca.cuidas.ui.backoffice.components.Carga
import pt.ipca.cuidas.ui.backoffice.components.carregarPedido

data class PainelBackofficeViewState(
    val profissional: Profissional? = null,
    val resumo: Carga<ResumoBackoffice> = Carga.ACarregar,
)

@HiltViewModel
class PainelBackofficeViewModel @Inject constructor(
    private val sessaoBackoffice: SessaoBackoffice,
) : ViewModel() {

    private val sessao = sessaoBackoffice

    private val _uiState = MutableStateFlow(PainelBackofficeViewState(profissional = sessao.profissional.value))
    val uiState: StateFlow<PainelBackofficeViewState> = _uiState.asStateFlow()

    // Lê o profissional com sessão iniciada.
    fun fetchSessao() {
        _uiState.value = _uiState.value.copy(profissional = sessao.profissional.value)
    }

    // Carrega o resumo do painel (publicados, pendentes, rascunhos).
    fun fetchResumo() {
        _uiState.value = _uiState.value.copy(resumo = Carga.ACarregar)
        viewModelScope.launch {
            val resumo = carregarPedido { sessao.api.resumo() }
            _uiState.value = _uiState.value.copy(resumo = resumo)
        }
    }

    // Termina a sessão do profissional.
    fun terminarSessao(onSuccess: () -> Unit) {
        sessao.terminar()
        onSuccess()
    }
}
