package pt.ipca.cuidas.ui.dicionario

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
import pt.ipca.cuidas.models.Termo
import pt.ipca.cuidas.utils.Voz

data class DicionarioViewState(
    val termos: List<Termo> = emptyList(),
    val procura: String = "",
) {
    val filtrados: List<Termo> get() = termos.filter { procura.isBlank() || it.titulo.contains(procura.trim(), ignoreCase = true) }
}

@HiltViewModel
class DicionarioViewModel @Inject constructor(
    private val conteudoRepositorio: ConteudoRepositorio,
    private val voz: Voz,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DicionarioViewState())
    val uiState: StateFlow<DicionarioViewState> = _uiState.asStateFlow()

    // Carrega os termos do dicionário por ordem alfabética.
    fun fetchTermos() {
        viewModelScope.launch {
            val termos = withContext(Dispatchers.IO) { conteudoRepositorio.termos().sortedBy { it.titulo.lowercase() } }
            _uiState.value = _uiState.value.copy(termos = termos)
        }
    }

    // Filtra os termos pelo texto escrito.
    fun editarProcura(texto: String) {
        _uiState.value = _uiState.value.copy(procura = texto)
    }

    // Lê o termo e a explicação em voz alta.
    fun ouvir(termo: Termo) {
        voz.falar("${termo.titulo}. ${termo.texto}")
    }
}
