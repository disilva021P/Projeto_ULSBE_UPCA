package pt.ipca.cuidas.ui.entrar

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.BotaoPrincipal
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.TipoAviso

// Primeiro ecrã (ecrãs 44 e 45): entrar ou registar-se com a conta Google. Só aqui é obrigatório ter internet.
@Composable
fun EntrarView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val context = LocalContext.current
    val viewModel: EntrarViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchRede()
    }

    // Quando entra, segue para as boas vindas (primeira vez) ou para o início, e tira este ecrã da pilha.
    LaunchedEffect(uiState.concluido) {
        if (uiState.concluido) {
            val destino = if (viewModel.destinoSeguinte()) Screen.Home.route else Screen.BoasVindas.route
            navController.navigate(destino) { popUpTo(Screen.Entrar.route) { inclusive = true } }
        }
    }

    Ecra(
        titulo = "CUIDAS",
        textoParaOuvir = "Bem-vindo à CUIDAS. Entre com a sua conta Google. Se for a primeira vez, fica registado.",
        modifier = modifier,
        navController = navController,
        isBaseScreen = true,
    ) {
        Text("Bem-vindo à CUIDAS", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Entre com a sua conta Google. Se for a primeira vez, fica registado. " +
                "A sua medicação e as suas respostas ficam guardadas neste telemóvel.",
            style = MaterialTheme.typography.bodyLarge,
        )
        Aviso("Só agora é precisa internet, para entrar. Depois a aplicação funciona sem internet.")
        if (!uiState.temInternet) Aviso("Sem internet neste momento. Ligue os dados móveis ou o Wi-Fi.", tipo = TipoAviso.ATENCAO)
        uiState.error?.let { Aviso(it, perigo = true) }
        BotaoPrincipal(
            texto = if (uiState.isLoading) "A entrar..." else "Entrar ou registar com Google",
            icone = Icones.Pessoa,
            ativo = !uiState.isLoading,
        ) {
            viewModel.entrar(context)
        }
    }
}
