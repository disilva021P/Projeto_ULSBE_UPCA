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
import pt.ipca.cuidas.ui.backoffice.components.EscolhaOpcao
import pt.ipca.cuidas.ui.backoffice.components.ExigirSessao
import pt.ipca.cuidas.ui.components.BotaoPrincipal
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.TituloSecao
import pt.ipca.cuidas.ui.theme.Cores

// Primeiro passo de um conteúdo novo: escolher o tipo, que não muda depois.
@Composable
fun NovoConteudoView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: NovoConteudoViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchSessao()
    }

    ExigirSessao(uiState.profissional, "Novo conteúdo", navController) {
        Ecra(
            titulo = "Novo conteúdo",
            textoParaOuvir = "Escolha o tipo de conteúdo.",
            modifier = modifier,
            navController = navController,
        ) {
            TituloSecao("Que tipo de conteúdo quer criar?")
            EscolhaOpcao("Tipo de conteúdo", uiState.tipos, uiState.tipo) { viewModel.escolherTipo(it) }
            Text("O tipo não muda depois de criado.", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
            BotaoPrincipal("Continuar", icone = Icones.Seguinte, ativo = uiState.tipo != null) {
                uiState.tipo?.let { navController.navigate(Screen.BoVersao.criar(0, it)) }
            }
        }
    }
}
