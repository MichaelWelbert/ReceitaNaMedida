package br.com.receitanamedida.domain.repository

import br.com.receitanamedida.domain.model.EntitlementState
import br.com.receitanamedida.domain.model.SubscriptionPlan
import kotlinx.coroutines.flow.StateFlow

interface EntitlementRepository {
    val state: StateFlow<EntitlementState>
    suspend fun refresh(): EntitlementState?
    suspend fun claimRewardedCredit(rewardEventId: String): EntitlementState?
    suspend fun setDebugPlan(plan: SubscriptionPlan): EntitlementState?
}
