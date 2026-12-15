// Ícones simples e coerentes usados em toda a aplicação (sem emojis).
package pt.ipca.cuidas.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

object Icones {
    val Voltar = Icons.AutoMirrored.Filled.ArrowBack
    val Adicionar = Icons.Filled.Add
    val Editar = Icons.Filled.Edit
    val Apagar = Icons.Filled.Delete
    val Confirmar = Icons.Filled.Check
    val Fechar = Icons.Filled.Close
    val Certo = Icons.Filled.CheckCircle
    val Calendario = Icons.Filled.DateRange
    val Telefone = Icons.Filled.Call
    val Alerta = Icons.Filled.Warning
    val Informacao = Icons.Filled.Info
    val Definicoes = Icons.Filled.Settings
    val Pessoa = Icons.Filled.Person
    val Lista = Icons.AutoMirrored.Filled.List
    val Procurar = Icons.Filled.Search
    val Atualizar = Icons.Filled.Refresh
    val Casa = Icons.Filled.Home
    val Seguinte = Icons.AutoMirrored.Filled.KeyboardArrowRight
    val Sair = Icons.AutoMirrored.Filled.ExitToApp
    val Cadeado = Icons.Filled.Lock

    // Os restantes não existem no conjunto base do Material; os traçados são os dos ícones oficiais.
    val Medicamento = icone(
        "Medicamento",
        "M4.22,11.29l7.07,-7.07c2.34,-2.34 6.14,-2.34 8.48,0s2.34,6.14 0,8.48l-7.07,7.07c-2.34,2.34 -6.14,2.34 -8.48,0s-2.34,-6.14 0,-8.48zM5.64,12.71c-1.56,1.56 -1.56,4.09 0,5.65s4.09,1.56 5.65,0l3.54,-3.54l-5.65,-5.65l-3.54,3.54z",
    )
    val Ajuda = icone(
        "Ajuda",
        "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM13,19h-2v-2h2v2zM15.07,11.25l-0.9,0.92C13.45,12.9 13,13.5 13,15h-2v-0.5c0,-1.1 0.45,-2.1 1.17,-2.83l1.24,-1.26c0.37,-0.36 0.59,-0.86 0.59,-1.41 0,-1.1 -0.9,-2 -2,-2s-2,0.9 -2,2L8,9c0,-2.21 1.79,-4 4,-4s4,1.79 4,4c0,0.88 -0.36,1.68 -0.93,2.25z",
    )
    val Conversa = icone(
        "Conversa",
        "M20,2H4c-1.1,0 -1.99,0.9 -1.99,2L2,22l4,-4h14c1.1,0 2,-0.9 2,-2V4c0,-1.1 -0.9,-2 -2,-2z",
    )
    val Livro = icone(
        "Livro",
        "M18,2H6C4.9,2 4,2.9 4,4v16c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V4C20,2.9 19.1,2 18,2zM6,4h5v8l-2.5,-1.5L6,12V4z",
    )
    val CodigoQr = icone(
        "CodigoQr",
        "M3,11h8V3H3V11zM5,5h4v4H5V5zM3,21h8v-8H3V21zM5,15h4v4H5V15zM13,3v8h8V3H13zM19,9h-4V5h4V9zM19,19h2v2h-2V19zM13,13h2v2h-2V13zM15,15h2v2h-2V15zM13,17h2v2h-2V17zM15,19h2v2h-2V19zM17,17h2v2h-2V17zM17,13h2v2h-2V13zM19,15h2v2h-2V15z",
    )
    val Ouvir = icone(
        "Ouvir",
        "M3,9v6h4l5,5V4L7,9H3zM16.5,12c0,-1.77 -1.02,-3.29 -2.5,-4.03v8.05c1.48,-0.73 2.5,-2.25 2.5,-4.02zM14,3.23v2.06c2.89,0.86 5,3.54 5,6.71s-2.11,5.85 -5,6.71v2.06c4.01,-0.91 7,-4.49 7,-8.77s-2.99,-7.86 -7,-8.77z",
    )
    val Camara = icone(
        "Camara",
        "M9,2L7.17,4H4c-1.1,0 -2,0.9 -2,2v12c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V6c0,-1.1 -0.9,-2 -2,-2h-3.17L15,2H9zM12,17c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5 5,2.24 5,5 -2.24,5 -5,5zM12,9c-1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3 -1.34,-3 -3,-3z",
    )
    val AbrirExterno = icone(
        "AbrirExterno",
        "M19,19H5V5h7V3H5c-1.11,0 -2,0.9 -2,2v14c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2v-7h-2v7zM14,3v2h3.59l-9.83,9.83 1.41,1.41L19,6.41V10h2V3h-7z",
    )
    val Relogio = icone(
        "Relogio",
        "M11.99,2C6.47,2 2,6.48 2,12s4.47,10 9.99,10C17.52,22 22,17.52 22,12S17.52,2 11.99,2zM12,20c-4.42,0 -8,-3.58 -8,-8s3.58,-8 8,-8 8,3.58 8,8 -3.58,8 -8,8zM12.5,7H11v6l5.25,3.15 0.75,-1.23 -4.5,-2.67z",
    )

    // Cria um ícone a partir de um caminho SVG.
    private fun icone(nome: String, caminho: String): ImageVector =
        ImageVector.Builder(
            name = nome,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(pathData = addPathNodes(caminho), fill = SolidColor(Color.Black)).build()
}
