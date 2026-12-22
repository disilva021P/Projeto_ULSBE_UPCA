package pt.ipca.cuidas.ui.backoffice.components

import androidx.compose.runtime.Composable
import pt.ipca.cuidas.ui.components.CampoTexto
import pt.ipca.cuidas.ui.components.CartaoSecao
import pt.ipca.cuidas.ui.components.OpcaoEscolha

// Respostas de uma pergunta de compreensão, com a escolha da resposta certa (só uma).
@Composable
fun CamposOpcoes(f: FormularioVersao) {
    CartaoSecao("Respostas (marque a certa)") {
        f.opcoes.forEachIndexed { i, texto ->
            CampoTexto(texto, { f.opcoes[i] = it }, "Resposta ${i + 1}")
            OpcaoEscolha("Esta é a certa", escolhido = f.indiceCorreta == i) { f.indiceCorreta = i }
        }
        CampoTexto(f.explicacao, { f.explicacao = it }, "Explicação simplificada para quem erra", linhas = 3)
    }
}
