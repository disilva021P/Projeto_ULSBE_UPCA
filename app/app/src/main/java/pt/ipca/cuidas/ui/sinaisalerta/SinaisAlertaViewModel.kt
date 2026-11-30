package pt.ipca.cuidas.ui.sinaisalerta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pt.ipca.cuidas.Contentor
import pt.ipca.cuidas.models.Contacto
import pt.ipca.cuidas.models.ContactosServico
import pt.ipca.cuidas.models.Sinal

data class SinaisAlertaViewState(
    val sinais: List<Sinal> = emptyList(),
    val contactos: ContactosServico = ContactosServico(),
)

class SinaisAlertaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SinaisAlertaViewState())
    val uiState: StateFlow<SinaisAlertaViewState> = _uiState.asStateFlow()

    // Carrega os sinais de alerta e os números do SNS 24 e do 112.
    fun fetchSinais() {
        viewModelScope.launch {
            val sinais = withContext(Dispatchers.IO) { Contentor.conteudos.sinais() }
            _uiState.value = _uiState.value.copy(sinais = sinais)
        }
        viewModelScope.launch {
            val contactos = withContext(Dispatchers.IO) {
                ContactosServico(Contentor.contactos.porChave(Contacto.SNS24), Contentor.contactos.porChave(Contacto.EMERGENCIA))
            }
            _uiState.value = _uiState.value.copy(contactos = contactos)
        }
    }
}
 
