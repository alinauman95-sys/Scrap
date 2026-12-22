package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.Locale

internal data class VisionOcrParsedResult(
    val readable: Boolean,
    val primaryPartNumber: String,
    val partNumbers: List<String>,
    val notes: String
)

/**
 * Gemini Multimodal Vision OCR Assist for hard-to-read laser-etched BGA ICs
 * (scratched, heat-discolored, ultra-low-contrast epoxy, or angled motherboards)
 * powered by Firebase AI Logic (`gemini-4-hydrogen` + `gemini-3.5-flash-lite` failover).
 */
object IcVisionAiOcrService {

    private const val TAG = "IcVisionAiOcr"
    private const val PRIMARY_MODEL = "gemini-4-hydrogen"
    private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L

    private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_PHRASES = listOf(
        "unavailable",
        "overloaded",
        "high demand",
        "resource exhausted",
        "resource_exhausted",
        "quota",
        "rate limit",
        "too many requests",
        "deadline exceeded"
    )

    private val visionOcrSchema = Schema.obj(
        properties = mapOf(
            "readable" to Schema.boolean(
                description = "True if at least one genuine mobile/laptop IC part code (e.g. KM..., KL..., H9..., MT..., THG..., SDIN..., CXDB..., SM..., MT6...) is clearly visible in the image; false if too blurry or no IC part number is visible."
            ),
            "primaryPartNumber" to Schema.string(
                description = "Best centered or main memory IC part number read verbatim from the chip (uppercase, no spaces, join multi-line codes cleanly)."
            ),
            "partNumbers" to Schema.array(
                items = Schema.string(),
                description = "All genuine IC part numbers visible on the chip or motherboard (join wrapped 2-line codes into one token each)."
            ),
            "notes" to Schema.string(
                description = "Short note describing laser print clarity or orientation."
            )
        ),
        optionalProperties = listOf("primaryPartNumber", "notes")
    )

    private fun createVisionModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = visionOcrSchema
                maxOutputTokens = 4096
                temperature = 0.1f
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryVisionModel by lazy {
        createVisionModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackVisionModel by lazy {
        createVisionModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase(Locale.ROOT)
            if ("app check" in message || "appcheck" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryVisionModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Vision OCR timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary Vision OCR hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackVisionModel) }
    }

