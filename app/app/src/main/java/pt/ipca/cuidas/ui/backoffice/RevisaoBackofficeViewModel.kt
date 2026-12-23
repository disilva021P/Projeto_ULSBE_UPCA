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
import pt.ipca.cuidas.models.backoffice.Listas
import pt.ipca.cuidas.models.backoffice.Profissional
import pt.ipca.cuidas.models.backoffice.Revisao
import pt.ipca.cuidas.ui.backoffice.components.Carga
import pt.ipca.cuidas.ui.backoffice.components.carregarPedido
import pt.ipca.cuidas.ui.backoffice.components.tentarAcao

data class RevisaoBackofficeViewState(
    val profissional: Profissional? = null,
    val listas: Listas? = null,
    val revisao: Carga<Revisao> = Carga.ACarregar,
    val error: String? = null,
    val comentario: String = "",
)

@HiltViewModel
class RevisaoBackofficeViewModel @Inject constructor(
    private val sessaoBackoffice: SessaoBackoffice,
) : ViewModel() {

    private val sessao = sessaoBackoffice

    private val _uiState = MutableStateFlow(RevisaoBackofficeViewState(profissional = sessao.profissional.value))
    val uiState: StateFlow<RevisaoBackofficeViewState> = _uiState.asStateFlow()

    private var versaoId = 0L

    // Lê o profissional com sessão iniciada.
    fun fetchSessao() {
        _uiState.value = _uiState.value.copy(profissional = sessao.profissional.value, listas = sessao.listas)
    }

    // Carrega a versão nova e a publicada para comparar.
    fun fetchRevisao(versaoId: Long) {
        this.versaoId = versaoId
        _uiState.value = _uiState.value.copy(revisao = Carga.ACarregar)
        viewModelScope.launch {
            val revisao = carregarPedido { sessao.api.revisao(versaoId) }
            _uiState.value = _uiState.value.copy(revisao = revisao)
        }
    }

    fun editarComentario(comentario: String) {
        _uiState.value = _uiState.value.copy(comentario = comentario)
    }

    // Aprova a versão e publica-a.
    fun aprovar(onSuccess: () -> Unit) = decidir(onSuccess) { sessao.api.aprovar(versaoId) }

    // Rejeita a versão; o comentário é obrigatório.
    fun rejeitar(onSuccess: () -> Unit) {
        val comentario = _uiState.value.comentario
        decidir(onSuccess) { sessao.api.rejeitar(versaoId, comentario) }
    }

    // Envia a decisão ao backoffice e mostra o erro se falhar.
    private fun decidir(onSuccess: () -> Unit, bloco: suspend () -> Unit) {
        _uiState.value = _uiState.value.copy(error = null)
        viewModelScope.launch {
            val erro = tentarAcao(bloco)
            _uiState.value = _uiState.value.copy(error = erro)
            if (erro == null) onSuccess()
        }
    }
}
