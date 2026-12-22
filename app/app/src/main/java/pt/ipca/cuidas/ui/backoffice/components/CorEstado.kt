package pt.ipca.cuidas.ui.backoffice.components

import androidx.compose.ui.graphics.Color
import pt.ipca.cuidas.ui.theme.Cores

// Contorno do cartão de uma versão: azul se ainda está em curso (rascunho ou a aguardar),
// vermelho se foi rejeitada (é um alerta) e cinzento nos outros casos. A app só usa uma cor.
fun corEstado(estado: String?): Color = when (estado) {
    "PENDENTE", "RASCUNHO" -> Cores.Destaque
    "REJEITADA" -> Cores.Perigo
    else -> Cores.Linha
}
