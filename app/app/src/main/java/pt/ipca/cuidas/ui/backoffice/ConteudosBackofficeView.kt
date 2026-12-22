package pt.ipca.cuidas.ui.backoffice

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.ui.backoffice.components.CartaoConteudoBackoffice
import pt.ipca.cuidas.ui.backoffice.components.EscolhaOpcao
import pt.ipca.cuidas.ui.backoffice.components.ExigirSessao
import pt.ipca.cuidas.ui.backoffice.components.MostrarCarga
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.BotaoPrincipal
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones

// Lista dos conteúdos do backoffice, com filtro por tipo e acesso à criação de um conteúdo novo.
@Composable
fun ConteudosBackofficeView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: ConteudosBackofficeViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchSessao()
    }

    ExigirSessao(uiState.profissional, "Conteúdos", navController) { p ->
        LaunchedEffect(Unit) {
            viewModel.fetchConteudos()
        }
        Ecra(
            titulo = "Conteúdos",
            textoParaOuvir = "Conteúdos do backoffice.",
            modifier = modifier,
            navController = navController,
        ) {
            if (p.podeEditar) BotaoPrincipal("Novo conteúdo", icone = Icones.Adicionar) { navController.navigate(Screen.BoNovo.route) }
            EscolhaOpcao("Mostrar", uiState.tipos, uiState.tipo) { viewModel.escolherTipo(it) }
            MostrarCarga(uiState.conteudos, aoRepetir = { viewModel.fetchConteudos() }) { conteudos ->
                if (conteudos.isEmpty()) Aviso("Não há conteúdos deste tipo.")
                conteudos.forEach { c ->
                    CartaoConteudoBackoffice(c) { navController.navigate(Screen.BoConteudo.criar(c.id)) }
                }
            }
        }
    }
}
