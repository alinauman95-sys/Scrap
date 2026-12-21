package com.example.util

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import com.example.data.model.DecodedIcChip
import com.example.data.repository.IcDecoderEngine
import java.util.Locale

enum class SpokenGbMatchKind {
    EXACT,
    PREFIX_UNIQUE_GB,
    PREFIX_MULTI_GB,
    HEURISTIC,
    IGNORED_CHATTER,
    NOT_FOUND
}

data class EarbudStealthSettings(
    val wakeWordEnabled: Boolean = false,
    val wakeWord: String = "check",
    val strictPrefixEnabled: Boolean = false,
    val silentOnFailEnabled: Boolean = false,
    val ultraShortWhisperEnabled: Boolean = false,
    val volumeTriggerEnabled: Boolean = true,
    val pocketBlackEnabled: Boolean = true,
    val earbudsOnlySafety: Boolean = false,
    val autoLoopEnabled: Boolean = true
) {
    companion object {
        fun load(context: Context): EarbudStealthSettings {
            val pm = com.example.data.repository.PreferencesManager
            return EarbudStealthSettings(
                wakeWordEnabled = pm.isEarbudWakeWordEnabled(context),
                wakeWord = pm.getEarbudWakeWord(context),
                strictPrefixEnabled = pm.isEarbudStrictPrefixEnabled(context),
                silentOnFailEnabled = pm.isEarbudSilentOnFailEnabled(context),
                ultraShortWhisperEnabled = pm.isEarbudUltraShortWhisperEnabled(context),
                volumeTriggerEnabled = pm.isEarbudVolumeTriggerEnabled(context),
                pocketBlackEnabled = pm.isEarbudPocketBlackEnabled(context),
                earbudsOnlySafety = pm.isEarbudOnlySafetyEnabled(context),
                autoLoopEnabled = pm.isEarbudAutoLoopEnabled(context)
            )
        }
    }
}

data class EarbudConnectionStatus(
    val isConnected: Boolean,
    val isBluetooth: Boolean,
    val labelEn: String,
    val labelUr: String
)

data class SpokenGbResult(
    val rawSpoken: String,
    val normalizedCode: String,
    val matchKind: SpokenGbMatchKind,
    val primaryChip: DecodedIcChip?,
    val matchedChips: List<DecodedIcChip>,
    val gbOptions: List<String>,
    val confidencePercent: Int,
    val isRamOnly: Boolean,
    val headlineGb: String,
    val whisperTextEn: String,
    val whisperTextUr: String,
    val fullTextEn: String,
    val fullTextUr: String
)

/**
 * 100% Free, 100% Offline spoken IC code normalizer & fast GB resolver.
 * Turns short spoken prefixes ("kay em eight v", "k m q e 6", "h nine h q") into instant
 * earbud-friendly GB whispers with zero API or billing calls.
 */
object SpokenIcCodeMatcher {

    private val FILLER_WORDS = setOf(
        "ic", "code", "part", "number", "chip", "check", "gb", "gigabyte", "gigabytes",
        "kitne", "kitny", "kitna", "batao", "btao", "bta", "dash", "hyphen", "minus",
        "space", "dot", "point", "please", "bhai", "ye", "yeh", "wala", "iska", "iski"
    )

    private val PHONETIC_TOKENS = mapOf(
        // Digits
        "zero" to "0", "oh" to "0", "o" to "O", "nil" to "0",
        "one" to "1", "won" to "1", "ek" to "1",
        "two" to "2", "to" to "2", "too" to "2", "do" to "2",
        "three" to "3", "tree" to "3", "teen" to "3",
        "four" to "4", "for" to "4", "char" to "4",
        "five" to "5", "panch" to "5",
        "six" to "6", "che" to "6",
        "seven" to "7", "saat" to "7",
        "eight" to "8", "ate" to "8", "aath" to "8",
        "nine" to "9", "niner" to "9", "nau" to "9",
        // Spoken English letters (helps when STT writes words instead of letters)
        "aye" to "A", "ay" to "A", "alpha" to "A",
        "bee" to "B", "be" to "B", "bravo" to "B",
        "see" to "C", "sea" to "C", "charlie" to "C",
        "dee" to "D", "delta" to "D",
        "ee" to "E", "echo" to "E",
        "eff" to "F", "ef" to "F", "foxtrot" to "F",
        "gee" to "G", "ji" to "G", "golf" to "G",
        "aitch" to "H", "etch" to "H", "ech" to "H", "hotel" to "H",
        "eye" to "I", "india" to "I",
        "jay" to "J", "juliet" to "J",
        "kay" to "K", "kilo" to "K",
        "el" to "L", "ell" to "L", "lima" to "L",
        "em" to "M", "mike" to "M",
        "en" to "N", "november" to "N",
        "oscar" to "O",
        "pee" to "P", "pea" to "P", "papa" to "P",
        "cue" to "Q", "queue" to "Q", "que" to "Q", "quebec" to "Q",
        "are" to "R", "ar" to "R", "romeo" to "R",
        "ess" to "S", "es" to "S", "sierra" to "S",
        "tee" to "T", "tea" to "T", "tango" to "T",
        "you" to "U", "uniform" to "U",
        "vee" to "V", "we" to "V", "victor" to "V",
        "doubleyou" to "W", "whiskey" to "W",
        "ex" to "X", "eks" to "X", "xray" to "X",
        "why" to "Y", "yankee" to "Y",
        "zee" to "Z", "zed" to "Z", "zulu" to "Z"
    )

