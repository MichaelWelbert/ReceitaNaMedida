package br.com.receitanamedida.core.entitlement

import br.com.receitanamedida.core.ai.client.AnonymousAuthenticator
import br.com.receitanamedida.core.ai.model.EntitlementState
import br.com.receitanamedida.core.ai.model.SubscriptionPlan
import com.google.firebase.functions.FirebaseFunctions
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/** The backend owns quota and subscription state; this cache only feeds the UI. */
@Singleton
class EntitlementRepository @Inject constructor(
    private val functions: FirebaseFunctions,
    private val authenticator: AnonymousAuthenticator,
) {
    private val mutableState = MutableStateFlow(EntitlementState())
    val state: StateFlow<EntitlementState> = mutableState.asStateFlow()

    suspend fun refresh(): EntitlementState? = call("getUsage", emptyMap())

    suspend fun claimRewardedCredit(rewardEventId: String): EntitlementState? =
        call("claimRewardedCredit", mapOf("rewardEventId" to rewardEventId))

    suspend fun setDebugPlan(plan: SubscriptionPlan): EntitlementState? =
        call("setDebugPlan", mapOf("plan" to plan.name.uppercase()))

    fun update(state: EntitlementState?) {
        state?.let { mutableState.value = it }
    }

    private suspend fun call(function: String, data: Map<String, Any>): EntitlementState? {
        authenticator.ensureSignedIn()
        val result = functions.getHttpsCallable(function).call(data).await()
        val response = result.data as? Map<*, *> ?: return null
        return EntitlementState.fromWire(response["usage"] as? Map<*, *>)?.also(::update)
    }
}
