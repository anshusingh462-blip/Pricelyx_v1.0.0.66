package com.pricelyx.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.pricelyx.app.model.PricePoint
import com.pricelyx.app.model.ProductItem
import com.pricelyx.app.model.PurchaseRecord
import com.pricelyx.app.model.StoreOffer

class PricelyxDbHelper(context: Context) : SQLiteOpenHelper(context, "pricelyx_vault.db", null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS products (" +
                "id TEXT PRIMARY KEY, title TEXT, category TEXT, mrp REAL, " +
                "target_price REAL, days_left INTEGER, store_name TEXT, base_price REAL)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS purchases (" +
                "id TEXT PRIMARY KEY, product_id TEXT, title TEXT, paid_price REAL, " +
                "return_days INTEGER, warranty_months INTEGER)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS price_snapshots (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, query_key TEXT, store TEXT, price REAL, ts INTEGER)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS price_snapshots (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, query_key TEXT, store TEXT, price REAL, ts INTEGER)"
            )
        }
    }

    fun recordSnapshot(queryKey: String, store: String, price: Double) {
        val cv = ContentValues().apply {
            put("query_key", queryKey.lowercase().trim())
            put("store", store)
            put("price", price)
            put("ts", System.currentTimeMillis())
        }
        writableDatabase.insert("price_snapshots", null, cv)
    }

    fun loadSnapshots(queryKey: String): List<Double> {
        val list = mutableListOf<Double>()
        readableDatabase.rawQuery(
            "SELECT price FROM price_snapshots WHERE query_key = ? ORDER BY ts ASC LIMIT 24",
            arrayOf(queryKey.lowercase().trim())
        ).use { c ->
            while (c.moveToNext()) list.add(c.getDouble(0))
        }
        return list
    }

    fun saveProducts(items: List<ProductItem>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("products", null, null)
            items.forEach { p ->
                val offer = p.offers.firstOrNull()
                val cv = ContentValues().apply {
                    put("id", p.id)
                    put("title", p.title)
                    put("category", p.category)
                    put("mrp", p.mrp)
                    put("target_price", p.targetAlertPrice ?: p.mrp)
                    put("days_left", p.trackingDaysLeft)
                    put("store_name", offer?.storeName ?: "Amazon India")
                    put("base_price", offer?.basePrice ?: p.mrp)
                }
                db.insert("products", null, cv)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun loadProducts(): List<ProductItem> {
        val list = mutableListOf<ProductItem>()
        readableDatabase.rawQuery("SELECT * FROM products", null).use { c ->
            while (c.moveToNext()) {
                val id = c.getString(0)
                val title = c.getString(1)
                val cat = c.getString(2)
                val mrp = c.getDouble(3)
                val target = c.getDouble(4)
                val days = c.getInt(5)
                val st = c.getString(6)
                val bp = c.getDouble(7)
                list.add(
                    ProductItem(
                        id = id,
                        title = title,
                        category = cat,
                        barcode = id,
                        mrp = mrp,
                        history = listOf(PricePoint(0, bp)),
                        offers = listOf(StoreOffer(st, st, bp, 0.0, 0.0, 0.0, 4.5, returnDays = 7, openBoxDelivery = true)),
                        trackingDaysLeft = days,
                        targetAlertPrice = target
                    )
                )
            }
        }
        return list
    }

    fun savePurchases(items: List<PurchaseRecord>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("purchases", null, null)
            items.forEach { pu ->
                val cv = ContentValues().apply {
                    put("id", pu.id)
                    put("product_id", pu.productId)
                    put("title", pu.title)
                    put("paid_price", pu.paidPrice)
                    put("return_days", pu.returnDaysLeft)
                    put("warranty_months", pu.warrantyMonths)
                }
                db.insert("purchases", null, cv)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun loadPurchases(): List<PurchaseRecord> {
        val list = mutableListOf<PurchaseRecord>()
        readableDatabase.rawQuery("SELECT * FROM purchases", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    PurchaseRecord(
                        id = c.getString(0),
                        productId = c.getString(1),
                        title = c.getString(2),
                        paidPrice = c.getDouble(3),
                        returnDaysLeft = c.getInt(4),
                        warrantyMonths = c.getInt(5)
                    )
                )
            }
        }
        return list
    }

    fun wipeAll() {
        writableDatabase.delete("products", null, null)
        writableDatabase.delete("purchases", null, null)
        writableDatabase.delete("price_snapshots", null, null)
    }
}