    private val CLEAN_SPLIT_REGEX = Regex("""[\s\-_.,/:;]+""")
    private val NON_ALNUM_REGEX = Regex("""[^A-Z0-9]""")
    private val COMPACT_GB_REGEX = Regex("""(\d+\s*(?:GB|TB|MB))""", RegexOption.IGNORE_CASE)
    private val NUMBER_ONLY_REGEX = Regex("""(\d+)""")

    private val KNOWN_IC_PREFIXES = listOf(
        "SDIN", "THGB", "THG", "KLUD", "KLUE", "KLUC", "KLM", "KM8", "KMQ", "KMR", "KMF", "KMD", "K3U", "K4",
        "H9H", "H9T", "H9C", "HN8", "H26", "H28", "H2J", "MT29", "MT62", "MT53", "MTFC",
        "FEUD", "FES", "YMU", "YME", "YM", "SD", "KM", "KL", "H9", "HN", "MT", "TH", "FE", "K3",
        "CXD", "JS2", "EMM", "29F", "BW", "BI", "RY", "SC", "NC", "NT", "ED", "SM"
    )

    fun hasKnownIcPrefix(code: String): Boolean {
        val up = code.uppercase(Locale.ROOT)
        if (up.length < 3) return false
        return KNOWN_IC_PREFIXES.any { up.startsWith(it) }
    }

    /**
     * If wake word is present inside spoken conversation (e.g. "bhai acha model K M 8 V"),
     * returns only the trailing part after the wake word ("K M 8 V"). Returns null if missing.
     */
    fun extractAfterWakeWord(rawSpoken: String, wakeWord: String): String? {
        val cleanWake = wakeWord.trim().lowercase(Locale.ROOT)
        if (cleanWake.isBlank()) return rawSpoken
        val normalizedRaw = rawSpoken.lowercase(Locale.ROOT)
        val regex = Regex("""\b${Regex.escape(cleanWake)}\b""")
        val match = regex.find(normalizedRaw) ?: return null
        return rawSpoken.substring(match.range.last + 1).trim()
    }

    private fun ultraShortNumber(label: String): String {
        val num = NUMBER_ONLY_REGEX.find(label)?.groupValues?.get(1) ?: return label
        return if (label.contains("TB", ignoreCase = true)) "$num T" else num
    }

    /**
     * Converts spoken text like "kay em eight v seven", "k m q e 6", or "check H9HQ please"
     * into a compact uppercase IC code fragment like "KM8V7", "KMQE6", or "H9HQ".
     */
    fun normalizeSpokenCode(raw: String): String {
        val cleaned = raw.trim()
            .lowercase(Locale.ROOT)
            .replace("double you", "doubleyou")
            .replace("x ray", "xray")
            .replace("x-ray", "xray")

        val tokens = cleaned.split(CLEAN_SPLIT_REGEX).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return ""

        val out = StringBuilder()
        var i = 0
        while (i < tokens.size) {
            val tok = tokens[i]
            if (tok == "double" && i + 1 < tokens.size) {
                val next = mapToken(tokens[i + 1])
                if (next.isNotEmpty()) {
                    out.append(next).append(next)
                    i += 2
                    continue
                }
            }
            if (tok == "triple" && i + 1 < tokens.size) {
                val next = mapToken(tokens[i + 1])
                if (next.isNotEmpty()) {
                    out.append(next).append(next).append(next)
                    i += 2
                    continue
                }
            }
            if (tok in FILLER_WORDS) {
                i++
                continue
            }
            out.append(mapToken(tok))
            i++
        }
        return NON_ALNUM_REGEX.replace(out.toString().uppercase(Locale.ROOT), "")
    }

