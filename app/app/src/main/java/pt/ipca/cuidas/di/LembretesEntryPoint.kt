// Os BroadcastReceivers dos lembretes não são criados pelo Hilt, por isso pedem os objetos através deste EntryPoint.
package pt.ipca.cuidas.di

import android.content.Context
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import pt.ipca.cuidas.data.repository.MedicamentoRepositorio
import pt.ipca.cuidas.data.repository.TomaRepositorio
import pt.ipca.cuidas.lembretes.AgendadorLembretes

@EntryPoint
@InstallIn(SingletonComponent::class)
interface LembretesEntryPoint {
    fun medicamentos(): MedicamentoRepositorio
    fun tomas(): TomaRepositorio
    fun agendador(): AgendadorLembretes
}

// Atalho usado pelos receivers: objetosLembretes(context).agendador() ...
fun objetosLembretes(context: Context): LembretesEntryPoint =
    EntryPointAccessors.fromApplication(context.applicationContext, LembretesEntryPoint::class.java)
