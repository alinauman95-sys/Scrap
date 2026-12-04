package com.example.data.repository

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.util.Log
import com.example.data.model.DecodedIcChip
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.regex.Pattern
import kotlin.math.abs

enum class BoardChipRole {
    STORAGE,
    RAM_ONLY,
    CPU_OTHER
}

data class BoardDetectedChip(
    val partNumber: String,
    val decodedChip: DecodedIcChip,
    val role: BoardChipRole,
    val storagePayablePkr: Double
)

sealed class IcScanResult {
    data class Verified(
        val partNumber: String,
        val decodedChip: DecodedIcChip,
        val confidence: String, // "VERIFIED (100% MATCH)" or "HIGH-CONTRAST OPTICAL MATCH"
        val method: String // "On-Device ML Kit OCR (100% Offline)"
    ) : IcScanResult()

    data class MultiChipBoard(
        val chips: List<BoardDetectedChip>,
        val storageOnlyTotalPkr: Double,
        val method: String
    ) : IcScanResult()

    data class Unrecognized(
        val rawDetectedText: String,
        val reason: String,
        val reasonUrdu: String
    ) : IcScanResult()

    data class Error(val message: String) : IcScanResult()
}

/**
 * 100% Offline On-Device Optical IC Scanner Engine.
 * Zero cloud AI APIs, zero billing — uses local ML Kit OCR with multi-pass
 * grayscale contrast/inversion filters, strict ROI bounding-box isolation,
 * and O(1) 3,400+ chip dictionary verification.
 */
object IcScannerEngine {

    private const val TAG = "IcScannerEngine"

    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    private data class ScannerLookupSnapshot(
        val revision: Int,
        val allCodesUpperMap: Map<String, String>,
        val baseCodeToFullMap: Map<String, String>
    )

    @Volatile
    private var lookupSnapshot: ScannerLookupSnapshot? = null

    private fun getLookupSnapshot(): ScannerLookupSnapshot {
        val rev = IcDecoderEngine.learnedChipsRevision.value
        val cached = lookupSnapshot
        if (cached != null && cached.revision == rev) return cached
        return synchronized(this) {
            val recheck = lookupSnapshot
            val currentRev = IcDecoderEngine.learnedChipsRevision.value
            if (recheck != null && recheck.revision == currentRev) {
                recheck
            } else {
                val codes = IcDecoderEngine.getAllSampleCodes()
                val upperMap = codes.associateBy { it.uppercase(Locale.ROOT) }
                val baseMap = LinkedHashMap<String, String>()
                codes.forEach { code ->
                    val base = code.substringBefore("-").uppercase(Locale.ROOT)
                    if (base.length >= 6 && !baseMap.containsKey(base)) {
                        baseMap[base] = code
                    }
                }
                ScannerLookupSnapshot(currentRev, upperMap, baseMap).also { lookupSnapshot = it }
            }
        }
    }

    // Common non-part words etched on chips to ignore
    private val IGNORED_WORDS = setOf(
        "SEC", "SAMSUNG", "KOREA", "TAIWAN", "CHINA", "MALAYSIA", "PHILIPPINES",
        "ARM", "FCC", "ID", "CE", "ROHS", "QUALCOMM", "HYNIX", "SK", "MICRON",
        "TOSHIBA", "KIOXIA", "SANDISK", "KINGSTON", "APPLE", "DOT", "MADE", "IN",
        "THAI", "SINGAPORE", "VIETNAM", "LOT", "DATE", "REV", "VER", "PASS", "OK"
    )

