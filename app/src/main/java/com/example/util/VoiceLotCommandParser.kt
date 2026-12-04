package com.example.util

import com.example.data.model.ScrapRateItem

data class ParsedVoiceLotItem(
    val rateItem: ScrapRateItem,
    val quantity: Double,
    val unit: String,
    val rawClause: String
)

/**
 * Pure offline parser converting spoken/typed English & Roman-Urdu shopkeeper commands
 * (e.g., "10 piece 128gb emcp, 5 kg nokia board") into matched catalog lot entries.
 */
object VoiceLotCommandParser {

    private val numberWords = mapOf(
        "ek" to 1.0, "aik" to 1.0, "one" to 1.0,
        "do" to 2.0, "two" to 2.0,
        "teen" to 3.0, "three" to 3.0,
        "char" to 4.0, "chaar" to 4.0, "four" to 4.0,
        "panch" to 5.0, "paanch" to 5.0, "five" to 5.0,
        "che" to 6.0, "chay" to 6.0, "six" to 6.0,
        "saat" to 7.0, "seven" to 7.0,
        "aath" to 8.0, "eight" to 8.0,
        "nau" to 9.0, "nine" to 9.0,
        "das" to 10.0, "ten" to 10.0,
        "pandrah" to 15.0, "fifteen" to 15.0,
        "bees" to 20.0, "twenty" to 20.0,
        "pachees" to 25.0, "pachis" to 25.0,
        "tees" to 30.0, "thirty" to 30.0,
        "chalis" to 40.0, "forty" to 40.0,
        "pachas" to 50.0, "fifty" to 50.0,
        "sau" to 100.0, "so" to 100.0, "hundred" to 100.0
    )

    private val synonymTokens = mapOf(
        "kilo" to "kg",
        "kilogram" to "kg",
        "kilograms" to "kg",
        "pcs" to "piece",
        "pieces" to "piece",
        "dana" to "piece",
        "daana" to "piece",
        "nag" to "piece",
        "nug" to "piece",
        "button" to "nokia",
        "keypad" to "nokia",
        "iphone" to "apple",
        "boards" to "board",
        "motherboards" to "board",
        "motherboard" to "board",
        "chips" to "ic",
        "memory" to "emcp"
    )

    private val unitTokens = setOf("kg", "kilo", "kilogram", "kilograms", "piece", "pieces", "pcs", "dana", "daana", "nag", "nug")

    fun parseCommand(rawTranscript: String, catalog: List<ScrapRateItem>): List<ParsedVoiceLotItem> {
        if (rawTranscript.isBlank() || catalog.isEmpty()) return emptyList()

        val clauses = rawTranscript
            .take(1_000)
            .replace(" اور ", ",")
            .replace(" aur ", ",", ignoreCase = true)
            .replace(" and ", ",", ignoreCase = true)
            .split(',', '\n', ';')
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .take(20)

        val results = mutableListOf<ParsedVoiceLotItem>()

        for (clause in clauses) {
            // Merge spaced capacity markers like "128 gb" -> "128gb" or "1 tb" -> "1tb"
            // so speech recognizer spacing never causes capacity digits to become quantity!
            val normalizedClause = clause.lowercase()
                .replace(Regex("\\b(\\d{1,4})\\s*(gb|tb)\\b"), "$1$2")
            val tokens = Regex("[a-z0-9.]+")
                .findAll(normalizedClause)
                .map { it.value }
                .toList()

            if (tokens.isEmpty()) continue

            // Extract quantity (numeric token or Roman-Urdu/English number word)
            var quantity = 1.0
            var hasExplicitQty = false
            var explicitUnit: String? = null
            val queryTokens = mutableListOf<String>()

            tokens.forEach { tok ->
                val num = tok.toDoubleOrNull()
                if (num != null && num.isFinite() && num > 0.0 && num <= 50_000.0 && !hasExplicitQty) {
                    quantity = num
                    hasExplicitQty = true
                } else if (numberWords.containsKey(tok) && !hasExplicitQty) {
                    quantity = numberWords[tok] ?: 1.0
                    hasExplicitQty = true
                } else if (unitTokens.contains(tok)) {
                    explicitUnit = if (tok.startsWith("k")) "KG" else "Piece"
                } else {
                    queryTokens.add(synonymTokens[tok] ?: tok)
                }
            }

            if (queryTokens.isEmpty()) continue

            val matched = findBestCatalogMatch(queryTokens, explicitUnit, catalog)
            if (matched != null) {
                results.add(
                    ParsedVoiceLotItem(
                        rateItem = matched,
                        quantity = InputSanitizer.safeFiniteDouble(quantity, fallback = 1.0, min = 0.1, max = 50_000.0),
                        unit = explicitUnit ?: matched.unit,
                        rawClause = clause
                    )
                )
            }
        }
        return results
    }

    private fun findBestCatalogMatch(
        queryTokens: List<String>,
        explicitUnit: String?,
        catalog: List<ScrapRateItem>
    ): ScrapRateItem? {
        var bestItem: ScrapRateItem? = null
        var bestScore = 0

        for (item in catalog) {
            val haystack = "${item.name} ${item.purityOrGrade} ${item.description}".lowercase()
            var score = 0
            for (qt in queryTokens) {
                if (qt.length < 2) continue
                if (haystack.contains(qt)) {
                    // Capacity/IC markers like 128gb, 256gb, emcp, ufs, nokia weigh heavier
                    score += if (qt.endsWith("gb") || qt.endsWith("tb") || qt == "emcp" || qt == "ufs" || qt == "gold") 5 else 3
                }
            }
            if (explicitUnit != null && item.unit.equals(explicitUnit, ignoreCase = true)) {
                score += 1
            }
            if (score > bestScore) {
                bestScore = score
                bestItem = item
            }
        }
        return if (bestScore >= 3) bestItem else null
    }
}
