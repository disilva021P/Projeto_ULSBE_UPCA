package pt.ipca.cuidas.ui.aprender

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
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.Cartao
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Texto
import pt.ipca.cuidas.ui.theme.Cores

// Um artigo, com as palavras médicas explicadas ao toque e as ligações oficiais.
@Composable
fun ArtigoView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    id: Long = 0L,
) {
    val viewModel: ArtigoViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(id) {
        viewModel.fetchArtigo(id)
    }

    if (uiState.isLoading) return
    val artigo = uiState.artigo
    if (artigo == null) {
        Ecra(titulo = "Aprender", textoParaOuvir = "Este artigo já não existe.", modifier = modifier, navController = navController) {
            Aviso("Este artigo já não existe.")
        }
        return
    }

    Ecra(
        titulo = artigo.moduloNome,
        textoParaOuvir = "${artigo.titulo}. ${artigo.texto}",
        modifier = modifier,
        navController = navController,
    ) {
        Text(artigo.titulo, style = MaterialTheme.typography.headlineMedium)
        Cartao(fundo = Cores.Campo) { Texto(artigo.texto) }
        Text("Toque nas palavras sublinhadas para ver o que querem dizer.", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
        val origem = listOfNotNull(artigo.fonte?.let { "Fonte: $it" }, artigo.dataRevisao?.let { "revisto em $it" })
        if (origem.isNotEmpty()) {
            Text(origem.joinToString(" · ") + ". Aprovado pela ULSBE.", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
        }
        LigacoesOficiais(artigo.ligacoes)
    }
}
