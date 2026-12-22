package pt.ipca.cuidas.ui.backoffice.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import pt.ipca.cuidas.ui.theme.Cores

// Número grande com legenda, usado nos painéis da área profissional.
@Composable
fun Numero(valor: String, legenda: String, modifier: Modifier = Modifier, cor: Color = Cores.DestaqueEscuro) {
    val forma = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .background(Cores.Campo, forma)
            .border(1.5.dp, cor.copy(alpha = 0.45f), forma)
            .padding(12.dp)
            .clearAndSetSemantics { contentDescription = "$valor $legenda" },
    ) {
        Text(valor, style = MaterialTheme.typography.headlineMedium, color = cor)
        Text(legenda, style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
    }
}
