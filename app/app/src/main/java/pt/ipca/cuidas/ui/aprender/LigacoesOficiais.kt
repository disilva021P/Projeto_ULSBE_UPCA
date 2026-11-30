package pt.ipca.cuidas.ui.aprender

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import pt.ipca.cuidas.models.LigacaoOficial
import pt.ipca.cuidas.ui.components.BotaoSecundario
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.TituloSecao
import pt.ipca.cuidas.ui.theme.Cores
import pt.ipca.cuidas.utils.SitesOficiais

// Botões para os sites oficiais portugueses de saúde (SNS 24, Portal do SNS, DGS, INFARMED).
@Composable
fun LigacoesOficiais(ligacoes: List<LigacaoOficial>) {
    val context = LocalContext.current
    val lista = ligacoes.ifEmpty { SitesOficiais.PREDEFINIDOS }
    TituloSecao("Saber mais em sites oficiais")
    lista.forEach { l ->
        BotaoSecundario(l.titulo, icone = Icones.AbrirExterno) { SitesOficiais.abrir(context, l.url) }
    }
    Text("Abre o site no navegador do telemóvel.", style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSuave)
}
 
