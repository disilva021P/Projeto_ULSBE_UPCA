package pt.ipca.cuidas.ui.boasvindas

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import pt.ipca.cuidas.ui.components.EscolhaSimNao
import pt.ipca.cuidas.ui.components.TituloSecao
import pt.ipca.cuidas.ui.theme.Cores

// Pergunta da primeira utilização: ler os ecrãs em voz alta ou não.
// Sim é o botão azul e Não o branco; o que foi escolhido leva um visto.
@Composable
fun EscolhaLeitura(escolha: Boolean?, aoEscolher: (Boolean) -> Unit) {
    TituloSecao("Quer que a aplicação leia cada ecrã em voz alta?")
    EscolhaSimNao(escolha, textoSim = "Sim, ler em voz alta", textoNao = "Não, obrigado", altura = 60.dp, empilhar = true, aoEscolher = aoEscolher)
    Text(
        "Pode mudar isto mais tarde nas Definições. O botão Ouvir está sempre disponível no topo de cada ecrã.",
        style = MaterialTheme.typography.bodyMedium,
        color = Cores.TextoSuave,
    )
}
