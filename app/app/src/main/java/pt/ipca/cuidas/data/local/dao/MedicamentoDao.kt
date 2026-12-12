// Consultas às tabelas medicamento e horario.
package pt.ipca.cuidas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import pt.ipca.cuidas.data.local.entidades.HorarioEntidade
import pt.ipca.cuidas.data.local.entidades.MedicamentoEntidade

@Dao
interface MedicamentoDao {

    @Query("SELECT * FROM medicamento ORDER BY nome COLLATE NOCASE")
    fun listar(): List<MedicamentoEntidade>

    @Query("SELECT * FROM medicamento WHERE id = :id")
    fun obter(id: Long): MedicamentoEntidade?

    @Insert
    fun inserir(medicamento: MedicamentoEntidade): Long

    @Update
    fun atualizar(medicamento: MedicamentoEntidade)

    // Os horários e as tomas vão em cascata.
    @Query("DELETE FROM medicamento WHERE id = :id")
    fun apagar(id: Long)

    @Query("DELETE FROM medicamento")
    fun apagarTodos()

    @Query("SELECT * FROM horario ORDER BY hora, minuto")
    fun horarios(): List<HorarioEntidade>

    @Query("SELECT * FROM horario WHERE medicamento_id = :medicamentoId")
    fun horariosDe(medicamentoId: Long): List<HorarioEntidade>

    @Insert
    fun inserirHorario(horario: HorarioEntidade): Long

    @Query("DELETE FROM horario WHERE id = :id")
    fun apagarHorario(id: Long)
}
