package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.MandiCity
import com.example.data.model.ScrapRateItem
import com.example.data.repository.ScrapRepository
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class PosterFormat {
    WHATSAPP_STATUS,
    COMPACT_CARD
}

/**
 * Renders crisp offline PNG Daily Rate Card posters optimized for WhatsApp Status (9:16)
 * & Dealer Broadcast Groups with an embedded scannable QR code and App Link.
 */
object RateCardImageGenerator {

    fun generatePosterBitmap(
        rates: List<ScrapRateItem>,
        city: MandiCity,
        shopName: String,
        location: String,
        announcement: String,
        owner1Name: String,
        owner1Phone: String,
        owner2Name: String,
        owner2Phone: String,
        owner3Name: String,
        owner3Phone: String,
        format: PosterFormat = PosterFormat.WHATSAPP_STATUS,
        appReachUrl: String = "",
        hasDirectDownloadUrl: Boolean = false
    ): Bitmap {
        val width = 1080
        val isStatus = format == PosterFormat.WHATSAPP_STATUS
        val topItems = selectPosterItems(rates, limit = if (isStatus) 11 else 12)
        val rowHeight = if (isStatus) 96 else 78
        val footerHeight = if (isStatus) 290 else 250
        val headerAndNoticeEnd = 408
        val contentHeight = headerAndNoticeEnd + 46 + (topItems.size * rowHeight) + 28 + footerHeight + 36
        val height = if (isStatus) maxOf(1920, contentHeight) else contentHeight

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Deep emerald-obsidian slate gradient background
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(Color.rgb(6, 30, 26), Color.rgb(10, 16, 30), Color.rgb(15, 23, 42)),
                floatArrayOf(0f, 0.36f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Header banner
        val bannerRect = RectF(36f, 36f, width - 36f, 252f)
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 36f, width.toFloat(), 252f,
                Color.rgb(5, 150, 105),
                Color.rgb(4, 120, 87),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(bannerRect, 28f, 28f, bannerPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(209, 250, 229)
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val smallMutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(148, 163, 184)
            textSize = 20f
        }

        val safeShop = shopName.ifBlank { ScrapRepository.DEALER_NAME }.take(38).uppercase(Locale.US)
        canvas.drawText(safeShop, 68f, 104f, titlePaint)

        val dateStr = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault()).format(Date())
        canvas.drawText("DAILY MANDI RATE CARD • ${city.cityName.uppercase(Locale.US)}", 68f, 152f, subtitlePaint)
        canvas.drawText("Updated: $dateStr", 68f, 192f, subtitlePaint.apply { textSize = 21f })

        // Top-right badge pill inside header
        val pillRect = RectF(width - 332f, 176f, width - 64f, 224f)
        canvas.drawRoundRect(
            pillRect,
            24f,
            24f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(60, 255, 255, 255) }
        )
        canvas.drawText(
            "1,500+ IC APP FREE",
            width - 310f,
            208f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        )

        // Notice bar
        val noticeRect = RectF(36f, 274f, width - 36f, 358f)
        val noticePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(20, 32, 52)
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(16, 185, 129)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(noticeRect, 18f, 18f, noticePaint)
        canvas.drawRoundRect(noticeRect, 18f, 18f, borderPaint)

        val noticeText = announcement.ifBlank {
            "Best Pakpattan Mandi Purchase Rates for Dead 5G Boards, eMCP, UFS & Copper"
        }.take(68)
        canvas.drawText(
            noticeText,
            60f,
            324f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(250, 204, 21)
                textSize = 23f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        )

        // Column labels
        var y = 412f
        val colPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(148, 163, 184)
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("ITEM / CATEGORY", 54f, y, colPaint)
        canvas.drawText("RATE (PKR)", width - 320f, y, colPaint)
        canvas.drawText("TODAY +/-", width - 154f, y, colPaint)
        y += 24f

