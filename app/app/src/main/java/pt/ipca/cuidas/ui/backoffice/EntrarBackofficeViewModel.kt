package pt.ipca.cuidas.ui.backoffice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pt.ipca.cuidas.data.repository.SessaoBackoffice
import pt.ipca.cuidas.ui.backoffice.components.tentarAcao

data class EntrarBackofficeViewState(
    val debug: Boolean = false,
    val email: String = "",
    val palavraPasse: String = "",
    val error: String? = null,
    val isLoading: Boolean = false,
) {
    val podeEntrar: Boolean get() = !isLoading && (debug || (email.isNotBlank() && palavraPasse.isNotEmpty()))
}

@HiltViewModel
class EntrarBackofficeViewModel @Inject constructor(
    private val sessaoBackoffice: SessaoBackoffice,
) : ViewModel() {

    private val sessao = sessaoBackoffice

    private val _uiState = MutableStateFlow(EntrarBackofficeViewState())
    val uiState: StateFlow<EntrarBackofficeViewState> = _uiState.asStateFlow()

    // Atualizam o estado à medida que a pessoa preenche o formulário.
    fun mudarDebug(debug: Boolean) {
        _uiState.value = _uiState.value.copy(debug = debug, error = null)
    }

    fun editarEmail(email: String) {
        _uiState.value = _uiState.value.copy(email = email)
    }

    fun editarPalavraPasse(palavraPasse: String) {
        _uiState.value = _uiState.value.copy(palavraPasse = palavraPasse)
    }

    // Valida as credenciais no backoffice e inicia a sessão.
    fun entrar(onSuccess: () -> Unit) {
        val e = _uiState.value
        _uiState.value = e.copy(isLoading = true, error = null)
        viewModelScope.launch {
            val erro = tentarAcao { if (e.debug) sessao.entrarEmDebug() else sessao.entrar(e.email, e.palavraPasse) }
            // A palavra passe não fica guardada, nem em memória, depois de entrar.
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                error = erro,
                palavraPasse = if (erro == null) "" else _uiState.value.palavraPasse,
            )
            if (erro == null) onSuccess()
        }
    }
}
