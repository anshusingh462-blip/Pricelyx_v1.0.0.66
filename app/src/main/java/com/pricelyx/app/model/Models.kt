package com.pricelyx.app.model

enum class TimeWindow(val label: String, val days: Int) {
    D15("15D", 15), D45("45D", 45), D90("90D", 90), M6("6M", 180), Y1("1Y", 365), ALL("All", Int.MAX_VALUE)
}

enum class ItemCondition(val label: String, val riskPenaltyFactor: Double) {
    NEW("New", 0.0), REFURBISHED("Refurbished", 0.03), USED("Used", 0.06)
}

enum class BuyVerdict(val label: String) {
    BUY_NOW("Strong Buy"), FAIR_PRICE("Fair Price"), WAIT_SHORT("Wait 7-15 Days"), HOLD_FOR_SALE("Hold for Sale")
}

enum class AlertChannel(val label: String) {
    PUSH("Local Notification"), EMAIL("Digest"), TELEGRAM("Manual Share")
}

enum class AppProfile(val label: String) {
    PERSONAL("Personal"), FAMILY("Family"), BUSINESS("Business (GST ITC)")
}

data class PricePoint(
    val dayOffset: Int,
    val price: Double,
    val mrpAtTime: Double = price * 1.15,
    val sellerCount: Int = 1,
    val salesRank: Int = 50
)

data class StoreOffer(
    val storeName: String,
    val sellerName: String,
    val basePrice: Double,
    val shippingFee: Double,
    val couponDiscount: Double,
    val bankCashback: Double,
    val sellerRating: Double,
    val condition: ItemCondition = ItemCondition.NEW,
    val returnDays: Int = 7,
    val openBoxDelivery: Boolean = true,
    val inStock: Boolean = true,
    val isBuyBoxWinner: Boolean = false
)

data class GadgetSpecs(
    val processorTier: Double,
    val ramGb: Int,
    val storageGb: Int,
    val batteryMah: Int,
    val displayHz: Int,
    val cameraScore: Double,
    val annualKwh: Double = 0.0
)

data class ProductItem(
    val id: String,
    val title: String,
    val category: String,
    val barcode: String,
    val mrp: Double,
    val packUnits: Double = 1.0,
    val unitLabel: String = "unit",
    val history: List<PricePoint>,
    val offers: List<StoreOffer>,
    val specs: GadgetSpecs? = null,
    val attributes: Set<String> = emptySet(),
    val targetAlertPrice: Double? = null,
    val minDealScore: Int = 70,
    val minSellerRating: Double = 4.2,
    val alertChannel: AlertChannel = AlertChannel.PUSH,
    val trackingDaysLeft: Int = 30,
    val voiceMemoNote: String = ""
)

data class DealIntelligence(
    val currentLowestLanded: Double,
    val historicalMin: Double,
    val historicalMax: Double,
    val weightedAnchor: Double,
    val genuineDealScore: Int,
    val inflationDetected: Boolean,
    val silentMrpHikeDetected: Boolean,
    val priceVelocityPerDay: Double,
    val dropProb7d: Int,
    val dropProb15d: Int,
    val dropProb30d: Int,
    val verdict: BuyVerdict,
    val specEfficiencyScore: Double?,
    val unitCost: Double
)

data class RankedOffer(
    val offer: StoreOffer,
    val landedCost: Double,
    val postGstItcCost: Double,
    val riskAdjustedCost: Double
)

data class PurchaseRecord(
    val id: String,
    val productId: String,
    val title: String,
    val paidPrice: Double,
    val returnDaysLeft: Int,
    val warrantyMonths: Int,
    val serialOrNote: String = ""
)

data class CardCap(
    val cardName: String,
    val monthlyLimit: Double,
    val usedThisMonth: Double,
    val statementDay: Int
) {
    val remaining: Double get() = (monthlyLimit - usedThisMonth).coerceAtLeast(0.0)
}

data class SaleEvent(
    val title: String,
    val platform: String,
    val daysUntilStart: Int,
    val durationDays: Int,
    val expectedDiscountPct: Int
)

data class SpendRecord(
    val profile: AppProfile,
    val platform: String,
    val totalSpent: Double,
    val totalSaved: Double,
    val ordersCount: Int
)


data class EverydayVertical(
    val title: String,
    val tag: String,
    val sampleComparison: List<Pair<String, Double>>
)


data class QuickCommerceQuote(
    val platform: String,
    val eta: String,
    val price: Double,
    val packSizeLabel: String,
    val unitCostLabel: String
)

data class GroceryCompareItem(
    val name: String,
    val brand: String,
    val quotes: List<QuickCommerceQuote>
)

data class CuratedDealItem(
    val id: String,
    val title: String,
    val category: String,
    val storeName: String,
    val currentPrice: Double,
    val mrp: Double,
    val dealScore: Int,
    val rating: Double,
    val badge: String,
    val timeAgo: String = "2h ago",
    val isLowestEver: Boolean = true,
    val isExpired: Boolean = false
)

data class MediaReceiptItem(
    val id: String,
    val title: String,
    val durationSec: Int,
    val isRedacted: Boolean,
    val cropRatio: String
)
