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
 * and O(1) 1,600+ chip dictionary verification.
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

    /**
     * Returns true when [code] (or its OCR laser-alias variant) matches an exact curated part
     * number in the verified database snapshot, allowing immediate 1-frame live verification lock.
     */
    fun isExactDatabaseCode(code: String): Boolean {
        val clean = cleanLaserCandidate(code)
        if (clean.length < 4) return false
        val snapshot = getLookupSnapshot()
        if (snapshot.allCodesUpperMap.containsKey(clean) || snapshot.baseCodeToFullMap.containsKey(clean)) {
            return true
        }
        return IcDecoderEngine.buildLaserAliasVariants(clean).any { alias ->
            snapshot.allCodesUpperMap.containsKey(alias) || snapshot.baseCodeToFullMap.containsKey(alias)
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
        Pattern.compile("^(H5[48][0-9A-Z]{7,16})"),
        Pattern.compile("^(HFM[0-9A-Z]{7,15})"),
        Pattern.compile("^(HN[0-9A-Z]{7,14})"),

        // Micron Technology: MT29..., MTFC..., MTFD..., MT53..., MT62..., FBGA short codes (JW/JY/JZ/J9/JQ/D9/D8/NY)
        Pattern.compile("^(MT29[0-9A-Z]{8,16}(-[0-9A-Z]+)?)"),
        Pattern.compile("^(MTFC[0-9A-Z]{7,14}(-[0-9A-Z]+)?)"),
        Pattern.compile("^(MTFD[0-9A-Z]{7,14})"),
        Pattern.compile("^(MT(53|62)[0-9A-Z]{7,16}(-[0-9A-Z]+)?)"),
        Pattern.compile("^(J[WYZ9Q][0-9A-Z]{3})"),
        Pattern.compile("^(D[89][0-9A-Z]{3})"),
        Pattern.compile("^(NY[0-9]{3}[0-9A-Z]?)"),

        // Kioxia / Toshiba: THG..., KBG..., M-CT14...
        Pattern.compile("^(THG[0-9A-Z]{8,16})"),
        Pattern.compile("^(M-?CT14[0-9A-Z]{4,14}(-[0-9A-Z])?)"),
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

        // CXMT (ChangXin Memory), Nanya Technology & Elpida Memory Discrete RAM:
        Pattern.compile("^(CXD[BC][0-9A-Z\\-]{5,15})"),
        Pattern.compile("^(NT(6A|5C)[0-9A-Z\\-]{5,14})"),
        Pattern.compile("^(ED(FA|FB|FM|B8)[0-9A-Z]{5,12})"),

        // Rayson: RS70..., RS1G..., RS768...
        Pattern.compile("^(RS(70|1G|768)[0-9A-Z\\-]{5,16})"),

        // SCY: E32G..., E64G..., E128..., E256..., E512...
        Pattern.compile("^(E(32|64|128|256|512)[GC][0-9A-Z]{5,14})"),

        // Hiksemi / UNIC / Kowin
        Pattern.compile("^(HSEMS[0-9A-Z]{6,14})"),
        Pattern.compile("^(UN(MEN|PVN)[0-9A-Z]{6,14})")
    )

    // Non-memory chips (CPU/SoC, PMIC, Charging, RF, NFC, Audio, SSD Controllers, BIOS SPI)
    private val NON_MEMORY_IC_PATTERNS = listOf(
        // NVMe SSD Controllers (contain no internal NAND flash) — MUST check before Qualcomm SM
        Pattern.compile("^(SM226[0-9A-Z\\-]{1,8})"),
        Pattern.compile("^(PS50[0-9A-Z\\-]{4,12})"),

        // Intel Cellular Modems (PMB99..., XMM7...) — MUST check before Qualcomm PM
        Pattern.compile("^(PMB99[0-9A-Z]{2,6})"),
        Pattern.compile("^(XMM7[0-9A-Z]{2,6})"),

        // Qualcomm SoCs: SM..., SDM..., MSM..., QCM..., QCS...
        Pattern.compile("^((SM|SDM|MSM|QCM|QCS)[0-9]{4}[A-Z\\-]*)"),

        // MediaTek SoCs & PMIC/RF: MT61xx, MT63xx, MT65xx, MT66xx, MT67xx, MT68xx, MT69xx (keeps Micron MT62 safe!)
        Pattern.compile("^(MT6[1356789][0-9]{2}[A-Z0-9\\-]*)"),

        // Samsung Exynos (S5E...) & Google Tensor (GS101-GS401)
        Pattern.compile("^(S5E[0-9]{4}[A-Z0-9\\-]*)"),
        Pattern.compile("^(GS[1-4]01[A-Z0-9]*)"),

        // Unisoc / Spreadtrum & HiSilicon Kirin
        Pattern.compile("^(UMS[0-9]{4}[A-Z]*)"),
        Pattern.compile("^((SC98|SC77)[0-9A-Z]{2,8})"),
        Pattern.compile("^(HI(36|62|64|65)[0-9A-Z]{2,8})"),

        // Apple A-Series / M-Series SoCs & Apple/Dialog PMIC/PD ICs
        Pattern.compile("^(APL[0-9A-Z]{4,8})"),
        Pattern.compile("^(33[89]S[0-9]{4,8})"),
        Pattern.compile("^((CD321|SN26)[0-9A-Z]{2,8})"),

        // Qualcomm / Samsung / TI / Southchip / Silergy / Cirrus Haptic PMIC & Charging ICs
        Pattern.compile("^(PM(I|K)?[0-9]{3,4}[A-Z0-9\\-]*)"),
        Pattern.compile("^(SMB[0-9]{4}[A-Z]*)"),
        Pattern.compile("^(S2(MP|MU|DO)[0-9A-Z]{2,8})"),
        Pattern.compile("^((BQ25|TPS659|SC85|SY69|CS40L)[0-9A-Z]{2,8})"),

        // RF Transceivers, 5G Modems, Wi-Fi/BT, NFC, Audio Amps & Codecs
        Pattern.compile("^((SDR|SDX|WCN|QET|QPM|QDM|WCD)[0-9A-Z]{2,8})"),
        Pattern.compile("^((SKY5|SKY7|QM7|QM5)[0-9A-Z\\-]{3,10})"),
        Pattern.compile("^(BCM43[0-9A-Z]{2,8})"),
        Pattern.compile("^(LBEE5[0-9A-Z]{4,8})"),
        Pattern.compile("^((TFA98|CS35L|PN55|SN110|SN220|ST54|ST21NFC)[0-9A-Z]{0,8})"),
        Pattern.compile("^((ALC25|ALC32|RTL811)[0-9A-Z]{1,6})"),

        // BIOS SPI NOR Flash: W25Q..., MX25..., GD25..., IS25...
        Pattern.compile("^((W25Q|MX25|GD25|IS25)[0-9A-Z]{4,10})")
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
     * Maps the resizable UI reticle (widthFraction x heightFraction of viewfinder)
     * centered horizontally and positioned at [centerYFraction] vertically
     * into upright image coordinates assuming PreviewView.ScaleType.FILL_CENTER.
     */
    fun computeFillCenterRoiRect(
        imageWidth: Int,
        imageHeight: Int,
        viewWidth: Float,
        viewHeight: Float,
        widthFraction: Float,
        heightFraction: Float,
        centerYFraction: Float = 0.5f
    ): RectF {
        val wFrac = widthFraction.coerceIn(0.15f, 1.0f)
        val hFrac = heightFraction.coerceIn(0.10f, 1.0f)
        val cYFrac = centerYFraction.coerceIn(0.15f, 0.85f)

        if (imageWidth <= 0 || imageHeight <= 0 || viewWidth <= 0f || viewHeight <= 0f) {
            val cropW = imageWidth * wFrac
            val cropH = imageHeight * hFrac
            val left = ((imageWidth - cropW) / 2f).coerceAtLeast(0f)
            val top = (imageHeight * cYFrac - cropH / 2f)
                .coerceIn(0f, (imageHeight - cropH).coerceAtLeast(0f))
            return RectF(left, top, left + cropW, top + cropH)
        }

        val scale = maxOf(viewWidth / imageWidth.toFloat(), viewHeight / imageHeight.toFloat())
        val visibleImgW = (viewWidth / scale).coerceAtMost(imageWidth.toFloat())
        val visibleImgH = (viewHeight / scale).coerceAtMost(imageHeight.toFloat())
        val visibleTop = (imageHeight - visibleImgH) / 2f

        val roiW = visibleImgW * wFrac
        val roiH = visibleImgH * hFrac
        val left = ((imageWidth - roiW) / 2f).coerceIn(0f, imageWidth.toFloat())
        val centerImgY = visibleTop + visibleImgH * cYFrac
        val top = (centerImgY - roiH / 2f).coerceIn(0f, (imageHeight - roiH).coerceAtLeast(0f))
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
        heightFraction: Float,
        centerYFraction: Float = 0.5f
    ): Bitmap {
        val roi = computeFillCenterRoiRect(
            imageWidth = uprightBitmap.width,
            imageHeight = uprightBitmap.height,
            viewWidth = viewWidth,
            viewHeight = viewHeight,
            widthFraction = widthFraction,
            heightFraction = heightFraction,
            centerYFraction = centerYFraction
        )
        val x = roi.left.toInt().coerceIn(0, (uprightBitmap.width - 32).coerceAtLeast(0))
        val y = roi.top.toInt().coerceIn(0, (uprightBitmap.height - 32).coerceAtLeast(0))
        val w = roi.width().toInt().coerceIn(32.coerceAtMost(uprightBitmap.width - x), uprightBitmap.width - x)
        val h = roi.height().toInt().coerceIn(32.coerceAtMost(uprightBitmap.height - y), uprightBitmap.height - y)
        return Bitmap.createBitmap(uprightBitmap, x, y, w, h)
    }

    /**
     * Expands raw OCR lines within a TextBlock to also reconstruct:
     *  - space-separated tokens on the same line (e.g. "SAMSUNG KM8V8001JM KOREA")
     *  - adjacent split tokens (e.g. "SDINBDG4 64G" -> "SDINBDG4-64G")
     *  - 2-line wrapped IC codes (e.g. "KM8V8" + "001JM-B813" -> "KM8V8001JM-B813")
     */
    fun expandBlockLinesToCandidates(blockLines: List<String>): List<String> {
        val candidates = LinkedHashSet<String>()
        val trimmed = blockLines.map { it.trim() }.filter { it.isNotEmpty() }
        for (i in trimmed.indices) {
            val line = trimmed[i]
            candidates.add(line)

            val tokens = line.split(Regex("\\s+")).filter { it.length >= 2 }
            for (t in tokens) {
                if (t.length >= 4) candidates.add(t)
            }
            for (k in 0 until tokens.size - 1) {
                val t1 = tokens[k].trimEnd('-')
                val t2 = tokens[k + 1].trimStart('-')
                if (t1.length >= 3 && t2.length >= 2) {
                    candidates.add("$t1$t2")
                    candidates.add("$t1-$t2")
                }
            }
            // Join 3 space-separated fragments on the same line (e.g. "KM8V8 001JM B813")
            for (k in 0 until tokens.size - 2) {
                val t1 = tokens[k].trimEnd('-')
                val t2 = tokens[k + 1].trim('-')
                val t3 = tokens[k + 2].trimStart('-')
                if (t1.length >= 2 && t2.length >= 2 && t3.length >= 2) {
                    candidates.add("$t1$t2$t3")
                    candidates.add("$t1$t2-$t3")
                }
            }

            if (i + 1 < trimmed.size) {
                val nextLine = trimmed[i + 1]
                val nextTokens = nextLine.split(Regex("\\s+")).filter { it.isNotEmpty() }
                val firstTok1 = tokens.firstOrNull().orEmpty()
                val lastTok1 = tokens.lastOrNull().orEmpty()
                val firstTok2 = nextTokens.firstOrNull().orEmpty()
                if (line.length in 3..14 && nextLine.length in 3..16) {
                    candidates.add("$line$nextLine")
                    candidates.add("$line-$nextLine")
                }
                if (firstTok1.length in 3..12 && firstTok2.length in 3..14) {
                    candidates.add("$firstTok1$firstTok2")
                    candidates.add("$firstTok1-$firstTok2")
                }
                if (lastTok1.length in 3..12 && lastTok1 != firstTok1 && firstTok2.length in 3..14) {
                    candidates.add("$lastTok1$firstTok2")
                    candidates.add("$lastTok1-$firstTok2")
                }
            }

            // Reconstruct 3-line stacked BGA chip codes (e.g. "KM8V8" / "001JM" / "B813")
            if (i + 2 < trimmed.size) {
                val l2 = trimmed[i + 1]
                val l3 = trimmed[i + 2]
                if (line.length in 2..10 && l2.length in 2..10 && l3.length in 2..10) {
                    candidates.add("$line$l2$l3")
                    candidates.add("$line$l2-$l3")
                }
            }
        }
        return candidates.toList()
    }

    /**
     * Evaluates grouped TextBlock lines with multi-line IC reconstruction.
     */
    fun evaluateMultiLineOcrBlocks(
        blockLines: List<List<String>>,
        memoryOnly: Boolean = false
    ): String? {
        val expanded = LinkedHashSet<String>()
        for (lines in blockLines) {
            expanded.addAll(expandBlockLinesToCandidates(lines))
        }
        return evaluateCandidateLines(expanded.toList(), memoryOnly = memoryOnly)
    }

    fun evaluateAllMultiLineOcrBlocks(
        blockLines: List<List<String>>,
        memoryOnly: Boolean = false
    ): List<String> {
        val expanded = LinkedHashSet<String>()
        for (lines in blockLines) {
            expanded.addAll(expandBlockLinesToCandidates(lines))
        }
        return evaluateAllCandidateLines(expanded.toList(), memoryOnly = memoryOnly)
    }

    /**
     * Extracts and strictly verifies candidate IC part numbers from ML Kit Text Recognition result.
     * Supports 2-line wrapped markings, token splitting inside lines, and strict ROI filtering.
     */
    fun extractVerifiedCandidateFromVisionText(
        visionText: Text,
        roiRect: RectF? = null,
        memoryOnly: Boolean = false
    ): String? {
        data class BlockGroup(val lines: List<String>, val distToCenter: Float)

        val groups = mutableListOf<BlockGroup>()
        val centerX = roiRect?.centerX() ?: 0f
        val centerY = roiRect?.centerY() ?: 0f

        val paddedRoi = roiRect?.let {
            val padX = it.width() * 0.10f
            val padY = it.height() * 0.10f
            RectF(it.left - padX, it.top - padY, it.right + padX, it.bottom + padY)
        }

        for (block in visionText.textBlocks) {
            val blockLines = mutableListOf<String>()
            var bestDist = Float.MAX_VALUE
            for (line in block.lines) {
                val box = line.boundingBox
                if (paddedRoi != null && box != null) {
                    val cx = box.exactCenterX()
                    val cy = box.exactCenterY()
                    // Ignore neighboring chips completely outside the padded scanner window
                    if (!paddedRoi.contains(cx, cy)) {
                        continue
                    }
                    val dist = abs(cx - centerX) + abs(cy - centerY)
                    if (dist < bestDist) bestDist = dist
                } else {
                    bestDist = 0f
                }
                val txt = line.text.trim()
                if (txt.isNotEmpty()) blockLines.add(txt)
            }
            if (blockLines.isNotEmpty()) {
                groups.add(BlockGroup(blockLines, bestDist))
            }
        }

        if (roiRect != null && groups.size > 1) {
            groups.sortBy { it.distToCenter }
        }

        return evaluateMultiLineOcrBlocks(groups.map { it.lines }, memoryOnly = memoryOnly)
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
                            (keyBase.length >= 6 && candidate.startsWith(keyBase)) ||
                            keyDashless.startsWith(candDashless) ||
                            (keyDashless.length >= 6 && candDashless.startsWith(keyDashless))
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
        val groups = mutableListOf<List<String>>()
        for (block in visionText.textBlocks) {
            val blockLines = mutableListOf<String>()
            for (line in block.lines) {
                val box = line.boundingBox
                if (roiRect != null && box != null) {
                    if (!roiRect.contains(box.exactCenterX(), box.exactCenterY())) continue
                }
                val txt = line.text.trim()
                if (txt.isNotEmpty()) blockLines.add(txt)
            }
            if (blockLines.isNotEmpty()) {
                groups.add(blockLines)
            }
        }
        return evaluateAllMultiLineOcrBlocks(groups, memoryOnly = memoryOnly)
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

    private fun ensureSoftwareArgb8888(bmp: Bitmap): Bitmap {
        if (bmp.isRecycled) return bmp
        if (bmp.config == Bitmap.Config.ARGB_8888) return bmp
        return bmp.copy(Bitmap.Config.ARGB_8888, false) ?: bmp
    }

    private suspend fun processMlKitBitmap(bmp: Bitmap, rotationDegrees: Int = 0): Text {
        val safeBmp = ensureSoftwareArgb8888(bmp)
        return recognizer.process(InputImage.fromBitmap(safeBmp, rotationDegrees)).await()
    }

    /**
     * Complete 100% offline verification pipeline using upgraded multi-pass On-Device ML Kit OCR:
     * 1. Smart-upscaled high-resolution crop (0°)
     * 2. Sharpened + High-contrast grayscale filter (0°)
     * 3. Sharpened + Inverted contrast grayscale filter (0°, white/gold etching on black epoxy)
     * 4. 90°, 180°, and 270° rotated high-contrast checks (any board angle)
     */
    suspend fun processCapturedChipImage(
        bitmap: Bitmap,
        memoryOnly: Boolean = false
    ): IcScanResult = withContext(Dispatchers.IO) {
        val rawTextSamples = mutableListOf<String>()
        val workingBmp = ensureSoftwareArgb8888(upscaleBitmapForOcrIfSmall(bitmap))
        var sharpenedBmp: Bitmap? = null
        var highContrastBmp: Bitmap? = null
        var invertedBmp: Bitmap? = null

        try {
            // Pass 1: Upscaled original crop
            val pass1Text = processMlKitBitmap(workingBmp)
            val pass1Raw = pass1Text.textBlocks.joinToString(" ") { it.text }
            if (pass1Raw.isNotBlank()) rawTextSamples.add(pass1Raw)

            extractVerifiedCandidateFromVisionText(pass1Text, memoryOnly = memoryOnly)?.let { cand ->
                val decoded = IcDecoderEngine.decode(cand)
                if (decoded.manufacturer != "Standard JEDEC / Mobile IC") {
                    return@withContext IcScanResult.Verified(
                        partNumber = cand,
                        decodedChip = decoded,
                        confidence = "VERIFIED (100% OFFLINE MATCH)",
                        method = "HD Optical Laser OCR"
                    )
                }
            }

            // Compute unsharp luminance base ONCE for both contrast and inverted passes
            val sharpBase = applyUnsharpLaserFilter(workingBmp)
            if (sharpBase !== workingBmp) sharpenedBmp = sharpBase

            // Pass 2: Sharpened + High-contrast grayscale enhancement for faint laser print
            highContrastBmp = applyContrastFilter(sharpBase, invert = false)
            val pass2Text = processMlKitBitmap(highContrastBmp)
            val pass2Raw = pass2Text.textBlocks.joinToString(" ") { it.text }
            if (pass2Raw.isNotBlank()) rawTextSamples.add(pass2Raw)

            extractVerifiedCandidateFromVisionText(pass2Text, memoryOnly = memoryOnly)?.let { cand ->
                val decoded = IcDecoderEngine.decode(cand)
                if (decoded.manufacturer != "Standard JEDEC / Mobile IC") {
                    return@withContext IcScanResult.Verified(
                        partNumber = cand,
                        decodedChip = decoded,
                        confidence = "HIGH-CONTRAST VERIFIED",
                        method = "Sharpened Laser Enhancer"
                    )
                }
            }

            // Pass 3: Upright inverted laser print (white/silver etching on black epoxy)
            invertedBmp = applyContrastFilter(sharpBase, invert = true)
            val pass3Text = processMlKitBitmap(invertedBmp)
            val pass3Raw = pass3Text.textBlocks.joinToString(" ") { it.text }
            if (pass3Raw.isNotBlank()) rawTextSamples.add(pass3Raw)

            extractVerifiedCandidateFromVisionText(pass3Text, memoryOnly = memoryOnly)?.let { cand ->
                val decoded = IcDecoderEngine.decode(cand)
                if (decoded.manufacturer != "Standard JEDEC / Mobile IC") {
                    return@withContext IcScanResult.Verified(
                        partNumber = cand,
                        decodedChip = decoded,
                        confidence = "LASER INVERSE VERIFIED",
                        method = "Sharpened Laser Enhancer"
                    )
                }
            }

            // Pass 4A..4C: Zero-copy 90°, 180°, 270° rotated high-contrast passes via ML Kit metadata
            for (degrees in intArrayOf(90, 180, 270)) {
                val rotText = processMlKitBitmap(highContrastBmp, rotationDegrees = degrees)
                val rotRaw = rotText.textBlocks.joinToString(" ") { it.text }
                if (rotRaw.isNotBlank()) rawTextSamples.add(rotRaw)

                extractVerifiedCandidateFromVisionText(rotText, memoryOnly = memoryOnly)?.let { cand ->
                    val decoded = IcDecoderEngine.decode(cand)
                    if (decoded.manufacturer != "Standard JEDEC / Mobile IC") {
                        return@withContext IcScanResult.Verified(
                            partNumber = cand,
                            decodedChip = decoded,
                            confidence = "ROTATED MATCH ($degrees°)",
                            method = "360° Optical Laser Reader"
                        )
                    }
                }
            }

            val rawCombined = rawTextSamples.maxByOrNull { it.length }.orEmpty()
            Log.w(TAG, "No valid IC detected offline. Raw text was: $rawCombined")
            return@withContext IcScanResult.Unrecognized(
                rawDetectedText = rawCombined.take(100).ifBlank { "Unreadable / Blurry Laser Print" },
                reason = "No genuine mobile or laptop IC part number was confirmed in focus. Resize box tightly, turn Flashlight on, or tap AI Vision Scan.",
                reasonUrdu = "اس باکس میں تصدیق شدہ آئی سی نمبر نہیں پڑھا جا سکا۔ فلیش لائٹ آن کریں یا نیچے AI Vision Scan بٹن دبائیں۔"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error in processCapturedChipImage", e)
            return@withContext IcScanResult.Error(
                e.localizedMessage ?: "Scanner processing error"
            )
        } finally {
            invertedBmp?.let { if (it !== workingBmp && !it.isRecycled) it.recycle() }
            highContrastBmp?.let { if (it !== workingBmp && !it.isRecycled) it.recycle() }
            sharpenedBmp?.let { if (it !== workingBmp && !it.isRecycled) it.recycle() }
            if (workingBmp !== bitmap && !workingBmp.isRecycled) workingBmp.recycle()
        }
    }

    /**
     * Fast live-preview scanner for cropped ROI bitmaps:
     * Upscales small macro crops so ML Kit sees crisp glyphs, runs ultra-fast upright OCR first,
     * and alternates sharpened contrast / inverted / 90°/270°/180° passes across frames so
     * chips lock in real time without waiting on full multi-rotation cycles.
     */
    suspend fun scanLiveRoiBitmap(
        croppedRoiBitmap: Bitmap,
        memoryOnly: Boolean,
        framePassIndex: Int
    ): String? = withContext(Dispatchers.IO) {
        val workingBmp = ensureSoftwareArgb8888(
            upscaleBitmapForOcrIfSmall(croppedRoiBitmap, minTargetDim = 480, maxDim = 760)
        )
        try {
            // 1. Ultra-fast upright check on every frame
            val uprightText = processMlKitBitmap(workingBmp)
            extractVerifiedCandidateFromVisionText(uprightText, memoryOnly = memoryOnly)?.let { cand ->
                val decoded = IcDecoderEngine.decode(cand)
                if (decoded.manufacturer != "Standard JEDEC / Mobile IC") {
                    return@withContext cand
                }
            }

            // 2. Alternating fast orientation / sharpened contrast pass (0° faint -> 90° -> 0° inv -> 270° -> 180°)
            val passSlot = framePassIndex % 5
            val enhancedBmp = enhanceLaserContrast(
                src = workingBmp,
                invert = passSlot == 2,
                sharpen = passSlot == 0 || passSlot == 2
            )
            val angle = when (passSlot) {
                1 -> 90
                3 -> 270
                4 -> 180
                else -> 0
            }
            val passText = processMlKitBitmap(enhancedBmp, rotationDegrees = angle)
            if (enhancedBmp !== workingBmp && !enhancedBmp.isRecycled) enhancedBmp.recycle()
            extractVerifiedCandidateFromVisionText(passText, memoryOnly = memoryOnly)?.let { cand ->
                val decoded = IcDecoderEngine.decode(cand)
                if (decoded.manufacturer != "Standard JEDEC / Mobile IC") {
                    return@withContext cand
                }
            }
            null
        } catch (e: Exception) {
            Log.d(TAG, "Live ROI OCR frame skipped: ${e.message}")
            null
        } finally {
            if (workingBmp !== croppedRoiBitmap && !workingBmp.isRecycled) {
                workingBmp.recycle()
            }
        }
    }

    /**
     * Multi-Chip Board OCR Pipeline:
     * Merges all verified ICs across normal, sharpened high-contrast, inverted, and 90°/180°/270° rotated passes
     * so chips oriented differently on the same motherboard are detected together and priced strictly by Storage capacity.
     */
    suspend fun processMultiChipBoardImage(
        bitmap: Bitmap,
        fastEarlyExitOnStorage: Boolean = false
    ): IcScanResult = withContext(Dispatchers.IO) {
        val allCandidates = LinkedHashSet<String>()
        val rawSamples = mutableListOf<String>()
        val workingBmp = ensureSoftwareArgb8888(
            upscaleBitmapForOcrIfSmall(bitmap, minTargetDim = 800, maxDim = 1440)
        )
        var sharpenedBmp: Bitmap? = null
        var highContrastBmp: Bitmap? = null
        var invertedBmp: Bitmap? = null

        fun hasStorageHit(): Boolean {
            return allCandidates.any { code ->
                val clean = cleanLaserCandidate(code)
                if (clean.length < 4) return@any false
                val decoded = IcDecoderEngine.decode(clean)
                decoded.manufacturer != "Standard JEDEC / Mobile IC" &&
                    !IcDecoderEngine.isDiscreteRamChip(decoded) &&
                    IcDecoderEngine.isStorageMemoryChip(decoded)
            }
        }

        try {
            // Pass 1: Normal upright frame
            val pass1 = processMlKitBitmap(workingBmp)
            val r1 = pass1.textBlocks.joinToString(" ") { it.text }
            if (r1.isNotBlank()) rawSamples.add(r1)
            allCandidates.addAll(extractAllVerifiedCandidatesFromVisionText(pass1, memoryOnly = false))

            if (fastEarlyExitOnStorage && hasStorageHit()) {
                return@withContext buildMultiChipBoardResult(
                    candidateCodes = allCandidates.toList(),
                    rawFallbackText = rawSamples.maxByOrNull { it.length }.orEmpty(),
                    method = "Fast Upright Board Scan"
                )
            }

            // Compute unsharp luminance base ONCE for both contrast and inverted passes
            val sharpBase = applyUnsharpLaserFilter(workingBmp)
            if (sharpBase !== workingBmp) sharpenedBmp = sharpBase

            // Pass 2: Sharpened high-contrast upright frame
            highContrastBmp = applyContrastFilter(sharpBase, invert = false)
            val pass2 = processMlKitBitmap(highContrastBmp)
            val r2 = pass2.textBlocks.joinToString(" ") { it.text }
            if (r2.isNotBlank()) rawSamples.add(r2)
            allCandidates.addAll(extractAllVerifiedCandidatesFromVisionText(pass2, memoryOnly = false))

            if (fastEarlyExitOnStorage && hasStorageHit()) {
                return@withContext buildMultiChipBoardResult(
                    candidateCodes = allCandidates.toList(),
                    rawFallbackText = rawSamples.maxByOrNull { it.length }.orEmpty(),
                    method = "High-Contrast Fast Scan"
                )
            }

            // Pass 3: Inverted laser etching (white/silver on black epoxy)
            invertedBmp = applyContrastFilter(sharpBase, invert = true)
            val pass3 = processMlKitBitmap(invertedBmp)
            allCandidates.addAll(extractAllVerifiedCandidatesFromVisionText(pass3, memoryOnly = false))

            if (fastEarlyExitOnStorage && hasStorageHit()) {
                return@withContext buildMultiChipBoardResult(
                    candidateCodes = allCandidates.toList(),
                    rawFallbackText = rawSamples.maxByOrNull { it.length }.orEmpty(),
                    method = "Inverse Laser Fast Scan"
                )
            }

            // Pass 4: Zero-copy 90°/180°/270° rotated passes using ML Kit rotation metadata
            for (degrees in intArrayOf(90, 180, 270)) {
                val passRot = processMlKitBitmap(highContrastBmp, rotationDegrees = degrees)
                allCandidates.addAll(extractAllVerifiedCandidatesFromVisionText(passRot, memoryOnly = false))
                if (fastEarlyExitOnStorage && hasStorageHit()) {
                    return@withContext buildMultiChipBoardResult(
                        candidateCodes = allCandidates.toList(),
                        rawFallbackText = rawSamples.maxByOrNull { it.length }.orEmpty(),
                        method = "Rotated Fast Board Scan ($degrees°)"
                    )
                }
            }

            buildMultiChipBoardResult(
                candidateCodes = allCandidates.toList(),
                rawFallbackText = rawSamples.maxByOrNull { it.length }.orEmpty(),
                method = "360° Multi-Pass Board Scan"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error in processMultiChipBoardImage", e)
            IcScanResult.Error(e.localizedMessage ?: "Multi-chip board scan failed")
        } finally {
            invertedBmp?.let { if (it !== workingBmp && !it.isRecycled) it.recycle() }
            highContrastBmp?.let { if (it !== workingBmp && !it.isRecycled) it.recycle() }
            sharpenedBmp?.let { if (it !== workingBmp && !it.isRecycled) it.recycle() }
            if (workingBmp !== bitmap && !workingBmp.isRecycled) workingBmp.recycle()
        }
    }

    /**
     * Upscales small cropped IC bitmaps so ML Kit receives crisp >=32px glyph height.
     */
    fun upscaleBitmapForOcrIfSmall(
        src: Bitmap,
        minTargetDim: Int = 720,
        maxDim: Int = 1440
    ): Bitmap {
        val minSide = minOf(src.width, src.height)
        val maxSide = maxOf(src.width, src.height)
        if (minSide <= 0 || maxSide <= 0 || minSide >= minTargetDim || maxSide >= maxDim) {
            return src
        }
        val desiredScale = (minTargetDim.toFloat() / minSide.toFloat()).coerceAtMost(2.5f)
        val capScale = maxDim.toFloat() / maxSide.toFloat()
        val scale = minOf(desiredScale, capScale)
        if (scale <= 1.05f) return src
        val targetW = (src.width * scale).toInt().coerceAtLeast(1)
        val targetH = (src.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, targetW, targetH, true)
    }

    /**
     * Applies fast 3x3 unsharp luminance crispness filter to bring out faint laser etchings.
     */
    fun applyUnsharpLaserFilter(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        if (w < 4 || h < 4 || w * h > 1_800_000) return src
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        val gray = IntArray(w * h)
        for (i in pixels.indices) {
            val c = pixels[i]
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            gray[i] = (r * 77 + g * 150 + b * 29) ushr 8
        }
        val out = IntArray(w * h)
        for (x in 0 until w) {
            val gTop = (0xFF shl 24) or (gray[x] shl 16) or (gray[x] shl 8) or gray[x]
            out[x] = gTop
            val botIdx = (h - 1) * w + x
            val gBot = gray[botIdx]
            out[botIdx] = (0xFF shl 24) or (gBot shl 16) or (gBot shl 8) or gBot
        }
        for (y in 1 until h - 1) {
            val rowOff = y * w
            val leftVal = gray[rowOff]
            out[rowOff] = (0xFF shl 24) or (leftVal shl 16) or (leftVal shl 8) or leftVal
            val rightVal = gray[rowOff + w - 1]
            out[rowOff + w - 1] = (0xFF shl 24) or (rightVal shl 16) or (rightVal shl 8) or rightVal
            for (x in 1 until w - 1) {
                val idx = rowOff + x
                val v = 5 * gray[idx] - gray[idx - 1] - gray[idx + 1] - gray[idx - w] - gray[idx + w]
                val clamped = v.coerceIn(0, 255)
                out[idx] = (0xFF shl 24) or (clamped shl 16) or (clamped shl 8) or clamped
            }
        }
        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun applyContrastFilter(base: Bitmap, invert: Boolean): Bitmap {
        val result = Bitmap.createBitmap(base.width, base.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val paint = Paint()

        // Convert to grayscale and boost contrast to isolate laser markings
        val grayMatrix = ColorMatrix().apply { setSaturation(0f) }
        val contrast = 2.5f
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
        canvas.drawBitmap(base, 0f, 0f, paint)
        return result
    }

    private fun enhanceLaserContrast(src: Bitmap, invert: Boolean, sharpen: Boolean = false): Bitmap {
        val base = if (sharpen) applyUnsharpLaserFilter(src) else src
        val result = applyContrastFilter(base, invert)
        if (base !== src && !base.isRecycled) {
            base.recycle()
        }
        return result
    }

    fun rotateBitmapDegrees(src: Bitmap, degrees: Float): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
    }

    /**
     * Trims mobile status bar & bottom navigation bar from portrait WhatsApp screenshots
     * so full-screen OCR locks directly onto the board image in the center viewport.
     */
    fun cropMiddleWhatsAppRegion(src: Bitmap): Bitmap {
        if (src.isRecycled || src.width < 120 || src.height < 200) return src
        if (src.height <= (src.width * 1.15f).toInt()) return src
        val topCrop = (src.height * 0.07f).toInt().coerceAtLeast(0)
        val bottomCrop = (src.height * 0.91f).toInt().coerceAtMost(src.height)
        val cropHeight = (bottomCrop - topCrop).coerceAtLeast(src.height / 2)
        if (cropHeight <= 0 || topCrop + cropHeight > src.height) return src
        return Bitmap.createBitmap(src, 0, topCrop, src.width, cropHeight)
    }

    /**
     * Runs 100% offline 360° ML Kit OCR on a WhatsApp screen frame or shared board photo.
     * Detects multi-chip motherboards (Storage vs Discrete RAM vs CPU) first, then falls back
     * to single-chip high-contrast laser verification if needed.
     */
    suspend fun scanFullScreenWhatsAppBitmap(bitmap: Bitmap): IcScanResult = withContext(Dispatchers.IO) {
        val cropped = cropMiddleWhatsAppRegion(bitmap)
        try {
            // Fast single-pipeline 360° scan with early-exit on verified storage hit
            // (eliminates duplicate 6-pass fallback when nothing matched)
            processMultiChipBoardImage(cropped, fastEarlyExitOnStorage = true)
        } finally {
            if (cropped !== bitmap && !cropped.isRecycled) {
                cropped.recycle()
            }
        }
    }
}
