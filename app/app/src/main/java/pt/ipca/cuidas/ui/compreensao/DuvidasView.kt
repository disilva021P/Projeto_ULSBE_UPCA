package pt.ipca.cuidas.ui.compreensao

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
import pt.ipca.cuidas.toLocalDate
import pt.ipca.cuidas.toShortDate
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.BotaoPrincipal
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.Cartao
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.Texto
import pt.ipca.cuidas.ui.components.TipoAviso
import pt.ipca.cuidas.ui.theme.Cores

// Temas "ainda não percebi", para mostrar na consulta (RF09).
@Composable
fun DuvidasView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: DuvidasViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchDuvidas()
    }

    val duvidas = uiState.duvidas
    val falar = if (duvidas.isEmpty()) "Não tem temas por esclarecer." else
        "Tem ${duvidas.size} temas por esclarecer. Mostre esta lista ao médico, ao enfermeiro ou ao farmacêutico. " +
            duvidas.joinToString(". ") { it.pergunta }

    Ecra(
        titulo = "Ainda não percebi",
        textoParaOuvir = falar,
        modifier = modifier,
        navController = navController,
    ) {
        if (duvidas.isEmpty()) {
            Aviso("Não tem temas por esclarecer.", tipo = TipoAviso.SUCESSO)
        } else {
            Aviso("Mostre esta lista ao médico, ao enfermeiro ou ao farmacêutico. Estas dúvidas são muito comuns.")
        }
        duvidas.forEach { d ->
            Cartao {
                Text(d.tema, style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
                Texto(d.pergunta, estilo = MaterialTheme.typography.titleLarge)
                Text("Desde ${d.criadaEm.toLocalDate().toShortDate()}", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
                BotaoPrincipal("Já percebi", icone = Icones.Confirmar) { viewModel.marcarResolvida(d) }
                // A pergunta leva ao artigo onde está a explicação, para rever antes da consulta.
                uiState.artigoDe[d.id]?.let { artigoId ->
                    BotaoSecundario("Rever o artigo", icone = Icones.Livro, altura = 52.dp) {
                        navController.navigate(Screen.ArtigoDetalhe.route.replace("{id}", artigoId.toString()))
                    }
                }
            }
        }
    }
}
