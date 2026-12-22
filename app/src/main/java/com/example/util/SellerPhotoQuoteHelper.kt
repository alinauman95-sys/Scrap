package com.example.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.example.data.model.LoyaltyTier
import com.example.data.model.MandiCity
import com.example.data.model.ScrapRateItem
import com.example.data.repository.ScrapRepository
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.roundToInt

data class SellerLotPreset(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val rateItemId: String,
    val fallbackPricePkr: Double,
    val defaultUnit: String
)

data class SellerEstimateResult(
    val unitRatePkr: Double,
    val lowEstimatePkr: Double,
    val highEstimatePkr: Double,
    val midEstimatePkr: Double,
    val unitLabel: String
)

object SellerPhotoQuoteHelper {
    private const val TAG = "SellerPhotoQuoteHelper"

    val lotPresets: List<SellerLotPreset> = listOf(
        SellerLotPreset(
            id = "preset_5g_boards",
            titleEn = "5G / 128GB eMCP Boards",
            titleUr = "5G / 128GB ڈیڈ بورڈز",
            rateItemId = "rate_emcp_128g",
            fallbackPricePkr = 5700.0,
            defaultUnit = "Piece"
        ),
        SellerLotPreset(
            id = "preset_4g_boards",
            titleEn = "4G / 64GB eMCP Boards",
            titleUr = "4G / 64GB اسمارٹ فون بورڈ",
            rateItemId = "rate_emcp_64g",
            fallbackPricePkr = 4700.0,
            defaultUnit = "Piece"
        ),
        SellerLotPreset(
            id = "preset_iphone_boards",
            titleEn = "iPhone Logic Boards",
            titleUr = "آئی فون لاجک بورڈ",
            rateItemId = "rate_iphone",
            fallbackPricePkr = 650.0,
            defaultUnit = "Piece"
        ),
        SellerLotPreset(
            id = "preset_memory_ics",
            titleEn = "eMCP / UFS / 3ic ICs",
            titleUr = "میموری آئی سی (eMCP/3ic)",
            rateItemId = "rate_3ic_256g",
            fallbackPricePkr = 4600.0,
            defaultUnit = "Piece"
        ),
        SellerLotPreset(
            id = "preset_keypad_kg",
            titleEn = "Nokia / Keypad Boards (KG)",
            titleUr = "نوکیا / کی پیڈ بورڈ (کلو)",
            rateItemId = "rate_nokia_kg",
            fallbackPricePkr = 25500.0,
            defaultUnit = "KG"
        ),
        SellerLotPreset(
            id = "preset_mixed_lot",
            titleEn = "Mixed Paka Circuit (KG)",
            titleUr = "مکس پکا سرکٹ / اسکریپ لاٹ",
            rateItemId = "rate_comp_paka_circuit",
            fallbackPricePkr = 1200.0,
            defaultUnit = "KG"
        )
    )

    val conditionOptions: List<Pair<String, Double>> = listOf(
        "Full ICs Intact (مکمل)" to 1.0,
        "Some ICs Stripped (آئی سی کم)" to 0.65,
        "Water / Heat Damage (واٹر ڈیمیج)" to 0.72
    )

    fun computeEstimate(
        preset: SellerLotPreset,
        quantity: Double,
        conditionMultiplier: Double,
        cityRates: List<ScrapRateItem>
    ): SellerEstimateResult {
        val safeQty = InputSanitizer.safeFiniteDouble(quantity, fallback = 1.0, min = 0.5, max = 50_000.0)
        val safeMult = InputSanitizer.safeFiniteDouble(conditionMultiplier, fallback = 1.0, min = 0.25, max = 1.2)
        val matched = cityRates.firstOrNull { it.id == preset.rateItemId }
            ?: cityRates.firstOrNull { rate ->
                when (preset.id) {
                    "preset_5g_boards" -> rate.name.contains("128GB", ignoreCase = true) && rate.name.contains("EMCP", ignoreCase = true)
                    "preset_4g_boards" -> rate.name.contains("64GB", ignoreCase = true) && rate.name.contains("EMCP", ignoreCase = true)
                    "preset_iphone_boards" -> rate.name.contains("iPHONE", ignoreCase = true)
                    "preset_memory_ics" -> rate.name.contains("3ic", ignoreCase = true) || rate.name.contains("256GB", ignoreCase = true)
                    "preset_keypad_kg" -> rate.name.contains("Nokia", ignoreCase = true) && rate.unit.equals("KG", ignoreCase = true)
                    else -> rate.name.contains("Circuit", ignoreCase = true) && rate.unit.equals("KG", ignoreCase = true)
                }
            }
        val baseRate = matched?.let {
            InputSanitizer.safeFiniteDouble(it.pricePkr, fallback = preset.fallbackPricePkr, min = 10.0, max = 10_000_000.0)
        } ?: preset.fallbackPricePkr

        val effectiveUnit = baseRate * safeMult
        val midTotal = (effectiveUnit * safeQty).coerceIn(0.0, 500_000_000.0)
        val lowTotal = (midTotal * 0.90).coerceAtLeast(0.0)
        val highTotal = (midTotal * 1.12).coerceAtLeast(lowTotal)
        val unitLabel = matched?.unit?.ifBlank { preset.defaultUnit } ?: preset.defaultUnit

        return SellerEstimateResult(
            unitRatePkr = effectiveUnit,
            lowEstimatePkr = lowTotal,
            highEstimatePkr = highTotal,
            midEstimatePkr = midTotal,
            unitLabel = unitLabel
        )
    }

