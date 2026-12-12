// Tabela conteudo: cada artigo, pergunta, termo, percurso ou sinal aprovado pela ULSBE.
// Os dados de cada item ficam em texto JSON, com a versão desse item.
package pt.ipca.cuidas.data.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conteudo")
data class ConteudoEntidade(
    // O id vem do pacote de conteúdos (não é gerado pelo Room).
    @PrimaryKey val id: Long,
    val tipo: String,
    val versao: Long,
    val dados: String,
)
