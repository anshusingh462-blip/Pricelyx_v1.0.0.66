package com.pricelyx.app.ads

import android.app.Activity
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.webkit.WebView
import android.provider.CalendarContract
import android.speech.RecognizerIntent
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebViewClient
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.*
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

enum class RewardedFeatureUnit(val unitId: String) {
    TRACK_30_DAYS("ca-app-pub-1106635575392907/3766621975"),      // pricelyx_track_30d_rewarded
    FORECAST_30D_AUDIT("ca-app-pub-1106635575392907/8691258550"), // pricelyx_forecast_unlock_rewarded
    EMI_CARD_OPTIMIZER("ca-app-pub-1106635575392907/9774782070"), // pricelyx_emi_card_opt_rewarded
    VAULT_EXPORT_MERGE("ca-app-pub-1106635575392907/9948886940")  // pricelyx_vault_export_rewarded
}

object PolicyAdManager {
    private const val TEST_BANNER_UNIT_ID = "ca-app-pub-1106635575392907/4149765356"       // pricelyx_compare_deals_banner
    private const val TEST_INTERSTITIAL_UNIT_ID = "ca-app-pub-1106635575392907/4209088069" // pricelyx_post_action_interstitial
    private const val TEST_NATIVE_UNIT_ID = "ca-app-pub-1106635575392907/1332030325"       // pricelyx_deals_native
    private const val TEST_APP_OPEN_UNIT_ID = "ca-app-pub-1106635575392907/6392785312"     // pricelyx_app_open

    private const val APP_OPEN_COOLDOWN_MS = 4 * 60 * 60 * 1000L // 4 hours
    private const val INTERSTITIAL_COOLDOWN_MS = 4 * 60 * 1000L  // 4 minutes

    private var lastAppOpenShownMs = 0L
    private var lastInterstitialShownMs = 0L
    private var hasCompletedInitialLaunch = false
    private var cachedInterstitial: InterstitialAd? = null
    private var cachedAppOpen: AppOpenAd? = null

