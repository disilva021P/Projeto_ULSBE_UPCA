package pt.ipca.cuidas.ui.definicoes

import android.app.Application
import androidx.core.app.NotificationManagerCompat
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
import pt.ipca.cuidas.data.local.Preferencias
import pt.ipca.cuidas.data.repository.DadosUtilizadorRepositorio
import pt.ipca.cuidas.lembretes.AgendadorLembretes

data class DefinicoesViewState(
    val escala: Float = 1f,
    val leituraAutomatica: Boolean = false,
    val notificacoesPermitidas: Boolean = true,
)

@HiltViewModel
class DefinicoesViewModel @Inject constructor(
    private val preferencias: Preferencias,
    private val app: Application,
    private val agendadorLembretes: AgendadorLembretes,
    private val dadosUtilizador: DadosUtilizadorRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DefinicoesViewState())
    val uiState: StateFlow<DefinicoesViewState> = _uiState.asStateFlow()

    // Lê as escolhas guardadas e o estado das notificações.
    fun fetchDefinicoes() {
        verificarNotificacoes()
        _uiState.value = _uiState.value.copy(
            escala = preferencias.escala.value,
            leituraAutomatica = preferencias.leituraAutomatica.value,
        )
    }

    // O utilizador pode desligar as notificações a qualquer momento nas definições do Android.
    fun verificarNotificacoes() {
        _uiState.value = _uiState.value.copy(
            notificacoesPermitidas = NotificationManagerCompat.from(app).areNotificationsEnabled(),
        )
    }

    // Guardam as escolhas nas preferências e mostram-nas logo no ecrã.
    fun definirEscala(escala: Float) {
        preferencias.definirEscala(escala)
        _uiState.value = _uiState.value.copy(escala = escala)
    }

    fun definirLeituraAutomatica(ligada: Boolean) {
        preferencias.definirLeituraAutomatica(ligada)
        _uiState.value = _uiState.value.copy(leituraAutomatica = ligada)
    }

    // RF03: apaga a medicação, as fotografias, as tomas e os contactos pessoais.
    fun apagarTudo(onSuccess: () -> Unit) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                agendadorLembretes.cancelarTodos()
                dadosUtilizador.apagarTudo()
                preferencias.apagarTudo()
            }
            onSuccess()
        }
    }
}
