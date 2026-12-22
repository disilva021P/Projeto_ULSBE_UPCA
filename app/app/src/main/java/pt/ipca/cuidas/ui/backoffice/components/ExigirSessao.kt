package pt.ipca.cuidas.ui.backoffice.components

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.models.backoffice.Profissional
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.BotaoPrincipal
import pt.ipca.cuidas.ui.components.Ecra

// Ecrãs da área profissional só abrem com sessão iniciada; sem ela, pede para entrar.
@Composable
fun ExigirSessao(
    profissional: Profissional?,
    titulo: String,
    navController: NavController,
    conteudo: @Composable (Profissional) -> Unit,
) {
    if (profissional != null) {
        conteudo(profissional)
        return
    }
    Ecra(titulo = titulo, textoParaOuvir = "A sessão terminou. Entre outra vez no backoffice.", navController = navController) {
        Aviso("A sessão terminou. Entre outra vez no backoffice.")
        BotaoPrincipal("Entrar") { navController.navigate(Screen.BoEntrar.route) { launchSingleTop = true } }
    }
}
