package pt.ipca.cuidas.ui.backoffice

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.BotaoPrincipal
import pt.ipca.cuidas.ui.components.CampoTexto
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.LinhaInterruptor
import pt.ipca.cuidas.ui.components.TipoAviso
import pt.ipca.cuidas.ui.theme.Cores

// Início de sessão dos profissionais da ULSBE, com as contas guardadas no telemóvel ou em modo debug.
@Composable
fun EntrarBackofficeView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: EntrarBackofficeViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    Ecra(
        titulo = "Backoffice",
        textoParaOuvir = "Área dos profissionais. Escreva o email e a palavra passe.",
        modifier = modifier,
        navController = navController,
    ) {
        LinhaInterruptor("Modo debug: entrar sem palavra passe, com todas as permissões", uiState.debug) { viewModel.mudarDebug(it) }
        if (uiState.debug) {
            Aviso("Só para testes. Entra como «Modo debug», " +
                "que pode editar e aprovar.", tipo = TipoAviso.ATENCAO)
        } else {
            Text("Área dos profissionais da ULSBE", style = MaterialTheme.typography.titleLarge)
            Text(
                "Contas de demonstração: editor@cuidas.pt, aprovador@cuidas.pt e admin@cuidas.pt, todas com a palavra passe cuidas123. " +
                    "A sessão termina quando fecha a aplicação.",
                style = MaterialTheme.typography.bodyMedium,
                color = Cores.TextoSuave,
            )
            CampoTexto(uiState.email, { viewModel.editarEmail(it) }, "Email", teclado = KeyboardType.Email)
            CampoTexto(uiState.palavraPasse, { viewModel.editarPalavraPasse(it) }, "Palavra passe", teclado = KeyboardType.Password, oculto = true)
        }
        uiState.error?.let { Aviso(it, perigo = true) }
        BotaoPrincipal(if (uiState.isLoading) "A entrar..." else "Entrar", icone = Icones.Cadeado, ativo = uiState.podeEntrar) {
            viewModel.entrar {
                navController.navigate(Screen.BoPainel.route) {
                    popUpTo(Screen.BoEntrar.route) { inclusive = true }
                }
            }
        }
    }
}
