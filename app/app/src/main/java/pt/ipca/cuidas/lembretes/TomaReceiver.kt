// Botão "Já tomei" da notificação (RF11).
package pt.ipca.cuidas.lembretes

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import pt.ipca.cuidas.di.objetosLembretes
import pt.ipca.cuidas.models.TipoEvento

class TomaReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val horarioId = intent.getLongExtra(EXTRA_HORARIO, -1L)
        if (horarioId < 0) return
        emSegundoPlano {
            val c = objetosLembretes(context)
            if (c.tomas().confirmar(horarioId)) c.indicadores().registar(TipoEvento.TOMA_CONFIRMADA)
            Notificacoes.fechar(context, horarioId)
        }
    }
}
