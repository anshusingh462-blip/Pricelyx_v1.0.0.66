package com.pricelyx.app.engine

import com.pricelyx.app.model.*
import kotlin.math.*

object PricelyxEngine {

    fun analyzeProduct(
        product: ProductItem,
        upcomingSaleDays: Int = 14,
        patienceMinSavings: Double = 300.0,
        activeCardCapRemaining: Double = Double.MAX_VALUE,
        isBusinessProfile: Boolean = false
    ): DealIntelligence {
        val sortedHistory = product.history.sortedBy { it.dayOffset }
        val ranked = rankOffersByLandedCost(product.offers, activeCardCapRemaining, isBusinessProfile)
        val currentLanded = ranked.firstOrNull()?.let {
            if (isBusinessProfile) it.postGstItcCost else it.landedCost
        } ?: sortedHistory.lastOrNull()?.price ?: product.mrp

        if (sortedHistory.isEmpty()) {
            return DealIntelligence(
                currentLowestLanded = currentLanded,
                historicalMin = currentLanded,
                historicalMax = currentLanded,
                weightedAnchor = currentLanded,
                genuineDealScore = 50,
                inflationDetected = false,
                silentMrpHikeDetected = false,
                priceVelocityPerDay = 0.0,
                dropProb7d = 20,
                dropProb15d = 35,
                dropProb30d = 50,
                verdict = BuyVerdict.FAIR_PRICE,
                specEfficiencyScore = product.specs?.let { computeSpecEfficiency(it, currentLanded) },
                unitCost = currentLanded / max(0.01, product.packUnits)
            )
        }

        val maxDay = sortedHistory.last().dayOffset
        var weightedSum = 0.0
        var weightTotal = 0.0
        val decayLambda = 0.035

        for (pt in sortedHistory) {
            val age = max(0, maxDay - pt.dayOffset)
            val w = exp(-decayLambda * age)
            weightedSum += pt.price * w
            weightTotal += w
        }

        val anchor = if (weightTotal > 0.0) weightedSum / weightTotal else currentLanded
        val minPrice = sortedHistory.minOf { it.price }
        val maxPrice = sortedHistory.maxOf { it.price }

        val earliestMrp = sortedHistory.first().mrpAtTime
        val silentMrpHike = product.mrp > earliestMrp * 1.05

        val priorBaseline = sortedHistory
            .filter { it.dayOffset in (maxDay - 37)..(maxDay - 8) }
            .map { it.price }.sorted()
        val priorMedian = if (priorBaseline.isNotEmpty()) priorBaseline[priorBaseline.size / 2] else anchor
        val recentPeak = sortedHistory.filter { it.dayOffset >= maxDay - 7 }.maxOfOrNull { it.price } ?: currentLanded
        val inflationFlag = recentPeak > priorMedian * 1.12 && currentLanded >= priorMedian * 0.96

        val velocity = if (sortedHistory.size >= 2) {
            val prev = sortedHistory[sortedHistory.lastIndex - 1]
            val curr = sortedHistory.last()
            (curr.price - prev.price) / max(1, curr.dayOffset - prev.dayOffset)
        } else 0.0

        val spread = max(1.0, anchor - minPrice)
        val closenessToMin = 1.0 - ((currentLanded - minPrice) / (spread * 1.4))
        var rawScore = closenessToMin * 85.0 + if (currentLanded <= minPrice * 1.02) 15.0 else 0.0
        if (inflationFlag) rawScore -= 18.0
        if (silentMrpHike) rawScore -= 10.0
        val dealScore = rawScore.toInt().coerceIn(0, 100)

        val (p7, p15, p30) = predictDropProbabilities(sortedHistory, currentLanded, anchor, upcomingSaleDays)

        val expectedDropSavings = max(0.0, currentLanded - minPrice)
        val verdict = when {
            dealScore >= 80 && p15 < 45 -> BuyVerdict.BUY_NOW
            expectedDropSavings < patienceMinSavings && dealScore >= 60 -> BuyVerdict.BUY_NOW
            upcomingSaleDays <= 10 && p15 >= 55 -> BuyVerdict.HOLD_FOR_SALE
            p15 >= 50 || dealScore < 55 -> BuyVerdict.WAIT_SHORT
            else -> BuyVerdict.FAIR_PRICE
        }

        val specScore = product.specs?.let { computeSpecEfficiency(it, currentLanded) }

        return DealIntelligence(
            currentLowestLanded = currentLanded,
            historicalMin = minPrice,
            historicalMax = maxPrice,
            weightedAnchor = anchor,
            genuineDealScore = dealScore,
            inflationDetected = inflationFlag,
            silentMrpHikeDetected = silentMrpHike,
            priceVelocityPerDay = velocity,
            dropProb7d = p7,
            dropProb15d = p15,
            dropProb30d = p30,
            verdict = verdict,
            specEfficiencyScore = specScore,
            unitCost = currentLanded / max(0.01, product.packUnits)
        )
    }

