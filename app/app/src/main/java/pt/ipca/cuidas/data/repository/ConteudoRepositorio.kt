// Conteúdos aprovados que a aplicação mostra: a versão publicada de cada conteúdo ativo, lida do SQLite (Room).
// Os conteúdos são escritos e aprovados na área profissional, no próprio telemóvel.
package pt.ipca.cuidas.data.repository

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import pt.ipca.cuidas.data.local.CuidasBd
import pt.ipca.cuidas.data.local.EMAIL_APROVADOR
import pt.ipca.cuidas.data.local.EMAIL_EDITOR
import pt.ipca.cuidas.data.local.PacoteInicial
import pt.ipca.cuidas.data.local.entidades.ConteudoEntidade
import pt.ipca.cuidas.data.local.entidades.VersaoEntidade
import pt.ipca.cuidas.models.Conteudos
import pt.ipca.cuidas.models.ItemConteudo
import pt.ipca.cuidas.models.backoffice.MODULOS
import pt.ipca.cuidas.models.backoffice.nome
import pt.ipca.cuidas.models.conteudosDe
import pt.ipca.cuidas.textoOuNulo

class ConteudoRepositorio(private val context: Context, private val bd: CuidasBd) {

    private val dao = bd.backofficeDao()

    // Sobe sempre que um conteúdo é publicado, reposto, retirado ou reativado, para os ecrãs lerem outra vez.
    private val _revisao = MutableStateFlow(0)
    val revisao: StateFlow<Int> = _revisao.asStateFlow()

    // Chamado pela área profissional depois de mudar o que está publicado.
    fun mudou() {
        _revisao.value++
    }

    // Lê sempre os conteúdos diretamente do SQLite.
    private fun conteudos(): Conteudos = carregar()

    // Consultas aos conteúdos (cada uma lê o SQLite).
    fun artigos() = conteudos().artigos
    fun artigo(id: Long) = artigos().firstOrNull { it.id == id }
    fun perguntas() = conteudos().perguntas
    fun perguntasDoArtigo(artigoId: Long) = perguntas().filter { it.artigoId == artigoId }
    fun pergunta(id: Long) = perguntas().firstOrNull { it.id == id }
    fun termos() = conteudos().termos
    fun percursos() = conteudos().percursos
    fun percurso(id: Long) = percursos().firstOrNull { it.id == id }
    fun sinais() = conteudos().sinais

    // Junta cada conteúdo publicado à sua versão e converte-os nos modelos da aplicação.
    private fun carregar(): Conteudos {
        garantirPacoteInicial()
        val publicados = dao.publicados()
        val versoes = dao.versoes(publicados.mapNotNull { it.versaoPublicadaId }).associateBy { it.id }
        val itens = publicados.mapNotNull { c ->
            val v = versoes[c.versaoPublicadaId] ?: return@mapNotNull null
            ItemConteudo(c.id, c.tipo, v.id, dadosDe(c, v).toString())
        }
        return conteudosDe(itens)
    }

    // Dados de um conteúdo publicado no formato que os modelos leem (o mesmo do pacote inicial).
    private fun dadosDe(c: ConteudoEntidade, v: VersaoEntidade): JSONObject {
        val o = JSONObject().put("id", c.id).put("titulo", v.titulo.orEmpty())
        when (c.tipo) {
            "ARTIGO" -> o.put("modulo", c.modulo).put("moduloNome", MODULOS.nome(c.modulo)).put("texto", v.texto)
                .put("pictograma", v.pictograma).put("fonte", v.fonte).put("dataRevisao", v.dataRevisao)
                .put("ligacoes", JSONArray(v.ligacoes))
            "PERGUNTA" -> o.put("artigoId", v.artigoId).put("modulo", c.modulo).put("moduloNome", MODULOS.nome(c.modulo))
                .put("explicacao", v.explicacao).put("opcoes", JSONArray(v.opcoes)).put("fonte", v.fonte)
                .put("dataRevisao", v.dataRevisao)
            "TERMO" -> o.put("texto", v.texto)
            "PERCURSO" -> o.put("texto", v.texto).put("passos", JSONArray(v.passos)).put("fonte", v.fonte)
            "SINAL" -> o.put("texto", v.texto).put("destino", v.destino ?: "LIGAR_SNS24")
        }
        return o
    }

    // Na primeira utilização copia o pacote que vem com a aplicação para as tabelas dos conteúdos,
    // já publicado (escrito pelo editor e aprovado pelo aprovador de demonstração), para tudo funcionar logo.
    @Synchronized
    fun garantirPacoteInicial() {
        if (dao.contarConteudos() > 0) return
        val pacote = runCatching { PacoteInicial.ler(context) }.getOrNull() ?: return
        val editor = dao.profissionalPorEmail(EMAIL_EDITOR)?.id
        val aprovador = dao.profissionalPorEmail(EMAIL_APROVADOR)?.id
        val agora = System.currentTimeMillis()
        bd.runInTransaction(Runnable {
            pacote.itens.forEach { item ->
                val d = JSONObject(item.dados)
                val conteudo = ConteudoEntidade(id = item.id, tipo = item.tipo, modulo = d.optString("modulo", "GERAL"), criadoEm = agora)
                dao.inserirConteudo(conteudo)
                val versaoId = dao.inserirVersao(
                    VersaoEntidade(
                        conteudoId = item.id,
                        numero = 1,
                        estado = "APROVADA",
                        titulo = d.textoOuNulo("titulo"),
                        texto = d.textoOuNulo("texto"),
                        explicacao = d.textoOuNulo("explicacao"),
                        pictograma = d.textoOuNulo("pictograma"),
                        destino = d.textoOuNulo("destino"),
                        artigoId = if (d.isNull("artigoId")) null else d.optLong("artigoId"),
                        fonte = d.textoOuNulo("fonte"),
                        dataRevisao = d.textoOuNulo("dataRevisao"),
                        opcoes = (d.optJSONArray("opcoes") ?: JSONArray()).toString(),
                        passos = (d.optJSONArray("passos") ?: JSONArray()).toString(),
                        ligacoes = (d.optJSONArray("ligacoes") ?: JSONArray()).toString(),
                        autorId = editor,
                        criadaEm = agora,
                        submetidaEm = agora,
                        revisorId = aprovador,
                        revistaEm = agora,
                    )
                )
                dao.atualizarConteudo(conteudo.copy(versaoPublicadaId = versaoId))
            }
        })
    }
}
