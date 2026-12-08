package com.pricelyx.app.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.pricelyx.app.engine.LivePriceFetcher

class PriceOverlayService : AccessibilityService() {
    private var lastTitle = ""
    private var lastNotifyMs = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val prefs = getSharedPreferences("pricelyx_bg", MODE_PRIVATE)
        if (!prefs.getBoolean("overlay_opt_in", false)) return
        val now = System.currentTimeMillis()
        if (now - lastNotifyMs < 15_000L) return
        val root = rootInActiveWindow ?: return
        val candidate = findProductHeading(root)?.trim() ?: return
        if (candidate.length in 10..65 && candidate != lastTitle) {
            lastTitle = candidate
            lastNotifyMs = now
            LivePriceFetcher.notifyPriceDrop(this, candidate, "Compare across 26 stores in Pricelyx")
        }
    }

    private fun findProductHeading(node: AccessibilityNodeInfo?): String? {
        if (node == null) return null
        val txt = node.text?.toString()?.trim()
        if (!txt.isNullOrBlank() && txt.length in 12..65 && !txt.startsWith("₹") && !txt.contains("Cart", true)) {
            return txt
        }
        for (i in 0 until node.childCount) {
            val found = findProductHeading(node.getChild(i))
            if (found != null) return found
        }
        return null
    }

    override fun onInterrupt() {}
}
