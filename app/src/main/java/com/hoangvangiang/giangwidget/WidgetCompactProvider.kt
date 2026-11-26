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
        val prefs = Prefs(context)
        val wStale = prefs.weather.let { it == null || System.currentTimeMillis() - it.fetchedAt >= 25 * 60 * 1000L }
        val bStale = prefs.blogToken.isNotBlank() &&
            prefs.blogStats.let { it == null || System.currentTimeMillis() - it.fetchedAt >= 25 * 60 * 1000L }
        if (!wStale && !bStale) return
        val result = goAsync()
        thread {
            try {
                var changed = false
                if (wStale) {
                    val fresh = Weather.fetch()
                    if (fresh != null) {
                        Prefs(context).weather = fresh
                        changed = true
                    }
                }
                if (bStale) {
                    val freshBlog = BlogStats.fetch(Prefs(context).blogToken)
                    if (freshBlog != null) {
                        Prefs(context).blogStats = freshBlog
                        changed = true
                    }
                }
                if (changed) WidgetUpdater.refreshAll(context)
            } finally {
                result.finish()
            }
        }
    }
}
