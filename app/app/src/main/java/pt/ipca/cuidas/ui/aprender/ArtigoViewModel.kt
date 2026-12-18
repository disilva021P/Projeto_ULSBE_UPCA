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
import pt.ipca.cuidas.data.repository.IndicadoresRepositorio
import pt.ipca.cuidas.models.Artigo
import pt.ipca.cuidas.models.Pergunta
import pt.ipca.cuidas.models.TipoEvento

data class ArtigoViewState(
    val artigo: Artigo? = null,
    val perguntas: List<Pergunta> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class ArtigoViewModel @Inject constructor(
    private val conteudoRepositorio: ConteudoRepositorio,
    private val indicadoresRepositorio: IndicadoresRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArtigoViewState())
    val uiState: StateFlow<ArtigoViewState> = _uiState.asStateFlow()

    private var carregado: Long? = null

    // Carrega o artigo e as suas perguntas.
    fun fetchArtigo(id: Long) {
        if (carregado == id) return
        carregado = id
        viewModelScope.launch {
            val artigo = withContext(Dispatchers.IO) { conteudoRepositorio.artigo(id) }
            val perguntas = withContext(Dispatchers.IO) { conteudoRepositorio.perguntasDoArtigo(id) }
            _uiState.value = ArtigoViewState(artigo = artigo, perguntas = perguntas, isLoading = false)
            if (artigo != null) {
                withContext(Dispatchers.IO) { indicadoresRepositorio.registar(TipoEvento.MODULO_VISTO, artigo.id, artigo.modulo) }
            }
        }
    }
}
