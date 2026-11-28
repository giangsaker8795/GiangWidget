package com.hoangvangiang.giangwidget

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import java.time.LocalDateTime

/**
 * Exposes the widget's computed data to the MIUI/HyperOS lock screen (MAML
 * ContentProviderBinder). Read-only, no permission: the values are the same
 * non-sensitive strings the home-screen widget shows (lunar calendar line).
 *
 * URI: content://com.hoangvangiang.giangwidget.provider/widget
 * Columns: lunar_text, lunar_sub, solar_text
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
        val lunar = Lunar.solarToLunar(now.dayOfMonth, now.monthValue, now.year)
        val lunarText = "Âm lịch ${lunar.day}/${lunar.month}${if (lunar.leap) " nhuận" else ""} · ${Lunar.canChiYear(lunar.year)}"
        val lunarSub = "Ngày ${Lunar.canChiDay(now.dayOfMonth, now.monthValue, now.year)} · giờ ${Lunar.hourChi(now.hour)}"
        val solarText = "%02d/%02d/%d".format(now.dayOfMonth, now.monthValue, now.year)

        val columns = arrayOf("lunar_text", "lunar_sub", "solar_text")
        val cursor = MatrixCursor(columns)
        cursor.addRow(arrayOf(lunarText, lunarSub, solarText))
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