    // Regex patterns dedicated to Mobile/Laptop Memory ICs (eMMC, eMCP, uMCP, UFS, NAND, LPDDR, SSD)
    private val MEMORY_IC_PATTERNS = listOf(
        // Samsung Mobile eMMC / eMCP / uMCP / UFS / LPDDR5X / BGA SSD: KM..., KL..., K3..., KUS...
        Pattern.compile("^(KM[0-9A-Z]{7,13}(-[0-9A-Z]{3,5})?)"),
        Pattern.compile("^(KL[0-9A-Z]{7,13}(-[0-9A-Z]{3,5})?)"),
        Pattern.compile("^(K3[0-9A-Z]{8,16}(-[0-9A-Z]{3,5})?)"),
        Pattern.compile("^(KUS[0-9A-Z]{7,12}(-[0-9A-Z]{3,5})?)"),

        // SK Hynix eMMC / eMCP / uMCP / UFS / LPDDR5X / BGA SSD: H9..., H2..., H54..., H58..., HFM..., HN...
        Pattern.compile("^(H9[0-9A-Z\\-]{8,18})"),
        Pattern.compile("^(H2[0-9][0-9A-Z]{7,14})"),
        Pattern.compile("^(H5[48][0-9A-Z]{7,14})"),
        Pattern.compile("^(HFM[0-9A-Z]{7,12})"),
        Pattern.compile("^(HN[0-9A-Z]{7,14})"),

        // Micron Technology: MT29..., MTFC..., MTFD..., MT53..., MT62..., FBGA short codes (JW/JY/JZ/J9/JQ/D9/D8/NY)
        Pattern.compile("^(MT29[0-9A-Z]{8,16}(-[0-9A-Z]+)?)"),
        Pattern.compile("^(MTFC[0-9A-Z]{7,14}(-[0-9A-Z]+)?)"),
        Pattern.compile("^(MTFD[0-9A-Z]{7,14})"),
        Pattern.compile("^(MT(53|62)[0-9A-Z]{7,16}(-[0-9A-Z]+)?)"),
        Pattern.compile("^(J[WYZ9Q][0-9A-Z]{3})"),
        Pattern.compile("^(D[89][0-9A-Z]{3})"),
        Pattern.compile("^(NY[0-9]{3}[0-9A-Z]?)"),

        // Kioxia / Toshiba: THG..., KBG...
        Pattern.compile("^(THG[0-9A-Z]{8,16})"),
        Pattern.compile("^(KBG[0-9A-Z]{7,12})"),

        // SanDisk / Western Digital: SDIN..., SDBP..., SDMAL...
        Pattern.compile("^(SDIN[0-9A-Z]{3,8}-[0-9]{1,4}G)"),
        Pattern.compile("^(SDBP[0-9A-Z]{3,8}-[0-9A-Z]+)"),
        Pattern.compile("^(SDMAL[0-9A-Z]{3,12})"),

        // Kingston: EMMC..., EMCP..., OM8..., OM3...
        Pattern.compile("^(EMMC[0-9A-Z]{2,6}-[0-9A-Z]{3,6})"),
        Pattern.compile("^([0-9]{2}EMCP[0-9A-Z]{2,6}-[0-9A-Z]+)"),
        Pattern.compile("^(EMCP[0-9A-Z]{2,6}-[0-9A-Z]+)"),
        Pattern.compile("^(OM[0-9][A-Z]{2,3}[0-9A-Z]{5,12}-[0-9A-Z]+)"),

        // Apple Custom & Real OEM NAND: AP-..., K5A..., K6A...
        Pattern.compile("^(AP-[0-9A-Z\\-]+)"),
        Pattern.compile("^(K[56]A[0-9A-Z]{6,12})"),

        // FORESEE / Longsys: NCE..., NCL..., FEMD..., FEUD..., FEPQ..., MEMD..., MEMA..., FLXC..., FLXW...
        Pattern.compile("^(NC[EL][0-9A-Z\\-]{5,16})"),
        Pattern.compile("^(FE(MD|UD|PQ)[0-9A-Z\\-]{5,18})"),
        Pattern.compile("^(MEM[DA][0-9A-Z\\-]{4,14})"),
        Pattern.compile("^(FLX[CW][0-9A-Z\\-]{4,14})"),

        // YMTC (Yangtze Memory): YMTC..., YMEC..., YMUS..., XBEC..., XBUS...
        Pattern.compile("^(YM(TC|EC|US)[0-9A-Z\\-]{5,16})"),
        Pattern.compile("^(XB(EC|US)[0-9A-Z]{6,16})"),

        // BIWIN Storage: BWCT..., BWCE..., BWMZ...
        Pattern.compile("^(BW(CT|CE|MZ)[0-9A-Z\\-]{5,16})"),

        // Hosin Global: HAC..., HBE..., CBE..., HG-... / HG4...
        Pattern.compile("^((HAC|HBE|CBE)[0-9A-Z]{2}-[0-9A-Z]{6,12})"),
        Pattern.compile("^(HG-?EMC[0-9A-Z\\-]{4,14})"),
        Pattern.compile("^(HG4[0-9A-Z\\-]{5,14})"),

        // CXMT (ChangXin Memory): CXDB...
        Pattern.compile("^(CXDB[0-9A-Z\\-]{5,14})"),

        // Rayson: RS70..., RS1G..., RS768...
        Pattern.compile("^(RS(70|1G|768)[0-9A-Z\\-]{5,16})"),

        // SCY: E32G..., E64G..., E128..., E256..., E512...
        Pattern.compile("^(E(32|64|128|256|512)[GC][0-9A-Z]{5,14})"),

        // Hiksemi / UNIC / Kowin / Phison
        Pattern.compile("^(HSEMS[0-9A-Z]{6,14})"),
        Pattern.compile("^(UN(MEN|PVN)[0-9A-Z]{6,14})"),
        Pattern.compile("^(PS50[0-9A-Z\\-]{4,12})")
    )

