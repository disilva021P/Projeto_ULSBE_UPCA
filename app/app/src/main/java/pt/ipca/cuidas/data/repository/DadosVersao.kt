// Dados do formulário de edição de uma versão (o JSON do FormularioVersao), já limpos.
package pt.ipca.cuidas.data.repository

import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject
import pt.ipca.cuidas.data.local.entidades.VersaoEntidade
import pt.ipca.cuidas.models.backoffice.MODULOS
import pt.ipca.cuidas.models.backoffice.TIPOS
import pt.ipca.cuidas.objetos

data class DadosVersao(
    val tipo: String,
    val modulo: String,
    val titulo: String?,
    val texto: String?,
    val explicacao: String?,
    val destino: String?,
    val fonte: String?,
    val dataRevisao: String?,
    val artigoId: Long?,
    val opcoes: JSONArray,
    val passos: JSONArray,
    val ligacoes: JSONArray,
) {

    // Copia o formulário para a versão. O pictograma não está no formulário, por isso fica o que já existia.
    fun aplicarEm(v: VersaoEntidade, artigoId: Long?) = v.copy(
        titulo = titulo,
        texto = texto,
        explicacao = explicacao,
        destino = destino,
        fonte = fonte,
        dataRevisao = dataRevisao,
        artigoId = artigoId,
        opcoes = opcoes.toString(),
        passos = passos.toString(),
        ligacoes = ligacoes.toString(),
    )
}

// Lê o JSON do formulário, ignorando as linhas vazias (o formulário tem sempre linhas fixas).
fun lerDadosVersao(o: JSONObject): DadosVersao {
    val indiceCorreta = if (o.has("indiceCorreta")) o.optInt("indiceCorreta") else null

    val opcoes = JSONArray()
    o.optJSONArray("opcoes").objetos().forEachIndexed { i, opcao ->
        limpar(opcao.optString("texto"))?.let { opcoes.put(JSONObject().put("texto", it).put("correta", i == indiceCorreta)) }
    }

    val passos = JSONArray()
    o.optJSONArray("passos").objetos().forEach { p ->
        val pergunta = limpar(p.optString("pergunta")) ?: return@forEach
        passos.put(
            JSONObject()
                .put("pergunta", pergunta)
                .put("acaoSim", limpar(p.optString("acaoSim")) ?: "SEGUINTE")
                .put("instrucaoSim", limpar(p.optString("instrucaoSim")) ?: "")
                .put("acaoNao", limpar(p.optString("acaoNao")) ?: "SEGUINTE")
                .put("instrucaoNao", limpar(p.optString("instrucaoNao")) ?: "")
        )
    }

    val ligacoes = JSONArray()
    o.optJSONArray("ligacoes").objetos().forEach { l ->
        val url = limpar(l.optString("url")) ?: return@forEach
        ligacoes.put(JSONObject().put("titulo", limpar(l.optString("titulo")) ?: url).put("url", url))
    }

    val data = limpar(o.optString("dataRevisao"))
    if (data != null && runCatching { LocalDate.parse(data) }.isFailure) {
        throw RegraNegocio("A data de revisão não é válida. Use o formato AAAA-MM-DD.")
    }
    val tipo = o.optString("tipo").takeIf { t -> TIPOS.any { it.valor == t } } ?: "ARTIGO"
    val modulo = o.optString("modulo").takeIf { m -> MODULOS.any { it.valor == m } } ?: "GERAL"

    return DadosVersao(
        tipo = tipo,
        modulo = modulo,
        titulo = limpar(o.optString("titulo")),
        texto = limpar(o.optString("texto")),
        explicacao = limpar(o.optString("explicacao")),
        destino = limpar(o.optString("destino")),
        fonte = limpar(o.optString("fonte")),
        dataRevisao = data,
        artigoId = if (o.has("artigoId") && !o.isNull("artigoId")) o.optLong("artigoId") else null,
        opcoes = opcoes,
        passos = passos,
        ligacoes = ligacoes,
    )
}

// Texto sem espaços nas pontas, ou null se ficar vazio.
private fun limpar(s: String?): String? = s?.trim()?.ifEmpty { null }