        val rowEvenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(18, 27, 46) }
        val rowOddPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(24, 34, 56) }
        val itemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = if (isStatus) 26f else 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val pricePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(52, 211, 153)
            textSize = if (isStatus) 28f else 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        topItems.forEachIndexed { idx, item ->
            val rTop = y
            val rBottom = y + rowHeight - 10f
            val rowRect = RectF(36f, rTop, width - 36f, rBottom)
            canvas.drawRoundRect(rowRect, 16f, 16f, if (idx % 2 == 0) rowEvenPaint else rowOddPaint)

            val label = "${item.category.iconEmoji} ${item.name.take(30)}"
            val titleBaseline = if (isStatus) rTop + 40f else rTop + 34f
            val subBaseline = if (isStatus) rTop + 68f else rTop + 58f
            val priceBaseline = if (isStatus) rTop + 52f else rTop + 44f

            canvas.drawText(label, 54f, titleBaseline, itemPaint)
            canvas.drawText(
                "${item.purityOrGrade.take(24)} • Per ${item.unit}",
                54f,
                subBaseline,
                smallMutedPaint.apply { textSize = if (isStatus) 19f else 17f }
            )

            val safePrice = InputSanitizer.safeFiniteDouble(item.pricePkr).roundToInt()
            val safeDelta = InputSanitizer.safeFiniteDouble(
                item.changePkr,
                fallback = 0.0,
                min = -10_000_000.0,
                max = 10_000_000.0
            )
            canvas.drawText(
                "Rs. ${String.format(Locale.US, "%,d", safePrice)}",
                width - 320f,
                priceBaseline,
                pricePaint
            )

            val deltaColor = when {
                safeDelta > 0 -> Color.rgb(74, 222, 128)
                safeDelta < 0 -> Color.rgb(248, 113, 113)
                else -> Color.rgb(148, 163, 184)
            }
            val deltaText = when {
                safeDelta > 0 -> "+${safeDelta.roundToInt()}"
                safeDelta < 0 -> "-${abs(safeDelta).roundToInt()}"
                else -> "Steady"
            }
            canvas.drawText(
                deltaText,
                width - 154f,
                priceBaseline,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = deltaColor
                    textSize = if (isStatus) 23f else 22f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
            )
            y += rowHeight
        }

        // Bottom Brand + QR Code Reach Card (pinned to bottom on 9:16 Status for balanced layout)
        val footerTop = if (isStatus) {
            maxOf(y + 18f, height - footerHeight - 36f)
        } else {
            y + 18f
        }
        val footerBottom = footerTop + footerHeight
        val footerRect = RectF(36f, footerTop, width - 36f, footerBottom)
        canvas.drawRoundRect(
            footerRect,
            24f,
            24f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(13, 38, 33) }
        )
        canvas.drawRoundRect(footerRect, 24f, 24f, borderPaint)

        // Left side: Dealer hotline & App CTA
        canvas.drawText(
            "DEALER DESK • LOCK RATE ON WHATSAPP",
            62f,
            footerTop + 44f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(110, 231, 183)
                textSize = 21f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        )
        val safeO1 = owner1Name.trim().ifBlank { ScrapRepository.DEALER_OWNER_1 }.take(18)
        val safeP1 = owner1Phone.trim().ifBlank { ScrapRepository.DEALER_PHONE_1 }.take(15)
        val safeO2 = owner2Name.trim().ifBlank { ScrapRepository.DEALER_OWNER_2 }.take(16)
        val safeP2 = owner2Phone.trim().ifBlank { ScrapRepository.DEALER_PHONE_2 }.take(15)
        val safeO3 = owner3Name.trim().ifBlank { ScrapRepository.DEALER_OWNER_3 }.take(16)
        val safeP3 = owner3Phone.trim().ifBlank { ScrapRepository.DEALER_PHONE_3 }.take(15)
        canvas.drawText(
            "$safeO1: $safeP1",
            62f,
            footerTop + 86f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 24f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        )
        canvas.drawText(
            "$safeO2: $safeP2  |  $safeO3: $safeP3",
            62f,
            footerTop + 122f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(226, 232, 240)
                textSize = 19.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        )
        canvas.drawText(
            location.take(48),
            62f,
            footerTop + 158f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(148, 163, 184)
                textSize = 19f
            }
        )

        val ctaLabel = if (hasDirectDownloadUrl) {
            "📲 Scan QR -> Download Free Live Rates App"
        } else {
            "📲 Scan QR -> Get Free App APK on WhatsApp"
        }
        canvas.drawText(
            ctaLabel,
            62f,
            footerTop + 214f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(250, 204, 21)
                textSize = 22f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        )
        canvas.drawText(
            "Offline 1,500+ IC Checker • Daily Alerts • Lot Calc",
            62f,
            footerTop + 244f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(167, 243, 208)
                textSize = 18f
            }
        )

        // Right side: Scannable QR card
        val qrContent = appReachUrl.ifBlank {
            AppInviteHelper.resolveAppReachUrl(
                remoteDownloadUrl = "",
                preferredDealerWa = ScrapRepository.dealerWhatsapp1.value,
                shopName = safeShop
            ).first
        }
        val qrSize = if (isStatus) 208 else 184
        val qrBoxSize = qrSize + 20
        val qrBoxRight = width - 58f
        val qrBoxLeft = qrBoxRight - qrBoxSize
        val qrBoxTop = footerTop + ((footerHeight - qrBoxSize) / 2f) - 8f
        val qrBoxRect = RectF(qrBoxLeft, qrBoxTop, qrBoxRight, qrBoxTop + qrBoxSize)

        canvas.drawRoundRect(
            qrBoxRect,
            18f,
            18f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        )

        val qrBmp = AppInviteHelper.generateQrBitmap(
            content = qrContent,
            sizePx = qrSize,
            foregroundColor = Color.rgb(6, 30, 26),
            backgroundColor = Color.WHITE
        )
        if (qrBmp != null) {
            val dst = Rect(
                (qrBoxLeft + 10f).toInt(),
                (qrBoxTop + 10f).toInt(),
                (qrBoxRight - 10f).toInt(),
                (qrBoxTop + qrBoxSize - 10f).toInt()
            )
            canvas.drawBitmap(qrBmp, null, dst, null)
            qrBmp.recycle()
        }

        canvas.drawText(
            "SCAN FOR APP",
            qrBoxLeft + 34f,
            qrBoxTop + qrBoxSize + 24f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(110, 231, 183)
                textSize = 17f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        )

        return bitmap
    }

    private fun selectPosterItems(rates: List<ScrapRateItem>, limit: Int): List<ScrapRateItem> {
        val featuredOrHot = rates.filter { it.isHotDemand || it.isFeatured }
        val rest = rates.filterNot { it.isHotDemand || it.isFeatured }
        return (featuredOrHot + rest).distinctBy { it.id }.take(limit)
    }

    private fun getCacheDir(context: Context): File {
        val dir = File(context.cacheDir, "rate_cards")
        if (!dir.exists()) dir.mkdirs()
        val cutoff = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
        dir.listFiles()?.forEach { f ->
            if (f.isFile && f.lastModified() < cutoff) runCatching { f.delete() }
        }
        return dir
    }

    fun writePosterCacheFile(context: Context, bitmap: Bitmap, city: MandiCity): File {
        val safeCity = InputSanitizer.sanitizeDocId(city.cityName.lowercase(Locale.US), fallback = "mandi", maxLen = 24)
        val file = File(getCacheDir(context), "Malik_IC_Rates_${safeCity}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        return file
    }

    fun launchPosterShareChooser(
        context: Context,
        file: File,
        city: MandiCity,
        appReachUrl: String = ""
    ) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val linkLine = if (appReachUrl.isNotBlank()) "\n📲 Get Live Rates App: $appReachUrl" else ""
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                val shopName = ScrapRepository.dealerName.value.ifBlank { ScrapRepository.DEALER_NAME }
                val o1Name = ScrapRepository.dealerOwner1.value.ifBlank { ScrapRepository.DEALER_OWNER_1 }
                val o1Phone = ScrapRepository.dealerPhone1.value.ifBlank { ScrapRepository.DEALER_PHONE_1 }
                val o2Name = ScrapRepository.dealerOwner2.value.ifBlank { ScrapRepository.DEALER_OWNER_2 }
                val o2Phone = ScrapRepository.dealerPhone2.value.ifBlank { ScrapRepository.DEALER_PHONE_2 }
                val o3Name = ScrapRepository.dealerOwner3.value.ifBlank { ScrapRepository.DEALER_OWNER_3 }
                val o3Phone = ScrapRepository.dealerPhone3.value.ifBlank { ScrapRepository.DEALER_PHONE_3 }
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Today's $shopName (${city.cityName} Mandi) Rate Card — Contact $o1Name $o1Phone | $o2Name $o2Phone | $o3Name $o3Phone$linkLine"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Share Rate Card Poster")
            if (context !is android.app.Activity) {
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to share rate card image right now.", Toast.LENGTH_SHORT).show()
        }
    }

    fun saveAndSharePoster(context: Context, bitmap: Bitmap, city: MandiCity, appReachUrl: String = "") {
        try {
            val file = writePosterCacheFile(context, bitmap, city)
            launchPosterShareChooser(context, file, city, appReachUrl)
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to share rate card image right now.", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Zero-permission gallery export compliant with Google Play Scoped Storage policies.
     * Uses MediaStore RELATIVE_PATH on API 29+ and app-scoped Pictures directory on API 24-28.
     */
    fun savePosterToGallery(context: Context, bitmap: Bitmap, city: MandiCity): Boolean {
        val safeCity = InputSanitizer.sanitizeDocId(city.cityName.lowercase(Locale.US), fallback = "mandi", maxLen = 24)
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "Malik_IC_Rates_${safeCity}_$stamp.png"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MalikMobileIC")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        if (!bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)) {
                            throw IllegalStateException("PNG compression failed")
                        }
                    } ?: throw IllegalStateException("Unable to open gallery stream")
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    true
                } catch (e: Exception) {
                    runCatching { resolver.delete(uri, null, null) }
                    false
                }
            } else {
                val picsDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                    ?: File(context.cacheDir, "rate_cards")
                if (!picsDir.exists()) picsDir.mkdirs()
                val outFile = File(picsDir, fileName)
                FileOutputStream(outFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                true
            }
        } catch (_: Exception) {
            false
        }
    }
}
