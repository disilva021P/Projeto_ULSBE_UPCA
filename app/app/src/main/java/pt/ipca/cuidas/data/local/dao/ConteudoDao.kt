// Consultas à tabela conteudo.
package pt.ipca.cuidas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import pt.ipca.cuidas.data.local.entidades.ConteudoEntidade

@Dao
interface ConteudoDao {

    @Query("SELECT * FROM conteudo")
    fun listar(): List<ConteudoEntidade>

    @Query("SELECT COUNT(*) FROM conteudo")
    fun contar(): Int

    // Se o item já existir (mesmo id), é substituído pela versão nova.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun inserirTodos(conteudos: List<ConteudoEntidade>)
}
