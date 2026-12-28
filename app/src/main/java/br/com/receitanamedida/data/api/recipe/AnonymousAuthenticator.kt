package br.com.receitanamedida.data.api.recipe

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AnonymousAuthenticator(
    private val gateway: AnonymousAuthGateway,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) {
    private val mutex = Mutex()
    private var signInJob: Deferred<Unit>? = null

    suspend fun ensureSignedIn() {
        if (gateway.isSignedIn()) return

        // O login roda num escopo proprio, desacoplado do escopo de quem chama: assim o
        // cancelamento de um chamador (ex.: ViewModel limpo) so cancela a espera dele,
        // nunca o login em voo nem os demais chamadores aguardando o mesmo resultado.
        // Um job concluido (com sucesso ou falha) fica com isActive = false, entao a
        // proxima chamada cria um novo job automaticamente, permitindo nova tentativa.
        val job = mutex.withLock {
            signInJob?.takeIf { it.isActive } ?: scope.async { gateway.signInAnonymously() }.also { signInJob = it }
        }

        job.await()
    }
}