    // Non-memory chips (CPU/SoC, PMIC, Charging, RF, BIOS SPI) that sit next to memory on a board
    private val NON_MEMORY_IC_PATTERNS = listOf(
        // Qualcomm SoCs: SM..., SDM..., MSM..., QCM..., QCS...
        Pattern.compile("^((SM|SDM|MSM|QCM|QCS)[0-9]{4}[A-Z\\-]*)"),

        // MediaTek SoCs & PMIC/RF: MT61xx, MT63xx, MT65xx, MT66xx, MT67xx, MT68xx, MT69xx (keeps Micron MT62 safe!)
        Pattern.compile("^(MT6[1356789][0-9]{2}[A-Z0-9\\-]*)"),

        // Samsung Exynos (S5E...) & Google Tensor (GS..., ZGS...)
        Pattern.compile("^(S5E[0-9]{4}[A-Z0-9\\-]*)"),
        Pattern.compile("^(Z?GS[0-9]{2,4}[A-Z]*)"),

        // Unisoc / Spreadtrum & HiSilicon Kirin
        Pattern.compile("^(UMS[0-9]{4}[A-Z]*)"),
        Pattern.compile("^((SC98|SC77)[0-9A-Z]{2,8})"),
        Pattern.compile("^(HI(36|62|64|65)[0-9A-Z]{2,8})"),

        // Apple A-Series / M-Series SoCs & Apple/Dialog PMIC/PD ICs
        Pattern.compile("^(APL[0-9A-Z]{4,8})"),
        Pattern.compile("^(33[89]S[0-9]{4,6})"),
        Pattern.compile("^((CD321|SN26)[0-9A-Z]{2,8})"),

        // Qualcomm / Samsung / TI / Southchip / Silergy PMIC & Charging ICs
        Pattern.compile("^(PM(I|K)?[0-9]{3,4}[A-Z0-9\\-]*)"),
        Pattern.compile("^(SMB[0-9]{4}[A-Z]*)"),
        Pattern.compile("^(S2(MP|MU|DO)[0-9A-Z]{2,8})"),
        Pattern.compile("^((BQ25|SC85|SY69)[0-9A-Z]{2,8})"),

        // RF Transceivers, Wi-Fi/BT, PAMiD Power Amplifiers & Audio Amps
        Pattern.compile("^((SDR|WCN|QET|WCD)[0-9A-Z]{3,8})"),
        Pattern.compile("^((SKY5|SKY7|QM7|QM5)[0-9A-Z\\-]{3,10})"),
        Pattern.compile("^(BCM43[0-9A-Z]{2,8})"),
        Pattern.compile("^((TFA98|CS35L)[0-9A-Z]{2,8})"),

        // BIOS SPI: W25Q..., MX25..., GD25...
        Pattern.compile("^((W25Q|MX25|GD25)[0-9A-Z]{4,10})")
    )

    private fun isLikelyMemoryCode(code: String): Boolean {
        val clean = cleanLaserCandidate(code)
        if (NON_MEMORY_IC_PATTERNS.any { it.matcher(clean).find() }) return false
        if (MEMORY_IC_PATTERNS.any { it.matcher(clean).find() }) return true
        val decoded = IcDecoderEngine.decode(clean)
        val typeLower = decoded.chipType.lowercase(Locale.ROOT)
        return typeLower.contains("emmc") ||
            typeLower.contains("emcp") ||
            typeLower.contains("ufs") ||
            typeLower.contains("umcp") ||
            typeLower.contains("nand") ||
            typeLower.contains("ssd") ||
            typeLower.contains("lpddr") ||
            typeLower.contains("ram") ||
            typeLower.contains("rom")
    }

