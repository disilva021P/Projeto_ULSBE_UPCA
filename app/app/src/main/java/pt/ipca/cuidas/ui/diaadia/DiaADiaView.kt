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
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.AvisoNaoSubstitui
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones

// Lista de situações comuns do dia a dia (UC06, RF12).
@Composable
fun DiaADiaView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: DiaADiaViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchPercursos()
    }

    val falar = "Perguntas do dia a dia. O que se passa? " + uiState.percursos.joinToString(". ") { it.titulo }

    Ecra(titulo = "Perguntas do dia a dia", textoParaOuvir = falar, modifier = modifier, navController = navController) {
        Text("O que se passa?", style = MaterialTheme.typography.headlineMedium)
        if (uiState.percursos.isEmpty()) Aviso("Ainda não há perguntas. Os conteúdos são publicados pela ULSBE na área profissional.")
        uiState.percursos.forEach { p ->
            BotaoSecundario(p.titulo, icone = Icones.Conversa) {
                navController.navigate(Screen.PercursoDetalhe.route.replace("{id}", p.id.toString()))
            }
        }
        AvisoNaoSubstitui()
    }
}
