package com.example.data.repository

import com.example.data.model.DecodedIcChip
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class IcMatchTier(
    val labelEn: String,
    val labelUr: String,
    val shortBadge: String,
    val baseConfidence: Int
) {
    EXACT_VERIFIED("Exact Verified", "پکا تصدیق شدہ", "EXACT", 100),
    SELF_LEARNED_ALIAS("Learned OCR Fix", "محفوظ OCR اصلاح", "LEARNED", 97),
    PREFIX_OR_PARTIAL("Partial Prefix", "آدھا کوڈ میچ", "PARTIAL", 82),
    OCR_ALIAS("Laser OCR Alias", "لیزر OCR متبادل", "OCR FIX", 86),
    FUZZY_OCR("Fuzzy OCR Match", "قریبی OCR میچ", "FUZZY", 74),
    ALGORITHMIC_ESTIMATE("Algorithm Estimate", "کوڈ اندازہ", "ESTIMATE", 58),
    UNVERIFIED("Unverified", "غیر تصدیق شدہ", "VERIFY", 20)
}

enum class IcAlertSeverity {
    CRITICAL,
    WARNING,
    INFO
}

data class IcSafetyAlert(
    val code: String,
    val severity: IcAlertSeverity,
    val titleEn: String,
    val titleUr: String,
    val messageEn: String,
    val messageUr: String
)

data class CleanedLaserMarking(
    val rawInput: String,
    val cleanedPartNumber: String,
    val dashlessPartNumber: String,
    val strippedNoiseTokens: List<String>,
    val stitchedMultiLine: Boolean,
    val extractedDateCode: DateAndSuffixInfo?
)

data class DateAndSuffixInfo(
    val rawDateCode: String?,
    val year: Int?,
    val week: Int?,
    val monthLabel: String?,
    val ageTagEn: String?,
    val ageTagUr: String?,
    val suffixCode: String?,
    val suffixMeaning: String?
)

data class IcCandidateMatch(
    val chip: DecodedIcChip,
    val confidencePercent: Int,
    val matchTier: IcMatchTier,
    val reason: String,
    val editCost: Double = 0.0
)

data class IcDecodeReport(
    val rawInput: String,
    val cleanedMarking: CleanedLaserMarking,
    val primaryChip: DecodedIcChip,
    val matchTier: IcMatchTier,
    val confidencePercent: Int,
    val matchReason: String,
    val dateAndSuffix: DateAndSuffixInfo?,
    val candidates: List<IcCandidateMatch>,
    val safetyAlerts: List<IcSafetyAlert>,
    val crossReferences: List<DecodedIcChip>,
    val isSelfLearned: Boolean = false
)

data class IcComparisonSummary(
    val chipA: DecodedIcChip,
    val chipB: DecodedIcChip,
    val romGbA: Double?,
    val romGbB: Double?,
    val ramGbA: Double?,
    val ramGbB: Double?,
    val priceDiffPkr: Double,
    val priceDiffPercent: Double?,
    val samePackage: Boolean,
    val sameFamily: Boolean,
    val verdictEn: String,
    val verdictUr: String
)

/**
 * Pure, stateless intelligence helpers for:
 * - #1 Weighted OCR Damerau-Levenshtein Fuzzy Matching
 * - #2 Multi-Line Laser Marking & PCB Noise Cleaner
 * - #3 Factory Date-Code (YYWW) & Package Suffix Parser
 * - #4 Confidence Tiers & Rich Decode Reports
 * - #5 Top-N Ranked Candidate Suggestions
 * - #6 Re-Marked / Fake, RAM-Only & Capacity/Package Mismatch Guards
 * - #8 Cross-Reference Lookup & Side-by-Side Comparison
 */
object IcDecoderIntelligence {

    private val MONTH_NAMES = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    private val PCB_NOISE_WORDS = setOf(
        "CHINA", "KOREA", "TAIWAN", "MALAYSIA", "PHILIPPINES", "VIETNAM", "THAILAND",
        "JAPAN", "SINGAPORE", "INDONESIA", "INDIA", "MEXICO", "COSTA", "RICA",
        "SEC", "SAMSUNG", "HYNIX", "SKHYNIX", "SK", "MICRON", "TOSHIBA", "KIOXIA",
        "SANDISK", "WD", "WESTERN", "DIGITAL", "KINGSTON", "FORESEE", "LONGSYS",
        "YMTC", "BIWIN", "HOSIN", "CXMT", "RAYSON", "SCY", "NANYA", "ELPIDA",
        "PB", "PBFREE", "ROHS", "HF", "ES", "REV", "VER", "ASSY", "ASSEMBLED",
        "IN", "MADE", "LOT", "WAFER", "FP", "TW", "KR", "CN", "MY", "PH", "VN", "JP"
    )

