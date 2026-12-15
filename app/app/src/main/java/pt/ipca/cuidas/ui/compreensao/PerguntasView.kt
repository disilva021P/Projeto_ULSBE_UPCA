package pt.ipca.cuidas.ui.compreensao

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
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.models.Pergunta
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.BotaoPrincipal
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.Cartao
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.Texto
import pt.ipca.cuidas.ui.components.TipoAviso
import pt.ipca.cuidas.ui.theme.Cores

// «Ver se percebi» de um artigo (UC03): se errar explica de outra forma e, à segunda, guarda a dúvida.
@Composable
fun PerguntasView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    id: Long = 0L,
) {
    val viewModel: PerguntasViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(id) {
        viewModel.fetchPerguntas(id)
    }

    if (uiState.isLoading) return
    val perguntas = uiState.perguntas
    val atual = uiState.atual
    val certas = uiState.certas

    val falar = when (uiState.fase) {
        Fase.PERGUNTA -> atual?.let { p ->
            p.titulo + " " + p.opcoes.mapIndexed { i, o -> "Resposta ${i + 1}: ${o.texto}." }.joinToString(" ")
        }.orEmpty()
        Fase.CERTO -> "Muito bem, está certo!"
        Fase.EXPLICACAO -> "Vamos ver de outra forma. ${atual?.explicacao.orEmpty()}"
        Fase.NAO_PERCEBEU -> "Não faz mal. Guardámos este tema em Ainda não percebi, para falar com o médico, o enfermeiro ou o farmacêutico."
        Fase.FIM -> "Terminou as perguntas. Acertou em $certas de ${perguntas.size}."
    }
    val textoSeguinte = if (uiState.ultima) "Terminar" else "Pergunta seguinte"

    Ecra(
        titulo = "Ver se percebi",
        textoParaOuvir = falar,
        modifier = modifier,
        navController = navController,
    ) {
        uiState.artigo?.let { Text(it.titulo, style = MaterialTheme.typography.titleMedium, color = Cores.DestaqueEscuro) }
        val p = atual
        if (p != null && uiState.fase != Fase.FIM) {
            Text("Pergunta ${uiState.indice + 1} de ${perguntas.size}", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
        }
        when (uiState.fase) {
            Fase.PERGUNTA -> if (p != null) {
                Texto(p.titulo, estilo = MaterialTheme.typography.headlineMedium)
                if (uiState.tentativa > 1) Aviso("Tente outra vez, com calma.", tipo = TipoAviso.ATENCAO)
                p.opcoes.forEachIndexed { i, o -> BotaoSecundario("${i + 1}. ${o.texto}") { viewModel.responder(p, o.correta) } }
            }
            Fase.CERTO -> {
                IconeGrande(Icones.Certo, Cores.Sucesso)
                Text("Muito bem, está certo!", style = MaterialTheme.typography.headlineMedium, color = Cores.Sucesso)
                p?.opcoes?.firstOrNull { it.correta }?.let { Aviso("A resposta certa é: ${it.texto}", tipo = TipoAviso.SUCESSO) }
                BotaoPrincipal(textoSeguinte) { viewModel.seguinte() }
            }
            Fase.EXPLICACAO -> if (p != null) {
                IconeGrande(Icones.Informacao, Cores.Atencao)
                Text("Vamos ver de outra forma", style = MaterialTheme.typography.headlineMedium, color = Cores.Atencao)
                Cartao(contorno = Cores.Atencao, fundo = Cores.AtencaoClaro) { Texto(p.explicacao) }
                BotaoSecundario("Ouvir outra vez", icone = Icones.Ouvir) { viewModel.ouvir(p.explicacao) }
                BotaoPrincipal("Responder outra vez") { viewModel.responderOutraVez() }
            }
            Fase.NAO_PERCEBEU -> if (p != null) {
                IconeGrande(Icones.Ajuda, Cores.Atencao)
                Text("Não faz mal", style = MaterialTheme.typography.headlineMedium)
                Aviso("Guardámos este tema em «Ainda não percebi». Mostre-o ao médico, ao enfermeiro ou ao farmacêutico na próxima consulta.")
                Cartao {
                    Text("Explicação", style = MaterialTheme.typography.titleMedium)
                    Texto(p.explicacao)
                }
                BotaoPrincipal(textoSeguinte) { viewModel.seguinte() }
            }
            Fase.FIM -> {
                if (perguntas.isEmpty()) {
                    Aviso("Este artigo ainda não tem perguntas.")
                } else {
                    IconeGrande(Icones.Certo, Cores.Sucesso)
                    Text("Terminou!", style = MaterialTheme.typography.headlineMedium, color = Cores.Sucesso)
                    Text("Acertou em $certas de ${perguntas.size}.", style = MaterialTheme.typography.titleLarge)
                    BotaoPrincipal("Fazer outra vez", icone = Icones.Atualizar) { viewModel.recomecar() }
                    BotaoSecundario("Ver «Ainda não percebi»") { navController.navigate(Screen.Duvidas.route) }
                }
                BotaoSecundario("Voltar ao artigo") { navController.popBackStack() }
            }
        }
    }
}
