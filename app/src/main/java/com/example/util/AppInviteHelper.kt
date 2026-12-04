package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.widget.Toast
import com.example.data.model.AppReleaseCatalog
import com.example.data.model.MandiCity
import com.example.data.repository.ScrapRepository
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Generates scannable QR codes and viral WhatsApp/Share invites so shopkeepers and
 * dealers can install the app and reach Malik Mobile IC Scrap Dealers in one tap.
 */
object AppInviteHelper {

    fun resolveAppReachUrl(
        remoteDownloadUrl: String,
        preferredDealerWa: String = ScrapRepository.DEALER_WHATSAPP_1,
        shopName: String = ScrapRepository.DEALER_NAME
    ): Pair<String, Boolean> {
        val cleanHttps = AppReleaseCatalog.sanitizeHttpsUpdateUrl(remoteDownloadUrl)
        if (cleanHttps.isNotEmpty()) {
            return cleanHttps to true
        }
        val safeWa = InputSanitizer.normalizeWhatsAppNumber(
            preferredDealerWa,
            ScrapRepository.DEALER_WHATSAPP_1
        )
        val encodedText = URLEncoder.encode(
            "Assalam-o-Alaikum ${shopName.take(40)}! Please share the Malik Mobile IC Live Scrap Rates App APK / link.",
            StandardCharsets.UTF_8.name()
        )
        return "https://wa.me/$safeWa?text=$encodedText" to false
    }

    fun generateQrBitmap(
        content: String,
        sizePx: Int = 360,
        foregroundColor: Int = Color.rgb(15, 23, 42),
        backgroundColor: Int = Color.WHITE
    ): Bitmap? {
        val safeContent = content.trim()
        if (safeContent.isEmpty() || sizePx <= 0) return null
        return try {
            val hints = mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 1,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val matrix = QRCodeWriter().encode(
                safeContent,
                BarcodeFormat.QR_CODE,
                sizePx,
                sizePx,
                hints
            )
            val w = matrix.width
            val h = matrix.height
            val pixels = IntArray(w * h)
            for (y in 0 until h) {
                val offset = y * w
                for (x in 0 until w) {
                    pixels[offset + x] = if (matrix.get(x, y)) foregroundColor else backgroundColor
                }
            }
            Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, w, 0, 0, w, h)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun buildAppInviteMessage(
        shopName: String,
        city: MandiCity,
        location: String,
        appUrl: String,
        hasDirectDownloadUrl: Boolean,
        owner1Name: String,
        owner1Phone: String,
        owner2Name: String,
        owner2Phone: String,
        isUrdu: Boolean
    ): String {
        val cleanShop = shopName.ifBlank { ScrapRepository.DEALER_NAME }
        val cleanLoc = location.ifBlank { ScrapRepository.DEALER_LOCATION }
        return if (isUrdu) {
            buildString {
                append("📱 *$cleanShop* — لائیو منڈی ریٹس ایپ\n")
                append("📍 $cleanLoc (${city.cityName} منڈی)\n\n")
                append("✅ روزانہ ڈیڈ 5G/4G بورڈز، eMMC/UFS آئی سی اور سونے کے تازہ ریٹس\n")
                append("✅ 1,400+ میموری آئی سی نمبر آف لائن چیکر + کیمرہ اسکینر\n")
                append("✅ لاٹ کیلکولیٹر اور فوری بیک گراؤنڈ ریٹ الرٹس\n\n")
                if (hasDirectDownloadUrl) {
                    append("⬇️ *ایپ ڈاؤن لوڈ لنک:* $appUrl\n\n")
                } else {
                    append("⬇️ *ایپ APK حاصل کرنے کے لیے واٹس ایپ لنک:* $appUrl\n\n")
                }
                append("📞 رابطہ: $owner1Name ($owner1Phone) | $owner2Name ($owner2Phone)")
            }
        } else {
            buildString {
                append("📱 *$cleanShop* — Live Mandi Rates App\n")
                append("📍 $cleanLoc (${city.cityName} Mandi)\n\n")
                append("✅ Daily live rates for Dead 5G/4G Boards, eMCP, UFS & Gold Scrap\n")
                append("✅ 1,400+ Offline IC Decoder + Camera Chip Scanner\n")
                append("✅ Instant Lot Valuator & Automatic Rate Shift Alerts\n\n")
                if (hasDirectDownloadUrl) {
                    append("⬇️ *Download App Link:* $appUrl\n\n")
                } else {
                    append("⬇️ *Get App APK on WhatsApp:* $appUrl\n\n")
                }
                append("📞 Desk: $owner1Name ($owner1Phone) | $owner2Name ($owner2Phone)")
            }
        }
    }

    fun shareAppInvite(
        context: Context,
        message: String,
        preferWhatsApp: Boolean = false
    ) {
        val safeMessage = message.trim().take(2000)
        if (safeMessage.isEmpty()) {
            Toast.makeText(context, "Invite message is empty.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            if (preferWhatsApp) {
                val waIntent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse(
                        "https://api.whatsapp.com/send?text=" +
                            URLEncoder.encode(safeMessage, StandardCharsets.UTF_8.name())
                    )
                    if (context !is android.app.Activity) {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
                try {
                    context.startActivity(waIntent)
                    return
                } catch (_: Exception) {
                    // Fallback to generic share sheet if WhatsApp isn't installed
                }
            }

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Malik Mobile IC Scrap Rates App")
                putExtra(Intent.EXTRA_TEXT, safeMessage)
            }
            val chooser = Intent.createChooser(sendIntent, "Share Malik Mobile IC App")
            if (context !is android.app.Activity) {
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open share menu right now.", Toast.LENGTH_SHORT).show()
        }
    }
}
