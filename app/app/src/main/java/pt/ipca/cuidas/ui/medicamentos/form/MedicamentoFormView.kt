package pt.ipca.cuidas.ui.medicamentos.form

import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipca.cuidas.ui.components.BotaoCancelar
import pt.ipca.cuidas.ui.components.BotaoPerigo
import pt.ipca.cuidas.ui.components.BotaoPrincipal
import pt.ipca.cuidas.ui.components.CampoTexto
import pt.ipca.cuidas.ui.components.CartaoSecao
import pt.ipca.cuidas.ui.components.DialogoConfirmar
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.rememberLeitorQr
import pt.ipca.cuidas.ui.theme.Cores

// Adicionar ou alterar um medicamento, à mão ou pela leitura do código QR da receita (RF06).
@Composable
fun MedicamentoFormView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    id: Long = 0L,
    qr: String? = null,
) {
    val context = LocalContext.current
    val viewModel: MedicamentoFormViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    var confirmarApagar by remember { mutableStateOf(false) }

    val avisar: (String) -> Unit = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
    val voltar: () -> Unit = { navController.popBackStack() }

    LaunchedEffect(id, qr) {
        viewModel.iniciar(id, qr, avisar, voltar)
    }

    val lerQr = rememberLeitorQr("Aponte para o código QR da receita") { viewModel.aplicarQr(it, avisar, voltar) }

    val falar = if (id == 0L) {
        "Adicionar medicamento. Pode ler o código QR da receita ou escrever o nome, a quantidade, para que serve e as horas."
    } else {
        "Alterar o medicamento ${uiState.nome}."
    }

    Ecra(
        titulo = if (id == 0L) "Adicionar medicamento" else "Alterar medicamento",
        textoParaOuvir = falar,
        modifier = modifier,
        navController = navController,
    ) {
        if (!uiState.carregado) {
            CircularProgressIndicator(color = Cores.Destaque)
            return@Ecra
        }
        if (id == 0L) {
            BotaoPrincipal("Ler o código QR da receita", icone = Icones.CodigoQr, aoCarregar = lerQr)
            Text("Ou escreva à mão:", style = MaterialTheme.typography.titleMedium)
        }

        CartaoSecao("1. Nome e quantidade") {
            CampoTexto(uiState.nome, { viewModel.editarNome(it) }, "Nome do medicamento")
            // Medicamento lido da receita: mostra o código CNPEM, que fica guardado com o medicamento.
            uiState.cnpem?.let {
                Text("Código da receita (CNPEM): $it", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
            }
            CampoTexto(uiState.dose, { viewModel.editarDose(it) }, "Quantidade por toma (ex.: 1 comprimido)")
        }

        CartaoSecao("2. Para que serve?") {
            EscolhaParaQueServe(uiState.paraQueServe) { viewModel.escolherParaQueServe(it) }
        }

        CartaoSecao("3. A que horas toma?") {
            CampoHoras(uiState.horarios, aoJuntar = { viewModel.juntarHorario(it) }, aoTirar = { viewModel.tirarHorario(it) })
        }

        CartaoSecao("4. Até quando toma?", explicacao = "Opcional, para tratamentos com fim marcado.") {
            CampoDataTermino(uiState.dataFim, minimo = uiState.dataInicio) { viewModel.mudarDataFim(it) }
        }

        CartaoSecao("5. Fotografia da embalagem", explicacao = "Opcional. Ajuda a distinguir caixas parecidas.") {
            CampoFotografia(uiState.foto, uiState.nome) { viewModel.novaFoto(it) }
        }

        Spacer(Modifier.height(4.dp))
        BotaoPrincipal("Guardar", icone = Icones.Confirmar, ativo = uiState.nome.isNotBlank() && !uiState.isLoading) {
            viewModel.guardar { mensagem ->
                avisar(mensagem)
                voltar()
            }
        }
        BotaoCancelar(if (id != 0L) "Voltar sem guardar" else "Cancelar", aoCarregar = voltar)
        if (id != 0L) {
            Spacer(Modifier.height(24.dp))
            BotaoPerigo("Apagar este medicamento", icone = Icones.Apagar) { confirmarApagar = true }
        }
    }

    if (confirmarApagar) {
        DialogoConfirmar(
            titulo = "Apagar ${uiState.nome}?",
            texto = "Os lembretes e o registo das tomas deste medicamento também são apagados. " +
                "Se o tratamento só terminou, é melhor escolher a data de término.",
            confirmar = "Apagar",
            aoCancelar = { confirmarApagar = false },
            aoConfirmar = {
                confirmarApagar = false
                viewModel.apagar(onSuccess = voltar)
            },
        )
    }
}
