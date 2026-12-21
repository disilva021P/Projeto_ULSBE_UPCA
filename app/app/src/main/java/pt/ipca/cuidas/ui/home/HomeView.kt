package pt.ipca.cuidas.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.TituloSecao
import pt.ipca.cuidas.ui.historico.TrackerSemana

// Ecrã inicial: registo dos últimos sete dias, próxima toma e as secções em blocos quadrados iguais.
@Composable
fun HomeView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: HomeViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchResumo()
    }

    val blocos = blocosHome(uiState.cuidadorAutorizado)

    val falar = buildString {
        append("Olá. ")
        uiState.semana.lastOrNull()?.takeIf { it.previstas > 0 }?.let { append("Hoje fez ${it.confirmadas} de ${it.previstas} tomas. ") }
        uiState.proximaToma?.let { append("A próxima toma é ${it.medicamento.nome}, às ${it.horario.texto()}. ") }
        append("Escolha: ")
        append(blocos.joinToString(", ") { it.texto })
        append(".")
    }

    Ecra(
        titulo = "CUIDAS",
        textoParaOuvir = falar,
        modifier = modifier,
        navController = navController,
        isBaseScreen = true,
    ) {
        if (uiState.semana.isNotEmpty()) {
            TrackerSemana(uiState.semana) { navController.navigate(Screen.Historico.route) }
        }
        uiState.proximaToma?.let { toma ->
            CartaoProximaToma(toma) { viewModel.confirmarToma(toma) }
        }
        BotaoSecundario("Mostrar todos os medicamentos", icone = Icones.Lista) {
            navController.navigate(Screen.TodosMedicamentos.route)
        }
        TituloSecao("O que quer fazer?")
        GrelhaBlocos(blocos, mapOf(Screen.Duvidas.route to uiState.duvidasAbertas)) { bloco ->
            navController.navigate(bloco.rota) { launchSingleTop = true }
        }
    }
}