    private fun mapToken(tok: String): String {
        if (tok in FILLER_WORDS) return ""
        val mapped = PHONETIC_TOKENS[tok]
        if (mapped != null) return mapped
        return NON_ALNUM_REGEX.replace(tok.uppercase(Locale.ROOT), "")
    }

    private fun shortGbLabel(chip: DecodedIcChip): String {
        val rawCap = IcDecoderEngine.getDisplayCapacityLabel(chip)
        val match = COMPACT_GB_REGEX.find(rawCap)
        return match?.groupValues?.get(1)?.replace(Regex("""\s+"""), " ")?.uppercase(Locale.ROOT)
            ?: rawCap
    }

    private fun spokenGbPhrase(label: String): String {
        return label.replace("GB", "GB").replace("TB", "TB").trim()
    }

    fun resolveSpokenGb(
        rawSpoken: String,
        catalog: List<DecodedIcChip>,
        stealthSettings: EarbudStealthSettings = EarbudStealthSettings()
    ): SpokenGbResult {
        val afterWake = if (stealthSettings.wakeWordEnabled) {
            extractAfterWakeWord(rawSpoken, stealthSettings.wakeWord)
                ?: return ignoredChatterResult(rawSpoken, "", "No wake word (${stealthSettings.wakeWord})")
        } else {
            rawSpoken
        }

        val code = normalizeSpokenCode(afterWake)
        if (code.length < 2) {
            return if (stealthSettings.silentOnFailEnabled || stealthSettings.wakeWordEnabled) {
                ignoredChatterResult(rawSpoken, code, "Too short — ignored")
            } else {
                SpokenGbResult(
                    rawSpoken = rawSpoken,
                    normalizedCode = code,
                    matchKind = SpokenGbMatchKind.NOT_FOUND,
                    primaryChip = null,
                    matchedChips = emptyList(),
                    gbOptions = emptyList(),
                    confidencePercent = 0,
                    isRamOnly = false,
                    headlineGb = "—",
                    whisperTextEn = "Say code again",
                    whisperTextUr = "کوڈ دوبارہ بولیں",
                    fullTextEn = "Please speak at least 3 letters or digits of the IC code.",
                    fullTextUr = "براہ کرم آئی سی کوڈ کے کم از کم 3 حروف یا نمبر بولیں۔"
                )
            }
        }

        if (stealthSettings.strictPrefixEnabled && (code.length < 4 || !hasKnownIcPrefix(code))) {
            return ignoredChatterResult(rawSpoken, code, "Ignored chatter (not an IC prefix)")
        }

        val cxdbAlias = if (code.startsWith("CXDB8")) "CXDBB" + code.removePrefix("CXDB8") else null

        // 1. Exact part-number match (highest priority)
        val exact = catalog.firstOrNull { chip ->
            val pn = chip.partNumber.uppercase(Locale.ROOT).replace("-", "")
            pn == code || (cxdbAlias != null && pn == cxdbAlias)
        }?.let { IcDecoderEngine.applyLiveRates(it) }

        if (exact != null) {
            val gb = shortGbLabel(exact)
            val isRam = IcDecoderEngine.isDiscreteRamChip(exact)
            val rate = exact.scrapValuePkr.toInt()
            val ultraEn = if (isRam) "zero" else ultraShortNumber(gb)
            return SpokenGbResult(
                rawSpoken = rawSpoken,
                normalizedCode = code,
                matchKind = SpokenGbMatchKind.EXACT,
                primaryChip = exact,
                matchedChips = listOf(exact),
                gbOptions = listOf(gb),
                confidencePercent = 100,
                isRamOnly = isRam,
                headlineGb = if (isRam) "$gb RAM" else gb,
                whisperTextEn = if (stealthSettings.ultraShortWhisperEnabled) ultraEn else if (isRam) "RAM only, zero" else spokenGbPhrase(gb),
                whisperTextUr = if (stealthSettings.ultraShortWhisperEnabled) ultraEn else if (isRam) "صرف ریم، زیرو" else "$gb",
                fullTextEn = if (isRam) "$gb RAM only. No separate storage rate." else "${exact.manufacturer} $gb ${exact.chipType}, Rs. $rate",
                fullTextUr = if (isRam) "$gb صرف ریم۔ الگ قیمت نہیں۔" else "${exact.manufacturer} $gb، ریٹ $rate روپے۔"
            )
        }

        // 2. Prefix match in verified catalog (handles short 3-5 char codes spoken discreetly!)
        val prefixMatches = catalog.filter { chip ->
            val pn = chip.partNumber.uppercase(Locale.ROOT).replace("-", "")
            pn.startsWith(code) || (cxdbAlias != null && pn.startsWith(cxdbAlias))
        }

        if (prefixMatches.isNotEmpty()) {
            val liveMatches = prefixMatches.map { IcDecoderEngine.applyLiveRates(it) }
            val allRam = liveMatches.all { IcDecoderEngine.isDiscreteRamChip(it) }
            val storagePool = if (allRam) liveMatches else liveMatches.filterNot { IcDecoderEngine.isDiscreteRamChip(it) }

            val gbCounts = storagePool
                .groupingBy { shortGbLabel(it) }
                .eachCount()
                .entries
                .sortedByDescending { it.value }

            val topGb = gbCounts.first().key
            val topShare = ((gbCounts.first().value * 100.0) / storagePool.size.coerceAtLeast(1)).toInt()
                .coerceIn(1, 100)
            val orderedOptions = gbCounts.take(3).map { it.key }
            val primary = storagePool.firstOrNull { shortGbLabel(it) == topGb } ?: liveMatches.first()
            val rate = primary.scrapValuePkr.toInt()

            return if (gbCounts.size == 1) {
                val ultraEn = if (allRam) "zero" else ultraShortNumber(topGb)
                SpokenGbResult(
                    rawSpoken = rawSpoken,
                    normalizedCode = code,
                    matchKind = SpokenGbMatchKind.PREFIX_UNIQUE_GB,
                    primaryChip = primary,
                    matchedChips = liveMatches.take(6),
                    gbOptions = listOf(topGb),
                    confidencePercent = 100,
                    isRamOnly = allRam,
                    headlineGb = if (allRam) "$topGb RAM" else topGb,
                    whisperTextEn = if (stealthSettings.ultraShortWhisperEnabled) ultraEn else if (allRam) "RAM only, zero" else spokenGbPhrase(topGb),
                    whisperTextUr = if (stealthSettings.ultraShortWhisperEnabled) ultraEn else if (allRam) "صرف ریم، زیرو" else topGb,
                    fullTextEn = if (allRam) "$topGb RAM only. No storage rate." else "${primary.manufacturer} $topGb, Rs. $rate",
                    fullTextUr = if (allRam) "$topGb صرف ریم۔ الگ قیمت نہیں۔" else "${primary.manufacturer} $topGb، ریٹ $rate روپے۔"
                )
            } else {
                val optionsSpeechEn = orderedOptions.joinToString(" or ")
                val optionsSpeechUr = orderedOptions.joinToString(" یا ")
                val ultraOptions = if (allRam) "zero" else if (topShare >= 70) ultraShortNumber(topGb) else orderedOptions.joinToString(" or ") { ultraShortNumber(it) }
                val mostlyPrefix = if (topShare >= 70) "Mostly $topGb" else optionsSpeechEn
                val mostlyPrefixUr = if (topShare >= 70) "زیادہ امکان $topGb" else optionsSpeechUr
                SpokenGbResult(
                    rawSpoken = rawSpoken,
                    normalizedCode = code,
                    matchKind = SpokenGbMatchKind.PREFIX_MULTI_GB,
                    primaryChip = primary,
                    matchedChips = liveMatches.take(6),
                    gbOptions = orderedOptions,
                    confidencePercent = topShare,
                    isRamOnly = allRam,
                    headlineGb = if (allRam) "${orderedOptions.joinToString(" / ")} RAM" else orderedOptions.joinToString(" / "),
                    whisperTextEn = if (stealthSettings.ultraShortWhisperEnabled) ultraOptions else if (allRam) "RAM only, zero" else mostlyPrefix,
                    whisperTextUr = if (stealthSettings.ultraShortWhisperEnabled) ultraOptions else if (allRam) "صرف ریم، زیرو" else mostlyPrefixUr,
                    fullTextEn = if (allRam) "RAM only: $optionsSpeechEn" else "Could be $optionsSpeechEn. Top match $topGb at Rs. $rate.",
                    fullTextUr = if (allRam) "صرف ریم: $optionsSpeechUr" else "$optionsSpeechUr ممکن ہے۔ سب سے زیادہ $topGb۔"
                )
            }
        }

        // 3. Offline JEDEC heuristic fallback (still 100% free & offline!)
        val decoded = runCatching {
            IcDecoderEngine.applyLiveRates(IcDecoderEngine.decode(code))
        }.getOrNull()

        if (decoded != null && !IcDecoderEngine.isUnverifiedChip(decoded)) {
            val gb = shortGbLabel(decoded)
            val isRam = IcDecoderEngine.isDiscreteRamChip(decoded)
            val rate = decoded.scrapValuePkr.toInt()
            val ultraEn = if (isRam) "zero" else ultraShortNumber(gb)
            return SpokenGbResult(
                rawSpoken = rawSpoken,
                normalizedCode = code,
                matchKind = SpokenGbMatchKind.HEURISTIC,
                primaryChip = decoded,
                matchedChips = listOf(decoded),
                gbOptions = listOf(gb),
                confidencePercent = 85,
                isRamOnly = isRam,
                headlineGb = if (isRam) "$gb RAM" else gb,
                whisperTextEn = if (stealthSettings.ultraShortWhisperEnabled) ultraEn else if (isRam) "RAM only, zero" else spokenGbPhrase(gb),
                whisperTextUr = if (stealthSettings.ultraShortWhisperEnabled) ultraEn else if (isRam) "صرف ریم، زیرو" else gb,
                fullTextEn = if (isRam) "$gb RAM only." else "${decoded.manufacturer} $gb, Rs. $rate",
                fullTextUr = if (isRam) "$gb صرف ریم۔" else "${decoded.manufacturer} $gb، ریٹ $rate روپے۔"
            )
        }

        if (stealthSettings.silentOnFailEnabled) {
            return ignoredChatterResult(rawSpoken, code, "Silent on fail (no match)")
        }

        return SpokenGbResult(
            rawSpoken = rawSpoken,
            normalizedCode = code,
            matchKind = SpokenGbMatchKind.NOT_FOUND,
            primaryChip = null,
            matchedChips = emptyList(),
            gbOptions = emptyList(),
            confidencePercent = 0,
            isRamOnly = false,
            headlineGb = "Not found",
            whisperTextEn = "Not found",
            whisperTextUr = "نہیں ملا",
            fullTextEn = "$code not found in offline database.",
            fullTextUr = "$code آف لائن ڈیٹا بیس میں نہیں ملا۔"
        )
    }

