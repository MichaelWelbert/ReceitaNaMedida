package br.com.receitanamedida.core.ads

import br.com.receitanamedida.BuildConfig

/** Centralizes the delivery switch and test units until production inventory is configured. */
object AdsConfig {
    const val sessionTimeoutMillis = 30 * 60 * 1_000L
    const val appOpenCooldownMillis = 4 * 60 * 60 * 1_000L
    const val appOpenLifetimeMillis = 4 * 60 * 60 * 1_000L
    /** Session two is the first one eligible: the first full app session stays ad-free. */
    const val firstEligibleSession = 2

    val isEnabled: Boolean = BuildConfig.ADS_ENABLED_BY_BUILD

    object TestUnitIds {
        const val appOpen = "ca-app-pub-3940256099942544/9257395921"
        const val banner = "ca-app-pub-3940256099942544/9214589741"
        const val interstitial = "ca-app-pub-3940256099942544/1033173712"
        const val rewarded = "ca-app-pub-3940256099942544/5224354917"
    }
}

enum class IntegratedAdPlacement {
    Home,
    QuickConversion,
    AdaptRecipe,
    SavedRecipes,
    Settings,
}

data class AdsSession(
    val id: Long,
    val number: Int,
    val appOpenShown: Boolean = false,
    val interstitialShown: Boolean = false,
)

object AdsEligibility {
    fun canShowAppOpen(
        session: AdsSession?,
        lastShownAtMillis: Long?,
        nowMillis: Long,
    ): Boolean = session != null &&
        session.number >= AdsConfig.firstEligibleSession &&
        !session.appOpenShown &&
        (lastShownAtMillis == null || nowMillis - lastShownAtMillis >= AdsConfig.appOpenCooldownMillis)

    fun canShowInterstitial(session: AdsSession?): Boolean =
        session != null &&
            session.number >= AdsConfig.firstEligibleSession &&
            !session.interstitialShown
}
