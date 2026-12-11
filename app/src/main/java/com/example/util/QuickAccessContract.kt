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

    fun sanitizeIncomingIcQuery(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return InputSanitizer.cleanSingleLine(raw, fallback = "", maxLen = 64)
            .replace(ALLOWED_IC_CHARS_REGEX, "")
            .uppercase(Locale.ROOT)
            .take(40)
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