    private fun ignoredChatterResult(raw: String, code: String, reason: String) = SpokenGbResult(
        rawSpoken = raw,
        normalizedCode = code,
        matchKind = SpokenGbMatchKind.IGNORED_CHATTER,
        primaryChip = null,
        matchedChips = emptyList(),
        gbOptions = emptyList(),
        confidencePercent = 0,
        isRamOnly = false,
        headlineGb = "Ignored",
        whisperTextEn = "",
        whisperTextUr = "",
        fullTextEn = reason,
        fullTextUr = "گفتگو نظر انداز کی گئی"
    )

    /**
     * Checks whether Bluetooth earbuds or wired headphones are actively connected for audio output.
     */
    fun getEarbudConnectionStatus(context: Context): EarbudConnectionStatus {
        return try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val outputs = am?.getDevices(AudioManager.GET_DEVICES_OUTPUTS).orEmpty()
            val btDevice = outputs.firstOrNull { d ->
                d.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                    d.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                    (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        (d.type == AudioDeviceInfo.TYPE_BLE_HEADSET || d.type == AudioDeviceInfo.TYPE_BLE_SPEAKER))
            }
            if (btDevice != null) {
                val name = btDevice.productName?.toString()?.takeIf { it.isNotBlank() } ?: "Bluetooth Earbuds"
                return EarbudConnectionStatus(
                    isConnected = true,
                    isBluetooth = true,
                    labelEn = "Earbuds: $name",
                    labelUr = "ایئربڈز منسلک"
                )
            }
            val wired = outputs.firstOrNull { d ->
                d.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                    d.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                    d.type == AudioDeviceInfo.TYPE_USB_HEADSET
            }
            if (wired != null) {
                return EarbudConnectionStatus(
                    isConnected = true,
                    isBluetooth = false,
                    labelEn = "Wired Earbuds Connected",
                    labelUr = "وائرڈ ہیڈسیٹ منسلک"
                )
            }
            EarbudConnectionStatus(
                isConnected = false,
                isBluetooth = false,
                labelEn = "Phone Speaker (No Earbuds)",
                labelUr = "فون اسپیکر (ایئربڈز نہیں)"
            )
        } catch (_: Exception) {
            EarbudConnectionStatus(
                isConnected = false,
                isBluetooth = false,
                labelEn = "Phone Speaker",
                labelUr = "فون اسپیکر"
            )
        }
    }
}
