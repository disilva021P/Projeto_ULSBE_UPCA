// Nomes mostrados na área profissional para os tipos, módulos, ações, estados e perfis guardados no SQLite.
package pt.ipca.cuidas.models.backoffice

val TIPOS = listOf(
    OpcaoLista("ARTIGO", "Artigo de um módulo"),
    OpcaoLista("PERGUNTA", "Pergunta de compreensão"),
    OpcaoLista("TERMO", "Termo do dicionário"),
    OpcaoLista("PERCURSO", "Percurso do dia a dia"),
    OpcaoLista("SINAL", "Sinal de alerta"),
)

val MODULOS = listOf(
    OpcaoLista("RECONCILIACAO_MEDICACAO", "Reconciliação da medicação"),
    OpcaoLista("ERROS_MEDICACAO", "Erros de medicação"),
    OpcaoLista("USO_SEGURO_MEDICAMENTO", "Uso seguro do medicamento"),
    OpcaoLista("COMUNICACAO_PROFISSIONAIS", "Comunicação com os profissionais"),
    OpcaoLista("PARTICIPACAO_DOENTE", "Participação do doente"),
    OpcaoLista("GERAL", "Geral"),
)

val ACOES = listOf(
    OpcaoLista("SEGUINTE", "Passar à pergunta seguinte"),
    OpcaoLista("FICAR_EM_CASA", "Ficar em casa e fazer o indicado"),
    OpcaoLista("LIGAR_SNS24", "Ligar para o SNS 24"),
    OpcaoLista("LIGAR_112", "Ligar 112"),
)

val ESTADOS = listOf(
    OpcaoLista("RASCUNHO", "Rascunho"),
    OpcaoLista("PENDENTE", "A aguardar aprovação"),
    OpcaoLista("APROVADA", "Publicada"),
    OpcaoLista("REJEITADA", "Rejeitada"),
    OpcaoLista("SUBSTITUIDA", "Substituída"),
)

val PERFIS = listOf(
    OpcaoLista("EDITOR", "Editor"),
    OpcaoLista("APROVADOR", "Aprovador"),
    OpcaoLista("ADMIN", "Editor e aprovador"),
)

// Estados em que a versão ainda se pode alterar.
val ESTADOS_ABERTOS = setOf("RASCUNHO", "PENDENTE", "REJEITADA")

// Nome de um valor numa das listas; sem correspondência fica o próprio valor.
fun List<OpcaoLista>.nome(valor: String?): String = firstOrNull { it.valor == valor }?.nome ?: valor.orEmpty()

fun perfilPodeEditar(perfil: String) = perfil == "EDITOR" || perfil == "ADMIN"

fun perfilPodeAprovar(perfil: String) = perfil == "APROVADOR" || perfil == "ADMIN"
