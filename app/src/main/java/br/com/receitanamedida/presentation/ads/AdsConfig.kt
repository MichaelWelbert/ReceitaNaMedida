package br.com.receitanamedida.presentation.ads

import br.com.receitanamedida.BuildConfig

/** Centralizes the delivery switch and test units until production inventory is configured. */
object AdsConfig {
    const val appOpenLifetimeMillis = 4 * 60 * 60 * 1_000L

    val isEnabled: Boolean = BuildConfig.ADS_ENABLED_BY_BUILD

    object TestUnitIds {
        const val appOpen = "ca-app-pub-3940256099942544/9257395921"
        const val banner = "ca-app-pub-3940256099942544/9214589741"
        const val interstitial = "ca-app-pub-3940256099942544/1033173712"
        const val rewarded = "ca-app-pub-3940256099942544/5224354917"
    }
}
