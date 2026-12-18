// Medicamentos e horários guardados no SQLite do telemóvel, através do Room (RF05).
package pt.ipca.cuidas.data.repository

import java.time.LocalDate
import java.util.concurrent.Callable
import pt.ipca.cuidas.data.local.CuidasBd
import pt.ipca.cuidas.data.local.entidades.HorarioEntidade
import pt.ipca.cuidas.data.local.entidades.MedicamentoEntidade
import pt.ipca.cuidas.models.Horario
import pt.ipca.cuidas.models.Medicamento
import pt.ipca.cuidas.toLocalDateOrNull

class MedicamentoRepositorio(private val bd: CuidasBd) {

    private val dao = bd.medicamentoDao()

    // Todos os medicamentos com os seus horários, por ordem alfabética.
    fun listarTodos(): List<Medicamento> {
        val horarios = dao.horarios().groupBy({ it.medicamentoId }, { Horario(it.id, it.hora, it.minuto) })
        return dao.listar().map { m ->
            Medicamento(
                id = m.id,
                nome = m.nome,
                dose = m.dose,
                paraQueServe = m.paraQueServe,
                foto = m.foto,
                horarios = horarios[m.id].orEmpty(),
                dataInicio = m.dataInicio.toLocalDateOrNull() ?: LocalDate.now(),
                dataFim = m.dataFim.toLocalDateOrNull(),
                cnpem = m.cnpem,
            )
        }
    }


    // Medicamentos em toma num dia.
    fun ativos(dia: LocalDate = LocalDate.now()): List<Medicamento> = listarTodos().filter { it.ativoEm(dia) }

    fun obter(id: Long): Medicamento? = listarTodos().firstOrNull { it.id == id }

    // Medicamento a que pertence um horário (usado pelos lembretes).
    fun obterPorHorario(horarioId: Long): Pair<Medicamento, Horario>? {
        for (m in listarTodos()) {
            val h = m.horarios.firstOrNull { it.id == horarioId }
            if (h != null) return m to h
        }
        return null
    }

    // Horários que ainda podem tocar: os de medicamentos sem data de término ou que ainda não terminaram.
    fun horariosPorTerminar(hoje: LocalDate = LocalDate.now()): List<Horario> =
        listarTodos().filter { !it.terminado(hoje) }.flatMap { it.horarios }

    // Insere ou atualiza o medicamento e os horários numa só transação.
    fun guardar(m: Medicamento): Long = bd.runInTransaction(Callable {
        val existente = if (m.id == 0L) null else dao.obter(m.id)
        val entidade = MedicamentoEntidade(
            id = existente?.id ?: 0,
            nome = m.nome.trim(),
            dose = m.dose.trim(),
            paraQueServe = m.paraQueServe,
            foto = m.foto,
            criadoEm = existente?.criadoEm ?: System.currentTimeMillis(),
            dataInicio = m.dataInicio.toString(),
            dataFim = m.dataFim?.toString(),
            cnpem = m.cnpem,
        )
        val id = if (existente == null) dao.inserir(entidade) else entidade.id.also { dao.atualizar(entidade) }
        atualizarHorarios(id, m.horarios)
        id
    })

    // Apaga o medicamento; os horários e as tomas vão em cascata.
    fun apagar(id: Long) = dao.apagar(id)

    // Mantém os horários que não mudaram, para não perder as tomas já confirmadas.
    private fun atualizarHorarios(medicamentoId: Long, horarios: List<Horario>) {
        val existentes = dao.horariosDe(medicamentoId).associate { it.hora * 60 + it.minuto to it.id }
        val novos = horarios.map { it.minutosDoDia() }.toSet()
        for ((minutos, horarioId) in existentes) {
            if (minutos !in novos) dao.apagarHorario(horarioId)
        }
        for (minutos in novos - existentes.keys) {
            dao.inserirHorario(HorarioEntidade(medicamentoId = medicamentoId, hora = minutos / 60, minuto = minutos % 60))
        }
    }
}
