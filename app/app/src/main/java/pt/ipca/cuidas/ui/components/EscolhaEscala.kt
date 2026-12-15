package pt.ipca.cuidas.ui.components

import androidx.compose.runtime.Composable
import kotlin.math.abs

private val ESCALAS = listOf(1.0f to "Normal", 1.15f to "Grande", 1.35f to "Enorme")

// Escolha do tamanho da letra numa barra dividida em três.
@Composable
fun EscolhaEscala(atual: Float, aoEscolher: (Float) -> Unit) {
    val escolhida = ESCALAS.firstOrNull { abs(atual - it.first) < 0.01f }?.first
    EscolhaSegmentada(
        opcoes = ESCALAS.map { (valor, nome) -> OpcaoSuspensa(valor.toString(), nome) },
        atual = escolhida?.toString(),
    ) { aoEscolher(it.toFloat()) }
}