    fun loadPreviewBitmapSafely(context: Context, uri: Uri, maxDimPx: Int = 960): Bitmap? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0) return null

            var inSample = 1
            while (srcW / inSample > maxDimPx * 2 || srcH / inSample > maxDimPx * 2) {
                inSample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = inSample }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to decode picked board photo preview: ${e.message}")
            null
        }
    }

    fun writeInquiryImageCacheFile(context: Context, uri: Uri): File? {
        val dir = File(context.cacheDir, "board_inquiries")
        if (!dir.exists()) dir.mkdirs()

        // Clean stale cached inquiry photos older than 24 hours
        val cutoff = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
        dir.listFiles()?.forEach { old ->
            if (old.isFile && old.lastModified() < cutoff) {
                old.delete()
            }
        }

        val bitmap = loadPreviewBitmapSafely(context, uri, maxDimPx = 1280) ?: return null
        val outFile = File(dir, "board_lot_${System.currentTimeMillis()}.jpg")
        return try {
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 86, fos)
                fos.flush()
            }
            outFile
        } catch (e: Exception) {
            Log.w(TAG, "Unable to cache compressed board inquiry photo: ${e.message}")
            null
        } finally {
            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }
        }
    }

    fun formatInquiryMessage(
        sellerName: String,
        sellerPhone: String,
        city: MandiCity,
        preset: SellerLotPreset,
        quantity: Double,
        conditionLabel: String,
        estimate: SellerEstimateResult,
        loyaltyTier: LoyaltyTier,
        notes: String
    ): String {
        val cleanName = InputSanitizer.cleanSingleLine(sellerName, "Scrap Seller", 80)
        val cleanPhone = InputSanitizer.sanitizeDialPhone(sellerPhone).take(24)
        val cleanCondition = InputSanitizer.cleanSingleLine(conditionLabel, "Full ICs Intact", 60)
        val cleanNotes = notes.replace(Regex("[\\u0000-\\u001F\\u007F]+"), " ").trim().take(240)
        val qtyStr = if (quantity % 1.0 == 0.0) {
            quantity.roundToInt().toString()
        } else {
            String.format(Locale.US, "%.1f", quantity)
        }
        val lowStr = String.format(Locale.US, "%,d", estimate.lowEstimatePkr.roundToInt())
        val highStr = String.format(Locale.US, "%,d", estimate.highEstimatePkr.roundToInt())

        val shopName = ScrapRepository.dealerName.value.ifBlank { ScrapRepository.DEALER_NAME }
        val shopLocation = ScrapRepository.dealerLocation.value.ifBlank { ScrapRepository.DEALER_LOCATION }

        return buildString {
            append("📸 *${shopName.uppercase(Locale.US)} — SELL LOT QUOTE REQUEST*\n")
            append("━━━━━━━━━━━━━━━━━━━━━━\n")
            append("📦 *Item:* ${preset.titleEn} (${preset.titleUr})\n")
            append("🔢 *Quantity:* $qtyStr ${estimate.unitLabel}\n")
            append("🔎 *Condition:* $cleanCondition\n")
            append("🏙️ *Mandi City:* ${city.cityName}\n")
            append("💰 *App Est. Value:* Rs. $lowStr – Rs. $highStr PKR\n")
            append("👤 *Seller:* $cleanName")
            if (cleanPhone.isNotBlank()) append(" ($cleanPhone)")
            append("\n")
            if (loyaltyTier != LoyaltyTier.STANDARD) {
                append("🏅 *Dealer Tier:* ${loyaltyTier.emoji} ${loyaltyTier.titleEn} (+${loyaltyTier.bonusPercent}% Perk)\n")
            }
            if (cleanNotes.isNotBlank()) {
                append("📝 *Note:* $cleanNotes\n")
            }
            append("━━━━━━━━━━━━━━━━━━━━━━\n")
            append("Please confirm final cash / JazzCash offer at $shopLocation.")
        }.take(1950)
    }

    fun launchPhotoQuoteShareChooser(
        context: Context,
        imageFile: File,
        captionText: String
    ) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, captionText.take(1950))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                if (context !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            val chooser = Intent.createChooser(sendIntent, "Send Board Photo + Quote via WhatsApp")
            if (context !is Activity) {
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
            android.widget.Toast.makeText(context, "Unable to open share sheet", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}
