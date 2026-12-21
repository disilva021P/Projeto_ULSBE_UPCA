package pt.ipca.cuidas.ui.home

import androidx.compose.ui.graphics.vector.ImageVector
import pt.ipca.cuidas.Screen
import pt.ipca.cuidas.ui.components.Icones

data class BlocoHome(val texto: String, val icone: ImageVector, val rota: String)

// Secções do ecrã inicial, pela ordem em que aparecem. Todas têm a mesma cor (azul), como o resto da app.
fun blocosHome(cuidadorAutorizado: Boolean): List<BlocoHome> = buildList {
    add(BlocoHome("A minha medicação", Icones.Medicamento, Screen.Medicamentos.route))
    add(BlocoHome("Histórico", Icones.Calendario, Screen.Historico.route))
    add(BlocoHome("Perguntas do dia a dia", Icones.Conversa, Screen.DiaADia.route))
    add(BlocoHome("Sinais de alerta", Icones.Alerta, Screen.Sinais.route))
    add(BlocoHome("Contactos importantes", Icones.Telefone, Screen.Contactos.route))
    add(BlocoHome("Aprender", Icones.Livro, Screen.Aprender.route))
    add(BlocoHome("Dicionário", Icones.Procurar, Screen.Dicionario.route))
    add(BlocoHome("Ainda não percebi", Icones.Ajuda, Screen.Duvidas.route))
    if (cuidadorAutorizado) add(BlocoHome("Acompanhar", Icones.Pessoa, Screen.Acompanhar.route))
    add(BlocoHome("Definições", Icones.Definicoes, Screen.Definicoes.route))
}
