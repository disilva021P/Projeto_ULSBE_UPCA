// Sessão do profissional na área profissional da aplicação. As contas estão na tabela profissional (Room);
// a sessão fica só em memória e termina quando a aplicação fecha.
package pt.ipca.cuidas.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import pt.ipca.cuidas.data.local.CuidasBd
import pt.ipca.cuidas.data.local.EMAIL_DEBUG
import pt.ipca.cuidas.data.local.PalavraPasse
import pt.ipca.cuidas.data.local.entidades.ProfissionalEntidade
import pt.ipca.cuidas.models.backoffice.ACOES
import pt.ipca.cuidas.models.backoffice.Listas
import pt.ipca.cuidas.models.backoffice.MODULOS
import pt.ipca.cuidas.models.backoffice.PERFIS
import pt.ipca.cuidas.models.backoffice.Profissional
import pt.ipca.cuidas.models.backoffice.TIPOS
import pt.ipca.cuidas.models.backoffice.nome
import pt.ipca.cuidas.models.backoffice.perfilPodeAprovar
import pt.ipca.cuidas.models.backoffice.perfilPodeEditar

class SessaoBackoffice(
    private val bd: CuidasBd,
    conteudos: ConteudoRepositorio,
    indicadores: IndicadoresRepositorio,
) {

    @Volatile
    private var conta: ProfissionalEntidade? = null

    private val _profissional = MutableStateFlow<Profissional?>(null)
    val profissional: StateFlow<Profissional?> = _profissional.asStateFlow()

    // Regras dos conteúdos, sempre em nome do profissional com sessão iniciada.
    val api = BackofficeLocal(bd, conteudos, indicadores) { conta }

    // Tipos, módulos e ações para as listas de escolha dos formulários.
    var listas: Listas? = null
        private set

    // Confirma o email e a palavra passe com a conta guardada. A palavra passe nunca é escrita em disco.
    suspend fun entrar(email: String, palavraPasse: String) {
        val p = withContext(Dispatchers.IO) { bd.backofficeDao().profissionalPorEmail(email.trim()) }
        if (p == null || !PalavraPasse.confere(palavraPasse, p.palavraPasse)) {
            terminar()
            throw RegraNegocio("Email ou palavra passe errados.")
        }
        iniciar(p)
    }

    // Modo debug: entra sem palavra passe como um profissional com os dois perfis (só para testes).
    suspend fun entrarEmDebug() {
        val p = withContext(Dispatchers.IO) { bd.backofficeDao().profissionalPorEmail(EMAIL_DEBUG) }
            ?: throw RegraNegocio("A conta do modo debug não existe.")
        iniciar(p)
    }

    // Guarda a sessão em memória.
    private fun iniciar(p: ProfissionalEntidade) {
        conta = p
        listas = Listas(TIPOS, MODULOS, ACOES)
        _profissional.value = Profissional(p.nome, p.email, PERFIS.nome(p.perfil), perfilPodeEditar(p.perfil), perfilPodeAprovar(p.perfil))
    }

    // Apaga a sessão guardada.
    fun terminar() {
        conta = null
        listas = null
        _profissional.value = null
    }
}

// Frase para mostrar ao profissional conforme o erro.
fun mensagemDeErro(e: Throwable): String = when (e) {
    is RegraNegocio -> e.message ?: "Não foi possível concluir a ação."
    else -> "Ocorreu um erro inesperado. Tente outra vez."
}
