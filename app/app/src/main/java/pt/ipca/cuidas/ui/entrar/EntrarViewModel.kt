package pt.ipca.cuidas.ui.entrar

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pt.ipca.cuidas.data.local.Preferencias
import pt.ipca.cuidas.data.remote.AutenticacaoRepositorio
import pt.ipca.cuidas.data.remote.Rede

data class EntrarViewState(
    val isLoading: Boolean = false,
    val error: String? = null,
    // true quando já entrou: a View segue para as boas vindas ou para o início.
    val concluido: Boolean = false,
    val temInternet: Boolean = true,
)

@HiltViewModel
class EntrarViewModel @Inject constructor(
    private val autenticacao: AutenticacaoRepositorio,
    private val preferencias: Preferencias,
    private val rede: Rede,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EntrarViewState())
    val uiState: StateFlow<EntrarViewState> = _uiState.asStateFlow()

    // Acompanha a rede, para mostrar logo que é precisa internet nesta primeira vez.
    fun fetchRede() {
        viewModelScope.launch {
            rede.ligado.collect { _uiState.value = _uiState.value.copy(temInternet = it) }
        }
    }

    // Entra (ou regista-se) com a conta Google.
    fun entrar(context: Context) {
        if (!rede.ligado.value) {
            _uiState.value = _uiState.value.copy(error = "Sem internet. Na primeira vez é preciso internet para entrar.")
            return
        }
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                autenticacao.entrarComGoogle(context)
                _uiState.value = _uiState.value.copy(isLoading = false, concluido = true)
            } catch (e: Throwable) {
                // Throwable e não só Exception: um erro que escapasse deixava o botão preso em "A entrar...".
                Log.e("CuidasLogin", "Falhou ao entrar", e)
                if (e is kotlinx.coroutines.CancellationException) throw e
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Não foi possível entrar. Verifique a internet e tente outra vez. (${e.message})",
                )
            }
        }
    }

    // Para onde ir depois de entrar: true = início, false = boas vindas (primeira vez).
    fun destinoSeguinte(): Boolean = preferencias.boasVindasConcluidas
}
