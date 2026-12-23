package pt.ipca.cuidas.ui.backoffice

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipca.cuidas.ui.backoffice.components.ExigirSessao
import pt.ipca.cuidas.ui.backoffice.components.MostrarCarga
import pt.ipca.cuidas.ui.backoffice.components.VistaVersao
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.BotaoPerigo
import pt.ipca.cuidas.ui.components.BotaoPrincipal
import pt.ipca.cuidas.ui.components.CampoTexto
import pt.ipca.cuidas.ui.components.CartaoSecao
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.TituloSecao
import pt.ipca.cuidas.ui.theme.Cores

// Rever uma versão: a nova ao lado da publicada, e aprovar ou rejeitar com comentário (RF22).
@Composable
fun RevisaoBackofficeView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    id: Long = 0L,
) {
    val viewModel: RevisaoBackofficeViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchSessao()
    }
    var rejeitar by remember { mutableStateOf(false) }

    ExigirSessao(uiState.profissional, "Rever versão", navController) { p ->
        LaunchedEffect(id) {
            viewModel.fetchRevisao(id)
        }
        Ecra(
            titulo = "Rever versão",
            textoParaOuvir = "Compare a versão nova com a publicada e decida.",
            modifier = modifier,
            navController = navController,
        ) {
            uiState.error?.let { Aviso(it, perigo = true) }
            MostrarCarga(uiState.revisao, aoRepetir = { viewModel.fetchRevisao(id) }) { r ->
                TituloSecao("Versão nova")
                VistaVersao("Nova", r.nova, uiState.listas)
                TituloSecao("Versão publicada")
                r.publicada?.let { VistaVersao("Publicada", it, uiState.listas) } ?: Aviso("Este conteúdo ainda não foi publicado.")
                if (r.nova.estado == "PENDENTE" && p.podeAprovar) {
                    // A decisão fica num cartão próprio, com o Rejeitar afastado do Aprovar.
                    CartaoSecao("A sua decisão", explicacao = "Não pode aprovar uma versão escrita por si.") {
                        BotaoPrincipal("Aprovar e publicar", icone = Icones.Confirmar) {
                            viewModel.aprovar { navController.popBackStack() }
                        }
                        Spacer(Modifier.height(12.dp))
                        BotaoPerigo("Rejeitar", icone = Icones.Fechar, altura = 52.dp) { rejeitar = true }
                    }
                }
            }
        }

        if (rejeitar) {
            AlertDialog(
                onDismissRequest = { rejeitar = false },
                title = { Text("Rejeitar a versão") },
                text = { CampoTexto(uiState.comentario, { viewModel.editarComentario(it) }, "O que deve ser corrigido", linhas = 3) },
                confirmButton = {
                    TextButton(onClick = {
                        rejeitar = false
                        viewModel.rejeitar { navController.popBackStack() }
                    }) { Text("Rejeitar", color = Cores.Perigo, style = MaterialTheme.typography.labelLarge) }
                },
                dismissButton = {
                    TextButton(onClick = { rejeitar = false }) { Text("Cancelar", style = MaterialTheme.typography.labelLarge) }
                },
            )
        }
    }
}
