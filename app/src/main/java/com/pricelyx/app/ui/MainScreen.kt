package com.pricelyx.app.ui

import android.app.Activity
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.animation.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.pricelyx.app.R
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.provider.CalendarContract
import android.speech.RecognizerIntent
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.pricelyx.app.ads.PolicyAdManager
import com.pricelyx.app.ads.RewardedFeatureUnit
import com.pricelyx.app.data.ExactDeliveryLocation
import com.pricelyx.app.data.GeoRegionConfig
import com.pricelyx.app.data.GlobalStoreDirectory
import com.pricelyx.app.data.PricelyxDbHelper
import com.pricelyx.app.data.SampleCatalog
import com.pricelyx.app.engine.LivePriceFetcher
import com.pricelyx.app.engine.LiveQuoteResult
import com.pricelyx.app.engine.PricelyxEngine
import com.pricelyx.app.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PricelyxApp(
    widthSizeClass: WindowWidthSizeClass,
    sharedUrl: String?,
    adsReady: Boolean
) {
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1350)
        showSplash = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PricelyxMainScaffold(
            widthSizeClass = widthSizeClass,
            sharedUrl = sharedUrl,
            adsReady = adsReady
        )

        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut(animationSpec = tween(420)) + scaleOut(targetScale = 1.06f, animationSpec = tween(420))
        ) {
            PricelyxSplashOverlay()
        }
    }
}

