package pt.ipca.cuidas.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pt.ipca.cuidas.ui.theme.Cores

// Opção de uma lista onde só se escolhe uma (ex.: os temas do Aprender).
// Tem uma bolinha à esquerda e o texto encostado à esquerda, para não parecer um botão de ação.
// A escolhida fica azul claro, com contorno grosso, letra carregada e um ✓ no fim.
@Composable
fun OpcaoEscolha(texto: String, escolhido: Boolean, modifier: Modifier = Modifier, aoCarregar: () -> Unit) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .selectable(selected = escolhido, role = Role.RadioButton, onClick = aoCarregar),
        shape = RoundedCornerShape(32.dp),
        color = if (escolhido) Cores.DestaqueClaro else Cores.Campo,
        border = if (escolhido) BorderStroke(4.dp, Cores.DestaqueEscuro) else BorderStroke(1.dp, Cores.Linha),
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = escolhido,
                onClick = null,
                colors = RadioButtonDefaults.colors(selectedColor = Cores.DestaqueEscuro, unselectedColor = Cores.TextoSuave),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                texto,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (escolhido) FontWeight.Bold else FontWeight.Normal,
                color = Cores.Texto,
                modifier = Modifier.weight(1f),
            )
            if (escolhido) {
                Icon(Icones.Confirmar, contentDescription = "Escolhido", tint = Cores.DestaqueEscuro, modifier = Modifier.size(28.dp))
            }
        }
    }
}
 
