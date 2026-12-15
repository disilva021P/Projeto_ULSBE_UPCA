// Dados gravados quando a base de dados é criada: os números oficiais (SNS 24 e 112).
package pt.ipca.cuidas.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

object DadosIniciais {

    fun gravar(db: SupportSQLiteDatabase) {
        semearContactosDeServico(db)
    }

    // Números oficiais usados pelos sinais de alerta e pelas perguntas do dia a dia.
    // Têm chave para serem encontrados sem depender do nome escrito.
    private fun semearContactosDeServico(db: SupportSQLiteDatabase) {
        listOf(
            Triple("sns24", "SNS 24", "808242424"),
            Triple("112", "Emergência médica", "112"),
        ).forEachIndexed { i, (chave, nome, numero) ->
            db.insert("contacto", SQLiteDatabase.CONFLICT_IGNORE, ContentValues().apply {
                put("nome", nome)
                put("numero", numero)
                put("tipo", "SERVICO_SAUDE")
                put("chave", chave)
                put("ordem", i)
            })
        }
    }
}
