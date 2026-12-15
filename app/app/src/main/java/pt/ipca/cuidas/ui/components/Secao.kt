// Título de secção e separador, para dividir visualmente os blocos de um ecrã.
package pt.ipca.cuidas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pt.ipca.cuidas.ui.theme.Cores

// Título de uma secção dentro de um ecrã, com uma marca azul à esquerda.
@Composable
fun TituloSecao(texto: String, modifier: Modifier = Modifier) {
    Row(modifier.padding(top = 6.dp).semantics(mergeDescendants = true) { heading() }, verticalAlignment = Alignment.CenterVertically) {
        Spacer(Modifier.width(4.dp).height(24.dp).background(Cores.Destaque, RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(10.dp))
        Text(texto, style = MaterialTheme.typography.titleLarge, color = Cores.Texto)
    }
}

// Linha horizontal para separar blocos.
@Composable
fun Divisoria() {
    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 2.dp, color = Cores.Linha)
}
