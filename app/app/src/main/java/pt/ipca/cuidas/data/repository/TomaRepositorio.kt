// Tomas confirmadas (RF11): uma por horário e por dia.
package pt.ipca.cuidas.data.repository

import java.time.LocalDate
import pt.ipca.cuidas.data.local.CuidasBd
import pt.ipca.cuidas.data.local.entidades.TomaEntidade
import pt.ipca.cuidas.models.TomaDoDia

class TomaRepositorio(bd: CuidasBd, private val medicamentos: MedicamentoRepositorio) {

    private val dao = bd.tomaDao()

    // Tomas previstas para um dia, com a hora em que foram confirmadas.
    fun tomasDoDia(dia: LocalDate = LocalDate.now()): List<TomaDoDia> {
        val confirmadas = dao.doDia(dia.toString()).associate { it.horarioId to it.confirmadaEm }
        return medicamentos.ativos(dia)
            .flatMap { m -> m.horarios.map { h -> TomaDoDia(m, h, confirmadas[h.id]) } }
            .sortedBy { it.horario.minutosDoDia() }
    }

    // Confirma a toma; devolve false se já estava confirmada.
    fun confirmar(horarioId: Long, dia: LocalDate = LocalDate.now()): Boolean =
        dao.inserir(TomaEntidade(horarioId = horarioId, dia = dia.toString(), confirmadaEm = System.currentTimeMillis())) != -1L

    // Desfaz a confirmação de uma toma.
    fun desfazer(horarioId: Long, dia: LocalDate = LocalDate.now()) = dao.apagar(horarioId, dia.toString())

    // Horários confirmados em cada dia de um intervalo.
    fun confirmadasEntre(inicio: LocalDate, fim: LocalDate): Map<LocalDate, Set<Long>> =
        dao.entre(inicio.toString(), fim.toString())
            .groupBy({ LocalDate.parse(it.dia) }, { it.horarioId })
            .mapValues { it.value.toSet() }
}
