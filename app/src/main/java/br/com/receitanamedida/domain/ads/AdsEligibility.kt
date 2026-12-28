package br.com.receitanamedida.domain.ads

import br.com.receitanamedida.domain.model.EntitlementState

object AdsEligibility {
    const val sessionTimeoutMillis = 30 * 60 * 1_000L
    const val appOpenCooldownMillis = 4 * 60 * 60 * 1_000L
    /** Session two is the first one eligible: the first full app session stays ad-free. */
    const val firstEligibleSession = 2

    fun shouldStartSession(lastBackground: Long?, now: Long): Boolean =
        lastBackground != null && now - lastBackground >= sessionTimeoutMillis

    fun canStartSession(entitlement: EntitlementState): Boolean =
        entitlement.loaded && !entitlement.isPremium

    fun canShowAppOpen(
        session: AdsSession?,
        lastShownAtMillis: Long?,
        nowMillis: Long,
    ): Boolean = session != null &&
        session.number >= firstEligibleSession &&
        !session.appOpenShown &&
        (lastShownAtMillis == null || nowMillis - lastShownAtMillis >= appOpenCooldownMillis)

    fun canShowInterstitial(session: AdsSession?): Boolean =
        session != null &&
            session.number >= firstEligibleSession &&
            !session.interstitialShown
}
