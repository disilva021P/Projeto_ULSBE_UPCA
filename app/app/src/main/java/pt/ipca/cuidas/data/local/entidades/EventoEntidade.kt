// Tabela evento: eventos anónimos (tipo, conteúdo e dia) usados nos indicadores da área profissional.
package pt.ipca.cuidas.data.local.entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "evento", indices = [Index("dia")])
data class EventoEntidade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: String,
    @ColumnInfo(name = "conteudo_id") val conteudoId: Long? = null,
    val valor: String? = null,
    val nota: Int? = null,
    val dia: String,
)
