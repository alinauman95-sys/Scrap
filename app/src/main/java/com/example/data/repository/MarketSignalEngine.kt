package com.example.data.repository

import android.content.Context
import com.example.data.model.DailyRateHistorySnapshot
import com.example.data.model.MacroMarketQuote
import com.example.data.model.MarketForecastSignal
import com.example.data.model.MarketOutlookLevel
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapRateItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Computes leading market indicators for scrap board & IC rates using:
 * 1) Free public USD/PKR exchange rate feed (no API key required)
 * 2) Free public International Gold XAU/USD feed (no API key required)
 * 3) Real catalog gainers/losers breadth & Mobile/IC board momentum
 * 4) Real locally recorded daily average snapshots
 */
object MarketSignalEngine {

    private const val USD_PKR_ENDPOINT = "https://open.er-api.com/v6/latest/USD"
    private const val GOLD_XAU_ENDPOINT = "https://api.gold-api.com/price/XAU"
    private const val CONNECT_TIMEOUT_MS = 5000
    private const val READ_TIMEOUT_MS = 5000
    private val PKR_JSON_REGEX = Regex(""""PKR"\s*:\s*(-?[0-9]+(?:\.[0-9]+)?)""")
    private val PRICE_JSON_REGEX = Regex(""""price"\s*:\s*(-?[0-9]+(?:\.[0-9]+)?)""")

    fun parseUsdPkrJson(rawJson: String): Double? {
        val match = PKR_JSON_REGEX.find(rawJson) ?: return null
        val pkr = match.groupValues.getOrNull(1)?.toDoubleOrNull() ?: return null
        return if (pkr.isFinite() && pkr in 50.0..2000.0) {
            Math.round(pkr * 100.0) / 100.0
        } else {
            null
        }
    }

    fun parseGoldOzUsdJson(rawJson: String): Double? {
        val match = PRICE_JSON_REGEX.find(rawJson) ?: return null
        val price = match.groupValues.getOrNull(1)?.toDoubleOrNull() ?: return null
        return if (price.isFinite() && price in 500.0..20_000.0) {
            Math.round(price * 100.0) / 100.0
        } else {
            null
        }
    }

