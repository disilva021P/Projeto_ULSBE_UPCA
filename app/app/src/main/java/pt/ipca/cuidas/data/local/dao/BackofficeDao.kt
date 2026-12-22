// Consultas às tabelas da área profissional: profissional, conteudo e versao_conteudo.
package pt.ipca.cuidas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import pt.ipca.cuidas.data.local.entidades.ConteudoEntidade
import pt.ipca.cuidas.data.local.entidades.ProfissionalEntidade
import pt.ipca.cuidas.data.local.entidades.VersaoEntidade

@Dao
interface BackofficeDao {

    // Profissionais.
    @Query("SELECT * FROM profissional WHERE email = :email COLLATE NOCASE")
    fun profissionalPorEmail(email: String): ProfissionalEntidade?

    @Query("SELECT * FROM profissional WHERE id = :id")
    fun profissional(id: Long): ProfissionalEntidade?

    @Insert
    fun inserirProfissional(profissional: ProfissionalEntidade): Long

    // Conteúdos.
    @Query("SELECT COUNT(*) FROM conteudo")
    fun contarConteudos(): Int

    @Query("SELECT * FROM conteudo ORDER BY tipo, id")
    fun conteudos(): List<ConteudoEntidade>

    @Query("SELECT * FROM conteudo WHERE tipo = :tipo ORDER BY id")
    fun conteudosDoTipo(tipo: String): List<ConteudoEntidade>

    @Query("SELECT * FROM conteudo WHERE id = :id")
    fun conteudo(id: Long): ConteudoEntidade?

    // Conteúdos que a aplicação mostra: ativos e com uma versão publicada.
    @Query("SELECT * FROM conteudo WHERE ativo = 1 AND versao_publicada_id IS NOT NULL ORDER BY id")
    fun publicados(): List<ConteudoEntidade>

    @Insert
    fun inserirConteudo(conteudo: ConteudoEntidade): Long

    @Update
    fun atualizarConteudo(conteudo: ConteudoEntidade)

    // Versões.
    @Query("SELECT * FROM versao_conteudo WHERE id = :id")
    fun versao(id: Long): VersaoEntidade?

    @Query("SELECT * FROM versao_conteudo WHERE id IN (:ids)")
    fun versoes(ids: List<Long>): List<VersaoEntidade>

    // Versão ainda aberta (rascunho, a aguardar aprovação ou rejeitada) de um conteúdo.
    @Query(
        "SELECT * FROM versao_conteudo WHERE conteudo_id = :conteudoId " +
            "AND estado IN ('RASCUNHO', 'PENDENTE', 'REJEITADA') ORDER BY numero DESC LIMIT 1"
    )
    fun versaoAberta(conteudoId: Long): VersaoEntidade?

    @Query("SELECT * FROM versao_conteudo WHERE conteudo_id = :conteudoId ORDER BY numero DESC")
    fun historico(conteudoId: Long): List<VersaoEntidade>

    @Query("SELECT * FROM versao_conteudo WHERE estado = 'PENDENTE' ORDER BY submetida_em")
    fun pendentes(): List<VersaoEntidade>

    @Query("SELECT COUNT(*) FROM versao_conteudo WHERE estado = :estado")
    fun contarPorEstado(estado: String): Long

    @Insert
    fun inserirVersao(versao: VersaoEntidade): Long

    @Update
    fun atualizarVersao(versao: VersaoEntidade)
}
