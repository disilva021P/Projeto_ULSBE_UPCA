// Resumo das palavras passe dos profissionais: guarda-se só um sal aleatório e o SHA-256, nunca o texto.
package pt.ipca.cuidas.data.local

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

object PalavraPasse {

    // Devolve "sal:resumo" para guardar na tabela profissional.
    fun resumir(palavraPasse: String): String {
        val sal = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val salTexto = Base64.getEncoder().encodeToString(sal)
        return "$salTexto:${sha256(salTexto, palavraPasse)}"
    }

    // Confirma uma palavra passe escrita com o valor guardado.
    fun confere(palavraPasse: String, guardado: String): Boolean {
        val partes = guardado.split(":")
        if (partes.size != 2 || palavraPasse.isEmpty()) return false
        return MessageDigest.isEqual(sha256(partes[0], palavraPasse).toByteArray(), partes[1].toByteArray())
    }

    private fun sha256(sal: String, palavraPasse: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest("$sal:$palavraPasse".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
