// Texto da aplicação: as palavras do dicionário ficam sublinhadas e, ao tocar, aparece o significado (RF16).
package pt.ipca.cuidas.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import pt.ipca.cuidas.Contentor
import pt.ipca.cuidas.models.Termo
import pt.ipca.cuidas.ui.theme.Cores

// Termos do dicionário disponíveis em toda a aplicação, definidos uma vez no topo da navegação.
val LocalTermos = staticCompositionLocalOf<List<Termo>> { emptyList() }

private const val ETIQUETA_TERMO = "termo"

// Texto que sublinha os termos do dicionário; tocar num termo abre a explicação.
@Composable
fun Texto(
    texto: String,
    modifier: Modifier = Modifier,
    estilo: TextStyle = MaterialTheme.typography.bodyLarge,
    cor: Color = Cores.Texto,
    peso: FontWeight? = null,
) {
    val termos = LocalTermos.current
    val anotado = remember(texto, termos) { anotarTermos(texto, termos) }
    val estiloFinal = estilo.copy(color = cor, fontWeight = peso ?: estilo.fontWeight)
    if (anotado.getStringAnnotations(ETIQUETA_TERMO, 0, anotado.length).isEmpty()) {
        Text(texto, modifier = modifier, style = estiloFinal)
        return
    }
    var aberto by remember { mutableStateOf<Termo?>(null) }
    @Suppress("DEPRECATION")
    ClickableText(
        text = anotado,
        modifier = modifier,
        style = estiloFinal,
        onClick = { posicao ->
            anotado.getStringAnnotations(ETIQUETA_TERMO, posicao, posicao).firstOrNull()?.let { a ->
                aberto = termos.firstOrNull { it.id.toString() == a.item }
            }
        },
    )
    aberto?.let { DialogoTermo(it) { aberto = null } }
}

// Explicação de um termo do dicionário, lida em voz alta.
@Composable
fun DialogoTermo(termo: Termo, aoFechar: () -> Unit) {
    val c = Contentor
    val falar = "${termo.titulo}. ${termo.texto}"
    LaunchedEffect(termo) { c.voz.falar(falar) }
    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text(termo.titulo) },
        text = { Text(termo.texto, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            TextButton(onClick = aoFechar, modifier = Modifier.heightIn(min = 56.dp)) {
                Text("Percebi", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = { c.voz.falar(falar) }, modifier = Modifier.heightIn(min = 56.dp)) {
                Text("Ouvir", style = MaterialTheme.typography.labelLarge)
            }
        },
    )
}

// Procura sem distinguir maiúsculas e só palavras inteiras, começando pelos termos mais longos.
fun anotarTermos(texto: String, termos: List<Termo>): AnnotatedString {
    data class Marca(val inicio: Int, val fim: Int, val termo: Termo)

    val marcas = mutableListOf<Marca>()
    val minusculo = texto.lowercase()
    for (t in termos.sortedByDescending { it.titulo.length }) {
        val procura = t.titulo.lowercase()
        if (procura.isBlank()) continue
        var i = minusculo.indexOf(procura)
        while (i >= 0) {
            val fim = i + procura.length
            val antesOk = i == 0 || !minusculo[i - 1].isLetter()
            val depoisOk = fim >= minusculo.length || !minusculo[fim].isLetter()
            val sobrepoe = marcas.any { i < it.fim && fim > it.inicio }
            if (antesOk && depoisOk && !sobrepoe) marcas += Marca(i, fim, t)
            i = minusculo.indexOf(procura, fim)
        }
    }
    marcas.sortBy { it.inicio }

    return buildAnnotatedString {
        var pos = 0
        for (m in marcas) {
            append(texto.substring(pos, m.inicio))
            pushStringAnnotation(ETIQUETA_TERMO, m.termo.id.toString())
            pushStyle(SpanStyle(color = Cores.Roxo, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline))
            append(texto.substring(m.inicio, m.fim))
            pop()
            pop()
            pos = m.fim
        }
        append(texto.substring(pos))
    }
}
 
