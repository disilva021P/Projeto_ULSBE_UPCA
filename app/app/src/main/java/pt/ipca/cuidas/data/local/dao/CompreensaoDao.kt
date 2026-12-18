// Consultas às tabelas resposta e duvida.
package pt.ipca.cuidas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import pt.ipca.cuidas.data.local.entidades.DuvidaEntidade
import pt.ipca.cuidas.data.local.entidades.RespostaEntidade

// Linha de uma contagem agrupada: o valor e quantas vezes aparece.
data class ContagemPorValor(val valor: String?, val total: Long)

@Dao
interface CompreensaoDao {

    @Insert
    fun inserirResposta(resposta: RespostaEntidade): Long

    @Query("SELECT resultado AS valor, COUNT(*) AS total FROM resposta GROUP BY resultado")
    fun contarRespostas(): List<ContagemPorValor>

    @Query("SELECT COUNT(*) FROM duvida WHERE pergunta_id = :perguntaId AND resolvida = 0")
    fun contarAbertasDaPergunta(perguntaId: Long): Int

    @Insert
    fun inserirDuvida(duvida: DuvidaEntidade): Long

    @Query("SELECT * FROM duvida WHERE resolvida = 0 ORDER BY criada_em DESC")
    fun duvidasAbertas(): List<DuvidaEntidade>

    @Query("SELECT COUNT(*) FROM duvida WHERE resolvida = 0")
    fun contarDuvidasAbertas(): Int

    @Query("UPDATE duvida SET resolvida = 1 WHERE id = :id")
    fun marcarResolvida(id: Long)

    @Query("DELETE FROM resposta")
    fun apagarRespostas()

    @Query("DELETE FROM duvida")
    fun apagarDuvidas()
}
