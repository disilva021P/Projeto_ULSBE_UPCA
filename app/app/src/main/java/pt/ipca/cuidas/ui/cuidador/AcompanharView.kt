package pt.ipca.cuidas.ui.cuidador

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.Cartao
import pt.ipca.cuidas.ui.components.CartaoLinhas
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.LinhaCartao
import pt.ipca.cuidas.ui.components.TituloSecao
import pt.ipca.cuidas.ui.historico.TrackerSemana
import pt.ipca.cuidas.ui.theme.Cores

// Acompanhar (UC09, RF19): o cuidador, com autorização do utente, vê tomas e respostas neste telemóvel.
@Composable
fun AcompanharView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: AcompanharViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchResumo()
    }

    val registo = uiState.registo
    val compreensao = uiState.compreensao
    val falar = "Acompanhar. ${registo.completos} de ${registo.total} dias completos esta semana. " +
        "Há ${uiState.duvidas.size} temas por esclarecer."

    Ecra(titulo = "Acompanhar", textoParaOuvir = falar, modifier = modifier, navController = navController) {
        if (!uiState.autorizado) {
            Aviso("O utente ainda não autorizou. Pode autorizar nas Definições.")
            BotaoSecundario("Abrir as Definições") { navController.navigate(Screen.Definicoes.route) }
            return@Ecra
        }
        // A semana em círculos, como no ecrã inicial; tocar abre o histórico.
        TrackerSemana(registo.dias) { navController.navigate(Screen.Historico.route) }

        TituloSecao("Perguntas de compreensão")
        CartaoLinhas(
            listOf(
                LinhaCartao("Certas à primeira", "${compreensao.certas}"),
                LinhaCartao("Certas depois da explicação", "${compreensao.certasDepois}"),
                LinhaCartao("Ainda não percebeu", "${compreensao.naoPercebeu}"),
            ),
        )
        if (uiState.duvidas.isNotEmpty()) {
            TituloSecao("Temas por esclarecer na consulta")
            Cartao {
                uiState.duvidas.forEach { d ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icones.Ajuda, contentDescription = null, tint = Cores.DestaqueEscuro, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(d.pergunta, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
        BotaoSecundario("Ver a medicação", icone = Icones.Medicamento) { navController.navigate(Screen.Medicamentos.route) }
    }
}

