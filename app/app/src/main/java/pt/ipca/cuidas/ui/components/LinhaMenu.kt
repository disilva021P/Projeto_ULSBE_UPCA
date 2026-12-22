package pt.ipca.cuidas.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import pt.ipca.cuidas.ui.theme.Cores

// Linha de menu: ícone num círculo colorido, título, descrição e uma seta.
// Serve para ir para outro ecrã sem parecer um botão de ação (painel do backoffice, área profissional).
@Composable
fun LinhaMenu(
    titulo: String,
    descricao: String,
    icone: ImageVector,
    modifier: Modifier = Modifier,
    cor: Color = Cores.Destaque,
    aoCarregar: () -> Unit,
) {
    Surface(
        onClick = aoCarregar,
        modifier = modifier.fillMaxWidth().heightIn(min = 76.dp),
        shape = RoundedCornerShape(12.dp),
        color = Cores.Campo,
        border = BorderStroke(1.5.dp, cor.copy(alpha = 0.45f)),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.size(48.dp).background(cor, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icone, contentDescription = null, tint = if (cor == Cores.Destaque) Cores.SobreDestaque else Color.White, modifier = Modifier.size(26.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium, color = Cores.Texto)
                Text(descricao, style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
            }
            Icon(Icones.Seguinte, contentDescription = null, tint = Cores.DestaqueEscuro, modifier = Modifier.size(28.dp))
        }
    }
}
