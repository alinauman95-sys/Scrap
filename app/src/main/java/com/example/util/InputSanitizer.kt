package com.example.util

/**
 * Security & input sanitization helpers shared across UI, ViewModels, and Repositories.
 * Protects against URI/intent parameter injection, filename path traversal,
 * invalid Firestore document IDs, and non-finite / out-of-bounds numeric values.
 */
object InputSanitizer {

    private val FIRESTORE_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")

    /**
     * Normalizes a Pakistani or international phone number into a digits-only E.164-style
     * string safe for interpolation into `https://wa.me/<digits>` or `api.whatsapp.com`.
     * Returns [fallback] if the cleaned input does not contain 10..15 digits.
     */
    fun normalizeWhatsAppNumber(rawPhone: String, fallback: String): String {
        val basePart = rawPhone.trim()
            .substringBefore('?')
            .substringBefore('&')
            .substringBefore('#')
            .substringBefore(';')
        val digits = basePart.filter { it.isDigit() }
        val normalized = when {
            digits.startsWith("00") && digits.length >= 12 -> digits.drop(2)
            digits.startsWith("03") && digits.length == 11 -> "92" + digits.drop(1)
            digits.startsWith("0") && digits.length in 10..12 -> "92" + digits.drop(1)
            digits.startsWith("3") && digits.length == 10 -> "92$digits"
            else -> digits
        }
        return if (normalized.length in 10..15 && normalized.all { it.isDigit() }) {
            normalized
        } else {
            fallback.filter { it.isDigit() }.ifBlank { "923014243420" }
        }
    }

    /**
     * Strips query/extension suffixes and non-digit characters (preserving optional leading '+') for safe `tel:` URIs.
     */
    fun sanitizeDialPhone(rawPhone: String): String {
        val trimmed = rawPhone.trim()
            .substringBefore(';')
            .substringBefore(',')
            .substringBefore('?')
            .substringBefore('&')
            .substringBefore('#')
        val hasLeadingPlus = trimmed.startsWith("+")
        val digits = trimmed.filter { it.isDigit() }.take(15)
        if (digits.isEmpty()) return ""
        return if (hasLeadingPlus) "+$digits" else digits
    }

    /**
     * Sanitizes arbitrary strings into strict Firestore / filename-safe IDs (`[A-Za-z0-9_-]`).
     */
    fun sanitizeDocId(raw: String, fallback: String = "doc", maxLen: Int = 120): String {
        val cleaned = raw.trim()
            .replace(Regex("[^A-Za-z0-9_\\-]"), "_")
            .trim('_')
            .take(maxLen)
        return cleaned.ifBlank { fallback }
    }

    fun isValidFirestoreId(id: String): Boolean {
        return id.length in 1..128 && FIRESTORE_ID_REGEX.matches(id)
    }

    /**
     * Guards against `NaN` / `Infinity` and clamps numeric values to safe domain bounds.
     */
    fun safeFiniteDouble(
        value: Double,
        fallback: Double = 0.0,
        min: Double = 0.0,
        max: Double = 100_000_000.0
    ): Double {
        if (!value.isFinite()) return fallback.coerceIn(min, max)
        return value.coerceIn(min, max)
    }

    /**
     * Validates a regional Mandi city multiplier within safe operational bounds (0.5x .. 2.0x).
     */
    fun parseCityMultiplier(raw: String): Double? {
        val parsed = raw.trim().toDoubleOrNull() ?: return null
        if (!parsed.isFinite() || parsed < 0.5 || parsed > 2.0) return null
        return kotlin.math.round(parsed * 1000.0) / 1000.0
    }

    /**
     * Normalizes user-entered names, labels, and tags into a single safe line
     * stripped of control characters and bounded to [maxLen].
     */
    fun cleanSingleLine(
        raw: String,
        fallback: String = "",
        maxLen: Int = 120
    ): String {
        val cleaned = raw
            .replace(Regex("[\\u0000-\\u001F\\u007F]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(maxLen)
        return cleaned.ifBlank { fallback }
    }

    /**
     * Normalizes multi-line user notes or offer messages while preserving newlines
     * and stripping unsafe ASCII control characters.
     */
    fun cleanMultiLine(
        raw: String,
        fallback: String = "",
        maxLen: Int = 500
    ): String {
        val cleaned = raw
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .replace(Regex("[\\u0000-\\u0008\\u000B-\\u001F\\u007F]+"), " ")
            .trim()
            .take(maxLen)
        return cleaned.ifBlank { fallback }
    }
}
