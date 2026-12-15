package pt.ipca.cuidas.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pt.ipca.cuidas.ui.theme.Cores

// Uma linha de um cartão de lista: título e um valor por baixo.
data class LinhaCartao(val titulo: String, val valor: String)

// Várias linhas num só cartão, separadas por um traço, em vez de um cartão por linha.
@Composable
fun CartaoLinhas(linhas: List<LinhaCartao>, modifier: Modifier = Modifier, corValor: Color = Cores.DestaqueEscuro) {
    if (linhas.isEmpty()) return
    Cartao(modifier) {
        linhas.forEachIndexed { i, l ->
            if (i > 0) HorizontalDivider(thickness = 1.dp, color = Cores.Linha)
            Column(Modifier.semantics(mergeDescendants = true) {}) {
                Text(l.titulo, style = MaterialTheme.typography.titleMedium, color = Cores.Texto)
                Text(l.valor, style = MaterialTheme.typography.bodyLarge, color = corValor)
            }
        }
    }
}
