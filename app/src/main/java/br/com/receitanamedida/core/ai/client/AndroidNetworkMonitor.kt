package br.com.receitanamedida.core.ai.client

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.core.content.getSystemService

class AndroidNetworkMonitor(
    private val context: Context,
) : NetworkMonitor {
    override fun isOnline(): Boolean {
        val manager = context.getSystemService<ConnectivityManager>() ?: return true
        val capabilities = manager.getNetworkCapabilities(manager.activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
