// Dados mostrados na área profissional da aplicação (conteúdos, versões, aprovações e indicadores).
package pt.ipca.cuidas.models.backoffice

data class Profissional(val nome: String, val email: String, val perfil: String, val podeEditar: Boolean, val podeAprovar: Boolean)

data class OpcaoLista(val valor: String, val nome: String)

data class Listas(val tipos: List<OpcaoLista>, val modulos: List<OpcaoLista>, val acoes: List<OpcaoLista>) {
    fun nomeAcao(valor: String?) = acoes.firstOrNull { it.valor == valor }?.nome ?: valor.orEmpty()
}

data class ResumoBackoffice(val publicados: Long, val pendentes: Long, val rascunhos: Long)

data class VersaoCurta(val id: Long, val numero: Int, val estado: String, val estadoNome: String)

data class LinhaConteudo(
    val id: Long,
    val tipo: String,
    val tipoNome: String,
    val moduloNome: String,
    val titulo: String,
    val ativo: Boolean,
    val publicada: VersaoCurta?,
    val emCurso: VersaoCurta?,
)

data class OpcaoResposta(val texto: String, val correta: Boolean)

data class PassoVersao(val pergunta: String, val acaoSim: String, val instrucaoSim: String?, val acaoNao: String, val instrucaoNao: String?)

data class Ligacao(val titulo: String, val url: String)

data class Versao(
    val id: Long,
    val conteudoId: Long,
    val numero: Int,
    val estado: String,
    val estadoNome: String,
    val tipo: String,
    val tipoNome: String,
    val modulo: String,
    val moduloNome: String,
    val titulo: String?,
    val texto: String?,
    val explicacao: String?,
    val destino: String?,
    val artigoId: Long?,
    val artigoTitulo: String?,
    val fonte: String?,
    val dataRevisao: String?,
    val opcoes: List<OpcaoResposta>,
    val passos: List<PassoVersao>,
    val ligacoes: List<Ligacao>,
    val autor: String?,
    val revisor: String?,
    val comentario: String?,
    val emFalta: List<String>,
)

data class ConteudoDetalhe(val resumo: LinhaConteudo, val publicada: Versao?, val emCurso: Versao?, val historico: List<VersaoCurta>)

data class Pendente(val versaoId: Long, val tipoNome: String, val titulo: String?, val numero: Int, val autor: String?, val submetidaEm: String?)

data class Revisao(val nova: Versao, val publicada: Versao?)

data class Contagem(val nome: String, val total: Long, val visivel: Boolean)

data class LinhaPergunta(val titulo: String, val certas: Long, val certasDepois: Long, val naoPercebeu: Long, val total: Long, val visivel: Boolean)

data class LinhaPercurso(val titulo: String, val casa: Long, val sns24: Long, val inem: Long, val total: Long, val visivel: Boolean)

data class Indicadores(
    val inicio: String,
    val fim: String,
    val minimo: Int,
    val instalacoes: Long,
    val tomasConfirmadas: Long,
    val modulosVistos: Long,
    val modulos: List<Contagem>,
    val perguntas: List<LinhaPergunta>,
    val percursos: List<LinhaPercurso>,
    val satisfacaoMedia: Double?,
    val satisfacaoRespostas: Long,
    val satisfacaoVisivel: Boolean,
    val respostasTotal: Long,
    val percentagemCertas: Long,
)
