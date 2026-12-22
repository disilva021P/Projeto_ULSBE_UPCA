package pt.ipca.cuidas.ui.backoffice

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pt.ipca.cuidas.data.repository.SessaoBackoffice
import pt.ipca.cuidas.models.backoffice.OpcaoLista
import pt.ipca.cuidas.models.backoffice.Profissional

data class NovoConteudoViewState(
    val profissional: Profissional? = null,
    val tipos: List<OpcaoLista> = emptyList(),
    val tipo: String? = null,
)

@HiltViewModel
class NovoConteudoViewModel @Inject constructor(
    private val sessaoBackoffice: SessaoBackoffice,
) : ViewModel() {

    private val sessao = sessaoBackoffice

    private val _uiState = MutableStateFlow(NovoConteudoViewState(profissional = sessao.profissional.value))
    val uiState: StateFlow<NovoConteudoViewState> = _uiState.asStateFlow()

    // Lê o profissional com sessão iniciada.
    fun fetchSessao() {
        _uiState.value = _uiState.value.copy(profissional = sessao.profissional.value, tipos = sessao.listas?.tipos.orEmpty())
    }

    // Guarda o tipo escolhido na lista; só se avança depois de escolher.
    fun escolherTipo(tipo: String) {
        _uiState.value = _uiState.value.copy(tipo = tipo)
    }
}
