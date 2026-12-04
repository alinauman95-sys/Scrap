package com.example.util

import com.example.data.model.DecodedIcChip
import com.example.data.repository.IcDecoderEngine
import java.util.Locale

data class BatchIcParsedEntry(
    val rawCode: String,
    val quantity: Int,
    val decodedChip: DecodedIcChip,
    val isVerified: Boolean,
    val isDiscreteRam: Boolean
) {
    val unitPricePkr: Double
        get() = if (!isVerified || isDiscreteRam) 0.0 else decodedChip.scrapValuePkr

    val lineTotalPkr: Double
        get() = unitPricePkr * quantity
}

data class BatchIcValuationSummary(
    val entries: List<BatchIcParsedEntry>,
    val verifiedCount: Int,
    val unverifiedCount: Int,
    val totalPieces: Int,
    val totalValuePkr: Double
)

object IcBatchParser {

    private val leadingQtyPattern = Regex("""^(\d{1,4})\s*[x×*]?\s+([A-Za-z0-9][A-Za-z0-9\-_./+]{2,47})$""")
    private val trailingQtyPattern = Regex("""^([A-Za-z0-9][A-Za-z0-9\-_./+]{2,47})\s*(?:[x×*:=]\s*|pcs\s*|\s+)(\d{1,4})(?:\s*pcs?)?$""", RegexOption.IGNORE_CASE)
    private val bareCodePattern = Regex("""^([A-Za-z0-9][A-Za-z0-9\-_./+]{2,47})$""")

    fun parseAndValuate(rawInput: String): BatchIcValuationSummary {
        val bounded = rawInput.take(4000)
        if (bounded.isBlank()) {
            return BatchIcValuationSummary(
                entries = emptyList(),
                verifiedCount = 0,
                unverifiedCount = 0,
                totalPieces = 0,
                totalValuePkr = 0.0
            )
        }

        val lines = bounded
            .split('\n', ',', ';')
            .map { it.trim() }
            .filter { it.length >= 3 }
            .take(50)

        val entries = mutableListOf<BatchIcParsedEntry>()

        for (line in lines) {
            val cleanedLine = line.replace(Regex("""\s+"""), " ").trim()
            var code: String? = null
            var qty = 1

            trailingQtyPattern.matchEntire(cleanedLine)?.let { match ->
                code = match.groupValues[1]
                qty = match.groupValues[2].toIntOrNull()?.coerceIn(1, 5000) ?: 1
            }

            if (code == null) {
                leadingQtyPattern.matchEntire(cleanedLine)?.let { match ->
                    qty = match.groupValues[1].toIntOrNull()?.coerceIn(1, 5000) ?: 1
                    code = match.groupValues[2]
                }
            }

            if (code == null) {
                bareCodePattern.matchEntire(cleanedLine)?.let { match ->
                    code = match.groupValues[1]
                    qty = 1
                }
            }

            val normalizedCode = code?.uppercase(Locale.ROOT)?.trim() ?: continue
            if (normalizedCode.length < 3 || normalizedCode.all { it.isDigit() }) continue

            val decoded = IcDecoderEngine.applyLiveRates(IcDecoderEngine.decode(normalizedCode))
            val isUnverified = IcDecoderEngine.isUnverifiedChip(decoded)
            val isRam = IcDecoderEngine.isDiscreteRamChip(decoded)

            entries.add(
                BatchIcParsedEntry(
                    rawCode = normalizedCode,
                    quantity = qty,
                    decodedChip = decoded,
                    isVerified = !isUnverified,
                    isDiscreteRam = isRam
                )
            )
        }

        val verifiedEntries = entries.filter { it.isVerified }
        return BatchIcValuationSummary(
            entries = entries,
            verifiedCount = verifiedEntries.size,
            unverifiedCount = entries.size - verifiedEntries.size,
            totalPieces = entries.sumOf { it.quantity },
            totalValuePkr = entries.sumOf { it.lineTotalPkr }
        )
    }
}
