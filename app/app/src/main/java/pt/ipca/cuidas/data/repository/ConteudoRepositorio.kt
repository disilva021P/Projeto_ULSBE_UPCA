// Conteúdos aprovados guardados em SQLite, item a item, com a versão de cada um.
package pt.ipca.cuidas.data.repository

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import pt.ipca.cuidas.data.local.CuidasBd
import pt.ipca.cuidas.data.local.PacoteInicial
import pt.ipca.cuidas.data.local.contar
import pt.ipca.cuidas.data.local.transacao
import pt.ipca.cuidas.models.Conteudos
import pt.ipca.cuidas.models.ItemConteudo

class ConteudoRepositorio(private val context: Context, private val bd: CuidasBd) {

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
        val itens = mutableListOf<ItemConteudo>()
        bd.readableDatabase.rawQuery("SELECT id, tipo, versao, dados FROM conteudo", null).use { c ->
            while (c.moveToNext()) itens += ItemConteudo(c.getLong(0), c.getString(1), c.getLong(2), c.getString(3))
        }
        return Conteudos.de(itens)
    }

    // Na primeira utilização copia o pacote que vem com a aplicação, incluindo as perguntas do dia a dia,
    // para tudo funcionar sem internet.
    private fun garantirPacoteInicial() {
        if (bd.readableDatabase.contar("SELECT COUNT(*) FROM conteudo") > 0) return
        val pacote = runCatching { PacoteInicial.ler(context) }.getOrNull() ?: return
        bd.writableDatabase.transacao {
            pacote.itens.forEach { item ->
                insertWithOnConflict("conteudo", null, ContentValues().apply {
                    put("id", item.id)
                    put("tipo", item.tipo)
                    put("versao", item.versao)
                    put("dados", item.dados)
                }, SQLiteDatabase.CONFLICT_REPLACE)
            }
        }
    }
}
 
