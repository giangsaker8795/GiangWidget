package com.hoangvangiang.giangwidget

import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Lịch âm Việt Nam — thuật toán Hồ Ngọc Đức (miền công cộng), múi giờ 7.
 * Đã kiểm chứng bằng Python trước khi chuyển ngữ: Tết 2023–2027,
 * 26/11/2026 = 18/10 Bính Ngọ, tháng nhuận 6 năm 2025.
 */
data class LunarDate(val day: Int, val month: Int, val year: Int, val leap: Boolean)

object Lunar {
    private val CAN = arrayOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    private val CHI = arrayOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")

    fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = (14 - mm) / 12
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        return dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    private fun newMoonDay(k: Int): Int {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
        c1 -= 0.4068 * sin(mpr * dr) + 0.0161 * sin(2 * dr * mpr)
        c1 -= 0.0004 * sin(3 * dr * mpr) + 0.0104 * sin(2 * dr * f)
        c1 -= 0.0051 * sin((m + mpr) * dr) - 0.0074 * sin((m - mpr) * dr)
        c1 += 0.0004 * sin((2 * f + m) * dr) - 0.0004 * sin((2 * f - m) * dr)
        c1 -= 0.0006 * sin((2 * f + mpr) * dr) + 0.0010 * sin((2 * f - mpr) * dr)
        c1 += 0.0005 * sin((2 * mpr + m) * dr)
        val deltat = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        return (jd1 + c1 - deltat + 0.5 + 7.0 / 24).toInt()
    }

    private fun sunLongitude(jdn: Int): Int {
        val t = (jdn - 2451545.5 - 7.0 / 24) / 36525
        val t2 = t * t
        val dr = PI / 180
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
        var l = (l0 + dl) * dr
        l -= PI * 2 * floor(l / (PI * 2))
        return (l / PI * 6).toInt()
    }

    private fun getLunarMonth11(yy: Int): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = (off / 29.530588853).toInt()
        var nm = newMoonDay(k)
        if (sunLongitude(nm) >= 9) {
            nm = newMoonDay(k - 1)
        }
        return nm
    }

    private fun getLeapMonthOffset(a11: Int): Int {
        val k = ((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last: Int
        var i = 1
        var arc = sunLongitude(newMoonDay(k + i))
        do {
            last = arc
            i++
            arc = sunLongitude(newMoonDay(k + i))
        } while (arc != last && i < 14)
        return i - 1
    }

    fun solarToLunar(dd: Int, mm: Int, yy: Int): LunarDate {
        val dayNumber = jdFromDate(dd, mm, yy)
        val k = ((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthStart = newMoonDay(k + 1)
        if (monthStart > dayNumber) {
            monthStart = newMoonDay(k)
        }
        var a11 = getLunarMonth11(yy)
        var b11 = a11
        var lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = yy
            a11 = getLunarMonth11(yy - 1)
        } else {
            lunarYear = yy + 1
            b11 = getLunarMonth11(yy + 1)
        }
        val lunarDay = dayNumber - monthStart + 1
        val diff = (monthStart - a11) / 29
        var leap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = getLeapMonthOffset(a11)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) leap = true
            }
        }
        if (lunarMonth > 12) lunarMonth -= 12
        if (lunarMonth >= 11 && diff < 4) lunarYear -= 1
        return LunarDate(lunarDay, lunarMonth, lunarYear, leap)
    }

    fun canChiYear(lunarYear: Int): String =
        CAN[(lunarYear + 6) % 10] + " " + CHI[(lunarYear + 8) % 12]

    fun canChiDay(dd: Int, mm: Int, yy: Int): String {
        val jd = jdFromDate(dd, mm, yy)
        return CAN[(jd + 9) % 10] + " " + CHI[(jd + 1) % 12]
    }

    /** Chi của giờ hiện tại (0–23h). Giờ Tý bắt đầu từ 23h. */
    fun hourChi(hour: Int): String = CHI[((hour + 1) / 2) % 12]

    /** Chỉ số chi của ngày (0 = Tý … 11 = Hợi). */
    fun dayChiIndex(dd: Int, mm: Int, yy: Int): Int = (jdFromDate(dd, mm, yy) + 1) % 12

    /**
     * Giờ hoàng đạo theo chi ngày (phép Thanh Long): sao Thanh Long khởi tại giờ tùy cặp chi ngày,
     * các sao tốt là Thanh Long, Minh Đường, Kim Quỹ, Thiên Đức, Ngọc Đường, Tư Mệnh
     * (độ lệch 0, 1, 4, 5, 7, 10 từ giờ khởi). Trả tên chi giờ tốt theo thứ tự từ Tý.
     */
    fun hoangDaoHours(dayChiIdx: Int): List<String> {
        val start = when (dayChiIdx) {
            0, 6 -> 8    // Tý, Ngọ -> Thân
            1, 7 -> 10   // Sửu, Mùi -> Tuất
            2, 8 -> 0    // Dần, Thân -> Tý
            3, 9 -> 2    // Mão, Dậu -> Dần
            4, 10 -> 4   // Thìn, Tuất -> Thìn
            else -> 6    // Tỵ, Hợi -> Ngọ
        }
        val good = setOf(0, 1, 4, 5, 7, 10)
        return (0..11).filter { (it - start + 12) % 12 in good }.map { CHI[it] }
    }

    /** Ngày dương sắp tới có ngày âm bằng target (1 = mùng 1, 15 = rằm) + tháng âm của nó. */
    fun nextLunarDay(today: java.time.LocalDate, target: Int): Pair<java.time.LocalDate, Int> {
        for (i in 0..40) {
            val d = today.plusDays(i.toLong())
            val l = solarToLunar(d.dayOfMonth, d.monthValue, d.year)
            if (l.day == target) return d to l.month
        }
        return today to 0
    }
}
