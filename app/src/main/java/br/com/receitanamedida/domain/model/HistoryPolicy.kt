package br.com.receitanamedida.domain.model

object HistoryPolicy {
    const val QUICK_RECENT_LIMIT = 5

    fun canSave(savedCount: Int, limit: Int?): Boolean = limit == null || savedCount < limit
}
