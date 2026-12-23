package pt.ipca.cuidas.ui.backoffice

import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.ui.backoffice.components.ExigirSessao
import pt.ipca.cuidas.ui.backoffice.components.MostrarCarga
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.Cartao
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.theme.Cores

// Versões que aguardam aprovação, pela ordem em que foram submetidas.
@Composable
fun AprovacoesBackofficeView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: AprovacoesBackofficeViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchSessao()
    }

    ExigirSessao(uiState.profissional, "Aprovações", navController) {
        // Volta a carregar sempre que se regressa de uma revisão.
        LaunchedEffect(Unit) {
            viewModel.fetchPendentes()
        }
        Ecra(
            titulo = "Aprovações",
            textoParaOuvir = "Versões a aguardar aprovação.",
            modifier = modifier,
            navController = navController,
        ) {
            MostrarCarga(uiState.pendentes, aoRepetir = { viewModel.fetchPendentes() }) { lista ->
                if (lista.isEmpty()) Aviso("Não há versões a aguardar aprovação.")
                lista.forEach { p ->
                    Cartao(
                        modifier = Modifier.clickable(role = Role.Button) { navController.navigate(Screen.BoRevisao.criar(p.versaoId)) },
                        contorno = Cores.Destaque,
                        fundo = Cores.Campo,
                    ) {
                        Text(p.titulo ?: "(sem título)", style = MaterialTheme.typography.titleMedium)
                        Text("${p.tipoNome} · versão ${p.numero}", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
                        Text(
                            listOfNotNull(p.autor?.let { "Por $it" }, p.submetidaEm?.take(10)?.let { "submetida em $it" }).joinToString(", "),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}
