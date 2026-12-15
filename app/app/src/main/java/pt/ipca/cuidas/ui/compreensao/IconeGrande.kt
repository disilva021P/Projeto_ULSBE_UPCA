package pt.ipca.cuidas.ui.compreensao

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import pt.ipca.cuidas.ui.theme.Cores

// Ícone grande no topo de um resultado, no lugar dos antigos emojis.
@Composable
fun IconeGrande(icone: ImageVector, cor: Color = Cores.DestaqueEscuro) {
    Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size(72.dp))
}
