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
import pt.ipca.cuidas.models.backoffice.Listas
import pt.ipca.cuidas.models.backoffice.Profissional
import pt.ipca.cuidas.ui.backoffice.components.Carga
import pt.ipca.cuidas.ui.backoffice.components.FormularioVersao
import pt.ipca.cuidas.ui.backoffice.components.carregarPedido
import pt.ipca.cuidas.ui.backoffice.components.tentarAcao

// O formulário guarda o próprio estado editável (FormularioVersao) e a lista de artigos para as perguntas.
data class DadosFormularioVersao(val formulario: FormularioVersao, val artigos: List<LinhaConteudo>)

data class VersaoFormBackofficeViewState(
    val profissional: Profissional? = null,
    val listas: Listas? = null,
    val dados: Carga<DadosFormularioVersao> = Carga.ACarregar,
    val error: String? = null,
    val isSaving: Boolean = false,
)

@HiltViewModel
class VersaoFormBackofficeViewModel @Inject constructor(
    private val sessaoBackoffice: SessaoBackoffice,
) : ViewModel() {

    private val sessao = sessaoBackoffice

    private val _uiState = MutableStateFlow(VersaoFormBackofficeViewState(profissional = sessao.profissional.value))
    val uiState: StateFlow<VersaoFormBackofficeViewState> = _uiState.asStateFlow()

    // Depois de criada, a versão passa a ser atualizada, mesmo que a submissão falhe por faltar algum campo.
    private var idAtual = 0L
    private var iniciado = false

    // Lê o profissional com sessão iniciada.
    fun fetchSessao() {
        _uiState.value = _uiState.value.copy(profissional = sessao.profissional.value, listas = sessao.listas)
    }

    // Prepara o formulário: versão existente ou nova do tipo escolhido.
    fun fetchVersao(versaoId: Long, tipoNovo: String?, repetir: Boolean = false) {
        if (iniciado && !repetir) return
        iniciado = true
        idAtual = versaoId
        _uiState.value = _uiState.value.copy(dados = Carga.ACarregar)
        viewModelScope.launch {
            val dados = carregarPedido {
                val f = if (versaoId == 0L) FormularioVersao(tipoNovo ?: "ARTIGO").also { it.completar() }
                else sessao.api.versao(versaoId).let { v -> FormularioVersao(v.tipo).also { it.preencher(v) } }
                // As perguntas pertencem a um artigo, por isso o formulário precisa da lista de artigos.
                val artigos = if (f.tipo == "PERGUNTA") sessao.api.conteudos("ARTIGO") else emptyList()
                DadosFormularioVersao(f, artigos)
            }
            _uiState.value = _uiState.value.copy(dados = dados)
        }
    }

    // Guarda a versão como rascunho e, se pedido, envia-a para aprovação.
    fun guardar(submeter: Boolean, f: FormularioVersao, onSuccess: (conteudoId: Long) -> Unit) {
        if (_uiState.value.isSaving) return
        _uiState.value = _uiState.value.copy(isSaving = true, error = null)
        viewModelScope.launch {
            var conteudoId = 0L
            val erro = tentarAcao {
                val v = if (idAtual == 0L) sessao.api.criar(f.json()) else sessao.api.guardar(idAtual, f.json())
                idAtual = v.id
                if (submeter) sessao.api.submeter(v.id)
                conteudoId = v.conteudoId
            }
            _uiState.value = _uiState.value.copy(isSaving = false, error = erro)
            if (erro == null) onSuccess(conteudoId)
        }
    }
}
