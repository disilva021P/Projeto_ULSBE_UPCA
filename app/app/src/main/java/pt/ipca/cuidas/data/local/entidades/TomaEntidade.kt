// Tabela toma: uma toma confirmada por horário e por dia. Apagar o horário apaga as tomas.
package pt.ipca.cuidas.data.local.entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "toma",
    foreignKeys = [
        ForeignKey(
            entity = HorarioEntidade::class,
            parentColumns = ["id"],
            childColumns = ["horario_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["horario_id", "dia"], unique = true), Index("dia")],
)
data class TomaEntidade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "horario_id") val horarioId: Long,
    val dia: String,
    @ColumnInfo(name = "confirmada_em") val confirmadaEm: Long,
)
