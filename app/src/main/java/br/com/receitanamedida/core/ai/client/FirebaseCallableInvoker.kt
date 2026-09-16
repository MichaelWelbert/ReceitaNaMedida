package br.com.receitanamedida.core.ai.client

import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await

class FirebaseCallableInvoker(
    private val functions: FirebaseFunctions,
) : CallableInvoker {
    override suspend fun call(payload: String): String {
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
