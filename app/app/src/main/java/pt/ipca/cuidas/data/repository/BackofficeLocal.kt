// Regras de edição, aprovação e publicação dos conteúdos (RF20 a RF23), feitas no próprio telemóvel com o Room.
// São as mesmas regras do backoffice web: rascunho, envio para aprovação, aprovação por outro profissional,
// histórico de versões, reposição de versões antigas, retirar e reativar conteúdos.
package pt.ipca.cuidas.data.repository

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.Callable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import pt.ipca.cuidas.data.local.CuidasBd
import pt.ipca.cuidas.data.local.entidades.ConteudoEntidade
import pt.ipca.cuidas.data.local.entidades.ProfissionalEntidade
import pt.ipca.cuidas.data.local.entidades.VersaoEntidade
import pt.ipca.cuidas.models.backoffice.ConteudoDetalhe
import pt.ipca.cuidas.models.backoffice.ESTADOS
import pt.ipca.cuidas.models.backoffice.ESTADOS_ABERTOS
import pt.ipca.cuidas.models.backoffice.Ligacao
import pt.ipca.cuidas.models.backoffice.LinhaConteudo
import pt.ipca.cuidas.models.backoffice.MODULOS
import pt.ipca.cuidas.models.backoffice.OpcaoResposta
import pt.ipca.cuidas.models.backoffice.PassoVersao
import pt.ipca.cuidas.models.backoffice.Pendente
import pt.ipca.cuidas.models.backoffice.ResumoBackoffice
import pt.ipca.cuidas.models.backoffice.Revisao
import pt.ipca.cuidas.models.backoffice.TIPOS
import pt.ipca.cuidas.models.backoffice.Versao
import pt.ipca.cuidas.models.backoffice.VersaoCurta
import pt.ipca.cuidas.models.backoffice.nome
import pt.ipca.cuidas.models.backoffice.perfilPodeAprovar
import pt.ipca.cuidas.models.backoffice.perfilPodeEditar
import pt.ipca.cuidas.objetos
import pt.ipca.cuidas.textoOuNulo
import pt.ipca.cuidas.utils.SitesOficiais

// Erro de uma regra do backoffice, com uma frase pronta a mostrar ao profissional.
class RegraNegocio(mensagem: String) : Exception(mensagem)

private val DATA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

