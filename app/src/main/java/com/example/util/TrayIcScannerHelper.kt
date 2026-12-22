package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.data.repository.IcDecoderEngine
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

data class TrayScanResult(
    val detectedTextLines: String,
    val gbBreakdown: Map<String, Int>,
    val totalMatchedChips: Int,
    val totalEstimatedPkr: Double
)

object TrayIcScannerHelper {
    private val tokenRegex = Regex("""[A-Za-z0-9][A-Za-z0-9\-_/+]{4,24}""")
    private val knownNoise = setOf(
        "SAMSUNG", "HYNIX", "MICRON", "TOSHIBA", "KIOXIA", "SANDISK", "QUALCOMM",
        "MEDIATEK", "APPLE", "SEC", "CHINA", "KOREA", "TAIWAN", "MALAYSIA",
        "PHILIPPINES", "VIETNAM", "JAPAN", "FLASH", "MEMORY", "SKHYNIX", "LPDDR"
    )

    /**
     * Pure parser: extracts unique IC part-number tokens from OCR text and builds
     * a newline-separated batch string compatible with IcBatchParser (e.g. "KM3V6001CA-B708 x2").
     */
    fun extractBatchTextFromOcr(rawText: String): TrayScanResult {
        val counts = linkedMapOf<String, Int>()
        val gbCounts = linkedMapOf<String, Int>()
        var totalPkr = 0.0

        tokenRegex.findAll(rawText).forEach { match ->
            val candidate = match.value.uppercase().trim('-', '_', '/')
            if (candidate.length < 5) return@forEach
            if (candidate in knownNoise) return@forEach
            // Require at least one letter AND one digit (typical laser-etched IC markings)
            if (!candidate.any { it.isLetter() } || !candidate.any { it.isDigit() }) return@forEach
            val decoded = IcDecoderEngine.decode(candidate)
            val isVerified = decoded.romCapacity.isNotBlank() &&
                !decoded.romCapacity.contains("Unknown", ignoreCase = true) &&
                !decoded.manufacturer.contains("Unknown", ignoreCase = true) &&
                decoded.scrapValuePkr > 0.0
            if (isVerified) {
                val key = decoded.partNumber.ifBlank { candidate }.uppercase()
                counts[key] = (counts[key] ?: 0) + 1
                val gb = decoded.romCapacity.ifBlank { "IC" }
                gbCounts[gb] = (gbCounts[gb] ?: 0) + 1
                totalPkr += decoded.scrapValuePkr
            }
        }

        val formattedLines = counts.entries.joinToString("\n") { (code, qty) ->
            if (qty > 1) "$code x$qty" else code
        }
        return TrayScanResult(
            detectedTextLines = formattedLines,
            gbBreakdown = gbCounts,
            totalMatchedChips = counts.values.sum(),
            totalEstimatedPkr = totalPkr
        )
    }

    suspend fun scanTrayPhotoUri(context: Context, uri: Uri): TrayScanResult {
        val bitmap = withContext(Dispatchers.IO) { decodeScaledBitmap(context, uri) }
            ?: return TrayScanResult("", emptyMap(), 0, 0.0)
        return try {
            val rawText = recognizeText(bitmap)
            extractBatchTextFromOcr(rawText)
        } finally {
            if (!bitmap.isRecycled) bitmap.recycle()
        }
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri, maxDim: Int = 2048): Bitmap? =
        runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, boundsOpts)
            }
            val largest = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0 || largest <= 0) return@runCatching null
            var sample = 1
            while (largest / sample > maxDim) sample *= 2
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            }
        }.getOrNull()

    private suspend fun recognizeText(bitmap: Bitmap): String =
        suspendCancellableCoroutine { cont ->
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            cont.invokeOnCancellation { runCatching { recognizer.close() } }
            val image = InputImage.fromBitmap(bitmap, 0)
            recognizer.process(image)
                .addOnSuccessListener { result ->
                    val combined = buildString {
                        result.textBlocks.forEach { block ->
                            block.lines.forEach { line ->
                                append(line.text).append('\n')
                            }
                        }
                    }
                    if (cont.isActive) cont.resume(combined)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume("")
                }
                .addOnCompleteListener {
                    runCatching { recognizer.close() }
                }
        }
}
