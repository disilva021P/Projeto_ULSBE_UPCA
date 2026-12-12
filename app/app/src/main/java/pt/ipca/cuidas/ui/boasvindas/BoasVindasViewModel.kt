package pt.ipca.cuidas.ui.boasvindas

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pt.ipca.cuidas.data.local.Preferencias
import pt.ipca.cuidas.utils.Voz

data class BoasVindasViewState(
    val leitura: Boolean? = null,
    val escala: Float = 1f,
)

@HiltViewModel
class BoasVindasViewModel @Inject constructor(
    private val preferencias: Preferencias,
    private val voz: Voz,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BoasVindasViewState())
    val uiState: StateFlow<BoasVindasViewState> = _uiState.asStateFlow()

    // Lê as escolhas já guardadas (tamanho da letra).
    fun fetchPreferencias() {
        _uiState.value = _uiState.value.copy(escala = preferencias.escala.value)
    }

    // Guarda a escolha da leitura em voz alta e confirma-a em voz.
    fun escolherLeitura(ligada: Boolean) {
        _uiState.value = _uiState.value.copy(leitura = ligada)
        preferencias.definirLeituraAutomatica(ligada)
        if (ligada) voz.falar("A leitura em voz alta está ligada.") else voz.parar()
    }

    // Guarda o tamanho da letra (aplica-se logo à app toda).
    fun escolherEscala(escala: Float) {
        preferencias.definirEscala(escala)
        _uiState.value = _uiState.value.copy(escala = escala)
    }

    // Marca as boas-vindas como vistas, para não voltarem a aparecer.
    fun concluir() {
        preferencias.boasVindasConcluidas = true
    }
}
