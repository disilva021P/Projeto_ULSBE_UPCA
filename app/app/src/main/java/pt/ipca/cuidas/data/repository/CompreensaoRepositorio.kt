// Respostas e dúvidas guardadas só no telemóvel, para levar à consulta e para o cuidador ver.
package pt.ipca.cuidas.data.repository

import java.time.LocalDate
import pt.ipca.cuidas.data.local.CuidasBd
import pt.ipca.cuidas.data.local.entidades.DuvidaEntidade
import pt.ipca.cuidas.data.local.entidades.RespostaEntidade
import pt.ipca.cuidas.models.Duvida
import pt.ipca.cuidas.models.Resultado
import pt.ipca.cuidas.models.ResumoCompreensao

class CompreensaoRepositorio(bd: CuidasBd) {

    private val dao = bd.compreensaoDao()

    // Guarda o resultado de uma pergunta.
    fun registarResultado(perguntaId: Long, resultado: Resultado) {
        dao.inserirResposta(RespostaEntidade(perguntaId = perguntaId, resultado = resultado.name, dia = LocalDate.now().toString()))
    }

    // Não repete a dúvida se já houver uma aberta para a mesma pergunta.
    fun marcarNaoPercebi(perguntaId: Long, tema: String, pergunta: String) {
        if (dao.contarAbertasDaPergunta(perguntaId) > 0) return
        dao.inserirDuvida(DuvidaEntidade(perguntaId = perguntaId, tema = tema, pergunta = pergunta, criadaEm = System.currentTimeMillis()))
    }

    // Dúvidas ainda por resolver, mais recentes primeiro.
    fun duvidasAbertas(): List<Duvida> =
        dao.duvidasAbertas().map { Duvida(it.id, it.perguntaId, it.tema, it.pergunta, it.criadaEm) }

    fun contarDuvidasAbertas(): Int = dao.contarDuvidasAbertas()

    // Marca uma dúvida como resolvida.
    fun marcarResolvida(id: Long) = dao.marcarResolvida(id)

    // Contagem das respostas certas, certas depois da explicação e não percebidas.
    fun resumo(): ResumoCompreensao {
        val contagens = dao.contarRespostas().associate { it.valor to it.total.toInt() }
        return ResumoCompreensao(
            contagens[Resultado.CERTA.name] ?: 0,
            contagens[Resultado.CERTA_DEPOIS_EXPLICACAO.name] ?: 0,
            contagens[Resultado.NAO_PERCEBEU.name] ?: 0,
        )
    }
}
