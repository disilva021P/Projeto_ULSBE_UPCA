// Conteúdos que vêm com a aplicação, para funcionar sem internet desde a primeira utilização.
package pt.ipca.cuidas.data.local

import android.content.Context
import org.json.JSONObject
import pt.ipca.cuidas.models.ItemConteudo
import pt.ipca.cuidas.models.itemConteudoDeJson
import pt.ipca.cuidas.objetos

object PacoteInicial {

    private const val FICHEIRO = "conteudo_inicial.json"

    data class Pacote(val versao: String, val itens: List<ItemConteudo>)

    // Lê o pacote de conteúdos que vem dentro da app (assets).
    fun ler(context: Context): Pacote {
        val texto = context.assets.open(FICHEIRO).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val o = JSONObject(texto)
        val itens = o.optJSONArray("itens").objetos().map { itemConteudoDeJson(it) }
        return Pacote(o.optString("versao", ""), itens)
    }
}
