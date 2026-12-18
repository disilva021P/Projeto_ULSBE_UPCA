package pt.ipca.cuidas.ui.medicamentos.form

import androidx.compose.runtime.Composable
import pt.ipca.cuidas.models.ParaQueServe
import pt.ipca.cuidas.ui.components.EscolhaLista
import pt.ipca.cuidas.ui.components.OpcaoSuspensa

// Escolha de para que serve o medicamento, numa lista suspensa.
@Composable
fun EscolhaParaQueServe(atual: String, aoEscolher: (String) -> Unit) {
    EscolhaLista(
        rotulo = "Para que serve",
        opcoes = ParaQueServe.OPCOES.map { OpcaoSuspensa(it.chave, it.nome) },
        atual = atual.ifBlank { null },
        aoEscolher = aoEscolher,
    )
}