    /**
     * Downscales bitmap to keep inline multimodal payloads compact and fast (< 20MB).
     */
    fun scaleBitmapForVision(src: Bitmap, maxDim: Int = 1280): Bitmap {
        val w = src.width
        val h = src.height
        val maxSide = maxOf(w, h)
        if (maxSide <= 0 || maxSide <= maxDim) return src
        val ratio = maxDim.toFloat() / maxSide.toFloat()
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, targetW, targetH, true)
    }

    internal fun parseVisionOcrJson(rawJson: String): VisionOcrParsedResult? {
        return try {
            val obj = JSONObject(rawJson)
            val readable = obj.optBoolean("readable", false)
            val cleanControlRegex = Regex("[\\u0000-\\u001F\\u007F]+")
            val rawPrimary = obj.optString("primaryPartNumber", "")
                .replace(cleanControlRegex, "")
                .trim()
                .uppercase(Locale.ROOT)
                .replace(" ", "")
                .take(48)
            val arr = obj.optJSONArray("partNumbers")
            val codes = LinkedHashSet<String>()
            val cleanedPrimary = IcScannerEngine.cleanLaserCandidate(rawPrimary).take(48)
            if (cleanedPrimary.length >= 4 && cleanedPrimary != "NONE" && cleanedPrimary != "NULL") {
                codes.add(cleanedPrimary)
            }
            if (arr != null) {
                val maxItems = minOf(arr.length(), 40)
                for (i in 0 until maxItems) {
                    val rawItem = arr.optString(i, "").replace(cleanControlRegex, "")
                    val code = IcScannerEngine.cleanLaserCandidate(rawItem).take(48)
                    if (code.length >= 4 && code.any(Char::isDigit) && code.any(Char::isLetter)) {
                        codes.add(code)
                    }
                }
            }
            val notes = obj.optString("notes", "")
                .replace(cleanControlRegex, " ")
                .trim()
                .take(160)
            VisionOcrParsedResult(
                readable = readable && codes.isNotEmpty(),
                primaryPartNumber = codes.firstOrNull().orEmpty(),
                partNumbers = codes.toList(),
                notes = notes
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse AI Vision OCR JSON", e)
            null
        }
    }

    private fun classifyVisionError(e: Exception): String {
        val msg = (e.message ?: "").lowercase(Locale.ROOT)
        return when {
            msg.contains("appcheck") || msg.contains("app check") || msg.contains("403") ->
                "AI Vision verification is temporarily unavailable (App Check)."
            msg.contains("quota") || msg.contains("resource_exhausted") || msg.contains("429") ->
                "AI Vision quota limit reached temporarily. Please try again shortly."
            msg.contains("network") || msg.contains("unable to resolve") || msg.contains("connect") ->
                "Internet connection required for AI Vision OCR."
            else ->
                e.localizedMessage ?: "AI Vision OCR failed. Please try again."
        }
    }

    suspend fun scanChipWithAiVision(
        context: Context,
        bitmap: Bitmap,
        multiChipMode: Boolean,
        memoryOnly: Boolean
    ): IcScanResult = withContext(Dispatchers.IO) {
        val scaled = scaleBitmapForVision(bitmap, maxDim = 1280)

        try {
            val promptText = buildString {
                append("You are an expert semiconductor laser-marking OCR reader for mobile & laptop PCB BGA ICs.\n")
                append("Carefully inspect the cropped image of the IC chip(s) at any rotation (0, 90, 180, or 270 degrees).\n")
                append("Read exact laser-etched part numbers (e.g. Samsung KM.../KL.../K3..., SK Hynix H9.../H28.../H5..., Micron MT29.../MTFC.../D9/JW..., Kioxia THG..., SanDisk SDIN..., CXMT CXDB..., FORESEE FEMD.../NCE..., Qualcomm SM.../PM..., MediaTek MT6...).\n")
                append("Rules:\n")
                append("- Many BGA chips split part numbers across 2 stacked lines: join them into a single clean part number with NO spaces (e.g. 'KM8V8' + '001JM-B813' -> 'KM8V8001JM-B813').\n")
                append("- Ignore date codes, Taiwan/Korea/China country names, ARM/CE/FCC labels.\n")
                if (multiChipMode) {
                    append("- List ALL visible IC part codes on the board in partNumbers (storage, RAM, CPU, PMIC).\n")
                } else if (memoryOnly) {
                    append("- Prioritize the main NAND / eMMC / eMCP / uMCP / UFS / LPDDR memory IC in primaryPartNumber.\n")
                }
                append("- NEVER guess or invent a part number if characters are illegible; set readable=false instead.")
            }

            val multimodalPrompt = content {
                image(scaled)
                text(promptText)
            }

            val jsonResponse = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(multimodalPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            val parsed = parseVisionOcrJson(jsonResponse)
            if (parsed == null || !parsed.readable || parsed.partNumbers.isEmpty()) {
                return@withContext IcScanResult.Unrecognized(
                    rawDetectedText = parsed?.notes?.ifBlank { "Blurred / illegible chip surface" }
                        ?: "Blurred / illegible chip surface",
                    reason = "AI Vision could not verify a crisp IC part code. Hold steady, turn Flashlight on, or clean flux residue off the chip.",
                    reasonUrdu = "AI Vision کو بھی اس تصویر میں صاف آئی سی نمبر نظر نہیں آیا۔ فلیش لائٹ آن کریں یا چپ صاف کرکے دوبارہ اسکین کریں۔"
                )
            }

            if (multiChipMode) {
                val verifiedBoardCodes = IcScannerEngine.evaluateAllCandidateLines(
                    parsed.partNumbers,
                    memoryOnly = false
                ).ifEmpty { parsed.partNumbers }
                return@withContext IcScannerEngine.buildMultiChipBoardResult(
                    candidateCodes = verifiedBoardCodes,
                    rawFallbackText = parsed.partNumbers.joinToString(", "),
                    method = "Gemini AI Vision Board Scan"
                )
            }

            // Single IC mode: resolve via local engine/aliases first, else online IC datasheet lookup
            val verifiedLocal = IcScannerEngine.evaluateCandidateLines(
                parsed.partNumbers,
                memoryOnly = memoryOnly
            )
            val chosenCode = verifiedLocal ?: parsed.primaryPartNumber
            var decoded = IcDecoderEngine.decode(chosenCode)

            if (IcDecoderEngine.isUnverifiedChip(decoded)) {
                val online = OnlineIcLookupRepository.lookupAndPersist(context, chosenCode)
                if (online is OnlineIcLookupResult.Found) {
                    decoded = online.chip
                }
            }

            if (IcDecoderEngine.isUnverifiedChip(decoded) && verifiedLocal == null) {
                return@withContext IcScanResult.Unrecognized(
                    rawDetectedText = chosenCode,
                    reason = "AI Vision read \"$chosenCode\", which could not be confirmed in semiconductor datasheets.",
                    reasonUrdu = "AI Vision نے \"$chosenCode\" پڑھا، لیکن اس کی تصدیق نہیں ہو سکی۔"
                )
            }

            IcScanResult.Verified(
                partNumber = decoded.partNumber.ifBlank { chosenCode },
                decodedChip = decoded,
                confidence = "AI VISION VERIFIED",
                method = "Gemini Laser Vision OCR"
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI Vision OCR timed out after fallback", e)
            IcScanResult.Error("AI Vision OCR timed out. Please check internet connection and try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI Vision OCR failed", e)
            IcScanResult.Error(classifyVisionError(e))
        } finally {
            if (scaled !== bitmap && !scaled.isRecycled) {
                scaled.recycle()
            }
        }
    }
}
