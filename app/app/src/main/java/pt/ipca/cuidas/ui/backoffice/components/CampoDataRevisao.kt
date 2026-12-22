package pt.ipca.cuidas.ui.backoffice.components

import android.app.DatePickerDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate
import pt.ipca.cuidas.toLocalDateOrNull
import pt.ipca.cuidas.toShortDate
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.Icones

// Data de revisão do conteúdo, escolhida num calendário.
@Composable
fun CampoDataRevisao(valor: String, aoMudar: (String) -> Unit) {
    val context = LocalContext.current
    val data = valor.toLocalDateOrNull()
    Text(if (data == null) "Sem data de revisão." else "Revisto em ${data.toShortDate()}.", style = MaterialTheme.typography.bodyLarge)
    BotaoSecundario("Escolher a data de revisão", icone = Icones.Calendario) {
        val inicial = data ?: LocalDate.now()
        DatePickerDialog(context, { _, a, m, d -> aoMudar(LocalDate.of(a, m + 1, d).toString()) },
            inicial.year, inicial.monthValue - 1, inicial.dayOfMonth).show()
    }
}
