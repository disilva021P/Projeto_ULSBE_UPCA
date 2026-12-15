// Tabela versao_conteudo: cada versão de um conteúdo (rascunho, a aguardar aprovação, publicada, ...).
// As respostas, os passos e as ligações ficam em texto JSON, porque só são lidos com a versão.
package pt.ipca.cuidas.data.local.entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "versao_conteudo",
    foreignKeys = [
        ForeignKey(
            entity = ConteudoEntidade::class,
            parentColumns = ["id"],
            childColumns = ["conteudo_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("conteudo_id"), Index("estado")],
)
data class VersaoEntidade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "conteudo_id") val conteudoId: Long,
    val numero: Int,
    // RASCUNHO, PENDENTE, APROVADA, REJEITADA ou SUBSTITUIDA.
    val estado: String = "RASCUNHO",
    val titulo: String? = null,
    val texto: String? = null,
    val explicacao: String? = null,
    val pictograma: String? = null,
    val destino: String? = null,
    @ColumnInfo(name = "artigo_id") val artigoId: Long? = null,
    val fonte: String? = null,
    @ColumnInfo(name = "data_revisao") val dataRevisao: String? = null,
    val opcoes: String = "[]",
    val passos: String = "[]",
    val ligacoes: String = "[]",
    @ColumnInfo(name = "autor_id") val autorId: Long? = null,
    @ColumnInfo(name = "criada_em") val criadaEm: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "submetida_em") val submetidaEm: Long? = null,
    @ColumnInfo(name = "revisor_id") val revisorId: Long? = null,
    @ColumnInfo(name = "revista_em") val revistaEm: Long? = null,
    val comentario: String? = null,
)
