package pt.ipca.cuidas.ui.definicoes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.CartaoSecao
import pt.ipca.cuidas.ui.theme.Cores

// Pergunta anónima de satisfação, de 1 a 5, feita uma só vez.
@Composable
fun SecaoSatisfacao(aoEscolher: (nota: Int) -> Unit) {
    CartaoSecao("Está a gostar da aplicação?") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..5).forEach { nota ->
                BotaoSecundario("$nota", Modifier.weight(1f)) { aoEscolher(nota) }
            }
        }
        Text("1 = nada, 5 = muito. A resposta é anónima.", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
    }
}