    /**
     * Maps the centered resizable UI reticle (widthFraction x heightFraction of viewfinder)
     * into upright image coordinates assuming PreviewView.ScaleType.FILL_CENTER.
     */
    fun computeFillCenterRoiRect(
        imageWidth: Int,
        imageHeight: Int,
        viewWidth: Float,
        viewHeight: Float,
        widthFraction: Float,
        heightFraction: Float
    ): RectF {
        val wFrac = widthFraction.coerceIn(0.15f, 1.0f)
        val hFrac = heightFraction.coerceIn(0.15f, 1.0f)

        if (imageWidth <= 0 || imageHeight <= 0 || viewWidth <= 0f || viewHeight <= 0f) {
            val cropW = imageWidth * wFrac
            val cropH = imageHeight * hFrac
            val left = ((imageWidth - cropW) / 2f).coerceAtLeast(0f)
            val top = ((imageHeight - cropH) / 2f).coerceAtLeast(0f)
            return RectF(left, top, left + cropW, top + cropH)
        }

        val scale = maxOf(viewWidth / imageWidth.toFloat(), viewHeight / imageHeight.toFloat())
        val visibleImgW = (viewWidth / scale).coerceAtMost(imageWidth.toFloat())
        val visibleImgH = (viewHeight / scale).coerceAtMost(imageHeight.toFloat())

        val roiW = visibleImgW * wFrac
        val roiH = visibleImgH * hFrac
        val left = ((imageWidth - roiW) / 2f).coerceIn(0f, imageWidth.toFloat())
        val top = ((imageHeight - roiH) / 2f).coerceIn(0f, imageHeight.toFloat())
        val right = (left + roiW).coerceIn(left, imageWidth.toFloat())
        val bottom = (top + roiH).coerceIn(top, imageHeight.toFloat())

        return RectF(left, top, right, bottom)
    }

    /**
     * Crops an upright captured Bitmap cleanly to the exact resized scanner window ROI.
     */
    fun cropBitmapToRoi(
        uprightBitmap: Bitmap,
        viewWidth: Float,
        viewHeight: Float,
        widthFraction: Float,
        heightFraction: Float
    ): Bitmap {
        val roi = computeFillCenterRoiRect(
            imageWidth = uprightBitmap.width,
            imageHeight = uprightBitmap.height,
            viewWidth = viewWidth,
            viewHeight = viewHeight,
            widthFraction = widthFraction,
            heightFraction = heightFraction
        )
        val x = roi.left.toInt().coerceIn(0, (uprightBitmap.width - 32).coerceAtLeast(0))
        val y = roi.top.toInt().coerceIn(0, (uprightBitmap.height - 32).coerceAtLeast(0))
        val w = roi.width().toInt().coerceIn(32.coerceAtMost(uprightBitmap.width - x), uprightBitmap.width - x)
        val h = roi.height().toInt().coerceIn(32.coerceAtMost(uprightBitmap.height - y), uprightBitmap.height - y)
        return Bitmap.createBitmap(uprightBitmap, x, y, w, h)
    }

    /**
     * Extracts and strictly verifies candidate IC part numbers from ML Kit Text Recognition result.
     * When [roiRect] is supplied, ignores all text lines outside the user's resized scanner window
     * and prioritizes lines closest to the window center.
     */
    fun extractVerifiedCandidateFromVisionText(
        visionText: Text,
        roiRect: RectF? = null,
        memoryOnly: Boolean = false
    ): String? {
        data class LineCandidate(val text: String, val distToCenter: Float)

        val collected = mutableListOf<LineCandidate>()
        val centerX = roiRect?.centerX() ?: 0f
        val centerY = roiRect?.centerY() ?: 0f

        for (block in visionText.textBlocks) {
            for (line in block.lines) {
                val box = line.boundingBox
                if (roiRect != null && box != null) {
                    val cx = box.exactCenterX()
                    val cy = box.exactCenterY()
                    // Ignore neighboring chips completely outside the resized scanner window
                    if (!roiRect.contains(cx, cy)) {
                        continue
                    }
                    val dist = abs(cx - centerX) + abs(cy - centerY)
                    collected.add(LineCandidate(line.text.trim(), dist))
                } else {
                    collected.add(LineCandidate(line.text.trim(), 0f))
                }
            }
        }

        if (roiRect != null && collected.size > 1) {
            collected.sortBy { it.distToCenter }
        }

        return evaluateCandidateLines(collected.map { it.text }, memoryOnly = memoryOnly)
    }

