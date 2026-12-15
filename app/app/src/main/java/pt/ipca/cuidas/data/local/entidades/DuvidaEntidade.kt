// Tabela duvida: temas marcados como "ainda não percebi".
package pt.ipca.cuidas.data.local.entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "duvida")
data class DuvidaEntidade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "pergunta_id") val perguntaId: Long,
    val tema: String,
    val pergunta: String,
    @ColumnInfo(name = "criada_em") val criadaEm: Long,
    val resolvida: Boolean = false,
)
