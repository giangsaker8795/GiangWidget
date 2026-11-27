package com.hoangvangiang.giangwidget

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs

/** Sức khỏe thiết bị: pin, RAM, bộ nhớ trong — đọc trực tiếp từ máy, không cần quyền nào. */
object DeviceHealth {

    data class Data(
        val battPct: Int,
        val charging: Boolean,
        val battTempC: Float,
        val ramUsedPct: Int,
        val ramText: String,
        val storUsedPct: Int,
        val storText: String
    )

    private fun fmt1(v: Double): String = String.format("%.1f", v).replace('.', ',')

    fun read(context: Context): Data {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) level * 100 / scale else 0
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempC = (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val ramUsedPct = if (mi.totalMem > 0) {
            ((mi.totalMem - mi.availMem) * 100 / mi.totalMem).toInt()
        } else 0
        val ramText = "Đã dùng ${fmt1((mi.totalMem - mi.availMem) / 1e9)} / ${fmt1(mi.totalMem / 1e9)} GB"

        val stat = StatFs(Environment.getDataDirectory().path)
        val storTotal = stat.totalBytes
        val storFree = stat.availableBytes
        val storUsedPct = if (storTotal > 0) ((storTotal - storFree) * 100 / storTotal).toInt() else 0
        val storText = "Còn trống ${storFree / 1_000_000_000} / ${storTotal / 1_000_000_000} GB"

        return Data(pct, charging, tempC, ramUsedPct, ramText, storUsedPct, storText)
    }

    fun battText(d: Data): String =
        "${d.battPct}% · ${if (d.charging) "Đang sạc" else "Không sạc"} · ${fmt1(d.battTempC.toDouble())}°C"
}
