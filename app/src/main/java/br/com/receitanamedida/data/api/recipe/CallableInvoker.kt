package br.com.receitanamedida.data.api.recipe

data class CallableResponse(
    val payload: String,
    val remaining: Int? = null,
    val usage: Map<*, *>? = null,
)

fun interface CallableInvoker {
    suspend fun call(payload: String): CallableResponse
}

class CallableException(
    val code: String,
    val details: Map<*, *>?,
) : Exception(code)
