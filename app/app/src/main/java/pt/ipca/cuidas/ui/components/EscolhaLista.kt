package pt.ipca.cuidas.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import pt.ipca.cuidas.ui.theme.Cores

// Uma opção de uma lista suspensa: `chave` é o que se guarda, `nome` é o que se mostra.
data class OpcaoSuspensa(val chave: String, val nome: String)

// Escolha de um tipo numa lista suspensa, em vez de uma grelha de botões.
// Mostra o nome escolhido num campo só de leitura; ao tocar abre a lista com todas as opções.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EscolhaLista(
    rotulo: String,
    opcoes: List<OpcaoSuspensa>,
    atual: String?,
    modifier: Modifier = Modifier,
    aoEscolher: (String) -> Unit,
) {
    var aberta by remember { mutableStateOf(false) }
    val nomeAtual = opcoes.firstOrNull { it.chave == atual }?.nome ?: "Escolha uma opção"

    ExposedDropdownMenuBox(expanded = aberta, onExpandedChange = { aberta = it }, modifier = modifier) {
        OutlinedTextField(
            value = nomeAtual,
            onValueChange = {},
            readOnly = true,
            label = { Text(rotulo) },
            textStyle = MaterialTheme.typography.titleMedium,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = aberta) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Cores.Campo,
                unfocusedContainerColor = Cores.Campo,
                focusedBorderColor = Cores.DestaqueEscuro,
                unfocusedBorderColor = Cores.LinhaForte,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = aberta, onDismissRequest = { aberta = false }) {
            opcoes.forEach { o ->
                DropdownMenuItem(
                    text = { Text(o.nome, style = MaterialTheme.typography.titleMedium) },
                    onClick = {
                        aberta = false
                        aoEscolher(o.chave)
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}
