// Um conteúdo na lista do backoffice, com o estado da versão publicada e da versão em curso.
package pt.ipca.cuidas.ui.backoffice.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import pt.ipca.cuidas.models.backoffice.LinhaConteudo
import pt.ipca.cuidas.ui.components.Cartao
import pt.ipca.cuidas.ui.theme.Cores

// Cartão de um conteúdo na lista do backoffice.
@Composable
fun CartaoConteudoBackoffice(c: LinhaConteudo, aoAbrir: () -> Unit) {
    Cartao(
        modifier = Modifier.clickable(role = Role.Button, onClick = aoAbrir),
        contorno = corEstado(c.emCurso?.estado),
        fundo = if (c.ativo) Cores.Campo else Cores.Superficie,
    ) {
        Text(c.titulo, style = MaterialTheme.typography.titleMedium)
        Text("${c.tipoNome} · ${c.moduloNome}", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
        Text(descricaoEstado(c), style = MaterialTheme.typography.bodyMedium)
    }
}

// Texto com o estado da versão publicada e da pendente.
fun descricaoEstado(c: LinhaConteudo): String = listOfNotNull(
    c.publicada?.let { "Publicado (versão ${it.numero})" } ?: "Ainda não publicado",
    c.emCurso?.let { "Em curso: ${it.estadoNome} (versão ${it.numero})" },
    if (!c.ativo) "Retirado da aplicação" else null,
).joinToString(" · ")
