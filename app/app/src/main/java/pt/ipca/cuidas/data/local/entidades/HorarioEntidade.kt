// Tabela horario: as horas de toma de cada medicamento. Apagar o medicamento apaga os horários.
package pt.ipca.cuidas.data.local.entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "horario",
    foreignKeys = [
        ForeignKey(
            entity = MedicamentoEntidade::class,
            parentColumns = ["id"],
            childColumns = ["medicamento_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("medicamento_id")],
)
data class HorarioEntidade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "medicamento_id") val medicamentoId: Long,
    val hora: Int,
    val minuto: Int,
)
