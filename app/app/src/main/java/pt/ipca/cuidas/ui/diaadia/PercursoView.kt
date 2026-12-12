package pt.ipca.cuidas.ui.diaadia

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipca.cuidas.models.Pergunta
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.AvisoNaoSubstitui
import pt.ipca.cuidas.ui.components.BotaoPrincipal
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Texto
import pt.ipca.cuidas.ui.theme.Cores

// Percurso de perguntas de sim ou não que acaba sempre num destino, nunca num diagnóstico.
@Composable
fun PercursoView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    id: Long = 0L,
) {
    val viewModel: PercursoViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(id) {
        viewModel.fetchPercurso(id)
    }

    val percurso = uiState.percurso
    val atual = uiState.atual
    if (uiState.isLoading) return
    if (percurso == null || atual == null) {
        Ecra(titulo = "Perguntas do dia a dia", textoParaOuvir = "Este percurso já não existe.", modifier = modifier, navController = navController) {
            Aviso("Este percurso já não existe.")
        }
        return
    }

    val fim = uiState.destino
    val falar = if (fim == null) "${atual.pergunta} Responda sim ou não." else falarDestino(fim, uiState.instrucao)

    Ecra(titulo = percurso.titulo, textoParaOuvir = falar, modifier = modifier, navController = navController) {
        if (fim == null) {
            Text("Pergunta ${uiState.passo + 1}", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
            Texto(atual.pergunta, estilo = MaterialTheme.typography.headlineMedium)
            BotaoPrincipal("Sim") { viewModel.escolher(atual.acaoSim, atual.instrucaoSim) }
            BotaoPrincipal("Não") { viewModel.escolher(atual.acaoNao, atual.instrucaoNao) }
            if (uiState.passo > 0) BotaoSecundario("Voltar à pergunta anterior") { viewModel.voltarPergunta() }
        } else {
            DestinoPercurso(fim, uiState.instrucao, uiState.contactos)
            BotaoSecundario("Começar de novo") { viewModel.recomecar() }
        }
        AvisoNaoSubstitui()
    }
}
