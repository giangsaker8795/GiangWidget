package com.hoangvangiang.giangwidget

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RoundedCorner
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.South
import androidx.compose.material.icons.filled.West
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

private val Orange = Color(0xFFD96F12)
private val OrangeLight = Color(0xFFF08A24)
private val Cream = Color(0xFFF6F1E7)
private val CardBg = Color(0xFFFFFDF8)
private val CardBorder = Color(0xFFEBD9BE)
private val BrownText = Color(0xFF3E2A18)
private val MutedText = Color(0xFF8A6D4F)

/** Màu trong Prefs lưu dạng 0xRRGGBB (không có byte alpha) — Color(Int) của Compose hiểu là ARGB
 *  nên thiếu bước này màu sẽ trong suốt hoàn toàn (lỗi vòng chọn màu trống ở v1.3.0). */
private fun opaque(rgb: Int): Color = Color(0xFF000000.toInt() or rgb)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Orange, background = Cream)) {
                Surface(modifier = Modifier.fillMaxSize(), color = Cream) {
                    AppScreen()
                }
            }
        }
    }
}

@Composable
private fun AppScreen() {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }

    var showClock by remember { mutableStateOf(prefs.showClock) }
    var showLunar by remember { mutableStateOf(prefs.showLunar) }
    var showWeather by remember { mutableStateOf(prefs.showWeather) }
    var showEvents by remember { mutableStateOf(prefs.showEvents) }
    var showHealth by remember { mutableStateOf(prefs.showHealth) }
    var rightMode by remember { mutableIntStateOf(prefs.rightCardMode) }
    var blogToken by remember { mutableStateOf(prefs.blogToken) }
    var blogStats by remember { mutableStateOf(prefs.blogStats) }
    var showQr by remember { mutableStateOf(prefs.showQr) }
    var showLogo by remember { mutableStateOf(prefs.showLogo) }
    var transparency by remember { mutableFloatStateOf(prefs.transparency.toFloat()) }
    var bgIdx by remember { mutableIntStateOf(prefs.bgColorIdx) }
    var textIdx by remember { mutableIntStateOf(prefs.textColorIdx) }
    var textScale by remember { mutableFloatStateOf(prefs.textScalePct.toFloat()) }
    var qrScale by remember { mutableFloatStateOf(prefs.qrScalePct.toFloat()) }
    var healthW by remember { mutableFloatStateOf(prefs.healthWPct.toFloat()) }
    var healthH by remember { mutableFloatStateOf(prefs.healthHDp.toFloat()) }
    var eventsW by remember { mutableFloatStateOf(prefs.eventsWPct.toFloat()) }
    var eventsH by remember { mutableFloatStateOf(prefs.eventsHDp.toFloat()) }
    var weatherW by remember { mutableFloatStateOf(prefs.weatherWPct.toFloat()) }
    var weatherH by remember { mutableFloatStateOf(prefs.weatherHDp.toFloat()) }
    var rightW by remember { mutableFloatStateOf(prefs.rightWPct.toFloat()) }
    var rightH by remember { mutableFloatStateOf(prefs.rightHDp.toFloat()) }
    var qrFloat by remember { mutableStateOf(prefs.qrFloat) }
    var qrOffY by remember { mutableFloatStateOf(prefs.qrOffY.toFloat()) }
    var qrOffX by remember { mutableFloatStateOf(prefs.qrOffX.toFloat()) }
    var padVal by remember { mutableFloatStateOf(prefs.padDp.toFloat()) }
    var cornerVal by remember { mutableFloatStateOf(prefs.cornerDp.toFloat()) }
    var stretch by remember { mutableStateOf(prefs.stretch) }
    var qrMode by remember { mutableStateOf(prefs.qrMode) }
    var bankBin by remember { mutableStateOf(prefs.bankBin) }
    var accountNo by remember { mutableStateOf(prefs.accountNo) }
    var accountName by remember { mutableStateOf(prefs.accountName) }
    var qrAmount by remember { mutableStateOf(prefs.qrAmount) }
    var qrNote by remember { mutableStateOf(prefs.qrNote) }
    var qrFreeText by remember { mutableStateOf(prefs.qrFreeText) }
    var events by remember { mutableStateOf(prefs.events()) }
    var showAddEvent by remember { mutableStateOf(false) }

    fun refresh() = WidgetUpdater.refreshAll(context)
    fun saveTextFields() {
        prefs.bankBin = bankBin
        prefs.accountNo = accountNo
        prefs.accountName = accountName
        prefs.qrAmount = qrAmount
        prefs.qrNote = qrNote
        prefs.qrFreeText = qrFreeText
    }

    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars).verticalScroll(rememberScrollState())) {
        // ---- Đầu trang: icon app = logo blog trong suốt ----
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(OrangeLight, Orange)))
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFF7EA)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.badge),
                        contentDescription = "Logo Giang.Pro.VN",
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Widget của Giảng", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Giang.Pro.VN · Android 16", color = Color.White.copy(alpha = 0.92f), fontSize = 11.sp)
                }
            }
        }

        Column(modifier = Modifier.padding(13.dp)) {
            // ---- Xem trước trực tiếp ----
            SectionTitle(Icons.Filled.Visibility, "XEM TRƯỚC — SỬA LÀ ĐỔI THEO NGAY")
            Spacer(Modifier.height(6.dp))
            WidgetPreview(
                showClock = showClock, showLunar = showLunar, showWeather = showWeather,
                showEvents = showEvents, showHealth = showHealth, showQr = showQr, showLogo = showLogo,
                transparency = transparency, bgIdx = bgIdx, textIdx = textIdx,
                qrMode = qrMode, bankBin = bankBin, accountNo = accountNo,
                accountName = accountName, qrAmount = qrAmount, qrNote = qrNote,
                qrFreeText = qrFreeText, events = events, weather = prefs.weather,
                textScalePct = textScale, qrScalePct = qrScale,
                padDp = padVal.toInt(), cornerDp = cornerVal.toInt(), stretch = stretch,
                rightMode = rightMode, blogStats = blogStats,
                qrFloat = qrFloat, qrOffY = qrOffY.toInt(), qrOffX = qrOffX.toInt(),
                healthW = healthW, healthH = healthH, eventsW = eventsW, eventsH = eventsH,
                weatherW = weatherW, weatherH = weatherH, rightW = rightW, rightH = rightH
            )

            // ---- Mục hiển thị ----
            Spacer(Modifier.height(14.dp))
            SectionTitle(Icons.Filled.Apps, "MỤC HIỂN THỊ")
            Spacer(Modifier.height(6.dp))
            SectionCard {
                SwitchRow(Icons.Filled.AccessTime, "Giờ & ngày dương", showClock) { showClock = it; prefs.showClock = it; refresh() }
                DividerSoft()
                SwitchRow(Icons.Filled.CalendarMonth, "Ngày âm · can chi", showLunar) { showLunar = it; prefs.showLunar = it; refresh() }
                DividerSoft()
                SwitchRow(Icons.Filled.Cloud, "Thời tiết Đại Từ", showWeather) { showWeather = it; prefs.showWeather = it; refresh() }
                DividerSoft()
                SwitchRow(Icons.Filled.Star, "Sự kiện đếm ngược", showEvents) { showEvents = it; prefs.showEvents = it; refresh() }
                DividerSoft()
                SwitchRow(Icons.Filled.Favorite, "Sức khỏe thiết bị (pin · RAM · bộ nhớ)", showHealth) { showHealth = it; prefs.showHealth = it; refresh() }
                DividerSoft()
                SwitchRow(Icons.Filled.QrCode2, "Mã QR chuyển tiền", showQr) { showQr = it; prefs.showQr = it; refresh() }
                DividerSoft()
                SwitchRow(Icons.Filled.Image, "Logo blog trong suốt", showLogo) { showLogo = it; prefs.showLogo = it; refresh() }
            }

            // ---- Nền & màu chữ ----
            Spacer(Modifier.height(14.dp))
            SectionTitle(Icons.Filled.Palette, "NỀN & MÀU CHỮ")
            Spacer(Modifier.height(6.dp))
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Opacity, null, tint = Orange, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(9.dp))
                    Text("Độ trong suốt nền", fontSize = 13.5.sp, color = BrownText, modifier = Modifier.weight(1f))
                    Text("${transparency.toInt()}%", fontSize = 13.sp, color = MutedText, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = transparency,
                    onValueChange = { transparency = it },
                    onValueChangeFinished = { prefs.transparency = transparency.toInt(); refresh() },
                    valueRange = 0f..90f,
                    steps = 17,
                    colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                )
                ColorRow("Màu nền", Prefs.BG_COLORS, bgIdx) { bgIdx = it; prefs.bgColorIdx = it; refresh() }
                Spacer(Modifier.height(8.dp))
                ColorRow("Màu chữ", Prefs.TEXT_COLORS, textIdx) { textIdx = it; prefs.textColorIdx = it; refresh() }
            }

            // ---- Thẻ thông tin góc phải (v1.2) ----
            Spacer(Modifier.height(14.dp))
            SectionTitle(Icons.Filled.Apps, "THẺ THÔNG TIN GÓC PHẢI")
            Spacer(Modifier.height(6.dp))
            SectionCard {
                listOf(
                    Triple(0, Icons.Filled.Schedule, "Giờ hoàng đạo hôm nay"),
                    Triple(1, Icons.Filled.DarkMode, "Rằm & Mùng 1 sắp tới"),
                    Triple(2, Icons.Filled.Storage, "Blog & VPS (số liệu trực tiếp)")
                ).forEach { (mode, icon, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = rightMode == mode, onClick = {
                            rightMode = mode; prefs.rightCardMode = mode; refresh()
                        })
                        Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp), tint = Orange)
                        Spacer(Modifier.width(8.dp))
                        Text(label, fontSize = 14.sp)
                    }
                }
                if (rightMode == 2) {
                    OutlinedTextField(
                        value = blogToken,
                        onValueChange = { blogToken = it; prefs.blogToken = it },
                        label = { Text("Mã bí mật trang /app") },
                        leadingIcon = { Icon(Icons.Filled.Storage, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Mã này chỉ lưu trong máy của bro, không đưa lên mạng. Đây là mã bí mật của trang giang.pro.vn/app — nếu không nhớ, hỏi Dash.",
                        fontSize = 12.sp, color = MutedText
                    )
                    OutlinedButton(onClick = {
                        kotlin.concurrent.thread {
                            val fresh = BlogStats.fetch(prefs.blogToken)
                            if (fresh != null) {
                                prefs.blogStats = fresh
                                blogStats = fresh
                            }
                            refresh()
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Tải số liệu blog ngay")
                    }
                }
            }

            // ---- Kích thước & khung ----
            Spacer(Modifier.height(14.dp))
            SectionTitle(Icons.Filled.CropSquare, "KÍCH THƯỚC & KHUNG")
            Spacer(Modifier.height(6.dp))
            SectionCard {
                SliderRow(Icons.Filled.FormatSize, "Cỡ chữ", textScale, 80f..200f, 23, "%") {
                    textScale = it
                }
                Slider(
                    value = textScale, onValueChange = { textScale = it },
                    onValueChangeFinished = { prefs.textScalePct = textScale.toInt(); refresh() },
                    valueRange = 80f..200f, steps = 23,
                    colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                )
                SliderRow(Icons.Filled.QrCode2, "Cỡ mã QR", qrScale, 70f..150f, 15, "%") {
                    qrScale = it
                }
                Slider(
                    value = qrScale, onValueChange = { qrScale = it },
                    onValueChangeFinished = { prefs.qrScalePct = qrScale.toInt(); refresh() },
                    valueRange = 70f..150f, steps = 15,
                    colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                )
                SliderRow(Icons.Filled.CropSquare, "Đệm viền (khoảng trống trong)", padVal, 4f..24f, 19, "") {
                    padVal = it
                }
                Slider(
                    value = padVal, onValueChange = { padVal = it },
                    onValueChangeFinished = { prefs.padDp = padVal.toInt(); refresh() },
                    valueRange = 4f..24f, steps = 19,
                    colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                )
                SliderRow(Icons.Filled.RoundedCorner, "Độ cong góc widget", cornerVal, 8f..48f, 19, "") {
                    cornerVal = it
                }
                Slider(
                    value = cornerVal, onValueChange = { cornerVal = it },
                    onValueChangeFinished = { prefs.cornerDp = cornerVal.toInt(); refresh() },
                    valueRange = 8f..48f, steps = 19,
                    colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                )
                DividerSoft()
                SwitchRow(Icons.Filled.OpenInFull, "Giãn nội dung đầy chiều cao", stretch) { stretch = it; prefs.stretch = it; refresh() }
            }

            // ---- Kích thước 4 thẻ ----
            Spacer(Modifier.height(14.dp))
            SectionTitle(Icons.Filled.AspectRatio, "KÍCH THƯỚC 4 THẺ")
            Spacer(Modifier.height(6.dp))
            SectionCard {
                SliderRow(Icons.Filled.SwapHoriz, "Thẻ sức khỏe — Rộng", healthW, 70f..100f, 5, "%") { healthW = it }
                Slider(
                    value = healthW, onValueChange = { healthW = it },
                    onValueChangeFinished = { prefs.healthWPct = healthW.toInt(); refresh() },
                    valueRange = 70f..100f, steps = 5,
                    colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                )
                SliderRow(Icons.Filled.SwapVert, "Thẻ sức khỏe — Dài", healthH, 0f..18f, 17, "") { healthH = it }
                Slider(
                    value = healthH, onValueChange = { healthH = it },
                    onValueChangeFinished = { prefs.healthHDp = healthH.toInt(); refresh() },
                    valueRange = 0f..18f, steps = 17,
                    colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                )
                SliderRow(Icons.Filled.SwapHoriz, "Thẻ sự kiện — Rộng", eventsW, 70f..100f, 5, "%") { eventsW = it }
                Slider(
                    value = eventsW, onValueChange = { eventsW = it },
                    onValueChangeFinished = { prefs.eventsWPct = eventsW.toInt(); refresh() },
                    valueRange = 70f..100f, steps = 5,
                    colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                )
                SliderRow(Icons.Filled.SwapVert, "Thẻ sự kiện — Dài", eventsH, 0f..18f, 17, "") { eventsH = it }
                Slider(
                    value = eventsH, onValueChange = { eventsH = it },
                    onValueChangeFinished = { prefs.eventsHDp = eventsH.toInt(); refresh() },
                    valueRange = 0f..18f, steps = 17,
                    colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                )
                SliderRow(Icons.Filled.SwapHoriz, "Thẻ thời tiết — Rộng", weatherW, 70f..100f, 5, "%") { weatherW = it }
                Slider(
                    value = weatherW, onValueChange = { weatherW = it },
                    onValueChangeFinished = { prefs.weatherWPct = weatherW.toInt(); refresh() },
                    valueRange = 70f..100f, steps = 5,
                    colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                )
                SliderRow(Icons.Filled.SwapVert, "Thẻ thời tiết — Dài", weatherH, 0f..18f, 17, "") { weatherH = it }
                Slider(
                    value = weatherH, onValueChange = { weatherH = it },
                    onValueChangeFinished = { prefs.weatherHDp = weatherH.toInt(); refresh() },
                    valueRange = 0f..18f, steps = 17,
                    colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                )
                SliderRow(Icons.Filled.SwapHoriz, "Thẻ góc phải — Rộng", rightW, 70f..100f, 5, "%") { rightW = it }
                Slider(
                    value = rightW, onValueChange = { rightW = it },
                    onValueChangeFinished = { prefs.rightWPct = rightW.toInt(); refresh() },
                    valueRange = 70f..100f, steps = 5,
                    colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                )
                SliderRow(Icons.Filled.SwapVert, "Thẻ góc phải — Dài", rightH, 0f..18f, 17, "") { rightH = it }
                Slider(
                    value = rightH, onValueChange = { rightH = it },
                    onValueChangeFinished = { prefs.rightHDp = rightH.toInt(); refresh() },
                    valueRange = 0f..18f, steps = 17,
                    colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                )
            }

            // ---- Mã QR ----
            Spacer(Modifier.height(14.dp))
            SectionTitle(Icons.Filled.QrCode2, "MÃ QR CHUYỂN TIỀN")
            Spacer(Modifier.height(6.dp))
            SectionCard {
                SwitchRow(Icons.Filled.Layers, "QR nổi tự do (lớp trên cùng)", qrFloat) { qrFloat = it; prefs.qrFloat = it; refresh() }
                if (qrFloat) {
                    SliderRow(Icons.Filled.South, "Dịch QR xuống", qrOffY, 0f..200f, 39, "") { qrOffY = it }
                    Slider(
                        value = qrOffY, onValueChange = { qrOffY = it },
                        onValueChangeFinished = { prefs.qrOffY = qrOffY.toInt(); refresh() },
                        valueRange = 0f..200f, steps = 39,
                        colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                    )
                    SliderRow(Icons.Filled.West, "Dịch QR vào trong", qrOffX, 0f..160f, 31, "") { qrOffX = it }
                    Slider(
                        value = qrOffX, onValueChange = { qrOffX = it },
                        onValueChangeFinished = { prefs.qrOffX = qrOffX.toInt(); refresh() },
                        valueRange = 0f..160f, steps = 31,
                        colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                    )
                }
                DividerSoft()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = qrMode == "vietqr", onClick = { qrMode = "vietqr"; prefs.qrMode = "vietqr"; refresh() })
                    Text("VietQR từ tài khoản", fontSize = 13.5.sp, color = BrownText)
                    RadioButton(selected = qrMode == "free", onClick = { qrMode = "free"; prefs.qrMode = "free"; refresh() })
                    Text("Nội dung tự do", fontSize = 13.5.sp, color = BrownText)
                }
                if (qrMode == "vietqr") {
                    BankDropdown(bankBin) { bin, name ->
                        bankBin = bin; prefs.bankBin = bin; prefs.bankName = name; refresh()
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = accountNo, onValueChange = { accountNo = it.filter { c -> c.isDigit() } },
                        label = { Text("Số tài khoản") }, leadingIcon = { Icon(Icons.Filled.AccountBalance, null) },
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = accountName, onValueChange = { accountName = it },
                        label = { Text("Tên chủ tài khoản") }, leadingIcon = { Icon(Icons.Filled.Person, null) },
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = qrAmount, onValueChange = { qrAmount = it.filter { c -> c.isDigit() } },
                        label = { Text("Số tiền cố định (không bắt buộc)") }, leadingIcon = { Icon(Icons.Filled.AttachMoney, null) },
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = qrNote, onValueChange = { qrNote = it },
                        label = { Text("Nội dung chuyển khoản (không bắt buộc)") }, leadingIcon = { Icon(Icons.Filled.Notes, null) },
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "App tự tạo mã VietQR chuẩn Napas từ số tài khoản — người nhận mở app ngân hàng quét là chuyển được.",
                        fontSize = 11.5.sp, color = MutedText, modifier = Modifier.padding(top = 8.dp)
                    )
                } else {
                    OutlinedTextField(
                        value = qrFreeText, onValueChange = { qrFreeText = it },
                        label = { Text("Nội dung mã QR (link, chữ…)") }, leadingIcon = { Icon(Icons.Filled.TextFields, null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // ---- Sự kiện ----
            Spacer(Modifier.height(14.dp))
            SectionTitle(Icons.Filled.Event, "SỰ KIỆN CỦA BRO")
            Spacer(Modifier.height(6.dp))
            SectionCard {
                events.forEachIndexed { i, e ->
                    if (i > 0) DividerSoft()
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                        Icon(Icons.Filled.Star, null, tint = Orange, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(9.dp))
                        Text(e.name, fontSize = 13.5.sp, color = BrownText, modifier = Modifier.weight(1f))
                        Text("%02d/%02d".format(e.day, e.month), fontSize = 13.sp, color = BrownText, fontWeight = FontWeight.Bold)
                        IconButton(onClick = {
                            events = events.toMutableList().also { it.removeAt(i) }
                            prefs.saveEvents(events); refresh()
                        }) { Icon(Icons.Filled.Delete, "Xóa", tint = MutedText, modifier = Modifier.size(19.dp)) }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showAddEvent = true }.padding(vertical = 8.dp)
                ) {
                    Icon(Icons.Filled.Add, null, tint = Orange, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Thêm sự kiện…", fontSize = 13.5.sp, color = Orange, fontWeight = FontWeight.Bold)
                }
                Text("Sự kiện tự lặp lại hằng năm theo ngày/tháng.", fontSize = 11.5.sp, color = MutedText)
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    saveTextFields(); refresh()
                    Toast.makeText(context, "Đã cập nhật widget", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Orange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Filled.Refresh, null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Lưu & cập nhật widget ngay", fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                "Thêm widget ra màn hình chính: nhấn giữ chỗ trống → Widget → \"Widget của Giảng\" (bản đầy đủ hoặc bản gọn).",
                fontSize = 11.5.sp, color = MutedText,
                modifier = Modifier.padding(top = 9.dp, bottom = 16.dp)
            )
        }
    }

    if (showAddEvent) {
        AddEventDialog(
            onDismiss = { showAddEvent = false },
            onAdd = { name, d, m ->
                events = events + WidgetEvent(name, d, m)
                prefs.saveEvents(events); refresh()
                showAddEvent = false
            }
        )
    }
}

@Composable
private fun SectionTitle(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Orange, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFA05A12), letterSpacing = 0.8.sp)
    }
}

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardBg,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) { content() }
    }
}

