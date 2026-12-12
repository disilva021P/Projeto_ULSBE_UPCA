// Valores partilhados por todos os ecrãs, definidos uma vez no MainActivity (com o que o Hilt lá injeta).
// Assim os componentes (Ecra, DialogoTermo) não vão buscar a voz nem as preferências a lado nenhum:
// recebem-nas já prontas, e nas pré-visualizações (@Preview) usam os valores por omissão.
package pt.ipca.cuidas.ui.components

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf

// Ler um texto em voz alta. É uma função guardada como valor, do tipo (String) -> Unit.
// Por omissão não faz nada (útil no @Preview).
val LocalFalar = staticCompositionLocalOf<(String) -> Unit> { {} }

// Se a pessoa escolheu ouvir cada ecrã logo que abre.
val LocalLeituraAutomatica = compositionLocalOf { false }

