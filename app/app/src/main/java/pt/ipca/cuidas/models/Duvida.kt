// Resultado de uma pergunta e tema marcado como "ainda não percebi" (RF07 a RF09).
package pt.ipca.cuidas.models

enum class Resultado { CERTA, CERTA_DEPOIS_EXPLICACAO, NAO_PERCEBEU }

data class Duvida(
    val id: Long,
    val perguntaId: Long,
    val tema: String,
    val pergunta: String,
    val criadaEm: Long,
)

data class ResumoCompreensao(val certas: Int, val certasDepois: Int, val naoPercebeu: Int)