    private fun predictDropProbabilities(
        history: List<PricePoint>,
        currentPrice: Double,
        anchor: Double,
        upcomingSaleDays: Int
    ): Triple<Int, Int, Int> {
        if (history.size < 4) return Triple(15, 30, 45)
        val troughDays = mutableListOf<Int>()
        for (i in 1 until history.lastIndex) {
            if (history[i].price <= history[i - 1].price && history[i].price < history[i + 1].price) {
                troughDays.add(history[i].dayOffset)
            }
        }
        val intervals = troughDays.zipWithNext { a, b -> max(1, b - a) }
        val meanCycle = if (intervals.isNotEmpty()) intervals.average() else 28.0
        val lastTrough = troughDays.lastOrNull() ?: history.first().dayOffset
        val elapsed = max(1, history.last().dayOffset - lastTrough)
        val premiumFactor = (currentPrice / max(1.0, anchor)).coerceIn(0.75, 1.35)
        val saleBoost = if (upcomingSaleDays <= 15) 0.22 else 0.0

        fun hazard(h: Int): Int {
            val ratio = (elapsed + h) / max(7.0, meanCycle)
            val base = 1.0 - exp(-0.45 * ratio.pow(1.35))
            return ((base * premiumFactor + saleBoost).coerceIn(0.05, 0.95) * 100).toInt()
        }
        val p7 = hazard(7)
        val p15 = max(p7 + 5, hazard(15)).coerceAtMost(96)
        val p30 = max(p15 + 5, hazard(30)).coerceAtMost(98)
        return Triple(p7, p15, p30)
    }

    fun rankOffersByLandedCost(
        offers: List<StoreOffer>,
        cardCapRemaining: Double = Double.MAX_VALUE,
        isBusinessProfile: Boolean = false
    ): List<RankedOffer> {
        return offers.filter { it.inStock }.map { offer ->
            val effectiveCashback = min(offer.bankCashback, cardCapRemaining)
            val landed = max(0.0, offer.basePrice + offer.shippingFee - offer.couponDiscount - effectiveCashback)
            val postItc = if (isBusinessProfile) landed / 1.18 else landed
            val ratingPenalty = ((5.0 - offer.sellerRating.coerceIn(1.0, 5.0)) * 0.015) * landed
            val conditionPenalty = offer.condition.riskPenaltyFactor * landed
            val openBoxBonus = if (offer.openBoxDelivery) -150.0 else 0.0
            RankedOffer(
                offer = offer,
                landedCost = landed,
                postGstItcCost = postItc,
                riskAdjustedCost = landed + ratingPenalty + conditionPenalty + openBoxBonus
            )
        }.sortedBy { it.riskAdjustedCost }
    }

    fun computeSpecEfficiency(specs: GadgetSpecs, landedPrice: Double): Double {
        val rawUtility = (specs.processorTier * 3.0) +
            (ln(max(2, specs.ramGb).toDouble()) / ln(2.0) * 4.5) +
            (ln(max(32, specs.storageGb).toDouble()) / ln(2.0) * 2.2) +
            (specs.batteryMah / 500.0) +
            (specs.displayHz / 30.0) +
            (specs.cameraScore * 2.5)
        val tco5Yr = landedPrice + (specs.annualKwh * 7.5 * 5.0)
        val p10k = max(0.5, tco5Yr / 10000.0)
        return ((rawUtility / sqrt(p10k)) * 1.45).coerceIn(10.0, 99.0)
    }

    fun stripTrackingParams(rawUrl: String): String {
        val idx = rawUrl.indexOf('?')
        return if (idx > 0) rawUrl.substring(0, idx) else rawUrl
    }
}
