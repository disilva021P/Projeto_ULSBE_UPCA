package pt.ipca.cuidas.ui.sinaisalerta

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
import pt.ipca.cuidas.models.CHAVE_EMERGENCIA
import pt.ipca.cuidas.models.CHAVE_SNS24
import pt.ipca.cuidas.models.ContactosServico
import pt.ipca.cuidas.models.Sinal

data class SinaisAlertaViewState(
    val sinais: List<Sinal> = emptyList(),
    val contactos: ContactosServico = ContactosServico(),
)

@HiltViewModel
class SinaisAlertaViewModel @Inject constructor(
    private val conteudoRepositorio: ConteudoRepositorio,
    private val contactoRepositorio: ContactoRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SinaisAlertaViewState())
    val uiState: StateFlow<SinaisAlertaViewState> = _uiState.asStateFlow()

    // Carrega os sinais de alerta e os números do SNS 24 e do 112.
    fun fetchSinais() {
        viewModelScope.launch {
            val sinais = withContext(Dispatchers.IO) { conteudoRepositorio.sinais() }
            _uiState.value = _uiState.value.copy(sinais = sinais)
        }
        viewModelScope.launch {
            val contactos = withContext(Dispatchers.IO) {
                ContactosServico(contactoRepositorio.porChave(CHAVE_SNS24), contactoRepositorio.porChave(CHAVE_EMERGENCIA))
            }
            _uiState.value = _uiState.value.copy(contactos = contactos)
        }
    }
}
