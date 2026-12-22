package pt.ipca.cuidas.ui.sinaisalerta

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
import pt.ipca.cuidas.models.Acao
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.AvisoNaoSubstitui
import pt.ipca.cuidas.ui.components.Ecra

// Sinais de alerta (RF17): informação geral, igual para todos, com a chamada em cada cartão.
@Composable
fun SinaisAlertaView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: SinaisAlertaViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchSinais()
    }

    val falar = "Sinais de alerta. " + uiState.sinais.joinToString(". ") {
        "${it.titulo}: ${it.texto}. " + if (it.destino == Acao.LIGAR_112) "Ligue 112" else "Ligue para o SNS 24"
    }

    Ecra(titulo = "Sinais de alerta", textoParaOuvir = falar, modifier = modifier, navController = navController) {
        Text("Se tiver algum destes sinais, peça ajuda.", style = MaterialTheme.typography.titleLarge)
        if (uiState.sinais.isEmpty()) Aviso("Ainda não há sinais de alerta. Os conteúdos são publicados pela ULSBE na área profissional.")
        uiState.sinais.forEach { CartaoSinal(it, uiState.contactos) }
        AvisoNaoSubstitui()
    }
}
