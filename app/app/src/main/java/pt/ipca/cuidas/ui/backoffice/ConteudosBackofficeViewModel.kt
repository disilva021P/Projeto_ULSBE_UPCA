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
import pt.ipca.cuidas.models.backoffice.LinhaConteudo
import pt.ipca.cuidas.models.backoffice.OpcaoLista
import pt.ipca.cuidas.models.backoffice.Profissional
import pt.ipca.cuidas.ui.backoffice.components.Carga
import pt.ipca.cuidas.ui.backoffice.components.carregarPedido

const val TODOS_OS_TIPOS = "TODOS"

data class ConteudosBackofficeViewState(
    val profissional: Profissional? = null,
    val tipo: String = TODOS_OS_TIPOS,
    val tipos: List<OpcaoLista> = emptyList(),
    val conteudos: Carga<List<LinhaConteudo>> = Carga.ACarregar,
)

@HiltViewModel
class ConteudosBackofficeViewModel @Inject constructor(
    private val sessaoBackoffice: SessaoBackoffice,
) : ViewModel() {

    private val sessao = sessaoBackoffice

    private val _uiState = MutableStateFlow(ConteudosBackofficeViewState(profissional = sessao.profissional.value))
    val uiState: StateFlow<ConteudosBackofficeViewState> = _uiState.asStateFlow()

    // Lê o profissional com sessão iniciada.
    fun fetchSessao() {
        _uiState.value = _uiState.value.copy(
            profissional = sessao.profissional.value,
            tipos = listOf(OpcaoLista(TODOS_OS_TIPOS, "Todos")) + sessao.listas?.tipos.orEmpty(),
        )
    }

    // Carrega os conteúdos do tipo escolhido.
    fun fetchConteudos() {
        val tipo = _uiState.value.tipo
        _uiState.value = _uiState.value.copy(conteudos = Carga.ACarregar)
        viewModelScope.launch {
            val lista = carregarPedido { sessao.api.conteudos(tipo.takeIf { it != TODOS_OS_TIPOS }) }
            _uiState.value = _uiState.value.copy(conteudos = lista)
        }
    }

    // Muda o filtro de tipo e volta a carregar.
    fun escolherTipo(tipo: String) {
        _uiState.value = _uiState.value.copy(tipo = tipo)
        fetchConteudos()
    }
}
