// Eventos anónimos guardados no SQLite (Room), para os indicadores (RF24 a RF26).
// Nada sai do telemóvel. Os indicadores calculados a partir destes eventos entram com a área profissional.
package pt.ipca.cuidas.data.repository

import java.time.LocalDate
import pt.ipca.cuidas.data.local.CuidasBd
import pt.ipca.cuidas.data.local.entidades.EventoEntidade
import pt.ipca.cuidas.models.TipoEvento

class IndicadoresRepositorio(bd: CuidasBd) {

    private val dao = bd.eventoDao()

    // Os eventos não levam identificador: só o tipo, o conteúdo e o dia.
    fun registar(tipo: TipoEvento, conteudoId: Long? = null, valor: String? = null, nota: Int? = null) {
        dao.inserir(EventoEntidade(tipo = tipo.name, conteudoId = conteudoId, valor = valor, nota = nota, dia = LocalDate.now().toString()))
    }
}