    private val OCR_LOOKALIKE_GROUPS: List<Set<Char>> = listOf(
        setOf('0', 'O', 'Q', 'D'),
        setOf('1', 'I', 'L', 'T'),
        setOf('2', 'Z'),
        setOf('5', 'S'),
        setOf('6', 'G'),
        setOf('8', 'B'),
        setOf('M', 'N'),
        setOf('U', 'V'),
        setOf('C', 'G'),
        setOf('F', 'E'),
        setOf('P', 'R')
    )

    private val DATE_TOKEN_REGEX = Regex("^(?:[A-Z]{0,2})?([12][0-9])(0[1-9]|[1-4][0-9]|5[0-3])[A-Z]?$")
    private val PURE_4DIGIT_DATE_REGEX = Regex("^([12][0-9])(0[1-9]|[1-4][0-9]|5[0-3])$")
    private val SUFFIX_LINE_REGEX = Regex("^[A-Z][0-9A-Z]{2,5}$")
    private val VALID_PART_CHARS_REGEX = Regex("[^A-Z0-9\\-/]")
    private val CAP_EXTRACT_REGEX = Regex("([0-9]+(?:\\.[0-9]+)?)\\s*(TB|GB|MB)", RegexOption.IGNORE_CASE)
    private val BGA_PIN_REGEX = Regex("BGA[-\\s]?(\\d{2,3})", RegexOption.IGNORE_CASE)

