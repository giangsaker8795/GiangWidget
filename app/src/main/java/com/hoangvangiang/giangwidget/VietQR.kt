package com.hoangvangiang.giangwidget

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import java.text.Normalizer

data class Bank(val name: String, val bin: String)

/** Tạo mã VietQR (chuẩn Napas/EMV) + vẽ bitmap QR bằng ZXing. */
object VietQR {
    val BANKS = listOf(
        Bank("Vietcombank", "970436"),
        Bank("VietinBank", "970415"),
        Bank("BIDV", "970418"),
        Bank("Agribank", "970405"),
        Bank("Techcombank", "970407"),
        Bank("MB Bank", "970422"),
        Bank("ACB", "970416"),
        Bank("VPBank", "970432"),
        Bank("TPBank", "970423"),
        Bank("Sacombank", "970403"),
        Bank("HDBank", "970437"),
        Bank("SHB", "970443"),
        Bank("VIB", "970441"),
        Bank("SeABank", "970440"),
        Bank("OCB", "970448"),
        Bank("MSB", "970426"),
        Bank("Nam A Bank", "970428"),
        Bank("PVcomBank", "970412"),
        Bank("VietBank", "970433"),
        Bank("Bac A Bank", "970409"),
        Bank("Woori Bank", "970457"),
        Bank("Timo / BVBank", "970454")
    )

    private fun tlv(id: String, value: String): String =
        id + value.length.toString().padStart(2, '0') + value

    /** Bỏ dấu tiếng Việt + ký tự lạ cho các trường EMV. */
    fun sanitize(s: String, max: Int): String {
        val cleaned = try {
            Normalizer.normalize(s, Normalizer.Form.NFD)
                .replace(Regex("\\p{Mn}+"), "")
                .replace('Đ', 'D').replace('đ', 'd')
        } catch (e: Exception) {
            s
        }
        val n = cleaned
            .replace(Regex("[^A-Za-z0-9 ]"), " ")
            .replace(Regex(" +"), " ")
            .trim()
            .uppercase()
        return if (n.length > max) n.substring(0, max) else n
    }

    fun buildPayload(bin: String, account: String, amount: String, note: String): String {
        val beneficiary = tlv("00", bin) + tlv("01", account)
        val merchantInfo = tlv("00", "A000000727") + tlv("01", beneficiary) + tlv("02", "QRIBFTTA")
        val sb = StringBuilder()
        sb.append(tlv("00", "01"))
        sb.append(tlv("01", if (amount.isNotBlank()) "12" else "11"))
        sb.append(tlv("38", merchantInfo))
        sb.append(tlv("53", "704"))
        if (amount.isNotBlank()) sb.append(tlv("54", amount.filter { it.isDigit() }))
        sb.append(tlv("58", "VN"))
        if (note.isNotBlank()) {
            val clean = sanitize(note, 25)
            if (clean.isNotBlank()) sb.append(tlv("62", tlv("08", clean)))
        }
        sb.append("6304")
        sb.append(crc16(sb.toString()))
        return sb.toString()
    }

    private fun crc16(data: String): String {
        var crc = 0xFFFF
        for (ch in data) {
            crc = crc xor (ch.code shl 8)
            repeat(8) {
                crc = if (crc and 0x8000 != 0) (crc shl 1) xor 0x1021 else crc shl 1
                crc = crc and 0xFFFF
            }
        }
        return crc.toString(16).uppercase().padStart(4, '0')
    }

    fun qrBitmap(content: String, size: Int = 480): Bitmap {
        val hints = mapOf(EncodeHintType.MARGIN to 1, EncodeHintType.CHARACTER_SET to "UTF-8")
        val matrix = MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bmp.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        return bmp
    }
}
