package com.pricelyx.app

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.pricelyx.app.ads.PolicyAdManager
import com.pricelyx.app.engine.PriceCheckWorker
import com.pricelyx.app.ui.PricelyxApp
import com.pricelyx.app.ui.theme.PricelyxTheme
import java.util.concurrent.TimeUnit

class MainActivity : FragmentActivity() {
    private var launchedFromShare = false

    override fun onResume() {
        super.onResume()
        PolicyAdManager.maybeShowAppOpenOnResume(this, launchedFromShare)
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prevHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                getSharedPreferences("pricelyx_bg", MODE_PRIVATE).edit()
                    .putString("last_crash_log", "${java.util.Date()}: ${throwable.stackTraceToString().take(1200)}")
                    .apply()
            } catch (_: Exception) { }
            prevHandler?.uncaughtException(thread, throwable)
        }
        val bgReq = PeriodicWorkRequestBuilder<PriceCheckWorker>(6, TimeUnit.HOURS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "pricelyx_bg_price_check",
            ExistingPeriodicWorkPolicy.KEEP,
            bgReq
        )
        launchedFromShare = intent?.action == Intent.ACTION_SEND && intent.type == "text/plain"
        val sharedText = if (launchedFromShare) {
            intent.getStringExtra(Intent.EXTRA_TEXT)
        } else null

        setContent {
            val windowSize = calculateWindowSizeClass(this)
            var adsReady by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                PolicyAdManager.initializeWithConsent(this@MainActivity) {
                    adsReady = true
                }
            }

            PricelyxTheme {
                PricelyxApp(
                    widthSizeClass = windowSize.widthSizeClass,
                    sharedUrl = sharedText,
                    adsReady = adsReady
                )
            }
        }
    }
}