class BackofficeLocal(
    private val bd: CuidasBd,
    private val conteudosApp: ConteudoRepositorio,
    private val indicadoresApp: IndicadoresRepositorio,
    private val atual: () -> ProfissionalEntidade?,
) {

    private val dao = bd.backofficeDao()

    // Corre o bloco fora da thread principal, depois de garantir que os conteúdos iniciais já estão nas tabelas.
    private suspend fun <T> noSqlite(bloco: () -> T): T = withContext(Dispatchers.IO) {
        conteudosApp.garantirPacoteInicial()
        bloco()
    }

    // Corre o bloco numa transação: ou grava tudo ou nada.
    private fun <T> emTransacao(bloco: () -> T): T = bd.runInTransaction(Callable { bloco() })

    private fun profissional(): ProfissionalEntidade = atual() ?: throw RegraNegocio("Sessão terminada. Entre outra vez.")

    // Contagens para o painel.
    suspend fun resumo() = noSqlite {
        ResumoBackoffice(
            publicados = dao.publicados().size.toLong(),
            pendentes = dao.contarPorEstado("PENDENTE"),
            rascunhos = dao.contarPorEstado("RASCUNHO") + dao.contarPorEstado("REJEITADA"),
        )
    }

    // Conteúdos de um tipo (ou todos) com a versão publicada e a em curso.
    suspend fun conteudos(tipo: String?): List<LinhaConteudo> = noSqlite {
        (if (tipo == null) dao.conteudos() else dao.conteudosDoTipo(tipo)).map { linha(it) }
    }

    suspend fun conteudo(id: Long): ConteudoDetalhe = noSqlite {
        val c = obterConteudo(id)
        ConteudoDetalhe(
            resumo = linha(c),
            publicada = c.versaoPublicadaId?.let { dao.versao(it) }?.let { versao(it) },
            emCurso = dao.versaoAberta(c.id)?.let { versao(it) },
            historico = dao.historico(c.id).map { curta(it) },
        )
    }

    suspend fun versao(id: Long): Versao = noSqlite { versao(obterVersao(id)) }

    // Cria um conteúdo novo com a primeira versão em rascunho.
    suspend fun criar(json: String): Versao = noSqlite {
        val autor = exigirEditor()
        val dados = lerDadosVersao(JSONObject(json))
        exigirTitulo(dados)
        emTransacao {
            val conteudoId = dao.inserirConteudo(ConteudoEntidade(tipo = dados.tipo, modulo = dados.modulo))
            val id = dao.inserirVersao(
                dados.aplicarEm(VersaoEntidade(conteudoId = conteudoId, numero = 1, autorId = autor.id), artigoDe(dados))
            )
            versao(obterVersao(id))
        }
    }

    // Devolve a versão aberta do conteúdo ou cria uma nova a partir da última.
    suspend fun editar(conteudoId: Long): Versao = noSqlite {
        val autor = exigirEditor()
        emTransacao {
            val conteudo = obterConteudo(conteudoId)
            val aberta = dao.versaoAberta(conteudo.id)
            if (aberta != null) return@emTransacao versao(aberta)
            // Sem versão aberta, parte-se da última para o histórico ficar completo.
            val base = dao.historico(conteudo.id).firstOrNull() ?: throw RegraNegocio("O conteúdo não tem versões.")
            val id = dao.inserirVersao(copiar(base, base.numero + 1, autor.id).copy(estado = "RASCUNHO"))
            versao(obterVersao(id))
        }
    }

    // Guarda as alterações de uma versão em rascunho ou rejeitada.
    suspend fun guardar(versaoId: Long, json: String): Versao = noSqlite {
        exigirEditor()
        emTransacao {
            val v = obterVersao(versaoId)
            val conteudo = obterConteudo(v.conteudoId)
            // O tipo de um conteúdo não muda depois de criado; vale sempre o que está guardado.
            val dados = lerDadosVersao(JSONObject(json)).copy(tipo = conteudo.tipo)
            exigirTitulo(dados)
            if (v.estado != "RASCUNHO" && v.estado != "REJEITADA") {
                throw RegraNegocio("Só é possível alterar versões em rascunho ou rejeitadas.")
            }
            dao.atualizarConteudo(conteudo.copy(modulo = dados.modulo))
            dao.atualizarVersao(dados.aplicarEm(v, artigoDe(dados)).copy(estado = "RASCUNHO"))
            versao(obterVersao(versaoId))
        }
    }

    // Valida a versão e envia-a para aprovação.
    suspend fun submeter(versaoId: Long): Versao = noSqlite {
        exigirEditor()
        emTransacao {
            val v = obterVersao(versaoId)
            if (v.estado != "RASCUNHO") throw RegraNegocio("Só é possível submeter versões em rascunho.")
            val erros = validarCompleta(v, obterConteudo(v.conteudoId).tipo)
            if (erros.isNotEmpty()) throw RegraNegocio("Não foi possível submeter: " + erros.joinToString(" "))
            dao.atualizarVersao(v.copy(estado = "PENDENTE", submetidaEm = System.currentTimeMillis()))
            versao(obterVersao(versaoId))
        }
    }

    // Versões à espera de aprovação, pela ordem em que foram submetidas.
    suspend fun pendentes(): List<Pendente> = noSqlite {
        dao.pendentes().map { v ->
            Pendente(
                versaoId = v.id,
                tipoNome = TIPOS.nome(obterConteudo(v.conteudoId).tipo),
                titulo = v.titulo,
                numero = v.numero,
                autor = nomeDe(v.autorId),
                submetidaEm = v.submetidaEm?.let { dataHora(it) },
            )
        }
    }

    // A versão nova ao lado da que está publicada.
    suspend fun revisao(versaoId: Long): Revisao = noSqlite {
        val v = obterVersao(versaoId)
        val publicada = obterConteudo(v.conteudoId).versaoPublicadaId?.let { dao.versao(it) }
        Revisao(versao(v), publicada?.let { versao(it) })
    }

    // Aprova a versão e publica-a no lugar da anterior.
    suspend fun aprovar(versaoId: Long) {
        noSqlite {
            val revisor = exigirAprovador()
            emTransacao {
                val v = obterVersao(versaoId)
                if (v.estado != "PENDENTE") throw RegraNegocio("Só é possível aprovar versões a aguardar aprovação.")
                // Regra dos quatro olhos: quem escreve não aprova.
                if (v.autorId == revisor.id) {
                    throw RegraNegocio("Não pode aprovar uma versão escrita por si. Tem de ser outro profissional.")
                }
                publicar(v, revisor)
            }
        }
        conteudosApp.mudou()
    }

    // Rejeita a versão; o comentário é obrigatório.
    suspend fun rejeitar(versaoId: Long, comentario: String) {
        noSqlite {
            val revisor = exigirAprovador()
            if (comentario.isBlank()) throw RegraNegocio("Escreva um comentário a explicar o que deve ser corrigido.")
            val v = obterVersao(versaoId)
            if (v.estado != "PENDENTE") throw RegraNegocio("Só é possível rejeitar versões a aguardar aprovação.")
            dao.atualizarVersao(
                v.copy(estado = "REJEITADA", revisorId = revisor.id, revistaEm = System.currentTimeMillis(), comentario = comentario.trim())
            )
        }
    }

    // Publica de novo uma versão substituída, como versão nova.
    suspend fun repor(versaoId: Long): Versao {
        val v = noSqlite {
            val revisor = exigirAprovador()
            emTransacao {
                val antiga = obterVersao(versaoId)
                if (antiga.estado != "SUBSTITUIDA") {
                    throw RegraNegocio("Só é possível repor versões que já foram publicadas e substituídas.")
                }
                val ultimo = dao.historico(antiga.conteudoId).firstOrNull()?.numero ?: 0
                val nova = copiar(antiga, ultimo + 1, revisor.id).copy(
                    submetidaEm = System.currentTimeMillis(),
                    comentario = "Reposição da versão ${antiga.numero}.",
                )
                val id = dao.inserirVersao(nova)
                publicar(obterVersao(id), revisor)
                versao(obterVersao(id))
            }
        }
        conteudosApp.mudou()
        return v
    }

    // Retira o conteúdo da aplicação sem apagar o histórico.
    suspend fun retirar(conteudoId: Long) = mudarAtivo(conteudoId, false)

    // Volta a pôr na aplicação um conteúdo retirado.
    suspend fun reativar(conteudoId: Long) = mudarAtivo(conteudoId, true)

    private suspend fun mudarAtivo(conteudoId: Long, ativo: Boolean) {
        noSqlite {
            exigirAprovador()
            dao.atualizarConteudo(obterConteudo(conteudoId).copy(ativo = ativo))
        }
        conteudosApp.mudou()
    }

    // Marca a versão como publicada e a anterior como substituída.
    private fun publicar(v: VersaoEntidade, revisor: ProfissionalEntidade) {
        val conteudo = obterConteudo(v.conteudoId)
        val anterior = conteudo.versaoPublicadaId?.let { dao.versao(it) }
        if (anterior != null && anterior.id != v.id) dao.atualizarVersao(anterior.copy(estado = "SUBSTITUIDA"))
        dao.atualizarVersao(v.copy(estado = "APROVADA", revisorId = revisor.id, revistaEm = System.currentTimeMillis()))
        dao.atualizarConteudo(conteudo.copy(versaoPublicadaId = v.id, ativo = true))
    }

    // Lista o que falta para a versão poder ser publicada.
    private fun validarCompleta(v: VersaoEntidade, tipo: String): List<String> {
        val erros = mutableListOf<String>()
        if (v.titulo.isNullOrBlank()) erros += "Falta o título."
        if (v.fonte.isNullOrBlank()) erros += "Falta a fonte oficial."
        if (v.dataRevisao == null) erros += "Falta a data de revisão."
        when (tipo) {
            "ARTIGO", "TERMO" -> {
                if (v.texto.isNullOrBlank()) erros += "Falta o texto."
                ligacoesDe(v).filterNot { SitesOficiais.permitido(it.url) }.forEach {
                    erros += "A ligação ${it.url} não é de um site oficial português (HTTPS em gov.pt, min-saude.pt, dgs.pt, infarmed.pt)."
                }
            }
            "PERGUNTA" -> {
                val opcoes = opcoesDe(v)
                if (opcoes.size < 2) erros += "A pergunta precisa de pelo menos duas respostas."
                if (opcoes.count { it.correta } != 1) erros += "Marque exatamente uma resposta certa."
                if (v.explicacao.isNullOrBlank()) erros += "Falta a explicação simplificada para quem erra."
                if (v.artigoId == null) erros += "Escolha o artigo a que a pergunta pertence."
            }
            "PERCURSO" -> validarPercurso(passosDe(v), erros)
            "SINAL" -> {
                if (v.texto.isNullOrBlank()) erros += "Falta a descrição do sinal."
                if (v.destino != "LIGAR_SNS24" && v.destino != "LIGAR_112") {
                    erros += "Indique se o sinal leva a ligar para o SNS 24 ou para o 112."
                }
            }
        }
        return erros
    }

    // RNF09: todos os caminhos do percurso têm de acabar num destino.
    private fun validarPercurso(passos: List<PassoVersao>, erros: MutableList<String>) {
        if (passos.isEmpty()) {
            erros += "O percurso precisa de pelo menos uma pergunta."
            return
        }
        passos.forEachIndexed { i, p ->
            if (i == passos.lastIndex && (p.acaoSim == "SEGUINTE" || p.acaoNao == "SEGUINTE")) {
                erros += "A última pergunta tem de terminar num destino (casa, SNS 24 ou 112) nas duas respostas."
            }
            if (p.acaoSim == "FICAR_EM_CASA" && p.instrucaoSim.isNullOrBlank()) {
                erros += "Pergunta ${i + 1}: falta a instrução para ficar em casa (resposta Sim)."
            }
            if (p.acaoNao == "FICAR_EM_CASA" && p.instrucaoNao.isNullOrBlank()) {
                erros += "Pergunta ${i + 1}: falta a instrução para ficar em casa (resposta Não)."
            }
        }
    }

    // Só as perguntas pertencem a um artigo; nos outros tipos o campo é ignorado.
    private fun artigoDe(dados: DadosVersao): Long? {
        if (dados.tipo != "PERGUNTA" || dados.artigoId == null) return null
        val artigo = obterConteudo(dados.artigoId)
        if (artigo.tipo != "ARTIGO") throw RegraNegocio("A pergunta tem de pertencer a um artigo.")
        return artigo.id
    }

    // Cópia da versão com outro número e autor, para editar ou repor.
    private fun copiar(v: VersaoEntidade, numero: Int, autorId: Long) = VersaoEntidade(
        conteudoId = v.conteudoId,
        numero = numero,
        titulo = v.titulo,
        texto = v.texto,
        explicacao = v.explicacao,
        pictograma = v.pictograma,
        destino = v.destino,
        artigoId = v.artigoId,
        fonte = v.fonte,
        dataRevisao = v.dataRevisao,
        opcoes = v.opcoes,
        passos = v.passos,
        ligacoes = v.ligacoes,
        autorId = autorId,
    )

    // Conversões das tabelas para os modelos dos ecrãs.
    private fun curta(v: VersaoEntidade) = VersaoCurta(v.id, v.numero, v.estado, ESTADOS.nome(v.estado))

    private fun linha(c: ConteudoEntidade): LinhaConteudo {
        val publicada = c.versaoPublicadaId?.let { dao.versao(it) }
        val emCurso = dao.versaoAberta(c.id)
        return LinhaConteudo(
            id = c.id,
            tipo = c.tipo,
            tipoNome = TIPOS.nome(c.tipo),
            moduloNome = MODULOS.nome(c.modulo),
            titulo = emCurso?.titulo ?: publicada?.titulo ?: "(sem título)",
            ativo = c.ativo,
            publicada = publicada?.let { curta(it) },
            emCurso = emCurso?.let { curta(it) },
        )
    }

    private fun versao(v: VersaoEntidade): Versao {
        val c = obterConteudo(v.conteudoId)
        val artigo = v.artigoId?.let { dao.conteudo(it) }
        return Versao(
            id = v.id,
            conteudoId = c.id,
            numero = v.numero,
            estado = v.estado,
            estadoNome = ESTADOS.nome(v.estado),
            tipo = c.tipo,
            tipoNome = TIPOS.nome(c.tipo),
            modulo = c.modulo,
            moduloNome = MODULOS.nome(c.modulo),
            titulo = v.titulo,
            texto = v.texto,
            explicacao = v.explicacao,
            destino = v.destino,
            artigoId = v.artigoId,
            artigoTitulo = artigo?.versaoPublicadaId?.let { dao.versao(it) }?.titulo,
            fonte = v.fonte,
            dataRevisao = v.dataRevisao,
            opcoes = opcoesDe(v),
            passos = passosDe(v),
            ligacoes = ligacoesDe(v),
            autor = nomeDe(v.autorId),
            revisor = nomeDe(v.revisorId),
            comentario = v.comentario,
            emFalta = if (v.estado in ESTADOS_ABERTOS) validarCompleta(v, c.tipo) else emptyList(),
        )
    }

    private fun opcoesDe(v: VersaoEntidade) =
        JSONArray(v.opcoes).objetos().map { OpcaoResposta(it.optString("texto"), it.optBoolean("correta", false)) }

    private fun passosDe(v: VersaoEntidade) = JSONArray(v.passos).objetos().map {
        PassoVersao(
            it.optString("pergunta"), it.optString("acaoSim", "SEGUINTE"), it.textoOuNulo("instrucaoSim"),
            it.optString("acaoNao", "SEGUINTE"), it.textoOuNulo("instrucaoNao"),
        )
    }

    private fun ligacoesDe(v: VersaoEntidade) = JSONArray(v.ligacoes).objetos().map { Ligacao(it.optString("titulo"), it.optString("url")) }

    private fun nomeDe(profissionalId: Long?): String? = profissionalId?.let { dao.profissional(it) }?.nome

    private fun dataHora(milis: Long): String = Instant.ofEpochMilli(milis).atZone(ZoneId.systemDefault()).format(DATA_HORA)

    private fun obterConteudo(id: Long) = dao.conteudo(id) ?: throw RegraNegocio("O conteúdo não existe.")

    private fun obterVersao(id: Long) = dao.versao(id) ?: throw RegraNegocio("A versão não existe.")

    // Garantias de perfil; falham com uma mensagem para mostrar.
    private fun exigirEditor(): ProfissionalEntidade = profissional().also {
        if (!perfilPodeEditar(it.perfil)) throw RegraNegocio("Só um editor pode alterar conteúdos.")
    }

    private fun exigirAprovador(): ProfissionalEntidade = profissional().also {
        if (!perfilPodeAprovar(it.perfil)) throw RegraNegocio("Só um aprovador pode tomar esta decisão.")
    }

    private fun exigirTitulo(dados: DadosVersao) {
        if (dados.titulo == null) throw RegraNegocio("O título é obrigatório.")
    }
}
