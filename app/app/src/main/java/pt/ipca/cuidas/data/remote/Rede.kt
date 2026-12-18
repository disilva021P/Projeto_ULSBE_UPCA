// Diz se o telemóvel tem internet neste momento, e avisa quando muda (StateFlow).
// Usado no ecrã Entrar: na primeira vez é precisa internet para entrar com a conta Google.
package pt.ipca.cuidas.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class Rede(context: Context) {

    private val gestor = context.getSystemService(ConnectivityManager::class.java)

    private val _ligado = MutableStateFlow(temInternetAgora())
    val ligado: StateFlow<Boolean> = _ligado.asStateFlow()

    init {
        // O Android chama estas funções sempre que a rede muda.
        gestor.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { _ligado.value = true }
            override fun onLost(network: Network) { _ligado.value = temInternetAgora() }
        })
    }

    private fun temInternetAgora(): Boolean {
        val capacidades = gestor.getNetworkCapabilities(gestor.activeNetwork) ?: return false
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
