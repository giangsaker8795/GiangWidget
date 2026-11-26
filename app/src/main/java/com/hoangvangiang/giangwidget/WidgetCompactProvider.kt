package com.hoangvangiang.giangwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import kotlin.concurrent.thread

class WidgetCompactProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        WidgetUpdater.updateAll(context, manager, WidgetCompactProvider::class.java, true)
        refreshWeatherIfStale(context)
    }

    private fun refreshWeatherIfStale(context: Context) {
        val cached = Prefs(context).weather
        if (cached != null && System.currentTimeMillis() - cached.fetchedAt < 25 * 60 * 1000L) return
        val result = goAsync()
        thread {
            try {
                val fresh = Weather.fetch()
                if (fresh != null) {
                    Prefs(context).weather = fresh
                    WidgetUpdater.refreshAll(context)
                }
            } finally {
                result.finish()
            }
        }
    }
}
