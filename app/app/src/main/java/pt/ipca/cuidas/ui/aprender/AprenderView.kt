package pt.ipca.cuidas.ui.aprender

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
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.TituloSecao

// Aprender: um separador por tema, com os artigos e as ligações oficiais desse tema.
@Composable
fun AprenderView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: AprenderViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchArtigos()
    }

    val falar = "Aprender. ${uiState.temas.getOrNull(uiState.indice).orEmpty()}. " +
        uiState.artigos.joinToString(". ") { it.titulo }

    // Ecrã base (barra de baixo): sem botão voltar.
    Ecra(titulo = "Aprender", textoParaOuvir = falar, modifier = modifier, navController = navController, isBaseScreen = true) {
        if (uiState.temas.isEmpty()) {
            Aviso("Ainda não há artigos. Os conteúdos são publicados pela ULSBE na área profissional.")
            return@Ecra
        }
        TituloSecao("Escolha um tema")
        EscolhaTema(uiState.temas, uiState.indice) { viewModel.escolherTema(it) }

        TituloSecao("Artigos deste tema")
        uiState.artigos.forEach { a ->
            BotaoSecundario(a.titulo, icone = Icones.Livro) {
                // Lista → detalhe: abre o artigo escolhido pelo id.
                navController.navigate(Screen.ArtigoDetalhe.criar(a.id))
            }
        }
        LigacoesOficiais(uiState.artigos.flatMap { it.ligacoes }.distinctBy { it.url })
    }
}
