// Tabela profissional: contas dos editores e aprovadores da ULSBE na área profissional da app.
// A palavra passe nunca é guardada: só o sal e o resumo SHA-256 ("sal:resumo").
package pt.ipca.cuidas.data.local.entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "profissional", indices = [Index(value = ["email"], unique = true)])
data class ProfissionalEntidade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val email: String,
    // EDITOR, APROVADOR ou ADMIN (os dois perfis).
    val perfil: String,
    @ColumnInfo(name = "palavra_passe") val palavraPasse: String,
)
