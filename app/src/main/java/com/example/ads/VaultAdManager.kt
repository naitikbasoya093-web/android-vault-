package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.R
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

class VaultAdManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initialized = AtomicBoolean(false)

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _isRewardedLoaded = MutableStateFlow(false)
    val isRewardedLoaded: StateFlow<Boolean> = _isRewardedLoaded.asStateFlow()

    private val _isInterstitialLoaded = MutableStateFlow(false)
    val isInterstitialLoaded: StateFlow<Boolean> = _isInterstitialLoaded.asStateFlow()

    private val _adFreeUntilMillis = MutableStateFlow(prefs.getLong(KEY_AD_FREE_UNTIL, 0L))
    val adFreeUntilMillis: StateFlow<Long> = _adFreeUntilMillis.asStateFlow()

    @Volatile
    var isShowingFullScreenAd: Boolean = false
        private set

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var isLoadingInterstitial = false
    private var isLoadingRewarded = false
    private var lastInterstitialShownAt: Long = prefs.getLong(KEY_LAST_INTERSTITIAL, 0L)

    fun isAdFreeActive(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return _adFreeUntilMillis.value > nowMillis
    }

    fun remainingAdFreeMinutes(nowMillis: Long = System.currentTimeMillis()): Long {
        val diff = _adFreeUntilMillis.value - nowMillis
        if (diff <= 0L) return 0L
        return ((diff + 59_999L) / 60_000L)
    }

    fun initialize() {
        if (!initialized.compareAndSet(false, true)) return
        initScope.launch {
            try {
                MobileAds.initialize(appContext) {
                    mainHandler.post {
                        _isInitialized.value = true
                        preloadInterstitial()
                        preloadRewarded()
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "MobileAds initialization skipped: ${e.message}")
            }
        }
    }

    fun preloadInterstitial() {
        if (!_isInitialized.value || isLoadingInterstitial || interstitialAd != null) return
        if (isAdFreeActive()) return

        val unitId = appContext.getString(R.string.admob_interstitial_id)
        isLoadingInterstitial = true
        InterstitialAd.load(
            appContext,
            unitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    isLoadingInterstitial = false
                    interstitialAd = ad
                    _isInterstitialLoaded.value = true
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    isLoadingInterstitial = false
                    interstitialAd = null
                    _isInterstitialLoaded.value = false
                    Log.d(TAG, "Interstitial failed to load: ${loadAdError.message}")
                }
            }
        )
    }

    fun preloadRewarded() {
        if (!_isInitialized.value || isLoadingRewarded || rewardedAd != null) return

        val unitId = appContext.getString(R.string.admob_rewarded_id)
        isLoadingRewarded = true
        RewardedAd.load(
            appContext,
            unitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    isLoadingRewarded = false
                    rewardedAd = ad
                    _isRewardedLoaded.value = true
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    isLoadingRewarded = false
                    rewardedAd = null
                    _isRewardedLoaded.value = false
                    Log.d(TAG, "Rewarded ad failed to load: ${loadAdError.message}")
                }
            }
        )
    }

    /**
     * Shows an interstitial strictly when eligible:
     * - User does not have an active ad-free pass
     * - At least [INTERSTITIAL_COOLDOWN_MS] has elapsed since the previous interstitial
     * - Ad is already preloaded so UI navigation never stalls
     */
    fun showInterstitialIfEligible(activity: Activity, onComplete: () -> Unit) {
        val now = System.currentTimeMillis()
        val ad = interstitialAd
        val cooldownMet = now - lastInterstitialShownAt >= INTERSTITIAL_COOLDOWN_MS

        if (ad == null || isAdFreeActive(now) || !cooldownMet || isShowingFullScreenAd) {
            preloadInterstitial()
            onComplete()
            return
        }

        interstitialAd = null
        _isInterstitialLoaded.value = false
        isShowingFullScreenAd = true

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastInterstitialShownAt = System.currentTimeMillis()
                prefs.edit().putLong(KEY_LAST_INTERSTITIAL, lastInterstitialShownAt).apply()
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd = false
                preloadInterstitial()
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullScreenAd = false
                preloadInterstitial()
                onComplete()
            }
        }

        try {
            ad.show(activity)
        } catch (e: Exception) {
            isShowingFullScreenAd = false
            preloadInterstitial()
            onComplete()
        }
    }

    fun showRewardedAdForAdFreePass(
        activity: Activity,
        onRewardGranted: (minutesGranted: Int) -> Unit,
        onUnavailable: (message: String) -> Unit
    ) {
        val ad = rewardedAd
        if (ad == null) {
            preloadRewarded()
            onUnavailable("Ad is loading. Please try again in a moment.")
            return
        }
        if (isShowingFullScreenAd) return

        rewardedAd = null
        _isRewardedLoaded.value = false
        isShowingFullScreenAd = true

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd = false
                preloadRewarded()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullScreenAd = false
                preloadRewarded()
                onUnavailable("Unable to display ad right now. Try again shortly.")
            }
        }

        try {
            ad.show(activity) {
                val baseTime = maxOf(System.currentTimeMillis(), _adFreeUntilMillis.value)
                val newExpiry = baseTime + AD_FREE_REWARD_MS
                _adFreeUntilMillis.value = newExpiry
                prefs.edit().putLong(KEY_AD_FREE_UNTIL, newExpiry).apply()
                onRewardGranted(AD_FREE_REWARD_MINUTES)
            }
        } catch (e: Exception) {
            isShowingFullScreenAd = false
            preloadRewarded()
            onUnavailable("Unable to display ad right now.")
        }
    }

    companion object {
        private const val TAG = "VaultAdManager"
        private const val PREFS_NAME = "android_vault_ads"
        private const val KEY_AD_FREE_UNTIL = "ad_free_until_millis"
        private const val KEY_LAST_INTERSTITIAL = "last_interstitial_shown_at"

        const val INTERSTITIAL_COOLDOWN_MS = 120_000L // 2 minutes
        const val AD_FREE_REWARD_MINUTES = 60
        private const val AD_FREE_REWARD_MS = AD_FREE_REWARD_MINUTES * 60_000L
    }
}
