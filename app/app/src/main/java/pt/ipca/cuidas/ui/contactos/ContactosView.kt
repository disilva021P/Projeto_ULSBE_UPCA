package pt.ipca.cuidas.ui.contactos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.data.ResultWrapper
import pt.ipca.cuidas.models.Contacto
import pt.ipca.cuidas.models.TipoContacto
import pt.ipca.cuidas.ui.components.Aviso
import pt.ipca.cuidas.ui.components.BotaoPrincipal
import pt.ipca.cuidas.ui.components.Ecra
import pt.ipca.cuidas.ui.components.Icones
import pt.ipca.cuidas.ui.components.TituloSecao

// Contactos importantes agrupados por tipo, com chamada direta.
// A lista usa LazyColumn (só desenha as linhas visíveis), por isso o Ecra fica sem scroll próprio.
@Composable
fun ContactosView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: ContactosViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchContactos()
    }

    val estado = uiState.contactos
    val falar = "Contactos importantes. " +
        ((estado as? ResultWrapper.Success)?.data.orEmpty().joinToString(". ") { it.nome })

    Ecra(
        titulo = "Contactos importantes",
        textoParaOuvir = falar,
        modifier = modifier,
        navController = navController,
        comScroll = false,
    ) {
        BotaoPrincipal("Adicionar contacto", icone = Icones.Adicionar) {
            navController.navigate(Screen.ContactoForm.criar(0))
        }
        // Um caso para cada estado do ResultWrapper.
        when (estado) {
            is ResultWrapper.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is ResultWrapper.Error -> Aviso(estado.message, perigo = true)
            is ResultWrapper.Success -> ListaContactos(estado.data) { contacto ->
                navController.navigate(Screen.ContactoForm.criar(contacto.id))
            }
        }
    }
}

// Lista agrupada por tipo: título de cada grupo e um cartão por contacto.
@Composable
private fun ListaContactos(contactos: List<Contacto>, aoAlterar: (Contacto) -> Unit) {
    // Função pura: agrupa os contactos por tipo, sem mudar a lista original.
    val porTipo = contactos.groupBy { it.tipo }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TipoContacto.entries.forEach { tipo ->
            val lista = porTipo[tipo].orEmpty()
            item(key = "titulo_${tipo.name}") { TituloSecao(tipo.nome) }
            if (lista.isEmpty()) {
                item(key = "vazio_${tipo.name}") {
                    Aviso("Ainda não tem nenhum contacto em ${tipo.nome.lowercase()}.")
                }
            }
            items(lista, key = { it.id }) { contacto ->
                CartaoContacto(contacto) { aoAlterar(contacto) }
            }
        }
    }
}
