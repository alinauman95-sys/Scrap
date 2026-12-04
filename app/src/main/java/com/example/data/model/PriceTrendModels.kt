package com.example.data.model

data class PriceTrendPoint(
    val day: Int,                    // 1..30
    val dateStr: String,             // e.g. "Oct 01", "Oct 15", "Oct 30"
    val pricePkr: Double,            // e.g. 1420.0
    val changeFromPrevPkr: Double,   // e.g. +20.0
    val volumeKg: Double = 100.0,    // daily mandi trading volume indicator
    val note: String = ""            // e.g. "Global gold spike", "Eid Gah mandi arrival"
) {
    val isPositive: Boolean get() = changeFromPrevPkr >= 0
}

data class ScrapTrendSeries(
    val category: ScrapCategory,
    val itemId: String,
    val itemName: String,
    val itemUrduName: String,
    val unit: String,
    val currentPricePkr: Double,
    val baseline30dPricePkr: Double,
    val high30d: Double,
    val low30d: Double,
    val average30d: Double,
    val netChangePercent: Double,
    val netChangePkr: Double,
    val points: List<PriceTrendPoint>
) {
    val isPositive30d: Boolean get() = netChangePkr >= 0
    val spread30d: Double get() = high30d - low30d
}

enum class ChartTimeframe(val days: Int, val label: String) {
    SEVEN_DAYS(7, "7D"),
    FIFTEEN_DAYS(15, "15D"),
    THIRTY_DAYS(30, "30D (Full)")
}

enum class MarketOutlookLevel(
    val labelEn: String,
    val labelUr: String,
    val shortBadge: String,
    val scoreWeight: Int
) {
    STRONG_UP("Strong Bullish (Up Soon)", "تیزی کا امکان — ریٹس بڑھ سکتے ہیں", "TEZI ▲▲", 2),
    SLIGHT_UP("Slight Upward Bias", "ہلکا اوپر کا رجحان", "UP ▲", 1),
    STABLE("Market Stable / Range-Bound", "مارکیٹ مستحکم / برابر ہے", "STABLE ⚖️", 0),
    SLIGHT_DOWN("Slight Downward Pressure", "ہلکا نیچے کا دباؤ", "SOFT ▼", -1),
    STRONG_DOWN("Bearish Pressure (Dip Risk)", "مندی کا دباؤ — ریٹس گر سکتے ہیں", "MANDA ▼▼", -2)
}

data class MacroMarketQuote(
    val usdPkrRate: Double? = null,
    val prevUsdPkrRate: Double? = null,
    val goldOzUsd: Double? = null,
    val prevGoldOzUsd: Double? = null,
    val fallbackGoldTolaPkr: Double = 400_000.0,
    val fetchedAtMillis: Long = 0L,
    val isLiveOnline: Boolean = false,
    val statusNote: String = ""
) {
    val usdDeltaPkr: Double
        get() = if (usdPkrRate != null && prevUsdPkrRate != null && prevUsdPkrRate > 0.0) {
            Math.round((usdPkrRate - prevUsdPkrRate) * 100.0) / 100.0
        } else 0.0

    val goldDeltaPct: Double
        get() = if (goldOzUsd != null && prevGoldOzUsd != null && prevGoldOzUsd > 0.0) {
            Math.round(((goldOzUsd - prevGoldOzUsd) / prevGoldOzUsd * 100.0) * 100.0) / 100.0
        } else 0.0

    val estimatedGoldTolaPkr: Double
        get() = if (goldOzUsd != null && usdPkrRate != null && goldOzUsd > 0.0 && usdPkrRate > 0.0) {
            // 1 Tola = 11.6638 grams; 1 Troy Oz = 31.1035 grams -> 0.375006 oz/tola
            Math.round(goldOzUsd * 0.375006 * usdPkrRate)
                .toDouble()
        } else {
            fallbackGoldTolaPkr
        }
}

data class MarketForecastSignal(
    val outlook: MarketOutlookLevel,
    val momentumScore: Int, // -100..+100 composite leading indicator score
    val upItemsCount: Int,
    val downItemsCount: Int,
    val unchangedItemsCount: Int,
    val mobileBoardsAvgChangePct: Double,
    val goldSignalTextEn: String,
    val goldSignalTextUr: String,
    val usdSignalTextEn: String,
    val usdSignalTextUr: String,
    val boardSignalTextEn: String,
    val boardSignalTextUr: String,
    val actionHintEn: String,
    val actionHintUr: String,
    val macroQuote: MacroMarketQuote
)

data class DailyRateHistorySnapshot(
    val dateKey: String,       // yyyy-MM-dd
    val timestampMillis: Long,
    val mobileBoardsAvgPkr: Double,
    val overallAvgPkr: Double,
    val goldTolaPkr: Double
)
