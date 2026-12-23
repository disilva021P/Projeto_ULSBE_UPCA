// Atividade única: arranca o tema, o dicionário partilhado, a navegação entre ecrãs (NavHost + barra de baixo)
// e a atualização dos conteúdos.
package pt.ipca.cuidas

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import pt.ipca.cuidas.data.local.Preferencias
import pt.ipca.cuidas.data.remote.AutenticacaoRepositorio
import pt.ipca.cuidas.data.repository.ConteudoRepositorio
import pt.ipca.cuidas.lembretes.AgendadorLembretes
import pt.ipca.cuidas.ui.components.BarraNavegacao
import pt.ipca.cuidas.ui.components.ITENS_BARRA
import pt.ipca.cuidas.ui.components.LocalFalar
import pt.ipca.cuidas.ui.components.LocalLeituraAutomatica
import pt.ipca.cuidas.ui.components.isBaseScreen
import pt.ipca.cuidas.utils.Voz
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pt.ipca.cuidas.models.Termo
import pt.ipca.cuidas.ui.aprender.AprenderView
import pt.ipca.cuidas.ui.aprender.ArtigoView
import pt.ipca.cuidas.ui.backoffice.AprovacoesBackofficeView
import pt.ipca.cuidas.ui.backoffice.ConteudoBackofficeView
import pt.ipca.cuidas.ui.backoffice.ConteudosBackofficeView
import pt.ipca.cuidas.ui.backoffice.EntrarBackofficeView
import pt.ipca.cuidas.ui.backoffice.NovoConteudoView
import pt.ipca.cuidas.ui.backoffice.PainelBackofficeView
import pt.ipca.cuidas.ui.backoffice.RevisaoBackofficeView
import pt.ipca.cuidas.ui.backoffice.VersaoFormBackofficeView
import pt.ipca.cuidas.ui.boasvindas.BoasVindasView
import pt.ipca.cuidas.ui.components.LocalTermos
import pt.ipca.cuidas.ui.compreensao.DuvidasView
import pt.ipca.cuidas.ui.compreensao.PerguntasView
import pt.ipca.cuidas.ui.contactos.ContactoFormView
import pt.ipca.cuidas.ui.contactos.ContactosView
import pt.ipca.cuidas.ui.cuidador.AcompanharView
import pt.ipca.cuidas.ui.definicoes.DefinicoesView
import pt.ipca.cuidas.ui.diaadia.DiaADiaView
import pt.ipca.cuidas.ui.diaadia.PercursoView
import pt.ipca.cuidas.ui.dicionario.DicionarioView
import pt.ipca.cuidas.ui.entrar.EntrarView
import pt.ipca.cuidas.ui.historico.DiaHistoricoView
import pt.ipca.cuidas.ui.historico.HistoricoView
import pt.ipca.cuidas.ui.home.HomeView
import pt.ipca.cuidas.ui.medicamentos.MedicamentosView
import pt.ipca.cuidas.ui.medicamentos.TodosMedicamentosView
import pt.ipca.cuidas.ui.medicamentos.form.MedicamentoFormView
import pt.ipca.cuidas.ui.sinaisalerta.SinaisAlertaView
import pt.ipca.cuidas.ui.theme.CuidasTheme

// Pedido vindo de fora (notificação) para abrir um ecrã da app.
const val EXTRA_ABRIR = "abrir"
const val ABRIR_MEDICAMENTOS = "medicamentos"

