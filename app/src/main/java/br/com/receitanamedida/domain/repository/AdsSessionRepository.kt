package br.com.receitanamedida.domain.repository

import br.com.receitanamedida.domain.ads.AdsSession

interface AdsSessionRepository {
    suspend fun lastBackgroundAt(): Long?
    suspend fun recordBackground(time: Long)
    suspend fun recordAppOpen(time: Long)
    suspend fun startSession(now: Long): SessionStart

    data class SessionStart(val session: AdsSession, val lastAppOpen: Long?)
}
