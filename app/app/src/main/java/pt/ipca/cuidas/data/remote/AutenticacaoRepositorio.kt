// Login e registo com a conta Google, através do Firebase Auth.
// Com o Google, registar e entrar é o mesmo passo: na primeira vez a conta é criada.
// O Firebase guarda a sessão no telemóvel, por isso depois da primeira vez a app abre sem internet.
package pt.ipca.cuidas.data.remote

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.CredentialOption
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.gms.tasks.Tasks
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pt.ipca.cuidas.R

private const val TAG = "CuidasLogin"

class AutenticacaoRepositorio {

    private val auth = FirebaseAuth.getInstance()

    // Utilizador com sessão iniciada (fica guardado no telemóvel, funciona offline). null se ainda não entrou.
    fun utilizador(): FirebaseUser? = auth.currentUser

    // Pede uma conta Google ao telemóvel e entra no Firebase com essa conta.
    // O context tem de ser o do ecrã (Activity), porque a janela abre por cima dele.
    // Tenta por esta ordem, e passa à seguinte se a anterior falhar (sem ser o utilizador a cancelar):
    // 1. contas Google que já entraram nesta app; 2. qualquer conta Google do telemóvel;
    // 3. o botão "Iniciar sessão com o Google" (abre a janela da Google e permite juntar conta).
    suspend fun entrarComGoogle(context: Context): FirebaseUser {
        val webClientId = context.getString(R.string.default_web_client_id)
        val opcoes: List<CredentialOption> = listOf(
            GetGoogleIdOption.Builder()
                .setServerClientId(webClientId)
                .setFilterByAuthorizedAccounts(true)
                .setAutoSelectEnabled(false)
                .build(),
            GetGoogleIdOption.Builder()
                .setServerClientId(webClientId)
                .setFilterByAuthorizedAccounts(false)
                .setAutoSelectEnabled(false)
                .build(),
            GetSignInWithGoogleOption.Builder(webClientId).build(),
        )
        val gestor = CredentialManager.create(context)
        var ultimoErro: GetCredentialException? = null
        for ((i, opcao) in opcoes.withIndex()) {
            val credencial = try {
                Log.d(TAG, "A pedir a conta Google (forma ${i + 1} de ${opcoes.size})")
                val pedido = GetCredentialRequest.Builder().addCredentialOption(opcao).build()
                gestor.getCredential(context, pedido).credential
            } catch (e: GetCredentialCancellationException) {
                Log.d(TAG, "Cancelado pelo utilizador")
                throw e
            } catch (e: GetCredentialException) {
                Log.w(TAG, "Forma ${i + 1} falhou: ${e.type} ${e.message}")
                ultimoErro = e
                continue
            }
            Log.d(TAG, "Conta Google recebida, a entrar no Firebase")
            return entrarNoFirebase(credencial)
        }
        throw ultimoErro ?: IllegalStateException("Não foi possível entrar.")
    }

    private suspend fun entrarNoFirebase(credencial: androidx.credentials.Credential): FirebaseUser {
        if (credencial !is CustomCredential || credencial.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            throw IllegalStateException("A conta escolhida não é uma conta Google.")
        }
        val token = GoogleIdTokenCredential.createFrom(credencial.data).idToken
        val firebase = GoogleAuthProvider.getCredential(token, null)
        // Com limite de tempo, para o ecrã não ficar preso em "A entrar..." se o Firebase não responder.
        val resultado = withContext(Dispatchers.IO) {
            Tasks.await(auth.signInWithCredential(firebase), 30, TimeUnit.SECONDS)
        }
        Log.d(TAG, "Entrou no Firebase: ${resultado.user?.uid}")
        return resultado.user ?: throw IllegalStateException("Não foi possível entrar.")
    }
}
