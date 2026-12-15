// Tabela medicamento: os medicamentos inseridos pelo utilizador ou pelo cuidador.
package pt.ipca.cuidas.data.local.entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicamento")
data class MedicamentoEntidade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val dose: String = "",
    @ColumnInfo(name = "para_que_serve") val paraQueServe: String = "outro",
    val foto: String? = null,
    @ColumnInfo(name = "criado_em") val criadoEm: Long,
    // Datas guardadas como texto (2026-12-31), como no resto da aplicação.
    @ColumnInfo(name = "data_inicio") val dataInicio: String,
    @ColumnInfo(name = "data_fim") val dataFim: String? = null,
    val cnpem: String? = null,
)
