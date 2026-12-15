package pt.ipca.cuidas.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pt.ipca.cuidas.ui.theme.Cores

// Escolha entre poucas opções curtas (tamanho da letra, período), numa só barra dividida.
@Composable
fun EscolhaSegmentada(opcoes: List<OpcaoSuspensa>, atual: String?, modifier: Modifier = Modifier, aoEscolher: (String) -> Unit) {
    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
        opcoes.forEachIndexed { i, o ->
            SegmentedButton(
                selected = o.chave == atual,
                onClick = { aoEscolher(o.chave) },
                shape = SegmentedButtonDefaults.itemShape(index = i, count = opcoes.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = Cores.DestaqueClaro,
                    activeContentColor = Cores.DestaqueEscuro,
                    activeBorderColor = Cores.LinhaForte,
                    inactiveContainerColor = Cores.Campo,
                    inactiveContentColor = Cores.Texto,
                    inactiveBorderColor = Cores.LinhaForte,
                ),
                icon = {},
                modifier = Modifier.heightIn(min = 60.dp),
            ) {
                Text(o.nome, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            }
        }
    }
}
