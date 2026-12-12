// Conteúdos aprovados guardados em SQLite (Room), item a item, com a versão de cada um.
package pt.ipca.cuidas.data.repository

import android.content.Context
import pt.ipca.cuidas.data.local.CuidasBd
import pt.ipca.cuidas.data.local.PacoteInicial
import pt.ipca.cuidas.data.local.entidades.ConteudoEntidade
import pt.ipca.cuidas.models.Conteudos
import pt.ipca.cuidas.models.ItemConteudo

class ConteudoRepositorio(private val context: Context, bd: CuidasBd) {

    private val dao = bd.conteudoDao()

    // Lê sempre os conteúdos diretamente do SQLite.
    private fun conteudos(): Conteudos = carregar()

    // Consultas aos conteúdos (cada uma lê o SQLite).
    fun artigos() = conteudos().artigos
    fun artigo(id: Long) = artigos().firstOrNull { it.id == id }
    fun perguntas() = conteudos().perguntas
    fun termos() = conteudos().termos
    fun percursos() = conteudos().percursos
    fun percurso(id: Long) = percursos().firstOrNull { it.id == id }
    fun sinais() = conteudos().sinais

    // Lê os conteúdos do SQLite; na primeira vez copia o pacote inicial.
    private fun carregar(): Conteudos {
        garantirPacoteInicial()
        val itens = dao.listar().map { ItemConteudo(it.id, it.tipo, it.versao, it.dados) }
        return Conteudos.de(itens)
    }

    // Na primeira utilização copia o pacote que vem com a aplicação, incluindo as perguntas do dia a dia,
    // para tudo funcionar sem internet.
    private fun garantirPacoteInicial() {
        if (dao.contar() > 0) return
        val pacote = runCatching { PacoteInicial.ler(context) }.getOrNull() ?: return
        dao.inserirTodos(pacote.itens.map { ConteudoEntidade(it.id, it.tipo, it.versao, it.dados) })
    }
}
