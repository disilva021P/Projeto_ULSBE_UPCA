package pt.ipca.cuidas.ui.sinaisalerta

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pt.ipca.cuidas.models.Acao
import pt.ipca.cuidas.models.ContactosServico
import pt.ipca.cuidas.models.Sinal
import pt.ipca.cuidas.ui.components.Cartao
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.Texto
import pt.ipca.cuidas.ui.contactos.BotaoLigar
import pt.ipca.cuidas.ui.theme.Cores

// Um sinal de alerta com o contacto a usar dentro do próprio cartão.
@Composable
fun CartaoSinal(sinal: Sinal, contactos: ContactosServico) {
    val urgente = sinal.destino == Acao.LIGAR_112
    Cartao(
        contorno = if (urgente) Cores.Perigo else Cores.Atencao,
        fundo = if (urgente) Cores.PerigoClaro else Cores.AtencaoClaro,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icones.Alerta,
                contentDescription = null,
                tint = if (urgente) Cores.Perigo else Cores.Atencao,
                modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.width(10.dp))
            Texto(sinal.titulo, estilo = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        }
        Texto(sinal.texto)
        val contacto = if (urgente) contactos.emergencia else contactos.sns24
        if (contacto != null) BotaoLigar(contacto)
    }
}
 
