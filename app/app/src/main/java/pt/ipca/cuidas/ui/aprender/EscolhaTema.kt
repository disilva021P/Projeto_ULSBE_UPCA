package pt.ipca.cuidas.ui.aprender

import androidx.compose.runtime.Composable
import pt.ipca.cuidas.ui.components.OpcaoEscolha

// Temas do Aprender, um por linha, uns por baixo dos outros. O escolhido fica destacado.
@Composable
fun EscolhaTema(temas: List<String>, selecionado: Int, aoEscolher: (Int) -> Unit) {
    temas.forEachIndexed { i, tema ->
        OpcaoEscolha(tema, escolhido = i == selecionado) { aoEscolher(i) }
    }
}
 
