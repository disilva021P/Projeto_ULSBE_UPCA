package pt.ipca.cuidas.ui.dicionario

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
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.CampoTexto
import pt.ipca.cuidas.ui.components.Cartao
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.theme.Cores

// Dicionário simples das palavras médicas (UC07, RF16).
@Composable
fun DicionarioView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: DicionarioViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchTermos()
    }

    Ecra(
        titulo = "Dicionário",
        textoParaOuvir = "Dicionário. Toque em ouvir para ouvir a explicação de uma palavra.",
        modifier = modifier,
        navController = navController,
    ) {
        CampoTexto(uiState.procura, { viewModel.editarProcura(it) }, "Procurar palavra")
        if (uiState.filtrados.isEmpty()) Aviso("Não encontrámos essa palavra. Pergunte ao seu médico ou farmacêutico.")
        uiState.filtrados.forEach { t ->
            Cartao(fundo = Cores.RoxoClaro, contorno = Cores.Roxo) {
                Text(t.titulo, style = MaterialTheme.typography.titleLarge, color = Cores.Roxo)
                Text(t.texto, style = MaterialTheme.typography.bodyLarge)
                BotaoSecundario("Ouvir", icone = Icones.Ouvir) { viewModel.ouvir(t) }
            }
        }
    }
}
