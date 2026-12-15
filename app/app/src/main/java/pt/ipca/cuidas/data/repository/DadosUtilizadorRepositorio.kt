// RF03: apaga os dados pessoais (base de dados Room e fotografias), para o ViewModel não chamar o Room diretamente.
package pt.ipca.cuidas.data.repository

import android.content.Context
import pt.ipca.cuidas.data.local.CuidasBd
import pt.ipca.cuidas.utils.Fotos

class DadosUtilizadorRepositorio(private val context: Context, private val bd: CuidasBd) {

    // Medicação, tomas, respostas, dúvidas, eventos, contactos pessoais e fotografias.
    fun apagarTudo() {
        bd.apagarDadosDoUtilizador()
        Fotos.apagarTodas(context)
    }
}
