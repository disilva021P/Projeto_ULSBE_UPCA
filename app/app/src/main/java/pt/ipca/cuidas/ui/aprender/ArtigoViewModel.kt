package pt.ipca.cuidas.ui.aprender

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pt.ipca.cuidas.Contentor
import pt.ipca.cuidas.models.Artigo

data class ArtigoViewState(
    val artigo: Artigo? = null,
    val isLoading: Boolean = true,
)

class ArtigoViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ArtigoViewState())
    val uiState: StateFlow<ArtigoViewState> = _uiState.asStateFlow()

    private var carregado: Long? = null

    // Carrega o artigo.
    fun fetchArtigo(id: Long) {
        if (carregado == id) return
        carregado = id
        viewModelScope.launch {
            val artigo = withContext(Dispatchers.IO) { Contentor.conteudos.artigo(id) }
            _uiState.value = ArtigoViewState(artigo = artigo, isLoading = false)
        }
    }
}
 
