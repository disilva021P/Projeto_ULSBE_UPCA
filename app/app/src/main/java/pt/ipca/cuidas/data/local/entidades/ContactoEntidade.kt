// Tabela contacto: contactos importantes. Os números oficiais (SNS 24 e 112) têm chave e não se apagam.
package pt.ipca.cuidas.data.local.entidades

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "contacto", indices = [Index(value = ["chave"], unique = true)])
data class ContactoEntidade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val numero: String,
    val tipo: String,
    val chave: String? = null,
    val ordem: Int = 0,
)
