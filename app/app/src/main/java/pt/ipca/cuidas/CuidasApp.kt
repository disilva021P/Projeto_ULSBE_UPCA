// Aplicação CUIDAS: sem conta nem início de sessão; os dados do utilizador ficam no telemóvel (Room).
package pt.ipca.cuidas

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import pt.ipca.cuidas.lembretes.Notificacoes

// @HiltAndroidApp: arranca o Hilt, que passa a criar os objetos do AppModule (base de dados, repositórios, ...).
@HiltAndroidApp
class CuidasApp : Application() {

    // Cria o canal das notificações quando a app arranca.
    override fun onCreate() {
        super.onCreate()
        Notificacoes.criarCanal(this)
    }
}
