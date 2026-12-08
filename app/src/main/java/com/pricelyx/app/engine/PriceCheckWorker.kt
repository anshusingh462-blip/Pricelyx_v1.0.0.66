package com.pricelyx.app.engine

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.pricelyx.app.data.GlobalStoreDirectory

class PriceCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        return try {
            val prefs = applicationContext.getSharedPreferences("pricelyx_bg", Context.MODE_PRIVATE)
            val watchedQuery = prefs.getString("last_watched_query", null) ?: return Result.success()
            val targetPrice = prefs.getFloat("last_watched_target", 0f).toDouble()
            if (targetPrice <= 0.0) return Result.success()
            val region = GlobalStoreDirectory.detectDeviceRegion(applicationContext)
            val stores = GlobalStoreDirectory.filterStoresForQuery(region.stores, watchedQuery).take(3)
            val quotes = LivePriceFetcher.fetchAllLiveStoreQuotes(stores, watchedQuery, emptyMap())
            val bestLive = quotes.values.filter { it.isLive }.minByOrNull { it.price }
            if (bestLive != null && bestLive.price <= targetPrice) {
                LivePriceFetcher.notifyPriceDrop(
                    applicationContext,
                    watchedQuery,
                    "${region.currencySymbol}${bestLive.price.toInt()} on ${bestLive.storeName}"
                )
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
