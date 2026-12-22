// Base de dados SQLite da aplicação, feita com o Room. Todos os dados ficam só no telemóvel:
// medicação, tomas, contactos, respostas, e também os conteúdos e as contas da área profissional.
package pt.ipca.cuidas.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import pt.ipca.cuidas.data.local.dao.BackofficeDao
import pt.ipca.cuidas.data.local.dao.CompreensaoDao
import pt.ipca.cuidas.data.local.dao.ContactoDao
import pt.ipca.cuidas.data.local.dao.EventoDao
import pt.ipca.cuidas.data.local.dao.MedicamentoDao
import pt.ipca.cuidas.data.local.dao.TomaDao
import pt.ipca.cuidas.data.local.entidades.ContactoEntidade
import pt.ipca.cuidas.data.local.entidades.ConteudoEntidade
import pt.ipca.cuidas.data.local.entidades.DuvidaEntidade
import pt.ipca.cuidas.data.local.entidades.EventoEntidade
import pt.ipca.cuidas.data.local.entidades.HorarioEntidade
import pt.ipca.cuidas.data.local.entidades.MedicamentoEntidade
import pt.ipca.cuidas.data.local.entidades.ProfissionalEntidade
import pt.ipca.cuidas.data.local.entidades.RespostaEntidade
import pt.ipca.cuidas.data.local.entidades.TomaEntidade
import pt.ipca.cuidas.data.local.entidades.VersaoEntidade

private const val NOME = "cuidas.db"

// Ainda não há versões publicadas: fica na 1 até haver uma atualização que mude as tabelas.
@Database(
    entities = [
        MedicamentoEntidade::class,
        HorarioEntidade::class,
        TomaEntidade::class,
        ContactoEntidade::class,
        RespostaEntidade::class,
        DuvidaEntidade::class,
        EventoEntidade::class,
        ProfissionalEntidade::class,
        ConteudoEntidade::class,
        VersaoEntidade::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class CuidasBd : RoomDatabase() {

    abstract fun medicamentoDao(): MedicamentoDao
    abstract fun tomaDao(): TomaDao
    abstract fun contactoDao(): ContactoDao
    abstract fun compreensaoDao(): CompreensaoDao
    abstract fun eventoDao(): EventoDao
    abstract fun backofficeDao(): BackofficeDao

    // RF03. Os conteúdos aprovados, as contas profissionais e os números oficiais ficam, porque não são pessoais.
    fun apagarDadosDoUtilizador() {
        runInTransaction(Runnable {
            tomaDao().apagarTodas()
            medicamentoDao().apagarTodos()
            compreensaoDao().apagarRespostas()
            compreensaoDao().apagarDuvidas()
            eventoDao().apagarTodos()
            contactoDao().apagarPessoais()
        })
    }
}

// Cria a base de dados; na primeira vez grava os números oficiais e as contas de demonstração.
// Só é chamada uma vez, pelo AppModule (@Singleton): a app inteira usa a mesma instância (padrão Singleton),
// porque abrir várias ligações à mesma base de dados gasta memória e pode dar conflitos.
// As consultas são feitas fora da thread principal (Dispatchers.IO).
fun criarCuidasBd(context: Context): CuidasBd =
    Room.databaseBuilder(context, CuidasBd::class.java, NOME)
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                DadosIniciais.gravar(db)
            }
        })
        .build()
