package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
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
import kotlin.math.roundToLong

object MorningPosterGenerator {

    fun generateMorningPosterPng(
        context: Context,
        city: MandiCity,
        items: List<ScrapRateItem>,
        headline: String = "صبح منڈی تازہ ریٹس"
    ): File {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Deep emerald-obsidian executive gradient background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#041C16"), Color.parseColor("#0B1120"), Color.parseColor("#06261E")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Decorative gold header bar
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F59E0B") }
        canvas.drawRect(0f, 0f, width.toFloat(), 14f, accentPaint)

        val shopName = ScrapRepository.dealerName.value.ifBlank { ScrapRepository.DEALER_NAME }
        val o1Name = ScrapRepository.dealerOwner1.value.ifBlank { ScrapRepository.DEALER_OWNER_1 }
        val o1Phone = ScrapRepository.dealerPhone1.value.ifBlank { ScrapRepository.DEALER_PHONE_1 }
        val o2Phone = ScrapRepository.dealerPhone2.value.ifBlank { ScrapRepository.DEALER_PHONE_2 }
        val dateStr = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(Date())

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 46f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(shopName.uppercase(Locale.US), width / 2f, 92f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#34D399")
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("$headline  •  ${city.cityName} Mandi", width / 2f, 142f, subPaint)

        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("📅 $dateStr  •  Direct Cash Rates", width / 2f, 184f, datePaint)

        // Rows
        val displayItems = items.take(10)
        val startY = 225f
        val rowHeight = if (displayItems.size <= 8) 108f else 92f
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#11212B") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F3F4D")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val urduPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 22f
        }
        val pricePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FBBF24")
            textSize = 31f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val deltaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        displayItems.forEachIndexed { idx, item ->
            val top = startY + idx * (rowHeight + 10f)
            val rect = RectF(46f, top, width - 46f, top + rowHeight)
            canvas.drawRoundRect(rect, 18f, 18f, cardPaint)
            canvas.drawRoundRect(rect, 18f, 18f, borderPaint)

            val shortName = if (item.name.length > 34) item.name.take(33) + "…" else item.name
            canvas.drawText(shortName, 74f, top + (rowHeight * 0.44f), namePaint)
            canvas.drawText("${item.urduName.take(28)}  •  / ${item.unit}", 74f, top + (rowHeight * 0.78f), urduPaint)

            val formattedPrice = String.format(Locale.US, "%,d", item.pricePkr.roundToLong())
            canvas.drawText("Rs. $formattedPrice", width - 74f, top + (rowHeight * 0.46f), pricePaint)

            val changeInt = item.changePkr.roundToLong()
            deltaPaint.color = when {
                changeInt > 0 -> Color.parseColor("#34D399")
                changeInt < 0 -> Color.parseColor("#F87171")
                else -> Color.parseColor("#94A3B8")
            }
            val deltaText = when {
                changeInt > 0 -> "▲ +$changeInt"
                changeInt < 0 -> "▼ $changeInt"
                else -> "• Stable"
            }
            canvas.drawText(deltaText, width - 74f, top + (rowHeight * 0.78f), deltaPaint)
        }

        // Footer contact strip
        val footerRect = RectF(0f, height - 106f, width.toFloat(), height.toFloat())
        val footerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#065F46") }
        canvas.drawRect(footerRect, footerBg)
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("📞 $o1Name: $o1Phone  |  $o2Phone", width / 2f, height - 58f, footerPaint)
        val footerSmall = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D1FAE5")
            textSize = 20f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Instant Cash • Direct Mandi Rates • Verified Lot Buying", width / 2f, height - 24f, footerSmall)

        val outDir = File(context.cacheDir, "morning_posters").apply { mkdirs() }
        val outFile = File(outDir, "morning_mandi_poster_${city.name.lowercase(Locale.US)}.png")
        try {
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
        } finally {
            bitmap.recycle()
        }
        return outFile
    }

    fun shareMorningPoster(context: Context, file: File, city: MandiCity) {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shopName = ScrapRepository.dealerName.value.ifBlank { ScrapRepository.DEALER_NAME }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "🌅 Morning Mandi Rates — $shopName (${city.cityName})")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                if (context !is android.app.Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            val chooser = Intent.createChooser(intent, "Share Morning Mandi Poster").apply {
                if (context !is android.app.Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to share poster image", Toast.LENGTH_SHORT).show()
        }
    }
}
