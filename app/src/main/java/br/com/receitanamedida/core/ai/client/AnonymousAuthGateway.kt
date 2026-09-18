package br.com.receitanamedida.core.ai.client

interface AnonymousAuthGateway {
    fun isSignedIn(): Boolean

    suspend fun signInAnonymously()
}
