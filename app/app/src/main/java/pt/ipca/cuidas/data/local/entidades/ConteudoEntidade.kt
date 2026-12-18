// Tabela conteudo: cada artigo, pergunta, termo, percurso ou sinal. O texto vive nas versões.
// A aplicação mostra a versão publicada dos conteúdos ativos.
package pt.ipca.cuidas.data.local.entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conteudo")
data class ConteudoEntidade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: String,
    val modulo: String = "GERAL",
    @ColumnInfo(name = "versao_publicada_id") val versaoPublicadaId: Long? = null,
    val ativo: Boolean = true,
    @ColumnInfo(name = "criado_em") val criadoEm: Long = System.currentTimeMillis(),
)