    /**
     * #2 Multi-Line Laser Marking & PCB Noise Cleaner.
     * Strips words like CHINA, KOREA, SEC, date codes and stitches 2-line wrapped part numbers
     * (e.g., "SEC 2241 CHINA\nKLUDG4U1EA\nB0C1" -> "KLUDG4U1EA-B0C1").
     */
    fun cleanLaserMarkingText(rawInput: String): CleanedLaserMarking {
        val rawTrim = rawInput.trim()
        if (rawTrim.isEmpty()) {
            return CleanedLaserMarking(
                rawInput = rawInput,
                cleanedPartNumber = "",
                dashlessPartNumber = "",
                strippedNoiseTokens = emptyList(),
                stitchedMultiLine = false,
                extractedDateCode = null
            )
        }

        val rawLines = rawTrim.split(Regex("[\\r\\n]+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val strippedNoise = mutableListOf<String>()
        val keptLines = mutableListOf<List<String>>()
        var detectedDateToken: String? = null

        for (line in rawLines) {
            val tokens = line.uppercase(Locale.ROOT)
                .split(Regex("[\\s,;:|]+"))
                .map { VALID_PART_CHARS_REGEX.replace(it, "").trim('-', '/') }
                .filter { it.isNotEmpty() }

            val keptInLine = mutableListOf<String>()
            for (tok in tokens) {
                val bare = tok.replace("-", "")
                when {
                    bare in PCB_NOISE_WORDS -> strippedNoise.add(tok)
                    PURE_4DIGIT_DATE_REGEX.matches(bare) && isLikelyManufactureDate(bare) -> {
                        if (detectedDateToken == null) detectedDateToken = bare
                        strippedNoise.add(tok)
                    }
                    bare.length <= 1 -> strippedNoise.add(tok)
                    bare.length in 5..6 &&
                        DATE_TOKEN_REGEX.matches(bare) &&
                        (bare.first() in 'A'..'Z' && bare.drop(1).take(4).all { it.isDigit() }) &&
                        isLikelyManufactureDate(bare.drop(1).take(4)) -> {
                        if (detectedDateToken == null) detectedDateToken = bare
                        strippedNoise.add(tok)
                    }
                    // Pure wafer/lot strings like "U2438A12" or "C2148X" only when another real part candidate exists
                    else -> keptInLine.add(tok)
                }
            }
            if (keptInLine.isNotEmpty()) keptLines.add(keptInLine)
        }

        var stitched = false
        val flatTokens = keptLines.flatten()
        val chosenPart = when {
            flatTokens.isEmpty() -> {
                rawTrim.uppercase(Locale.ROOT).replace(Regex("\\s+"), "")
                    .let { VALID_PART_CHARS_REGEX.replace(it, "") }
            }
            flatTokens.size == 1 -> flatTokens[0]
            else -> {
                // Prefer known IC head token on line i paired with short package suffix on line i+1
                var bestPair: String? = null
                for (i in 0 until flatTokens.size - 1) {
                    val a = flatTokens[i]
                    val b = flatTokens[i + 1]
                    val aBare = a.replace("-", "")
                    val bBare = b.replace("-", "")
                    if (looksLikeIcBasePart(aBare) && !a.contains('-') &&
                        bBare.length in 2..5 && SUFFIX_LINE_REGEX.matches(bBare) &&
                        !looksLikeIcBasePart(bBare)
                    ) {
                        bestPair = "$a-$b"
                        stitched = true
                        break
                    }
                }
                if (bestPair != null) {
                    bestPair
                } else if (keptLines.size >= 2) {
                    // Fallback: pick strongest IC-looking token; append next short suffix if present
                    val bestIdx = flatTokens.indices.maxByOrNull { scoreTokenAsIcPart(flatTokens[it]) } ?: 0
                    val primary = flatTokens[bestIdx]
                    val next = flatTokens.getOrNull(bestIdx + 1)
                    if (next != null && !primary.contains('-') && next.length in 2..5 &&
                        SUFFIX_LINE_REGEX.matches(next) && !looksLikeIcBasePart(next)
                    ) {
                        stitched = true
                        "$primary-$next"
                    } else {
                        if (flatTokens.size > 1) {
                            strippedNoise.addAll(flatTokens.filterIndexed { idx, _ -> idx != bestIdx })
                        }
                        primary
                    }
                } else {
                    // Single line with multiple tokens (e.g. "KM8V8001JM B813" or "KLUDG4U1EA-B0C1 2241")
                    val primaryIdx = flatTokens.indices.maxByOrNull { scoreTokenAsIcPart(flatTokens[it]) } ?: 0
                    val primary = flatTokens[primaryIdx]
                    val next = flatTokens.getOrNull(primaryIdx + 1)
                    if (next != null && !primary.contains('-') && next.length in 2..5 &&
                        SUFFIX_LINE_REGEX.matches(next) && !looksLikeIcBasePart(next)
                    ) {
                        stitched = true
                        "$primary-$next"
                    } else {
                        primary
                    }
                }
            }
        }

        val finalPart = chosenPart.trim('-', '/').take(48)
        val dateInfo = parseDateAndSuffix(rawTrim, finalPart, detectedDateToken)

        return CleanedLaserMarking(
            rawInput = rawInput,
            cleanedPartNumber = finalPart,
            dashlessPartNumber = finalPart.replace("-", "").replace("/", ""),
            strippedNoiseTokens = strippedNoise.distinct().take(10),
            stitchedMultiLine = stitched,
            extractedDateCode = dateInfo
        )
    }

    private fun isLikelyManufactureDate(fourDigit: String): Boolean {
        if (fourDigit.length != 4 || !fourDigit.all { it.isDigit() }) return false
        val yy = fourDigit.substring(0, 2).toIntOrNull() ?: return false
        val ww = fourDigit.substring(2, 4).toIntOrNull() ?: return false
        val currentYy = Calendar.getInstance().get(Calendar.YEAR) % 100
        return yy in 12..(currentYy + 1) && ww in 1..53
    }

    private fun looksLikeIcBasePart(bare: String): Boolean {
        if (bare.length < 5) return false
        val knownPrefixes = listOf(
            "KM", "KL", "K3", "K4", "H9", "H2", "HN", "MT", "THG", "SDI", "SDM",
            "EMM", "FEU", "FEM", "FEP", "NCE", "NCL", "YME", "YMU", "YMT", "YMN",
            "BWC", "BWM", "BWU", "BWE", "CXD", "HAC", "HBE", "CBE", "HG4", "HG5",
            "RS7", "E32", "E64", "E12", "E25", "E51", "U12", "U25", "U51",
            "NT5", "NT6", "EDB", "EDF", "SM8", "SM7", "SM6", "SM4", "PM8", "W25",
            "MX2", "GD2", "IS2", "SDU", "SDF", "S2M", "S2D", "MZ", "KBG", "HFM"
        )
        return knownPrefixes.any { bare.startsWith(it) } ||
            (bare.length >= 7 && bare.any { it.isLetter() } && bare.any { it.isDigit() })
    }

    private fun scoreTokenAsIcPart(token: String): Int {
        val bare = token.replace("-", "")
        var score = 0
        if (looksLikeIcBasePart(bare)) score += 60
        if (token.contains('-')) score += 18
        if (bare.any { it.isLetter() } && bare.any { it.isDigit() }) score += 20
        score += bare.length.coerceIn(0, 18) * 2
        if (bare.length < 5) score -= 25
        if (bare in PCB_NOISE_WORDS) score -= 100
        return score
    }

    /**
     * #3 Factory Date-Code (YYWW) & Package Suffix Parser.
     */
    fun parseDateAndSuffix(
        rawText: String,
        corePart: String,
        preExtractedDateToken: String? = null
    ): DateAndSuffixInfo? {
        val rawDate = preExtractedDateToken ?: run {
            val tokens = rawText.uppercase(Locale.ROOT)
                .split(Regex("[\\s,;:|\\r\\n]+"))
                .map { it.trim() }
            tokens.firstOrNull { tok ->
                val bare = tok.replace("-", "")
                bare != corePart.replace("-", "") &&
                    (PURE_4DIGIT_DATE_REGEX.matches(bare) && isLikelyManufactureDate(bare))
            } ?: tokens.firstOrNull { tok ->
                val bare = tok.replace("-", "")
                bare.length == 5 && bare[0].isLetter() &&
                    bare.substring(1).all { it.isDigit() } &&
                    isLikelyManufactureDate(bare.substring(1))
            }
        }

        val digits = rawDate?.filter { it.isDigit() }?.takeIf { it.length == 4 }
        val year = digits?.substring(0, 2)?.toIntOrNull()?.let { 2000 + it }
        val week = digits?.substring(2, 4)?.toIntOrNull()?.takeIf { it in 1..53 }
        val monthLabel = if (week != null) {
            val monthIdx = (((week - 1) * 12) / 53).coerceIn(0, 11)
            MONTH_NAMES[monthIdx]
        } else null

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val (ageEn, ageUr) = when {
            year == null -> null to null
            currentYear - year <= 2 -> "Newer Lot" to "نیا لاٹ"
            currentYear - year <= 5 -> "Mid-Era Lot" to "درمیانہ لاٹ"
            else -> "Older Lot" to "پرانا لاٹ"
        }

        val suffix = if (corePart.contains('-')) {
            corePart.substringAfterLast('-').takeIf { it.length in 2..6 }
        } else {
            val xSuffix = Regex("(X\\d{3}|MK|IT|AA|AT|AB)$").find(corePart)?.value
            xSuffix
        }

        val suffixMeaning = suffix?.let { interpretPackageSuffix(it) }

        if (rawDate == null && suffix == null) return null
        return DateAndSuffixInfo(
            rawDateCode = rawDate,
            year = year,
            week = week,
            monthLabel = monthLabel,
            ageTagEn = ageEn,
            ageTagUr = ageUr,
            suffixCode = suffix,
            suffixMeaning = suffixMeaning
        )
    }

    private fun interpretPackageSuffix(suffix: String): String {
        val u = suffix.uppercase(Locale.ROOT)
        return when {
            u.startsWith("B8") -> "BGA-254 uMCP / High-Density Package"
            u.startsWith("B7") -> "BGA-254 / BGA-221 Multi-Chip Rev"
            u.startsWith("B6") -> "BGA-221 eMCP Package"
            u.startsWith("B4") || u.startsWith("B3") -> "Legacy eMCP / BGA-162/221"
            u.startsWith("B0") || u.startsWith("A0") -> "BGA-153 Standalone eMMC/UFS"
            u == "MK" -> "Standard Mobile Package (MK)"
            u == "IT" -> "Industrial Temp (-40°C to +85°C)"
            u == "AT" || u == "AA" -> "Automotive / Extended Temp Grade"
            u.startsWith("X1") -> "SK Hynix Revision / Speed Bin ($u)"
            u.endsWith("G") -> "Capacity Marker ($u)"
            else -> "Package / Speed Suffix ($u)"
        }
    }

    /**
     * #1 Weighted OCR Damerau-Levenshtein Edit Distance.
     * Lookalike laser-etched substitutions (0/O/Q, 8/B, 1/I/L, 5/S, 2/Z, 6/G, M/N, etc.)
     * cost only 0.25 instead of 1.0, allowing multi-lookalike smudged codes to match accurately!
     */
    fun ocrEditDistance(a: String, b: String, maxAllowedCost: Double = 3.0): Double {
        val n = a.length
        val m = b.length
        if (a == b) return 0.0
        if (abs(n - m) > maxAllowedCost) return maxAllowedCost + 1.0
        if (n == 0) return m.toDouble()
        if (m == 0) return n.toDouble()

        val dp = Array(n + 1) { DoubleArray(m + 1) }
        for (i in 0..n) dp[i][0] = i.toDouble()
        for (j in 0..m) dp[0][j] = j.toDouble()

        for (i in 1..n) {
            var rowMin = Double.MAX_VALUE
            val ca = a[i - 1]
            for (j in 1..m) {
                val cb = b[j - 1]
                val subCost = when {
                    ca == cb -> 0.0
                    areOcrLookalikes(ca, cb) -> 0.25
                    else -> 1.0
                }
                var best = min(
                    dp[i - 1][j - 1] + subCost,
                    min(dp[i - 1][j] + 1.0, dp[i][j - 1] + 1.0)
                )
                // Transposition (adjacent swapped characters)
                if (i > 1 && j > 1 && ca == b[j - 2] && a[i - 2] == cb) {
                    best = min(best, dp[i - 2][j - 2] + 0.65)
                }
                dp[i][j] = best
                if (best < rowMin) rowMin = best
            }
            if (rowMin > maxAllowedCost) return maxAllowedCost + 1.0
        }
        return dp[n][m]
    }

    fun areOcrLookalikes(c1: Char, c2: Char): Boolean {
        if (c1 == c2) return true
        for (group in OCR_LOOKALIKE_GROUPS) {
            if (c1 in group && c2 in group) return true
        }
        return false
    }

    /**
     * #5 Top-N Ranked Candidate Finder combining exact, learned, prefix, substring, alias & weighted fuzzy OCR.
     */
    fun findTopCandidates(
        cleanedUpper: String,
        dashlessUpper: String,
        database: Map<String, DecodedIcChip>,
        aliasVariants: List<String>,
        limit: Int = 5
    ): List<IcCandidateMatch> {
        if (dashlessUpper.length < 3) return emptyList()

        val scoredByPart = LinkedHashMap<String, IcCandidateMatch>()

        fun consider(chip: DecodedIcChip, confidence: Int, tier: IcMatchTier, reason: String, cost: Double) {
            val key = chip.partNumber.uppercase(Locale.ROOT)
            val existing = scoredByPart[key]
            if (existing == null || confidence > existing.confidencePercent ||
                (confidence == existing.confidencePercent && cost < existing.editCost)
            ) {
                scoredByPart[key] = IcCandidateMatch(chip, confidence.coerceIn(10, 100), tier, reason, cost)
            }
        }

        // Exact & Dashless
        database[cleanedUpper]?.let {
            consider(it, 100, IcMatchTier.EXACT_VERIFIED, "Exact database match", 0.0)
        }

        val uniqueChips = database.values.distinctBy { it.partNumber.uppercase(Locale.ROOT) }
        val aliasDashlessSet = aliasVariants.map { it.replace("-", "") }.toSet()
        val maxFuzzyCost = when {
            dashlessUpper.length >= 10 -> 2.6
            dashlessUpper.length >= 7 -> 2.0
            dashlessUpper.length >= 5 -> 1.35
            else -> 0.55
        }

        for (chip in uniqueChips) {
            val key = chip.partNumber.uppercase(Locale.ROOT)
            val keyDashless = key.replace("-", "")
            val keyBase = key.substringBefore("-")

            if (key == cleanedUpper || keyDashless == dashlessUpper) {
                consider(chip, 100, IcMatchTier.EXACT_VERIFIED, "Exact part match", 0.0)
                continue
            }

            if (key in aliasVariants || keyDashless in aliasDashlessSet) {
                consider(chip, 89, IcMatchTier.OCR_ALIAS, "Laser OCR lookalike match", 0.25)
                continue
            }

            if (key.startsWith(cleanedUpper) || keyDashless.startsWith(dashlessUpper)) {
                val ratio = dashlessUpper.length.toFloat() / max(1, keyDashless.length)
                val conf = (74 + (ratio * 20)).roundToInt().coerceIn(74, 94)
                consider(chip, conf, IcMatchTier.PREFIX_OR_PARTIAL, "Prefix match", 1.0 - ratio)
                continue
            }

            if (dashlessUpper.length >= 6 && keyBase.length >= 6 &&
                (dashlessUpper.startsWith(keyDashless) || dashlessUpper.startsWith(keyBase))
            ) {
                consider(chip, 84, IcMatchTier.PREFIX_OR_PARTIAL, "Base part + extra suffix", 0.4)
                continue
            }

            if (dashlessUpper.length >= 6 && (keyDashless.contains(dashlessUpper) || dashlessUpper.contains(keyDashless))) {
                consider(chip, 76, IcMatchTier.PREFIX_OR_PARTIAL, "Substring match", 0.8)
                continue
            }

            // Weighted Fuzzy OCR Match (against full dashless or base part)
            if (dashlessUpper.length >= 5) {
                val fullDist = ocrEditDistance(dashlessUpper, keyDashless, maxFuzzyCost)
                val baseDist = if (keyBase.length >= 6 && abs(dashlessUpper.length - keyBase.length) <= 2) {
                    ocrEditDistance(dashlessUpper, keyBase, maxFuzzyCost)
                } else maxFuzzyCost + 1.0
                val bestDist = min(fullDist, baseDist)
                if (bestDist <= maxFuzzyCost) {
                    val compareLen = max(dashlessUpper.length, if (baseDist < fullDist) keyBase.length else keyDashless.length)
                    val sim = (1.0 - (bestDist / max(1, compareLen))).coerceIn(0.0, 1.0)
                    val conf = (58 + (sim * 32)).roundToInt().coerceIn(55, 89)
                    // Require first character match or OCR lookalike on short queries to avoid false noise
                    if (dashlessUpper.length >= 7 || areOcrLookalikes(dashlessUpper[0], keyDashless[0])) {
                        consider(
                            chip,
                            conf,
                            IcMatchTier.FUZZY_OCR,
                            "Fuzzy OCR (cost ${"%.2f".format(Locale.ROOT, bestDist)})",
                            bestDist
                        )
                    }
                }
            }
        }

        return scoredByPart.values
            .sortedWith(
                compareByDescending<IcCandidateMatch> { it.confidencePercent }
                    .thenBy { it.editCost }
                    .thenBy { it.chip.partNumber.length }
            )
            .take(limit)
    }

    /**
     * #6 Re-Marked / Fake, RAM-Only & Mismatch Warning Guard.
     */
    fun analyzeSafetyAlerts(
        chip: DecodedIcChip,
        cleanedMarking: CleanedLaserMarking,
        matchTier: IcMatchTier,
        confidencePercent: Int
    ): List<IcSafetyAlert> {
        val alerts = mutableListOf<IcSafetyAlert>()
        val romUpper = chip.romCapacity.uppercase(Locale.ROOT)
        val typeUpper = chip.chipType.uppercase(Locale.ROOT)
        val pkgUpper = chip.bgaPackage.uppercase(Locale.ROOT)
        val romGb = parseCapacityGb(chip.romCapacity)
        val pins = BGA_PIN_REGEX.find(pkgUpper)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0

        // 1. Discrete RAM-only trap (dealers often confuse with storage!)
        if (IcDecoderEngine.isDiscreteRamChip(chip)) {
            alerts.add(
                IcSafetyAlert(
                    code = "RAM_ONLY",
                    severity = IcAlertSeverity.CRITICAL,
                    titleEn = "RAM-Only Chip (No Storage!)",
                    titleUr = "صرف RAM چپ (اسٹوریج نہیں!)",
                    messageEn = "This chip holds LPDDR/DRAM only. Scrap value is Rs. 0 — price the board by its separate Storage IC.",
                    messageUr = "یہ صرف RAM چپ ہے۔ اس کا الگ اسٹوریج ریٹ Rs. 0 ہے — ہمیشہ الگ Storage IC کے مطابق ریٹ لگائیں۔"
                )
            )
        }

        // 2. Unverified or low-confidence algorithmic guess
        if (matchTier == IcMatchTier.UNVERIFIED || IcDecoderEngine.isUnverifiedChip(chip)) {
            alerts.add(
                IcSafetyAlert(
                    code = "UNVERIFIED",
                    severity = IcAlertSeverity.CRITICAL,
                    titleEn = "Unverified Code — Do Not Blindly Quote",
                    titleUr = "غیر تصدیق شدہ کوڈ — تصدیق کیے بغیر ریٹ نہ لگائیں",
                    messageEn = "Not confirmed in database. Search online, inspect BGA balls/etching, or verify on board before paying.",
                    messageUr = "یہ کوڈ ڈیٹا بیس میں تصدیق شدہ نہیں ہے۔ خریدنے سے پہلے آن لائن چیک کریں یا بورڈ پر تصدیق کریں۔"
                )
            )
        } else if (matchTier == IcMatchTier.ALGORITHMIC_ESTIMATE || matchTier == IcMatchTier.FUZZY_OCR || confidencePercent < 78) {
            alerts.add(
                IcSafetyAlert(
                    code = "VERIFY_ETCHING",
                    severity = IcAlertSeverity.WARNING,
                    titleEn = "Verify Laser Etching Before Buying",
                    titleUr = "خریدنے سے پہلے لیزر کوڈ دوبارہ چیک کریں",
                    messageEn = "Matched via ${matchTier.labelEn} ($confidencePercent%). Compare the physical chip code against ${chip.partNumber}.",
                    messageUr = "یہ ${matchTier.labelUr} ($confidencePercent%) سے میچ ہوا ہے۔ چپ پر اصل کوڈ ${chip.partNumber} سے ملا لیں۔"
                )
            )
        }

        // 3. Contradictory capacity vs package (possible re-marked / relabeled chip!)
        if (romGb != null && pins > 0) {
            val suspiciousBigOnSmallPkg = (pins in 1..169 && romGb >= 512.0 && typeUpper.contains("MCP"))
            val suspiciousLegacyTiny = (pins >= 254 && romGb in 0.1..8.0 && typeUpper.contains("UMCP"))
            if (suspiciousBigOnSmallPkg || suspiciousLegacyTiny) {
                alerts.add(
                    IcSafetyAlert(
                        code = "PKG_MISMATCH",
                        severity = IcAlertSeverity.CRITICAL,
                        titleEn = "Possible Re-Marked / Mismatched Chip",
                        titleUr = "ممکنہ ری مارک / غلط پرنٹ شدہ چپ",
                        messageEn = "${chip.romCapacity} inside ${chip.bgaPackage} (${chip.chipType}) is unusual. Check for laser sanding/re-marking before paying high GB rate.",
                        messageUr = "${chip.romCapacity} کا ${chip.bgaPackage} میں ہونا غیر معمولی ہے۔ مہنگا ریٹ دینے سے پہلے لیزر ری مارک چیک کریں۔"
                    )
                )
            }
        }

        // 4. Suspicious speed/protocol label mismatch
        if (typeUpper.contains("EMMC") && (typeUpper.contains("UFS 3") || typeUpper.contains("UFS 4"))) {
            alerts.add(
                IcSafetyAlert(
                    code = "SPEC_MISMATCH",
                    severity = IcAlertSeverity.WARNING,
                    titleEn = "Conflicting Flash Spec Detected",
                    titleUr = "غلط یا متضاد چپ اسپیس",
                    messageEn = "Marking mixes eMMC and UFS 3/4 descriptors. Double-check datasheet before quoting.",
                    messageUr = "چپ کے نام میں eMMC اور UFS دونوں آ رہے ہیں۔ ریٹ سے پہلے ڈیٹا شیٹ چیک کریں۔"
                )
            )
        }

        // 5. High-value chip caution + non-standard marking check
        if (!IcDecoderEngine.isDiscreteRamChip(chip) && chip.scrapValuePkr >= 5000.0 && matchTier != IcMatchTier.EXACT_VERIFIED) {
            alerts.add(
                IcSafetyAlert(
                    code = "HIGH_VALUE_CAUTION",
                    severity = IcAlertSeverity.WARNING,
                    titleEn = "High-Value Lot Guard (Rs. ${chip.scrapValuePkr.toInt()}+)",
                    titleUr = "مہنگی چپ الرٹ (Rs. ${chip.scrapValuePkr.toInt()}+)",
                    messageEn = "Because this isn't an Exact match, confirm GB via microscope or test box before paying Rs. ${chip.scrapValuePkr.toInt()}.",
                    messageUr = "چونکہ یہ مکمل پکا میچ نہیں، اس لیے Rs. ${chip.scrapValuePkr.toInt()} دینے سے پہلے GB اچھی طرح کنفرم کر لیں۔"
                )
            )
        }

        // 6. Date code insight (older lot warning)
        val date = cleanedMarking.extractedDateCode
        if (date?.year != null && date.year <= 2018) {
            alerts.add(
                IcSafetyAlert(
                    code = "OLDER_LOT",
                    severity = IcAlertSeverity.INFO,
                    titleEn = "Older Production Lot (${date.monthLabel ?: ""} ${date.year})",
                    titleUr = "پرانا لاٹ (${date.year})",
                    messageEn = "Date code ${date.rawDateCode} indicates ${date.year} Week ${date.week}. Verify eMMC/legacy generation rate.",
                    messageUr = "ڈیٹ کوڈ ${date.rawDateCode} کے مطابق یہ ${date.year} ہفتہ ${date.week} کی چپ ہے۔ پرانے ریٹ کے مطابق چیک کریں۔"
                )
            )
        }

        // 7. Re-marked extra symbol check on raw input
        if (cleanedMarking.rawInput.contains('*') || cleanedMarking.cleanedPartNumber.length >= 22) {
            alerts.add(
                IcSafetyAlert(
                    code = "NON_STANDARD_MARK",
                    severity = IcAlertSeverity.INFO,
                    titleEn = "Unusual Marking Pattern",
                    titleUr = "غیر معمولی مارکنگ",
                    messageEn = "Check the chip surface under light for re-laser sheen or extra stamped characters.",
                    messageUr = "چپ کی سطح کو روشنی میں دیکھیں کہ کہیں دوبارہ لیزر تو نہیں کیا گیا۔"
                )
            )
        }

        return alerts
    }

    /**
     * #8 Cross-Reference Finder: Equivalent / swap-compatible chips across other brands.
     */
    fun findCrossReferences(
        chip: DecodedIcChip,
        catalog: List<DecodedIcChip>,
        limit: Int = 5
    ): List<DecodedIcChip> {
        val targetGb = parseCapacityGb(chip.romCapacity) ?: return emptyList()
        if (IcDecoderEngine.isDiscreteRamChip(chip) || IcDecoderEngine.isUnverifiedChip(chip)) {
            return emptyList()
        }
        val targetFamily = normalizeStorageFamily(chip.chipType)
        val targetMfg = chip.manufacturer.trim().uppercase(Locale.ROOT)
        val targetPart = chip.partNumber.trim().uppercase(Locale.ROOT)
        val targetPkg = chip.bgaPackage.trim().uppercase(Locale.ROOT)

        return catalog.asSequence()
            .filter { other ->
                val otherPart = other.partNumber.trim().uppercase(Locale.ROOT)
                otherPart != targetPart &&
                    !IcDecoderEngine.isDiscreteRamChip(other) &&
                    !IcDecoderEngine.isUnverifiedChip(other)
            }
            .mapNotNull { other ->
                val otherGb = parseCapacityGb(other.romCapacity) ?: return@mapNotNull null
                if (abs(otherGb - targetGb) > 0.5) return@mapNotNull null
                val otherFamily = normalizeStorageFamily(other.chipType)
                val sameFamily = otherFamily == targetFamily
                val samePkg = other.bgaPackage.equals(targetPkg, ignoreCase = true)
                val otherBrand = !other.manufacturer.trim().uppercase(Locale.ROOT).equals(targetMfg, ignoreCase = true)

                if (!sameFamily && !samePkg) return@mapNotNull null
                val score = (if (otherBrand) 30 else 10) +
                    (if (sameFamily) 40 else 10) +
                    (if (samePkg) 30 else 0)
                other to score
            }
            .sortedWith(compareByDescending<Pair<DecodedIcChip, Int>> { it.second }.thenBy { it.first.partNumber })
            .map { it.first }
            .distinctBy { it.partNumber.uppercase(Locale.ROOT) }
            .take(limit)
            .toList()
    }

    /**
     * #8 Side-by-Side Chip Comparison Summary.
     */
    fun compareChips(chipA: DecodedIcChip, chipB: DecodedIcChip): IcComparisonSummary {
        val romA = parseCapacityGb(chipA.romCapacity)
        val romB = parseCapacityGb(chipB.romCapacity)
        val ramA = parseCapacityGb(chipA.ramCapacity)
        val ramB = parseCapacityGb(chipB.ramCapacity)
        val priceDiff = chipA.scrapValuePkr - chipB.scrapValuePkr
        val priceDiffPct = if (chipB.scrapValuePkr > 0.0) {
            (priceDiff / chipB.scrapValuePkr) * 100.0
        } else null
        val samePkg = chipA.bgaPackage.equals(chipB.bgaPackage, ignoreCase = true)
        val sameFamily = normalizeStorageFamily(chipA.chipType) == normalizeStorageFamily(chipB.chipType)

        val (verdictEn, verdictUr) = when {
            priceDiff > 0 ->
                "${chipA.partNumber} pays Rs. ${priceDiff.toInt()} more per chip than ${chipB.partNumber}." to
                    "${chipA.partNumber} کی قیمت ${chipB.partNumber} سے Rs. ${priceDiff.toInt()} فی چپ زیادہ ہے۔"
            priceDiff < 0 ->
                "${chipB.partNumber} pays Rs. ${(-priceDiff).toInt()} more per chip than ${chipA.partNumber}." to
                    "${chipB.partNumber} کی قیمت ${chipA.partNumber} سے Rs. ${(-priceDiff).toInt()} فی چپ زیادہ ہے۔"
            else ->
                "Both chips are valued equally at Rs. ${chipA.scrapValuePkr.toInt()} each." to
                    "دونوں چپس کی قیمت برابر Rs. ${chipA.scrapValuePkr.toInt()} فی چپ ہے۔"
        }

        return IcComparisonSummary(
            chipA = chipA,
            chipB = chipB,
            romGbA = romA,
            romGbB = romB,
            ramGbA = ramA,
            ramGbB = ramB,
            priceDiffPkr = priceDiff,
            priceDiffPercent = priceDiffPct,
            samePackage = samePkg,
            sameFamily = sameFamily,
            verdictEn = verdictEn,
            verdictUr = verdictUr
        )
    }

    fun normalizeStorageFamily(chipType: String): String {
        val u = chipType.uppercase(Locale.ROOT)
        return when {
            u.contains("UMCP") || u.contains("3IC") -> "UMCP"
            u.contains("EMCP") -> "EMCP"
            u.contains("UFS") -> "UFS"
            u.contains("EMMC") -> "EMMC"
            u.contains("NVME") || u.contains("SSD") || u.contains("NAND") -> "SSD"
            u.contains("LPDDR") || u.contains("DDR") || u.contains("RAM") -> "RAM"
            else -> "OTHER"
        }
    }

    fun parseCapacityGb(text: String): Double? {
        val match = CAP_EXTRACT_REGEX.find(text) ?: return null
        val value = match.groupValues[1].toDoubleOrNull() ?: return null
        return when (match.groupValues[2].uppercase(Locale.ROOT)) {
            "TB" -> value * 1024.0
            "GB" -> value
            "MB" -> value / 1024.0
            else -> null
        }
    }
}
