package br.com.receitanamedida.data.network

fun interface NetworkMonitor {
    fun isOnline(): Boolean
}
