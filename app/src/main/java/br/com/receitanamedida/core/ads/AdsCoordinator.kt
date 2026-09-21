package br.com.receitanamedida.core.ads

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import br.com.receitanamedida.core.entitlement.EntitlementRepository
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Process-wide owner of ad policy. It never delays navigation waiting for inventory and keeps
 * all SDK work behind the build switch and the backend entitlement.
 */
@Singleton
class AdsCoordinator @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val dataStore: DataStore<Preferences>,
    private val entitlementRepositoryLazy: Lazy<EntitlementRepository>,
) : DefaultLifecycleObserver, Application.ActivityLifecycleCallbacks {
    private val entitlementRepository: EntitlementRepository by lazy { entitlementRepositoryLazy.get() }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _integratedAdsEnabled = MutableStateFlow(false)
    val integratedAdsEnabled: StateFlow<Boolean> = _integratedAdsEnabled.asStateFlow()

    private var application: Application? = null
    private var currentActivity: Activity? = null
    private var session: AdsSession? = null
    private var appOpenPendingForNewSession = false
    private var lastAppOpenShownAtMillis: Long? = null
    private var appOpenAd: AppOpenAd? = null
    private var appOpenLoadStarted = false
    private var appOpenLoadTimeMillis = 0L
    private var appOpenShowing = false
    private var interstitialAd: InterstitialAd? = null
    private var interstitialLoading = false
    private var rewardedAd: RewardedAd? = null
    private var rewardedLoading = false
    private var mobileAdsInitialized = false
    private var consentRequestedForActivity = false
    private var started = false

    fun start(application: Application) {
        if (started || !AdsConfig.isEnabled) return
        started = true
        this.application = application
        application.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        scope.launch {
            runCatching { entitlementRepository.refresh() }
            entitlementRepository.state.collect { entitlement ->
                if (entitlement.loaded && !entitlement.isPremium && session == null) {
                    startFreshProcessSession()
                }
                if (entitlement.isPremium) {
                    _integratedAdsEnabled.value = false
                }
            }
        }
    }

    override fun onStart(owner: LifecycleOwner) {
        if (!started || session == null) return
        scope.launch {
            val backgroundAt = dataStore.data.first()[Keys.lastBackgroundAt]
            if (backgroundAt != null && System.currentTimeMillis() - backgroundAt >= AdsConfig.sessionTimeoutMillis) {
                startNewSession()
                currentActivity?.let(::tryShowAppOpenImmediately)
            }
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        if (!started) return
        scope.launch {
            dataStore.edit { it[Keys.lastBackgroundAt] = System.currentTimeMillis() }
        }
    }

    fun showRecipeResultInterstitial(activity: Activity, onContinue: () -> Unit) {
        if (entitlementRepository.state.value.isPremium || !mobileAdsInitialized || !AdsEligibility.canShowInterstitial(session) || appOpenShowing) {
            onContinue()
            return
        }
        val ad = interstitialAd ?: run {
            loadInterstitial()
            onContinue()
            return
        }
        interstitialAd = null
        session = session?.copy(interstitialShown = true)
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                loadInterstitial()
                onContinue()
            }

            override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                Log.w(TAG, "Interstitial failed to show: ${adError.message}")
                loadInterstitial()
                onContinue()
            }
        }
        ad.show(activity)
    }

    fun showRewarded(
        activity: Activity,
        onRewarded: () -> Unit,
        onUnavailable: () -> Unit,
    ) {
        if (entitlementRepository.state.value.isPremium || !mobileAdsInitialized) {
            onUnavailable()
            return
        }
        val ad = rewardedAd
        if (ad == null) {
            loadRewarded()
            onUnavailable()
            return
        }
        rewardedAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() = loadRewarded()
            override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                Log.w(TAG, "Rewarded failed to show: ${adError.message}")
                loadRewarded()
                onUnavailable()
            }
        }
        ad.show(activity) { onRewarded() }
    }

    private fun startFreshProcessSession() {
        scope.launch { startNewSession() }
    }

    private suspend fun startNewSession() {
        val preferences = dataStore.data.first()
        val number = (preferences[Keys.totalSessionCount] ?: 0) + 1
        val now = System.currentTimeMillis()
        session = AdsSession(id = now, number = number)
        appOpenPendingForNewSession = true
        lastAppOpenShownAtMillis = preferences[Keys.lastAppOpenShownAt]
        dataStore.edit {
            it[Keys.totalSessionCount] = number
            it[Keys.lastSessionStartedAt] = now
            it.remove(Keys.lastBackgroundAt)
        }
        loadAppOpen()
        loadInterstitial()
        loadRewarded()
    }

    private fun requestConsentAndInitialize(activity: Activity) {
        if (!AdsConfig.isEnabled || consentRequestedForActivity) return
        consentRequestedForActivity = true
        val consentInformation = UserMessagingPlatform.getConsentInformation(context)
        consentInformation.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    formError?.let { Log.w(TAG, "Consent form: ${it.message}") }
                    initializeMobileAdsIfAllowed(consentInformation)
                }
            },
            { error ->
                Log.w(TAG, "Consent update failed: ${error.message}")
                initializeMobileAdsIfAllowed(consentInformation)
            },
        )
    }

    private fun initializeMobileAdsIfAllowed(consentInformation: ConsentInformation) {
        if (mobileAdsInitialized || !consentInformation.canRequestAds()) return
        mobileAdsInitialized = true
        MobileAds.initialize(context) {}
        _integratedAdsEnabled.value = true
        loadAppOpen()
        loadInterstitial()
        loadRewarded()
        currentActivity?.let(::tryShowAppOpenImmediately)
    }

    private fun loadAppOpen() {
        if (entitlementRepository.state.value.isPremium || !mobileAdsInitialized || appOpenLoadStarted || hasValidAppOpenAd()) return
        appOpenLoadStarted = true
        AppOpenAd.load(
            context,
            AdsConfig.TestUnitIds.appOpen,
            AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    appOpenLoadTimeMillis = System.currentTimeMillis()
                    appOpenLoadStarted = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.d(TAG, "App open unavailable: ${error.message}")
                    appOpenLoadStarted = false
                }
            },
        )
    }

    private fun tryShowAppOpenImmediately(activity: Activity) {
        if (entitlementRepository.state.value.isPremium || !mobileAdsInitialized || !appOpenPendingForNewSession) return
        // There is one opportunity when a new session reaches foreground. Never show later
        // just because a request finally completed while the user is already using the app.
        appOpenPendingForNewSession = false
        val now = System.currentTimeMillis()
        val ad = appOpenAd
        if (!AdsEligibility.canShowAppOpen(session, lastAppOpenShownAtMillis, now) ||
            appOpenShowing ||
            ad == null ||
            !hasValidAppOpenAd()
        ) {
            return
        }
        appOpenAd = null
        appOpenShowing = true
        session = session?.copy(appOpenShown = true)
        lastAppOpenShownAtMillis = now
        scope.launch { dataStore.edit { it[Keys.lastAppOpenShownAt] = now } }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenShowing = false
                loadAppOpen()
            }

            override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                Log.w(TAG, "App open failed to show: ${adError.message}")
                appOpenShowing = false
                loadAppOpen()
            }
        }
        ad.show(activity)
    }

    private fun hasValidAppOpenAd(): Boolean =
        appOpenAd != null &&
            System.currentTimeMillis() - appOpenLoadTimeMillis < AdsConfig.appOpenLifetimeMillis

    private fun loadInterstitial() {
        if (entitlementRepository.state.value.isPremium || !mobileAdsInitialized || interstitialAd != null || interstitialLoading) return
        interstitialLoading = true
        InterstitialAd.load(
            context,
            AdsConfig.TestUnitIds.interstitial,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    interstitialLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.d(TAG, "Interstitial unavailable: ${error.message}")
                    interstitialLoading = false
                }
            },
        )
    }

    private fun loadRewarded() {
        if (!mobileAdsInitialized || rewardedAd != null || rewardedLoading || entitlementRepository.state.value.isPremium) return
        rewardedLoading = true
        RewardedAd.load(
            context,
            AdsConfig.TestUnitIds.rewarded,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    rewardedLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.d(TAG, "Rewarded unavailable: ${error.message}")
                    rewardedLoading = false
                }
            },
        )
    }

    override fun onActivityResumed(activity: Activity) {
        currentActivity = activity
        requestConsentAndInitialize(activity)
        tryShowAppOpenImmediately(activity)
    }

    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityCreated(activity: Activity, state: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity === activity) currentActivity = null
    }

    private object Keys {
        val totalSessionCount = intPreferencesKey("ads_total_session_count")
        val lastSessionStartedAt = longPreferencesKey("ads_last_session_started_at")
        val lastBackgroundAt = longPreferencesKey("ads_last_background_at")
        val lastAppOpenShownAt = longPreferencesKey("ads_last_app_open_shown_at")
    }

    private companion object {
        const val TAG = "ReceitaAds"
    }
}
