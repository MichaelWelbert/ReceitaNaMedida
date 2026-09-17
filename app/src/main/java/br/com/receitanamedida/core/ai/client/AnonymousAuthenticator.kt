package br.com.receitanamedida.core.ai.client

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface AnonymousAuthGateway {
    fun isSignedIn(): Boolean

    suspend fun signInAnonymously()
}

class AnonymousAuthenticator(
    private val gateway: AnonymousAuthGateway,
) {
    private val mutex = Mutex()
    private var signInInFlight: CompletableDeferred<Unit>? = null

    suspend fun ensureSignedIn() {
        if (gateway.isSignedIn()) return

        // So quem cria o CompletableDeferred (o lider) de fato chama o gateway;
        // chamadas concorrentes encontram signInInFlight ja setado e apenas aguardam o mesmo resultado.
        val newDeferred = CompletableDeferred<Unit>()
        val deferred = mutex.withLock { signInInFlight ?: newDeferred.also { signInInFlight = it } }

        if (deferred !== newDeferred) {
            deferred.await()
            return
        }

        try {
            gateway.signInAnonymously()
            deferred.complete(Unit)
        } catch (error: Throwable) {
            deferred.completeExceptionally(error)
            throw error
        } finally {
            // Libera o slot para que uma falha nao deixe a classe travada: a proxima
            // chamada podera tentar login de novo.
            mutex.withLock {
                if (signInInFlight === deferred) signInInFlight = null
            }
        }
    }
}
