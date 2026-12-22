package pt.ipca.cuidas.ui.backoffice.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import pt.ipca.cuidas.models.Pergunta
import pt.ipca.cuidas.models.backoffice.OpcaoLista
import pt.ipca.cuidas.ui.components.CampoTexto
import pt.ipca.cuidas.ui.components.Cartao
import pt.ipca.cuidas.ui.components.TituloSecao
import pt.ipca.cuidas.ui.theme.Cores

// Passos de um percurso do dia a dia: pergunta e o que acontece com Sim e com Não.
@Composable
fun CamposPassos(f: FormularioVersao, acoes: List<OpcaoLista>) {
    TituloSecao("Perguntas do percurso")
    Text("A última pergunta tem de terminar num destino nas duas respostas. As perguntas vazias são ignoradas.",
        style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
    f.passos.forEachIndexed { i, p ->
        Cartao {
            CampoTexto(p.pergunta, { p.pergunta = it }, "Pergunta ${i + 1}")
            EscolhaOpcao("Se responder Sim", acoes, p.acaoSim) { p.acaoSim = it }
            if (p.acaoSim == "FICAR_EM_CASA") CampoTexto(p.instrucaoSim, { p.instrucaoSim = it }, "O que fazer em casa")
            EscolhaOpcao("Se responder Não", acoes, p.acaoNao) { p.acaoNao = it }
            if (p.acaoNao == "FICAR_EM_CASA") CampoTexto(p.instrucaoNao, { p.instrucaoNao = it }, "O que fazer em casa")
        }
    }
}
