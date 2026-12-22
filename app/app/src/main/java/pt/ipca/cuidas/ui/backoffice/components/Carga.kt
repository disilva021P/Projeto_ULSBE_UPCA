// Estado de um pedido ao backoffice (a carregar, pronto ou com erro) e a forma de o mostrar.
package pt.ipca.cuidas.ui.backoffice.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import kotlinx.coroutines.CancellationException
import pt.ipca.cuidas.data.repository.mensagemDeErro
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.theme.Cores

sealed interface Carga<out T> {
    data object ACarregar : Carga<Nothing>
    data class Pronto<T>(val dados: T) : Carga<T>
    data class Falhou(val mensagem: String) : Carga<Nothing>
}

// Usado pelos ViewModels: corre o pedido e devolve o estado pronto ou a mensagem de erro.
suspend fun <T> carregarPedido(bloco: suspend () -> T): Carga<T> = try {
    Carga.Pronto(bloco())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Carga.Falhou(mensagemDeErro(e))
}

// Corre uma ação e devolve a mensagem de erro, ou null se correu bem.
suspend fun tentarAcao(bloco: suspend () -> Unit): String? = try {
    bloco()
    null
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    mensagemDeErro(e)
}

// Mostra a carregar, o erro com botão para repetir, ou o conteúdo.
@Composable
fun <T> ColumnScope.MostrarCarga(carga: Carga<T>, aoRepetir: () -> Unit, conteudo: @Composable ColumnScope.(T) -> Unit) {
    when (carga) {
        Carga.ACarregar -> CircularProgressIndicator(color = Cores.Destaque)
        is Carga.Falhou -> {
            Aviso(carga.mensagem, perigo = true)
            BotaoSecundario("Tentar outra vez", icone = Icones.Atualizar, aoCarregar = aoRepetir)
        }
        is Carga.Pronto -> conteudo(carga.dados)
    }
}
