package com.pricelyx.app.engine

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import java.io.File
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.io.FileOutputStream
import kotlin.coroutines.resume
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.core.app.NotificationCompat
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.pricelyx.app.data.GlobalStoreDirectory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class LiveQuoteResult(
    val storeName: String,
    val price: Double,
    val isLive: Boolean,
    val oldPrice: Double? = null,
    val imageUrl: String? = null
)

data class LiveUrlAudit(
    val title: String,
    val price: Double?,
    val isLive: Boolean
)

object LivePriceFetcher {
    private val pricePatterns = listOf(
        Regex("(?:₹|Rs\\.?|INR)\\s*([0-9][0-9,]{1,8})"),
        Regex("\"price\"\\s*:\\s*\"?([0-9]{2,7}(?:\\.[0-9]{1,2})?)\"?"),
        Regex("(?:\\$|£|€)\\s*([0-9][0-9,]{0,6}(?:\\.[0-9]{1,2})?)")
    )

    private fun fetchHtml(urlStr: String): String? {
        return try {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4200
                readTimeout = 4800
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Mobile Safari/537.36")
                setRequestProperty("Accept-Language", "en-IN,en-US;q=0.9,en;q=0.8")
                setRequestProperty("Accept", "text/html,application/xhtml+xml,application/json")
            }
            val code = conn.responseCode
            if (code in 200..399) {
                conn.inputStream.bufferedReader().use { r ->
                    val buf = CharArray(120_000)
                    val read = r.read(buf)
                    if (read > 0) String(buf, 0, read) else null
                }
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private fun extractReasonablePrice(html: String, fallbackPrice: Double): Double? {
        val minOk = (fallbackPrice * 0.25).coerceAtLeast(10.0)
        val maxOk = (fallbackPrice * 3.2).coerceAtLeast(500.0)
        val candidates = mutableListOf<Double>()
        for (pat in pricePatterns) {
            for (m in pat.findAll(html)) {
                val raw = m.groupValues[1].replace(",", "")
                val v = raw.toDoubleOrNull() ?: continue
                if (v in minOk..maxOk) {
                    candidates.add(v)
                    if (candidates.size >= 12) break
                }
            }
            if (candidates.isNotEmpty()) break
        }
        return candidates.minOrNull()
    }

    private val mrpPatterns = listOf(
        Regex("(?:M\\.?R\\.?P\\.?|MRP|Was|List Price)[^0-9]{0,12}(?:₹|Rs\\.?|INR|\\$|£|€)?\\s*([0-9][0-9,]{1,8})", RegexOption.IGNORE_CASE),
        Regex("<(?:s|del)[^>]*>[^0-9]{0,6}(?:₹|Rs\\.?|\\$|£|€)?\\s*([0-9][0-9,]{1,8})</(?:s|del)>", RegexOption.IGNORE_CASE)
    )

    private fun extractOldPrice(html: String, currentPrice: Double): Double? {
        val maxOk = (currentPrice * 2.5).coerceAtLeast(1000.0)
        for (pat in mrpPatterns) {
            for (m in pat.findAll(html)) {
                val v = m.groupValues[1].replace(",", "").toDoubleOrNull() ?: continue
                if (v > currentPrice * 1.02 && v <= maxOk) return v
            }
        }
        return null
    }

    private val imgPatterns = listOf(
        Regex("property=[\"']og:image[\"'][^>]*content=[\"'](https?://[^\"']+)[\"']", RegexOption.IGNORE_CASE),
        Regex("content=[\"'](https?://[^\"']+)[\"'][^>]*property=[\"']og:image[\"']", RegexOption.IGNORE_CASE),
        Regex("(?:data-old-hires|data-src|src)=[\"'](https?://[^\"']+?\\.(?:jpg|jpeg|png|webp)(?:\\?[^\"']*)?)[\"']", RegexOption.IGNORE_CASE)
    )

    private fun extractProductImageUrl(html: String): String? {
        for (pat in imgPatterns) {
            for (m in pat.findAll(html)) {
                val u = m.groupValues[1]
                val low = u.lowercase()
                if ("logo" !in low && "sprite" !in low && "icon" !in low && "favicon" !in low && "pixel" !in low) {
                    return u
                }
            }
        }
        return null
    }

    private val bmpCache = LruCache<String, ImageBitmap>(48)

    fun notifyPriceDrop(context: Context, title: String, priceText: String) {
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val chId = "pricelyx_alerts"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                nm.createNotificationChannel(
                    NotificationChannel(chId, "Pricelyx Price Alerts", NotificationManager.IMPORTANCE_DEFAULT)
                )
            }
            val prefs = context.getSharedPreferences("pricelyx_bg", Context.MODE_PRIVATE)
            val profile = prefs.getString("alert_profile", "Sound + Vibrate") ?: "Sound + Vibrate"
            val builder = NotificationCompat.Builder(context, chId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Price Drop Alert: $title")
                .setContentText("Now $priceText on-device • Tap to view in Pricelyx")
                .setAutoCancel(true)
            when (profile) {
                "Silent" -> builder.setSilent(true)
                "Priority Ring" -> builder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
                else -> builder.setDefaults(NotificationCompat.DEFAULT_ALL)
            }
            val notif = builder.build()
            nm.notify(kotlin.math.abs(title.hashCode()), notif)
        } catch (_: Exception) { }
    }

    suspend fun fetchBitmap(urlStr: String): ImageBitmap? = withContext(Dispatchers.IO) {
        bmpCache.get(urlStr)?.let { return@withContext it }
        try {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 3500
                readTimeout = 4000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/125.0.0.0 Mobile Safari/537.36")
            }
            if (conn.responseCode in 200..399) {
                conn.inputStream.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()?.also {
                        bmpCache.put(urlStr, it)
                    }
                }
            } else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchLiveStoreQuote(
        storeName: String,
        query: String,
        fallbackPrice: Double
    ): LiveQuoteResult = withContext(Dispatchers.IO) {
        val url = GlobalStoreDirectory.buildStoreSearchUrl(storeName, query)
        val html = fetchHtml(url)
        val livePrice = if (html != null) extractReasonablePrice(html, fallbackPrice) else null
        val oldP = if (html != null && livePrice != null) extractOldPrice(html, livePrice) else null
        val imgUrl = if (html != null) extractProductImageUrl(html) else null
        if (livePrice != null) {
            LiveQuoteResult(storeName, livePrice, isLive = true, oldPrice = oldP, imageUrl = imgUrl)
        } else {
            LiveQuoteResult(storeName, fallbackPrice, isLive = false, oldPrice = null, imageUrl = imgUrl)
        }
    }

    suspend fun fetchAllLiveStoreQuotes(
        stores: List<String>,
        query: String,
        fallbackByStore: Map<String, Double>
    ): Map<String, LiveQuoteResult> = coroutineScope {
        stores.take(8).map { st ->
            async {
                val fb = fallbackByStore[st] ?: 24999.0
                st to fetchLiveStoreQuote(st, query, fb)
            }
        }.awaitAll().toMap()
    }

    suspend fun fetchLiveProviderQuotes(
        verticalTitle: String,
        providers: List<Pair<String, Double>>,
        fromText: String,
        toText: String,
        dateText: String,
        guests: Int,
        travelClass: String,
        returnDateText: String,
        rooms: Int
    ): Map<String, LiveQuoteResult> = coroutineScope {
        providers.map { (prov, fb) ->
            async(Dispatchers.IO) {
                val url = GlobalStoreDirectory.buildVerticalProviderUrl(
                    verticalTitle, prov, fromText, toText, dateText, guests, travelClass, returnDateText, rooms
                )
                val html = fetchHtml(url)
                val livePrice = if (html != null) extractReasonablePrice(html, fb) else null
                prov to if (livePrice != null) LiveQuoteResult(prov, livePrice, true) else LiveQuoteResult(prov, fb, false)
            }
        }.awaitAll().toMap()
    }

    suspend fun fetchLiveProductFromUrl(urlStr: String, fallbackPrice: Double): LiveUrlAudit = withContext(Dispatchers.IO) {
        val html = fetchHtml(urlStr)
        if (html == null) return@withContext LiveUrlAudit(urlStr.substringAfterLast("/").take(40), null, false)
        val titleMatch = Regex("<title[^>]*>([^<]+)</title>", RegexOption.IGNORE_CASE).find(html)
        val ogTitle = Regex("property=[\"']og:title[\"'][^>]*content=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE).find(html)
        val extractedTitle = (ogTitle?.groupValues?.getOrNull(1) ?: titleMatch?.groupValues?.getOrNull(1) ?: urlStr)
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(65)
        val livePrice = extractReasonablePrice(html, fallbackPrice)
        LiveUrlAudit(extractedTitle.ifBlank { "Tracked Product" }, livePrice, livePrice != null)
    }

    fun recordAnonymizedTick(context: Context, sku: String, store: String, postalCode: String, price: Double) {
        val prefs = context.getSharedPreferences("pricelyx_bg", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("crowd_ledger_opt_in", false)) return
        val skuHash = kotlin.math.abs(sku.lowercase().trim().hashCode()).toString(16)
        val entry = "$skuHash|$store|$postalCode|${price.toInt()}|${System.currentTimeMillis()}"
        val existing = prefs.getStringSet("crowd_ticks", emptySet())?.toMutableSet() ?: mutableSetOf()
        existing.add(entry)
        prefs.edit().putStringSet("crowd_ticks", existing.take(100).toSet()).apply()
    }

    fun exportWarrantyAuditPdf(context: Context, lines: List<String>): Uri? {
        return try {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas
            val titlePaint = Paint().apply { textSize = 18f; isFakeBoldText = true }
            val bodyPaint = Paint().apply { textSize = 12f }
            canvas.drawText("Pricelyx — Offline Price Audit & Warranty Pack", 40f, 50f, titlePaint)
            var y = 85f
            lines.take(36).forEach { ln ->
                canvas.drawText(ln.take(78), 40f, y, bodyPaint)
                y += 20f
            }
            doc.finishPage(page)
            val outFile = File(context.cacheDir, "Pricelyx_Warranty_Audit.pdf")
            FileOutputStream(outFile).use { doc.writeTo(it) }
            doc.close()
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        } catch (_: Exception) {
            null
        }
    }

    fun recordStoreAccuracy(context: Context, storeName: String, accurate: Boolean) {
        val prefs = context.getSharedPreferences("pricelyx_bg", Context.MODE_PRIVATE)
        val keyOk = "acc_ok_${storeName.lowercase()}"
        val keyTot = "acc_tot_${storeName.lowercase()}"
        val tot = prefs.getInt(keyTot, 0) + 1
        val ok = prefs.getInt(keyOk, 0) + (if (accurate) 1 else 0)
        prefs.edit().putInt(keyTot, tot).putInt(keyOk, ok).apply()
    }

    fun getStoreAccuracyPct(context: Context, storeName: String): Int? {
        val prefs = context.getSharedPreferences("pricelyx_bg", Context.MODE_PRIVATE)
        val tot = prefs.getInt("acc_tot_${storeName.lowercase()}", 0)
        if (tot == 0) return null
        val ok = prefs.getInt("acc_ok_${storeName.lowercase()}", 0)
        return ((ok * 100.0) / tot).toInt().coerceIn(0, 100)
    }

    fun recordPredictionHit(context: Context, hit: Boolean) {
        val prefs = context.getSharedPreferences("pricelyx_bg", Context.MODE_PRIVATE)
        val tot = prefs.getInt("pred_tot", 0) + 1
        val hits = prefs.getInt("pred_hits", 0) + (if (hit) 1 else 0)
        prefs.edit().putInt("pred_tot", tot).putInt("pred_hits", hits).apply()
    }

    suspend fun runStoreDiagnostic(stores: List<String>, sampleQuery: String): List<String> = coroutineScope {
        stores.take(5).map { st ->
            async(Dispatchers.IO) {
                val t0 = System.currentTimeMillis()
                val res = fetchLiveStoreQuote(st, sampleQuery, 79900.0)
                val dt = System.currentTimeMillis() - t0
                if (res.isLive) "$st: LIVE (${dt}ms)" else "$st: Blocked/Est (${dt}ms)"
            }
        }.awaitAll()
    }

    fun getPredictionBacktestLabel(context: Context): String {
        val prefs = context.getSharedPreferences("pricelyx_bg", Context.MODE_PRIVATE)
        val tot = prefs.getInt("pred_tot", 0)
        val hits = prefs.getInt("pred_hits", 0)
        return if (tot == 0) "Weibull Backtest: Ready" else "Backtest: $hits/$tot predictions hit"
    }

    fun buildDomPriceJs(storeName: String, customSelector: String = ""): String {
        val low = storeName.lowercase()
        val sel = when {
            "amazon" in low -> ".a-price-whole,#priceblock_ourprice,#priceblock_dealprice"
            "flipkart" in low -> ".Nx9bqj,._30jeq3,._16Jk6d"
            "croma" in low -> ".pdp-price,#pdp-product-price,.amount"
            "reliance" in low -> ".pdp__offerPrice"
            "jiomart" in low -> "#price_section,.jm-heading-xs"
            "vijay" in low || "tata" in low -> ".ProductDetailsMainCard__price,.price"
            else -> ""
        }.let { if (customSelector.isNotBlank()) "$customSelector,$it".trim(',') else it }
        val selCheck = if (sel.isNotBlank()) "var el=document.querySelector('$sel');if(el&&el.innerText){var n=el.innerText.replace(/[^0-9]/g,'');if(n.length>=2&&n.length<=7)return n;}" else ""
        return "(function(){${selCheck}var m=document.body.innerText.match(/(?:₹|Rs\\.?|INR)\\s*([0-9][0-9,]{2,7})/);return m?m[1].replace(/,/g,''):'';})();"
    }

    suspend fun fetchViaOffscreenWebView(
        context: Context,
        storeName: String,
        query: String,
        fallbackPrice: Double
    ): LiveQuoteResult = withContext(Dispatchers.Main) {
        val url = GlobalStoreDirectory.buildStoreSearchUrl(storeName, query)
        withTimeoutOrNull(3800L) {
            suspendCancellableCoroutine { cont ->
            try {
                CookieManager.getInstance().setAcceptCookie(false)
                val wv = WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                }
                var finished = false
                wv.webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                        if (finished) return
                        finished = true
                        view?.postDelayed({
                            val js = buildDomPriceJs(storeName)
                            view.evaluateJavascript(js) { raw ->
                                val cleaned = raw?.replace('"', ' ')?.trim()?.toDoubleOrNull()
                                wv.destroy()
                                if (cont.isActive) {
                                    if (cleaned != null && cleaned in (fallbackPrice * 0.25)..(fallbackPrice * 3.0)) {
                                        cont.resume(LiveQuoteResult(storeName, cleaned, isLive = true))
                                    } else {
                                        cont.resume(LiveQuoteResult(storeName, fallbackPrice, isLive = false))
                                    }
                                }
                            }
                        }, 900L)
                    }
                }
                wv.loadUrl(url)
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(LiveQuoteResult(storeName, fallbackPrice, isLive = false))
            }
        }
        } ?: LiveQuoteResult(storeName, fallbackPrice, isLive = false)
    }

    fun encryptVaultBytes(plain: ByteArray, passphrase: String): ByteArray {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val spec = PBEKeySpec(passphrase.ifBlank { "pricelyx" }.toCharArray(), salt, 65536, 256)
        val keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
        val enc = cipher.doFinal(plain)
        return salt + iv + enc
    }

    fun decryptVaultBytes(data: ByteArray, passphrase: String): ByteArray {
        if (data.size < 29) return data
        val salt = data.copyOfRange(0, 16)
        val iv = data.copyOfRange(16, 28)
        val enc = data.copyOfRange(28, data.size)
        val spec = PBEKeySpec(passphrase.ifBlank { "pricelyx" }.toCharArray(), salt, 65536, 256)
        val keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
        return cipher.doFinal(enc)
    }
}
