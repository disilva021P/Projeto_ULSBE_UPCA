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
import pt.ipca.cuidas.data.repository.ContactoRepositorio
import pt.ipca.cuidas.data.repository.ConteudoRepositorio
import pt.ipca.cuidas.data.repository.IndicadoresRepositorio
import pt.ipca.cuidas.models.Acao
import pt.ipca.cuidas.models.CHAVE_EMERGENCIA
import pt.ipca.cuidas.models.CHAVE_SNS24
import pt.ipca.cuidas.models.ContactosServico
import pt.ipca.cuidas.models.Passo
import pt.ipca.cuidas.models.Percurso
import pt.ipca.cuidas.models.TipoEvento

data class PercursoViewState(
    val percurso: Percurso? = null,
    val passo: Int = 0,
    val destino: Acao? = null,
    val instrucao: String? = null,
    val contactos: ContactosServico = ContactosServico(),
    val isLoading: Boolean = true,
) {
    val atual: Passo? get() = percurso?.passos?.getOrNull(passo)
}

@HiltViewModel
class PercursoViewModel @Inject constructor(
    private val conteudoRepositorio: ConteudoRepositorio,
    private val contactoRepositorio: ContactoRepositorio,
    private val indicadoresRepositorio: IndicadoresRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PercursoViewState())
    val uiState: StateFlow<PercursoViewState> = _uiState.asStateFlow()

    // Carrega o percurso de perguntas.
    fun fetchPercurso(id: Long) {
        if (_uiState.value.percurso?.id == id) return
        viewModelScope.launch {
            val percurso = withContext(Dispatchers.IO) { conteudoRepositorio.percurso(id) }
            val contactos = withContext(Dispatchers.IO) {
                ContactosServico(contactoRepositorio.porChave(CHAVE_SNS24), contactoRepositorio.porChave(CHAVE_EMERGENCIA))
            }
            _uiState.value = _uiState.value.copy(percurso = percurso, contactos = contactos, isLoading = false)
        }
    }

    // Responde ao passo: avança para o seguinte ou mostra o destino final.
    fun escolher(acao: Acao, texto: String?) {
        val e = _uiState.value
        val percurso = e.percurso ?: return
        if (acao == Acao.SEGUINTE && e.passo + 1 < percurso.passos.size) {
            _uiState.value = e.copy(passo = e.passo + 1)
            return
        }
        // Um percurso mal configurado sem pergunta seguinte termina no SNS 24, que é o mais seguro.
        val fim = if (acao == Acao.SEGUINTE) Acao.LIGAR_SNS24 else acao
        _uiState.value = e.copy(destino = fim, instrucao = texto)
        viewModelScope.launch(Dispatchers.IO) { indicadoresRepositorio.registar(TipoEvento.PERCURSO_CONCLUIDO, percurso.id, fim.name) }
    }

    // Sai do destino e volta à última pergunta.
    fun voltarPergunta() {
        val e = _uiState.value
        if (e.passo > 0) _uiState.value = e.copy(passo = e.passo - 1)
    }

    // Recomeça o percurso do primeiro passo.
    fun recomecar() {
        _uiState.value = _uiState.value.copy(passo = 0, destino = null, instrucao = null)
    }
}
