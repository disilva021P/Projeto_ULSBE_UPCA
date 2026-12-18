package pt.ipca.cuidas.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Pergunta de sim ou não: o Sim é o botão principal (azul) e o Não o secundário (branco), lado a lado.
// Com textos compridos (boas-vindas) ficam um por baixo do outro.
@Composable
fun EscolhaSimNao(
    escolha: Boolean? = null,
    textoSim: String = "Sim",
    textoNao: String = "Não",
    altura: Dp = 72.dp,
    empilhar: Boolean = false,
    aoEscolher: (Boolean) -> Unit,
) {
    // Sem resposta guardada (percurso): ✓ no Sim e ✕ no Não. Com resposta (boas-vindas): só a escolhida leva ✓.
    val iconeSim = if (escolha == null || escolha) Icones.Confirmar else null
    val iconeNao = if (escolha == null) Icones.Fechar else if (!escolha) Icones.Confirmar else null
    val sim: @Composable (Modifier) -> Unit = { m -> BotaoPrincipal(textoSim, m, icone = iconeSim, altura = altura) { aoEscolher(true) } }
    val nao: @Composable (Modifier) -> Unit = { m -> BotaoSecundario(textoNao, m, icone = iconeNao, altura = altura) { aoEscolher(false) } }
    if (empilhar) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            sim(Modifier)
            nao(Modifier)
        }
    } else {
        ParDeBotoes(primeiro = sim, segundo = nao)
    }
}
