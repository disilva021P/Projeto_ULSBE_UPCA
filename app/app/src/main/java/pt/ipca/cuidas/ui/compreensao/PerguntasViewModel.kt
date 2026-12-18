package pt.ipca.cuidas.ui.compreensao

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
import pt.ipca.cuidas.data.repository.CompreensaoRepositorio
import pt.ipca.cuidas.data.repository.ConteudoRepositorio
import pt.ipca.cuidas.data.repository.IndicadoresRepositorio
import pt.ipca.cuidas.models.Artigo
import pt.ipca.cuidas.models.Pergunta
import pt.ipca.cuidas.models.Resultado
import pt.ipca.cuidas.models.TipoEvento
import pt.ipca.cuidas.utils.Voz

// RF09: número de tentativas antes de "ainda não percebi", a confirmar com a ULSBE.
private const val TENTATIVAS = 2

enum class Fase { PERGUNTA, CERTO, EXPLICACAO, NAO_PERCEBEU, FIM }

data class PerguntasViewState(
    val perguntas: List<Pergunta> = emptyList(),
    val artigo: Artigo? = null,
    val indice: Int = 0,
    val tentativa: Int = 1,
    val fase: Fase = Fase.PERGUNTA,
    val certas: Int = 0,
    val isLoading: Boolean = true,
) {
    val atual: Pergunta? get() = perguntas.getOrNull(indice)
    val ultima: Boolean get() = indice + 1 >= perguntas.size
}

@HiltViewModel
class PerguntasViewModel @Inject constructor(
    private val conteudoRepositorio: ConteudoRepositorio,
    private val voz: Voz,
    private val compreensaoRepositorio: CompreensaoRepositorio,
    private val indicadoresRepositorio: IndicadoresRepositorio,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerguntasViewState())
    val uiState: StateFlow<PerguntasViewState> = _uiState.asStateFlow()

    private var carregado: Long? = null

    // Carrega as perguntas do artigo.
    fun fetchPerguntas(artigoId: Long) {
        if (carregado == artigoId) return
        carregado = artigoId
        viewModelScope.launch {
            val perguntas = withContext(Dispatchers.IO) { conteudoRepositorio.perguntasDoArtigo(artigoId) }
            val artigo = withContext(Dispatchers.IO) { conteudoRepositorio.artigo(artigoId) }
            _uiState.value = PerguntasViewState(
                perguntas = perguntas,
                artigo = artigo,
                fase = if (perguntas.isEmpty()) Fase.FIM else Fase.PERGUNTA,
                isLoading = false,
            )
        }
    }

    // Avalia a resposta: certa avança; errada mostra a explicação; à última tentativa fica como dúvida.
    fun responder(p: Pergunta, certa: Boolean) {
        val e = _uiState.value
        _uiState.value = when {
            certa -> {
                registar(p, if (e.tentativa == 1) Resultado.CERTA else Resultado.CERTA_DEPOIS_EXPLICACAO)
                e.copy(certas = e.certas + 1, fase = Fase.CERTO)
            }
            e.tentativa < TENTATIVAS -> e.copy(fase = Fase.EXPLICACAO)
            else -> {
                registar(p, Resultado.NAO_PERCEBEU)
                e.copy(fase = Fase.NAO_PERCEBEU)
            }
        }
    }

    // Depois da explicação, volta à mesma pergunta.
    fun responderOutraVez() {
        val e = _uiState.value
        _uiState.value = e.copy(tentativa = e.tentativa + 1, fase = Fase.PERGUNTA)
    }

    // Passa à pergunta seguinte ou ao fim.
    fun seguinte() {
        val e = _uiState.value
        _uiState.value = if (e.ultima) {
            e.copy(fase = Fase.FIM)
        } else {
            e.copy(indice = e.indice + 1, tentativa = 1, fase = Fase.PERGUNTA)
        }
    }

    // Recomeça as perguntas do início.
    fun recomecar() {
        _uiState.value = _uiState.value.copy(indice = 0, tentativa = 1, certas = 0, fase = Fase.PERGUNTA)
    }

    fun ouvir(texto: String) {
        voz.falar(texto)
    }

    // Guarda o resultado da pergunta e, se não percebeu, cria uma dúvida.
    private fun registar(p: Pergunta, resultado: Resultado) {
        viewModelScope.launch(Dispatchers.IO) {
            compreensaoRepositorio.registarResultado(p.id, resultado)
            indicadoresRepositorio.registar(TipoEvento.RESPOSTA, p.id, resultado.name)
            if (resultado == Resultado.NAO_PERCEBEU) compreensaoRepositorio.marcarNaoPercebi(p.id, p.moduloNome, p.titulo)
        }
    }
}
