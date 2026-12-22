// Dados gravados quando a base de dados é criada: os números oficiais e as contas de demonstração da área profissional.
package pt.ipca.cuidas.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

// Palavra passe das contas de demonstração (a mesma que o backoffice web usava).
const val PALAVRA_PASSE_DEMO = "cuidas123"
const val EMAIL_EDITOR = "editor@cuidas.pt"
const val EMAIL_APROVADOR = "aprovador@cuidas.pt"
const val EMAIL_DEBUG = "debug@cuidas.pt"

object DadosIniciais {

    fun gravar(db: SupportSQLiteDatabase) {
        semearContactosDeServico(db)
        semearProfissionais(db)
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

    // Três contas de demonstração, como no backoffice web, e a conta do modo debug (sem palavra passe).
    private fun semearProfissionais(db: SupportSQLiteDatabase) {
        listOf(
            Triple("Editor de demonstração", EMAIL_EDITOR, "EDITOR"),
            Triple("Aprovador de demonstração", EMAIL_APROVADOR, "APROVADOR"),
            Triple("Administrador de demonstração", "admin@cuidas.pt", "ADMIN"),
        ).forEach { (nome, email, perfil) ->
            inserirProfissional(db, nome, email, perfil, PalavraPasse.resumir(PALAVRA_PASSE_DEMO))
        }
        // O modo debug entra sem palavra passe; o valor vazio nunca corresponde a nenhuma palavra passe.
        inserirProfissional(db, "Modo debug", EMAIL_DEBUG, "ADMIN", "")
    }

    private fun inserirProfissional(db: SupportSQLiteDatabase, nome: String, email: String, perfil: String, palavraPasse: String) {
        db.insert("profissional", SQLiteDatabase.CONFLICT_IGNORE, ContentValues().apply {
            put("nome", nome)
            put("email", email)
            put("perfil", perfil)
            put("palavra_passe", palavraPasse)
        })
    }
}