    private fun findDictionaryMatch(clean: String, memoryOnly: Boolean): String? {
        val snapshot = getLookupSnapshot()
        val exact = snapshot.allCodesUpperMap[clean]
        if (exact != null && (!memoryOnly || isLikelyMemoryCode(exact))) {
            return exact
        }

        val candidates = ArrayList<String>(4)
        candidates.add(clean)
        candidates.addAll(IcDecoderEngine.buildLaserAliasVariants(clean))

        for (candidate in candidates) {
            if (candidate != clean) {
                val aliasExact = snapshot.allCodesUpperMap[candidate]
                if (aliasExact != null && (!memoryOnly || isLikelyMemoryCode(aliasExact))) {
                    return aliasExact
                }
            }
            if (candidate.length >= 6) {
                val baseKey = candidate.substringBefore("-")
                val baseMatch = snapshot.baseCodeToFullMap[baseKey]
                if (baseMatch != null && (!memoryOnly || isLikelyMemoryCode(baseMatch))) {
                    return baseMatch
                }

                // Prefix / dashless fallback match for truncated laser prints (only >= 7 chars to stay fast & accurate)
                if (candidate.length >= 7) {
                    val candDashless = candidate.replace("-", "")
                    val prefixEntry = snapshot.allCodesUpperMap.entries.firstOrNull { (keyUpper, _) ->
                        val keyBase = keyUpper.substringBefore("-")
                        val keyDashless = keyUpper.replace("-", "")
                        keyUpper.startsWith(candidate) ||
                            candidate.startsWith(keyBase) ||
                            keyDashless.startsWith(candDashless) ||
                            candDashless.startsWith(keyDashless)
                    }
                    if (prefixEntry != null && (!memoryOnly || isLikelyMemoryCode(prefixEntry.value))) {
                        return prefixEntry.value
                    }
                }
            }
        }
        return null
    }

    /**
     * Evaluates list of detected text lines against exact O(1) dictionary and genuine IC syntax patterns.
     */
    fun evaluateCandidateLines(lines: List<String>, memoryOnly: Boolean = false): String? {
        // Pass 1: Fast O(1) check against exact database, base-code map, or laser-OCR alias
        for (rawLine in lines) {
            val clean = cleanLaserCandidate(rawLine)
            if (clean.length < 4 || isIgnoredWord(clean)) continue
            findDictionaryMatch(clean, memoryOnly)?.let { return it }
        }

        // Pass 2: Check against strict manufacturer memory IC patterns first
        for (rawLine in lines) {
            val clean = cleanLaserCandidate(rawLine)
            if (clean.length < 4 || isIgnoredWord(clean)) continue

            for (pattern in MEMORY_IC_PATTERNS) {
                val matcher = pattern.matcher(clean)
                if (matcher.find()) {
                    val matchedGroup = matcher.group(1) ?: clean
                    if (matchedGroup.length in 5..25) {
                        return matchedGroup
                    }
                }
            }
        }

        // Pass 3: Check non-memory patterns (SoCs / BIOS) only if memoryOnly is off
        if (!memoryOnly) {
            for (rawLine in lines) {
                val clean = cleanLaserCandidate(rawLine)
                if (clean.length < 4 || isIgnoredWord(clean)) continue

                for (pattern in NON_MEMORY_IC_PATTERNS) {
                    val matcher = pattern.matcher(clean)
                    if (matcher.find()) {
                        val matchedGroup = matcher.group(1) ?: clean
                        if (matchedGroup.length in 5..25) {
                            return matchedGroup
                        }
                    }
                }
            }
        }

        return null
    }

    /**
     * Collects ALL verified IC part codes visible in OCR lines (for Multi-Chip Board Scan).
     * Memory ICs (Storage + Discrete RAM) are checked first, followed by CPU/SoC/Other chips.
     */
    fun evaluateAllCandidateLines(lines: List<String>, memoryOnly: Boolean = false): List<String> {
        val found = LinkedHashSet<String>()

        fun matchSingleLine(rawLine: String): String? {
            val clean = cleanLaserCandidate(rawLine)
            if (clean.length < 4 || isIgnoredWord(clean)) return null

            findDictionaryMatch(clean, memoryOnly)?.let { return it }

            for (pattern in MEMORY_IC_PATTERNS) {
                val matcher = pattern.matcher(clean)
                if (matcher.find()) {
                    val matchedGroup = matcher.group(1) ?: clean
                    if (matchedGroup.length in 5..25) return matchedGroup
                }
            }

            if (!memoryOnly) {
                for (pattern in NON_MEMORY_IC_PATTERNS) {
                    val matcher = pattern.matcher(clean)
                    if (matcher.find()) {
                        val matchedGroup = matcher.group(1) ?: clean
                        if (matchedGroup.length in 5..25) return matchedGroup
                    }
                }
            }
            return null
        }

        for (rawLine in lines) {
            val match = matchSingleLine(rawLine)
            if (match != null) {
                found.add(match)
                if (found.size >= 8) break
            }
        }
        return found.toList()
    }

