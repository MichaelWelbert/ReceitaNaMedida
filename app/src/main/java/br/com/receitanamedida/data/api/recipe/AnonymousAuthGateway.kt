package br.com.receitanamedida.data.api.recipe

interface AnonymousAuthGateway {
    fun isSignedIn(): Boolean

    suspend fun signInAnonymously()
}
