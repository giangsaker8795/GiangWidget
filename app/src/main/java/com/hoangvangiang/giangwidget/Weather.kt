package com.hoangvangiang.giangwidget

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Thời tiết Đại Từ, Thái Nguyên — Open-Meteo (miễn phí, không cần khóa API). */
object Weather {
    private const val LAT = 21.602
    private const val LON = 105.647

    data class Data(
        val tempNow: Int,
        val humidity: Int,
        val code: Int,
        val tomorrowMin: Int,
        val tomorrowMax: Int,
        val fetchedAt: Long
    )

    fun codeText(code: Int): String = when (code) {
        0 -> "Trời quang"
        1 -> "Gần quang"
        2 -> "Mây rải rác"
        3 -> "Nhiều mây"
        45, 48 -> "Sương mù"
        51, 53, 55 -> "Mưa phùn"
        56, 57 -> "Mưa phùn lạnh"
        61 -> "Mưa nhỏ"
        63 -> "Mưa vừa"
        65 -> "Mưa to"
        66, 67 -> "Mưa lạnh"
        71, 73, 75, 77, 85, 86 -> "Có tuyết"
        80 -> "Mưa rào nhỏ"
        81 -> "Mưa rào"
        82 -> "Mưa rào to"
        95 -> "Có dông"
        96, 99 -> "Dông kèm mưa đá"
        else -> "—"
    }

    fun iconRes(code: Int, hour: Int): Int = when {
        code in listOf(61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99, 51, 53, 55, 56, 57) -> R.drawable.ic_w_rain
        code in listOf(2, 3, 45, 48) -> R.drawable.ic_w_cloud
        hour in 6..17 -> R.drawable.ic_w_sun
        else -> R.drawable.ic_w_moon
    }

    /** Chặn tối đa ~10 giây; gọi từ thread nền. Trả null nếu lỗi mạng. */
    fun fetch(): Data? {
        return try {
            val url = URL(
                "https://api.open-meteo.com/v1/forecast?latitude=$LAT&longitude=$LON" +
                    "&current=temperature_2m,relative_humidity_2m,weather_code" +
                    "&daily=temperature_2m_max,temperature_2m_min&forecast_days=2" +
                    "&timezone=Asia%2FBangkok"
            )
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.requestMethod = "GET"
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val root = JSONObject(text)
            val cur = root.getJSONObject("current")
            val daily = root.getJSONObject("daily")
            Data(
                tempNow = cur.getDouble("temperature_2m").toInt(),
                humidity = cur.getInt("relative_humidity_2m"),
                code = cur.getInt("weather_code"),
                tomorrowMin = daily.getJSONArray("temperature_2m_min").getDouble(1).toInt(),
                tomorrowMax = daily.getJSONArray("temperature_2m_max").getDouble(1).toInt(),
                fetchedAt = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            null
        }
    }
}