    fun extractAllVerifiedCandidatesFromVisionText(
        visionText: Text,
        roiRect: RectF? = null,
        memoryOnly: Boolean = false
    ): List<String> {
        val collected = mutableListOf<String>()
        for (block in visionText.textBlocks) {
            for (line in block.lines) {
                val box = line.boundingBox
                if (roiRect != null && box != null) {
                    if (!roiRect.contains(box.exactCenterX(), box.exactCenterY())) continue
                }
                collected.add(line.text.trim())
            }
        }
        return evaluateAllCandidateLines(collected, memoryOnly = memoryOnly)
    }

    /**
     * Converts a list of detected chip part codes into a Multi-Chip Board evaluation.
     * STRICT MANDI RULE: Full mobile boards sell ONLY by Storage (ROM) capacity.
     * Discrete RAM chips & CPU/PMIC/RF chips contribute Rs. 0 to the board total.
     */
    fun buildMultiChipBoardResult(
        candidateCodes: List<String>,
        rawFallbackText: String = "",
        method: String = "Multi-Chip Board Scanner"
    ): IcScanResult {
        val seenCanonical = LinkedHashSet<String>()
        val detected = mutableListOf<BoardDetectedChip>()

        for (code in candidateCodes) {
            val clean = cleanLaserCandidate(code)
            if (clean.length < 4) continue
            val decoded = IcDecoderEngine.decode(clean)
            if (decoded.manufacturer == "Standard JEDEC / Mobile IC") continue

            val canonicalKey = decoded.partNumber.uppercase(Locale.ROOT)
            if (!seenCanonical.add(canonicalKey)) continue

            val role = when {
                IcDecoderEngine.isDiscreteRamChip(decoded) -> BoardChipRole.RAM_ONLY
                IcDecoderEngine.isStorageMemoryChip(decoded) -> BoardChipRole.STORAGE
                else -> BoardChipRole.CPU_OTHER
            }
            val storagePayablePkr = if (role == BoardChipRole.STORAGE) {
                decoded.scrapValuePkr.coerceAtLeast(0.0)
            } else {
                0.0
            }
            detected.add(
                BoardDetectedChip(
                    partNumber = decoded.partNumber,
                    decodedChip = decoded,
                    role = role,
                    storagePayablePkr = storagePayablePkr
                )
            )
        }

        if (detected.isEmpty()) {
            return IcScanResult.Unrecognized(
                rawDetectedText = rawFallbackText.take(80).ifBlank { "No verified board ICs spotted" },
                reason = "No verified mobile board memory ICs were confirmed. Zoom slightly closer to the Storage/RAM/CPU area or turn Flashlight on.",
                reasonUrdu = "بورڈ پر کوئی تصدیق شدہ آئی سی نمبر نہیں پڑھا جا سکا۔ کیمرہ تھوڑا قریب کریں یا فلیش لائٹ آن کریں۔"
            )
        }

        val sorted = detected.sortedBy {
            when (it.role) {
                BoardChipRole.STORAGE -> 0
                BoardChipRole.RAM_ONLY -> 1
                BoardChipRole.CPU_OTHER -> 2
            }
        }
        val storageTotal = sorted
            .filter { it.role == BoardChipRole.STORAGE }
            .sumOf { it.storagePayablePkr }

        return IcScanResult.MultiChipBoard(
            chips = sorted,
            storageOnlyTotalPkr = storageTotal,
            method = method
        )
    }

    /**
     * Clean up typical camera OCR noise from laser etchings.
     */
    fun cleanLaserCandidate(raw: String): String {
        return raw.uppercase(Locale.ROOT)
            .replace(" ", "")
            .replace("_", "-")
            .replace("—", "-")
            .replace("–", "-")
            .replace(".", "")
            .replace(",", "")
            .replace(":", "")
            .replace(";", "")
            .replace("'", "")
            .replace("\"", "")
            .trim()
    }

    private fun isIgnoredWord(word: String): Boolean {
        if (word in IGNORED_WORDS) return true
        if (word.all { it.isDigit() }) return true
        if (word.length <= 3) return true
        return false
    }

