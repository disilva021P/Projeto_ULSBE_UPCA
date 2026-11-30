// Conteúdos aprovados pela ULSBE, tal como a aplicação os usa.
package pt.ipca.cuidas.models

import org.json.JSONObject
import pt.ipca.cuidas.objetos
import pt.ipca.cuidas.textoOuNulo
import pt.ipca.cuidas.utils.SitesOficiais

data class LigacaoOficial(val titulo: String, val url: String)

data class Artigo(
    val id: Long,
    val modulo: String,
    val moduloNome: String,
    val titulo: String,
    val texto: String,
    val fonte: String?,
    val dataRevisao: String?,
    val ligacoes: List<LigacaoOficial>,
) {
    companion object {
        fun fromJson(id: Long, o: JSONObject) = Artigo(
            id = id,
            modulo = o.optString("modulo", "GERAL"),
            moduloNome = o.optString("moduloNome", "Geral"),
            titulo = o.getString("titulo"),
            texto = o.optString("texto", ""),
            fonte = o.textoOuNulo("fonte"),
            dataRevisao = o.textoOuNulo("dataRevisao"),
            // Volta a validar aqui: um conteúdo antigo ou adulterado não abre sites fora da lista.
            ligacoes = o.optJSONArray("ligacoes").objetos()
                .map { LigacaoOficial(it.optString("titulo").trim(), it.optString("url").trim()) }
                .filter { it.titulo.isNotEmpty() && SitesOficiais.permitido(it.url) },
        )
    }
}

data class Opcao(val texto: String, val correta: Boolean)

data class Pergunta(
    val id: Long,
    val modulo: String,
    val moduloNome: String,
    val titulo: String,
    val explicacao: String,
    val opcoes: List<Opcao>,
    val artigoId: Long?,
) {
    companion object {
        fun fromJson(id: Long, o: JSONObject) = Pergunta(
            id = id,
            modulo = o.optString("modulo", "GERAL"),
            moduloNome = o.optString("moduloNome", "Geral"),
            titulo = o.getString("titulo"),
            explicacao = o.optString("explicacao", ""),
            opcoes = o.optJSONArray("opcoes").objetos().map { Opcao(it.getString("texto"), it.optBoolean("correta", false)) },
            artigoId = if (o.isNull("artigoId")) null else o.optLong("artigoId"),
        )
    }
}

data class Termo(val id: Long, val titulo: String, val texto: String) {
    companion object {
        fun fromJson(id: Long, o: JSONObject) = Termo(id, o.getString("titulo"), o.optString("texto", ""))
    }
}

enum class Acao {
    SEGUINTE, FICAR_EM_CASA, LIGAR_SNS24, LIGAR_112;

    companion object {
        fun de(texto: String?): Acao = entries.firstOrNull { it.name == texto } ?: SEGUINTE
    }
}

data class Passo(
    val pergunta: String,
    val acaoSim: Acao,
    val instrucaoSim: String?,
    val acaoNao: Acao,
    val instrucaoNao: String?,
)

data class Percurso(val id: Long, val titulo: String, val texto: String?, val passos: List<Passo>) {
    companion object {
        fun fromJson(id: Long, o: JSONObject) = Percurso(
            id = id,
            titulo = o.getString("titulo"),
            texto = o.textoOuNulo("texto"),
            passos = o.optJSONArray("passos").objetos().map {
                Passo(
                    pergunta = it.getString("pergunta"),
                    acaoSim = Acao.de(it.optString("acaoSim")),
                    instrucaoSim = it.textoOuNulo("instrucaoSim"),
                    acaoNao = Acao.de(it.optString("acaoNao")),
                    instrucaoNao = it.textoOuNulo("instrucaoNao"),
                )
            },
        )
    }
}

data class Sinal(val id: Long, val titulo: String, val texto: String, val destino: Acao) {
    companion object {
        // Um sinal de alerta nunca manda ficar em casa: se o destino não for o 112, é o SNS 24.
        fun fromJson(id: Long, o: JSONObject) = Sinal(
            id = id,
            titulo = o.getString("titulo"),
            texto = o.optString("texto", ""),
            destino = if (Acao.de(o.optString("destino")) == Acao.LIGAR_112) Acao.LIGAR_112 else Acao.LIGAR_SNS24,
        )
    }
}

enum class TipoConteudo { ARTIGO, PERGUNTA, TERMO, PERCURSO, SINAL }

// Um item tal como vem do backoffice e fica guardado no SQLite: os dados são o JSON do conteúdo.
data class ItemConteudo(val id: Long, val tipo: String, val versao: Long, val dados: String) {
    companion object {
        fun fromJson(o: JSONObject) = ItemConteudo(
            id = o.getLong("id"),
            tipo = o.getString("tipo"),
            versao = o.optLong("versao", 0),
            dados = o.getJSONObject("dados").toString(),
        )
    }
}

// Conjunto dos conteúdos guardados no telemóvel, separados por tipo.
data class Conteudos(
    val artigos: List<Artigo> = emptyList(),
    val perguntas: List<Pergunta> = emptyList(),
    val termos: List<Termo> = emptyList(),
    val percursos: List<Percurso> = emptyList(),
    val sinais: List<Sinal> = emptyList(),
) {
    companion object {
        // Separa os itens do pacote por tipo de conteúdo.
        fun de(itens: List<ItemConteudo>): Conteudos {
            val artigos = mutableListOf<Artigo>()
            val perguntas = mutableListOf<Pergunta>()
            val termos = mutableListOf<Termo>()
            val percursos = mutableListOf<Percurso>()
            val sinais = mutableListOf<Sinal>()
            for (item in itens.sortedBy { it.id }) {
                // Um item com dados inválidos é ignorado em vez de impedir a leitura dos outros.
                runCatching {
                    val o = JSONObject(item.dados)
                    when (item.tipo) {
                        TipoConteudo.ARTIGO.name -> artigos += Artigo.fromJson(item.id, o)
                        TipoConteudo.PERGUNTA.name -> perguntas += Pergunta.fromJson(item.id, o)
                        TipoConteudo.TERMO.name -> termos += Termo.fromJson(item.id, o)
                        TipoConteudo.PERCURSO.name -> percursos += Percurso.fromJson(item.id, o)
                        TipoConteudo.SINAL.name -> sinais += Sinal.fromJson(item.id, o)
                    }
                }
            }
            return Conteudos(artigos, perguntas, termos, percursos, sinais)
        }
    }
}
 