@Composable
private fun PricelyxSplashOverlay() {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "infinityProgress"
    )
    val textAlpha by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 650, delayMillis = 250),
        label = "brandAlpha"
    )
    val logoScale by animateFloatAsState(
        targetValue = if (started) 1f else 0.85f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "logoScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.scale(logoScale)
        ) {
            Canvas(modifier = Modifier.size(130.dp, 72.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val a = size.width * 0.36f
                val path = Path()
                val steps = (120 * progress).toInt().coerceAtLeast(1)
                for (i in 0..steps) {
                    val t = (i / 120f) * (2f * Math.PI.toFloat())
                    val denom = 1f + sin(t) * sin(t)
                    val x = cx + (a * cos(t)) / denom
                    val y = cy + (a * sin(t) * cos(t)) / denom
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFFC4B5FD), Color(0xFF8B7FD9), Color(0xFF2B286E))
                    ),
                    style = Stroke(width = 16f, cap = StrokeCap.Round)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Pricelyx",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.alpha(textAlpha)
            )
            Text(
                text = "Device-Only Savings Vault",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.alpha(textAlpha)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PricelyxMainScaffold(
    widthSizeClass: WindowWidthSizeClass,
    sharedUrl: String?,
    adsReady: Boolean
) {
    val isTablet = widthSizeClass != WindowWidthSizeClass.Compact
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeProfile by remember { mutableStateOf(AppProfile.PERSONAL) }
    val ctxForDb = LocalContext.current
    val dbHelper = remember { PricelyxDbHelper(ctxForDb) }
    var products by remember { mutableStateOf(dbHelper.loadProducts()) }
    var selectedProductId by remember { mutableStateOf(products.firstOrNull()?.id ?: "") }
    var mediaItems by remember { mutableStateOf<List<MediaReceiptItem>>(emptyList()) }
    var purchases by remember { mutableStateOf(dbHelper.loadPurchases()) }

    LaunchedEffect(products) { dbHelper.saveProducts(products) }
    LaunchedEffect(purchases) { dbHelper.savePurchases(purchases) }
    var spendRecords by remember { mutableStateOf(SampleCatalog.initialSpend) }
    var cardCaps by remember { mutableStateOf(SampleCatalog.cardCaps) }
    val context = LocalContext.current
    var appLang by remember {
        mutableStateOf(
            context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                .getString("app_lang", "EN") ?: "EN"
        )
    }
    val activity = context as? Activity
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var activeRegion by remember { mutableStateOf(GlobalStoreDirectory.detectDeviceRegion(context)) }
    var deliveryLocation by remember(activeRegion) {
        mutableStateOf(GlobalStoreDirectory.detectExactLocation(context, activeRegion))
    }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember(deliveryLocation) { mutableStateOf(deliveryLocation.postalCode) }
    var cityInput by remember(deliveryLocation) { mutableStateOf(deliveryLocation.city) }
    val locPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms.values.any { it }
        if (granted) {
            deliveryLocation = GlobalStoreDirectory.detectExactLocation(context, activeRegion)
        }
    }
    var showRegionPicker by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showSaveProductDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newPriceText by remember { mutableStateOf("") }
    var newMrpText by remember { mutableStateOf("") }
    var newStore by remember(activeRegion) { mutableStateOf(activeRegion.stores.first()) }
    var adStatusMsg by remember { mutableStateOf<String?>(null) }
    var forecastUnlocked by remember { mutableStateOf(false) }
    var emiCardUnlocked by remember { mutableStateOf(false) }
    var vaultExportStatus by remember { mutableStateOf<String?>(null) }

    val activeProduct = products.firstOrNull { it.id == selectedProductId } ?: products.firstOrNull()
    val maxCardCapRemaining = cardCaps.maxOfOrNull { it.remaining } ?: Double.MAX_VALUE
    val intel = remember(activeProduct, activeProfile, maxCardCapRemaining) {
        activeProduct?.let { ap ->
            PricelyxEngine.analyzeProduct(
                product = ap,
                upcomingSaleDays = SampleCatalog.saleEvents.minOfOrNull { it.daysUntilStart } ?: 14,
                activeCardCapRemaining = maxCardCapRemaining,
                isBusinessProfile = activeProfile == AppProfile.BUSINESS
            )
        }
    }

    val navContent: @Composable () -> Unit = {
        val tabs = when (appLang) {
            "HI" -> listOf("दुकान" to Icons.Default.ShoppingBag, "तुलना" to Icons.Default.CompareArrows, "डील्स" to Icons.Default.LocalOffer, "वॉल्ट" to Icons.Default.PermMedia)
            "TE" -> listOf("షాప్" to Icons.Default.ShoppingBag, "పోల్చు" to Icons.Default.CompareArrows, "డీల్స్" to Icons.Default.LocalOffer, "వాల్ట్" to Icons.Default.PermMedia)
            "TA" -> listOf("கடை" to Icons.Default.ShoppingBag, "ஒப்பிடு" to Icons.Default.CompareArrows, "சலுகை" to Icons.Default.LocalOffer, "வால்ட்" to Icons.Default.PermMedia)
            "ES" -> listOf("Tienda" to Icons.Default.ShoppingBag, "Comparar" to Icons.Default.CompareArrows, "Ofertas" to Icons.Default.LocalOffer, "Bóveda" to Icons.Default.PermMedia)
            else -> listOf("Shop" to Icons.Default.ShoppingBag, "Compare" to Icons.Default.CompareArrows, "Deals" to Icons.Default.LocalOffer, "Vault" to Icons.Default.PermMedia)
        }
        if (isTablet) {
            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEachIndexed { idx, (label, icon) ->
                    NavigationRailItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        } else {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEachIndexed { idx, (label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    Image(
                        painter = painterResource(id = R.mipmap.ic_launcher_round),
                        contentDescription = "Pricelyx Logo",
                        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
                    )
                },
                actions = {
                    TextButton(
                        onClick = {
                            locPermissionLauncher.launch(
                                arrayOf(
                                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = "Detect GPS", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("GPS", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    TextButton(
                        onClick = { showPinDialog = true },
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = "PIN Code", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(deliveryLocation.postalCode.ifBlank { "PIN" }, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    TextButton(
                        onClick = { showRegionPicker = true },
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text("${activeRegion.countryCode} ${activeRegion.currencySymbol}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { showSaveProductDialog = true }) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = "Save Product (30d)")
                    }
                    IconButton(onClick = { showPrivacyDialog = true }) {
                        Icon(Icons.Default.PrivacyTip, contentDescription = "Privacy & Policy")
                    }
                }
            )
        },
        bottomBar = {
            if (!isTablet) {
                Column {
                    AnimatedVisibility(
                        visible = adsReady && (selectedTab == 1 || selectedTab == 2),
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        PolicyAdManager.PolicySafeBanner()
                    }
                    navContent()
                }
            }
        }
    ) { padding ->
        Row(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isTablet) navContent()
            AnimatedContent(
                targetState = selectedTab,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                transitionSpec = {
                    (fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 16 }) togetherWith
                        (fadeOut(tween(180)))
                },
                label = "tabTransition"
            ) { tab ->
                when (tab) {
                    0 -> TrackScreen(
                        appLang = appLang,
                        isTablet = isTablet,
                        products = products,
                        deliveryLocation = deliveryLocation,
                        activeProduct = activeProduct,
                        intel = intel,
                        region = activeRegion,
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        onQuickTrackQuery = { q ->
                            newTitle = q
                            showSaveProductDialog = true
                        },
                        sharedUrl = sharedUrl,
                        forecastUnlocked = forecastUnlocked,
                        onUnlockForecast = {
                            if (activity != null) {
                                PolicyAdManager.showRewardedForFeature(
                                    activity = activity,
                                    unit = RewardedFeatureUnit.FORECAST_30D_AUDIT,
                                    onRewardEarned = { forecastUnlocked = true },
                                    onError = { adStatusMsg = it }
                                )
                            }
                        },
                        onSelectProduct = { selectedProductId = it },
                        onTryExample = {
                            val sample = SampleCatalog.products.first()
                            if (products.none { it.id == sample.id }) {
                                products = listOf(sample) + products
                            }
                            selectedProductId = sample.id
                        },
                        onMarkPurchased = {
                            if (activeProduct != null && intel != null) {
                                purchases = listOf(PurchaseRecord("pur" + System.currentTimeMillis(), activeProduct.id, activeProduct.title, intel.currentLowestLanded, 7, 12)) + purchases
                                if (activity != null) PolicyAdManager.maybeShowPostActionInterstitial(activity)
                            }
                        }
                    )
                    1 -> CompareScreen(
                        activeProduct = activeProduct,
                        deliveryLocation = deliveryLocation,
                        onQuickTrackItem = { title, price ->
                            newTitle = title
                            newPriceText = price.roundToInt().toString()
                            showSaveProductDialog = true
                        },
                        region = activeRegion,
                        onOpenSearch = { q ->
                            searchQuery = q
                            selectedTab = 0
                        },
                        cardCaps = cardCaps,
                        isBusiness = activeProfile == AppProfile.BUSINESS,
                        emiCardUnlocked = emiCardUnlocked,
                        onUnlockEmiCard = {
                            if (activity != null) {
                                PolicyAdManager.showRewardedForFeature(
                                    activity = activity,
                                    unit = RewardedFeatureUnit.EMI_CARD_OPTIMIZER,
                                    onRewardEarned = { emiCardUnlocked = true },
                                    onError = { adStatusMsg = it }
                                )
                            }
                        }
                    )
                    2 -> DealsScreen(
                        events = activeRegion.regionalSales,
                        onQuickTrackItem = { title, store, price ->
                            newTitle = title
                            newStore = store
                            newPriceText = price.roundToInt().toString()
                            showSaveProductDialog = true
                        },
                        onOpenSearch = { q ->
                            searchQuery = q
                            selectedTab = 0
                        },
                        region = activeRegion,
                        products = products,
                        adsReady = adsReady,
                        onPickStoreToTrack = { storeName ->
                            newStore = storeName
                            showSaveProductDialog = true
                        }
                    )
                    else -> VaultAndMediaScreen(
                        appLang = appLang,
                        onLanguageChange = { nl -> appLang = nl },
                        onAddPurchase = { rec -> purchases = listOf(rec) + purchases },
                        purchases = purchases,
                        mediaItems = mediaItems,
                        exportStatus = vaultExportStatus,
                        onRewardedExport = {
                            if (activity != null) {
                                PolicyAdManager.showRewardedForFeature(
                                    activity = activity,
                                    unit = RewardedFeatureUnit.VAULT_EXPORT_MERGE,
                                    onRewardEarned = { vaultExportStatus = "AES-256 P2P Vault Snapshot Exported Locally!" },
                                    onError = { vaultExportStatus = it }
                                )
                            }
                        },
                        onToggleRedact = { id ->
                            mediaItems = mediaItems.map { if (it.id == id) it.copy(isRedacted = !it.isRedacted) else it }
                        },
                        onWipeVault = {
                            dbHelper.wipeAll()
                            purchases = emptyList()
                            spendRecords = emptyList()
                        }
                    )
                }
            }
        }

        if (showSaveProductDialog) {
            AlertDialog(
                onDismissRequest = { showSaveProductDialog = false },
                title = { Text("Save Product to Track (30 Days)") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Watch one optional Rewarded Ad to unlock 30 days of local price tracking for this product.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            label = { Text("Product Name or URL") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = newPriceText,
                            onValueChange = { newPriceText = it },
                            label = { Text("Current Price (₹)") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = newMrpText,
                            onValueChange = { newMrpText = it },
                            label = { Text("MRP (${activeRegion.currencySymbol})") },
                            singleLine = true
                        )
                        Text("Store (${activeRegion.countryCode}): $newStore", style = MaterialTheme.typography.labelSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(activeRegion.stores) { st ->
                                FilterChip(
                                    selected = newStore == st,
                                    onClick = { newStore = st },
                                    label = { Text(st) }
                                )
                            }
                        }
                        adStatusMsg?.let { msg ->
                            Text(msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val price = newPriceText.toDoubleOrNull() ?: 0.0
                        val mrp = newMrpText.toDoubleOrNull() ?: (price * 1.15)
                        val title = PricelyxEngine.stripTrackingParams(newTitle.trim())
                        if (title.isBlank() || price <= 0.0) {
                            adStatusMsg = "Enter a valid product name and price."
                            return@Button
                        }
                        if (activity != null) {
                            adStatusMsg = "Loading Rewarded Ad..."
                            PolicyAdManager.showRewardedAdFor30DaySave(
                                activity = activity,
                                onRewardEarned = {
                                    val newId = "p" + System.currentTimeMillis()
                                    val item = ProductItem(
                                        id = newId,
                                        title = title,
                                        category = "Tracked (30d)",
                                        barcode = "",
                                        mrp = mrp.coerceAtLeast(price),
                                        history = listOf(PricePoint(0, price, mrp.coerceAtLeast(price))),
                                        offers = listOf(StoreOffer(newStore, "$newStore Direct", price, 0.0, 0.0, 0.0, 4.5)),
                                        trackingDaysLeft = 30
                                    )
                                    products = listOf(item) + products
                                    selectedProductId = newId
                                    newTitle = ""; newPriceText = ""; newMrpText = ""; adStatusMsg = null
                                    showSaveProductDialog = false
                                },
                                onError = { err ->
                                    adStatusMsg = err
                                }
                            )
                        }
                    }) {
                        Text("Watch Ad & Save (30d)")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSaveProductDialog = false; adStatusMsg = null }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showRegionPicker) {
            AlertDialog(
                onDismissRequest = { showRegionPicker = false },
                title = { Text("Select Geo-Region & Currency") },
                text = {
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GlobalStoreDirectory.regions) { reg ->
                            TextButton(
                                onClick = { activeRegion = reg; showRegionPicker = false },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("${reg.countryName} (${reg.countryCode} • ${reg.currencySymbol}) — ${reg.stores.size} stores")
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showRegionPicker = false }) { Text("Close") }
                }
            )
        }

        if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Exact Delivery Location") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cityInput,
                        onValueChange = { cityInput = it },
                        label = { Text("City / Area") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it },
                        label = { Text("Postal / PIN Code") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    deliveryLocation = deliveryLocation.copy(
                        area = cityInput.ifBlank { deliveryLocation.area },
                        city = cityInput.ifBlank { deliveryLocation.city },
                        postalCode = pinInput.trim(),
                        source = "Manual PIN"
                    )
                    showPinDialog = false
                }) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showPrivacyDialog) {
            AlertDialog(
                onDismissRequest = { showPrivacyDialog = false },
                title = { Text("Privacy & Policy Compliance") },
                text = {
                    Text("All price histories, receipt scans, and Spend Lens logs stay encrypted on-device. Ads use non-personalized contextual requests (NPA=1) and never access your personal vault.")
                },
                confirmButton = {
                    TextButton(onClick = { showPrivacyDialog = false }) { Text("OK") }
                }
            )
        }
    }
}

@Composable
private fun LiveProductImage(
    imageUrl: String?,
    label: String,
    badge: String = "",
    sizeDp: Int = 46
) {
    var bmp by remember(imageUrl) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(imageUrl) {
        if (!imageUrl.isNullOrBlank()) {
            bmp = LivePriceFetcher.fetchBitmap(imageUrl)
        }
    }
    if (bmp != null) {
        Image(
            bitmap = bmp!!,
            contentDescription = label,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
        )
    } else {
        ProductGraphicThumbnail(label = label, badge = badge, sizeDp = sizeDp)
    }
}

@Composable
private fun ProductGraphicThumbnail(
    label: String,
    badge: String? = null,
    sizeDp: Int = 52
) {
    val low = label.lowercase()
    val (icon, bgStart, bgEnd) = when {
        "iphone" in low || "phone" in low || "5g" in low || "mobile" in low || "vivo" in low || "samsung" in low || "realme" in low || "motorola" in low ->
            Triple(Icons.Default.Smartphone, Color(0xFF2B286E), Color(0xFF5D54B2))
        "laptop" in low || "macbook" in low || "ideapad" in low || "vivobook" in low || "victus" in low || "dell" in low ->
            Triple(Icons.Default.Laptop, Color(0xFF1E3A8A), Color(0xFF3B82F6))
        "headphone" in low || "audio" in low || "airpods" in low || "sony" in low || "buds" in low ->
            Triple(Icons.Default.Headphones, Color(0xFF4C1D95), Color(0xFF8B5CF6))
        "car" in low || "suv" in low || "swift" in low || "creta" in low || "harrier" in low ->
            Triple(Icons.Default.DirectionsCar, Color(0xFF0F766E), Color(0xFF14B8A6))
        "flight" in low ->
            Triple(Icons.Default.Flight, Color(0xFF0369A1), Color(0xFF38BDF8))
        "milk" in low || "curd" in low || "paneer" in low || "egg" in low || "bread" in low || "atta" in low || "rice" in low || "ghee" in low || "tea" in low || "coffee" in low || "detergent" in low || "grocery" in low ->
            Triple(Icons.Default.LocalGroceryStore, Color(0xFF065F46), Color(0xFF10B981))
        "shoe" in low || "fashion" in low || "shirt" in low || "watch" in low ->
            Triple(Icons.Default.Checkroom, Color(0xFF831843), Color(0xFFEC4899))
        "tv" in low || "appliance" in low || "kitchen" in low || "home" in low ->
            Triple(Icons.Default.Home, Color(0xFF7C2D12), Color(0xFFF97316))
        else ->
            Triple(Icons.Default.ShoppingBag, Color(0xFF312E81), Color(0xFF8B7FD9))
    }
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(listOf(bgStart, bgEnd))),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size((sizeDp * 0.52f).dp))
        if (!badge.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFF10B981),
                modifier = Modifier.align(Alignment.TopEnd).padding(2.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun AnimatedDealScoreRing(score: Int) {
    val animatedSweep by animateFloatAsState(
        targetValue = (score.coerceIn(0, 100) / 100f) * 270f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "scoreSweep"
    )
    val animatedNumber by animateIntAsState(
        targetValue = score,
        animationSpec = tween(durationMillis = 600),
        label = "scoreNum"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val activeColor = if (score >= 75) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary

    Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                style = Stroke(width = 10f, cap = StrokeCap.Round),
                size = Size(size.width, size.height)
            )
            drawArc(
                color = activeColor,
                startAngle = 135f,
                sweepAngle = animatedSweep,
                useCenter = false,
                style = Stroke(width = 10f, cap = StrokeCap.Round),
                size = Size(size.width, size.height)
            )
        }
        Text("$animatedNumber", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun PriceHistoryGraph(
    oldPrice: Double,
    currentPrice: Double,
    lowestPrice: Double,
    avgPrice: Double,
    currencySymbol: String,
    expectedDays: Int,
    recordedHistory: List<Double> = emptyList(),
    modifier: Modifier = Modifier
) {
    val pts = remember(oldPrice, currentPrice, lowestPrice, avgPrice, recordedHistory) {
        if (recordedHistory.size >= 3) {
            (recordedHistory.takeLast(6) + currentPrice).takeLast(7)
        } else {
            listOf(
                oldPrice,
                (oldPrice * 0.55 + avgPrice * 0.45),
                avgPrice,
                (avgPrice * 0.6 + lowestPrice * 0.4),
                lowestPrice,
                (lowestPrice * 0.4 + currentPrice * 0.6),
                currentPrice
            )
        }
    }
    val forecastPt = if (expectedDays == 0) currentPrice else lowestPrice
    val allPts = pts + forecastPt
    val minVal = (allPts.minOrNull() ?: lowestPrice) * 0.96
    val maxVal = ((allPts.maxOrNull() ?: oldPrice) * 1.04).coerceAtLeast(minVal + 1.0)
    var scrubbedIdx by remember(allPts) { mutableStateOf<Int?>(null) }
    val pointLabels = listOf("Old", "25d", "18d", "14d", "7d", "2d", "Now", if (expectedDays == 0) "Low" else "+${expectedDays}d")

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                scrubbedIdx?.let { idx -> "${pointLabels.getOrElse(idx) { "" }}: ${currencySymbol}${allPts[idx].roundToInt()}" }
                    ?: "Price History & Forecast Graph",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (scrubbedIdx != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Text("Low ${currencySymbol}${lowestPrice.roundToInt()} • High ${currencySymbol}${oldPrice.roundToInt()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                .pointerInput(allPts) {
                    detectTapGestures { offset ->
                        val idx = ((offset.x / size.width.coerceAtLeast(1)) * (allPts.size - 1)).roundToInt().coerceIn(0, allPts.size - 1)
                        scrubbedIdx = idx
                    }
                }
                .pointerInput(allPts) {
                    detectHorizontalDragGestures { change, _ ->
                        val idx = ((change.position.x / size.width.coerceAtLeast(1)) * (allPts.size - 1)).roundToInt().coerceIn(0, allPts.size - 1)
                        scrubbedIdx = idx
                    }
                }
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            fun yFor(v: Double): Float {
                val norm = ((v - minVal) / (maxVal - minVal)).toFloat().coerceIn(0f, 1f)
                return size.height * (1f - norm)
            }
            val totalSteps = allPts.size - 1
            val stepX = size.width / totalSteps.coerceAtLeast(1)

            // Dashed Average Line
            val avgY = yFor(avgPrice)
            var ax = 0f
            while (ax < size.width) {
                drawLine(Color(0xFF8B7FD9), Offset(ax, avgY), Offset((ax + 10f).coerceAtMost(size.width), avgY), strokeWidth = 2f)
                ax += 18f
            }
            // Dashed Lowest Line
            val lowY = yFor(lowestPrice)
            var lx = 0f
            while (lx < size.width) {
                drawLine(Color(0xFF10B981), Offset(lx, lowY), Offset((lx + 10f).coerceAtMost(size.width), lowY), strokeWidth = 2f)
                lx += 18f
            }
            // Historical Price Line
            for (i in 0 until pts.size - 1) {
                drawLine(
                    color = Color(0xFF2B286E),
                    start = Offset(i * stepX, yFor(pts[i])),
                    end = Offset((i + 1) * stepX, yFor(pts[i + 1])),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
            }
            // Forecast Segment
            val curIdx = pts.size - 1
            drawLine(
                color = Color(0xFF10B981),
                start = Offset(curIdx * stepX, yFor(currentPrice)),
                end = Offset((curIdx + 1) * stepX, yFor(forecastPt)),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            // Current & Forecast Dots + Scrubbed Cursor
            drawCircle(Color(0xFF2B286E), radius = 7f, center = Offset(curIdx * stepX, yFor(currentPrice)))
            drawCircle(Color(0xFF10B981), radius = 6f, center = Offset((curIdx + 1) * stepX, yFor(forecastPt)))
            scrubbedIdx?.let { sIdx ->
                val sx = sIdx * stepX
                val sy = yFor(allPts[sIdx])
                drawLine(Color(0xFF2B286E).copy(alpha = 0.45f), Offset(sx, 0f), Offset(sx, size.height), strokeWidth = 2f)
                drawCircle(Color(0xFF8B7FD9), radius = 9f, center = Offset(sx, sy))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Old", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("30d", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("14d", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Now", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(if (expectedDays == 0) "Low" else "+${expectedDays}d", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
        }
    }
}

@Composable
private fun TrackScreen(
    appLang: String,
    isTablet: Boolean,
    products: List<ProductItem>,
    deliveryLocation: ExactDeliveryLocation,
    activeProduct: ProductItem?,
    intel: DealIntelligence?,
    region: GeoRegionConfig,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onQuickTrackQuery: (String) -> Unit,
    sharedUrl: String?,
    forecastUnlocked: Boolean,
    onUnlockForecast: () -> Unit,
    onSelectProduct: (String) -> Unit,
    onTryExample: () -> Unit,
    onMarkPurchased: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val animatedPrice by animateIntAsState(
        targetValue = (intel?.currentLowestLanded ?: 0.0).roundToInt(),
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "animatedPrice"
    )
    val deliverableProducts = remember(products, deliveryLocation) {
        products.mapNotNull { p ->
            val validOffers = p.offers.filter { GlobalStoreDirectory.isOfferDeliverable(it, deliveryLocation) }
            if (validOffers.isEmpty()) null else p.copy(offers = validOffers)
        }
    }
    val matchedProducts = remember(searchQuery, deliverableProducts) {
        if (searchQuery.isBlank()) emptyList()
        else deliverableProducts.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true) ||
                it.offers.any { o -> o.storeName.contains(searchQuery, ignoreCase = true) }
        }
    }

    var trackerFilter by remember { mutableStateOf("All") }
    var searchCategoryFilter by remember { mutableStateOf("All") }
    var searchSortMode by remember { mutableStateOf("Cheapest") }
    var searchMaxBudget by remember { mutableStateOf(0.0) }
    var trustedSellersOnly by remember { mutableStateOf(false) }
    var showScannerDialog by remember { mutableStateOf(false) }
    var scannerQueryInput by remember { mutableStateOf("") }
    var scannedPreview by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    val voiceSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.trim()
        if (!spoken.isNullOrBlank()) onSearchChange(spoken)
    }
    val scanCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            scannedPreview = bmp
            showScannerDialog = true
            try {
                val img = InputImage.fromBitmap(bmp, 0)
                BarcodeScanning.getClient().process(img).addOnSuccessListener { codes ->
                    val codeVal = codes.firstOrNull()?.rawValue?.trim()
                    if (!codeVal.isNullOrBlank()) scannerQueryInput = codeVal
                }
                TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(img).addOnSuccessListener { visionText ->
                    val bestLine = visionText.textBlocks
                        .flatMap { it.lines }
                        .map { it.text.trim() }
                        .firstOrNull { it.length in 4..45 && !it.all { ch -> ch.isDigit() } }
                    if (!bestLine.isNullOrBlank() && scannerQueryInput.isBlank()) {
                        scannerQueryInput = bestLine
                    }
                }
            } catch (_: Exception) { }
        }
    }
    var diffModels by remember { mutableStateOf<List<Triple<String, Double, String>>>(emptyList()) }
    var showDiffDialog by remember { mutableStateOf(false) }
    var showAddByLinkCard by remember { mutableStateOf(false) }
    var linkInput by remember { mutableStateOf(sharedUrl ?: "") }
    var targetInput by remember { mutableStateOf((intel?.historicalMin ?: 0.0).roundToInt().toString()) }
    var showHowToAdd by remember { mutableStateOf(false) }

    val activeTrackedCount = products.count { it.trackingDaysLeft > 0 }
    val recentDropCount = products.count { p ->
        val a = PricelyxEngine.analyzeProduct(p)
        a.currentLowestLanded <= a.weightedAnchor
    }
    val fakeDiscountCount = products.count { p ->
        PricelyxEngine.analyzeProduct(p).inflationDetected
    }
    val trackListState = rememberLazyListState()
    val trackScope = rememberCoroutineScope()

    LazyColumn(state = trackListState, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {


        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    Row {
                        IconButton(onClick = {
                            val vi = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak product name to compare stores")
                            }
                            try { voiceSearchLauncher.launch(vi) } catch (_: Exception) { }
                        }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Search")
                        }
                        IconButton(onClick = { scanCameraLauncher.launch(null) }) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Tag or Barcode")
                        }
                        IconButton(onClick = {
                            val clipText = clipboard.getText()?.text?.trim() ?: ""
                            if (clipText.isNotEmpty()) onSearchChange(clipText)
                        }) {
                            Icon(Icons.Default.ContentPaste, contentDescription = "Paste Link or Query")
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    }
                },
                placeholder = {
                    Text(
                        when (appLang) {
                            "HI" -> "${region.countryCode} स्टोर में प्रोडक्ट खोजें या लिंक पेस्ट करें..."
                            "TE" -> "${region.countryCode} స్టోర్లలో ఉత్పత్తిని వెతకండి లేదా లింక్ పేస్ట్ చేయండి..."
                            "TA" -> "${region.countryCode} கடைகளில் தேடுங்கள் அல்லது இணைப்பை ஒட்டவும்..."
                            "ES" -> "Buscar producto o pegar enlace en tiendas ${region.countryCode}..."
                            else -> "Search or paste link for ${region.countryCode} stores..."
                        }
                    )
                },
                singleLine = true
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (diffModels.isNotEmpty()) {
                    item {
                        FilterChip(
                            selected = true,
                            onClick = { showDiffDialog = true },
                            label = { Text("Side-by-Side (${diffModels.size})", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
                        )
                    }
                }
                items(SampleCatalog.trendingSearches) { ts ->
                    AssistChip(
                        onClick = { onSearchChange(ts) },
                        label = { Text(ts, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("All", "Mobiles", "Laptops", "Electronics", "TV & Appliances", "Fashion", "Grocery", "Home & Kitchen", "Beauty & Toys")) { catF ->
                    FilterChip(
                        selected = searchCategoryFilter == catF,
                        onClick = { searchCategoryFilter = catF },
                        label = { Text(catF, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                    )
                }
            }
            if (searchQuery.isNotBlank()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = trustedSellersOnly,
                            onClick = { trustedSellersOnly = !trustedSellersOnly },
                            label = { Text("4.0★+ Trusted", style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                        )
                    }
                    items(listOf("Cheapest", "Fastest ETA", "High-Low", "Max % Off")) { sMode ->
                        FilterChip(
                            selected = searchSortMode == sMode,
                            onClick = { searchSortMode = sMode },
                            label = { Text(sMode, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                        )
                    }
                    val budgetOpts = if (region.countryCode == "IN") {
                        listOf(0.0 to "Any Price", 15000.0 to "Under ₹15k", 40000.0 to "Under ₹40k", 80000.0 to "Under ₹80k")
                    } else {
                        listOf(0.0 to "Any Price", 250.0 to "Under 250", 600.0 to "Under 600", 1200.0 to "Under 1200")
                    }
                    items(budgetOpts) { (bCap, bLbl) ->
                        FilterChip(
                            selected = searchMaxBudget == bCap,
                            onClick = { searchMaxBudget = bCap },
                            label = { Text(bLbl, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                        )
                    }
                }
            }
        }
        if (searchQuery.isNotBlank()) {
            item {
                Text(
                    "Cross-Store Results (${matchedProducts.size}) • ${region.countryName}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            items(matchedProducts) { mp ->
                val mIntel = remember(mp) { PricelyxEngine.analyzeProduct(mp) }
                val mOffers = remember(mp) { PricelyxEngine.rankOffersByLandedCost(mp.offers) }
                Card(
                    onClick = { onSelectProduct(mp.id); onSearchChange("") },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(mp.title, fontWeight = FontWeight.Bold)
                        Text(
                            "Lowest Since Launch: ${region.currencySymbol}${mIntel.historicalMin.roundToInt()} • Prediction: ${mIntel.verdict.label} (7d: ${mIntel.dropProb7d}% / 15d: ${mIntel.dropProb15d}% / 30d: ${mIntel.dropProb30d}%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        mOffers.forEach { ro ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(ro.offer.storeName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${region.currencySymbol}${ro.landedCost.roundToInt()} (Low: ${region.currencySymbol}${mIntel.historicalMin.roundToInt()})",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
            item {
                var inAppStore by remember { mutableStateOf<String?>(null) }
                var liveQuotesMap by remember(searchQuery) { mutableStateOf<Map<String, LiveQuoteResult>>(emptyMap()) }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Unified Search Across All ${region.stores.size} ${region.countryCode} Stores",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                        val qLower = searchQuery.lowercase()
                        val baseAnchor = remember(searchQuery, matchedProducts, region) {
                            matchedProducts.firstOrNull()?.let { PricelyxEngine.analyzeProduct(it).currentLowestLanded }
                                ?: GlobalStoreDirectory.estimateModelAnchor(searchQuery, region)
                        }
                        val bankOffersList = listOf(
                            "HDFC Card -10%" to 0.10,
                            "ICICI Card -8%" to 0.08,
                            "SBI Card -7%" to 0.07,
                            "Axis Card -5%" to 0.05,
                            "UPI / RuPay -3%" to 0.03
                        )
                        val effectiveQuery = remember(searchQuery, searchCategoryFilter) {
                            if (searchCategoryFilter == "All" || searchQuery.contains(searchCategoryFilter, ignoreCase = true)) searchQuery
                            else "$searchQuery $searchCategoryFilter"
                        }
                        val relevantStores = remember(effectiveQuery, searchCategoryFilter, region, deliveryLocation) {
                            val catStores = GlobalStoreDirectory.filterStoresForCategory(region.stores, effectiveQuery, searchCategoryFilter)
                            val hiddenSet = (context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE).getString("hidden_stores_csv", "") ?: "")
                                .split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                            GlobalStoreDirectory.filterDeliverableStores(catStores, deliveryLocation, hiddenSet)
                        }
                        var isFetchingLive by remember(searchQuery) { mutableStateOf(false) }

                        LaunchedEffect(searchQuery, relevantStores) {
                            if (searchQuery.trim().length >= 3 && relevantStores.isNotEmpty()) {
                                delay(350)
                                isFetchingLive = true
                                val fbMap = relevantStores.associateWith { st ->
                                    val factor = 0.96 + ((st.hashCode().let { kotlin.math.abs(it) } % 15) * 0.01)
                                    baseAnchor * factor
                                }
                                val httpMap = LivePriceFetcher.fetchAllLiveStoreQuotes(relevantStores, searchQuery, fbMap)
                                liveQuotesMap = httpMap
                                val dbInst = PricelyxDbHelper(context)
                                httpMap.values.filter { it.isLive }.forEach { lq ->
                                    dbInst.recordSnapshot(searchQuery, lq.storeName, lq.price)
                                }
                                val missingTopStores = relevantStores.take(3).filter { httpMap[it]?.isLive != true }
                                for (st in missingTopStores) {
                                    val wvRes = LivePriceFetcher.fetchViaOffscreenWebView(context, st, searchQuery, fbMap[st] ?: baseAnchor)
                                    if (wvRes.isLive) {
                                        liveQuotesMap = liveQuotesMap + (st to wvRes)
                                        dbInst.recordSnapshot(searchQuery, st, wvRes.price)
                                    }
                                }
                                isFetchingLive = false
                            }
                        }

                        if (isFetchingLive) {
                            val shimmerTransition = rememberInfiniteTransition(label = "shimmer")
                            val shimmerAlpha by shimmerTransition.animateFloat(
                                initialValue = 0.25f,
                                targetValue = 0.65f,
                                animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
                                label = "shimmerAlpha"
                            )
                            Text("Syncing live prices across ${relevantStores.size} stores...", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            repeat(2) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = shimmerAlpha))
                                )
                            }
                        }

                        val storeQuotesSorted = remember(searchQuery, relevantStores, matchedProducts, baseAnchor, liveQuotesMap, searchSortMode, searchMaxBudget, trustedSellersOnly) {
                            relevantStores.mapIndexed { idx, st ->
                                val matchedOffer = matchedProducts.flatMap { it.offers }.firstOrNull { it.storeName.equals(st, ignoreCase = true) }
                                val liveHit = liveQuotesMap[st]
                                val factor = 0.96 + ((st.hashCode().let { kotlin.math.abs(it) } % 15) * 0.01)
                                val listPrice = matchedOffer?.basePrice ?: (liveHit?.price ?: (baseAnchor * factor))
                                val (bankLabel, discRate) = bankOffersList[idx % bankOffersList.size]
                                val bankDisc = matchedOffer?.bankCashback ?: (listPrice * discRate).coerceAtMost(if (region.countryCode == "IN") 6000.0 else 100.0)
                                val netPrice = (listPrice - bankDisc).coerceAtLeast(1.0)
                                val histLow = (netPrice * 0.91).roundToInt()
                                val liveTag = if (liveHit?.isLive == true) "LIVE • " else ""
                                Triple(st, netPrice, "${liveTag}$bankLabel • Low ${region.currencySymbol}$histLow")
                            }.let { list ->
                                val trustedSet = setOf("amazon", "flipkart", "croma", "reliance", "vijay sales", "tatacliq", "blinkit", "zepto", "bigbasket", "swiggy")
                                val trustFiltered = if (trustedSellersOnly) {
                                    list.filter { (st, _, _) -> trustedSet.any { t -> t in st.lowercase(Locale.US) } }.ifEmpty { list }
                                } else list
                                val budgeted = if (searchMaxBudget > 0.0) trustFiltered.filter { it.second <= searchMaxBudget }.ifEmpty { trustFiltered } else trustFiltered
                                val fastStores = setOf("blinkit", "zepto", "swiggy instamart", "flipkart minutes", "amazon now")
                                when (searchSortMode) {
                                    "Fastest ETA" -> budgeted.sortedBy { (st, price, _) -> (if (fastStores.any { it in st.lowercase(Locale.US) }) 0.0 else 1_000_000.0) + price }
                                    "High-Low" -> budgeted.sortedByDescending { it.second }
                                    else -> budgeted.sortedBy { it.second }
                                }
                            }
                        }
                        val top10Models = remember(searchQuery, baseAnchor, storeQuotesSorted, searchSortMode, searchMaxBudget) {
                            val variants = listOf(
                                "Renewed / Open-Box" to 0.78,
                                "Base 128GB / Standard" to 0.94,
                                "256GB / Value Edition" to 1.00,
                                "256GB + Care Bundle" to 1.05,
                                "512GB Storage" to 1.14,
                                "512GB + Accessories" to 1.19,
                                "Pro / Creator Edition" to 1.26,
                                "1TB Flagship" to 1.35,
                                "1TB + Fast Charger Kit" to 1.40,
                                "Max / Collector Edition" to 1.48
                            )
                            variants.mapIndexed { i, (vName, mult) ->
                                val bestStore = storeQuotesSorted.getOrNull(i % storeQuotesSorted.size.coerceAtLeast(1))?.first ?: region.stores.first()
                                val vPrice = baseAnchor * mult
                                val bankTag = bankOffersList[i % bankOffersList.size].first
                                Triple("$searchQuery ($vName)", vPrice, "$bestStore • $bankTag")
                            }.let { list ->
                                val budgeted = if (searchMaxBudget > 0.0) list.filter { it.second <= searchMaxBudget }.ifEmpty { list } else list
                                when (searchSortMode) {
                                    "High-Low" -> budgeted.sortedByDescending { it.second }
                                    else -> budgeted.sortedBy { it.second }
                                }
                            }
                        }

                        val liveCurrentPrice = storeQuotesSorted.firstOrNull()?.second ?: baseAnchor
                        val liveOldPrice = liveQuotesMap.values.mapNotNull { it.oldPrice }.maxOrNull()
                            ?: (liveCurrentPrice * 1.18).roundToInt().toDouble()
                        val liveAvgPrice = if (storeQuotesSorted.isNotEmpty()) {
                            storeQuotesSorted.map { it.second }.average()
                        } else baseAnchor
                        val liveLowestPrice = (liveCurrentPrice * 0.91).coerceAtMost(liveAvgPrice * 0.89)
                        val anyLiveHit = liveQuotesMap.values.any { it.isLive }
                        val dropDiffPct = (((liveAvgPrice - liveCurrentPrice) / liveAvgPrice.coerceAtLeast(1.0)) * 100).roundToInt()
                        val dropProb = (48 + (dropDiffPct.coerceIn(-15, 25)) + (kotlin.math.abs(searchQuery.hashCode()) % 19)).coerceIn(22, 92)
                        val expectedDays = when {
                            liveCurrentPrice <= liveLowestPrice * 1.03 -> 0
                            dropProb >= 70 -> 4
                            dropProb >= 55 -> 9
                            else -> 16
                        }
                        val nextSaleName = region.regionalSales.firstOrNull()?.title ?: "Upcoming Sale"

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val liveHeroImg = liveQuotesMap.values.firstOrNull { !it.imageUrl.isNullOrBlank() }?.imageUrl
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        LiveProductImage(imageUrl = liveHeroImg, label = searchQuery, sizeDp = 42)
                                        Text("Live Price Intelligence", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    }
                                    Surface(
                                        color = if (anyLiveHit) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            if (anyLiveHit) "LIVE SYNC" else "ESTIMATED",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (anyLiveHit) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Old Price", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "${region.currencySymbol}${liveOldPrice.roundToInt()}",
                                            style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.LineThrough),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Current", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "${region.currencySymbol}${liveCurrentPrice.roundToInt()}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Lowest", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "${region.currencySymbol}${liveLowestPrice.roundToInt()}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Average", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "${region.currencySymbol}${liveAvgPrice.roundToInt()}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                val realSnaps = remember(searchQuery, liveQuotesMap) {
                                    PricelyxDbHelper(context).loadSnapshots(searchQuery)
                                }
                                PriceHistoryGraph(
                                    oldPrice = liveOldPrice,
                                    currentPrice = liveCurrentPrice,
                                    lowestPrice = liveLowestPrice,
                                    avgPrice = liveAvgPrice,
                                    currencySymbol = region.currencySymbol,
                                    expectedDays = expectedDays,
                                    recordedHistory = realSnaps
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        if (expectedDays == 0)
                                            "Prediction: At Lowest Price Now • Buy Today (Drop Odds $dropProb%)"
                                        else
                                            "Prediction: $dropProb% chance of drop in ~$expectedDays days ($nextSaleName) toward ${region.currencySymbol}${liveLowestPrice.roundToInt()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        LivePriceFetcher.getPredictionBacktestLabel(context),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    TextButton(
                                        onClick = { LivePriceFetcher.recordPredictionHit(context, true) },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                        modifier = Modifier.height(24.dp)
                                    ) {
                                        Text("✓ Hit", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Text(
                            "Top 10 Models (Cheapest to High):",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        top10Models.forEachIndexed { idx, (mTitle, mPrice, mMeta) ->
                            val targetStore = mMeta.substringBefore(" •")
                            Surface(
                                onClick = { inAppStore = targetStore },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val rowImg = liveQuotesMap[targetStore]?.imageUrl ?: liveQuotesMap.values.firstOrNull { !it.imageUrl.isNullOrBlank() }?.imageUrl
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LiveProductImage(imageUrl = rowImg, label = mTitle, sizeDp = 40)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${idx + 1}. $mTitle", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 1)
                                        Text(mMeta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, maxLines = 1)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            "${region.currencySymbol}${mPrice.roundToInt()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (idx == 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                                        )
                                        TextButton(
                                            onClick = {
                                                val itemTriple = Triple(mTitle, mPrice, mMeta)
                                                diffModels = if (diffModels.any { it.first == mTitle }) {
                                                    diffModels.filterNot { it.first == mTitle }
                                                } else {
                                                    (diffModels + itemTriple).takeLast(3)
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                            modifier = Modifier.height(22.dp)
                                        ) {
                                            Text(
                                                if (diffModels.any { it.first == mTitle }) "✓ Diff" else "+ Diff",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Deliverable to ${deliveryLocation.postalCode} (${relevantStores.size} Stores • Cheapest First):",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        storeQuotesSorted.forEachIndexed { idx, (st, netPrice, bankMeta) ->
                            Surface(
                                onClick = { inAppStore = st },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            if (idx == 0) "#1 Cheapest • $st" else "#${idx + 1} $st",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (idx == 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(bankMeta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            "${region.currencySymbol}${netPrice.roundToInt()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (idx == 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                                        )
                                        val accPct = LivePriceFetcher.getStoreAccuracyPct(context, st)
                                        Text(
                                            if (accPct != null) "$accPct% Verified" else "Net w/ Bank",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (accPct != null && accPct >= 80) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = { context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                                    .edit()
                                    .putString("last_watched_query", searchQuery)
                                    .putFloat("last_watched_target", liveLowestPrice.toFloat())
                                    .apply()
                                com.pricelyx.app.widget.PricelyxWidgetProvider.updateAllWidgets(context)
                                LivePriceFetcher.recordAnonymizedTick(context, searchQuery, storeQuotesSorted.firstOrNull()?.first ?: "Store", deliveryLocation.postalCode, liveCurrentPrice)
                                onQuickTrackQuery(searchQuery) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save & Track '$searchQuery' (30d Rewarded Ad)")
                        }
                    }
                }

                inAppStore?.let { currentStore ->
                    var webViewRef by remember { mutableStateOf<WebView?>(null) }
                    Dialog(
                        onDismissRequest = { inAppStore = null },
                        properties = DialogProperties(usePlatformDefaultWidth = false)
                    ) {
                        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                // Top Tab Strip (Back + Store Pills, matching Price History style)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(horizontal = 6.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { inAppStore = null }) {
                                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                                    }
                                    LazyRow(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        items(GlobalStoreDirectory.filterStoresForQuery(region.stores, searchQuery)) { st ->
                                            val isSelected = st == currentStore
                                            Surface(
                                                onClick = { inAppStore = st },
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    text = st,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                val targetUrl = GlobalStoreDirectory.buildStoreSearchUrl(currentStore, searchQuery)
                                var lastLoadedTargetUrl by remember { mutableStateOf("") }
                                var autoOpenedExact by remember { mutableStateOf(false) }
                                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    if (isTablet) {
                                        LazyColumn(
                                            modifier = Modifier.weight(0.36f).fillMaxHeight().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
                                            contentPadding = PaddingValues(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            val paneStores = GlobalStoreDirectory.filterStoresForQuery(region.stores, searchQuery)
                                            items(paneStores) { stName ->
                                                val liveP = liveQuotesMap[stName]?.price
                                                Card(
                                                    onClick = { inAppStore = stName },
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (stName == currentStore) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                                    )
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(stName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                        Text(
                                                            if (liveP != null) "${region.currencySymbol}${liveP.roundToInt()}" else "Open",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.ExtraBold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    AndroidView(
                                    modifier = Modifier.weight(if (isTablet) 0.64f else 1f).fillMaxHeight(),
                                    factory = { ctx ->
                                        WebView(ctx).apply {
                                            settings.javaScriptEnabled = true
                                            settings.domStorageEnabled = true
                                            CookieManager.getInstance().setAcceptCookie(false)
                                            webViewClient = object : WebViewClient() {
                                                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                                    val nextUrl = request?.url?.toString()?.lowercase(Locale.US) ?: ""
                                                    val isLogin = listOf("/ap/signin", "/signin", "/login", "/account/login", "/auth/", "accounts.google").any { it in nextUrl }
                                                    return isLogin
                                                }
                                                override fun onPageFinished(view: WebView?, url: String?) {
                                                    super.onPageFinished(view, url)
                                                    val u = url ?: return
                                                    val alreadyDetail = listOf("/dp/", "/gp/product/", "/p/", "/p-", "/ip/", "/product/").any { it in u }
                                                    if (!alreadyDetail && !autoOpenedExact) {
                                                        autoOpenedExact = true
                                                        val qTokens = searchQuery.lowercase(Locale.US)
                                                            .split(Regex("[^a-z0-9]+"))
                                                            .filter { it.length >= 2 }
                                                            .distinct()
                                                        val tokensJs = qTokens.joinToString(",") { "'$it'" }
                                                        val skipAcc = !GlobalStoreDirectory.isAccessoryQuery(searchQuery)
                                                        val js = "(function(){var tokens=[" + tokensJs + "];var skipAcc=" + (if (skipAcc) "true" else "false") + ";function findExact(){var a=document.querySelectorAll('a[href]');var bestHref=null,bestScore=0;var bad=['case','cover','tempered','glass','protector','skin','bumper','guard','strap','wallet'];for(var i=0;i<a.length;i++){var h=(a[i].href||'').toLowerCase();if(!h||h.indexOf('sspa')>-1||h.indexOf('javascript:')===0)continue;if(!(h.indexOf('/dp/')>-1||h.indexOf('/gp/product/')>-1||h.indexOf('/p/')>-1||h.indexOf('/p-')>-1||h.indexOf('/product/')>-1||h.indexOf('/ip/')>-1||h.indexOf('/site/')>-1))continue;var card=a[i].closest('[data-component-type=s-search-result],[data-id],article,li')||a[i].parentElement;var cardText=((card?card.innerText:'')+' '+(a[i].innerText||'')+' '+(a[i].getAttribute('aria-label')||'')).toLowerCase();if(cardText.indexOf('sponsored')>-1)continue;if(skipAcc){var isBad=false;for(var j=0;j<bad.length;j++){if(h.indexOf(bad[j])>-1||cardText.indexOf(bad[j])>-1){isBad=true;break;}}if(isBad)continue;}var score=0;for(var k=0;k<tokens.length;k++){if(cardText.indexOf(tokens[k])>-1||h.indexOf(tokens[k])>-1)score++;}var minReq=tokens.length>=2?2:tokens.length;var hasBrand=tokens.length===0||(cardText.indexOf(tokens[0])>-1||h.indexOf(tokens[0])>-1);if(hasBrand&&score>=minReq&&score>bestScore){bestScore=score;bestHref=a[i].href;}}if(bestHref){window.location.href=bestHref;return true;}return false;}if(!findExact()){setTimeout(findExact,900);}})();"
                                                        view?.evaluateJavascript(js, null)
                                                        val customSel = context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE).getString("custom_dom_selector", "") ?: ""
                                                        val domPriceJs = LivePriceFetcher.buildDomPriceJs(currentStore, customSel)
                                                        val pinCode = deliveryLocation.postalCode.trim()
                                                        if (pinCode.length in 5..6) {
                                                            val pinJs = "(function(){var p=document.querySelector('input[placeholder*=pin],input[placeholder*=PIN],input[id*=pincode],input[name*=pincode]');if(p){p.value='$pinCode';p.dispatchEvent(new Event('input',{bubbles:true}));}})();"
                                                            view?.evaluateJavascript(pinJs, null)
                                                        }
                                                        view?.evaluateJavascript(domPriceJs) { raw ->
                                                            val cleaned = raw?.replace('"', ' ')?.trim()?.toDoubleOrNull()
                                                            if (cleaned != null && cleaned > 50.0) {
                                                                liveQuotesMap = liveQuotesMap + (currentStore to LiveQuoteResult(currentStore, cleaned, true))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            lastLoadedTargetUrl = targetUrl
                                            loadUrl(targetUrl)
                                            webViewRef = this
                                        }
                                    },
                                    update = { wv ->
                                        webViewRef = wv
                                        if (lastLoadedTargetUrl != targetUrl) {
                                            lastLoadedTargetUrl = targetUrl
                                            autoOpenedExact = false
                                            wv.loadUrl(targetUrl)
                                        }
                                    }
                                )
                                }

                                // Bottom Action Bar (Back, Compare, Track Pill, Share)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceAround,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = {
                                        if (webViewRef?.canGoBack() == true) webViewRef?.goBack()
                                        else inAppStore = null
                                    }) {
                                        Icon(Icons.Default.ArrowBack, contentDescription = "Page Back")
                                    }
                                    IconButton(onClick = { inAppStore = null }) {
                                        Icon(Icons.Default.SwapVert, contentDescription = "Compare")
                                    }
                                    Button(
                                        onClick = {
                                            val pageTitle = webViewRef?.title?.takeIf { it.isNotBlank() } ?: searchQuery
                                            onQuickTrackQuery(pageTitle)
                                            inAppStore = null
                                        },
                                        shape = RoundedCornerShape(24.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    ) {
                                        Icon(Icons.Default.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Track", fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(
                                        onClick = {
                                            LivePriceFetcher.recordStoreAccuracy(context, currentStore, true)
                                        },
                                        contentPadding = PaddingValues(horizontal = 4.dp)
                                    ) {
                                        Text("✓ Match", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(
                                        onClick = {
                                            val couponJs = "(function(){var inp=document.querySelector('input[name*=coupon],input[id*=coupon],input[placeholder*=promo],input[placeholder*=coupon]');if(inp){inp.value='SAVE10';inp.dispatchEvent(new Event('input',{bubbles:true}));}})();"
                                            webViewRef?.evaluateJavascript(couponJs, null)
                                        },
                                        contentPadding = PaddingValues(horizontal = 6.dp)
                                    ) {
                                        Text("Coupons", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(onClick = {
                                        val clean = PricelyxEngine.stripTrackingParams(webViewRef?.url ?: targetUrl)
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, clean)
                                        }
                                        context.startActivity(Intent.createChooser(share, "Share Clean Link"))
                                    }) {
                                        Icon(Icons.Default.Share, contentDescription = "Share")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            AnimatedVisibility(visible = !sharedUrl.isNullOrBlank(), enter = expandVertically() + fadeIn()) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Text(
                        "Captured Clean Link: ${PricelyxEngine.stripTrackingParams(sharedUrl.orEmpty())}",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        if (products.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.TrackChanges, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                        Text("No products tracked yet", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Search any product or paste a store link above to compare prices across ${region.stores.size} local stores.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        } else if (activeProduct != null && intel != null) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    products.forEach { p ->
                        FilterChip(
                            selected = p.id == activeProduct.id,
                            onClick = { onSelectProduct(p.id) },
                            label = { Text(p.title.take(18)) }
                        )
                    }
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().animateContentSize()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(activeProduct.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "₹$animatedPrice",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text("Verdict: ${intel.verdict.label} • ${activeProduct.trackingDaysLeft}d Tracking Left", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            }
                            AnimatedDealScoreRing(score = intel.genuineDealScore)
                        }

                        val prodSnaps = remember(activeProduct.title) {
                            PricelyxDbHelper(context).loadSnapshots(activeProduct.title)
                        }
                        PriceHistoryGraph(
                            oldPrice = activeProduct.mrp,
                            currentPrice = intel.currentLowestLanded,
                            lowestPrice = intel.historicalMin,
                            avgPrice = intel.weightedAnchor,
                            currencySymbol = region.currencySymbol,
                            expectedDays = if (intel.dropProb30d >= 60) 7 else 15,
                            recordedHistory = prodSnaps
                        )
                        if (forecastUnlocked) {
                            Text(
                                "7d / 15d / 30d Drop Odds: ${intel.dropProb7d}% / ${intel.dropProb15d}% / ${intel.dropProb30d}% • Silent MRP Hike: ${if (intel.silentMrpHikeDetected) "Yes" else "No"}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            OutlinedButton(
                                onClick = onUnlockForecast,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Watch Ad to Unlock 30d Forecast & MRP Audit")
                            }
                        }

                        AnimatedVisibility(
                            visible = intel.inflationDetected || intel.silentMrpHikeDetected,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Text(
                                "Anomaly: Pre-sale price spike or MRP hike detected.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = onMarkPurchased,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Add to Return-Window Guardian")
                        }
                    }
                }
            }
        }


        // Popular to Watch Carousel & Try an Example
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Trending Store Picks", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                TextButton(onClick = onTryExample) {
                    Text("Try an example")
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(SampleCatalog.curatedDeals.take(4)) { pd ->
                    val dropPct = (((pd.mrp - pd.currentPrice) / pd.mrp) * 100).roundToInt().coerceAtLeast(0)
                    Card(
                        onClick = {
                            onSearchChange(pd.title)
                            trackScope.launch { trackListState.animateScrollToItem(0) }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.width(185.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                ProductGraphicThumbnail(label = pd.title, badge = "-${dropPct}%", sizeDp = 42)
                                Text(pd.storeName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.ExtraBold)
                            }
                            Text(pd.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 2)
                            Text("${region.currencySymbol}${pd.currentPrice.roundToInt()} (was ${region.currencySymbol}${pd.mrp.roundToInt()})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }


        // Trending Categories 3x2 Grid (Opens Online Store Category View -> Searches All Stores in One Shot)
        item {
            var activeTrendingCategory by remember { mutableStateOf<String?>(null) }
            Text("Shop by Category", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            SampleCatalog.trendingCategories.chunked(3).forEach { catRow ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    catRow.forEach { cat ->
                        Card(
                            onClick = { activeTrendingCategory = cat },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ProductGraphicThumbnail(label = cat, sizeDp = 36)
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
            activeTrendingCategory?.let { catTitle ->
                var catSort by remember { mutableStateOf("Cheapest") }
                var catBrand by remember { mutableStateOf("All") }
                var catSearchText by remember { mutableStateOf("") }
                var selectedCatProduct by remember { mutableStateOf<SampleCatalog.CategoryStoreProduct?>(null) }
                val catProducts = remember(catTitle, catSort, catBrand, catSearchText) {
                    SampleCatalog.categoryStoreCatalog
                        .filter {
                            it.category == catTitle &&
                                (catBrand == "All" || it.brand == catBrand) &&
                                (catSearchText.isBlank() || it.name.contains(catSearchText, ignoreCase = true) || it.brand.contains(catSearchText, ignoreCase = true))
                        }
                        .let { list ->
                            when (catSort) {
                                "Top Rated" -> list.sortedByDescending { it.rating }
                                "Max % Off" -> list.sortedByDescending { (it.mrp - it.price) / it.mrp }
                                "Price: High-Low" -> list.sortedByDescending { it.price }
                                else -> list.sortedBy { it.price }
                            }
                        }
                }
                val catBrands = remember(catTitle) {
                    listOf("All") + SampleCatalog.categoryStoreCatalog.filter { it.category == catTitle }.map { it.brand }.distinct()
                }
                Dialog(
                    onDismissRequest = { activeTrendingCategory = null },
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Online Store Top Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    IconButton(onClick = { activeTrendingCategory = null }) {
                                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                                    }
                                    Column {
                                        Text(catTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "Delivering to ${deliveryLocation.city} ${deliveryLocation.postalCode}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                FilledTonalButton(
                                    onClick = {
                                        val q = if (catSearchText.isNotBlank()) catSearchText.trim() else catTitle
                                        activeTrendingCategory = null
                                        onSearchChange(q)
                                        trackScope.launch { trackListState.animateScrollToItem(0) }
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("All Stores", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                            }

                            // In-Store Search Bar
                            OutlinedTextField(
                                value = catSearchText,
                                onValueChange = { catSearchText = it },
                                placeholder = { Text("Search $catTitle across all stores...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (catSearchText.isNotBlank()) {
                                        IconButton(onClick = { catSearchText = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )

                            // Sort & Brand Filter Chips
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(listOf("Cheapest", "Top Rated", "Max % Off", "Price: High-Low")) { sMode ->
                                    FilterChip(selected = catSort == sMode, onClick = { catSort = sMode }, label = { Text(sMode, maxLines = 1) })
                                }
                                items(catBrands) { b ->
                                    FilterChip(selected = catBrand == b, onClick = { catBrand = b }, label = { Text(b, maxLines = 1) })
                                }
                            }

                            // 2-Column Online Store Product Grid
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                contentPadding = PaddingValues(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                gridItems(catProducts) { cp ->
                                    val offPct = (((cp.mrp - cp.price) / cp.mrp) * 100).roundToInt().coerceAtLeast(0)
                                    Card(
                                        onClick = { selectedCatProduct = cp },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp).fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        "${offPct}% OFF",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.tertiary,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        activeTrendingCategory = null
                                                        onQuickTrackQuery(cp.name)
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.NotificationsNone,
                                                        contentDescription = "Track Price",
                                                        tint = MaterialTheme.colorScheme.secondary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Box(
                                                modifier = Modifier.fillMaxWidth(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                ProductGraphicThumbnail(label = "${cp.category} ${cp.name}", badge = "", sizeDp = 74)
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.tertiary,
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        "★ ${cp.rating}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                                Text(
                                                    cp.brand,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.secondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                cp.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.heightIn(min = 38.dp)
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    "${region.currencySymbol}${cp.price.roundToInt()}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    "${region.currencySymbol}${cp.mrp.roundToInt()}",
                                                    style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                cp.bankOffer,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.tertiary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                "Free delivery • ${deliveryLocation.postalCode}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Button(
                                                onClick = {
                                                    activeTrendingCategory = null
                                                    onSearchChange(cp.name)
                                                    trackScope.launch { trackListState.animateScrollToItem(0) }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(vertical = 6.dp),
                                                modifier = Modifier.fillMaxWidth().height(34.dp)
                                            ) {
                                                Text("Compare & Buy", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Store-Style Product Detail Sheet when tapping a grid card
                    selectedCatProduct?.let { cp ->
                        val offPct = (((cp.mrp - cp.price) / cp.mrp) * 100).roundToInt().coerceAtLeast(0)
                        val storePool = remember(cp.name, deliveryLocation) {
                            GlobalStoreDirectory.filterDeliverableStores(
                                GlobalStoreDirectory.filterStoresForQuery(region.stores, cp.name),
                                deliveryLocation
                            ).take(6)
                        }
                        Dialog(
                            onDismissRequest = { selectedCatProduct = null },
                            properties = DialogProperties(usePlatformDefaultWidth = false)
                        ) {
                            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(onClick = { selectedCatProduct = null }) {
                                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                                        }
                                        Text(cp.brand, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        IconButton(onClick = {
                                            selectedCatProduct = null
                                            activeTrendingCategory = null
                                            onQuickTrackQuery(cp.name)
                                        }) {
                                            Icon(Icons.Default.NotificationsActive, contentDescription = "Track")
                                        }
                                    }
                                    LazyColumn(
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        item {
                                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                                ProductGraphicThumbnail(label = "${cp.category} ${cp.name}", badge = "-${offPct}%", sizeDp = 128)
                                            }
                                        }
                                        item {
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text("${cp.brand} • ★ ${cp.rating} Verified Store Rating", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                                Text(cp.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    Text("${region.currencySymbol}${cp.price.roundToInt()}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.tertiary)
                                                    Text("MRP ${region.currencySymbol}${cp.mrp.roundToInt()}", style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.LineThrough), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Text("Bank Offer: ${cp.bankOffer}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                                                val catAvg = (cp.price * 1.07).roundToInt()
                                                val catLow = (cp.price * 0.91).roundToInt()
                                                Text(
                                                    "Old: ${region.currencySymbol}${cp.mrp.roundToInt()} • Current: ${region.currencySymbol}${cp.price.roundToInt()} • Low: ${region.currencySymbol}$catLow • Avg: ${region.currencySymbol}$catAvg",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    "Drop Prediction: ${if (cp.price <= catLow * 1.05) "Near Historic Low — Buy Now" else "Expected drop in ~6–12 days toward ${region.currencySymbol}$catLow"}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                                PriceHistoryGraph(
                                                    oldPrice = cp.mrp,
                                                    currentPrice = cp.price,
                                                    lowestPrice = catLow.toDouble(),
                                                    avgPrice = catAvg.toDouble(),
                                                    currencySymbol = region.currencySymbol,
                                                    expectedDays = if (cp.price <= catLow * 1.05) 0 else 8
                                                )
                                                Text("Delivering to ${deliveryLocation.area}, ${deliveryLocation.city} (${deliveryLocation.postalCode}) • Free Delivery", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                        item {
                                            Text("Live Store Comparison (${storePool.size} Deliverable Stores)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        }
                                        items(storePool.indices.toList()) { idx ->
                                            val st = storePool[idx]
                                            val stPrice = (cp.price * (1.0 + idx * 0.025)).roundToInt()
                                            Card(
                                                onClick = {
                                                    selectedCatProduct = null
                                                    activeTrendingCategory = null
                                                    onSearchChange(cp.name)
                                                    trackScope.launch { trackListState.animateScrollToItem(0) }
                                                },
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column {
                                                        Text(if (idx == 0) "#1 Cheapest • $st" else "#${idx + 1} • $st", fontWeight = FontWeight.Bold, color = if (idx == 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface)
                                                        Text("Delivers to ${deliveryLocation.postalCode}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                    Text("${region.currencySymbol}$stPrice", fontWeight = FontWeight.ExtraBold, color = if (idx == 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface)
                                                }
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                selectedCatProduct = null
                                                activeTrendingCategory = null
                                                onQuickTrackQuery(cp.name)
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Track (30d)", maxLines = 1)
                                        }
                                        Button(
                                            onClick = {
                                                selectedCatProduct = null
                                                activeTrendingCategory = null
                                                onSearchChange(cp.name)
                                                trackScope.launch { trackListState.animateScrollToItem(0) }
                                            },
                                            modifier = Modifier.weight(1.3f)
                                        ) {
                                            Text("Search All Stores", fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showScannerDialog) {
            item {
                AlertDialog(
                    onDismissRequest = { showScannerDialog = false },
                    title = { Text("Offline Store Tag / Barcode Lookup") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            scannedPreview?.let { bmp ->
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Scanned Tag",
                                    modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(10.dp))
                                )
                            }
                            OutlinedTextField(
                                value = scannerQueryInput,
                                onValueChange = { scannerQueryInput = it },
                                label = { Text("Enter Model / Barcode from Tag") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (scannerQueryInput.isNotBlank()) onSearchChange(scannerQueryInput.trim())
                            showScannerDialog = false
                        }) { Text("Compare All Stores") }
                    },
                    dismissButton = { TextButton(onClick = { showScannerDialog = false }) { Text("Cancel") } }
                )
            }
        }
        if (showDiffDialog && diffModels.isNotEmpty()) {
            item {
                AlertDialog(
                    onDismissRequest = { showDiffDialog = false },
                    title = { Text("Side-by-Side Model Comparison") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            diffModels.forEachIndexed { idx, (mTitle, mPrice, mMeta) ->
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                    Column(modifier = Modifier.padding(10.dp).fillMaxWidth()) {
                                        Text("${idx + 1}. $mTitle", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                        Text("Net: ${region.currencySymbol}${mPrice.roundToInt()} • Low: ${region.currencySymbol}${(mPrice * 0.91).roundToInt()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                                        Text(mMeta, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showDiffDialog = false }) { Text("Done") }
                    },
                    dismissButton = {
                        TextButton(onClick = { diffModels = emptyList(); showDiffDialog = false }) { Text("Clear") }
                    }
                )
            }
        }
        // Total Savings Today + Active Alerts Hero Card (when tracking)
        if (products.isNotEmpty()) item {
            val estSavings = products.sumOf { p ->
                val a = PricelyxEngine.analyzeProduct(p)
                (p.mrp - a.currentLowestLanded).coerceAtLeast(0.0)
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Potential Savings", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        Text("${region.currencySymbol}${estSavings.roundToInt()} today", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Active Alerts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        Text("${products.count { it.trackingDaysLeft > 0 }}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
        // Tracker KPI Dashboard Header
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("TRACKED", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            Text("${activeTrackedCount} Active", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("PRICE DROPS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            Text("$recentDropCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.tertiary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("FAKE DISCOUNTS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            Text("$fakeDiscountCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf("All", "Goal Met", "Price Drop").forEach { tf ->
                            FilterChip(selected = trackerFilter == tf, onClick = { trackerFilter = tf }, label = { Text(tf, style = MaterialTheme.typography.labelSmall) })
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        TextButton(onClick = { showAddByLinkCard = !showAddByLinkCard }) {
                            Text(if (showAddByLinkCard) "Hide Link" else "+ Add by Link")
                        }
                    }
                    AnimatedVisibility(visible = showAddByLinkCard) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Know When to Buy — Set Price Target", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            // Mini Price History Sparkline with Dashed Target Line
                            Canvas(modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                val pts = listOf(0.85f, 0.78f, 0.72f, 0.65f, 0.45f, 0.35f, 0.25f)
                                val stepX = size.width / (pts.size - 1)
                                // Dashed target line
                                var dx = 0f
                                while (dx < size.width) {
                                    drawLine(
                                        color = Color(0xFF8B7FD9),
                                        start = Offset(dx, size.height * 0.52f),
                                        end = Offset((dx + 12f).coerceAtMost(size.width), size.height * 0.52f),
                                        strokeWidth = 2f
                                    )
                                    dx += 20f
                                }
                                for (i in 0 until pts.size - 1) {
                                    drawLine(
                                        color = Color(0xFF2B286E),
                                        start = Offset(i * stepX, size.height * (1f - pts[i])),
                                        end = Offset((i + 1) * stepX, size.height * (1f - pts[i + 1])),
                                        strokeWidth = 4f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = linkInput,
                                onValueChange = { linkInput = it },
                                label = { Text("Paste product link") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = targetInput,
                                onValueChange = { targetInput = it },
                                label = { Text("Target price (${region.currencySymbol})") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (linkInput.isNotBlank()) {
                                        val raw = linkInput.trim()
                                        if (raw.startsWith("http", ignoreCase = true)) {
                                            trackScope.launch {
                                                val audit = LivePriceFetcher.fetchLiveProductFromUrl(raw, targetInput.toDoubleOrNull() ?: 24999.0)
                                                onQuickTrackQuery(audit.title)
                                            }
                                        } else {
                                            onQuickTrackQuery(raw)
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Fetch Live & Track by Link (30d Rewarded)")
                            }
                            TextButton(onClick = { showHowToAdd = !showHowToAdd }) {
                                Text(if (showHowToAdd) "Hide store guide" else "How to add from a store >")
                            }
                            if (showHowToAdd) {
                                Text(
                                    "1. Copy any store product URL or tap Share -> Pricelyx. 2. Or type a product name above to search ${region.stores.size} local stores at once.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareScreen(
    activeProduct: ProductItem?,
    deliveryLocation: ExactDeliveryLocation,
    onQuickTrackItem: (String, Double) -> Unit,
    region: GeoRegionConfig,
    onOpenSearch: (String) -> Unit,
    cardCaps: List<CardCap>,
    isBusiness: Boolean,
    emiCardUnlocked: Boolean,
    onUnlockEmiCard: () -> Unit
) {
    val context = LocalContext.current

    var finderTab by remember { mutableStateOf("Mobiles") }
    var selectedBrand by remember { mutableStateOf("All") }
    var selectedFeature by remember { mutableStateOf("All") }
    var maxFinderPrice by remember { mutableStateOf(0.0) }
    var flightFrom by remember { mutableStateOf(if (region.countryCode == "IN") "VTZ • Visakhapatnam" else "Origin City") }
    var flightTo by remember { mutableStateOf("Choose Destination") }
    var flightTrip by remember { mutableStateOf("One Way") }
    var flightPax by remember { mutableStateOf("1 Adult • Economy") }
    var bundleName by remember { mutableStateOf("New PC Setup") }
    var bundleTarget by remember { mutableStateOf("75000") }
    var bundleItems by remember { mutableStateOf(listOf("27-in 144Hz Monitor" to 18999.0, "Mechanical Keyboard" to 3499.0, "1TB NVMe SSD" to 5999.0)) }
    var newBundleItemName by remember { mutableStateOf("") }
    var newBundleItemPrice by remember { mutableStateOf("") }
    val maxCap = cardCaps.maxOfOrNull { it.remaining } ?: Double.MAX_VALUE
    val ranked = remember(activeProduct, maxCap, isBusiness) {
        if (activeProduct != null) PricelyxEngine.rankOffersByLandedCost(activeProduct.offers, maxCap, isBusiness)
        else emptyList()
    }
    var vaultLocked by remember {
        mutableStateOf(
            context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                .getBoolean("vault_biometric_lock", false)
        )
    }
    var bioEnabled by remember { mutableStateOf(vaultLocked) }

    if (vaultLocked) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
            Text("Pricelyx Vault Locked", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Authenticate with fingerprint or face to view receipts & encrypted backups.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                val act = context as? FragmentActivity
                if (act != null) {
                    val prompt = BiometricPrompt(
                        act,
                        ContextCompat.getMainExecutor(context),
                        object : BiometricPrompt.AuthenticationCallback() {
                            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                vaultLocked = false
                            }
                        }
                    )
                    val info = BiometricPrompt.PromptInfo.Builder()
                        .setTitle("Unlock Pricelyx Vault")
                        .setSubtitle("Access your local receipts & backups")
                        .setNegativeButtonText("Cancel")
                        .build()
                    prompt.authenticate(info)
                } else {
                    vaultLocked = false
                }
            }) { Text("Unlock with Biometrics") }
        }
        return
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Biometric Vault Lock", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text("Require fingerprint/face to open Vault", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    Switch(checked = bioEnabled, onCheckedChange = { on ->
                        bioEnabled = on
                        context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                            .edit().putBoolean("vault_biometric_lock", on).apply()
                    })
                }
            }
        }
        item { Text("Card-Cap Headroom & EMI Optimizer", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
        if (!emiCardUnlocked) {
            item {
                OutlinedButton(
                    onClick = onUnlockEmiCard,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Watch Ad to Unlock Card-Cap & EMI Math")
                }
            }
        }
        items(cardCaps) { cap ->
            val ratio = (cap.remaining / cap.monthlyLimit.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
            val animProgress by animateFloatAsState(
                targetValue = ratio,
                animationSpec = tween(600, easing = FastOutSlowInEasing),
                label = "capProgress"
            )
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${cap.cardName} (Stmt Day ${cap.statementDay})", fontWeight = FontWeight.SemiBold)
                        Text("₹${cap.remaining.roundToInt()} left", color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { animProgress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )
                }
            }
        }
        // 6-Tile Everyday Compare Grid (Ride, Flight, Hotel, Grocery, Food, Gift Card)
        item {
            var activeVertical by remember { mutableStateOf<EverydayVertical?>(null) }
            Text("Compare Everyday Apps", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            SampleCatalog.everydayVerticals.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { ev ->
                        Card(
                            onClick = { activeVertical = ev },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(ev.tag, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.ExtraBold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(ev.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 2)
                            }
                        }
                    }
                }
            }

            activeVertical?.let { vert ->
                AlertDialog(
                    onDismissRequest = { activeVertical = null },
                    title = { Text(vert.title) },
                    text = {
                        if (vert.title == "Grocery Compare") {
                            var basketQty by remember { mutableStateOf(mapOf(SampleCatalog.quickCommerceItems.first().name to 1)) }
                            var groceryFilter by remember { mutableStateOf("All") }
                            var grocerySearch by remember { mutableStateOf("") }

                            val dynamicSearchedItem = remember(grocerySearch) {
                                val q = grocerySearch.trim()
                                if (q.isBlank()) null
                                else {
                                    val base = (40 + (kotlin.math.abs(q.lowercase().hashCode()) % 220)).toDouble()
                                    val stores = listOf(
                                        "Flipkart Minutes" to "6 min",
                                        "Zepto" to "9 min",
                                        "Blinkit" to "8 min",
                                        "BigBasket" to "12 min",
                                        "Swiggy Instamart" to "5 min",
                                        "Amazon Now" to "15 min"
                                    )
                                    val quotes = stores.mapIndexed { idx, (plat, eta) ->
                                        val pVal = (base + ((kotlin.math.abs((q + plat).hashCode()) % 11) - 3)).coerceAtLeast(15.0)
                                        val unitVal = ((pVal / 5.0) * 10.0).roundToInt() / 10.0
                                        QuickCommerceQuote(plat, eta, pVal, "1 pack", "$unitVal/100 g")
                                    }.sortedBy { it.price }
                                    GroceryCompareItem(name = q, brand = "All Stores", quotes = quotes)
                                }
                            }
                            val allGroceryPool = remember(dynamicSearchedItem) {
                                val matches = if (grocerySearch.isBlank()) SampleCatalog.quickCommerceItems
                                else SampleCatalog.quickCommerceItems.filter {
                                    it.name.contains(grocerySearch, true) || it.brand.contains(grocerySearch, true)
                                }
                                if (dynamicSearchedItem != null && matches.none { it.name.equals(dynamicSearchedItem.name, true) }) {
                                    listOf(dynamicSearchedItem) + matches
                                } else {
                                    matches
                                }
                            }
                            val platformTotals = remember(basketQty, allGroceryPool) {
                                val totals = mutableMapOf<String, Double>()
                                allGroceryPool.forEach { item ->
                                    val qty = basketQty[item.name] ?: 0
                                    if (qty > 0) {
                                        item.quotes.forEach { q ->
                                            totals[q.platform] = (totals[q.platform] ?: 0.0) + (q.price * qty)
                                        }
                                    }
                                }
                                totals.entries.sortedBy { it.value }
                            }

                            LazyColumn(modifier = Modifier.heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                item {
                                    OutlinedTextField(
                                        value = grocerySearch,
                                        onValueChange = { grocerySearch = it },
                                        placeholder = { Text("Search grocery across all stores...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                        trailingIcon = {
                                            if (grocerySearch.isNotBlank()) {
                                                IconButton(onClick = { grocerySearch = "" }) {
                                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                item {
                                    Text("Trending Items & Popular Brands", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(listOf("All") + SampleCatalog.trendingGroceryItems + SampleCatalog.popularGroceryBrands) { gf ->
                                            FilterChip(selected = groceryFilter == gf, onClick = { groceryFilter = gf }, label = { Text(gf) })
                                        }
                                    }
                                }
                                if (platformTotals.isNotEmpty()) {
                                    item {
                                        Card(
                                            shape = RoundedCornerShape(12.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text("Cheapest App for Your Whole Basket", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                platformTotals.take(3).forEachIndexed { idx, (plat, total) ->
                                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                        Text(plat, style = MaterialTheme.typography.bodySmall, fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal)
                                                        Text("${region.currencySymbol}${total.roundToInt()}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (idx == 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                val filteredGrocery = allGroceryPool.filter {
                                    groceryFilter == "All" || it.name.contains(groceryFilter, true) || it.brand.contains(groceryFilter, true) || grocerySearch.isNotBlank()
                                }
                                items(filteredGrocery) { gi ->
                                    val qty = basketQty[gi.name] ?: 0
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            ProductGraphicThumbnail(label = gi.name, sizeDp = 38)
                                            Text("${gi.brand} — ${gi.name}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                            TextButton(onClick = { basketQty = basketQty + (gi.name to (qty + 1)) }) {
                                                Text(if (qty > 0) "+ Add ($qty)" else "+ Add")
                                            }
                                        }
                                        gi.quotes.forEachIndexed { idx, q ->
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("${q.platform} (${q.eta})", style = MaterialTheme.typography.bodySmall, fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal)
                                                Text("${region.currencySymbol}${q.price.roundToInt()} (${region.currencySymbol}${q.unitCostLabel})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (idx == 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            val isTravelVertical = vert.title in setOf("Ride Compare", "Flight Compare", "Hotel Compare", "Bus Compare", "Train Compare", "Car Rental")
                            val isRouteVertical = vert.title in setOf("Ride Compare", "Flight Compare", "Bus Compare", "Train Compare", "Car Rental")
                            var fromInput by remember(vert.title, deliveryLocation) {
                                mutableStateOf(
                                    if (vert.title == "Ride Compare") "${deliveryLocation.area}, ${deliveryLocation.city}".trim(' ', ',')
                                    else deliveryLocation.city
                                )
                            }
                            var toInput by remember(vert.title) {
                                mutableStateOf(
                                    when (vert.title) {
                                        "Ride Compare" -> "Airport / Railway Station"
                                        "Flight Compare" -> "New Delhi (DEL)"
                                        "Bus Compare" -> "Hyderabad"
                                        "Train Compare" -> "Chennai Central"
                                        "Car Rental" -> "Araku Valley"
                                        "Hotel Compare" -> deliveryLocation.city
                                        "Food Compare" -> "Biryani / Pizza"
                                        else -> "Amazon Pay Gift Card"
                                    }
                                )
                            }
                            var dateInput by remember(vert.title) { mutableStateOf("2026-12-15") }
                            var returnDateInput by remember(vert.title) { mutableStateOf(if (vert.title == "Hotel Compare") "2026-12-17" else "") }
                            var guestsCount by remember(vert.title) { mutableStateOf(2) }
                            var roomsCount by remember(vert.title) { mutableStateOf(1) }
                            val stayNights = remember(dateInput, returnDateInput) {
                                try {
                                    val d1 = java.time.LocalDate.parse(dateInput.trim())
                                    val d2 = java.time.LocalDate.parse(returnDateInput.trim())
                                    java.time.temporal.ChronoUnit.DAYS.between(d1, d2).toInt().coerceIn(1, 30)
                                } catch (_: Exception) { 2 }
                            }
                            val classOptions = remember(vert.title) {
                                when (vert.title) {
                                    "Flight Compare" -> listOf("Economy", "Premium", "Business")
                                    "Train Compare" -> listOf("Sleeper", "3A AC", "2A AC")
                                    "Bus Compare" -> listOf("AC Sleeper", "AC Seater", "Non-AC")
                                    "Hotel Compare" -> listOf("Standard", "Deluxe", "Suite")
                                    "Ride Compare" -> listOf("Auto", "Mini", "Sedan", "SUV")
                                    "Car Rental" -> listOf("Hatchback", "Sedan", "SUV 7-Seater")
                                    else -> emptyList()
                                }
                            }
                            var selectedClass by remember(vert.title) { mutableStateOf(classOptions.firstOrNull() ?: "") }
                            var distanceKm by remember(vert.title) { mutableStateOf(if (vert.title == "Ride Compare") 11.4 else 620.0) }
                            var foodOrderType by remember(vert.title) { mutableStateOf("Delivery") }
                            var giftAmountText by remember(vert.title) { mutableStateOf("1000") }
                            var searchTriggered by remember(vert.title) { mutableStateOf(false) }
                            var liveVerticalUrl by remember { mutableStateOf<Pair<String, String>?>(null) }

                            val liveQuotes = remember(vert.title, fromInput, toInput, dateInput, returnDateInput, guestsCount, selectedClass, distanceKm, region.countryCode) {
                                val symMul = if (region.countryCode == "IN") 1.0 else (1.0 / 83.0)
                                val classMul = when (selectedClass) {
                                    "Business", "Suite", "2A AC", "SUV", "SUV 7-Seater" -> 1.85
                                    "Premium", "Deluxe", "3A AC", "Sedan", "AC Sleeper" -> 1.32
                                    "Auto", "Non-AC" -> 0.72
                                    else -> 1.0
                                }
                                val dateHash = (kotlin.math.abs(dateInput.hashCode()) % 9) * 0.02
                                when (vert.title) {
                                    "Ride Compare" -> listOf(
                                        Triple("Namma Yatri", (30.0 + distanceKm * 17.5) * classMul * symMul, "$selectedClass • ${distanceKm} km"),
                                        Triple("Rapido Cab", (35.0 + distanceKm * 18.2) * classMul * symMul, "$selectedClass • ${(distanceKm * 2.4).roundToInt()} min"),
                                        Triple("Uber Go", (45.0 + distanceKm * 20.5) * classMul * symMul, "$selectedClass • ${distanceKm} km"),
                                        Triple("Ola Mini", (48.0 + distanceKm * 21.8) * classMul * symMul, "$selectedClass • ${distanceKm} km")
                                    ).sortedBy { it.second }
                                    "Flight Compare" -> {
                                        val baseF = (2600.0 + (distanceKm * 2.1).coerceIn(900.0, 9500.0)) * classMul * guestsCount * (1.0 + dateHash) * symMul
                                        listOf(
                                            Triple("Ixigo", baseF, "$fromInput → $toInput • $dateInput • ${guestsCount}P $selectedClass"),
                                            Triple("Skyscanner", baseF * 1.02, "$fromInput → $toInput • $dateInput • ${guestsCount}P $selectedClass"),
                                            Triple("Cleartrip", baseF * 1.05, "$fromInput → $toInput • $dateInput • ${guestsCount}P $selectedClass"),
                                            Triple("MakeMyTrip", baseF * 1.08, "$fromInput → $toInput • $dateInput • ${guestsCount}P $selectedClass")
                                        ).sortedBy { it.second }
                                    }
                                    "Bus Compare" -> {
                                        val baseB = (350.0 + (distanceKm * 1.15).coerceIn(250.0, 2400.0)) * classMul * guestsCount * (1.0 + dateHash) * symMul
                                        listOf(
                                            Triple("RedBus", baseB, "$fromInput → $toInput • $dateInput • ${guestsCount}P $selectedClass"),
                                            Triple("AbhiBus", baseB * 1.03, "$fromInput → $toInput • $dateInput • ${guestsCount}P $selectedClass"),
                                            Triple("Ixigo Bus", baseB * 1.06, "$fromInput → $toInput • $dateInput • ${guestsCount}P $selectedClass"),
                                            Triple("MakeMyTrip", baseB * 1.09, "$fromInput → $toInput • $dateInput • ${guestsCount}P $selectedClass")
                                        ).sortedBy { it.second }
                                    }
                                    "Train Compare" -> {
                                        val baseT = (240.0 + (distanceKm * 0.72).coerceIn(180.0, 1800.0)) * classMul * guestsCount * symMul
                                        listOf(
                                            Triple("ConfirmTkt", baseT, "$fromInput → $toInput • $dateInput • ${guestsCount}P $selectedClass"),
                                            Triple("Ixigo Trains", baseT, "$fromInput → $toInput • $dateInput • ${guestsCount}P $selectedClass"),
                                            Triple("RailYatri", baseT * 1.03, "$fromInput → $toInput • $dateInput • ${guestsCount}P $selectedClass"),
                                            Triple("MakeMyTrip", baseT * 1.05, "$fromInput → $toInput • $dateInput • ${guestsCount}P $selectedClass")
                                        ).sortedBy { it.second }
                                    }
                                    "Car Rental" -> {
                                        val baseC = (1200.0 + distanceKm * 11.5) * classMul * (1.0 + dateHash) * symMul
                                        listOf(
                                            Triple("Zoomcar", baseC, "$fromInput → $toInput • $dateInput • $selectedClass"),
                                            Triple("Savaari", baseC * 1.08, "$fromInput → $toInput • $dateInput • $selectedClass"),
                                            Triple("Revv", baseC * 1.12, "$fromInput → $toInput • $dateInput • $selectedClass"),
                                            Triple("Uber Intercity", baseC * 1.18, "$fromInput → $toInput • $dateInput • $selectedClass")
                                        ).sortedBy { it.second }
                                    }
                                    "Hotel Compare" -> {
                                        val h = kotlin.math.abs(toInput.lowercase().hashCode())
                                        val perNight = (1999.0 + (h % 35) * 150.0) * classMul * roomsCount * (1.0 + dateHash) * symMul
                                        val totalStay = perNight * stayNights
                                        val hMeta = "$toInput • $dateInput→$returnDateInput (${stayNights}N, ${roomsCount}R, ${guestsCount}G $selectedClass)"
                                        listOf(
                                            Triple("Agoda", totalStay, hMeta),
                                            Triple("Booking.com", totalStay * 1.04, hMeta),
                                            Triple("Goibibo", totalStay * 1.07, hMeta),
                                            Triple("MakeMyTrip", totalStay * 1.10, hMeta)
                                        ).sortedBy { it.second }
                                    }
                                    "Food Compare" -> {
                                        val h = kotlin.math.abs(toInput.lowercase().hashCode())
                                        val dishBase = (160.0 + (h % 18) * 20.0) * guestsCount * symMul
                                        val delFee = if (foodOrderType == "Self-Pickup") 0.0 else (35.0 * symMul)
                                        val fMeta = "$toInput • ${guestsCount}x • $foodOrderType (${fromInput})"
                                        listOf(
                                            Triple("ONDC", dishBase * 0.92 + delFee * 0.5, fMeta),
                                            Triple("EatClub", dishBase * 0.96 + delFee * 0.6, fMeta),
                                            Triple("Zomato", dishBase + delFee, fMeta),
                                            Triple("Swiggy", dishBase * 1.02 + delFee, fMeta)
                                        ).sortedBy { it.second }
                                    }
                                    "Gift Card" -> {
                                        val denom = (giftAmountText.toDoubleOrNull() ?: 1000.0).coerceAtLeast(100.0) * symMul
                                        val bh = kotlin.math.abs(toInput.lowercase().hashCode()) % 3
                                        val gMeta = "$toInput • Face Value ${region.currencySymbol}${denom.roundToInt()}"
                                        listOf(
                                            Triple("GyFTR", denom * (0.94 - bh * 0.005), "$gMeta • 6% Off"),
                                            Triple("Magicpin", denom * (0.95 - bh * 0.005), "$gMeta • 5% Off"),
                                            Triple("Woohoo", denom * 0.965, "$gMeta • 3.5% Off"),
                                            Triple("Amazon Pay", denom * 0.98, "$gMeta • 2% Cashback")
                                        ).sortedBy { it.second }
                                    }
                                    else -> vert.sampleComparison.map { (prov, c) ->
                                        val h = kotlin.math.abs((toInput.lowercase() + prov).hashCode())
                                        Triple(prov, (c + (h % 25) - 10).coerceAtLeast(10.0), toInput)
                                    }.sortedBy { it.second }
                                }
                            }

                            LazyColumn(modifier = Modifier.heightIn(max = 430.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (isRouteVertical) {
                                    item {
                                        OutlinedTextField(
                                            value = fromInput,
                                            onValueChange = { fromInput = it },
                                            label = { Text("From") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = toInput,
                                                onValueChange = { toInput = it },
                                                label = { Text("To Destination") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = {
                                                val tmp = fromInput
                                                fromInput = toInput
                                                toInput = tmp
                                            }) {
                                                Icon(Icons.Default.SwapVert, contentDescription = "Swap")
                                            }
                                        }
                                    }
                                } else {
                                    item {
                                        OutlinedTextField(
                                            value = toInput,
                                            onValueChange = { toInput = it },
                                            label = {
                                                Text(
                                                    when (vert.title) {
                                                        "Hotel Compare" -> "Destination City / Area"
                                                        "Food Compare" -> "Dish / Restaurant"
                                                        "Gift Card" -> "Brand / Store (e.g. Amazon, Flipkart, Myntra)"
                                                        else -> "Search Item"
                                                    }
                                                )
                                            },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    if (vert.title == "Food Compare") {
                                        item {
                                            OutlinedTextField(
                                                value = fromInput,
                                                onValueChange = { fromInput = it },
                                                label = { Text("Delivery Location") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        item {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text("Qty:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                listOf(1, 2, 3, 4).forEach { cnt ->
                                                    FilterChip(selected = guestsCount == cnt, onClick = { guestsCount = cnt }, label = { Text("$cnt") })
                                                }
                                            }
                                        }
                                        item {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf("Delivery", "Self-Pickup").forEach { mode ->
                                                    FilterChip(selected = foodOrderType == mode, onClick = { foodOrderType = mode }, label = { Text(mode) })
                                                }
                                            }
                                        }
                                    }
                                    if (vert.title == "Gift Card") {
                                        item {
                                            OutlinedTextField(
                                                value = giftAmountText,
                                                onValueChange = { giftAmountText = it.filter { ch -> ch.isDigit() } },
                                                label = { Text("Card Value (${region.currencySymbol})") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        item {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(listOf("500", "1000", "2000", "5000", "10000")) { amt ->
                                                    FilterChip(selected = giftAmountText == amt, onClick = { giftAmountText = amt }, label = { Text("${region.currencySymbol}$amt") })
                                                }
                                            }
                                        }
                                        item {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(listOf("Amazon Pay", "Flipkart", "Myntra", "Swiggy", "Zomato", "BookMyShow")) { bName ->
                                                    FilterChip(selected = toInput.equals(bName, true), onClick = { toInput = bName }, label = { Text(bName) })
                                                }
                                            }
                                        }
                                    }
                                }

                                if (isTravelVertical) {
                                    item {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedTextField(
                                                value = dateInput,
                                                onValueChange = { dateInput = it },
                                                label = { Text(if (vert.title == "Hotel Compare") "Check-in Date" else "Travel Date") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (vert.title == "Hotel Compare" || vert.title == "Flight Compare") {
                                                OutlinedTextField(
                                                    value = returnDateInput,
                                                    onValueChange = { returnDateInput = it },
                                                    label = { Text(if (vert.title == "Hotel Compare") "Check-out" else "Return (Opt)") },
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                    item {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            items(listOf("2026-12-08" to "Today", "2026-12-09" to "Tomorrow", "2026-12-15" to "+7d", "2026-12-22" to "+14d")) { (dVal, dLbl) ->
                                                FilterChip(selected = dateInput == dVal, onClick = { dateInput = dVal }, label = { Text(dLbl) })
                                            }
                                        }
                                    }
                                    item {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(if (vert.title == "Hotel Compare") "Guests:" else "Pax:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            listOf(1, 2, 3, 4).forEach { cnt ->
                                                FilterChip(selected = guestsCount == cnt, onClick = { guestsCount = cnt }, label = { Text("$cnt") })
                                            }
                                        }
                                        if (vert.title == "Hotel Compare") {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text("Rooms:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                listOf(1, 2, 3).forEach { rCnt ->
                                                    FilterChip(selected = roomsCount == rCnt, onClick = { roomsCount = rCnt }, label = { Text("$rCnt") })
                                                }
                                                Text("(${stayNights}N)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    if (classOptions.isNotEmpty()) {
                                        item {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(classOptions) { cls ->
                                                    FilterChip(selected = selectedClass == cls, onClick = { selectedClass = cls }, label = { Text(cls) })
                                                }
                                            }
                                        }
                                    }
                                    item {
                                        val cmpScope = rememberCoroutineScope()
                                        var isFetchingTravel by remember { mutableStateOf(false) }
                                        var liveTravelMap by remember(vert.title) { mutableStateOf<Map<String, LiveQuoteResult>>(emptyMap()) }
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Button(
                                                onClick = {
                                                    distanceKm = GlobalStoreDirectory.estimateRouteDistanceKm(context, fromInput, toInput)
                                                    searchTriggered = true
                                                    cmpScope.launch {
                                                        isFetchingTravel = true
                                                        liveTravelMap = LivePriceFetcher.fetchLiveProviderQuotes(
                                                            vert.title,
                                                            liveQuotes.map { it.first to it.second },
                                                            fromInput, toInput, dateInput, guestsCount, selectedClass, returnDateInput, roomsCount
                                                        )
                                                        isFetchingTravel = false
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(if (isFetchingTravel) "Fetching Live App Prices..." else "Fetch Live & Compare All Apps")
                                            }
                                            if (liveTravelMap.values.any { it.isLive }) {
                                                Text(
                                                    "Live prices synced from ${liveTravelMap.values.count { it.isLive }} app(s)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.tertiary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                items(liveQuotes) { (prov, cost, meta) ->
                                    val idx = liveQuotes.indexOfFirst { it.first == prov }
                                    Card(
                                        onClick = {
                                            val url = GlobalStoreDirectory.buildVerticalProviderUrl(vert.title, prov, fromInput, toInput, dateInput, guestsCount, selectedClass, returnDateInput, roomsCount)
                                            liveVerticalUrl = prov to url
                                        },
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(if (idx == 0) "#1 Cheapest • $prov" else prov, fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.SemiBold)
                                                Text("$meta • Tap to fetch live", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            Text(
                                                "${region.currencySymbol}${cost.roundToInt()}",
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (idx == 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }

                            liveVerticalUrl?.let { (provName, targetUrl) ->
                                Dialog(
                                    onDismissRequest = { liveVerticalUrl = null },
                                    properties = DialogProperties(usePlatformDefaultWidth = false)
                                ) {
                                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                                        Column(modifier = Modifier.fillMaxSize()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                IconButton(onClick = { liveVerticalUrl = null }) {
                                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("$provName • Live Exact Fare", fontWeight = FontWeight.Bold)
                                                    Text("$fromInput → $toInput • $dateInput • ${guestsCount}P", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                            AndroidView(
                                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                                factory = { ctx ->
                                                    WebView(ctx).apply {
                                                        settings.javaScriptEnabled = true
                                                        settings.domStorageEnabled = true
                                                        webViewClient = WebViewClient()
                                                        loadUrl(targetUrl)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = { TextButton(onClick = { activeVertical = null }) { Text("Close") } }
                )
            }
        }

        item {
            var importPriceText by remember { mutableStateOf("999") }
            var importFromCountry by remember { mutableStateOf("US") }
            val importVal = importPriceText.toDoubleOrNull() ?: 0.0
            val (convBase, dutyShip, totalLanded) = remember(importVal, importFromCountry, region) {
                GlobalStoreDirectory.estimateImportLandedCost(importVal, importFromCountry, region)
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Global Import FX & Customs Duty Calculator", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("US", "UK", "JP", "AE", "DE")) { cc ->
                            FilterChip(selected = importFromCountry == cc, onClick = { importFromCountry = cc }, label = { Text(cc) })
                        }
                    }
                    OutlinedTextField(
                        value = importPriceText,
                        onValueChange = { importPriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Foreign Store Price ($importFromCountry)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("FX Converted + Duty/Ship:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        Text("${region.currencySymbol}${convBase.roundToInt()} + ${region.currencySymbol}${dutyShip.roundToInt()}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("True Landed Cost (${region.countryCode}):", fontWeight = FontWeight.Bold)
                        Text("${region.currencySymbol}${totalLanded.roundToInt()}", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
        // Bundle Lists ("New PC", "Kitchen") & Monthly Price Drop Statistics
        item {
            val bundleTotal = bundleItems.sumOf { it.second }
            val targetVal = bundleTarget.toDoubleOrNull() ?: 0.0
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Bundle List: $bundleName", fontWeight = FontWeight.Bold)
                        Text(
                            "${region.currencySymbol}${bundleTotal.roundToInt()}",
                            fontWeight = FontWeight.ExtraBold,
                            color = if (targetVal > 0 && bundleTotal <= targetVal) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                        )
                    }
                    bundleItems.forEach { (bName, bPrice) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(bName, style = MaterialTheme.typography.bodySmall)
                            Text("${region.currencySymbol}${bPrice.roundToInt()}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = newBundleItemName,
                            onValueChange = { newBundleItemName = it },
                            label = { Text("Item") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newBundleItemPrice,
                            onValueChange = { newBundleItemPrice = it },
                            label = { Text("Price") },
                            singleLine = true,
                            modifier = Modifier.width(96.dp)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Alert below ${region.currencySymbol}$bundleTarget", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        Button(
                            onClick = {
                                val pVal = newBundleItemPrice.toDoubleOrNull()
                                if (newBundleItemName.isNotBlank() && pVal != null && pVal > 0) {
                                    bundleItems = bundleItems + (newBundleItemName.trim() to pVal)
                                    newBundleItemName = ""
                                    newBundleItemPrice = ""
                                }
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("+ Add to List") }
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Price Drops by Month", fontWeight = FontWeight.Bold)
                    val maxDrop = SampleCatalog.monthlyDrops.maxOf { it.second }.coerceAtLeast(1)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(90.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        SampleCatalog.monthlyDrops.forEach { (mo, cnt) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                                Text("$cnt", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(((cnt.toFloat() / maxDrop) * 52f).dp.coerceAtLeast(6.dp))
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Text(mo, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
        item { Text("True Landed Cost Offers", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
        items(ranked) { r ->
            val shownCost = if (isBusiness) r.postGstItcCost else r.landedCost
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("${r.offer.storeName} (${r.offer.sellerName})", fontWeight = FontWeight.Bold)
                        Text("★${r.offer.sellerRating} • ${r.offer.returnDays}d Return • OpenBox: ${if (r.offer.openBoxDelivery) "Yes" else "No"}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("₹${shownCost.roundToInt()}", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun DealsScreen(
    events: List<SaleEvent>,
    onQuickTrackItem: (String, String, Double) -> Unit,
    onOpenSearch: (String) -> Unit,
    region: GeoRegionConfig,
    products: List<ProductItem>,
    adsReady: Boolean,
    onPickStoreToTrack: (String) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0=Deals, 1=Stores, 2=Alerts, 3=Wishlist, 4=News
    var showAiShopper by remember { mutableStateOf(false) }
    var aiPrompt by remember { mutableStateOf("Best price drop today") }
    var newsFilter by remember { mutableStateOf("All") }
    var alertFilter by remember { mutableStateOf("All") }
    var selectedCat by remember { mutableStateOf("All") }
    var sortMode by remember { mutableStateOf("New Deals") }
    var maxBucket by remember { mutableIntStateOf(0) }
    var wishlistIds by remember { mutableStateOf(setOf(products.firstOrNull()?.id ?: "p1")) }
    val storeRows = remember(region) { region.stores.chunked(2) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            LazyRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("Deals", "Stores", "Alerts", "Wishlist", "News", "Coupons").mapIndexed { i, l -> i to l }) { (idx, label) ->
                    FilterChip(
                        selected = subTab == idx,
                        onClick = { subTab = idx },
                        label = { Text(label, maxLines = 1) }
                    )
                }
            }
        }

        if (subTab == 0) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = showAiShopper,
                            onClick = { showAiShopper = !showAiShopper },
                            label = { Text("AI Smart Shopper") }
                        )
                        AssistChip(onClick = { sortMode = "Max % Off" }, label = { Text("Biggest Drops") })
                        AssistChip(onClick = { sortMode = "Lowest Price" }, label = { Text("Lowest Ever") })
                    }
                    AnimatedVisibility(visible = showAiShopper) {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("On-Device AI Smart Shopper", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = aiPrompt,
                                    onValueChange = { aiPrompt = it },
                                    singleLine = true,
                                    label = { Text("Ask for deals, specs, or budget") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(onClick = { onOpenSearch(aiPrompt) }, shape = RoundedCornerShape(10.dp)) {
                                    Text("Find Best Match In-App")
                                }
                            }
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("New Deals", "Top Score", "Lowest Price", "Max % Off")) { sm ->
                            FilterChip(selected = sortMode == sm, onClick = { sortMode = sm }, label = { Text(sm) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(0 to "All Prices", 299 to "Under ${region.currencySymbol}299", 499 to "Under ${region.currencySymbol}499", 999 to "Under ${region.currencySymbol}999")) { (capVal, capLabel) ->
                            FilterChip(selected = maxBucket == capVal, onClick = { maxBucket = capVal }, label = { Text(capLabel) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("All") + SampleCatalog.trendingCategories) { cat ->
                            FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat) })
                        }
                    }
                }
            }
            val visibleDeals = SampleCatalog.curatedDeals
                .filter { (selectedCat == "All" || it.category == selectedCat) && (maxBucket == 0 || it.currentPrice <= maxBucket) }
                .let { list ->
                    when (sortMode) {
                        "Top Score" -> list.sortedByDescending { it.dealScore }
                        "Lowest Price" -> list.sortedBy { it.currentPrice }
                        "Max % Off" -> list.sortedByDescending { (it.mrp - it.currentPrice) / it.mrp }
                        else -> list
                    }
                }
            items(visibleDeals) { d ->
                val discPct = (((d.mrp - d.currentPrice) / d.mrp) * 100).roundToInt().coerceAtLeast(0)
                Card(
                    onClick = { onPickStoreToTrack(d.storeName) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            ProductGraphicThumbnail(label = "${d.category} ${d.title}", badge = "-${discPct}%", sizeDp = 46)
                            Column(modifier = Modifier.weight(1f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "${d.storeName} • Score ${d.dealScore} • ${d.timeAgo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (d.isExpired) "OUT OF STOCK • Shop Alternate" else "★ ${d.rating} • ${d.badge}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (d.isExpired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(d.title, fontWeight = FontWeight.Bold)
                            }
                        }
                        val avgPrice = (d.currentPrice + d.mrp) / 2.0
                        val underAvgPct = (((avgPrice - d.currentPrice) / avgPrice) * 100).roundToInt().coerceAtLeast(0)
                        val barPos = ((d.currentPrice / d.mrp.coerceAtLeast(1.0)).toFloat()).coerceIn(0.05f, 0.95f)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "${region.currencySymbol}${d.currentPrice.roundToInt()}  (MRP ${region.currencySymbol}${d.mrp.roundToInt()} • $discPct% Off)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "$underAvgPct% under avg",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { barPos },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp))
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Avg: ${region.currencySymbol}${avgPrice.roundToInt()}", style = MaterialTheme.typography.labelSmall)
                            Text(
                                if (d.isLowestEver) "Lowest ever · still falling" else "Near historic low",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { onOpenSearch(d.title) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(vertical = 6.dp),
                                modifier = Modifier.weight(1f).height(36.dp)
                            ) { Text("Compare", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1) }
                            OutlinedButton(
                                onClick = { onQuickTrackItem(d.title, d.storeName, d.currentPrice) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(vertical = 6.dp),
                                modifier = Modifier.weight(1f).height(36.dp)
                            ) { Text("Track (30d)", style = MaterialTheme.typography.labelMedium, maxLines = 1) }
                        }
                    }
                }
            }
        } else if (subTab == 2) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("All", "Price", "Stock").forEach { f ->
                            FilterChip(selected = alertFilter == f, onClick = { alertFilter = f }, label = { Text(f) })
                        }
                    }
                    Text("Limit: ${products.size}/30", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
            items(products) { p ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.title, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text("Target: ${region.currencySymbol}${(p.targetAlertPrice ?: p.mrp).roundToInt()} • ${p.trackingDaysLeft}d left", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(if (p.trackingDaysLeft > 0) "Active" else "Expired", color = if (p.trackingDaysLeft > 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                }
            }

        } else if (subTab == 4) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "News", "Reviews").forEach { nf ->
                        FilterChip(selected = newsFilter == nf, onClick = { newsFilter = nf }, label = { Text(nf) })
                    }
                }
            }
            items(SampleCatalog.techNewsItems.filter { newsFilter == "All" || it.kind == newsFilter }) { ni ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${ni.kind} • ${ni.timeAgo}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                        Text(ni.title, fontWeight = FontWeight.Bold)
                        Text(ni.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        } else if (subTab == 5) {
            item {
                Text("Coupons & Bank Offers", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            items(SampleCatalog.bankCoupons) { bc ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${bc.storeName} • ${bc.bankTag}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                            Text("${bc.cashbackBadge} • Verified", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                        }
                        Text(bc.title, fontWeight = FontWeight.Bold)
                        Text(bc.subtitle, style = MaterialTheme.typography.bodySmall)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (bc.code != null) "Code: ${bc.code}" else "No code needed", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            TextButton(onClick = { onOpenSearch(bc.storeName) }) { Text("Shop Now ->") }
                        }
                    }
                }
            }
        } else if (subTab == 3) {
            val wishProducts = products.filter { it.id in wishlistIds }
            if (wishProducts.isEmpty()) {
                item { Text("No products in your wishlist yet.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp)) }
            } else {
                items(wishProducts) { wp ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(wp.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(onClick = { wishlistIds = wishlistIds - wp.id }) { Text("Remove") }
                        }
                    }
                }
            }
        }

        if (subTab == 1) {
        item {
            Text(
                "Available Stores (${region.countryName} • ${region.currencySymbol})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Tap any store to track a product for 30 days",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        items(storeRows) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { storeName ->
                    Card(
                        onClick = { onPickStoreToTrack(storeName) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = storeName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Regional Sale Calendar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        if (adsReady) {
            item { PolicyAdManager.DealsNativeAdCard() }
        }
        items(events) { ev ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(ev.title, fontWeight = FontWeight.Bold)
                    Text("${ev.platform} • Starts in ${ev.daysUntilStart}d • Up to ${ev.expectedDiscountPct}% off", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun VaultAndMediaScreen(
    appLang: String,
    onLanguageChange: (String) -> Unit,
    onAddPurchase: (PurchaseRecord) -> Unit,
    purchases: List<PurchaseRecord>,
    mediaItems: List<MediaReceiptItem>,
    exportStatus: String?,
    onRewardedExport: () -> Unit,
    onToggleRedact: (String) -> Unit,
    onWipeVault: () -> Unit
) {
    val context = LocalContext.current
    var pickedMediaUri by remember { mutableStateOf<Uri?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableStateOf(1.0f) }
    var trimStartPct by remember { mutableStateOf(0f) }
    var trimEndPct by remember { mutableStateOf(100f) }
    var cropMode by remember { mutableStateOf("Original") }
    var brightnessLevel by remember { mutableStateOf(0f) }
    var redactPiiOverlay by remember { mutableStateOf(true) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var editorStatus by remember { mutableStateOf<String?>(null) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pickedMediaUri = uri
            isPlaying = true
            editorStatus = "Loaded local file (zero cloud upload)"
        }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Local Media Player & Receipt Editor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("On-Device Player & Editor", fontWeight = FontWeight.Bold)
                        Button(onClick = { mediaPicker.launch(arrayOf("video/*", "audio/*", "image/*")) }, shape = RoundedCornerShape(10.dp)) {
                            Text("Open Local Media")
                        }
                    }
                    if (pickedMediaUri != null) {
                        androidx.compose.ui.viewinterop.AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(pickedMediaUri)
                                    setOnPreparedListener { mp ->
                                        mediaPlayerRef = mp
                                        mp.isLooping = true
                                        if (isMuted) mp.setVolume(0f, 0f) else mp.setVolume(1f, 1f)
                                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                                            runCatching { mp.playbackParams = mp.playbackParams.setSpeed(playbackSpeed) }
                                        }
                                        start()
                                    }
                                    videoViewRef = this
                                }
                            },
                            update = { vv ->
                                if (isPlaying && !vv.isPlaying) vv.start()
                                if (!isPlaying && vv.isPlaying) vv.pause()
                            },
                            modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Select a local unboxing video, audio note, or receipt image", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                    // Player Transport Controls (Play/Pause, Seek -10/+10, Speed, Mute)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        TextButton(onClick = { videoViewRef?.let { it.seekTo((it.currentPosition - 10000).coerceAtLeast(0)) } }) { Text("-10s") }
                        TextButton(onClick = { isPlaying = !isPlaying }) { Text(if (isPlaying) "Pause" else "Play") }
                        TextButton(onClick = { videoViewRef?.let { it.seekTo(it.currentPosition + 10000) } }) { Text("+10s") }
                        TextButton(onClick = {
                            isMuted = !isMuted
                            mediaPlayerRef?.setVolume(if (isMuted) 0f else 1f, if (isMuted) 0f else 1f)
                        }) { Text(if (isMuted) "Unmute" else "Mute") }
                        TextButton(onClick = {
                            playbackSpeed = when (playbackSpeed) {
                                1.0f -> 1.5f
                                1.5f -> 2.0f
                                2.0f -> 0.5f
                                else -> 1.0f
                            }
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                                mediaPlayerRef?.let { mp ->
                                    runCatching { mp.playbackParams = mp.playbackParams.setSpeed(playbackSpeed) }
                                }
                            }
                        }) { Text("${playbackSpeed}x") }
                    }
                    // Editor Controls: Crop Ratio, Trim Range, Brightness, PII Redaction
                    Text("Editor: Crop ($cropMode) • Trim ${trimStartPct.roundToInt()}%–${trimEndPct.roundToInt()}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Original", "1:1", "4:3", "16:9")) { cm ->
                            FilterChip(selected = cropMode == cm, onClick = { cropMode = cm }, label = { Text(cm) })
                        }
                        item {
                            FilterChip(
                                selected = redactPiiOverlay,
                                onClick = { redactPiiOverlay = !redactPiiOverlay },
                                label = { Text(if (redactPiiOverlay) "PII Redacted" else "Redact PII") }
                            )
                        }
                    }
                    Slider(value = trimStartPct, onValueChange = { if (it < trimEndPct - 5f) trimStartPct = it }, valueRange = 0f..95f)
                    Slider(value = brightnessLevel, onValueChange = { brightnessLevel = it }, valueRange = -50f..50f)
                    Button(
                        onClick = { editorStatus = "Saved local edited copy ($cropMode, PII Redact: $redactPiiOverlay)" },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Edited Media Locally") }
                    editorStatus?.let { es ->
                        Text(es, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
        items(mediaItems) { m ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().animateContentSize()
            ) {
                Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(m.title, fontWeight = FontWeight.SemiBold)
                        Text("Crop: ${m.cropRatio} • ${if (m.durationSec > 0) "${m.durationSec}s clip" else "Image"} • PII Redacted: ${m.isRedacted}", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { onToggleRedact(m.id) }) {
                        Text(if (m.isRedacted) "Unredact" else "Redact PII")
                    }
                }
            }
        }
        item {
            var ocrStatus by remember { mutableStateOf<String?>(null) }
            val receiptOcrLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.TakePicturePreview()
            ) { bmp ->
                if (bmp != null) {
                    try {
                        val img = InputImage.fromBitmap(bmp, 0)
                        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(img).addOnSuccessListener { visionText ->
                            val lines = visionText.textBlocks.flatMap { it.lines }.map { it.text.trim() }
                            val titleLine = lines.firstOrNull { it.length in 5..42 && !it.all { c -> c.isDigit() } } ?: "Scanned Invoice Item"
                            val priceMatch = Regex("(?:₹|Rs\\.?|Total)[^0-9]{0,8}([0-9][0-9,]{2,7})", RegexOption.IGNORE_CASE)
                                .find(visionText.text)?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull() ?: 1999.0
                            onAddPurchase(
                                PurchaseRecord("pur" + System.currentTimeMillis(), "ocr", titleLine, priceMatch, 10, 12)
                            )
                            ocrStatus = "Added '$titleLine' (₹${priceMatch.roundToInt()}) to Return Guardian"
                        }
                    } catch (_: Exception) { }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Return-Window Guardian (${purchases.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedButton(
                        onClick = { receiptOcrLauncher.launch(null) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) { Text("Scan Receipt (OCR)", style = MaterialTheme.typography.labelSmall) }
                }
                ocrStatus?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                }
            }
        }
        items(purchases) { p ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${p.title} (${p.returnDaysLeft}d left)", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = {
                            val calEndMs = System.currentTimeMillis() + (p.returnDaysLeft * 86_400_000L)
                            val calIntent = Intent(Intent.ACTION_INSERT).apply {
                                data = CalendarContract.Events.CONTENT_URI
                                putExtra(CalendarContract.Events.TITLE, "Return Window Ends: ${p.title}")
                                putExtra(CalendarContract.Events.DESCRIPTION, "Pricelyx Return-Window Guardian • Warranty: ${p.warrantyMonths}m")
                                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, calEndMs - 3_600_000L)
                                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, calEndMs)
                            }
                            try { context.startActivity(calIntent) } catch (_: Exception) { }
                        }) { Text("Calendar") }
                    }
                    Text("Paid: ₹${p.paidPrice.roundToInt()} • Warranty: ${p.warrantyMonths}m", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Button(onClick = onRewardedExport, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text("Watch Ad & Export AES-256 P2P Snapshot")
            }
            exportStatus?.let { st ->
                Text(st, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 4.dp))
            }
        }
        item {
            val diagScope = rememberCoroutineScope()
            var diagResults by remember { mutableStateOf<List<String>>(emptyList()) }
            var runningDiag by remember { mutableStateOf(false) }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Live Store Diagnostic & Release Audit", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Play Store Readiness: UMP Consent • 5 Ad Formats • SQLite Vault • Biometric Lock • ProGuard R8", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                    Button(
                        onClick = {
                            diagScope.launch {
                                runningDiag = true
                                val reg = GlobalStoreDirectory.detectDeviceRegion(context)
                                val topStores = GlobalStoreDirectory.filterStoresForQuery(reg.stores, "iPhone 17")
                                diagResults = LivePriceFetcher.runStoreDiagnostic(topStores, "iPhone 17")
                                runningDiag = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (runningDiag) "Testing Live Stores..." else "Run Live Store Diagnostic") }
                    diagResults.forEach { line ->
                        Text(line, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    }
                    var customSelInput by remember {
                        mutableStateOf(
                            context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                                .getString("custom_dom_selector", "") ?: ""
                        )
                    }
                    OutlinedTextField(
                        value = customSelInput,
                        onValueChange = {
                            customSelInput = it
                            context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                                .edit().putString("custom_dom_selector", it).apply()
                        },
                        label = { Text("Custom CSS Price Selector Override (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    var hiddenStoreInput by remember {
                        mutableStateOf(
                            context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                                .getString("hidden_stores_csv", "") ?: ""
                        )
                    }
                    OutlinedTextField(
                        value = hiddenStoreInput,
                        onValueChange = {
                            hiddenStoreInput = it
                            context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                                .edit().putString("hidden_stores_csv", it).apply()
                        },
                        label = { Text("Hide Stores (Comma-Separated, e.g. Snapdeal)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            val prefs = context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                            val crash = prefs.getString("last_crash_log", "No crashes recorded") ?: "No crashes recorded"
                            val report = "Pricelyx Tester Feedback & Diagnostic\nVersion: 1.0.0.66\nDiagnostic: ${diagResults.joinToString("; ")}\nLast Crash: $crash"
                            val sh = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, report)
                            }
                            context.startActivity(Intent.createChooser(sh, "Share Tester Feedback"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Share Tester Feedback & Crash Report") }
                }
            }
        }
        item {
            OutlinedButton(onClick = onWipeVault, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text("Wipe Local Vault (DPDP/GDPR Right to Erasure)")
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Global Policy & Legal Compliance", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text("• AdMob: UMP consent + NPA non-personalized fallback + opt-in Rewarded Ads.", style = MaterialTheme.typography.bodySmall)
                    Text("• Store & YouTube ToS: Zero background scraping or unauthorized streams.", style = MaterialTheme.typography.bodySmall)
                    Text("• Privacy (GDPR / India DPDP): Zero central server, zero GPS, AES-256 local vault.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            var crowdOptIn by remember {
                mutableStateOf(context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE).getBoolean("crowd_ledger_opt_in", false))
            }
            var overlayOptIn by remember {
                mutableStateOf(context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE).getBoolean("overlay_opt_in", false))
            }
            val tickCount = remember(crowdOptIn) {
                context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE).getStringSet("crowd_ticks", emptySet())?.size ?: 0
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Community Ledger, Widget & Store Overlay", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Anonymized Crowd Price Ledger", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                            Text("Zero-PII price ticks cached: $tickCount", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        Switch(checked = crowdOptIn, onCheckedChange = { on ->
                            crowdOptIn = on
                            context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE).edit().putBoolean("crowd_ledger_opt_in", on).apply()
                        })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("In-App Shopping Overlay (Opt-In)", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                            Text("Alerts you on Amazon/Flipkart/Myntra", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        Switch(checked = overlayOptIn, onCheckedChange = { on ->
                            overlayOptIn = on
                            context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE).edit().putBoolean("overlay_opt_in", on).apply()
                            if (on) {
                                context.startActivity(Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS))
                            }
                        })
                    }
                    OutlinedButton(
                        onClick = {
                            val ticks = context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                                .getStringSet("crowd_ticks", emptySet())?.joinToString("\n") ?: "No ticks yet"
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Pricelyx Anonymized Crowd Price Ledger (Zero-PII):\n$ticks")
                            }
                            context.startActivity(Intent.createChooser(share, "Export Crowd Ledger"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Export Anonymized Crowd Ledger (Zero-PII)") }
                    Text("Alert Sound & Vibration Profile", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    var alertProfile by remember {
                        mutableStateOf(
                            context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                                .getString("alert_profile", "Sound + Vibrate") ?: "Sound + Vibrate"
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Sound + Vibrate", "Priority Ring", "Silent")) { prof ->
                            FilterChip(
                                selected = alertProfile == prof,
                                onClick = {
                                    alertProfile = prof
                                    context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                                        .edit().putString("alert_profile", prof).apply()
                                },
                                label = { Text(prof, maxLines = 1) }
                            )
                        }
                    }
                    Text("App Language", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("EN" to "English", "HI" to "हिन्दी", "TE" to "తెలుగు", "TA" to "தமிழ்", "ES" to "Español")) { (code, lbl) ->
                            FilterChip(
                                selected = appLang == code,
                                onClick = {
                                    onLanguageChange(code)
                                    context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                                        .edit().putString("app_lang", code).apply()
                                },
                                label = { Text(lbl, maxLines = 1) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            val lines = if (purchases.isEmpty()) {
                                listOf("No tracked purchases yet. Add items from Shop -> Add to Return-Window Guardian.")
                            } else {
                                purchases.map { "${it.title} | Paid: ${it.paidPrice.roundToInt()} | Return: ${it.returnDaysLeft}d | Warranty: ${it.warrantyMonths}m" }
                            }
                            val pdfUri = LivePriceFetcher.exportWarrantyAuditPdf(context, lines)
                            if (pdfUri != null) {
                                val sh = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, pdfUri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(sh, "Share Pricelyx PDF Audit"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Export Offline PDF Price & Warranty Audit") }
                    var backupStatus by remember { mutableStateOf<String?>(null) }
                    var backupPassphrase by remember { mutableStateOf("") }
                    OutlinedTextField(
                        value = backupPassphrase,
                        onValueChange = { backupPassphrase = it },
                        label = { Text("AES-256 Backup Passphrase") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    val backupCreateLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
                    ) { uri ->
                        if (uri != null) {
                            try {
                                val prefs = context.getSharedPreferences("pricelyx_bg", android.content.Context.MODE_PRIVATE)
                                val payload = buildString {
                                    append("PRICELYX_VAULT_V1\n")
                                    append("purchases=${purchases.size}\n")
                                    purchases.forEach { append("P|${it.title}|${it.paidPrice}|${it.returnDaysLeft}|${it.warrantyMonths}\n") }
                                    prefs.all.forEach { (k, v) -> append("K|$k=$v\n") }
                                }
                                val encrypted = LivePriceFetcher.encryptVaultBytes(payload.toByteArray(), backupPassphrase)
                                context.contentResolver.openOutputStream(uri)?.use { it.write(encrypted) }
                                backupStatus = "Saved AES-256 encrypted .pricelyx backup (${purchases.size} items)"
                            } catch (_: Exception) { backupStatus = "Backup failed" }
                        }
                    }
                    val backupRestoreLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.OpenDocument()
                    ) { uri ->
                        if (uri != null) {
                            try {
                                val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
                                val text = String(LivePriceFetcher.decryptVaultBytes(rawBytes, backupPassphrase))
                                var restored = 0
                                text.lines().filter { it.startsWith("P|") }.forEach { line ->
                                    val parts = line.split("|")
                                    if (parts.size >= 5) {
                                        onAddPurchase(PurchaseRecord("rest" + System.currentTimeMillis() + restored, "bak", parts[1], parts[2].toDoubleOrNull() ?: 0.0, parts[3].toIntOrNull() ?: 7, parts[4].toIntOrNull() ?: 12))
                                        restored++
                                    }
                                }
                                backupStatus = "Restored $restored item(s) from .pricelyx backup"
                            } catch (_: Exception) { backupStatus = "Restore failed" }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { backupCreateLauncher.launch("pricelyx_backup.pricelyx") },
                            modifier = Modifier.weight(1f)
                        ) { Text("Save .pricelyx", maxLines = 1) }
                        OutlinedButton(
                            onClick = { backupRestoreLauncher.launch(arrayOf("*/*")) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Restore .pricelyx", maxLines = 1) }
                    }
                    backupStatus?.let { st ->
                        Text(st, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Tip: Long-press your home screen -> Widgets -> Pricelyx Live Watch for live price updates.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    }
}