    /**
     * Complete 100% offline verification pipeline using multi-pass On-Device ML Kit OCR:
     * 1. Original high-res crop
     * 2. High-contrast grayscale filter (sharpens faint laser markings)
     * 3. Inverted contrast grayscale filter (helps light-on-dark epoxy etching)
     * 4. 90-degree rotated crop (if IC orientation is vertical)
     */
    suspend fun processCapturedChipImage(
        bitmap: Bitmap,
        memoryOnly: Boolean = false
    ): IcScanResult = withContext(Dispatchers.IO) {
        val rawTextSamples = mutableListOf<String>()

        try {
            // Pass 1: Original cropped bitmap
            val pass1Text = recognizer.process(InputImage.fromBitmap(bitmap, 0)).await()
            val pass1Raw = pass1Text.textBlocks.joinToString(" ") { it.text }
            if (pass1Raw.isNotBlank()) rawTextSamples.add(pass1Raw)

            val cand1 = extractVerifiedCandidateFromVisionText(pass1Text, memoryOnly = memoryOnly)
            if (cand1 != null) {
                val decoded = IcDecoderEngine.decode(cand1)
                if (decoded.manufacturer != "Standard JEDEC / Mobile IC") {
                    return@withContext IcScanResult.Verified(
                        partNumber = cand1,
                        decodedChip = decoded,
                        confidence = "VERIFIED (100% OFFLINE MATCH)",
                        method = "On-Device Optical Reader"
                    )
                }
            }

            // Pass 2: High-contrast grayscale enhancement for faint laser print
            val highContrastBmp = enhanceLaserContrast(bitmap, invert = false)
            val pass2Text = recognizer.process(InputImage.fromBitmap(highContrastBmp, 0)).await()
            highContrastBmp.recycle()
            val pass2Raw = pass2Text.textBlocks.joinToString(" ") { it.text }
            if (pass2Raw.isNotBlank()) rawTextSamples.add(pass2Raw)

            val cand2 = extractVerifiedCandidateFromVisionText(pass2Text, memoryOnly = memoryOnly)
            if (cand2 != null) {
                val decoded = IcDecoderEngine.decode(cand2)
                if (decoded.manufacturer != "Standard JEDEC / Mobile IC") {
                    return@withContext IcScanResult.Verified(
                        partNumber = cand2,
                        decodedChip = decoded,
                        confidence = "HIGH-CONTRAST VERIFIED",
                        method = "Offline Laser Enhancer"
                    )
                }
            }

            // Pass 3: Inverted grayscale contrast (white/silver etching on dark epoxy)
            val invertedBmp = enhanceLaserContrast(bitmap, invert = true)
            val pass3Text = recognizer.process(InputImage.fromBitmap(invertedBmp, 0)).await()
            invertedBmp.recycle()
            val cand3 = extractVerifiedCandidateFromVisionText(pass3Text, memoryOnly = memoryOnly)
            if (cand3 != null) {
                val decoded = IcDecoderEngine.decode(cand3)
                if (decoded.manufacturer != "Standard JEDEC / Mobile IC") {
                    return@withContext IcScanResult.Verified(
                        partNumber = cand3,
                        decodedChip = decoded,
                        confidence = "LASER INVERSE VERIFIED",
                        method = "Offline Laser Enhancer"
                    )
                }
            }

            // Pass 4: 90-degree rotated check in case IC board was held sideways
            val rotatedBmp = rotateBitmap90(bitmap)
            val pass4Text = recognizer.process(InputImage.fromBitmap(rotatedBmp, 0)).await()
            rotatedBmp.recycle()
            val cand4 = extractVerifiedCandidateFromVisionText(pass4Text, memoryOnly = memoryOnly)
            if (cand4 != null) {
                val decoded = IcDecoderEngine.decode(cand4)
                if (decoded.manufacturer != "Standard JEDEC / Mobile IC") {
                    return@withContext IcScanResult.Verified(
                        partNumber = cand4,
                        decodedChip = decoded,
                        confidence = "OPTICAL ORIENTATION MATCH",
                        method = "On-Device Optical Reader"
                    )
                }
            }

            val rawCombined = rawTextSamples.firstOrNull().orEmpty()
            Log.w(TAG, "No valid IC detected offline. Raw text was: $rawCombined")
            return@withContext IcScanResult.Unrecognized(
                rawDetectedText = rawCombined.take(80).ifBlank { "Unreadable / Blurry Laser Print" },
                reason = "No genuine mobile or laptop IC part number was confirmed in focus. Resize box tightly over the chip, use 2x Zoom or Flashlight.",
                reasonUrdu = "اس باکس میں کوئی تصدیق شدہ آئی سی نمبر نہیں ملا۔ باکس کو صرف آئی سی کے مطابق چھوٹا کریں یا 2x زوم اور لائٹ آن کریں۔"
            )

        } catch (e: Exception) {
            Log.e(TAG, "Error in processCapturedChipImage", e)
            return@withContext IcScanResult.Error(
                e.localizedMessage ?: "Scanner processing error"
            )
        }
    }

