// Wrapper de estado: o resultado de um pedido à camada de dados está sempre num destes três estados.
// A View só tem de saber desenhar estes três casos, venha o dado do Room ou de outro lado.
// (É a única sealed class além da Screen, como no exemplo das aulas.)
package pt.ipca.cuidas.data

sealed class ResultWrapper<out T> {
    object Loading : ResultWrapper<Nothing>()
    data class Success<T>(val data: T) : ResultWrapper<T>()
    data class Error(val message: String) : ResultWrapper<Nothing>()
}