// @AndroidEntryPoint: o Hilt preenche os campos @Inject desta atividade e permite usar hiltViewModel() nos ecrãs.
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var preferencias: Preferencias
    @Inject lateinit var conteudos: ConteudoRepositorio
    @Inject lateinit var agendador: AgendadorLembretes
    @Inject lateinit var voz: Voz
    @Inject lateinit var autenticacao: AutenticacaoRepositorio

    private var destinoExterno by mutableStateOf<String?>(null)

    // Arranque do ecrã: tarefas de fundo e navegação entre ecrãs com o tamanho de letra escolhido.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        destinoExterno = DestinoExterno.de(intent)

        lifecycleScope.launch(Dispatchers.IO) { agendador.reagendarTodos() }

        setContent {
            val navController = rememberNavController()
            val escala by preferencias.escala.collectAsState()
            val leituraAutomatica by preferencias.leituraAutomatica.collectAsState()
            val revisao by conteudos.revisao.collectAsState()
            // Termos do dicionário, lidos outra vez sempre que os conteúdos mudam.
            val termos by produceState(emptyList<Termo>(), revisao) {
                value = withContext(Dispatchers.IO) { conteudos.termos() }
            }
            // Na primeira vez abre as boas vindas; depois começa no Início.
            // Sem sessão começa no ecrã Entrar (conta Google, precisa de internet na primeira vez).
            // Depois a sessão do Firebase fica guardada e a app abre sem internet.
            val inicial = when {
                autenticacao.utilizador() == null -> Screen.Entrar.route
                preferencias.boasVindasConcluidas -> Screen.Home.route
                else -> Screen.BoasVindas.route
            }

            // Rota do ecrã que está aberto, para saber se é um ecrã base (mostra a barra de baixo).
            val backStackEntry by navController.currentBackStackEntryAsState()
            val rotaAtual = backStackEntry?.destination?.route
            // Separador escolhido na barra de baixo; rememberSaveable mantém-no ao rodar o ecrã.
            var selecionado by rememberSaveable { mutableIntStateOf(0) }
            // Se se chegou a um ecrã base por outro caminho (ex.: bloco do Início), acerta o separador.
            LaunchedEffect(rotaAtual) {
                val indice = ITENS_BARRA.indexOfFirst { it.rota == rotaAtual }
                if (indice >= 0) selecionado = indice
            }
            // Função guardada como valor e partilhada com todos os ecrãs (botão Ouvir).
            val falar: (String) -> Unit = { texto -> voz.falar(texto) }

            CuidasTheme(escala) {
                CompositionLocalProvider(
                    LocalTermos provides termos,
                    LocalFalar provides falar,
                    LocalLeituraAutomatica provides leituraAutomatica,
                ) {
                    Scaffold(
                        // As barras de topo estão em cada ecrã (Ecra); aqui só fica a barra de baixo.
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            if (isBaseScreen(rotaAtual)) {
                                BarraNavegacao(selecionado) { indice, item ->
                                    selecionado = indice
                                    navController.navigate(item.rota) {
                                        // Volta sempre à base da pilha, para não acumular ecrãs ao trocar de separador.
                                        popUpTo(Screen.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        Box(Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)) {
                            NavHost(navController = navController, startDestination = inicial) {
                                composable(Screen.Entrar.route) {
                                    EntrarView(navController = navController)
                                }
                                composable(Screen.BoasVindas.route) {
                                    BoasVindasView(navController = navController)
                                }
                                composable(Screen.Home.route) {
                                    HomeView(navController = navController)
                                }
                                composable(Screen.Medicamentos.route) {
                                    MedicamentosView(navController = navController)
                                }
                                composable(
                                    Screen.MedicamentoForm.route,
                                    arguments = listOf(navArgument("qr") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }),
                                ) { backStackEntry ->
                                    MedicamentoFormView(
                                        navController = navController,
                                        id = backStackEntry.arguments?.getString("id")?.toLongOrNull() ?: 0L,
                                        qr = backStackEntry.arguments?.getString("qr"),
                                    )
                                }
                                composable(Screen.TodosMedicamentos.route) {
                                    TodosMedicamentosView(navController = navController)
                                }
                                composable(Screen.Historico.route) {
                                    HistoricoView(navController = navController)
                                }
                                composable(Screen.Dia.route) { backStackEntry ->
                                    DiaHistoricoView(
                                        navController = navController,
                                        dia = backStackEntry.arguments?.getString("dia").toLocalDateOrNull() ?: LocalDate.now(),
                                    )
                                }
                                composable(Screen.Contactos.route) {
                                    ContactosView(navController = navController)
                                }
                                composable(Screen.ContactoForm.route) { backStackEntry ->
                                    ContactoFormView(
                                        navController = navController,
                                        id = backStackEntry.arguments?.getString("id")?.toLongOrNull() ?: 0L,
                                    )
                                }
                                composable(Screen.Sinais.route) {
                                    SinaisAlertaView(navController = navController)
                                }
                                composable(Screen.DiaADia.route) {
                                    DiaADiaView(navController = navController)
                                }
                                composable(Screen.PercursoDetalhe.route) { backStackEntry ->
                                    PercursoView(
                                        navController = navController,
                                        id = backStackEntry.arguments?.getString("id")?.toLongOrNull() ?: 0L,
                                    )
                                }
                                composable(Screen.Perguntas.route) { backStackEntry ->
                                    PerguntasView(
                                        navController = navController,
                                        id = backStackEntry.arguments?.getString("id")?.toLongOrNull() ?: 0L,
                                    )
                                }
                                composable(Screen.Duvidas.route) {
                                    DuvidasView(navController = navController)
                                }
                                composable(Screen.Aprender.route) {
                                    AprenderView(navController = navController)
                                }
                                composable(Screen.ArtigoDetalhe.route) { backStackEntry ->
                                    ArtigoView(
                                        navController = navController,
                                        id = backStackEntry.arguments?.getString("id")?.toLongOrNull() ?: 0L,
                                    )
                                }
                                composable(Screen.Dicionario.route) {
                                    DicionarioView(navController = navController)
                                }
                                composable(Screen.Acompanhar.route) {
                                    AcompanharView(navController = navController)
                                }
                                composable(Screen.Definicoes.route) {
                                    DefinicoesView(navController = navController)
                                }

                                // Área profissional (backoffice no telemóvel)
                                composable(Screen.BoEntrar.route) {
                                    EntrarBackofficeView(navController = navController)
                                }
                                composable(Screen.BoPainel.route) {
                                    PainelBackofficeView(navController = navController)
                                }
                                composable(Screen.BoConteudos.route) {
                                    ConteudosBackofficeView(navController = navController)
                                }
                                composable(Screen.BoNovo.route) {
                                    NovoConteudoView(navController = navController)
                                }
                                composable(Screen.BoConteudo.route) { backStackEntry ->
                                    ConteudoBackofficeView(
                                        navController = navController,
                                        id = backStackEntry.arguments?.getString("id")?.toLongOrNull() ?: 0L,
                                    )
                                }
                                composable(
                                    Screen.BoVersao.route,
                                    arguments = listOf(navArgument("tipo") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }),
                                ) { backStackEntry ->
                                    VersaoFormBackofficeView(
                                        navController = navController,
                                        id = backStackEntry.arguments?.getString("id")?.toLongOrNull() ?: 0L,
                                        tipoNovo = backStackEntry.arguments?.getString("tipo"),
                                    )
                                }
                                composable(Screen.BoAprovacoes.route) {
                                    AprovacoesBackofficeView(navController = navController)
                                }
                                composable(Screen.BoRevisao.route) { backStackEntry ->
                                    RevisaoBackofficeView(
                                        navController = navController,
                                        id = backStackEntry.arguments?.getString("id")?.toLongOrNull() ?: 0L,
                                    )
                                }
                            }
                        }
                    }
                }

                // Só depois de entrar e das boas vindas: sem conta e sem a escolha da leitura e da letra não se salta para outro ecrã.
                LaunchedEffect(destinoExterno) {
                    val destino = destinoExterno
                    if (destino != null && autenticacao.utilizador() != null && preferencias.boasVindasConcluidas) {
                        navController.navigate(destino) { launchSingleTop = true }
                        destinoExterno = null
                    }
                }
            }
        }
    }
    /**
     * Chamada quando a app já estava aberta e voltou a ser aberta de fora
     * (notificação ou QR). Guarda o novo pedido e atualiza o destinoExterno,
     * para o LaunchedEffect saltar para o ecrã certo.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        destinoExterno = DestinoExterno.de(intent)
    }
}
