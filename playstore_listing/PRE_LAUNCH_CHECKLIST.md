# Pricelyx v1.0.0.63 — Google Play Closed Testing Checklist

1. **Signed Release Bundle**: Upload `dist/Pricelyx_v1.0.0.66-release-signed.aab` to Play Console -> Testing -> Closed testing.
2. **Store Listing Assets**: Use `playstore_listing/` icon, feature graphic, and privacy policy disclosures.
3. **Device Verification**:
   - Run **Vault -> Run Live Store Diagnostic** over Wi-Fi and 5G.
   - Verify **UMP Consent** banner + all 5 AdMob formats (`App Open`, `Banner`, `Interstitial`, `Native`, `Rewarded`).
   - Verify **Biometric Vault Lock**, **SQLite Persistence**, **AES-256 `.pricelyx` Backup/Restore**, and **WorkManager Price Alerts**.
