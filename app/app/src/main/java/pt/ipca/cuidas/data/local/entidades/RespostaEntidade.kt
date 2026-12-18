// Tabela resposta: resultado de cada pergunta de compreensão respondida.
package pt.ipca.cuidas.data.local.entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "resposta")
data class RespostaEntidade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "pergunta_id") val perguntaId: Long,
    val resultado: String,
    val dia: String,
)
