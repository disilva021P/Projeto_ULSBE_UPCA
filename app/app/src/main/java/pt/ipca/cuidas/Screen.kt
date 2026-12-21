// Rotas da navegação: cada ecrã da app é um object da sealed class Screen (como nas aulas).
package pt.ipca.cuidas

import android.net.Uri
import java.time.LocalDate

/**
 * Define as rotas
 */
sealed class Screen(val route: String) {
    object Entrar : Screen("entrar")
    object BoasVindas : Screen("boas_vindas")
    object Home : Screen("home")
    object Medicamentos : Screen("medicamentos")
    object MedicamentoForm : Screen("medicamento/{id}?qr={qr}") {
        // O código QR da receita é opcional, por isso a rota é montada aqui.
        fun criar(id: Long, qr: String? = null) = "medicamento/$id" + (qr?.let { "?qr=" + Uri.encode(it) } ?: "")
    }
    object TodosMedicamentos : Screen("medicamentos/todos")
    object Historico : Screen("historico")
    object Dia : Screen("historico/{dia}") {
        fun criar(dia: LocalDate) = "historico/$dia"
    }
    object Contactos : Screen("contactos")
    object ContactoForm : Screen("contacto/{id}") {
        fun criar(id: Long) = "contacto/$id"
    }
    object Sinais : Screen("sinais")
    object DiaADia : Screen("dia_a_dia")
    object PercursoDetalhe : Screen("percurso/{id}")
    object Perguntas : Screen("perguntas/{id}") {
        fun criar(artigoId: Long) = "perguntas/$artigoId"
    }
    object Duvidas : Screen("duvidas")
    object Aprender : Screen("aprender")
    object ArtigoDetalhe : Screen("artigo/{id}") {
        fun criar(id: Long) = "artigo/$id"
    }
    object Dicionario : Screen("dicionario")
    object Acompanhar : Screen("acompanhar")
    object Definicoes : Screen("definicoes")

}
