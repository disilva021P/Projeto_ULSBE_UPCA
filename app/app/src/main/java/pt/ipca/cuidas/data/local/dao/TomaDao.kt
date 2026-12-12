// Consultas à tabela toma.
package pt.ipca.cuidas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import pt.ipca.cuidas.data.local.entidades.TomaEntidade

@Dao
interface TomaDao {

    @Query("SELECT * FROM toma WHERE dia = :dia")
    fun doDia(dia: String): List<TomaEntidade>

    @Query("SELECT * FROM toma WHERE dia BETWEEN :inicio AND :fim")
    fun entre(inicio: String, fim: String): List<TomaEntidade>

    // Devolve -1 se a toma já estava confirmada (horário e dia repetidos).
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun inserir(toma: TomaEntidade): Long

    @Query("DELETE FROM toma WHERE horario_id = :horarioId AND dia = :dia")
    fun apagar(horarioId: Long, dia: String)

    @Query("DELETE FROM toma")
    fun apagarTodas()
}
