package com.hoangvangiang.giangwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Date
import java.util.Locale

/** Dựng RemoteViews cho cả 2 cỡ widget từ cùng một nguồn cài đặt. */
object WidgetUpdater {

    private fun argb(alpha: Int, rgb: Int): Int =
        Color.argb(alpha, Color.red(rgb), Color.green(rgb), Color.blue(rgb))

    private fun roundedBitmap(w: Int, h: Int, radius: Float, fill: Int, stroke: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val rect = RectF(2f, 2f, w - 2f, h - 2f)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fill; style = Paint.Style.FILL }
        canvas.drawRoundRect(rect, radius, radius, fillPaint)
        if (stroke != 0) {
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = stroke; style = Paint.Style.STROKE; strokeWidth = 2.5f
            }
            canvas.drawRoundRect(rect, radius, radius, strokePaint)
        }
        return bmp
    }

    private fun circleAvatar(context: Context): Bitmap {
        val src = BitmapFactory.decodeResource(context.resources, R.drawable.avatar)
        val size = 240
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val shader = android.graphics.BitmapShader(src, android.graphics.Shader.TileMode.CLAMP, android.graphics.Shader.TileMode.CLAMP)
        val matrix = android.graphics.Matrix()
        val scale = size.toFloat() / minOf(src.width, src.height)
        matrix.setScale(scale, scale)
        shader.setLocalMatrix(matrix)
        paint.shader = shader
        canvas.drawCircle(size / 2f, size / 2f, size / 2f - 5f, paint)
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0xFF, 0xC4, 0x6B); style = Paint.Style.STROKE; strokeWidth = 7f
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f - 5f, ring)
        return out
    }

    private data class EventInfo(val event: WidgetEvent, val next: LocalDate, val days: Long, val progress: Int)

    private fun eventInfos(events: List<WidgetEvent>, today: LocalDate): List<EventInfo> {
        return events.map { e ->
            var next = try {
                LocalDate.of(today.year, e.month, e.day)
            } catch (ex: Exception) {
                LocalDate.of(today.year, e.month, 28)
            }
            if (next.isBefore(today)) next = next.plusYears(1)
            val prev = next.minusYears(1)
            val total = ChronoUnit.DAYS.between(prev, next).coerceAtLeast(1)
            val elapsed = ChronoUnit.DAYS.between(prev, today)
            EventInfo(e, next, ChronoUnit.DAYS.between(today, next), (elapsed * 1000 / total).toInt().coerceIn(0, 1000))
        }.sortedBy { it.days }
    }

    private fun qrContent(p: Prefs): String {
        return if (p.qrMode == "vietqr" && p.bankBin.isNotBlank() && p.accountNo.isNotBlank()) {
            VietQR.buildPayload(p.bankBin, p.accountNo.filter { it.isDigit() }, p.qrAmount, p.qrNote)
        } else if (p.qrMode == "free" && p.qrFreeText.isNotBlank()) {
            p.qrFreeText.trim()
        } else {
            "https://giang.pro.vn"
        }
    }

    fun buildViews(context: Context, compact: Boolean, fillScale: Float = 1f): RemoteViews {
        return try {
            buildViewsInternal(context, compact, fillScale)
        } catch (e: Exception) {
            // Dự phòng: trả layout mặc định thay vì để launcher báo "Không thể tải tiện ích".
            RemoteViews(
                context.packageName,
                if (compact) R.layout.widget_compact else R.layout.widget_full
            )
        }
    }

    private fun buildViewsInternal(context: Context, compact: Boolean, fillScale: Float = 1f): RemoteViews {
        val p = Prefs(context)
        val views = RemoteViews(
            context.packageName,
            if (compact) R.layout.widget_compact else R.layout.widget_full
        )

        val textRgb = Prefs.TEXT_COLORS[p.textColorIdx.coerceIn(0, 3)]
        val bgRgb = Prefs.BG_COLORS[p.bgColorIdx.coerceIn(0, 3)]
        val bgAlpha = ((100 - p.transparency.coerceIn(0, 90)) * 255 / 100)
        val primary = argb(255, textRgb)
        val secondary = argb(195, textRgb)
        val muted = argb(155, textRgb)

        // ---- Kích thước & khung (v1.1) ----
        val density = context.resources.displayMetrics.density
        val textScale = p.textScalePct.coerceIn(80, 200) / 100f
        // fillScale (v1.2.1): ô widget cao hơn nội dung -> phóng nội dung lên cho đầy khung.
        val fill = if (compact) 1f else fillScale.coerceIn(0.75f, 1.35f)
        fun ts(id: Int, baseSp: Float) {
            views.setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_SP, baseSp * textScale * fill)
        }
        // Kích thước riêng từng thẻ (v1.4): Rộng = nền thu hẹp vào giữa theo % + đệm ngang khớp theo;
        // Dài = đệm dọc thêm trong thẻ. Ước lượng bề ngang thẻ từ chiều rộng màn hình.
        val fullCardW = (context.resources.displayMetrics.widthPixels / density - 2 * p.padDp).coerceAtLeast(200f)
        fun cardPadWH(id: Int, wPct: Int, hDp: Int, slotW: Float) {
            val side = ((9f + (100 - wPct.coerceIn(70, 100)) / 100f * slotW / 2f) * density).toInt()
            val vert = ((9f + hDp.coerceIn(0, 18)) * density).toInt()
            views.setViewPadding(id, side, vert, side, vert)
        }
        fun cardBitmap(w: Int, h: Int, wPct: Int, r: Float, color: Int): Bitmap {
            val wp = wPct.coerceIn(70, 100)
            if (wp >= 100) return roundedBitmap(w, h, r, color, 0)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val cv = Canvas(bmp)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
            val inset = (100 - wp) / 100f * w / 2f
            cv.drawRoundRect(RectF(inset, 0f, w - inset, h.toFloat()), r, r, paint)
            return bmp
        }
        val padPx = (p.padDp.coerceIn(4, 24) * density * (1f + (fill - 1f) * 0.5f)).toInt()
        views.setViewPadding(R.id.contentRoot, padPx, padPx, padPx, padPx)
        // Bitmap nền 880px bề ngang ~ 300dp -> ~2.93 px/dp
        val cornerPx = p.cornerDp.coerceIn(8, 48) * 2.93f

        views.setImageViewBitmap(
            R.id.widgetBg,
            roundedBitmap(
                880, if (compact) 440 else 620, cornerPx,
                argb(bgAlpha, bgRgb), argb(56, textRgb)
            )
        )

        val now = LocalDate.now()
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val lunar = Lunar.solarToLunar(now.dayOfMonth, now.monthValue, now.year)
        val dateFmt = SimpleDateFormat("EEEE, dd 'tháng' MM, yyyy", Locale("vi", "VN"))
        val dateStr = dateFmt.format(Date()).replaceFirstChar { it.uppercase() }
        val lunarStr = "Âm lịch ${lunar.day}/${lunar.month}${if (lunar.leap) " nhuận" else ""} · ${Lunar.canChiYear(lunar.year)}"
        val subStr = "Ngày ${Lunar.canChiDay(now.dayOfMonth, now.monthValue, now.year)} · giờ ${Lunar.hourChi(hour)}"

        val infos = eventInfos(p.events(), now)
        val w = p.weather

        // ---- Phần tử chung ----
        views.setTextColor(R.id.clockText, primary)
        views.setViewVisibility(R.id.badgeImg, if (p.showLogo) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.qrGroup, if (p.showQr && (compact || !p.qrFloat)) View.VISIBLE else View.GONE)
        if (p.showQr) {
            // Cỡ QR điều khiển bằng kích thước bitmap (ImageView wrap_content tự ôm theo)
            // — tránh setViewLayoutWidth/Height (API 31+) vì một số launcher (HyperOS) từ chối áp dụng.
            val baseDp = if (compact) 58f else 84f
            val qrPx = (baseDp * p.qrScalePct.coerceIn(70, 150) / 100f * density * fill).toInt().coerceIn(140, 1000)
            val qrBmp = VietQR.qrBitmap(qrContent(p), qrPx)
            views.setImageViewBitmap(R.id.qrImg, qrBmp)
            views.setTextColor(R.id.qrCaption, primary)
            if (!compact) {
                // QR nổi (v1.3): lớp trên cùng, vị trí độc lập qua đệm của khung bao.
                views.setViewVisibility(R.id.qrFloatWrap, if (p.qrFloat) View.VISIBLE else View.GONE)
                if (p.qrFloat) {
                    views.setImageViewBitmap(R.id.qrImgFloat, qrBmp)
                    views.setTextColor(R.id.qrCaptionFloat, primary)
                    views.setViewPadding(
                        R.id.qrFloatWrap, 0,
                        (p.qrOffY.coerceIn(0, 200) * density).toInt(),
                        (p.qrOffX.coerceIn(0, 160) * density).toInt(), 0
                    )
                }
            }
        } else if (!compact) {
            views.setViewVisibility(R.id.qrFloatWrap, View.GONE)
        }

        if (compact) {
            ts(R.id.clockText, 26f)
            ts(R.id.compactLine1, 10.5f)
            ts(R.id.compactLine2, 10f)
            ts(R.id.qrCaption, 8.5f)
            val line1 = StringBuilder()
            if (p.showClock) {
                val shortFmt = SimpleDateFormat("EEEE dd/MM", Locale("vi", "VN"))
                line1.append(shortFmt.format(Date()).replaceFirstChar { it.uppercase() })
            }
            if (p.showLunar) {
                if (line1.isNotEmpty()) line1.append(" · ")
                line1.append("Âm ${lunar.day}/${lunar.month} ${Lunar.canChiYear(lunar.year)}")
            }
            views.setTextViewText(R.id.compactLine1, line1.toString())
            views.setTextColor(R.id.compactLine1, primary)

            val line2 = StringBuilder()
            if (p.showWeather && w != null) {
                line2.append("${w.tempNow}° ${Weather.codeText(w.code)}")
            }
            if (p.showEvents && infos.isNotEmpty()) {
                if (line2.isNotEmpty()) line2.append(" · ")
                val first = infos[0]
                line2.append(
                    if (first.days == 0L) "Hôm nay: ${first.event.name}!"
                    else "${first.event.name} còn ${first.days} ngày"
                )
            }
            views.setTextViewText(R.id.compactLine2, line2.toString())
            views.setTextColor(R.id.compactLine2, secondary)
        } else {
            // ---- Bản đầy đủ ----
            views.setImageViewBitmap(R.id.avatarImg, circleAvatar(context))
            views.setTextColor(R.id.nameText, primary)
            views.setTextColor(R.id.roleText, secondary)
            ts(R.id.nameText, 12.5f)
            ts(R.id.roleText, 10f)
            ts(R.id.clockText, 34f)
            ts(R.id.dateText, 11.5f)
            ts(R.id.lunarPill, 11f)
            ts(R.id.subText, 10.5f)
            ts(R.id.qrCaption, 10f)
            ts(R.id.qrName, 7.5f)
            ts(R.id.qrCaptionFloat, 10f)
            ts(R.id.qrNameFloat, 7.5f)
            ts(R.id.tempText, 15f)
            ts(R.id.weatherDesc, 10.5f)
            ts(R.id.weatherSub, 9.5f)
            ts(R.id.eventsTitle, 10f)
            ts(R.id.ev1Name, 11.5f)
            ts(R.id.ev2Name, 11.5f)
            ts(R.id.ev1Days, 11f)
            ts(R.id.ev2Days, 11f)
            ts(R.id.rightTitle, 10f)
            ts(R.id.rightMain, 12f)
            ts(R.id.rightSub, 10f)
            ts(R.id.footerText, 10f)

            views.setViewVisibility(R.id.stretchSpacer, if (p.stretch) View.VISIBLE else View.GONE)

            views.setViewVisibility(R.id.clockGroup, if (p.showClock) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.dateText, dateStr)
            views.setTextColor(R.id.dateText, primary)

            views.setViewVisibility(R.id.lunarGroup, if (p.showLunar) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.lunarPill, lunarStr)
            views.setTextViewText(R.id.subText, subStr)
            views.setTextColor(R.id.subText, secondary)

            val cardColor = argb(34, textRgb)
            views.setViewVisibility(R.id.weatherCard, if (p.showWeather) View.VISIBLE else View.GONE)
            if (p.showWeather) {
                cardPadWH(R.id.weatherContent, p.weatherWPct, p.weatherHDp, fullCardW * 0.41f)
                views.setImageViewBitmap(R.id.weatherCardBg, cardBitmap(420, 170, p.weatherWPct, cornerPx * 0.55f, cardColor))
                if (w != null) {
                    views.setImageViewResource(R.id.weatherIcon, Weather.iconRes(w.code, hour))
                    views.setTextViewText(R.id.tempText, "${w.tempNow}°C")
                    views.setTextViewText(R.id.weatherDesc, Weather.codeText(w.code))
                    views.setTextViewText(R.id.weatherSub, "Đại Từ · Ẩm ${w.humidity}% · Mai ${w.tomorrowMin}–${w.tomorrowMax}°")
                } else {
                    views.setImageViewResource(R.id.weatherIcon, Weather.iconRes(0, hour))
                    views.setTextViewText(R.id.tempText, "--°C")
                    views.setTextViewText(R.id.weatherDesc, "Thời tiết")
                    views.setTextViewText(R.id.weatherSub, "Đại Từ · đang tải…")
                }
                views.setTextColor(R.id.tempText, primary)
                views.setTextColor(R.id.weatherDesc, primary)
                views.setTextColor(R.id.weatherSub, muted)
            }

            // ---- Thẻ danh sách sự kiện (ở giữa) ----
            views.setViewVisibility(R.id.eventsCard, if (p.showEvents && infos.isNotEmpty()) View.VISIBLE else View.GONE)
            if (p.showEvents && infos.isNotEmpty()) {
                cardPadWH(R.id.eventsContent, p.eventsWPct, p.eventsHDp, fullCardW)
                views.setImageViewBitmap(R.id.eventsCardBg, cardBitmap(860, 300, p.eventsWPct, cornerPx * 0.55f, cardColor))
                views.setTextColor(R.id.eventsTitle, primary)
                val first = infos[0]
                views.setTextViewText(R.id.ev1Name, "${first.event.name} · ${"%02d".format(first.next.dayOfMonth)}/${"%02d".format(first.next.monthValue)}")
                views.setTextViewText(R.id.ev1Days, if (first.days == 0L) "Hôm nay!" else "còn ${first.days} ngày")
                views.setTextColor(R.id.ev1Name, primary)
                views.setProgressBar(R.id.ev1Progress, 1000, first.progress, false)
                if (infos.size > 1) {
                    val second = infos[1]
                    views.setViewVisibility(R.id.ev2Block, View.VISIBLE)
                    views.setTextViewText(R.id.ev2Name, "${second.event.name} · ${"%02d".format(second.next.dayOfMonth)}/${"%02d".format(second.next.monthValue)}")
                    views.setTextViewText(R.id.ev2Days, if (second.days == 0L) "Hôm nay!" else "còn ${second.days} ngày")
                    views.setTextColor(R.id.ev2Name, primary)
                    views.setProgressBar(R.id.ev2Progress, 1000, second.progress, false)
                } else {
                    views.setViewVisibility(R.id.ev2Block, View.GONE)
                }
            }

            // ---- Thẻ sức khỏe thiết bị (v1.4) ----
            views.setViewVisibility(R.id.healthCard, if (p.showHealth) View.VISIBLE else View.GONE)
            if (p.showHealth) {
                cardPadWH(R.id.healthContent, p.healthWPct, p.healthHDp, fullCardW)
                views.setImageViewBitmap(R.id.healthCardBg, cardBitmap(860, 340, p.healthWPct, cornerPx * 0.55f, cardColor))
                ts(R.id.healthTitle, 10f)
                ts(R.id.h1Label, 10.5f)
                ts(R.id.h1Value, 10.5f)
                ts(R.id.h2Label, 10.5f)
                ts(R.id.h2Value, 10.5f)
                ts(R.id.h3Label, 10.5f)
                ts(R.id.h3Value, 10.5f)
                val dh = DeviceHealth.read(context)
                views.setTextViewText(R.id.healthTitle, "SỨC KHỎE THIẾT BỊ")
                views.setTextViewText(R.id.h1Label, "Pin")
                views.setTextViewText(R.id.h1Value, DeviceHealth.battText(dh))
                views.setProgressBar(R.id.h1Bar, 100, dh.battPct, false)
                views.setTextViewText(R.id.h2Label, "RAM")
                views.setTextViewText(R.id.h2Value, dh.ramText)
                views.setProgressBar(R.id.h2Bar, 100, dh.ramUsedPct, false)
                views.setTextViewText(R.id.h3Label, "Bộ nhớ trong")
                views.setTextViewText(R.id.h3Value, dh.storText)
                views.setProgressBar(R.id.h3Bar, 100, dh.storUsedPct, false)
                views.setTextColor(R.id.healthTitle, primary)
                views.setTextColor(R.id.h1Label, primary)
                views.setTextColor(R.id.h2Label, primary)
                views.setTextColor(R.id.h3Label, primary)
                views.setTextColor(R.id.h1Value, secondary)
                views.setTextColor(R.id.h2Value, secondary)
                views.setTextColor(R.id.h3Value, secondary)
            }

            // ---- Thẻ thông tin góc phải (chọn trong app) ----
            cardPadWH(R.id.rightContent, p.rightWPct, p.rightHDp, fullCardW * 0.59f)
            views.setImageViewBitmap(R.id.rightCardBg, cardBitmap(420, 170, p.rightWPct, cornerPx * 0.55f, cardColor))
            views.setTextColor(R.id.rightTitle, primary)
            views.setTextColor(R.id.rightMain, primary)
            views.setTextColor(R.id.rightSub, muted)
            when (p.rightCardMode) {
                1 -> {
                    // B — Rằm & Mùng 1
                    views.setImageViewResource(R.id.rightIcon, R.drawable.ic_moon2)
                    views.setImageViewResource(R.id.rightIcon2, R.drawable.ic_calendar)
                    views.setImageViewResource(R.id.rightIcon3, R.drawable.ic_calendar)
                    views.setTextViewText(R.id.rightTitle, "NGÀY ÂM SẮP TỚI")
                    val (d1, m1) = Lunar.nextLunarDay(now, 1)
                    val (d15, m15) = Lunar.nextLunarDay(now, 15)
                    val days1 = ChronoUnit.DAYS.between(now, d1)
                    val days15 = ChronoUnit.DAYS.between(now, d15)
                    views.setTextViewText(
                        R.id.rightMain,
                        if (days1 == 0L) "Hôm nay · Mùng 1 tháng $m1" else "Mùng 1 tháng $m1 · còn $days1 ngày"
                    )
                    views.setTextViewText(
                        R.id.rightSub,
                        if (days15 == 0L) "Hôm nay · Rằm tháng $m15" else "Rằm tháng $m15 · còn $days15 ngày"
                    )
                }
                2 -> {
                    // C — Blog & VPS
                    views.setImageViewResource(R.id.rightIcon, R.drawable.ic_server)
                    views.setImageViewResource(R.id.rightIcon2, R.drawable.ic_eye)
                    views.setImageViewResource(R.id.rightIcon3, R.drawable.ic_memory)
                    views.setTextViewText(R.id.rightTitle, "BLOG & VPS")
                    val bs = p.blogStats
                    when {
                        p.blogToken.isBlank() -> {
                            views.setTextViewText(R.id.rightMain, "Chưa nhập mã /app")
                            views.setTextViewText(R.id.rightSub, "Nhập mã trong app để xem số liệu")
                        }
                        bs == null -> {
                            views.setTextViewText(R.id.rightMain, "Đang tải số liệu…")
                            views.setTextViewText(R.id.rightSub, "Giang.Pro.VN")
                        }
                        else -> {
                            views.setTextViewText(R.id.rightMain, "${bs.viewsToday} lượt xem · ${bs.visitorsToday} khách")
                            views.setTextViewText(R.id.rightSub, "RAM ${bs.ramPct}% · Đĩa ${bs.diskPct}% · Đang chạy")
                        }
                    }
                }
                else -> {
                    // A — Giờ hoàng đạo
                    views.setImageViewResource(R.id.rightIcon, R.drawable.ic_clock)
                    views.setImageViewResource(R.id.rightIcon2, R.drawable.ic_star)
                    views.setImageViewResource(R.id.rightIcon3, R.drawable.ic_clock)
                    views.setTextViewText(R.id.rightTitle, "GIỜ HOÀNG ĐẠO HÔM NAY")
                    val dayChiIdx = Lunar.dayChiIndex(now.dayOfMonth, now.monthValue, now.year)
                    val goodHours = Lunar.hoangDaoHours(dayChiIdx)
                    views.setTextViewText(R.id.rightMain, goodHours.joinToString(" · "))
                    val curChi = Lunar.hourChi(hour)
                    views.setTextViewText(
                        R.id.rightSub,
                        if (curChi in goodHours) "Đang giờ $curChi — giờ tốt" else "Đang giờ $curChi — giờ thường"
                    )
                }
            }

            val qrNameText = if (p.accountName.isNotBlank()) VietQR.sanitize(p.accountName, 25) else "HOANG VAN GIANG"
            views.setTextViewText(R.id.qrName, qrNameText)
            views.setTextColor(R.id.qrName, muted)
            views.setTextViewText(R.id.qrNameFloat, qrNameText)
            views.setTextColor(R.id.qrNameFloat, muted)

            views.setViewVisibility(R.id.footerRow, if (p.showLogo) View.VISIBLE else View.GONE)
            views.setTextColor(R.id.footerText, secondary)
            // Chấm chân trang = tình trạng blog: xanh = đang chạy, đỏ = mất kết nối lâu, cam = chưa có dữ liệu.
            val bsNow = p.blogStats
            val dotRes = when {
                p.blogToken.isBlank() || bsNow == null -> R.drawable.dot_orange
                System.currentTimeMillis() - bsNow.fetchedAt < 70 * 60 * 1000L -> R.drawable.dot_green
                else -> R.drawable.dot_red
            }
            views.setImageViewResource(R.id.footerDot, dotRes)
        }

        // ---- Thao tác chạm (v1.3.1): mỗi vùng mở đúng app của nó ----
        val appIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val appPending = PendingIntent.getActivity(
            context, if (compact) 2 else 1, appIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        fun tapPkg(id: Int, pkg: String, req: Int) {
            val pm = context.packageManager
            val li = pm.getLaunchIntentForPackage(pkg) ?: Intent(Intent.ACTION_MAIN).apply {
                setPackage(pkg)
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            li.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val pi = PendingIntent.getActivity(
                context, req, li,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(id, pi)
        }
        if (compact) {
            // Compact không có avatar: giữ chạm cả thân widget để mở app.
            views.setOnClickPendingIntent(R.id.widgetRoot, appPending)
            views.setOnClickPendingIntent(R.id.contentRoot, appPending)
            tapPkg(R.id.clockText, "com.android.deskclock", 23)
        } else {
            // Full: CHỈ avatar mở app Widget của Giảng (Giảng chốt 2026-11-27).
            views.setOnClickPendingIntent(R.id.avatarImg, appPending)
            tapPkg(R.id.clockGroup, "com.android.deskclock", 21)
            tapPkg(R.id.weatherCard, "com.miui.weather2", 22)
            tapPkg(R.id.eventsCard, "com.android.calendar", 24)
            if (p.rightCardMode == 2) {
                tapPkg(R.id.rightCard, "org.chromium.webapk.a5e9b55078259931f_v2", 25)
            }
        }
        return views
    }

    fun updateAll(context: Context, manager: AppWidgetManager, providerClass: Class<*>, compact: Boolean) {
        val ids = manager.getAppWidgetIds(ComponentName(context, providerClass))
        for (id in ids) {
            // Đọc chiều cao thật của ô widget để phóng nội dung cho đầy (v1.2.1).
            val fill = if (compact) 1f else {
                val maxH = try {
                    manager.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)
                } catch (e: Exception) {
                    0
                }
                if (maxH > 0) (maxH / 330f).coerceIn(0.75f, 1.35f) else 1f
            }
            manager.updateAppWidget(id, buildViews(context, compact, fill))
        }
    }

    /** Cập nhật mọi widget của cả 2 loại — dùng từ app cài đặt. */
    fun refreshAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        updateAll(context, manager, WidgetFullProvider::class.java, false)
        updateAll(context, manager, WidgetCompactProvider::class.java, true)
    }
}
