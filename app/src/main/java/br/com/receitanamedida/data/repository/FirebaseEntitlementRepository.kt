package br.com.receitanamedida.data.repository

import br.com.receitanamedida.data.api.recipe.AnonymousAuthenticator
import br.com.receitanamedida.data.api.recipe.parseUsage
import br.com.receitanamedida.domain.model.EntitlementState
import br.com.receitanamedida.domain.model.SubscriptionPlan
import br.com.receitanamedida.domain.repository.EntitlementRepository
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/** The backend owns quota and subscription state; this cache only feeds the UI. */
@Singleton
class FirebaseEntitlementRepository @Inject constructor(
    private val functions: FirebaseFunctions,
    private val authenticator: AnonymousAuthenticator,
    private val usage: UsageStore,
) : EntitlementRepository {

    override val state: StateFlow<EntitlementState> = usage.state

    override suspend fun refresh(): EntitlementState? = call("getUsage", emptyMap())

    override suspend fun claimRewardedCredit(rewardEventId: String): EntitlementState? =
        call("claimRewardedCredit", mapOf("rewardEventId" to rewardEventId))

    override suspend fun setDebugPlan(plan: SubscriptionPlan): EntitlementState? =
        call("setDebugPlan", mapOf("plan" to plan.name.uppercase()))

    private suspend fun call(function: String, data: Map<String, Any>): EntitlementState? {
        authenticator.ensureSignedIn()
        val result = functions.getHttpsCallable(function).call(data).await()
        val response = result.data as? Map<*, *> ?: return null
        return parseUsage(response["usage"] as? Map<*, *>)?.also(usage::update)
    }
}
