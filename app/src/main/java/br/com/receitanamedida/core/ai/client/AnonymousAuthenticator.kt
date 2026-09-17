package br.com.receitanamedida.core.ai.client

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AnonymousAuthenticator(
    private val auth: FirebaseAuth,
) {
    suspend fun ensureSignedIn() {
        if (auth.currentUser != null) return
        auth.signInAnonymously().await()
    }
}
