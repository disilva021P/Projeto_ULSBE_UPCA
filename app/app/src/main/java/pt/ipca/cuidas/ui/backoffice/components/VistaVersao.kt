package pt.ipca.cuidas.ui.backoffice.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import pt.ipca.cuidas.models.Artigo
import pt.ipca.cuidas.models.backoffice.Listas
import pt.ipca.cuidas.models.backoffice.Versao
import pt.ipca.cuidas.ui.components.Cartao
import pt.ipca.cuidas.ui.theme.Cores

// Pré-visualização de uma versão, só de leitura, como aparece na aplicação.
@Composable
fun VistaVersao(cabecalho: String, v: Versao, listas: Listas?) {
    Cartao(contorno = corEstado(v.estado), fundo = Cores.Campo) {
        Text("$cabecalho · versão ${v.numero} · ${v.estadoNome}", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
        Text(v.titulo ?: "(sem título)", style = MaterialTheme.typography.titleLarge)
        Text(v.moduloNome, style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
        v.artigoTitulo?.let { Text("Artigo: $it", style = MaterialTheme.typography.bodyMedium, color = Cores.DestaqueEscuro) }
        v.texto?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
        v.opcoes.forEachIndexed { i, o ->
            Text("${i + 1}. ${o.texto}" + if (o.correta) "  (certa)" else "", style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (o.correta) FontWeight.Bold else FontWeight.Normal)
        }
        v.explicacao?.let { Text("Explicação: $it", style = MaterialTheme.typography.bodyLarge) }
        v.passos.forEachIndexed { i, p ->
            Text("${i + 1}. ${p.pergunta}", style = MaterialTheme.typography.titleMedium)
            Text("Sim: ${listas?.nomeAcao(p.acaoSim) ?: p.acaoSim}" + (p.instrucaoSim?.let { ". $it" } ?: ""), style = MaterialTheme.typography.bodyMedium)
            Text("Não: ${listas?.nomeAcao(p.acaoNao) ?: p.acaoNao}" + (p.instrucaoNao?.let { ". $it" } ?: ""), style = MaterialTheme.typography.bodyMedium)
        }
        v.destino?.let { Text("Destino: ${listas?.nomeAcao(it) ?: it}", style = MaterialTheme.typography.bodyLarge) }
        v.ligacoes.forEach { Text("${it.titulo}: ${it.url}", style = MaterialTheme.typography.bodyMedium, color = Cores.DestaqueEscuro) }
        val origem = listOfNotNull(v.fonte?.let { "Fonte: $it" }, v.dataRevisao?.let { "revisto em $it" }, v.autor?.let { "autor: $it" },
            v.revisor?.let { "revisor: $it" })
        if (origem.isNotEmpty()) Text(origem.joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
        v.comentario?.let { Text("Comentário do aprovador: $it", style = MaterialTheme.typography.bodyLarge, color = Cores.Perigo) }
    }
}
