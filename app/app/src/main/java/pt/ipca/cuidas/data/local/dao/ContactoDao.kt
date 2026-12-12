// Consultas à tabela contacto.
package pt.ipca.cuidas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import pt.ipca.cuidas.data.local.entidades.ContactoEntidade

@Dao
interface ContactoDao {

    @Query("SELECT * FROM contacto ORDER BY ordem, nome COLLATE NOCASE")
    fun listar(): List<ContactoEntidade>

    @Query("SELECT * FROM contacto WHERE id = :id")
    fun obter(id: Long): ContactoEntidade?

    @Query("SELECT * FROM contacto WHERE chave = :chave")
    fun porChave(chave: String): ContactoEntidade?

    @Insert
    fun inserir(contacto: ContactoEntidade): Long

    @Update
    fun atualizar(contacto: ContactoEntidade)

    // O SNS 24 e o 112 (com chave) nunca são apagados.
    @Query("DELETE FROM contacto WHERE id = :id AND chave IS NULL")
    fun apagar(id: Long)

    @Query("DELETE FROM contacto WHERE chave IS NULL")
    fun apagarPessoais()
}
