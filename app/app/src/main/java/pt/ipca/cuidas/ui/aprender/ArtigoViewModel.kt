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

data class ArtigoViewState(
    val artigo: Artigo? = null,
    val isLoading: Boolean = true,
)

@HiltViewModel
class ArtigoViewModel @Inject constructor(
    private val conteudoRepositorio: ConteudoRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArtigoViewState())
    val uiState: StateFlow<ArtigoViewState> = _uiState.asStateFlow()

    private var carregado: Long? = null

    // Carrega o artigo.
    fun fetchArtigo(id: Long) {
        if (carregado == id) return
        carregado = id
        viewModelScope.launch {
            val artigo = withContext(Dispatchers.IO) { conteudoRepositorio.artigo(id) }
            _uiState.value = ArtigoViewState(artigo = artigo, isLoading = false)
        }
    }
}
