// Contacto importante guardado no telemóvel: médico, farmácia, familiar ou serviço de saúde.
package pt.ipca.cuidas.models

enum class TipoContacto(val nome: String) {
    MEDICO("Médico"),
    FARMACIA("Farmácia"),
    FAMILIAR("Familiares"),
    SERVICO_SAUDE("Serviços de saúde")
}

// Tipo a partir do texto guardado; por omissão, familiar.
fun tipoContactoDe(texto: String?): TipoContacto =
    TipoContacto.entries.firstOrNull { it.name == texto } ?: TipoContacto.FAMILIAR

// Chaves dos números oficiais que vêm com a aplicação.
const val CHAVE_SNS24 = "sns24"
const val CHAVE_EMERGENCIA = "112"

data class Contacto(
    val id: Long = 0,
    val nome: String,
    val numero: String,
    val tipo: TipoContacto,
    val chave: String? = null,
) {
    // Os números oficiais (SNS 24 e 112) vêm com a aplicação e não podem ser alterados.
    val oficial: Boolean get() = chave != null
}