    private fun fetchHttpsText(urlString: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            if (!url.protocol.equals("https", ignoreCase = true)) return null
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "MalikMobileIC/2.7")
            }
            if (conn.responseCode !in 200..299) return null
            BufferedReader(InputStreamReader(conn.inputStream, StandardCharsets.UTF_8)).use { reader ->
                val sb = StringBuilder()
                var line = reader.readLine()
                while (line != null && sb.length < 200_000) {
                    sb.append(line)
                    line = reader.readLine()
                }
                sb.toString()
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun fetchLiveMacroMarketQuote(
        context: Context,
        fallbackGoldTolaPkr: Double
    ): MacroMarketQuote = withContext(Dispatchers.IO) {
        val cached = PreferencesManager.loadMacroMarketQuote(context, fallbackGoldTolaPkr)
        val usdRaw = fetchHttpsText(USD_PKR_ENDPOINT)
        val goldRaw = fetchHttpsText(GOLD_XAU_ENDPOINT)

        val liveUsd = usdRaw?.let { parseUsdPkrJson(it) }
        val liveGold = goldRaw?.let { parseGoldOzUsdJson(it) }

        if (liveUsd == null && liveGold == null) {
            return@withContext cached.copy(
                fallbackGoldTolaPkr = fallbackGoldTolaPkr,
                isLiveOnline = false,
                statusNote = if (cached.fetchedAtMillis > 0L) "Offline (Cached)" else "Offline"
            )
        }

        val now = System.currentTimeMillis()
        val prevUsd = when {
            liveUsd == null -> cached.prevUsdPkrRate
            cached.usdPkrRate != null && abs(liveUsd - cached.usdPkrRate) >= 0.05 -> cached.usdPkrRate
            else -> cached.prevUsdPkrRate ?: liveUsd
        }
        val prevGold = when {
            liveGold == null -> cached.prevGoldOzUsd
            cached.goldOzUsd != null && abs(liveGold - cached.goldOzUsd) >= 0.5 -> cached.goldOzUsd
            else -> cached.prevGoldOzUsd ?: liveGold
        }

        val effectiveUsd = liveUsd ?: cached.usdPkrRate
        val effectiveGold = liveGold ?: cached.goldOzUsd

        PreferencesManager.saveMacroMarketQuote(
            context = context,
            usdPkrRate = effectiveUsd,
            prevUsdPkrRate = prevUsd,
            goldOzUsd = effectiveGold,
            prevGoldOzUsd = prevGold,
            fetchedAtMillis = now
        )

        MacroMarketQuote(
            usdPkrRate = effectiveUsd,
            prevUsdPkrRate = prevUsd,
            goldOzUsd = effectiveGold,
            prevGoldOzUsd = prevGold,
            fallbackGoldTolaPkr = fallbackGoldTolaPkr,
            fetchedAtMillis = now,
            isLiveOnline = true,
            statusNote = "Live Gold & USD"
        )
    }

    fun buildTodaySnapshot(
        rates: List<ScrapRateItem>,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyRateHistorySnapshot? {
        if (rates.isEmpty()) return null
        val mobileBoards = rates.filter {
            it.category == ScrapCategory.MOBILES || it.category == ScrapCategory.CPU
        }
        val mobileAvg = if (mobileBoards.isNotEmpty()) {
            Math.round(mobileBoards.map { it.pricePkr }.average() * 10.0) / 10.0
        } else {
            Math.round(rates.map { it.pricePkr }.average() * 10.0) / 10.0
        }
        val overallAvg = Math.round(rates.map { it.pricePkr }.average() * 10.0) / 10.0
        val goldPkr = rates.firstOrNull { it.id == "rate_other_gold" }?.pricePkr ?: 400_000.0
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))
        return DailyRateHistorySnapshot(
            dateKey = dateKey,
            timestampMillis = nowMillis,
            mobileBoardsAvgPkr = mobileAvg,
            overallAvgPkr = overallAvg,
            goldTolaPkr = goldPkr
        )
    }

    fun recordDailySnapshotIfAvailable(context: Context, rates: List<ScrapRateItem>) {
        val snap = buildTodaySnapshot(rates) ?: return
        PreferencesManager.saveDailyRateHistorySnapshot(context.applicationContext, snap)
    }

    fun computeSignal(
        rates: List<ScrapRateItem>,
        macroQuote: MacroMarketQuote,
        snapshots: List<DailyRateHistorySnapshot> = emptyList()
    ): MarketForecastSignal {
        val goldItem = rates.firstOrNull { it.id == "rate_other_gold" }
        val effectiveMacro = macroQuote.copy(
            fallbackGoldTolaPkr = goldItem?.pricePkr ?: macroQuote.fallbackGoldTolaPkr
        )

        var upCount = 0
        var downCount = 0
        var flatCount = 0
        rates.forEach { item ->
            when {
                item.changePkr > 0.5 -> upCount++
                item.changePkr < -0.5 -> downCount++
                else -> flatCount++
            }
        }

        val boardItems = rates.filter {
            it.category == ScrapCategory.MOBILES ||
                it.category == ScrapCategory.LAPTOPS ||
                it.category == ScrapCategory.CPU ||
                it.category == ScrapCategory.RAM
        }
        val mobileAvgChangePct = if (boardItems.isNotEmpty()) {
            val avgPct = boardItems.mapNotNull { item ->
                val prev = item.pricePkr - item.changePkr
                if (prev > 0.0) (item.changePkr / prev) * 100.0 else null
            }.ifEmpty { listOf(0.0) }.average()
            Math.round(avgPct * 100.0) / 100.0
        } else 0.0

        // Multi-day recorded snapshot momentum (if >= 2 days recorded locally)
        val snapshotMomentumPct = if (snapshots.size >= 2) {
            val prevSnap = snapshots[snapshots.size - 2]
            val latestSnap = snapshots.last()
            if (prevSnap.mobileBoardsAvgPkr > 0.0) {
                ((latestSnap.mobileBoardsAvgPkr - prevSnap.mobileBoardsAvgPkr) / prevSnap.mobileBoardsAvgPkr) * 100.0
            } else 0.0
        } else 0.0

        // 1) Gold driver score (-40..+40)
        val goldCatalogDeltaPct = if (goldItem != null && (goldItem.pricePkr - goldItem.changePkr) > 0.0) {
            (goldItem.changePkr / (goldItem.pricePkr - goldItem.changePkr)) * 100.0
        } else 0.0
        val effectiveGoldPct = if (effectiveMacro.goldOzUsd != null && effectiveMacro.prevGoldOzUsd != null) {
            effectiveMacro.goldDeltaPct
        } else {
            goldCatalogDeltaPct
        }
        val goldScore = when {
            effectiveGoldPct >= 1.2 -> 35
            effectiveGoldPct >= 0.35 -> 20
            effectiveGoldPct <= -1.2 -> -35
            effectiveGoldPct <= -0.35 -> -20
            else -> 0
        }

        // 2) USD/PKR driver score (-25..+25)
        val usdDelta = effectiveMacro.usdDeltaPkr
        val usdScore = when {
            usdDelta >= 1.0 -> 25
            usdDelta >= 0.25 -> 12
            usdDelta <= -1.0 -> -25
            usdDelta <= -0.25 -> -12
            else -> 0
        }

        // 3) Mandi catalog breadth + Mobile/IC momentum score (-35..+35)
        val total = rates.size.coerceAtLeast(1)
        val breadthRatio = (upCount - downCount).toDouble() / total.toDouble()
        val combinedBoardPct = mobileAvgChangePct + (snapshotMomentumPct * 0.5)
        val boardScore = ((breadthRatio * 45.0) + (combinedBoardPct * 4.5))
            .roundToInt()
            .coerceIn(-35, 35)

        val totalScore = (goldScore + usdScore + boardScore).coerceIn(-100, 100)

        val outlook = when {
            totalScore >= 32 -> MarketOutlookLevel.STRONG_UP
            totalScore >= 10 -> MarketOutlookLevel.SLIGHT_UP
            totalScore <= -32 -> MarketOutlookLevel.STRONG_DOWN
            totalScore <= -10 -> MarketOutlookLevel.SLIGHT_DOWN
            else -> MarketOutlookLevel.STABLE
        }

        val goldTextEn: String
        val goldTextUr: String
        if (effectiveMacro.goldOzUsd != null) {
            val deltaLabel = if (effectiveMacro.goldDeltaPct != 0.0) {
                val sign = if (effectiveMacro.goldDeltaPct > 0) "+" else ""
                " ($sign${effectiveMacro.goldDeltaPct}%)"
            } else ""
            goldTextEn = "Gold: $${"%,.0f".format(effectiveMacro.goldOzUsd)}/oz$deltaLabel (~Rs.${"%,.0f".format(effectiveMacro.estimatedGoldTolaPkr)}/Tola)"
            goldTextUr = "سونا: $${"%,.0f".format(effectiveMacro.goldOzUsd)} فی اونس$deltaLabel (تولہ ~Rs.${"%,.0f".format(effectiveMacro.estimatedGoldTolaPkr)})"
        } else {
            goldTextEn = "Local Gold: Rs.${"%,.0f".format(effectiveMacro.estimatedGoldTolaPkr)}/Tola (${if (goldCatalogDeltaPct >= 0) "+" else ""}${"%.1f".format(goldCatalogDeltaPct)}%)"
            goldTextUr = "مقامی سونا: Rs.${"%,.0f".format(effectiveMacro.estimatedGoldTolaPkr)} فی تولہ"
        }

        val usdTextEn: String
        val usdTextUr: String
        if (effectiveMacro.usdPkrRate != null) {
            val dSign = if (usdDelta > 0) "+" else ""
            val dSuffix = if (abs(usdDelta) >= 0.05) " ($dSign${"%.2f".format(usdDelta)})" else ""
            usdTextEn = "USD/PKR: Rs. ${"%.2f".format(effectiveMacro.usdPkrRate)}$dSuffix"
            usdTextUr = "ڈالر ریٹ: Rs. ${"%.2f".format(effectiveMacro.usdPkrRate)}$dSuffix"
        } else {
            usdTextEn = "USD/PKR: Tap Refresh when online for live export FX check"
            usdTextUr = "ڈالر ریٹ: آن لائن ہو کر ریفریش دبائیں"
        }

        val boardTextEn = "$upCount items UP ▲ vs $downCount DOWN ▼ (Boards avg ${if (mobileAvgChangePct >= 0) "+" else ""}${"%.1f".format(mobileAvgChangePct)}%)"
        val boardTextUr = "$upCount آئٹمز اوپر ▲ اور $downCount نیچے ▼ (بورڈز اوسط ${if (mobileAvgChangePct >= 0) "+" else ""}${"%.1f".format(mobileAvgChangePct)}%)"

        val (hintEn, hintUr) = when (outlook) {
            MarketOutlookLevel.STRONG_UP ->
                "Gold/USD or mandi buying is pushing upward — expect higher board offers soon; good time to lock high-grade EMCP/UFS carefully." to
                    "سونا/ڈالر یا منڈی خریداری میں تیزی ہے — بورڈز کے ریٹ بڑھنے کا قوی امکان ہے، اچھا مال روک کر بیچنا فائدہ مند ہو سکتا ہے۔"
            MarketOutlookLevel.SLIGHT_UP ->
                "Mild upward pressure in boards/gold — watch Lahore & Karachi wholesale buyers before selling big lots." to
                    "مارکیٹ میں ہلکی تیزی ہے — بڑا لاٹ بیچنے سے پہلے لاہور/کراچی منڈی کا تازہ ریٹ چیک کریں۔"
            MarketOutlookLevel.STABLE ->
                "Gold, Dollar & mandi rates are steady — normal daily margin buying/selling works best." to
                    "سونا، ڈالر اور منڈی ریٹس مستحکم ہیں — معمول کے مطابق خرید و فروخت مناسب ہے۔"
            MarketOutlookLevel.SLIGHT_DOWN ->
                "Mild softness detected — keep strict margin on bulk dead boards and confirm container buyer bids first." to
                    "مارکیٹ میں ہلکا مندا دباؤ ہے — بلک بورڈز احتیاط اور مارجن رکھ کر خریدیں۔"
            MarketOutlookLevel.STRONG_DOWN ->
                "Bearish pressure across indicators — rates may dip further; book confirmed deals fast rather than holding heavy stock." to
                    "مندی کے آثار نمایاں ہیں — ریٹس مزید نیچے آ سکتے ہیں، بھاری اسٹاک روکنے کے بجائے پکے ریٹ پر سودا جلدی کلوز کریں۔"
        }

        return MarketForecastSignal(
            outlook = outlook,
            momentumScore = totalScore,
            upItemsCount = upCount,
            downItemsCount = downCount,
            unchangedItemsCount = flatCount,
            mobileBoardsAvgChangePct = mobileAvgChangePct,
            goldSignalTextEn = goldTextEn,
            goldSignalTextUr = goldTextUr,
            usdSignalTextEn = usdTextEn,
            usdSignalTextUr = usdTextUr,
            boardSignalTextEn = boardTextEn,
            boardSignalTextUr = boardTextUr,
            actionHintEn = hintEn,
            actionHintUr = hintUr,
            macroQuote = effectiveMacro
        )
    }
}
