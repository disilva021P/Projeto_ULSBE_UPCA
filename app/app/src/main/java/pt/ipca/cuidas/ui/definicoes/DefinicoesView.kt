package pt.ipca.cuidas.ui.definicoes

import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.ui.components.CartaoSecao
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.EscolhaEscala
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.LinhaInterruptor
import pt.ipca.cuidas.ui.components.LinhaMenu
import pt.ipca.cuidas.ui.theme.Cores

// Definições: letra, leitura automática, cuidador, conteúdos, satisfação, privacidade e acesso ao backoffice.
@Composable
fun DefinicoesView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val context = LocalContext.current
    val viewModel: DefinicoesViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchDefinicoes()
    }

    Ecra(
        titulo = "Definições",
        textoParaOuvir = "Definições. Pode mudar o tamanho da letra, a leitura em voz alta e a ajuda do cuidador.",
        modifier = modifier,
        navController = navController,
    ) {
        CartaoSecao("Letra e leitura") {
            Text("Tamanho da letra", style = MaterialTheme.typography.titleMedium)
            EscolhaEscala(uiState.escala) { viewModel.definirEscala(it) }
            HorizontalDivider(thickness = 1.dp, color = Cores.Linha)
            LinhaInterruptor("Ler cada ecrã em voz alta ao abrir", uiState.leituraAutomatica) {
                viewModel.definirLeituraAutomatica(it)
            }
        }

        CartaoSecao("Ajuda do cuidador") {
            LinhaInterruptor("Autorizo o meu cuidador a ver as minhas tomas e respostas neste telemóvel", uiState.cuidadorAutorizado) {
                viewModel.definirCuidadorAutorizado(it)
            }
        }

        SecaoNotificacoes(uiState.notificacoesPermitidas) { viewModel.verificarNotificacoes() }

        if (!uiState.satisfacaoEnviada) {
            SecaoSatisfacao { nota ->
                viewModel.enviarSatisfacao(nota)
                Toast.makeText(context, "Obrigado pela sua opinião!", Toast.LENGTH_SHORT).show()
            }
        }

        CartaoSecao("Privacidade") {
            Text(
                "Não tem conta e a aplicação não recolhe dados pessoais nem de saúde. A medicação, as fotografias, " +
                    "os contactos e as respostas ficam só neste telemóvel.",
                style = MaterialTheme.typography.bodyLarge,
            )
            ApagarDados {
                viewModel.apagarTudo {
                    Toast.makeText(context, "Os seus dados foram apagados.", Toast.LENGTH_LONG).show()
                    navController.navigate(Screen.BoasVindas.route) { popUpTo(0) { inclusive = true } }
                }
            }
        }

        // Área profissional: uma linha discreta no fim, porque a maioria das pessoas não a usa.
        Spacer(Modifier.height(8.dp))
        LinhaMenu("Área profissional", "Só para editores e aprovadores da ULSBE", Icones.Cadeado, cor = Cores.TextoSuave) {
            navController.navigate(if (uiState.sessaoBackoffice) Screen.BoPainel.route else Screen.BoEntrar.route)
        }
    }
}
