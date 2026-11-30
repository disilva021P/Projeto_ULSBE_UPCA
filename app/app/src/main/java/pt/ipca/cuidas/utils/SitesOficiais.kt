// Ligações para os sites oficiais portugueses de saúde.
package pt.ipca.cuidas.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import pt.ipca.cuidas.models.LigacaoOficial

object SitesOficiais {

    // A mesma regra do backoffice: só HTTPS e só domínios do Estado português na área da saúde.
    private val DOMINIOS = listOf("gov.pt", "min-saude.pt", "dgs.pt", "infarmed.pt")

    val PREDEFINIDOS = listOf(
        LigacaoOficial("SNS 24", "https://www.sns24.gov.pt"),
        LigacaoOficial("Portal do SNS", "https://www.sns.gov.pt"),
        LigacaoOficial("DGS", "https://www.dgs.pt"),
        LigacaoOficial("INFARMED", "https://www.infarmed.pt"),
    )

    // Só aceita endereços https dos sites oficiais da lista.
    fun permitido(url: String): Boolean {
        val uri = runCatching { Uri.parse(url.trim()) }.getOrNull() ?: return false
        val host = uri.host?.lowercase() ?: return false
        return uri.scheme == "https" && DOMINIOS.any { host == it || host.endsWith(".$it") }
    }

    // Abre um site oficial no navegador.
    fun abrir(context: Context, url: String) {
        if (!permitido(url)) return
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Não há nenhum navegador instalado.", Toast.LENGTH_LONG).show()
        }
    }
}
 
