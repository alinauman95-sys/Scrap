package com.example.data.repository

import android.content.Context
import com.example.data.model.DecodedIcChip
import com.example.util.InputSanitizer
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

data class IcOcrCorrectionEntry(
    val misreadCode: String,
    val canonicalPartNumber: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class IcCatalogImportResult(
    val importedChips: List<DecodedIcChip>,
    val skippedCount: Int,
    val formatDetected: String,
    val errorMessage: String? = null
)

/**
 * #7 Self-Learning OCR Correction Memory:
 * Saves Admin-confirmed `misreadCode -> canonicalPartNumber` mappings locally so
 * recurring etched-OCR mistakes resolve instantaneously offline on future scans/searches.
 */
object IcOcrCorrectionStore {

    private const val PREFS_NAME = "malik_ic_ocr_corrections_v1"
    private const val KEY_CORRECTIONS_JSON = "ocr_correction_entries_v1"
    private const val MAX_ENTRIES = 300

    private val memoryMap = ConcurrentHashMap<String, IcOcrCorrectionEntry>()
    @Volatile
    private var loadedFromPrefs = false

    private fun normalizeCode(raw: String): String {
        return raw.trim()
            .uppercase(Locale.ROOT)
            .replace(Regex("[^A-Z0-9\\-]"), "")
            .take(48)
    }

    fun load(context: Context) {
        try {
            val prefs = (context.applicationContext ?: context)
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_CORRECTIONS_JSON, null) ?: run {
                loadedFromPrefs = true
                return
            }
            val arr = JSONArray(raw)
            memoryMap.clear()
            for (i in 0 until arr.length().coerceAtMost(MAX_ENTRIES)) {
                val obj = arr.optJSONObject(i) ?: continue
                val misread = normalizeCode(obj.optString("misreadCode", ""))
                val canonical = normalizeCode(obj.optString("canonicalPartNumber", ""))
                val ts = obj.optLong("createdAtMs", 0L)
                if (misread.length >= 3 && canonical.length >= 3) {
                    memoryMap[misread] = IcOcrCorrectionEntry(misread, canonical, ts)
                    val dashless = misread.replace("-", "")
                    if (dashless.length >= 3 && dashless != misread) {
                        memoryMap.putIfAbsent(dashless, IcOcrCorrectionEntry(misread, canonical, ts))
                    }
                }
            }
            loadedFromPrefs = true
        } catch (_: Throwable) {
            loadedFromPrefs = true
        }
    }

    private fun persist(context: Context) {
        try {
            val distinct = memoryMap.values
                .distinctBy { it.misreadCode }
                .sortedByDescending { it.createdAtMs }
                .take(MAX_ENTRIES)
            val arr = JSONArray()
            distinct.forEach { entry ->
                arr.put(
                    JSONObject().apply {
                        put("misreadCode", entry.misreadCode)
                        put("canonicalPartNumber", entry.canonicalPartNumber)
                        put("createdAtMs", entry.createdAtMs)
                    }
                )
            }
            val prefs = (context.applicationContext ?: context)
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_CORRECTIONS_JSON, arr.toString()).commit()
        } catch (_: Throwable) {
        }
    }

    fun saveCorrection(
        context: Context?,
        misreadRaw: String,
        canonicalPartRaw: String
    ): IcOcrCorrectionEntry? {
        val misread = normalizeCode(misreadRaw)
        val canonical = normalizeCode(canonicalPartRaw)
        if (misread.length < 3 || canonical.length < 3 || misread == canonical) return null

        val entry = IcOcrCorrectionEntry(misread, canonical, System.currentTimeMillis())
        memoryMap[misread] = entry
        val dashless = misread.replace("-", "")
        if (dashless.length >= 3) memoryMap[dashless] = entry
        if (context != null) persist(context)
        IcDecoderEngine.notifyCatalogUpdated()
        return entry
    }

    fun removeCorrection(context: Context?, misreadRaw: String): Boolean {
        val misread = normalizeCode(misreadRaw)
        val removed = memoryMap.remove(misread) != null
        val dashless = misread.replace("-", "")
        val removedDashless = if (dashless.isNotBlank()) memoryMap.remove(dashless) != null else false
        if ((removed || removedDashless) && context != null) {
            persist(context)
        }
        if (removed || removedDashless) {
            IcDecoderEngine.notifyCatalogUpdated()
        }
        return removed || removedDashless
    }

    fun resolveAlias(rawQuery: String): IcOcrCorrectionEntry? {
        val clean = normalizeCode(rawQuery)
        if (clean.length < 3) return null
        memoryMap[clean]?.let { return it }
        val dashless = clean.replace("-", "")
        if (dashless.length >= 3) {
            memoryMap[dashless]?.let { return it }
        }
        return null
    }

    fun getAllCorrections(): List<IcOcrCorrectionEntry> {
        return memoryMap.values
            .distinctBy { it.misreadCode }
            .sortedByDescending { it.createdAtMs }
    }

    fun clearInMemoryForTests() {
        memoryMap.clear()
        loadedFromPrefs = false
    }
}

