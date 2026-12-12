package pt.ipca.cuidas.ui.aprender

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
import pt.ipca.cuidas.data.repository.ConteudoRepositorio
import pt.ipca.cuidas.models.Artigo

data class AprenderViewState(
    val porTema: Map<String, List<Artigo>> = emptyMap(),
    val selecionado: Int = 0,
) {
    val temas: List<String> get() = porTema.keys.toList()
    val indice: Int get() = selecionado.coerceIn(0, (temas.size - 1).coerceAtLeast(0))
    val artigos: List<Artigo> get() = temas.getOrNull(indice)?.let { porTema[it] }.orEmpty()
}

@HiltViewModel
class AprenderViewModel @Inject constructor(
    private val conteudoRepositorio: ConteudoRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AprenderViewState())
    val uiState: StateFlow<AprenderViewState> = _uiState.asStateFlow()

    // Carrega os artigos agrupados por tema.
    fun fetchArtigos() {
        viewModelScope.launch {
            val porTema = withContext(Dispatchers.IO) { conteudoRepositorio.artigos().groupBy { it.moduloNome } }
            _uiState.value = _uiState.value.copy(porTema = porTema)
        }
    }

    // Mostra os artigos do tema escolhido.
    fun escolherTema(indice: Int) {
        _uiState.value = _uiState.value.copy(selecionado = indice)
    }
}
