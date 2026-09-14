package br.com.receitanamedida.core.domain.repository

import br.com.receitanamedida.core.domain.model.DraftState
import kotlinx.coroutines.flow.Flow

interface DraftRepository {
    val draft: Flow<DraftState>

    suspend fun save(draft: DraftState)

    suspend fun clear()
}
