package com.example.util

import com.example.data.model.DecodedIcChip
import java.text.NumberFormat
import java.util.Locale

/**
 * Shared intent extras, sanitization, and compact widget/popup formatting helpers
 * for Home Screen Widgets, Quick Settings Tile, App Shortcuts, and Quick IC Popup.
 */
object QuickAccessContract {

    const val EXTRA_OPEN_TAB = "extra_open_tab"
    const val EXTRA_IC_QUERY = "extra_ic_query"
    const val EXTRA_OPEN_SCANNER = "extra_open_scanner"
    const val EXTRA_PRESET_IC = "extra_preset_ic"
    const val EXTRA_AUTO_PASTE = "extra_auto_paste"

    private val ALLOWED_TABS = setOf(
        "RATES",
        "FIRESTORE_RATES",
        "TRENDS",
        "IC_CHECKER",
        "CALCULATOR",
        "MALIK_IC",
        "GUIDE"
    )

    private val ALLOWED_IC_CHARS_REGEX = Regex("[^A-Za-z0-9\\-_./+]")
    private val TOKEN_SPLIT_REGEX = Regex("[\\s,;:!?()\\[\\]{}\"']+")
    private val NOISE_WORDS = setOf(
        "BHAI", "CHECK", "RATE", "PRICE", "KITNA", "KITNE", "KITNY", "BATAO", "BTAO", "BTA",
        "WALA", "ISKA", "ISKI", "YE", "YEH", "HAI", "BOARD", "CHIP", "MODEL", "CODE", "NUMBER",
        "PLEASE", "PLZ", "SEND", "GB", "RAM", "ROM", "EMCP", "EMMC", "UFS", "OFFER", "DEKHO"
    )

    fun sanitizeIncomingIcQuery(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return InputSanitizer.cleanSingleLine(raw, fallback = "", maxLen = 64)
            .replace(ALLOWED_IC_CHARS_REGEX, "")
            .uppercase(Locale.ROOT)
            .take(40)
    }

    /**
     * Extracts the most likely IC part number from a full chat sentence, selected text,
     * or copied clipboard message (e.g. "Bhai ye KMQE10013M-B318 kitny gb hai?").
     */
    fun extractBestIcCodeFromText(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val trimmed = InputSanitizer.cleanSingleLine(raw, fallback = "", maxLen = 300)
        if (trimmed.isBlank()) return ""

        val tokens = trimmed.split(TOKEN_SPLIT_REGEX)
            .map { it.replace(ALLOWED_IC_CHARS_REGEX, "").trim('-', '.', '/', '+').uppercase(Locale.ROOT) }
            .filter { it.length in 3..32 && it !in NOISE_WORDS }

        if (tokens.isEmpty()) return sanitizeIncomingIcQuery(trimmed)

        // 1. Strongest: known IC prefix + contains at least one digit
        tokens.firstOrNull { tok ->
            tok.length >= 4 &&
                tok.any { it.isDigit() } &&
                tok.any { it.isLetter() } &&
                SpokenIcCodeMatcher.hasKnownIcPrefix(tok.replace("-", ""))
        }?.let { return it }

        // 2. Next: any known IC prefix (even 4+ letters like KMQE / KLUDG)
        tokens.firstOrNull { tok ->
            tok.length >= 4 && SpokenIcCodeMatcher.hasKnownIcPrefix(tok.replace("-", ""))
        }?.let { return it }

        // 3. Fallback: longest mixed alphanumeric token (likely a part number)
        tokens.filter { it.length >= 4 && it.any { c -> c.isDigit() } && it.any { c -> c.isLetter() } }
            .maxByOrNull { it.length }
            ?.let { return it }

        // 4. Single-word clean input
        if (tokens.size == 1) return tokens.first()

        return sanitizeIncomingIcQuery(trimmed)
    }

    fun resolveLaunchTabName(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val normalized = InputSanitizer.cleanSingleLine(raw, fallback = "", maxLen = 32)
            .uppercase(Locale.ROOT)
        return normalized.takeIf { it in ALLOWED_TABS }
    }

    fun formatWidgetIcSummary(chip: DecodedIcChip): String {
        val parts = mutableListOf<String>()
        val brand = chip.manufacturer.substringBefore(" ").trim()
        if (brand.isNotBlank() && !brand.equals("Unknown", ignoreCase = true)) {
            parts.add(brand)
        }
        if (chip.romCapacity.isNotBlank() && !chip.romCapacity.equals("N/A", ignoreCase = true)) {
            parts.add(chip.romCapacity)
        }
        if (chip.ramCapacity.isNotBlank() &&
            !chip.ramCapacity.startsWith("N/A", ignoreCase = true)
        ) {
            parts.add(chip.ramCapacity)
        }
        if (chip.bgaPackage.isNotBlank() && !chip.bgaPackage.equals("N/A", ignoreCase = true)) {
            parts.add(chip.bgaPackage)
        }
        return parts.joinToString(" • ").ifBlank { chip.chipType.ifBlank { "Mobile IC" } }.take(120)
    }

    fun formatPkrRateShort(pricePkr: Double): String {
        val safe = InputSanitizer.safeFiniteDouble(pricePkr, fallback = 0.0, min = 0.0)
        if (safe <= 0.0) return "Market Rate"
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 0
        }
        return "Rs. ${formatter.format(safe)}"
    }

    fun buildQuickCopySummary(chip: DecodedIcChip): String {
        val rate = formatPkrRateShort(chip.scrapValuePkr)
        val spec = formatWidgetIcSummary(chip)
        return "${chip.partNumber} | $spec | Rate: $rate (${chip.scrapGrade.ifBlank { "Mandi" }})"
    }
}
