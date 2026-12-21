package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.data.repository.BoardChipRole
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.IcScanResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.InputStream
import kotlin.math.roundToInt

/**
 * 100% Offline helper for the WhatsApp Floating Bubble Screen Scanner & Share-Image Popup.
 * Formats OCR chip results into compact GB + PKR rate cards, handles Stealth Margin display
 * for Admins, and safely decodes shared image URIs without excessive memory usage.
 */
object WhatsAppOverlayHelper {

    data class WhatsAppOverlayDisplayModel(
        val found: Boolean,
        val capacityHeadline: String,
        val chipCodeLine: String,
        val priceLine: String,
        val stealthOfferLine: String?,
        val chipsBreakdown: String,
        val speechText: String,
        val copyText: String,
        val detectedPartNumber: String
    )

    private val _isBubbleRunning = MutableStateFlow(false)
    val isBubbleRunning: StateFlow<Boolean> = _isBubbleRunning.asStateFlow()

    fun setBubbleRunning(running: Boolean) {
        _isBubbleRunning.value = running
    }

    fun canDrawOverlaysCompat(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true
        }
    }

    fun buildOverlayDisplayModel(
        result: IcScanResult,
        isUrdu: Boolean,
        stealthActive: Boolean,
        stealthMarginPct: Double
    ): WhatsAppOverlayDisplayModel {
        return when (result) {
            is IcScanResult.MultiChipBoard -> {
                val primaryStorage = result.chips.firstOrNull { it.role == BoardChipRole.STORAGE }
                val primary = primaryStorage ?: result.chips.first()
                val decoded = IcDecoderEngine.applyLiveRates(primary.decodedChip)
                val isRamOnlyBoard = primaryStorage == null
                val realTotal = if (isRamOnlyBoard) 0.0 else result.chips
                    .filter { it.role == BoardChipRole.STORAGE }
                    .sumOf { IcDecoderEngine.applyLiveRates(it.decodedChip).scrapValuePkr }

                val capLabel = if (isRamOnlyBoard) {
                    if (isUrdu) "⚠️ صرف ریم (کوئی اسٹوریج نہیں)" else "⚠️ RAM / CPU Only (No Storage)"
                } else {
                    val cap = decoded.romCapacity.ifBlank { IcDecoderEngine.getDisplayCapacityLabel(decoded) }
                    "$cap • ${decoded.chipType.substringBefore("(").trim()}"
                }

                val breakdown = result.chips.joinToString("\n") { chip ->
                    val liveChip = IcDecoderEngine.applyLiveRates(chip.decodedChip)
                    val tag = when (chip.role) {
                        BoardChipRole.STORAGE -> "${liveChip.romCapacity} = Rs. ${liveChip.scrapValuePkr.roundToInt()}"
                        BoardChipRole.RAM_ONLY -> "${liveChip.ramCapacity} (RAM Rs. 0)"
                        BoardChipRole.CPU_OTHER -> "CPU/PMIC (Rs. 0)"
                    }
                    "• ${chip.partNumber}: $tag"
                }

                val stealthLine = if (stealthActive && realTotal > 0.0) {
                    val offer = AdminMandiToolsEngine.applyStealthBuyPrice(realTotal, stealthMarginPct)
                    "🤫 Gahak Offer (-${stealthMarginPct.roundToInt()}%): Rs. ${"%,d".format(offer.roundToInt())}"
                } else {
                    null
                }

                val priceStr = if (realTotal > 0.0) {
                    "Rs. ${"%,d".format(realTotal.roundToInt())} PKR"
                } else {
                    "Rs. 0 (Storage IC Missing/Hidden)"
                }

                val speech = if (isRamOnlyBoard) {
                    if (isUrdu) {
                        "اس تصویر میں صرف ریم یا سی پی یو نظر آ رہا ہے، اسٹوریج آئی سی واضح نہیں ہے۔"
                    } else {
                        "Only RAM or CPU detected in image. Storage IC not clearly visible."
                    }
                } else if (isUrdu) {
                    "${decoded.romCapacity} اسٹوریج، کوڈ ${primary.partNumber}، آج کا ریٹ ${realTotal.roundToInt()} روپے ہے۔"
                } else {
                    "${decoded.romCapacity} storage, part ${primary.partNumber}, scrap rate ${realTotal.roundToInt()} rupees."
                }

                val copyRate = if (stealthActive && realTotal > 0.0) {
                    AdminMandiToolsEngine.applyStealthBuyPrice(realTotal, stealthMarginPct).roundToInt()
                } else {
                    realTotal.roundToInt()
                }
                val copyStr = if (isRamOnlyBoard) {
                    "${primary.partNumber} (${decoded.ramCapacity}) — Check Storage IC on board"
                } else {
                    "${decoded.romCapacity} | ${primary.partNumber} | Rate: Rs. $copyRate"
                }

                WhatsAppOverlayDisplayModel(
                    found = true,
                    capacityHeadline = capLabel,
                    chipCodeLine = primary.partNumber + if (result.chips.size > 1) " (+${result.chips.size - 1} more)" else "",
                    priceLine = priceStr,
                    stealthOfferLine = stealthLine,
                    chipsBreakdown = breakdown,
                    speechText = speech,
                    copyText = copyStr,
                    detectedPartNumber = primary.partNumber
                )
            }

            is IcScanResult.Verified -> {
                val decoded = IcDecoderEngine.applyLiveRates(result.decodedChip)
                val isRamOnly = IcDecoderEngine.isDiscreteRamChip(decoded) || decoded.scrapValuePkr <= 0.0
                val capLabel = if (isRamOnly) {
                    "${IcDecoderEngine.getDisplayCapacityLabel(decoded)} (RAM Only)"
                } else {
                    "${decoded.romCapacity} • ${decoded.chipType.substringBefore("(").trim()}"
                }
                val realRate = decoded.scrapValuePkr
                val priceStr = if (realRate > 0.0) "Rs. ${"%,d".format(realRate.roundToInt())} PKR" else "Rs. 0 (RAM/CPU)"
                val stealthLine = if (stealthActive && realRate > 0.0) {
                    val offer = AdminMandiToolsEngine.applyStealthBuyPrice(realRate, stealthMarginPct)
                    "🤫 Gahak Offer (-${stealthMarginPct.roundToInt()}%): Rs. ${"%,d".format(offer.roundToInt())}"
                } else {
                    null
                }
                val speech = if (isUrdu) {
                    "${decoded.romCapacity}، کوڈ ${decoded.partNumber}، ریٹ ${realRate.roundToInt()} روپے ہے۔"
                } else {
                    "${decoded.romCapacity}, part ${decoded.partNumber}, rate ${realRate.roundToInt()} rupees."
                }
                val copyRate = if (stealthActive && realRate > 0.0) {
                    AdminMandiToolsEngine.applyStealthBuyPrice(realRate, stealthMarginPct).roundToInt()
                } else {
                    realRate.roundToInt()
                }
                WhatsAppOverlayDisplayModel(
                    found = true,
                    capacityHeadline = capLabel,
                    chipCodeLine = "${decoded.partNumber} (${decoded.manufacturer})",
                    priceLine = priceStr,
                    stealthOfferLine = stealthLine,
                    chipsBreakdown = "ROM: ${decoded.romCapacity} • RAM: ${decoded.ramCapacity} • ${decoded.bgaPackage}",
                    speechText = speech,
                    copyText = "${IcDecoderEngine.getDisplayCapacityLabel(decoded)} | ${decoded.partNumber} | Rate: Rs. $copyRate",
                    detectedPartNumber = decoded.partNumber
                )
            }

            is IcScanResult.Unrecognized -> {
                WhatsAppOverlayDisplayModel(
                    found = false,
                    capacityHeadline = if (isUrdu) "آئی سی نمبر صاف نظر نہیں آیا" else "IC Text Blurry / Zoom Needed",
                    chipCodeLine = result.rawDetectedText.take(60),
                    priceLine = if (isUrdu) "نیچے 3-4 حروف سرچ یا ماڈل چیک کریں" else "Zoom photo on IC or tap Prefix/Model lookup",
                    stealthOfferLine = null,
                    chipsBreakdown = if (isUrdu) result.reasonUrdu else result.reason,
                    speechText = if (isUrdu) "تصویر دھندلی ہے، آئی سی زوم کریں یا ماڈل سرچ کریں۔" else "Photo is blurry. Zoom into the chip or search model.",
                    copyText = "",
                    detectedPartNumber = ""
                )
            }

            is IcScanResult.Error -> {
                WhatsAppOverlayDisplayModel(
                    found = false,
                    capacityHeadline = if (isUrdu) "اسکین ایرر" else "Scan Failed",
                    chipCodeLine = result.message,
                    priceLine = if (isUrdu) "دوبارہ کوشش کریں" else "Tap Re-Scan",
                    stealthOfferLine = null,
                    chipsBreakdown = result.message,
                    speechText = "",
                    copyText = "",
                    detectedPartNumber = ""
                )
            }
        }
    }

    fun decodeUriBitmapSafely(context: Context, uri: Uri, maxDim: Int = 1600): Bitmap? {
        return runCatching {
            val resolver = context.contentResolver
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream: InputStream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

            var sampleSize = 1
            while ((boundsOpts.outWidth / sampleSize) > maxDim || (boundsOpts.outHeight / sampleSize) > maxDim) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        }.getOrNull()
    }
}
