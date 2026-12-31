package com.kaajjo.libresudoku.ads

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.kaajjo.libresudoku.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

/**
 * Centraliza consentimento (UMP), inicializacao do SDK e os tres formatos de anuncio.
 * Nada e carregado antes de [gatherConsent] liberar `canRequestAds`.
 */
@Singleton
class AdsManager @Inject constructor(
    @ApplicationContext private val appContext: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val consentInformation: ConsentInformation =
        UserMessagingPlatform.getConsentInformation(appContext)
    private val sdkInitialized = AtomicBoolean(false)

    private val _canRequestAds = MutableStateFlow(false)
    private val _adsRemoved = MutableStateFlow(false)
    private val _privacyOptionsRequired = MutableStateFlow(false)
    private val _rewardedReady = MutableStateFlow(false)

    /** Verdadeiro quando o usuario pagou para remover os anuncios. */
    val adsRemoved: StateFlow<Boolean> = _adsRemoved.asStateFlow()

    /** Verdadeiro quando ha um video premiado carregado e pronto para exibir. */
    val rewardedReady: StateFlow<Boolean> = _rewardedReady.asStateFlow()

    /** Verdadeiro quando o app precisa oferecer o botao "Opcoes de privacidade". */
    val privacyOptionsRequired: StateFlow<Boolean> = _privacyOptionsRequired.asStateFlow()

    /** Anuncios podem ser exibidos: consentimento resolvido e plano sem anuncios nao ativo. */
    val adsEnabled: StateFlow<Boolean> = combine(_canRequestAds, _adsRemoved) { can, removed -> can && !removed }
        .stateIn(scope, SharingStarted.Eagerly, false)

    private var interstitial: InterstitialAd? = null
    private var interstitialLoading = false
    private var rewarded: RewardedAd? = null
        set(value) {
            field = value
            _rewardedReady.value = value != null
        }
    private var rewardedLoading = false
    private var lastInterstitialShownAt = 0L
    private var gamesSinceInterstitial = 0

    // Anuncio de abertura (App Open): so a partir da segunda abertura do app e com limites de frequencia.
    private var appOpen: AppOpenAd? = null
    private var appOpenLoading = false
    private var appOpenLoadedAt = 0L
    private var lastAppOpenShownAt = 0L
    private var lastBackgroundedAt = 0L
    private var launchCounted = false
    private var appOpenEligibleSession = false
    private var coldStartPending = false
    private var currentActivity: WeakReference<Activity>? = null
    private val createdAt = SystemClock.elapsedRealtime()
    private val prefs by lazy { appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }

    // Evita dois anuncios de tela cheia seguidos (ex.: abertura logo apos um video premiado).
    private var fullScreenAdShowing = false
    private var lastFullScreenAdClosedAt = 0L

    fun setAdsRemoved(removed: Boolean) {
        _adsRemoved.value = removed
        if (removed) {
            interstitial = null
            rewarded = null
            appOpen = null
        }
    }

    /** Executa o fluxo de consentimento do Google (UMP) e, se permitido, inicializa o SDK. */
    fun gatherConsent(activity: Activity) {
        val params = ConsentRequestParameters.Builder().build()
        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) Log.w(TAG, "Consent form: ${formError.message}")
                    onConsentResolved()
                }
            },
            { error ->
                Log.w(TAG, "Consent info update: ${error.message}")
                // Sem resposta do UMP, usa o ultimo estado conhecido (pode ja permitir anuncios).
                onConsentResolved()
            }
        )
        // Estado de consentimento de sessoes anteriores ja permite iniciar o SDK sem esperar a rede.
        if (consentInformation.canRequestAds()) onConsentResolved()
    }

    /** Reabre o formulario de privacidade para o usuario rever a escolha. */
    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
            if (formError != null) Log.w(TAG, "Privacy options: ${formError.message}")
            onConsentResolved()
        }
    }

    private fun onConsentResolved() {
        _privacyOptionsRequired.value =
            consentInformation.privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        if (!consentInformation.canRequestAds()) return
        _canRequestAds.value = true
        if (sdkInitialized.compareAndSet(false, true)) {
            MobileAds.initialize(appContext) {
                scope.launch { preloadFullScreenAds() }
            }
        }
    }

    private fun preloadFullScreenAds() {
        loadInterstitial()
        loadRewarded()
        loadAppOpen()
    }

    private fun adShown() {
        fullScreenAdShowing = true
    }

    private fun adClosed() {
        fullScreenAdShowing = false
        lastFullScreenAdClosedAt = SystemClock.elapsedRealtime()
    }

    private fun loadAppOpen() {
        if (BuildConfig.ADMOB_APP_OPEN_ID.isBlank()) return
        if (!_canRequestAds.value || _adsRemoved.value || appOpenLoading || appOpenFresh() != null) return
        appOpenLoading = true
        AppOpenAd.load(
            appContext,
            BuildConfig.ADMOB_APP_OPEN_ID,
            AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpen = ad
                    appOpenLoadedAt = SystemClock.elapsedRealtime()
                    appOpenLoading = false
                    // Abertura a frio: o anuncio chegou logo depois do app abrir, ainda da tempo de mostrar.
                    val activity = currentActivity?.get()
                    if (coldStartPending && activity != null &&
                        SystemClock.elapsedRealtime() - createdAt <= COLD_START_WAIT_MS
                    ) {
                        coldStartPending = false
                        showAppOpen(activity)
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    appOpen = null
                    appOpenLoading = false
                }
            }
        )
    }

    /** Anuncio de abertura carregado ha menos de 4 horas (depois disso o Google o considera velho). */
    private fun appOpenFresh(): AppOpenAd? {
        val ad = appOpen ?: return null
        if (SystemClock.elapsedRealtime() - appOpenLoadedAt >= APP_OPEN_MAX_AGE_MS) {
            appOpen = null
            return null
        }
        return ad
    }

    private fun canShowAppOpen(): Boolean {
        if (!adsEnabled.value || BuildConfig.ADMOB_APP_OPEN_ID.isBlank() || fullScreenAdShowing) return false
        val now = SystemClock.elapsedRealtime()
        if (lastFullScreenAdClosedAt != 0L && now - lastFullScreenAdClosedAt < AFTER_AD_COOLDOWN_MS) return false
        return lastAppOpenShownAt == 0L || now - lastAppOpenShownAt >= APP_OPEN_MIN_INTERVAL_MS
    }

    private fun showAppOpen(activity: Activity) {
        val ad = appOpenFresh()
        if (ad == null || !canShowAppOpen()) {
            loadAppOpen()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() = adShown()

            override fun onAdDismissedFullScreenContent() {
                adClosed()
                appOpen = null
                loadAppOpen()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                adClosed()
                appOpen = null
                loadAppOpen()
            }
        }
        lastAppOpenShownAt = SystemClock.elapsedRealtime()
        ad.show(activity)
    }

    /**
     * O app veio para a frente. Na abertura a frio (a partir da 2a vez que o usuario abre o app) e ao voltar
     * depois de [APP_OPEN_MIN_AWAY_MS] fora, mostra o anuncio de abertura. Voltar de um video premiado ou de
     * um intersticial nao conta, porque a ausencia e curta.
     */
    fun onAppForegrounded(activity: Activity) {
        currentActivity = WeakReference(activity)
        val cold = !launchCounted
        if (cold) {
            launchCounted = true
            val launches = prefs.getInt(KEY_LAUNCHES, 0)
            prefs.edit().putInt(KEY_LAUNCHES, launches + 1).apply()
            appOpenEligibleSession = launches >= 1
        }
        val awayMs = if (lastBackgroundedAt == 0L) 0L else SystemClock.elapsedRealtime() - lastBackgroundedAt
        val due = appOpenEligibleSession && (cold || awayMs >= APP_OPEN_MIN_AWAY_MS)
        if (!due) return
        if (appOpenFresh() != null) {
            showAppOpen(activity)
        } else {
            // Ainda nao carregou: no inicio a frio espera chegar; depois so deixa pronto para a proxima.
            coldStartPending = cold
            loadAppOpen()
        }
    }

    /** O app foi para segundo plano. */
    fun onAppBackgrounded() {
        lastBackgroundedAt = SystemClock.elapsedRealtime()
        coldStartPending = false
        currentActivity = null
    }

    private fun loadInterstitial() {
        if (!_canRequestAds.value || _adsRemoved.value || interstitial != null || interstitialLoading) return
        interstitialLoading = true
        InterstitialAd.load(
            appContext,
            BuildConfig.ADMOB_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitial = ad
                    interstitialLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitial = null
                    interstitialLoading = false
                }
            }
        )
    }

    /**
     * Conta uma partida concluida e mostra um intersticial se passaram [GAMES_BETWEEN_INTERSTITIALS]
     * partidas e [MIN_INTERSTITIAL_INTERVAL_MS] desde o ultimo anuncio de tela cheia (de qualquer tipo). [onFinished] sempre e chamado.
     */
    fun onGameFinished(activity: Activity, onFinished: () -> Unit = {}) {
        gamesSinceInterstitial++
        val ad = interstitial
        val elapsed = SystemClock.elapsedRealtime() - lastInterstitialShownAt
        val sinceAnyAd = SystemClock.elapsedRealtime() - lastFullScreenAdClosedAt
        val due = gamesSinceInterstitial >= GAMES_BETWEEN_INTERSTITIALS &&
            (lastInterstitialShownAt == 0L || elapsed >= MIN_INTERSTITIAL_INTERVAL_MS) &&
            (lastFullScreenAdClosedAt == 0L || sinceAnyAd >= MIN_INTERSTITIAL_INTERVAL_MS) &&
            !fullScreenAdShowing
        if (!adsEnabled.value || ad == null || !due) {
            loadInterstitial()
            onFinished()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() = adShown()

            override fun onAdDismissedFullScreenContent() {
                adClosed()
                interstitial = null
                loadInterstitial()
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                adClosed()
                interstitial = null
                loadInterstitial()
                onFinished()
            }
        }
        gamesSinceInterstitial = 0
        lastInterstitialShownAt = SystemClock.elapsedRealtime()
        ad.show(activity)
    }

    private fun loadRewarded() {
        if (!_canRequestAds.value || _adsRemoved.value || rewarded != null || rewardedLoading) return
        rewardedLoading = true
        RewardedAd.load(
            appContext,
            BuildConfig.ADMOB_REWARDED_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewarded = ad
                    rewardedLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewarded = null
                    rewardedLoading = false
                }
            }
        )
    }

    /** Ha um video premiado pronto para exibir. */
    fun isRewardedReady(): Boolean = adsEnabled.value && rewarded != null

    /**
     * Mostra o video premiado. [onReward] so roda se o usuario assistiu o suficiente.
     * Se nao houver video disponivel, chama [onUnavailable].
     */
    fun showRewarded(activity: Activity, onReward: () -> Unit, onUnavailable: () -> Unit) {
        val ad = rewarded
        if (!adsEnabled.value || ad == null) {
            loadRewarded()
            onUnavailable()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() = adShown()

            override fun onAdDismissedFullScreenContent() {
                adClosed()
                rewarded = null
                loadRewarded()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                adClosed()
                rewarded = null
                loadRewarded()
                onUnavailable()
            }
        }
        ad.show(activity) { onReward() }
    }

    private companion object {
        const val TAG = "AdsManager"
        const val PREFS_NAME = "ads_prefs"
        const val KEY_LAUNCHES = "app_launches"

        // Intersticial: depois de cada partida concluida, com pausa minima para nao encadear anuncios.
        const val GAMES_BETWEEN_INTERSTITIALS = 1
        const val MIN_INTERSTITIAL_INTERVAL_MS = 60 * 1000L

        // Abertura: a frio (a partir da 2a abertura) e ao voltar depois de 10 min fora; no maximo a cada 5 min.
        const val APP_OPEN_MIN_AWAY_MS = 10 * 60 * 1000L
        const val APP_OPEN_MIN_INTERVAL_MS = 5 * 60 * 1000L
        const val APP_OPEN_MAX_AGE_MS = 4 * 60 * 60 * 1000L
        const val COLD_START_WAIT_MS = 5 * 1000L
        const val AFTER_AD_COOLDOWN_MS = 3 * 1000L
    }
}
