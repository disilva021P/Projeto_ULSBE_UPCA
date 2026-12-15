package pt.ipca.cuidas.ui.medicamentos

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
import pt.ipca.cuidas.data.repository.IndicadoresRepositorio
import pt.ipca.cuidas.data.repository.MedicamentoRepositorio
import pt.ipca.cuidas.data.repository.TomaRepositorio
import pt.ipca.cuidas.models.Medicamento
import pt.ipca.cuidas.models.TipoEvento
import pt.ipca.cuidas.models.TomaDoDia

data class MedicamentosViewState(
    // null enquanto as tomas de hoje ainda não foram lidas.
    val tomas: List<TomaDoDia>? = null,
    val semHorario: List<Medicamento> = emptyList(),
) {
    val lista: List<TomaDoDia> get() = tomas.orEmpty()
    val feitas: List<TomaDoDia> get() = lista.filter { it.confirmada }
    val porTomar: List<TomaDoDia> get() = lista.filterNot { it.confirmada }
}

@HiltViewModel
class MedicamentosViewModel @Inject constructor(
    private val tomaRepositorio: TomaRepositorio,
    private val medicamentoRepositorio: MedicamentoRepositorio,
    private val indicadoresRepositorio: IndicadoresRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicamentosViewState())
    val uiState: StateFlow<MedicamentosViewState> = _uiState.asStateFlow()

    // Carrega as tomas de hoje.
    fun fetchTomas() {
        viewModelScope.launch {
            val tomas = withContext(Dispatchers.IO) { tomaRepositorio.tomasDoDia() }
            val semHorario = withContext(Dispatchers.IO) { medicamentoRepositorio.ativos().filter { it.horarios.isEmpty() } }
            _uiState.value = MedicamentosViewState(tomas = tomas, semHorario = semHorario)
        }
    }

    // Confirma ou desfaz uma toma e atualiza a lista.
    fun mudarToma(toma: TomaDoDia, confirmar: Boolean) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                if (!confirmar) {
                    tomaRepositorio.desfazer(toma.horario.id)
                } else if (tomaRepositorio.confirmar(toma.horario.id)) {
                    indicadoresRepositorio.registar(TipoEvento.TOMA_CONFIRMADA)
                }
            }
            fetchTomas()
        }
    }
}