/**
 * #10 Brand JSON Shard Export & JSON/CSV Catalog Import Manager.
 * Enables adding new chips instantly without APK updates (zero broad storage permissions).
 */
object IcCatalogManager {

    private const val MAX_IMPORT_ROWS = 500

    fun parseAndValidateImport(rawText: String): IcCatalogImportResult {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) {
            return IcCatalogImportResult(emptyList(), 0, "Empty", "Paste JSON or CSV rows first.")
        }

        return when {
            trimmed.startsWith("[") || trimmed.startsWith("{") -> parseJsonImport(trimmed)
            else -> parseCsvImport(trimmed)
        }
    }

    private fun parseJsonImport(jsonText: String): IcCatalogImportResult {
        return try {
            val array = if (jsonText.startsWith("[")) {
                JSONArray(jsonText)
            } else {
                val root = JSONObject(jsonText)
                when {
                    root.has("chips") -> root.getJSONArray("chips")
                    root.has("shards") -> {
                        val merged = JSONArray()
                        val shardsObj = root.getJSONObject("shards")
                        val keys = shardsObj.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            val brandArr = shardsObj.optJSONArray(key) ?: continue
                            for (i in 0 until brandArr.length()) {
                                merged.put(brandArr.get(i))
                            }
                        }
                        merged
                    }
                    root.has("partNumber") -> JSONArray().put(root)
                    else -> return IcCatalogImportResult(
                        emptyList(),
                        0,
                        "JSON",
                        "JSON must be an array of chips or contain a 'chips' / 'shards' field."
                    )
                }
            }

            val parsed = mutableListOf<DecodedIcChip>()
            var skipped = 0
            for (i in 0 until array.length().coerceAtMost(MAX_IMPORT_ROWS)) {
                val obj = array.optJSONObject(i)
                if (obj == null) {
                    skipped++
                    continue
                }
                val chip = jsonObjectToChip(obj)
                if (chip == null) {
                    skipped++
                } else {
                    parsed.add(chip)
                }
            }
            IcCatalogImportResult(
                importedChips = parsed,
                skippedCount = skipped,
                formatDetected = if (jsonText.contains("\"shards\"")) "Brand-Sharded JSON" else "JSON Array"
            )
        } catch (t: Throwable) {
            IcCatalogImportResult(
                emptyList(),
                0,
                "JSON",
                "Invalid JSON: ${t.message?.take(80) ?: "Parse error"}"
            )
        }
    }

    fun jsonObjectToChip(obj: JSONObject): DecodedIcChip? {
        val part = obj.optString("partNumber", "")
            .trim()
            .uppercase(Locale.ROOT)
            .replace(" ", "")
            .take(48)
        if (part.length < 3) return null

        val mfg = obj.optString("manufacturer", "Semiconductor").trim().ifBlank { "Semiconductor" }.take(100)
        val type = obj.optString("chipType", "Mobile Memory IC").trim().ifBlank { "Mobile Memory IC" }.take(120)
        val rom = obj.optString("romCapacity", "Unverified").trim().ifBlank { "Unverified" }.take(64)
        val ram = obj.optString("ramCapacity", "N/A").trim().ifBlank { "N/A" }.take(64)
        val pkg = obj.optString("bgaPackage", "BGA-254").trim().ifBlank { "BGA-254" }.take(64)
        val valPkr = InputSanitizer.safeFiniteDouble(obj.optDouble("scrapValuePkr", 0.0), fallback = 0.0, min = 0.0)
        val rangePkr = obj.optString(
            "scrapRangePkr",
            if (valPkr > 0) "Rs. ${(valPkr * 0.94).toInt()} - Rs. ${(valPkr * 1.06).toInt()}" else "Verify Datasheet"
        ).trim().take(100)
        val grade = obj.optString("scrapGrade", if (valPkr > 0) "Grade A" else "Verify GB").trim().take(80)
        val phones = obj.optString("typicalPhones", "Imported IC Entry").trim().take(240)
        val desc = obj.optString("description", "$mfg $type ($rom)").trim().take(600)
        val cat = obj.optString("deviceCategory", "Mobile Phone").trim().take(64)
        val era = obj.optString("generationEra", "Mainstream (128GB-256GB)").trim().take(64)

        return DecodedIcChip(
            partNumber = part,
            manufacturer = mfg,
            chipType = type,
            romCapacity = rom,
            ramCapacity = ram,
            bgaPackage = pkg,
            scrapValuePkr = valPkr,
            scrapRangePkr = rangePkr,
            scrapGrade = grade,
            typicalPhones = phones,
            description = desc,
            deviceCategory = cat,
            generationEra = era,
            isCloudResult = false
        )
    }

    private fun parseCsvImport(csvText: String): IcCatalogImportResult {
        val lines = csvText.split(Regex("[\\r\\n]+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val parsed = mutableListOf<DecodedIcChip>()
        var skipped = 0
        for ((idx, line) in lines.take(MAX_IMPORT_ROWS + 1).withIndex()) {
            // Skip optional header row
            if (idx == 0 && line.lowercase(Locale.ROOT).startsWith("partnumber")) continue
            val cols = line.split(",").map { it.trim().trim('"') }
            val part = cols.getOrNull(0)?.uppercase(Locale.ROOT)?.replace(" ", "")?.take(48).orEmpty()
            if (part.length < 3) {
                skipped++
                continue
            }
            val mfg = cols.getOrNull(1)?.ifBlank { "Semiconductor" } ?: "Semiconductor"
            val chipType = cols.getOrNull(2)?.ifBlank { "eMCP / uMCP" } ?: "eMCP / uMCP"
            val rom = cols.getOrNull(3)?.ifBlank { "Unverified" } ?: "Unverified"
            val ram = cols.getOrNull(4)?.ifBlank { "N/A" } ?: "N/A"
            val pkg = cols.getOrNull(5)?.ifBlank { "BGA-254" } ?: "BGA-254"
            val price = cols.getOrNull(6)?.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val phones = cols.getOrNull(7)?.ifBlank { "CSV Imported IC" } ?: "CSV Imported IC"

            parsed.add(
                DecodedIcChip(
                    partNumber = part,
                    manufacturer = mfg.take(100),
                    chipType = chipType.take(120),
                    romCapacity = rom.take(64),
                    ramCapacity = ram.take(64),
                    bgaPackage = pkg.take(64),
                    scrapValuePkr = price,
                    scrapRangePkr = if (price > 0) "Rs. ${(price * 0.94).toInt()} - Rs. ${(price * 1.06).toInt()}" else "Verify Datasheet",
                    scrapGrade = if (price > 0) "Grade A" else "Verify GB",
                    typicalPhones = phones.take(240),
                    description = "Imported via Admin CSV ($mfg $rom $chipType)."
                )
            )
        }

        return if (parsed.isEmpty() && skipped > 0) {
            IcCatalogImportResult(
                emptyList(),
                skipped,
                "CSV",
                "Expected CSV format: partNumber,manufacturer,chipType,romCapacity,ramCapacity,bgaPackage,scrapValuePkr,typicalPhones"
            )
        } else {
            IcCatalogImportResult(parsed, skipped, "CSV")
        }
    }

    /**
     * Exports catalog grouped into brand shards as compact JSON for sharing/backups.
     */
    fun exportBrandShardedJson(chips: List<DecodedIcChip>): String {
        val grouped = chips.distinctBy { it.partNumber.uppercase(Locale.ROOT) }
            .groupBy { normalizeBrandShardKey(it.manufacturer) }
            .toSortedMap()

        val shardsObj = JSONObject()
        for ((brandKey, list) in grouped) {
            val arr = JSONArray()
            list.sortedBy { it.partNumber }.forEach { chip ->
                arr.put(
                    JSONObject().apply {
                        put("partNumber", chip.partNumber)
                        put("manufacturer", chip.manufacturer)
                        put("chipType", chip.chipType)
                        put("romCapacity", chip.romCapacity)
                        put("ramCapacity", chip.ramCapacity)
                        put("bgaPackage", chip.bgaPackage)
                        put("scrapValuePkr", chip.scrapValuePkr)
                        put("scrapRangePkr", chip.scrapRangePkr)
                        put("scrapGrade", chip.scrapGrade)
                        put("typicalPhones", chip.typicalPhones)
                        put("deviceCategory", chip.deviceCategory)
                        put("generationEra", chip.generationEra)
                    }
                )
            }
            shardsObj.put(brandKey, arr)
        }

        return JSONObject().apply {
            put("schema", "malik_ic_brand_shards_v1")
            put("totalChips", chips.distinctBy { it.partNumber.uppercase(Locale.ROOT) }.size)
            put("brandCount", grouped.size)
            put("shards", shardsObj)
        }.toString(2)
    }

    fun getBrandShardSummary(chips: List<DecodedIcChip>): List<Pair<String, Int>> {
        return chips.distinctBy { it.partNumber.uppercase(Locale.ROOT) }
            .groupBy { it.manufacturer.trim().ifBlank { "Other" } }
            .map { it.key to it.value.size }
            .sortedByDescending { it.second }
    }

    private fun normalizeBrandShardKey(manufacturer: String): String {
        return manufacturer.trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "other" }
    }
}
