package br.com.receitanamedida.data.api.recipe

import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

class FirebaseCallableInvoker(
    private val functions: FirebaseFunctions,
    private val authenticator: AnonymousAuthenticator,
) : CallableInvoker {
    override suspend fun call(payload: String): CallableResponse {
        // A Function exige request.auth; garantir a sessao aqui evita a corrida
        // de uma primeira chamada disparada antes do login anonimo terminar.
        authenticator.ensureSignedIn()

        val result = try {
            functions
                .getHttpsCallable("adaptRecipe")
                .withTimeout(45, TimeUnit.SECONDS)
                .call(mapOf("payload" to payload))
                .await()
        } catch (error: FirebaseFunctionsException) {
            // Traduzir aqui mantem o SDK do Firebase restrito a fronteira de transporte.
            throw CallableException(
                code = error.code.name.lowercase().replace('_', '-'),
                details = error.details as? Map<*, *>,
            )
        }

        @Suppress("UNCHECKED_CAST")
        val data = result.data as? Map<String, Any?>
            ?: error("Resposta da function em formato inesperado.")
        val body = data["payload"] as? String
            ?: error("Resposta da function sem payload.")
        return CallableResponse(
            payload = body,
            remaining = (data["remaining"] as? Number)?.toInt(),
            usage = data["usage"] as? Map<*, *>,
        )
    }
}
