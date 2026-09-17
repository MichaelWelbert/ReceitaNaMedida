package br.com.receitanamedida.core.ai.client

fun interface CallableInvoker {
    suspend fun call(payload: String): String
}

class CallableException(
    val code: String,
    val details: Map<*, *>?,
) : Exception(code)
