// Contactos importantes em SQLite (Room), incluindo os números usados pelos sinais de alerta.
package pt.ipca.cuidas.data.repository

import pt.ipca.cuidas.data.local.CuidasBd
import pt.ipca.cuidas.data.local.entidades.ContactoEntidade
import pt.ipca.cuidas.models.Contacto
import pt.ipca.cuidas.models.TipoContacto

// Os contactos da pessoa aparecem depois dos números oficiais dentro de cada grupo.
private const val ORDEM_PESSOAIS = 10

class ContactoRepositorio(bd: CuidasBd) {

    private val dao = bd.contactoDao()

    // Consultas dos contactos.
    fun listar(): List<Contacto> = dao.listar().map { it.paraContacto() }

    fun obter(id: Long): Contacto? = dao.obter(id)?.paraContacto()

    fun porChave(chave: String): Contacto? = dao.porChave(chave)?.paraContacto()

    // Insere ou atualiza um contacto.
    fun guardar(contacto: Contacto) {
        val existente = if (contacto.id == 0L) null else dao.obter(contacto.id)
        if (existente?.chave != null) return
        val entidade = ContactoEntidade(
            id = existente?.id ?: 0,
            nome = contacto.nome.trim(),
            numero = contacto.numero.trim(),
            tipo = contacto.tipo.name,
            ordem = ORDEM_PESSOAIS,
        )
        if (existente == null) dao.inserir(entidade) else dao.atualizar(entidade)
    }

    // Apaga um contacto (o SNS 24 e o 112 não se apagam).
    fun apagar(id: Long) = dao.apagar(id)

    // Função pura: linha da tabela → modelo da app.
    private fun ContactoEntidade.paraContacto() = Contacto(id, nome, numero, TipoContacto.de(tipo), chave)
}
