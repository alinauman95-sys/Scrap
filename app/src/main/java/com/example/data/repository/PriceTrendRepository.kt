package com.example.data.repository

import com.example.data.model.ChartTimeframe
import com.example.data.model.PriceTrendPoint
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapTrendSeries
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object PriceTrendRepository {

    // Benchmark items metadata
    data class BenchmarkItemMeta(
        val id: String,
        val rateId: String,
        val category: ScrapCategory,
        val name: String,
        val urduName: String,
        val unit: String,
        val startPrice: Double,
        val currentPrice: Double,
        val volatilityPct: Double,
        val trendDeltas: List<Double> // 30 daily relative step weights
    )

    private val benchmarkMetas = listOf(
        // 1. MOBILES
        BenchmarkItemMeta(
            id = "trend_emcp_128g",
            rateId = "rate_emcp_128g",
            category = ScrapCategory.MOBILES,
            name = "128GB EMCP (Mobile Boards)",
            urduName = "128 جی بی ای ایم سی پی مدر بورڈ",
            unit = "Piece",
            startPrice = 5200.0,
            currentPrice = 5700.0,
            volatilityPct = 2.5,
            trendDeltas = listOf(
                0.0, 20.0, -10.0, 30.0, 15.0, 40.0, -20.0, 25.0, 35.0, 50.0,
                -10.0, 20.0, 30.0, -15.0, 40.0, 20.0, -10.0, 35.0, 25.0, 45.0,
                -25.0, 20.0, 35.0, 20.0, -10.0, 45.0, 25.0, -15.0, 30.0, 25.0
            )
        ),
        BenchmarkItemMeta(
            id = "trend_3ic_128g",
            rateId = "rate_3ic_128g",
            category = ScrapCategory.MOBILES,
            name = "128GB 3ic LPDDR",
            urduName = "128 جی بی 3 آئی سی ایل پی ڈی ڈی آر",
            unit = "Piece",
            startPrice = 3100.0,
            currentPrice = 3500.0,
            volatilityPct = 2.2,
            trendDeltas = listOf(
                0.0, 15.0, 10.0, -5.0, 20.0, 15.0, -10.0, 10.0, 25.0, 30.0,
                -10.0, 15.0, 10.0, -15.0, 25.0, 15.0, -5.0, 20.0, 15.0, -10.0,
                20.0, 10.0, 25.0, -15.0, 30.0, 10.0, 15.0, -5.0, 25.0, 20.0
            )
        ),
        BenchmarkItemMeta(
            id = "trend_nokia_kg",
            rateId = "rate_nokia_kg",
            category = ScrapCategory.MOBILES,
            name = "Nokia in KG",
            urduName = "نوکیا بورڈ لاٹ (فی کلو)",
            unit = "KG",
            startPrice = 26200.0,
            currentPrice = 25500.0,
            volatilityPct = 2.0,
            trendDeltas = listOf(
                0.0, -30.0, 20.0, -40.0, 10.0, -50.0, 30.0, -40.0, -20.0, 30.0,
                -45.0, -25.0, 15.0, -35.0, -20.0, 10.0, -40.0, -25.0, 20.0, -50.0,
                -30.0, 15.0, -45.0, -20.0, 10.0, -35.0, -25.0, 15.0, -40.0, -30.0
            )
        ),

        // 2. LAPTOPS & SSDs
        BenchmarkItemMeta(
            id = "trend_laptop_green",
            rateId = "rate_comp_laptop_green",
            category = ScrapCategory.LAPTOPS,
            name = "Laptop Green IC",
            urduName = "لیپ ٹاپ گرین آئی سی والا بورڈ",
            unit = "KG",
            startPrice = 9600.0,
            currentPrice = 9000.0,
            volatilityPct = 3.0,
            trendDeltas = listOf(
                0.0, -40.0, 20.0, -50.0, -20.0, 30.0, -60.0, -40.0, 20.0, -50.0,
                -30.0, 40.0, -70.0, -20.0, 10.0, -50.0, -30.0, 20.0, -40.0, -60.0,
                30.0, -50.0, -20.0, 10.0, -40.0, -30.0, 20.0, -50.0, -40.0, -20.0
            )
        ),
        BenchmarkItemMeta(
            id = "trend_ssd_1tb",
            rateId = "rate_ssd_1tb",
            category = ScrapCategory.LAPTOPS,
            name = "SSD 1TB",
            urduName = "ایس ایس ڈی 1 ٹی بی",
            unit = "Piece",
            startPrice = 6900.0,
            currentPrice = 5000.0,
            volatilityPct = 3.5,
            trendDeltas = listOf(
                0.0, -50.0, -30.0, 10.0, -60.0, -80.0, 20.0, -70.0, -50.0, 15.0,
                -90.0, -40.0, 20.0, -80.0, -60.0, 10.0, -70.0, -50.0, 25.0, -80.0,
                -60.0, 15.0, -90.0, -50.0, -40.0, 20.0, -80.0, -60.0, -50.0, -40.0
            )
        ),

        // 3. CPU & SCRAP ICs
        BenchmarkItemMeta(
            id = "trend_kakda_ic",
            rateId = "rate_ic_kakda",
            category = ScrapCategory.CPU,
            name = "Kakda IC",
            urduName = "کاکڑا آئی سی سکریپ (فی کلو)",
            unit = "KG",
            startPrice = 6650.0,
            currentPrice = 7000.0,
            volatilityPct = 2.2,
            trendDeltas = listOf(
                0.0, 20.0, 15.0, -10.0, 25.0, 30.0, -15.0, 20.0, 25.0, 15.0,
                -10.0, 25.0, 30.0, -15.0, 25.0, 20.0, -10.0, 25.0, 15.0, 20.0,
                -15.0, 30.0, 20.0, -10.0, 25.0, 20.0, 15.0, -10.0, 25.0, 20.0
            )
        ),
        BenchmarkItemMeta(
            id = "trend_pc_iseries",
            rateId = "rate_pc_iseries",
            category = ScrapCategory.CPU,
            name = "Complete Cpu Iseries",
            urduName = "مکمل آئی سیریز سی پی یو سسٹم",
            unit = "Piece",
            startPrice = 3350.0,
            currentPrice = 3500.0,
            volatilityPct = 1.8,
            trendDeltas = listOf(
                0.0, 10.0, 5.0, -5.0, 15.0, 10.0, -10.0, 15.0, 5.0, -5.0,
                10.0, 10.0, -5.0, 15.0, 5.0, -5.0, 15.0, 10.0, -10.0, 15.0,
                5.0, -5.0, 10.0, 10.0, -5.0, 15.0, 10.0, -5.0, 10.0, 5.0
            )
        ),

        // 4. RAM & DDR4
        BenchmarkItemMeta(
            id = "trend_pc4_16g",
            rateId = "rate_pc4_16g",
            category = ScrapCategory.RAM,
            name = "PC4 16GB",
            urduName = "ڈی ڈی آر 4 ریم 16 جی بی",
            unit = "Piece",
            startPrice = 4400.0,
            currentPrice = 3500.0,
            volatilityPct = 2.8,
            trendDeltas = listOf(
                0.0, -30.0, -20.0, 10.0, -40.0, -35.0, 15.0, -45.0, -25.0, 10.0,
                -40.0, -30.0, 15.0, -50.0, -20.0, 10.0, -45.0, -35.0, 20.0, -40.0,
                -25.0, 10.0, -40.0, -30.0, 15.0, -45.0, -35.0, 10.0, -30.0, -25.0
            )
        ),
        BenchmarkItemMeta(
            id = "trend_golden_ram",
            rateId = "rate_comp_golden_ram",
            category = ScrapCategory.RAM,
            name = "Golden Ram",
            urduName = "گولڈن ریم (فی دانہ)",
            unit = "Piece",
            startPrice = 450.0,
            currentPrice = 400.0,
            volatilityPct = 2.0,
            trendDeltas = listOf(
                0.0, -3.0, -2.0, 1.0, -4.0, -3.0, 2.0, -5.0, -2.0, 1.0,
                -4.0, -3.0, 2.0, -6.0, -2.0, 1.0, -5.0, -3.0, 3.0, -5.0,
                -2.0, 1.0, -4.0, -3.0, 2.0, -5.0, -3.0, 1.0, -3.0, -2.0
            )
        ),

        // 5. LCD & PANELS
        BenchmarkItemMeta(
            id = "trend_mob_lcd",
            rateId = "rate_mob_lcd",
            category = ScrapCategory.LCD_PANELS,
            name = "Mobile LCD",
            urduName = "موبائل ایل سی ڈی سکریپ (فی کلو)",
            unit = "KG",
            startPrice = 810.0,
            currentPrice = 750.0,
            volatilityPct = 2.0,
            trendDeltas = listOf(
                0.0, -5.0, -3.0, 2.0, -6.0, -4.0, 3.0, -7.0, -3.0, 2.0,
                -6.0, -4.0, 3.0, -8.0, -3.0, 2.0, -7.0, -4.0, 4.0, -7.0,
                -3.0, 2.0, -6.0, -4.0, 3.0, -7.0, -4.0, 2.0, -5.0, -3.0
            )
        ),
        BenchmarkItemMeta(
            id = "trend_lcdcard",
            rateId = "rate_comp_lcdcard",
            category = ScrapCategory.LCD_PANELS,
            name = "LcdCard",
            urduName = "ایل سی ڈی کارڈ (فی کلو)",
            unit = "KG",
            startPrice = 1920.0,
            currentPrice = 1850.0,
            volatilityPct = 1.9,
            trendDeltas = listOf(
                0.0, -6.0, -4.0, 2.0, -8.0, -5.0, 4.0, -9.0, -4.0, 2.0,
                -7.0, -5.0, 4.0, -9.0, -4.0, 2.0, -8.0, -5.0, 4.0, -8.0,
                -4.0, 2.0, -7.0, -5.0, 3.0, -8.0, -5.0, 2.0, -6.0, -4.0
            )
        ),

        // 6. POWER, METALS & GOLD
        BenchmarkItemMeta(
            id = "trend_gold_tola",
            rateId = "rate_other_gold",
            category = ScrapCategory.POWER_METALS,
            name = "Gold per Tola",
            urduName = "سونا فی تولہ ریٹ",
            unit = "Piece",
            startPrice = 425000.0,
            currentPrice = 400000.0,
            volatilityPct = 2.6,
            trendDeltas = listOf(
                0.0, -800.0, -600.0, 300.0, -1000.0, -900.0, 400.0, -1200.0, -500.0, 300.0,
                -1000.0, -800.0, 400.0, -1300.0, -500.0, 300.0, -1100.0, -800.0, 500.0, -1200.0,
                -500.0, 300.0, -1000.0, -800.0, 400.0, -1200.0, -800.0, 300.0, -700.0, -600.0
            )
        ),
        BenchmarkItemMeta(
            id = "trend_bat_android",
            rateId = "rate_bat_android",
            category = ScrapCategory.POWER_METALS,
            name = "Android Mobile Battery",
            urduName = "اینڈرائڈ موبائل بیٹری (فی کلو)",
            unit = "KG",
            startPrice = 690.0,
            currentPrice = 400.0,
            volatilityPct = 3.2,
            trendDeltas = listOf(
                0.0, -10.0, -8.0, 4.0, -12.0, -10.0, 5.0, -15.0, -8.0, 4.0,
                -12.0, -10.0, 5.0, -16.0, -8.0, 4.0, -14.0, -10.0, 6.0, -14.0,
                -8.0, 4.0, -12.0, -10.0, 5.0, -15.0, -10.0, 4.0, -10.0, -8.0
            )
        )
    )

    private fun resolveLiveMeta(meta: BenchmarkItemMeta): BenchmarkItemMeta {
        val liveItem = ScrapRepository.rates.value.firstOrNull { it.id == meta.rateId } ?: return meta
        val effectiveCurrent = liveItem.pricePkr.coerceAtLeast(10.0)
        // Preserve relative % curve shape so large Admin rate edits never invent wild fake swings
        val ratio = if (meta.currentPrice > 0.0) meta.startPrice / meta.currentPrice else 1.0
        val effectiveStart = (effectiveCurrent * ratio).coerceAtLeast(10.0)
        return meta.copy(
            name = liveItem.name,
            urduName = liveItem.urduName,
            unit = liveItem.unit,
            startPrice = Math.round(effectiveStart * 10.0) / 10.0,
            currentPrice = effectiveCurrent
        )
    }

    // Generate 30 date labels ending at today
    private fun generateDateLabels(days: Int = 30): List<String> {
        val calendar = Calendar.getInstance()
        val format = SimpleDateFormat("MMM dd", Locale.US)
        val list = mutableListOf<String>()

        calendar.add(Calendar.DAY_OF_YEAR, -(days - 1))
        for (i in 0 until days) {
            list.add(format.format(calendar.time))
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return list
    }

    /**
     * Builds a ScrapTrendSeries for a given benchmark item meta
     */
    fun buildSeries(rawMeta: BenchmarkItemMeta): ScrapTrendSeries {
        val meta = resolveLiveMeta(rawMeta)
        val dateLabels = generateDateLabels(30)
        val points = mutableListOf<PriceTrendPoint>()

        var current = meta.startPrice
        var prevRounded = (Math.round(meta.startPrice * 10.0) / 10.0).coerceAtLeast(10.0)
        val totalDeltaSum = meta.trendDeltas.sum()
        val scale = if (totalDeltaSum != 0.0) (meta.currentPrice - meta.startPrice) / totalDeltaSum else 0.0

        for (i in 0 until 30) {
            val step = meta.trendDeltas.getOrElse(i) { 0.0 } * scale
            current += step
            // Anchor final day exactly to live currentPrice so chart & summary card always match
            val roundedPrice = if (i == 29) {
                (Math.round(meta.currentPrice * 10.0) / 10.0).coerceAtLeast(10.0)
            } else {
                (Math.round(current * 10.0) / 10.0).coerceAtLeast(10.0)
            }
            val rawDelta = if (i == 0) 0.0 else roundedPrice - prevRounded
            val roundedChange = (Math.round(rawDelta * 10.0) / 10.0).let { if (it == -0.0) 0.0 else it }
            prevRounded = roundedPrice

            val note = when (i) {
                0 -> "30-day baseline start"
                9 -> "Eid Gah Mandi arrival peak"
                19 -> "Mandi rate adjustment"
                29 -> "Today's latest Mandi rate"
                else -> ""
            }

            points.add(
                PriceTrendPoint(
                    day = i + 1,
                    dateStr = dateLabels.getOrElse(i) { "Day ${i + 1}" },
                    pricePkr = roundedPrice,
                    changeFromPrevPkr = roundedChange,
                    volumeKg = 50.0 + (i % 7) * 20.0,
                    note = note
                )
            )
        }

        val prices = points.map { it.pricePkr }
        val high = prices.maxOrNull() ?: meta.currentPrice
        val low = prices.minOrNull() ?: meta.startPrice
        val avg = Math.round(prices.average() * 10.0) / 10.0
        val startAnchored = points.first().pricePkr
        val endAnchored = points.last().pricePkr
        val netChangePkr = (Math.round((endAnchored - startAnchored) * 10.0) / 10.0).let { if (it == -0.0) 0.0 else it }
        val netChangePct = if (startAnchored > 0.0) {
            (Math.round((netChangePkr / startAnchored * 100.0) * 10.0) / 10.0).let { if (it == -0.0) 0.0 else it }
        } else 0.0

        return ScrapTrendSeries(
            category = meta.category,
            itemId = meta.id,
            itemName = meta.name,
            itemUrduName = meta.urduName,
            unit = meta.unit,
            currentPricePkr = endAnchored,
            baseline30dPricePkr = startAnchored,
            high30d = high,
            low30d = low,
            average30d = avg,
            netChangePercent = netChangePct,
            netChangePkr = netChangePkr,
            points = points
        )
    }

    const val COMPOSITE_INDEX_ID = "trend_composite_all"

    /**
     * Get trend series for a specific category. If category is ALL and itemId is null or
     * COMPOSITE_INDEX_ID, returns the Composite Market Index; otherwise returns the selected item.
     */
    fun getTrendSeriesForCategory(category: ScrapCategory, itemId: String? = null): ScrapTrendSeries {
        if (category == ScrapCategory.ALL) {
            if (itemId == null || itemId == COMPOSITE_INDEX_ID) {
                return getCompositeMarketIndex()
            }
            val match = benchmarkMetas.firstOrNull { it.id == itemId }
            return if (match != null) buildSeries(match) else getCompositeMarketIndex()
        }

        val itemsInCategory = benchmarkMetas.filter { it.category == category }
        val selectedMeta = if (itemId != null) {
            itemsInCategory.firstOrNull { it.id == itemId } ?: itemsInCategory.firstOrNull() ?: benchmarkMetas.first()
        } else {
            itemsInCategory.firstOrNull() ?: benchmarkMetas.first()
        }

        return buildSeries(selectedMeta)
    }

    /**
     * Get available benchmark items for a category
     */
    fun getBenchmarkItems(category: ScrapCategory): List<BenchmarkItemMeta> {
        return if (category == ScrapCategory.ALL) {
            benchmarkMetas
        } else {
            benchmarkMetas.filter { it.category == category }
        }
    }

    /**
     * Dropdown options for TrendsScreen. For ALL category, prepends the Composite Market Index
     * so selecting any item in the dropdown updates the chart accurately.
     */
    fun getBenchmarkDropdownOptions(category: ScrapCategory): List<BenchmarkItemMeta> {
        if (category != ScrapCategory.ALL) return getBenchmarkItems(category)
        val compositeEntry = BenchmarkItemMeta(
            id = COMPOSITE_INDEX_ID,
            rateId = "",
            category = ScrapCategory.ALL,
            name = "Composite Market Index (All)",
            urduName = "مجموعی مارکیٹ انڈیکس کباڑ",
            unit = "Index Pts",
            startPrice = 1000.0,
            currentPrice = 1000.0,
            volatilityPct = 0.0,
            trendDeltas = emptyList()
        )
        return listOf(compositeEntry) + benchmarkMetas
    }

    /**
     * Composite Market Index representing All Hardware Scrap across 30 days
     */
    fun getCompositeMarketIndex(): ScrapTrendSeries {
        val dateLabels = generateDateLabels(30)
        val allSeries = benchmarkMetas.map { buildSeries(it) }

        val points = mutableListOf<PriceTrendPoint>()
        for (i in 0 until 30) {
            // Normalized composite index (base 1000)
            val pctChanges = allSeries.mapNotNull { s ->
                val base = s.baseline30dPricePkr
                val ptPrice = s.points.getOrNull(i)?.pricePkr
                if (base > 0.0 && ptPrice != null) (ptPrice - base) / base else null
            }
            val avgPctChange = if (pctChanges.isNotEmpty()) pctChanges.average() else 0.0

            val indexPrice = Math.round((1000.0 * (1.0 + avgPctChange)) * 10.0) / 10.0
            val prevPrice = if (i == 0) indexPrice else points[i - 1].pricePkr
            val delta = (Math.round((indexPrice - prevPrice) * 10.0) / 10.0).let { if (it == -0.0) 0.0 else it }
            val roundedPct = (Math.round(avgPctChange * 1000.0) / 10.0).let { if (it == -0.0) 0.0 else it }
            val pctSign = if (roundedPct > 0.0) "+" else ""

            points.add(
                PriceTrendPoint(
                    day = i + 1,
                    dateStr = dateLabels[i],
                    pricePkr = indexPrice,
                    changeFromPrevPkr = delta,
                    volumeKg = 500.0,
                    note = when (i) {
                        0 -> "Index baseline (1,000 pts)"
                        29 -> "Overall Market Index ($pctSign$roundedPct%)"
                        else -> ""
                    }
                )
            )
        }

        val prices = points.map { it.pricePkr }
        val high = prices.maxOrNull() ?: 1000.0
        val low = prices.minOrNull() ?: 1000.0
        val avg = Math.round(prices.average() * 10.0) / 10.0
        val netChange = (Math.round((prices.last() - prices.first()) * 10.0) / 10.0).let { if (it == -0.0) 0.0 else it }
        val netPct = if (prices.first() > 0.0) {
            (Math.round((netChange / prices.first() * 100.0) * 10.0) / 10.0).let { if (it == -0.0) 0.0 else it }
        } else 0.0

        return ScrapTrendSeries(
            category = ScrapCategory.ALL,
            itemId = COMPOSITE_INDEX_ID,
            itemName = "Hardware Scrap Composite Index (All Categories)",
            itemUrduName = "مجموعی مارکیٹ انڈیکس کباڑ",
            unit = "Index Pts",
            currentPricePkr = prices.last(),
            baseline30dPricePkr = prices.first(),
            high30d = high,
            low30d = low,
            average30d = avg,
            netChangePercent = netPct,
            netChangePkr = netChange,
            points = points
        )
    }

    /**
     * Slice series points by timeframe
     */
    fun filterSeriesByTimeframe(series: ScrapTrendSeries, timeframe: ChartTimeframe): ScrapTrendSeries {
        val slicedPoints = series.points.takeLast(timeframe.days)
        if (slicedPoints.isEmpty()) return series
        val prices = slicedPoints.map { it.pricePkr }
        val high = prices.maxOrNull() ?: series.currentPricePkr
        val low = prices.minOrNull() ?: series.baseline30dPricePkr
        val avg = Math.round(prices.average() * 10.0) / 10.0
        val netChange = (Math.round((prices.last() - prices.first()) * 10.0) / 10.0).let { if (it == -0.0) 0.0 else it }
        val netPct = if (prices.first() > 0.0) {
            (Math.round((netChange / prices.first() * 100.0) * 10.0) / 10.0).let { if (it == -0.0) 0.0 else it }
        } else 0.0

        return series.copy(
            currentPricePkr = prices.last(),
            baseline30dPricePkr = prices.first(),
            high30d = high,
            low30d = low,
            average30d = avg,
            netChangePkr = netChange,
            netChangePercent = netPct,
            points = slicedPoints
        )
    }

    /**
     * Formats a signed PKR delta cleanly (e.g. "+Rs. 200", "-Rs. 200", "Rs. 0").
     */
    fun formatSignedPkr(value: Double): String {
        val rounded = Math.round(value)
        return when {
            rounded > 0 -> "+Rs. ${"%,d".format(rounded)}"
            rounded < 0 -> "-Rs. ${"%,d".format(-rounded)}"
            else -> "Rs. 0"
        }
    }

    /**
     * Shareable WhatsApp Market Trend Report
     */
    fun formatWhatsAppReport(series: ScrapTrendSeries, timeframe: ChartTimeframe = ChartTimeframe.THIRTY_DAYS): String {
        val pctSign = if (series.netChangePercent > 0.0) "+" else ""
        val trendIcon = when {
            series.netChangePkr > 0.0 -> "📈 "
            series.netChangePkr < 0.0 -> "📉 "
            else -> "⚖️ "
        }
        val shopName = ScrapRepository.dealerName.value.ifBlank { ScrapRepository.DEALER_NAME }
        val shopLocation = ScrapRepository.dealerLocation.value.ifBlank { ScrapRepository.DEALER_LOCATION }
        val o1Name = ScrapRepository.dealerOwner1.value.ifBlank { ScrapRepository.DEALER_OWNER_1 }
        val o1Phone = ScrapRepository.dealerPhone1.value.ifBlank { ScrapRepository.DEALER_PHONE_1 }
        val o2Name = ScrapRepository.dealerOwner2.value.ifBlank { ScrapRepository.DEALER_OWNER_2 }
        val o2Phone = ScrapRepository.dealerPhone2.value.ifBlank { ScrapRepository.DEALER_PHONE_2 }
        val o3Name = ScrapRepository.dealerOwner3.value.ifBlank { ScrapRepository.DEALER_OWNER_3 }
        val o3Phone = ScrapRepository.dealerPhone3.value.ifBlank { ScrapRepository.DEALER_PHONE_3 }
        return """
            📊 *${shopName.uppercase(Locale.US)}* 📊
            📍 _${shopLocation}_
            📞 $o1Name: $o1Phone | $o2Name: $o2Phone | $o3Name: $o3Phone
            ━━━━━━━━━━━━━━━━━━━
            *${timeframe.days}-DAY PRICE TREND REPORT*
            📦 *Category:* ${series.category.displayName} (${series.category.urduName})
            🏷️ *Item:* ${series.itemName}
            💰 *Current Rate:* Rs. ${"%,.0f".format(series.currentPricePkr)} / ${series.unit}
            ${trendIcon}${pctSign}${series.netChangePercent}% (${formatSignedPkr(series.netChangePkr)}) over ${timeframe.label}
            
            🔺 *Period High:* Rs. ${"%,.0f".format(series.high30d)}
            🔻 *Period Low:* Rs. ${"%,.0f".format(series.low30d)}
            ⚖️ *Average Rate:* Rs. ${"%,.0f".format(series.average30d)}
            ━━━━━━━━━━━━━━━━━━━
            _Generated from $shopName App_
        """.trimIndent()
    }
}
