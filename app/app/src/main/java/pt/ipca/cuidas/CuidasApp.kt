// Aplicação CUIDAS: sem conta nem início de sessão; os dados do utilizador ficam no telemóvel.
// @HiltAndroidApp liga o Hilt à aplicação (os objetos partilhados vêm do di/AppModule).
package pt.ipca.cuidas

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import pt.ipca.cuidas.lembretes.Notificacoes

@HiltAndroidApp
class CuidasApp : Application() {

    // Cria o canal das notificações quando a app arranca.
    override fun onCreate() {
        super.onCreate()
        Notificacoes.criarCanal(this)
    }
}
