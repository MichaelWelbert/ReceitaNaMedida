package br.com.receitanamedida.domain.ads

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AdsEligibilityTest {
    @Test
    fun `app open starts after the first completed session`() {
        val now = 1_000_000L

        assertThat(AdsEligibility.canShowAppOpen(AdsSession(1, 1), null, now)).isFalse()
        assertThat(AdsEligibility.canShowAppOpen(AdsSession(1, 2), null, now)).isTrue()
    }

    @Test
    fun `app open observes the per session and four hour limits`() {
        val now = 20_000_000L

        assertThat(
            AdsEligibility.canShowAppOpen(
                session = AdsSession(1, 2, appOpenShown = true),
                lastShownAtMillis = null,
                nowMillis = now,
            ),
        ).isFalse()
        assertThat(
            AdsEligibility.canShowAppOpen(
                session = AdsSession(1, 2),
                lastShownAtMillis = now - AdsEligibility.appOpenCooldownMillis + 1,
                nowMillis = now,
            ),
        ).isFalse()
    }

    @Test
    fun `interstitial is available only once after the first session`() {
        assertThat(AdsEligibility.canShowInterstitial(AdsSession(1, 1))).isFalse()
        assertThat(AdsEligibility.canShowInterstitial(AdsSession(1, 2))).isTrue()
        assertThat(AdsEligibility.canShowInterstitial(AdsSession(1, 2, interstitialShown = true))).isFalse()
    }
}
