package pt.ipca.cuidas.ui.backoffice.components

import androidx.compose.runtime.Composable
import pt.ipca.cuidas.models.backoffice.OpcaoLista
import pt.ipca.cuidas.ui.components.EscolhaLista
import pt.ipca.cuidas.ui.components.OpcaoSuspensa

// Escolha de um valor de uma lista do backoffice (tipo, módulo, ação), numa lista suspensa.
@Composable
fun EscolhaOpcao(rotulo: String, opcoes: List<OpcaoLista>, atual: String?, aoEscolher: (String) -> Unit) {
    EscolhaLista(rotulo, opcoes.map { OpcaoSuspensa(it.valor, it.nome) }, atual, aoEscolher = aoEscolher)
}
