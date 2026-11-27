package com.hoangvangiang.giangwidget

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class WidgetEvent(val name: String, val day: Int, val month: Int)

/** Toàn bộ cài đặt widget — SharedPreferences dùng chung giữa app và widget. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("giangwidget", Context.MODE_PRIVATE)

    var showClock: Boolean
        get() = sp.getBoolean("showClock", true)
        set(v) = sp.edit().putBoolean("showClock", v).apply()
    var showLunar: Boolean
        get() = sp.getBoolean("showLunar", true)
        set(v) = sp.edit().putBoolean("showLunar", v).apply()
    var showWeather: Boolean
        get() = sp.getBoolean("showWeather", true)
        set(v) = sp.edit().putBoolean("showWeather", v).apply()
    var showEvents: Boolean
        get() = sp.getBoolean("showEvents", true)
        set(v) = sp.edit().putBoolean("showEvents", v).apply()
    var showHealth: Boolean
        get() = sp.getBoolean("showHealth", true)
        set(v) = sp.edit().putBoolean("showHealth", v).apply()
    // Kích thước riêng từng thẻ: Rộng (% bề ngang) + Dài (đệm dọc thêm, dp).
    var healthWPct: Int
        get() = sp.getInt("healthWPct", 100)
        set(v) = sp.edit().putInt("healthWPct", v).apply()
    var healthHDp: Int
        get() = sp.getInt("healthHDp", 0)
        set(v) = sp.edit().putInt("healthHDp", v).apply()
    var eventsWPct: Int
        get() = sp.getInt("eventsWPct", 100)
        set(v) = sp.edit().putInt("eventsWPct", v).apply()
    var eventsHDp: Int
        get() = sp.getInt("eventsHDp", 0)
        set(v) = sp.edit().putInt("eventsHDp", v).apply()
    var weatherWPct: Int
        get() = sp.getInt("weatherWPct", 100)
        set(v) = sp.edit().putInt("weatherWPct", v).apply()
    var weatherHDp: Int
        get() = sp.getInt("weatherHDp", 0)
        set(v) = sp.edit().putInt("weatherHDp", v).apply()
    var rightWPct: Int
        get() = sp.getInt("rightWPct", 100)
        set(v) = sp.edit().putInt("rightWPct", v).apply()
    var rightHDp: Int
        get() = sp.getInt("rightHDp", 0)
        set(v) = sp.edit().putInt("rightHDp", v).apply()
    var showQr: Boolean
        get() = sp.getBoolean("showQr", true)
        set(v) = sp.edit().putBoolean("showQr", v).apply()
    var showLogo: Boolean
        get() = sp.getBoolean("showLogo", true)
        set(v) = sp.edit().putBoolean("showLogo", v).apply()

    /** Độ trong suốt của nền: 0–90 (%). */
    var transparency: Int
        get() = sp.getInt("transparency", 55)
        set(v) = sp.edit().putInt("transparency", v).apply()

    // ---- Kích thước & khung (v1.1) ----
    /** Cỡ chữ: 80–140 (%). */
    var textScalePct: Int
        get() = sp.getInt("textScalePct", 120)
        set(v) = sp.edit().putInt("textScalePct", v).apply()
    /** Cỡ mã QR: 70–150 (%). */
    var qrScalePct: Int
        get() = sp.getInt("qrScalePct", 125)
        set(v) = sp.edit().putInt("qrScalePct", v).apply()
    /** Đệm viền trong: 4–24 dp. */
    var padDp: Int
        get() = sp.getInt("padDp", 10)
        set(v) = sp.edit().putInt("padDp", v).apply()
    /** Độ cong góc widget: 8–48 dp. */
    var cornerDp: Int
        get() = sp.getInt("cornerDp", 30)
        set(v) = sp.edit().putInt("cornerDp", v).apply()
    /** Giãn nội dung đầy chiều cao widget. */
    var stretch: Boolean
        get() = sp.getBoolean("stretch", true)
        set(v) = sp.edit().putBoolean("stretch", v).apply()
    var bgColorIdx: Int
        get() = sp.getInt("bgColorIdx", 0)
        set(v) = sp.edit().putInt("bgColorIdx", v).apply()
    var textColorIdx: Int
        get() = sp.getInt("textColorIdx", 0)
        set(v) = sp.edit().putInt("textColorIdx", v).apply()

    var qrMode: String
        get() = sp.getString("qrMode", "vietqr") ?: "vietqr"
        set(v) = sp.edit().putString("qrMode", v).apply()
    var bankBin: String
        get() = sp.getString("bankBin", "") ?: ""
        set(v) = sp.edit().putString("bankBin", v).apply()
    var bankName: String
        get() = sp.getString("bankName", "") ?: ""
        set(v) = sp.edit().putString("bankName", v).apply()
    var accountNo: String
        get() = sp.getString("accountNo", "") ?: ""
        set(v) = sp.edit().putString("accountNo", v).apply()
    var accountName: String
        get() = sp.getString("accountName", "") ?: ""
        set(v) = sp.edit().putString("accountName", v).apply()
    var qrAmount: String
        get() = sp.getString("qrAmount", "") ?: ""
        set(v) = sp.edit().putString("qrAmount", v).apply()
    var qrNote: String
        get() = sp.getString("qrNote", "") ?: ""
        set(v) = sp.edit().putString("qrNote", v).apply()
    var qrFreeText: String
        get() = sp.getString("qrFreeText", "") ?: ""
        set(v) = sp.edit().putString("qrFreeText", v).apply()

    fun events(): List<WidgetEvent> {
        val raw = sp.getString("eventsJson", null)
        if (raw == null) {
            return listOf(
                WidgetEvent("Tết Nguyên Đán", 6, 2),
                WidgetEvent("Đông chí", 21, 12)
            )
        }
        val list = mutableListOf<WidgetEvent>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(WidgetEvent(o.getString("name"), o.getInt("d"), o.getInt("m")))
            }
        } catch (e: Exception) {
            // dữ liệu hỏng -> danh sách trống
        }
        return list
    }

    fun saveEvents(events: List<WidgetEvent>) {
        val arr = JSONArray()
        for (e in events) {
            arr.put(JSONObject().put("name", e.name).put("d", e.day).put("m", e.month))
        }
        sp.edit().putString("eventsJson", arr.toString()).apply()
    }

    // ---- QR nổi tự do (v1.3): lớp trên cùng, vị trí + kích thước độc lập ----
    var qrFloat: Boolean
        get() = sp.getBoolean("qrFloat", true)
        set(v) = sp.edit().putBoolean("qrFloat", v).apply()

    /** Dịch QR xuống (dp, từ mép trên). */
    var qrOffY: Int
        get() = sp.getInt("qrOffY", 0)
        set(v) = sp.edit().putInt("qrOffY", v).apply()

    /** Dịch QR vào trong (dp, từ mép phải). */
    var qrOffX: Int
        get() = sp.getInt("qrOffX", 0)
        set(v) = sp.edit().putInt("qrOffX", v).apply()

    // ---- Thẻ thông tin góc phải (v1.2): 0 = Giờ hoàng đạo, 1 = Rằm & Mùng 1, 2 = Blog & VPS ----
    var rightCardMode: Int
        get() = sp.getInt("rightCardMode", 0)
        set(v) = sp.edit().putInt("rightCardMode", v).apply()

    /** Mã bí mật của trang giang.pro.vn/app — chỉ lưu trong máy, không đưa lên mạng. */
    var blogToken: String
        get() = sp.getString("blogToken", "") ?: ""
        set(v) = sp.edit().putString("blogToken", v).apply()

    // ---- Cache số liệu blog ----
    var blogStats: BlogStats.Data?
        get() {
            if (!sp.getBoolean("bHas", false)) return null
            return BlogStats.Data(
                viewsToday = sp.getInt("bViews", 0),
                visitorsToday = sp.getInt("bVisitors", 0),
                ramPct = sp.getInt("bRam", 0),
                diskPct = sp.getInt("bDisk", 0),
                fetchedAt = sp.getLong("bAt", 0L)
            )
        }
        set(v) {
            val e = sp.edit()
            if (v == null) {
                e.putBoolean("bHas", false)
            } else {
                e.putBoolean("bHas", true)
                    .putInt("bViews", v.viewsToday)
                    .putInt("bVisitors", v.visitorsToday)
                    .putInt("bRam", v.ramPct)
                    .putInt("bDisk", v.diskPct)
                    .putLong("bAt", v.fetchedAt)
            }
            e.apply()
        }

    // ---- Cache thời tiết ----
    var weather: Weather.Data?
        get() {
            if (!sp.getBoolean("wHas", false)) return null
            return Weather.Data(
                tempNow = sp.getInt("wTemp", 0),
                humidity = sp.getInt("wHum", 0),
                code = sp.getInt("wCode", 0),
                tomorrowMin = sp.getInt("wMin", 0),
                tomorrowMax = sp.getInt("wMax", 0),
                fetchedAt = sp.getLong("wAt", 0L)
            )
        }
        set(v) {
            val e = sp.edit()
            if (v == null) {
                e.putBoolean("wHas", false)
            } else {
                e.putBoolean("wHas", true)
                    .putInt("wTemp", v.tempNow)
                    .putInt("wHum", v.humidity)
                    .putInt("wCode", v.code)
                    .putInt("wMin", v.tomorrowMin)
                    .putInt("wMax", v.tomorrowMax)
                    .putLong("wAt", v.fetchedAt)
            }
            e.apply()
        }

    companion object {
        /** Màu nền (RGB): đen kính, trắng kính, cam blog, xanh đêm. */
        val BG_COLORS = intArrayOf(0x10141E, 0xFFFFFF, 0xE07B2A, 0x182A54)
        val BG_NAMES = arrayOf("Đen kính", "Trắng kính", "Cam blog", "Xanh đêm")
        /** Màu chữ (RGB): trắng, vàng, cam, nâu đen. */
        val TEXT_COLORS = intArrayOf(0xFFFFFF, 0xFFC46B, 0xF08A24, 0x2A1A05)
        val TEXT_NAMES = arrayOf("Trắng", "Vàng", "Cam", "Nâu đen")
    }
}
