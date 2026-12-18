// Consultas à tabela evento, agrupadas para os indicadores.
package pt.ipca.cuidas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import pt.ipca.cuidas.data.local.entidades.EventoEntidade

// Contagem por conteúdo e valor (por exemplo, respostas certas de cada pergunta).
data class ContagemPorConteudo(val conteudoId: Long?, val valor: String?, val total: Long)

// Média das notas e número de respostas.
data class MediaNotas(val media: Double?, val total: Long)

@Dao
interface EventoDao {

    @Insert
    fun inserir(evento: EventoEntidade): Long

    @Query("SELECT COUNT(*) FROM evento WHERE tipo = :tipo AND dia BETWEEN :inicio AND :fim")
    fun contar(tipo: String, inicio: String, fim: String): Long

    @Query(
        "SELECT valor, COUNT(*) AS total FROM evento WHERE tipo = :tipo AND dia BETWEEN :inicio AND :fim " +
            "GROUP BY valor ORDER BY valor"
    )
    fun contarPorValor(tipo: String, inicio: String, fim: String): List<ContagemPorValor>

    @Query(
        "SELECT conteudo_id AS conteudoId, valor, COUNT(*) AS total FROM evento " +
            "WHERE tipo = :tipo AND dia BETWEEN :inicio AND :fim GROUP BY conteudo_id, valor"
    )
    fun contarPorConteudo(tipo: String, inicio: String, fim: String): List<ContagemPorConteudo>

    @Query("SELECT AVG(nota) AS media, COUNT(nota) AS total FROM evento WHERE tipo = :tipo AND dia BETWEEN :inicio AND :fim")
    fun mediaNotas(tipo: String, inicio: String, fim: String): MediaNotas

    @Query("DELETE FROM evento")
    fun apagarTodos()
}
