package pt.ipca.cuidas.ui.backoffice

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.ui.backoffice.components.ExigirSessao
import pt.ipca.cuidas.ui.backoffice.components.MostrarCarga
import pt.ipca.cuidas.ui.backoffice.components.VistaVersao
import pt.ipca.cuidas.ui.backoffice.components.descricaoEstado
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.BotaoPerigo
import pt.ipca.cuidas.ui.components.BotaoPrincipal
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.Cartao
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.TituloSecao
import pt.ipca.cuidas.ui.theme.Cores

// Detalhe de um conteúdo: versão publicada, versão em curso, histórico e as ações de cada perfil.
@Composable
fun ConteudoBackofficeView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    id: Long = 0L,
) {
    val viewModel: ConteudoBackofficeViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchSessao()
    }

    ExigirSessao(uiState.profissional, "Conteúdo", navController) { p ->
        LaunchedEffect(id) {
            viewModel.fetchConteudo(id)
        }
        Ecra(
            titulo = "Conteúdo",
            textoParaOuvir = "Detalhe do conteúdo.",
            modifier = modifier,
            navController = navController,
        ) {
            uiState.error?.let { Aviso(it, perigo = true) }
            uiState.mensagem?.let { Aviso(it) }
            MostrarCarga(uiState.conteudo, aoRepetir = { viewModel.fetchConteudo(id) }) { d ->
                Text(d.resumo.titulo, style = MaterialTheme.typography.headlineMedium)
                Text(descricaoEstado(d.resumo), style = MaterialTheme.typography.bodyLarge, color = Cores.TextoSuave)

                val emCurso = d.emCurso
                if (emCurso != null) {
                    TituloSecao("Versão em curso")
                    VistaVersao(emCurso.estadoNome, emCurso, uiState.listas)
                    if (emCurso.estado == "RASCUNHO" && emCurso.emFalta.isNotEmpty()) {
                        Aviso("Antes de submeter: " + emCurso.emFalta.joinToString(" "), perigo = true)
                    }
                }
                if (p.podeEditar) {
                    if (emCurso == null || emCurso.estado != "PENDENTE") {
                        BotaoPrincipal(if (emCurso == null) "Criar nova versão" else "Editar", icone = Icones.Editar) {
                            viewModel.editar { versaoId -> navController.navigate(Screen.BoVersao.criar(versaoId)) }
                        }
                    }
                    if (emCurso?.estado == "RASCUNHO") {
                        BotaoSecundario("Submeter para aprovação", icone = Icones.Confirmar) { viewModel.submeter(emCurso.id) }
                    }
                }
                if (p.podeAprovar && emCurso?.estado == "PENDENTE") {
                    BotaoPrincipal("Rever esta versão", icone = Icones.Certo) {
                        navController.navigate(Screen.BoRevisao.criar(emCurso.id))
                    }
                }

                // Só a versão em curso aparece inteira; a publicada abre-se se for pedida.
                d.publicada?.let { publicada ->
                    if (emCurso == null) {
                        TituloSecao("Versão publicada")
                        VistaVersao("Publicada", publicada, uiState.listas)
                    }
                }

                if (d.historico.isNotEmpty()) {
                    TituloSecao("Versões anteriores")
                    Cartao {
                        d.historico.forEachIndexed { i, v ->
                            if (i > 0) HorizontalDivider(thickness = 1.dp, color = Cores.Linha)
                            Text("Versão ${v.numero} · ${v.estadoNome}", style = MaterialTheme.typography.titleMedium)
                            if (p.podeAprovar && v.estado == "SUBSTITUIDA") {
                                BotaoSecundario("Repor esta versão", altura = 48.dp) { viewModel.repor(v.id, v.numero) }
                            }
                        }
                    }
                }
                if (emCurso != null) {
                    d.publicada?.let { publicada ->
                        BotaoSecundario(
                            if (uiState.verPublicada) "Esconder a versão publicada" else "Ver a versão publicada",
                            icone = Icones.Livro,
                            altura = 52.dp,
                        ) { viewModel.alternarPublicada() }
                        if (uiState.verPublicada) VistaVersao("Publicada", publicada, uiState.listas)
                    }
                }

                if (p.podeAprovar) {
                    Spacer(Modifier.height(16.dp))
                    if (d.resumo.ativo) {
                        BotaoPerigo("Retirar da aplicação", icone = Icones.Apagar) { viewModel.retirar() }
                    } else {
                        BotaoSecundario("Voltar a mostrar na aplicação") { viewModel.reativar() }
                    }
                }
            }
        }
    }
}
