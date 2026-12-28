package br.com.receitanamedida.data.api.recipe

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class FirebaseAnonymousAuthGateway(
    private val auth: FirebaseAuth,
) : AnonymousAuthGateway {
    override fun isSignedIn(): Boolean = auth.currentUser != null

    override suspend fun signInAnonymously() {
        auth.signInAnonymously().await()
    }
}
