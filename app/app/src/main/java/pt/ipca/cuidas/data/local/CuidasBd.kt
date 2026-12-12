// Base de dados SQLite da aplicação, feita com o Room. Todos os dados do utilizador ficam só no telemóvel:
// medicamentos, horários, tomas, contactos e os conteúdos aprovados.
package pt.ipca.cuidas.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import pt.ipca.cuidas.data.local.dao.ContactoDao
import pt.ipca.cuidas.data.local.dao.ConteudoDao
import pt.ipca.cuidas.data.local.dao.MedicamentoDao
import pt.ipca.cuidas.data.local.dao.TomaDao
import pt.ipca.cuidas.data.local.entidades.ContactoEntidade
import pt.ipca.cuidas.data.local.entidades.ConteudoEntidade
import pt.ipca.cuidas.data.local.entidades.HorarioEntidade
import pt.ipca.cuidas.data.local.entidades.MedicamentoEntidade
import pt.ipca.cuidas.data.local.entidades.TomaEntidade

private const val NOME = "cuidas.db"

// Ainda não há versões publicadas: fica na 1 até haver uma atualização que mude as tabelas.
@Database(
    entities = [
        MedicamentoEntidade::class,
        HorarioEntidade::class,
        TomaEntidade::class,
        ContactoEntidade::class,
        ConteudoEntidade::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class CuidasBd : RoomDatabase() {

    abstract fun medicamentoDao(): MedicamentoDao
    abstract fun tomaDao(): TomaDao
    abstract fun contactoDao(): ContactoDao
    abstract fun conteudoDao(): ConteudoDao

    // RF03. Os conteúdos aprovados e os números oficiais ficam, porque não são pessoais.
    fun apagarDadosDoUtilizador() {
        runInTransaction(Runnable {
            tomaDao().apagarTodas()
            medicamentoDao().apagarTodos()
            contactoDao().apagarPessoais()
        })
    }
}

// Cria a base de dados; na primeira vez grava os números oficiais (SNS 24 e 112).
// Só é chamada uma vez, pelo AppModule (@Singleton): a app inteira usa a mesma instância (padrão Singleton).
// As consultas são feitas fora da thread principal (Dispatchers.IO), nos ViewModels.
fun criarCuidasBd(context: Context): CuidasBd =
    Room.databaseBuilder(context, CuidasBd::class.java, NOME)
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                gravarContactosDeServico(db)
            }
        })
        .build()

// Números oficiais usados pelos sinais de alerta e pelas perguntas do dia a dia.
// Têm chave para serem encontrados sem depender do nome escrito.
private fun gravarContactosDeServico(db: SupportSQLiteDatabase) {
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