    fun initializeWithConsent(activity: Activity, onReady: () -> Unit) {
        val params = ConsentRequestParameters.Builder().build()
        val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
        consentInfo.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    MobileAds.initialize(activity) {
                        preloadInterstitial(activity)
                        preloadAppOpen(activity)
                        onReady()
                    }
                }
            },
            {
                MobileAds.initialize(activity) {
                    preloadInterstitial(activity)
                    preloadAppOpen(activity)
                    onReady()
                }
            }
        )
    }

    fun buildPrivacySafeAdRequest(nonPersonalizedOnly: Boolean = true): AdRequest {
        val builder = AdRequest.Builder()
        if (nonPersonalizedOnly) {
            val extras = Bundle().apply { putString("npa", "1") }
            builder.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
        }
        return builder.build()
    }

    // 1. App Open Ad (Strict 4h cooldown, never on first launch or share-intent capture)
    fun preloadAppOpen(context: Context) {
        AppOpenAd.load(
            context,
            TEST_APP_OPEN_UNIT_ID,
            buildPrivacySafeAdRequest(true),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) { cachedAppOpen = ad }
                override fun onAdFailedToLoad(err: LoadAdError) { cachedAppOpen = null }
            }
        )
    }

    fun maybeShowAppOpenOnResume(activity: Activity, isShareIntent: Boolean) {
        if (!hasCompletedInitialLaunch) {
            hasCompletedInitialLaunch = true
            return
        }
        if (isShareIntent) return
        val now = System.currentTimeMillis()
        if (now - lastAppOpenShownMs < APP_OPEN_COOLDOWN_MS) return
        val ad = cachedAppOpen ?: run { preloadAppOpen(activity); return }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                cachedAppOpen = null
                preloadAppOpen(activity)
            }
        }
        lastAppOpenShownMs = now
        ad.show(activity)
    }

    // 2. Post-Action Interstitial (Strict 4m cooldown, only after completed actions)
    fun preloadInterstitial(context: Context) {
        InterstitialAd.load(
            context,
            TEST_INTERSTITIAL_UNIT_ID,
            buildPrivacySafeAdRequest(true),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { cachedInterstitial = ad }
                override fun onAdFailedToLoad(err: LoadAdError) { cachedInterstitial = null }
            }
        )
    }

    fun maybeShowPostActionInterstitial(activity: Activity, onDone: () -> Unit = {}) {
        val now = System.currentTimeMillis()
        if (now - lastInterstitialShownMs < INTERSTITIAL_COOLDOWN_MS) {
            onDone()
            return
        }
        val ad = cachedInterstitial ?: run {
            preloadInterstitial(activity)
            onDone()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                cachedInterstitial = null
                preloadInterstitial(activity)
                onDone()
            }
            override fun onAdFailedToShowFullScreenContent(err: AdError) {
                cachedInterstitial = null
                onDone()
            }
        }
        lastInterstitialShownMs = now
        ad.show(activity)
    }

    // 3. Opt-in Rewarded Ads
    fun showRewardedForFeature(
        activity: Activity,
        unit: RewardedFeatureUnit,
        onRewardEarned: () -> Unit,
        onError: (String) -> Unit
    ) {
        RewardedAd.load(
            activity,
            unit.unitId,
            buildPrivacySafeAdRequest(true),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    var earned = false
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            if (earned) onRewardEarned()
                        }
                        override fun onAdFailedToShowFullScreenContent(err: AdError) {
                            onError(err.message)
                        }
                    }
                    ad.show(activity) { earned = true }
                }
                override fun onAdFailedToLoad(err: LoadAdError) {
                    onError("Ad unavailable offline or failed to load: ${err.message}")
                }
            }
        )
    }

    fun showRewardedAdFor30DaySave(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onError: (String) -> Unit
    ) = showRewardedForFeature(activity, RewardedFeatureUnit.TRACK_30_DAYS, onRewardEarned, onError)

    // 4. Native Advanced Card for Deals Feed (explicit "Ad" badge)
    @Composable
    fun DealsNativeAdCard(modifier: Modifier = Modifier) {
        val context = LocalContext.current
        var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

        DisposableEffect(Unit) {
            val loader = AdLoader.Builder(context, TEST_NATIVE_UNIT_ID)
                .forNativeAd { ad -> nativeAd = ad }
                .build()
            loader.loadAd(buildPrivacySafeAdRequest(true))
            onDispose { nativeAd?.destroy() }
        }

        val ad = nativeAd ?: return
        val titleColor = MaterialTheme.colorScheme.onSurface.toArgb()
        val bodyColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
        val btnBg = MaterialTheme.colorScheme.primary.toArgb()

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Ad",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                AndroidView(
                    modifier = Modifier.fillMaxWidth(),
                    factory = { ctx ->
                        val adView = NativeAdView(ctx)
                        val root = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
                        val headline = TextView(ctx).apply {
                            textSize = 15f
                            setTextColor(titleColor)
                            text = ad.headline
                        }
                        val body = TextView(ctx).apply {
                            textSize = 12f
                            setTextColor(bodyColor)
                            text = ad.body ?: ""
                        }
                        val cta = Button(ctx).apply {
                            text = ad.callToAction ?: "Learn More"
                            setBackgroundColor(btnBg)
                            setTextColor(android.graphics.Color.WHITE)
                        }
                        root.addView(headline)
                        root.addView(body)
                        root.addView(cta)
                        adView.addView(root)
                        adView.headlineView = headline
                        adView.bodyView = body
                        adView.callToActionView = cta
                        adView.setNativeAd(ad)
                        adView
                    }
                )
            }
        }
    }

    // 5. Banner Ad
    @Composable
    fun PolicySafeBanner(modifier: Modifier = Modifier) {
        AndroidView(
            modifier = modifier.fillMaxWidth(),
            factory = { ctx: Context ->
                AdView(ctx).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = TEST_BANNER_UNIT_ID
                    loadAd(buildPrivacySafeAdRequest(true))
                }
            }
        )
    }
}