@Composable
private fun DividerSoft() {
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(CardBorder.copy(alpha = 0.7f)))
}

@Composable
private fun SwitchRow(icon: ImageVector, label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
        Icon(icon, null, tint = Orange, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(9.dp))
        Text(label, fontSize = 13.5.sp, color = BrownText, modifier = Modifier.weight(1f))
        Switch(
            checked = checked, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Orange, checkedThumbColor = Color.White)
        )
    }
}

@Composable
private fun SliderRow(icon: ImageVector, label: String, value: Float, range: ClosedFloatingPointRange<Float>, steps: Int, suffix: String, onChange: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
        Icon(icon, null, tint = Orange, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(9.dp))
        Text(label, fontSize = 13.5.sp, color = BrownText, modifier = Modifier.weight(1f))
        Text("${value.toInt()}$suffix", fontSize = 13.sp, color = MutedText, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ColorRow(label: String, colors: IntArray, selected: Int, onPick: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 13.sp, color = BrownText, modifier = Modifier.weight(1f))
        colors.forEachIndexed { i, rgb ->
            Box(
                modifier = Modifier.padding(start = 7.dp).size(24.dp).clip(CircleShape)
                    .background(opaque(rgb))
                    .border(
                        if (i == selected) 2.5.dp else 1.dp,
                        if (i == selected) Orange else CardBorder,
                        CircleShape
                    )
                    .clickable { onPick(i) }
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun BankDropdown(selectedBin: String, onPick: (String, String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selected = VietQR.BANKS.firstOrNull { it.bin == selectedBin }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected?.let { "${it.name} (${it.bin})" } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Ngân hàng") },
            leadingIcon = { Icon(Icons.Filled.AccountBalance, null) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            placeholder = { Text("— Chọn ngân hàng —") },
            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            VietQR.BANKS.forEach { bank ->
                DropdownMenuItem(
                    text = { Text("${bank.name} (${bank.bin})") },
                    onClick = { onPick(bank.bin, bank.name); expanded = false }
                )
            }
        }
    }
}

@Composable
private fun AddEventDialog(onDismiss: () -> Unit, onAdd: (String, Int, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var day by remember { mutableStateOf("") }
    var month by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm sự kiện") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Tên sự kiện") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row {
                    OutlinedTextField(
                        value = day, onValueChange = { day = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Ngày") }, singleLine = true, modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = month, onValueChange = { month = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Tháng") }, singleLine = true, modifier = Modifier.weight(1f)
                    )
                }
                if (error.isNotEmpty()) {
                    Text(error, color = Color(0xFFC62828), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val d = day.toIntOrNull()
                val m = month.toIntOrNull()
                when {
                    name.isBlank() -> error = "Chưa nhập tên sự kiện"
                    d == null || m == null || d !in 1..31 || m !in 1..12 -> error = "Ngày/tháng chưa đúng"
                    else -> onAdd(name.trim(), d, m)
                }
            }) { Text("Thêm", color = Orange, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy", color = MutedText) } }
    )
}

/** Khung xem trước trong app — vẽ lại widget theo đúng cài đặt hiện tại. */
@Composable
private fun WidgetPreview(
    showClock: Boolean, showLunar: Boolean, showWeather: Boolean,
    showEvents: Boolean, showHealth: Boolean, showQr: Boolean, showLogo: Boolean,
    transparency: Float, bgIdx: Int, textIdx: Int,
    qrMode: String, bankBin: String, accountNo: String,
    accountName: String, qrAmount: String, qrNote: String,
    qrFreeText: String, events: List<WidgetEvent>, weather: Weather.Data?,
    textScalePct: Float, qrScalePct: Float, padDp: Int, cornerDp: Int, stretch: Boolean,
    rightMode: Int, blogStats: BlogStats.Data?,
    qrFloat: Boolean, qrOffY: Int, qrOffX: Int,
    healthW: Float, healthH: Float, eventsW: Float, eventsH: Float,
    weatherW: Float, weatherH: Float, rightW: Float, rightH: Float
) {
    val tsf = textScalePct / 100f
    val previewCtx = LocalContext.current
    val health = remember { DeviceHealth.read(previewCtx) }
    var clock by remember { mutableStateOf("--:--") }
    LaunchedEffect(Unit) {
        while (true) {
            clock = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            delay(1000)
        }
    }
    val today = LocalDate.now()
    val lunar = remember(today) { Lunar.solarToLunar(today.dayOfMonth, today.monthValue, today.year) }
    val dateStr = remember(today) {
        SimpleDateFormat("EEEE, dd 'tháng' MM, yyyy", Locale("vi", "VN")).format(Date())
            .replaceFirstChar { it.uppercase() }
    }
    val textColor = opaque(Prefs.TEXT_COLORS[textIdx])
    val qrContent = remember(qrMode, bankBin, accountNo, qrAmount, qrNote, qrFreeText) {
        if (qrMode == "vietqr" && bankBin.isNotBlank() && accountNo.isNotBlank()) {
            VietQR.buildPayload(bankBin, accountNo, qrAmount, qrNote)
        } else if (qrMode == "free" && qrFreeText.isNotBlank()) qrFreeText.trim()
        else "https://giang.pro.vn"
    }
    val qrImage = remember(qrContent) { VietQR.qrBitmap(qrContent, 320).asImageBitmap() }
    val sortedInfos = remember(events, today) {
        events.map { e ->
            var next = try { LocalDate.of(today.year, e.month, e.day) } catch (ex: Exception) { LocalDate.of(today.year, e.month, 28) }
            if (next.isBefore(today)) next = next.plusYears(1)
            Triple(e, java.time.temporal.ChronoUnit.DAYS.between(today, next), next)
        }.sortedBy { it.second }.take(2)
    }
    val rightPreview = remember(today, rightMode, blogStats) {
        when (rightMode) {
            1 -> {
                val (d1, m1) = Lunar.nextLunarDay(today, 1)
                val (d15, m15) = Lunar.nextLunarDay(today, 15)
                val days1 = java.time.temporal.ChronoUnit.DAYS.between(today, d1)
                val days15 = java.time.temporal.ChronoUnit.DAYS.between(today, d15)
                Triple(
                    "NGÀY ÂM SẮP TỚI",
                    if (days1 == 0L) "Hôm nay · Mùng 1 tháng $m1" else "Mùng 1 tháng $m1 · còn $days1 ngày",
                    if (days15 == 0L) "Hôm nay · Rằm tháng $m15" else "Rằm tháng $m15 · còn $days15 ngày"
                )
            }
            2 -> Triple(
                "BLOG & VPS",
                if (blogStats != null) "Hôm nay: ${blogStats.viewsToday} lượt xem · ${blogStats.visitorsToday} khách" else "Hôm nay: 128 lượt xem · 41 khách (mẫu)",
                if (blogStats != null) "RAM ${blogStats.ramPct}% · Ổ đĩa ${blogStats.diskPct}% · Đang chạy" else "Nhập mã /app để xem số liệu thật"
            )
            else -> {
                val good = Lunar.hoangDaoHours(Lunar.dayChiIndex(today.dayOfMonth, today.monthValue, today.year))
                val curChi = Lunar.hourChi(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY))
                Triple(
                    "GIỜ HOÀNG ĐẠO HÔM NAY",
                    good.joinToString(" · "),
                    if (curChi in good) "Đang giờ $curChi — giờ tốt" else "Đang giờ $curChi — giờ thường"
                )
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF7E97C4), Color(0xFF4A5F8F), Color(0xFF22335C))))
            .padding(9.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(360.dp).clip(RoundedCornerShape(cornerDp.dp))
                .background(opaque(Prefs.BG_COLORS[bgIdx]).copy(alpha = (100f - transparency) / 100f))
                .border(1.dp, textColor.copy(alpha = 0.25f), RoundedCornerShape(cornerDp.dp))
                .padding(padDp.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.avatar), contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(26.dp).clip(CircleShape).border(1.5.dp, Color(0xFFFFC46B), CircleShape)
                    )
                    Spacer(Modifier.width(7.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hoàng Văn Giảng", color = textColor, fontSize = (12 * tsf).sp, fontWeight = FontWeight.ExtraBold)
                        Text("Thợ bánh mì · Đại Từ, Thái Nguyên", color = textColor.copy(alpha = 0.75f), fontSize = 9.5.sp)
                    }
                    if (showLogo) {
                        Image(painter = painterResource(R.drawable.badge), contentDescription = null, modifier = Modifier.size(23.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row {
                    Column(modifier = Modifier.weight(1f)) {
                        if (showClock) {
                            Text(clock, color = textColor, fontSize = (32 * tsf).sp, fontWeight = FontWeight.ExtraBold)
                            Text(dateStr, color = textColor, fontSize = (11 * tsf).sp, fontWeight = FontWeight.Bold)
                        }
                        if (showLunar) {
                            Spacer(Modifier.height(5.dp))
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(99.dp))
                                    .background(Brush.horizontalGradient(listOf(Color(0xFFF5B544), Color(0xFFE07B2A))))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    "Âm lịch ${lunar.day}/${lunar.month}${if (lunar.leap) " nhuận" else ""} · ${Lunar.canChiYear(lunar.year)}",
                                    color = Color(0xFF2A1A05), fontSize = (10.5 * tsf).sp, fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                "Ngày ${Lunar.canChiDay(today.dayOfMonth, today.monthValue, today.year)} · giờ ${Lunar.hourChi(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY))}",
                                color = textColor.copy(alpha = 0.78f), fontSize = (10 * tsf).sp,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                    }
                    if (showQr && !qrFloat) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(11.dp)).background(Color.White).padding(5.dp)
                            ) {
                                Image(bitmap = qrImage, contentDescription = "QR xem trước", modifier = Modifier.size((72 * qrScalePct / 100).dp))
                            }
                            Text("Chuyển tiền", color = textColor, fontSize = (9.5 * tsf).sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 3.dp))
                            Text(
                                if (accountName.isNotBlank()) VietQR.sanitize(accountName, 25) else "HOANG VAN GIANG",
                                color = textColor.copy(alpha = 0.65f), fontSize = 7.5.sp
                            )
                        }
                    }
                }
                if (stretch) {
                    Spacer(Modifier.weight(1f))
                }
                if (showHealth) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = ((100 - healthW) * 1.6f).dp).clip(RoundedCornerShape(12.dp))
                            .background(textColor.copy(alpha = 0.13f)).padding(horizontal = 8.dp, vertical = (8 + healthH).dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFFE07B2A))
                                Spacer(Modifier.width(5.dp))
                                Text("SỨC KHỎE THIẾT BỊ", color = textColor, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            listOf(
                                Triple("Pin", DeviceHealth.battText(health), health.battPct),
                                Triple("RAM", health.ramText, health.ramUsedPct),
                                Triple("Bộ nhớ trong", health.storText, health.storUsedPct)
                            ).forEach { (label, value, pct) ->
                                Row(modifier = Modifier.padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(label, color = textColor, fontSize = (10.5 * tsf).sp, modifier = Modifier.weight(1f))
                                    Text(value, color = textColor.copy(alpha = 0.85f), fontSize = (10.5 * tsf).sp)
                                }
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(top = 3.dp).height(4.dp)
                                        .clip(RoundedCornerShape(99.dp)).background(textColor.copy(alpha = 0.18f))
                                ) {
                                    Box(modifier = Modifier.fillMaxWidth(pct / 100f).height(4.dp).background(Color(0xFFF08A24)))
                                }
                            }
                        }
                    }
                }
                if (showEvents && sortedInfos.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = ((100 - eventsW) * 1.6f).dp).clip(RoundedCornerShape(12.dp))
                            .background(textColor.copy(alpha = 0.13f)).padding(horizontal = 8.dp, vertical = (8 + eventsH).dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFFE07B2A))
                                Spacer(Modifier.width(5.dp))
                                Text("SỰ KIỆN SẮP TỚI", color = textColor, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            sortedInfos.forEach { (e, d, next) ->
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 5.dp)) {
                                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(11.dp), tint = Color(0xFFE07B2A))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        "${e.name} · ${"%02d".format(next.dayOfMonth)}/${"%02d".format(next.monthValue)}",
                                        color = textColor, fontSize = (10.5 * tsf).sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f), maxLines = 1
                                    )
                                    Text(if (d == 0L) "Hôm nay!" else "còn $d ngày", color = Color(0xFFB25F0E), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(top = 3.dp).height(4.dp)
                                        .clip(RoundedCornerShape(99.dp)).background(textColor.copy(alpha = 0.18f))
                                ) {
                                    val frac = (1f - (d.coerceAtMost(365) / 365f)).coerceIn(0.02f, 1f)
                                    Box(
                                        modifier = Modifier.fillMaxWidth(frac).height(4.dp)
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(Brush.horizontalGradient(listOf(Color(0xFFF5B544), Color(0xFFE07B2A))))
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    if (showWeather) {
                        Box(
                            modifier = Modifier.weight(1f).padding(horizontal = ((100 - weatherW) * 0.8f).dp).clip(RoundedCornerShape(12.dp))
                                .background(textColor.copy(alpha = 0.13f)).padding(horizontal = 8.dp, vertical = (8 + weatherH).dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Cloud, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFFE07B2A))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        if (weather != null) "${weather.tempNow}°C · ${Weather.codeText(weather.code)}" else "18°C · Trời quang",
                                        color = textColor, fontSize = (12 * tsf).sp, fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    if (weather != null) "Đại Từ · Ẩm ${weather.humidity}% · Mai ${weather.tomorrowMin}–${weather.tomorrowMax}°" else "Đại Từ · số mẫu trong bản xem trước",
                                    color = textColor.copy(alpha = 0.7f), fontSize = 9.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier.weight(1f).padding(horizontal = ((100 - rightW) * 0.8f).dp).clip(RoundedCornerShape(12.dp))
                            .background(textColor.copy(alpha = 0.13f)).padding(horizontal = 8.dp, vertical = (8 + rightH).dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    when (rightMode) { 1 -> Icons.Filled.DarkMode; 2 -> Icons.Filled.Storage; else -> Icons.Filled.Schedule },
                                    contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFFE07B2A)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(rightPreview.first, color = textColor, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                Icon(
                                    when (rightMode) { 1 -> Icons.Filled.CalendarMonth; 2 -> Icons.Filled.Visibility; else -> Icons.Filled.Star },
                                    contentDescription = null, modifier = Modifier.size(11.dp), tint = Color(0xFFE07B2A)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(rightPreview.second, color = textColor, fontSize = (10.5 * tsf).sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                                Icon(
                                    when (rightMode) { 1 -> Icons.Filled.CalendarMonth; 2 -> Icons.Filled.Memory; else -> Icons.Filled.Schedule },
                                    contentDescription = null, modifier = Modifier.size(11.dp), tint = Color(0xFFE07B2A)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(rightPreview.third, color = textColor.copy(alpha = 0.7f), fontSize = 9.sp, maxLines = 1)
                            }
                        }
                    }
                }
                if (showLogo) {
                    val dotColor = when {
                        blogStats == null -> Color(0xFFF08A24)
                        System.currentTimeMillis() - blogStats.fetchedAt < 70 * 60 * 1000L -> Color(0xFF3E9B4F)
                        else -> Color(0xFFD64541)
                    }
                    Row(modifier = Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("●", color = dotColor, fontSize = 9.5.sp)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Blog Giang.Pro.VN — kỹ thuật làm bánh mì, bài mới mỗi ngày",
                            color = textColor.copy(alpha = 0.8f), fontSize = 9.5.sp
                        )
                    }
                }
            }
        }
        if (showQr && qrFloat) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = (9 + qrOffY).dp, end = (9 + qrOffX).dp)
            ) {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(11.dp)).background(Color.White).padding(5.dp)
                ) {
                    Image(bitmap = qrImage, contentDescription = "QR xem trước", modifier = Modifier.size((72 * qrScalePct / 100).dp))
                }
                Text("Chuyển tiền", color = textColor, fontSize = (9.5 * tsf).sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 3.dp))
                Text(
                    if (accountName.isNotBlank()) VietQR.sanitize(accountName, 25) else "HOANG VAN GIANG",
                    color = textColor.copy(alpha = 0.65f), fontSize = 7.5.sp
                )
            }
        }
    }
}
