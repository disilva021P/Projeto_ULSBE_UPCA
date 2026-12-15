package pt.ipca.cuidas.ui.aprender

import androidx.compose.runtime.Composable
import pt.ipca.cuidas.ui.components.EscolhaLista
import pt.ipca.cuidas.ui.components.OpcaoSuspensa

// Tema do Aprender, escolhido numa lista suspensa.
@Composable
fun EscolhaTema(temas: List<String>, selecionado: Int, aoEscolher: (Int) -> Unit) {
    EscolhaLista(
        rotulo = "Tema",
        opcoes = temas.mapIndexed { i, tema -> OpcaoSuspensa(i.toString(), tema) },
        atual = selecionado.toString(),
    ) { aoEscolher(it.toInt()) }
}
