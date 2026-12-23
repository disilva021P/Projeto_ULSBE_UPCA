package pt.ipca.cuidas.ui.backoffice

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.ui.backoffice.components.Carga
import pt.ipca.cuidas.ui.backoffice.components.ExigirSessao
import pt.ipca.cuidas.ui.backoffice.components.MostrarCarga
import pt.ipca.cuidas.ui.backoffice.components.Numero
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.GrelhaResponsiva
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.LinhaMenu
import pt.ipca.cuidas.ui.components.TituloSecao
import pt.ipca.cuidas.ui.theme.Cores

// Painel da área profissional: números principais e acesso a conteúdos e aprovações.
@Composable
fun PainelBackofficeView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: PainelBackofficeViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchSessao()
    }

    ExigirSessao(uiState.profissional, "Backoffice", navController) { p ->
        LaunchedEffect(Unit) {
            viewModel.fetchResumo()
        }
        Ecra(
            titulo = "Backoffice",
            textoParaOuvir = "Backoffice. Olá, ${p.nome}.",
            modifier = modifier,
            navController = navController,
        ) {
            Text("Olá, ${p.nome}", style = MaterialTheme.typography.headlineMedium)
            Text(p.perfil, style = MaterialTheme.typography.bodyLarge, color = Cores.TextoSuave)
            MostrarCarga(uiState.resumo, aoRepetir = { viewModel.fetchResumo() }) { r ->
                val numeros = listOf(
                    Triple("${r.publicados}", "publicados", Cores.DestaqueEscuro),
                    Triple("${r.pendentes}", "a aprovar", Cores.DestaqueEscuro),
                    Triple("${r.rascunhos}", "em rascunho", Cores.DestaqueEscuro),
                )
                GrelhaResponsiva(numeros.size, larguraMinima = 100.dp, maximoColunas = 3) { i, m ->
                    Numero(numeros[i].first, numeros[i].second, m, numeros[i].third)
                }
            }
            TituloSecao("O que quer fazer?")
            LinhaMenu("Conteúdos", "Criar e editar artigos, perguntas e termos", Icones.Livro) {
                navController.navigate(Screen.BoConteudos.route)
            }
            if (p.podeAprovar) {
                val pendentes = (uiState.resumo as? Carga.Pronto)?.dados?.pendentes
                val descricao = when (pendentes) {
                    null -> "Versões à espera de aprovação"
                    1L -> "1 versão à espera"
                    else -> "$pendentes versões à espera"
                }
                LinhaMenu("Aprovações", descricao, Icones.Certo) {
                    navController.navigate(Screen.BoAprovacoes.route)
                }
            }
            // TODO: painel de indicadores ainda por fazer.
            Text("Indicadores: em desenvolvimento.", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
            Spacer(Modifier.height(8.dp))
            BotaoSecundario("Terminar sessão", icone = Icones.Sair, altura = 52.dp) {
                viewModel.terminarSessao { navController.popBackStack(Screen.Definicoes.route, inclusive = false) }
            }
        }
    }
}
