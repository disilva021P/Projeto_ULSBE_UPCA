package pt.ipca.cuidas.ui.aprender

import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import pt.ipca.cuidas.ui.components.Cartao
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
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
    val perguntas = uiState.perguntas
    val context = LocalContext.current

    Ecra(
        titulo = artigo.moduloNome,
        textoParaOuvir = "${artigo.titulo}. ${artigo.texto}",
        modifier = modifier,
        navController = navController,
        // Ecrã de detalhe: tem o botão voltar (isBaseScreen = false) e a ação partilhar.
        acoes = {
            IconButton(onClick = { partilharArtigo(context, artigo.titulo, artigo.texto) }) {
                Icon(Icons.Filled.Share, contentDescription = "Partilhar")
            }
        },
    ) {
        Text(artigo.titulo, style = MaterialTheme.typography.headlineMedium)
        Cartao(fundo = Cores.Campo) { Texto(artigo.texto) }
        Text("Toque nas palavras sublinhadas para ver o que querem dizer.", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
        val origem = listOfNotNull(artigo.fonte?.let { "Fonte: $it" }, artigo.dataRevisao?.let { "revisto em $it" })
        if (origem.isNotEmpty()) {
            Text(origem.joinToString(" · ") + ". Aprovado pela ULSBE.", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
        }
        if (perguntas.isNotEmpty()) {
            BotaoPrincipal("Ver se percebi (${perguntas.size} ${if (perguntas.size == 1) "pergunta" else "perguntas"})", icone = Icones.Ajuda) {
                navController.navigate(Screen.Perguntas.criar(artigo.id))
            }
        }
        LigacoesOficiais(artigo.ligacoes)
    }
}

// Abre a folha de partilha do Android (WhatsApp, e-mail, ...) com o título e o texto do artigo.
fun partilharArtigo(context: android.content.Context, titulo: String, texto: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, titulo)
        putExtra(Intent.EXTRA_TEXT, "$titulo\n\n$texto\n\n(Partilhado da app CUIDAS)")
    }
    context.startActivity(Intent.createChooser(intent, "Partilhar artigo"))
}
