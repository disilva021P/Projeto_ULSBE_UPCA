// Barra de navegação de baixo (bottom navigation) com os ecrãs base da app.
package pt.ipca.cuidas.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.ui.theme.Cores
import pt.ipca.cuidas.ui.theme.CuidasTheme

// Um separador da barra: a rota, o texto e o ícone. Tudo val (imutável).
data class ItemBarra(val rota: String, val rotulo: String, val icone: ImageVector)

// Lista fixa dos separadores: em vez de um when por ecrã, a barra percorre esta lista.
val ITENS_BARRA = listOf(
    ItemBarra(Screen.Home.route, "Início", Icones.Casa),
    ItemBarra(Screen.Medicamentos.route, "Medicação", Icones.Medicamento),
    ItemBarra(Screen.Aprender.route, "Aprender", Icones.Livro),
)

// Ecrãs base: os da barra de baixo. Nos outros (detalhe, formulários, ...) a barra esconde-se e aparece o voltar.
fun isBaseScreen(rota: String?): Boolean = ITENS_BARRA.any { it.rota == rota }

// Desenha a barra; o que acontece ao tocar chega de fora como função (aoEscolher).
@Composable
fun BarraNavegacao(selecionado: Int, aoEscolher: (Int, ItemBarra) -> Unit) {
    NavigationBar(containerColor = Cores.Superficie) {
        ITENS_BARRA.forEachIndexed { indice, item ->
            NavigationBarItem(
                selected = indice == selecionado,
                onClick = { aoEscolher(indice, item) },
                icon = { Icon(item.icone, contentDescription = null) },
                label = { Text(item.rotulo, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Cores.DestaqueEscuro,
                    selectedTextColor = Cores.DestaqueEscuro,
                    indicatorColor = Cores.DestaqueClaro,
                ),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BarraNavegacaoPreview() {
    CuidasTheme {
        BarraNavegacao(selecionado = 0) { _, _ -> }
    }
}
