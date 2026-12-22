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
import pt.ipca.cuidas.models.backoffice.ConteudoDetalhe
import pt.ipca.cuidas.models.backoffice.Listas
import pt.ipca.cuidas.models.backoffice.Profissional
import pt.ipca.cuidas.ui.backoffice.components.Carga
import pt.ipca.cuidas.ui.backoffice.components.carregarPedido
import pt.ipca.cuidas.ui.backoffice.components.tentarAcao

data class ConteudoBackofficeViewState(
    val profissional: Profissional? = null,
    val listas: Listas? = null,
    val conteudo: Carga<ConteudoDetalhe> = Carga.ACarregar,
    val error: String? = null,
    val mensagem: String? = null,
    val verPublicada: Boolean = false,
)

@HiltViewModel
class ConteudoBackofficeViewModel @Inject constructor(
    private val sessaoBackoffice: SessaoBackoffice,
) : ViewModel() {

    private val sessao = sessaoBackoffice

    private val _uiState = MutableStateFlow(ConteudoBackofficeViewState(profissional = sessao.profissional.value))
    val uiState: StateFlow<ConteudoBackofficeViewState> = _uiState.asStateFlow()

    private var id = 0L

    // Lê o profissional com sessão iniciada.
    fun fetchSessao() {
        _uiState.value = _uiState.value.copy(profissional = sessao.profissional.value, listas = sessao.listas)
    }

    // Carrega o conteúdo e as suas versões.
    fun fetchConteudo(id: Long) {
        this.id = id
        _uiState.value = _uiState.value.copy(conteudo = Carga.ACarregar)
        viewModelScope.launch {
            val conteudo = carregarPedido { sessao.api.conteudo(id) }
            _uiState.value = _uiState.value.copy(conteudo = conteudo)
        }
    }

    // Cada ação mostra o erro ou a mensagem e volta a carregar o conteúdo.
    private fun acao(mensagem: String? = null, bloco: suspend () -> Unit) {
        _uiState.value = _uiState.value.copy(error = null, mensagem = null)
        viewModelScope.launch {
            val erro = tentarAcao(bloco)
            _uiState.value = _uiState.value.copy(error = erro, mensagem = if (erro == null) mensagem else null)
            if (erro == null) fetchConteudo(id)
        }
    }

    // Cria (ou reabre) a versão em edição e devolve o seu id para abrir o formulário.
    fun editar(onSuccess: (versaoId: Long) -> Unit) {
        _uiState.value = _uiState.value.copy(error = null, mensagem = null)
        viewModelScope.launch {
            var versaoId = 0L
            val erro = tentarAcao { versaoId = sessao.api.editar(id).id }
            _uiState.value = _uiState.value.copy(error = erro)
            if (erro == null) onSuccess(versaoId)
        }
    }

    // Ações sobre o conteúdo; no fim voltam a carregá-lo.
    fun submeter(versaoId: Long) = acao("Versão enviada para aprovação.") { sessao.api.submeter(versaoId) }

    fun repor(versaoId: Long, numero: Int) = acao("Versão $numero reposta e publicada.") { sessao.api.repor(versaoId) }

    fun retirar() = acao { sessao.api.retirar(id) }

    fun reativar() = acao { sessao.api.reativar(id) }

    // Mostra ou esconde a versão publicada inteira (quando há outra em curso, só aparece se pedir).
    fun alternarPublicada() {
        _uiState.value = _uiState.value.copy(verPublicada = !_uiState.value.verPublicada)
    }
}
