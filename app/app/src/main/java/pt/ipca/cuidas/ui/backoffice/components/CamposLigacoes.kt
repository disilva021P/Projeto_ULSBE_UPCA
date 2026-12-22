package pt.ipca.cuidas.ui.backoffice.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import pt.ipca.cuidas.ui.components.CampoTexto
import pt.ipca.cuidas.ui.components.CartaoSecao

// Ligações para sites oficiais de um artigo (até três).
@Composable
fun CamposLigacoes(f: FormularioVersao) {
    CartaoSecao(
        "Ligações para saber mais",
        explicacao = "Só são aceites sites oficiais portugueses com HTTPS (gov.pt, min-saude.pt, dgs.pt, infarmed.pt).",
    ) {
        f.ligacoes.forEachIndexed { i, l ->
            CampoTexto(l.titulo, { l.titulo = it }, "Nome do site ${i + 1}")
            CampoTexto(l.url, { l.url = it }, "Endereço ${i + 1}", teclado = KeyboardType.Uri)
        }
    }
}
