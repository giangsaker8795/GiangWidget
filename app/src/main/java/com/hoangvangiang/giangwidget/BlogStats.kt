package com.hoangvangiang.giangwidget

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Số liệu blog/VPS từ trang theo dõi giang.pro.vn/app (api.php có mã bí mật). */
object BlogStats {

    data class Data(
        val viewsToday: Int,
        val visitorsToday: Int,
        val ramPct: Int,
        val diskPct: Int,
        val fetchedAt: Long
    )

    fun fetch(token: String): Data? {
        if (token.isBlank()) return null
        return try {
            val url = URL("https://giang.pro.vn/app/api.php?t=" + token.trim())
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.setRequestProperty("User-Agent", "GiangWidget/1.2")
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            val root = JSONObject(text)
            val today = root.getJSONObject("traffic").getJSONObject("today")
            val server = root.getJSONObject("server")
            Data(
                viewsToday = today.optInt("views", 0),
                visitorsToday = today.optInt("visitors", 0),
                ramPct = server.getJSONObject("ram").optDouble("pct", 0.0).toInt(),
                diskPct = server.getJSONObject("disk").optDouble("pct", 0.0).toInt(),
                fetchedAt = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            null
        }
    }
}
