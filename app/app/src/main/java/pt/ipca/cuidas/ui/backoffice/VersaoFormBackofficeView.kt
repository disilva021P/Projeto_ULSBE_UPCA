package pt.ipca.cuidas.ui.backoffice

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
import pt.ipca.cuidas.models.Artigo
import pt.ipca.cuidas.models.Pergunta
import pt.ipca.cuidas.models.backoffice.OpcaoLista
import pt.ipca.cuidas.ui.backoffice.components.CampoDataRevisao
import pt.ipca.cuidas.ui.backoffice.components.CamposLigacoes
import pt.ipca.cuidas.ui.backoffice.components.CamposOpcoes
import pt.ipca.cuidas.ui.backoffice.components.CamposPassos
import pt.ipca.cuidas.ui.backoffice.components.EscolhaOpcao
import pt.ipca.cuidas.ui.backoffice.components.ExigirSessao
import pt.ipca.cuidas.ui.backoffice.components.MostrarCarga
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.BotaoPrincipal
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.CampoTexto
import pt.ipca.cuidas.ui.components.CartaoSecao
import pt.ipca.cuidas.ui.components.Divisoria
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.Texto
import pt.ipca.cuidas.ui.theme.Cores

// Edição de uma versão no telemóvel, com os mesmos campos e regras do formulário web.
@Composable
fun VersaoFormBackofficeView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    id: Long = 0L,
    tipoNovo: String? = null,
) {
    val viewModel: VersaoFormBackofficeViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchSessao()
    }
    val listas = uiState.listas

    ExigirSessao(uiState.profissional, "Editar conteúdo", navController) {
        LaunchedEffect(id) {
            viewModel.fetchVersao(id, tipoNovo)
        }
        Ecra(
            titulo = if (id == 0L) "Novo conteúdo" else "Editar conteúdo",
            textoParaOuvir = "Edição de conteúdo.",
            modifier = modifier,
            navController = navController,
        ) {
            MostrarCarga(uiState.dados, aoRepetir = { viewModel.fetchVersao(id, tipoNovo, repetir = true) }) { (f, artigos) ->
                val tipoNome = listas?.tipos?.firstOrNull { it.valor == f.tipo }?.nome ?: f.tipo
                Text(tipoNome, style = MaterialTheme.typography.titleLarge, color = Cores.DestaqueEscuro)
                CartaoSecao("Texto") {
                    CampoTexto(f.titulo, { f.titulo = it }, if (f.tipo == "PERGUNTA") "Pergunta" else "Título")
                    when (f.tipo) {
                        "ARTIGO" -> CampoTexto(f.texto, { f.texto = it }, "Texto", linhas = 6)
                        "TERMO" -> CampoTexto(f.texto, { f.texto = it }, "Explicação simples", linhas = 4)
                        "PERCURSO" -> CampoTexto(f.texto, { f.texto = it }, "Para que serve este percurso", linhas = 2)
                        "SINAL" -> CampoTexto(f.texto, { f.texto = it }, "Descrição do sinal", linhas = 3)
                    }
                }
                if (f.tipo == "PERGUNTA") {
                    CartaoSecao("Artigo a que pertence", explicacao = "A pergunta aparece em «Ver se percebi» deste artigo.") {
                        EscolhaOpcao("Artigo", artigos.map { OpcaoLista(it.id.toString(), it.titulo) }, f.artigoId?.toString()) {
                            f.artigoId = it.toLong()
                        }
                    }
                }
                if (f.tipo == "ARTIGO" || f.tipo == "PERGUNTA") {
                    CartaoSecao("Módulo") {
                        EscolhaOpcao("Módulo", listas?.modulos.orEmpty(), f.modulo) { f.modulo = it }
                    }
                }
                when (f.tipo) {
                    "ARTIGO" -> CamposLigacoes(f)
                    "PERGUNTA" -> CamposOpcoes(f)
                    "PERCURSO" -> CamposPassos(f, listas?.acoes.orEmpty())
                    "SINAL" -> CartaoSecao("O que fazer") {
                        EscolhaOpcao("Ação", listas?.acoes.orEmpty().filter { it.valor == "LIGAR_SNS24" || it.valor == "LIGAR_112" }, f.destino) {
                            f.destino = it
                        }
                    }
                }
                CartaoSecao("Origem") {
                    CampoTexto(f.fonte, { f.fonte = it }, "Fonte oficial (ex.: DGS, SNS 24)")
                    CampoDataRevisao(f.dataRevisao) { f.dataRevisao = it }
                }

                Divisoria()
                uiState.error?.let { Aviso(it, perigo = true) }
                // Depois de guardar abre o detalhe do conteúdo, sem deixar o formulário para trás.
                val aoGuardar: (Long) -> Unit = { conteudoId ->
                    navController.navigate(Screen.BoConteudo.criar(conteudoId)) {
                        popUpTo(Screen.BoConteudos.route)
                    }
                }
                BotaoPrincipal(if (uiState.isSaving) "A guardar..." else "Guardar e enviar para aprovação", icone = Icones.Confirmar,
                    ativo = !uiState.isSaving) { viewModel.guardar(true, f, aoGuardar) }
                BotaoSecundario("Guardar rascunho") { viewModel.guardar(false, f, aoGuardar) }
                Text("O conteúdo só aparece na aplicação depois de aprovado por outro profissional.",
                    style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
            }
        }
    }
}
