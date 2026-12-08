package com.pricelyx.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.pricelyx.app.MainActivity
import com.pricelyx.app.R

class PricelyxWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        updateAllWidgets(context, appWidgetManager, appWidgetIds)
    }

    companion object {
        fun updateAllWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(context),
            appWidgetIds: IntArray = appWidgetManager.getAppWidgetIds(ComponentName(context, PricelyxWidgetProvider::class.java))
        ) {
            val prefs = context.getSharedPreferences("pricelyx_bg", Context.MODE_PRIVATE)
            val query = prefs.getString("last_watched_query", null) ?: "Tap to search & track any product"
            val target = prefs.getFloat("last_watched_target", 0f).toInt()
            val priceText = if (target > 0) "Target Low: ₹$target" else "On-Device • Zero Cloud"
            val launchIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            for (id in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.pricelyx_widget)
                views.setTextViewText(R.id.widget_item, query)
                views.setTextViewText(R.id.widget_price, priceText)
                views.setOnClickPendingIntent(R.id.widget_root, launchIntent)
                appWidgetManager.updateAppWidget(id, views)
            }
        }
    }
}
