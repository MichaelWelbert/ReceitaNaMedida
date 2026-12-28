package br.com.receitanamedida.data.api.recipe

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AnonymousAuthenticatorTest {
    // Um SupervisorJob proprio, mas no mesmo dispatcher de teste: isola a falha do login
    // (que nao pode cancelar o job "pai" do teste) sem perder o controle do tempo virtual
    // do runTest, que e o que permite ao advanceUntilIdle() segurar as chamadas no gate.
    private fun TestScope.detachedTestScope(): CoroutineScope =
        CoroutineScope(coroutineContext + SupervisorJob())

    @Test
    fun `nao tenta login quando ja existe sessao`() = runTest {
        val gateway = FakeAnonymousAuthGateway(signedIn = true)
        val authenticator = AnonymousAuthenticator(gateway, scope = detachedTestScope())

        authenticator.ensureSignedIn()

        assertThat(gateway.signInCallCount).isEqualTo(0)
    }

    @Test
    fun `faz login quando nao existe sessao`() = runTest {
        val gateway = FakeAnonymousAuthGateway(signedIn = false)
        val authenticator = AnonymousAuthenticator(gateway, scope = detachedTestScope())

        authenticator.ensureSignedIn()

        assertThat(gateway.signInCallCount).isEqualTo(1)
        assertThat(gateway.signedIn).isTrue()
    }

    @Test
    fun `varias chamadas concorrentes resultam em um unico login`() = runTest {
        val gateway = FakeAnonymousAuthGateway(signedIn = false)
        gateway.hold()
        val authenticator = AnonymousAuthenticator(gateway, scope = detachedTestScope())

        val jobs = List(5) { async { authenticator.ensureSignedIn() } }
        // deixa as 5 chamadas avancarem ate ficarem presas no gate, antes de liberar
        advanceUntilIdle()
        assertThat(gateway.signInCallCount).isEqualTo(1)

        gateway.release()
        advanceUntilIdle()
        jobs.forEach { it.await() }

        assertThat(gateway.signInCallCount).isEqualTo(1)
    }

    @Test
    fun `falha no login propaga excecao para o chamador`() = runTest {
        val gateway = FakeAnonymousAuthGateway(signedIn = false, shouldFail = true)
        val authenticator = AnonymousAuthenticator(gateway, scope = detachedTestScope())

        var caught: Throwable? = null
        try {
            authenticator.ensureSignedIn()
        } catch (error: Throwable) {
            caught = error
        }

        assertThat(caught).isInstanceOf(IllegalStateException::class.java)
    }

    @Test
    fun `depois de uma falha uma nova chamada tenta login novamente`() = runTest {
        val gateway = FakeAnonymousAuthGateway(signedIn = false, shouldFail = true)
        val authenticator = AnonymousAuthenticator(gateway, scope = detachedTestScope())

        try {
            authenticator.ensureSignedIn()
        } catch (error: IllegalStateException) {
            // esperado nesta primeira tentativa
        }

        gateway.shouldFail = false
        authenticator.ensureSignedIn()

        assertThat(gateway.signInCallCount).isEqualTo(2)
        assertThat(gateway.signedIn).isTrue()
    }

    @Test
    fun `falha no login sob concorrencia propaga excecao para todos os chamadores`() = runTest {
        val gateway = FakeAnonymousAuthGateway(signedIn = false, shouldFail = true)
        gateway.hold()
        val authenticator = AnonymousAuthenticator(gateway, scope = detachedTestScope())

        // supervisorScope evita que a falha de um chamador cancele os demais, que na
        // producao rodam em escopos independentes (ex.: ViewModels diferentes).
        supervisorScope {
            val jobs = List(5) { async { authenticator.ensureSignedIn() } }
            // deixa as 5 chamadas avancarem ate ficarem presas no gate, antes de liberar
            advanceUntilIdle()
            assertThat(gateway.signInCallCount).isEqualTo(1)

            gateway.release()
            advanceUntilIdle()

            jobs.forEach { job ->
                var caught: Throwable? = null
                try {
                    job.await()
                } catch (error: Throwable) {
                    caught = error
                }
                assertThat(caught).isInstanceOf(IllegalStateException::class.java)
            }
            assertThat(gateway.signInCallCount).isEqualTo(1)
        }
    }

    @Test
    fun `cancelamento de um chamador nao impede os demais de obter a sessao`() = runTest {
        val gateway = FakeAnonymousAuthGateway(signedIn = false)
        gateway.hold()
        val authenticator = AnonymousAuthenticator(gateway, scope = detachedTestScope())

        val jobs = List(5) { async { authenticator.ensureSignedIn() } }
        // deixa as 5 chamadas avancarem ate ficarem presas no gate, antes de cancelar uma delas
        advanceUntilIdle()
        assertThat(gateway.signInCallCount).isEqualTo(1)

        val cancelled = jobs.first()
        cancelled.cancel()
        gateway.release()
        advanceUntilIdle()

        val remaining = jobs.drop(1)
        remaining.forEach { it.await() }

        assertThat(cancelled.isCancelled).isTrue()
        assertThat(gateway.signInCallCount).isEqualTo(1)
        assertThat(gateway.signedIn).isTrue()
    }

    private class FakeAnonymousAuthGateway(
        var signedIn: Boolean,
        var shouldFail: Boolean = false,
    ) : AnonymousAuthGateway {
        var signInCallCount = 0
            private set

        // Por padrao ja completo, para que os testes sequenciais nao precisem liberar nada;
        // hold() troca por um gate pendente quando o teste quer forcar a concorrencia real.
        private var gate = CompletableDeferred(Unit)

        override fun isSignedIn(): Boolean = signedIn

        override suspend fun signInAnonymously() {
            signInCallCount++
            gate.await()
            if (shouldFail) {
                throw IllegalStateException("falha simulada")
            }
            signedIn = true
        }

        fun hold() {
            gate = CompletableDeferred()
        }

        fun release() {
            gate.complete(Unit)
        }
    }
}
