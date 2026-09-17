package br.com.receitanamedida.core.ai.client

import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await

class FirebaseCallableInvoker(
    private val functions: FirebaseFunctions,
    private val authenticator: AnonymousAuthenticator,
) : CallableInvoker {
    override suspend fun call(payload: String): String {
        // A Function exige request.auth; garantir a sessao aqui evita a corrida
        // de uma primeira chamada disparada antes do login anonimo terminar.
        authenticator.ensureSignedIn()

        val result = functions
            .getHttpsCallable("adaptRecipe")
            .call(mapOf("payload" to payload))
            .await()

        @Suppress("UNCHECKED_CAST")
        val data = result.data as? Map<String, Any?>
            ?: error("Resposta da function em formato inesperado.")
        return data["payload"] as? String
            ?: error("Resposta da function sem payload.")
    }
}