    /**
     * Multi-Chip Board OCR Pipeline:
     * Merges all verified ICs across normal, high-contrast, inverted, and 90°-rotated passes
     * so chips oriented differently on the same motherboard (e.g. horizontal CXMT + vertical CPU/eMMC)
     * are detected together and priced strictly by Storage capacity (RAM = Rs. 0).
     */
    suspend fun processMultiChipBoardImage(bitmap: Bitmap): IcScanResult = withContext(Dispatchers.IO) {
        val allCandidates = LinkedHashSet<String>()
        val rawSamples = mutableListOf<String>()

        try {
            val pass1 = recognizer.process(InputImage.fromBitmap(bitmap, 0)).await()
            val r1 = pass1.textBlocks.joinToString(" ") { it.text }
            if (r1.isNotBlank()) rawSamples.add(r1)
            allCandidates.addAll(extractAllVerifiedCandidatesFromVisionText(pass1, memoryOnly = false))

            val highContrastBmp = enhanceLaserContrast(bitmap, invert = false)
            try {
                val pass2 = recognizer.process(InputImage.fromBitmap(highContrastBmp, 0)).await()
                val r2 = pass2.textBlocks.joinToString(" ") { it.text }
                if (r2.isNotBlank()) rawSamples.add(r2)
                allCandidates.addAll(extractAllVerifiedCandidatesFromVisionText(pass2, memoryOnly = false))
            } finally {
                highContrastBmp.recycle()
            }

            val invertedBmp = enhanceLaserContrast(bitmap, invert = true)
            try {
                val pass3 = recognizer.process(InputImage.fromBitmap(invertedBmp, 0)).await()
                allCandidates.addAll(extractAllVerifiedCandidatesFromVisionText(pass3, memoryOnly = false))
            } finally {
                invertedBmp.recycle()
            }

            val rotatedBmp = rotateBitmap90(bitmap)
            try {
                val pass4 = recognizer.process(InputImage.fromBitmap(rotatedBmp, 0)).await()
                allCandidates.addAll(extractAllVerifiedCandidatesFromVisionText(pass4, memoryOnly = false))
            } finally {
                rotatedBmp.recycle()
            }

            buildMultiChipBoardResult(
                candidateCodes = allCandidates.toList(),
                rawFallbackText = rawSamples.firstOrNull().orEmpty(),
                method = "Multi-Pass Full Board Scan"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error in processMultiChipBoardImage", e)
            IcScanResult.Error(e.localizedMessage ?: "Multi-chip board scan failed")
        }
    }

    private fun enhanceLaserContrast(src: Bitmap, invert: Boolean): Bitmap {
        val result = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val paint = Paint()

        // Convert to grayscale and boost contrast to isolate laser markings
        val grayMatrix = ColorMatrix().apply { setSaturation(0f) }
        val contrast = 2.4f
        val translate = (-0.5f * contrast + 0.5f) * 255f
        val contrastMatrix = if (invert) {
            ColorMatrix(
                floatArrayOf(
                    -contrast, 0f, 0f, 0f, 255f - translate,
                    0f, -contrast, 0f, 0f, 255f - translate,
                    0f, 0f, -contrast, 0f, 255f - translate,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        } else {
            ColorMatrix(
                floatArrayOf(
                    contrast, 0f, 0f, 0f, translate,
                    0f, contrast, 0f, 0f, translate,
                    0f, 0f, contrast, 0f, translate,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        }
        grayMatrix.postConcat(contrastMatrix)
        paint.colorFilter = ColorMatrixColorFilter(grayMatrix)
        canvas.drawBitmap(src, 0f, 0f, paint)
        return result
    }

    private fun rotateBitmap90(src: Bitmap): Bitmap {
        val matrix = Matrix().apply { postRotate(90f) }
        return Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
    }
}
