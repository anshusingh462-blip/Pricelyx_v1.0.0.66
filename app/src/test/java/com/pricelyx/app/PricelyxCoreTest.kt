package com.pricelyx.app

import com.pricelyx.app.data.GlobalStoreDirectory
import com.pricelyx.app.engine.LivePriceFetcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PricelyxCoreTest {
    @Test
    fun electronicsFilterExcludesClothingAndBeauty() {
        val inStores = GlobalStoreDirectory.regions.first { it.countryCode == "IN" }.stores
        val filtered = GlobalStoreDirectory.filterStoresForCategory(inStores, "iPhone 17 Pro", "Mobiles")
        assertFalse(filtered.any { it.contains("Decathlon", ignoreCase = true) })
        assertFalse(filtered.any { it.contains("Myntra", ignoreCase = true) })
        assertTrue(filtered.any { it.contains("Amazon", ignoreCase = true) })
    }

    @Test
    fun modelAnchorDistinguishesGenerations() {
        val inRegion = GlobalStoreDirectory.regions.first { it.countryCode == "IN" }
        val p1 = GlobalStoreDirectory.estimateModelAnchor("iPhone 1", inRegion)
        val p17 = GlobalStoreDirectory.estimateModelAnchor("iPhone 17", inRegion)
        val p18 = GlobalStoreDirectory.estimateModelAnchor("iPhone 18", inRegion)
        assertTrue(p18 > p17)
        assertTrue(p17 > p1)
    }

    @Test
    fun aesVaultRoundTripWorks() {
        val raw = "PRICELYX_VAULT_V1|test".toByteArray()
        val enc = LivePriceFetcher.encryptVaultBytes(raw, "secret123")
        val dec = LivePriceFetcher.decryptVaultBytes(enc, "secret123")
        assertEquals("PRICELYX_VAULT_V1|test", String(dec))
    }
}
