package pt.ipca.cuidas.ui.contactos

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
import pt.ipca.cuidas.data.ResultWrapper
import pt.ipca.cuidas.data.repository.ContactoRepositorio
import pt.ipca.cuidas.models.Contacto

// O estado da lista vem dentro do ResultWrapper: a carregar, com os contactos ou com erro.
data class ContactosViewState(
    val contactos: ResultWrapper<List<Contacto>> = ResultWrapper.Loading,
)

@HiltViewModel
class ContactosViewModel @Inject constructor(
    private val contactoRepositorio: ContactoRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactosViewState())
    val uiState: StateFlow<ContactosViewState> = _uiState.asStateFlow()

    // Carrega os contactos do Room (fora da thread principal).
    fun fetchContactos() {
        _uiState.value = ContactosViewState(ResultWrapper.Loading)
        viewModelScope.launch {
            val resultado = try {
                ResultWrapper.Success(withContext(Dispatchers.IO) { contactoRepositorio.listar() })
            } catch (e: Exception) {
                ResultWrapper.Error(e.message ?: "Não foi possível ler os contactos.")
            }
            _uiState.value = ContactosViewState(resultado)
        }
    }
}
