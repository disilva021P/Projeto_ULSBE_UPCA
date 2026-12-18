package pt.ipca.cuidas.ui.compreensao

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
import pt.ipca.cuidas.data.repository.CompreensaoRepositorio
import pt.ipca.cuidas.data.repository.ConteudoRepositorio
import pt.ipca.cuidas.models.Duvida

data class DuvidasViewState(
    val duvidas: List<Duvida> = emptyList(),
    // Artigo de cada dúvida (pela pergunta), para a poder rever antes da consulta.
    val artigoDe: Map<Long, Long> = emptyMap(),
)

@HiltViewModel
class DuvidasViewModel @Inject constructor(
    private val compreensaoRepositorio: CompreensaoRepositorio,
    private val conteudoRepositorio: ConteudoRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DuvidasViewState())
    val uiState: StateFlow<DuvidasViewState> = _uiState.asStateFlow()

    // Carrega os temas marcados como "ainda não percebi".
    fun fetchDuvidas() {
        viewModelScope.launch {
            val duvidas = withContext(Dispatchers.IO) { compreensaoRepositorio.duvidasAbertas() }
            val artigoDe = withContext(Dispatchers.IO) {
                duvidas.mapNotNull { d -> conteudoRepositorio.pergunta(d.perguntaId)?.artigoId?.let { d.id to it } }.toMap()
            }
            _uiState.value = DuvidasViewState(duvidas = duvidas, artigoDe = artigoDe)
        }
    }

    // Marca uma dúvida como resolvida e atualiza a lista.
    fun marcarResolvida(duvida: Duvida) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { compreensaoRepositorio.marcarResolvida(duvida.id) }
            fetchDuvidas()
        }
    }
}
