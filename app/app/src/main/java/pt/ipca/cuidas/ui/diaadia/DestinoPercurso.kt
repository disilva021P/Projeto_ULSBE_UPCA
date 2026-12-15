// Fim de um percurso: ficar em casa, ligar para o SNS 24 ou ligar 112 (RF13 a RF15).
package pt.ipca.cuidas.ui.diaadia

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pt.ipca.cuidas.models.Acao
import pt.ipca.cuidas.models.ContactosServico
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.Cartao
import pt.ipca.cuidas.ui.components.Texto
import pt.ipca.cuidas.ui.components.TipoAviso
import pt.ipca.cuidas.ui.contactos.BotaoLigar
import pt.ipca.cuidas.ui.theme.Cores

// Resultado do percurso: o que fazer (ligar ao SNS 24, ao 112, ao médico...).
@Composable
fun DestinoPercurso(destino: Acao, instrucao: String?, contactos: ContactosServico) {
    when (destino) {
        Acao.LIGAR_112 -> {
            Aviso("Ligue já para o 112.", perigo = true)
            contactos.emergencia?.let { BotaoLigar(it) }
        }
        Acao.LIGAR_SNS24 -> {
            Aviso("Ligue para o SNS 24. Um profissional de saúde vai ajudar.", tipo = TipoAviso.ATENCAO)
            contactos.sns24?.let { BotaoLigar(it) }
            contactos.emergencia?.let {
                Text("Se for muito grave:", style = MaterialTheme.typography.titleMedium, color = Cores.Perigo, modifier = Modifier.padding(top = 16.dp))
                BotaoLigar(it, texto = "Emergência: ligar")
            }
        }
        else -> {
            Aviso("Pode ficar em casa.", tipo = TipoAviso.SUCESSO)
            instrucao?.let { Cartao(fundo = Cores.Campo, contorno = Cores.Sucesso) { Texto(it, estilo = MaterialTheme.typography.titleLarge) } }
            Text("Se piorar, ligue para o SNS 24.", style = MaterialTheme.typography.bodyLarge)
            contactos.sns24?.let { BotaoLigar(it) }
        }
    }
}

// Frase lida em voz alta para o resultado do percurso.
fun falarDestino(destino: Acao, instrucao: String?): String = when (destino) {
    Acao.LIGAR_112 -> "Ligue já para o 112."
    Acao.LIGAR_SNS24 -> "Ligue para o SNS 24."
    else -> "Pode ficar em casa. ${instrucao.orEmpty()}"
}
