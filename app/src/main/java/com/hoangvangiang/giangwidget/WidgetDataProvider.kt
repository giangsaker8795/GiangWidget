package com.hoangvangiang.giangwidget

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

/**
 * Exposes the widget's computed data to the MIUI/HyperOS lock screen (MAML
 * ContentProviderBinder). Read-only, no permission: the values are the same
 * non-sensitive strings the home-screen widget shows.
 *
 * URI: content://com.hoangvangiang.giangwidget.provider/widget
 * Columns: lunar_text, lunar_sub, lunar_day, lunar_year, solar_text,
 *          hd1..hd6 (hoang dao hours, day order), hour_now,
 *          cd_name, cd_text, cd_progress (0..1000),
 *          blog_ok (1/0), blog_views, blog_ram, blog_disk (cached stats)
 */
class WidgetDataProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val now = LocalDateTime.now()
        val today = now.toLocalDate()
        val lunar = Lunar.solarToLunar(now.dayOfMonth, now.monthValue, now.year)
        val lunarText = "Âm lịch ${lunar.day}/${lunar.month}${if (lunar.leap) " nhuận" else ""} · ${Lunar.canChiYear(lunar.year)}"
        val lunarSub = "Ngày ${Lunar.canChiDay(now.dayOfMonth, now.monthValue, now.year)} · giờ ${Lunar.hourChi(now.hour)}"
        val lunarDay = "${lunar.day}/${lunar.month}${if (lunar.leap) " nhuận" else ""}"
        val lunarYear = Lunar.canChiYear(lunar.year)
        val solarText = "%02d/%02d/%d".format(now.dayOfMonth, now.monthValue, now.year)

        val hd = Lunar.hoangDaoHours(Lunar.dayChiIndex(now.dayOfMonth, now.monthValue, now.year))
        val hdCols = (0 until 6).map { if (it < hd.size) hd[it] else "" }
        val hourNow = Lunar.hourChi(now.hour)

        // Nearest countdown event — mirrors WidgetUpdater.eventInfos.
        var cdName = ""
        var cdText = ""
        var cdProgress = 0
        val ctx = context
        if (ctx != null) {
            try {
                val infos = Prefs(ctx).events().map { e ->
                    var next = try {
                        LocalDate.of(today.year, e.month, e.day)
                    } catch (ex: Exception) {
                        LocalDate.of(today.year, e.month, 28)
                    }
                    if (next.isBefore(today)) next = next.plusYears(1)
                    val prev = next.minusYears(1)
                    val total = ChronoUnit.DAYS.between(prev, next).coerceAtLeast(1)
                    val elapsed = ChronoUnit.DAYS.between(prev, today)
                    Triple(e.name, ChronoUnit.DAYS.between(today, next), (elapsed * 1000 / total).toInt().coerceIn(0, 1000))
                }.sortedBy { it.second }
                val first = infos.firstOrNull()
                if (first != null) {
                    cdName = first.first
                    cdText = when (first.second) {
                        0L -> "Hôm nay"
                        1L -> "Ngày mai"
                        else -> "còn ${first.second} ngày"
                    }
                    cdProgress = first.third
                }
            } catch (e: Exception) {
                // leave countdown blank
            }
        }

        var blogOk = "0"
        var blogViews = ""
        var blogRam = ""
        var blogDisk = ""
        if (ctx != null) {
            try {
                val b = Prefs(ctx).blogStats
                if (b != null) {
                    blogOk = "1"
                    blogViews = b.viewsToday.toString()
                    blogRam = b.ramPct.toString()
                    blogDisk = b.diskPct.toString()
                }
            } catch (e: Exception) {
                // leave blog blank
            }
        }

        val columns = arrayOf(
            "lunar_text", "lunar_sub", "lunar_day", "lunar_year", "solar_text",
            "hd1", "hd2", "hd3", "hd4", "hd5", "hd6", "hour_now",
            "cd_name", "cd_text", "cd_progress",
            "blog_ok", "blog_views", "blog_ram", "blog_disk"
        )
        val cursor = MatrixCursor(columns)
        cursor.addRow(
            arrayOf(
                lunarText, lunarSub, lunarDay, lunarYear, solarText,
                hdCols[0], hdCols[1], hdCols[2], hdCols[3], hdCols[4], hdCols[5], hourNow,
                cdName, cdText, cdProgress.toString(),
                blogOk, blogViews, blogRam, blogDisk
            )
        )
        return cursor
    }

    override fun getType(uri: Uri): String = "vnd.android.cursor.dir/vnd.giangwidget.widget"

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}
