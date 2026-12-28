package br.com.receitanamedida.domain.ads

data class AdsSession(
    val id: Long,
    val number: Int,
    val appOpenShown: Boolean = false,
    val interstitialShown: Boolean = false,
)
