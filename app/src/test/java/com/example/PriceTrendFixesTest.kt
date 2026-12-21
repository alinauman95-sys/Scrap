package com.example

import com.example.data.model.ChartTimeframe
import com.example.data.model.ScrapCategory
import com.example.data.repository.PriceTrendRepository
import com.example.data.repository.ScrapRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PriceTrendFixesTest {

    @Test
    fun allCategory_supportsCompositeDefaultAndSpecificItemSelection() {
        val options = PriceTrendRepository.getBenchmarkDropdownOptions(ScrapCategory.ALL)
        assertEquals(PriceTrendRepository.COMPOSITE_INDEX_ID, options.first().id)

        val defaultSeries = PriceTrendRepository.getTrendSeriesForCategory(ScrapCategory.ALL, null)
        assertEquals(PriceTrendRepository.COMPOSITE_INDEX_ID, defaultSeries.itemId)

        val goldSeries = PriceTrendRepository.getTrendSeriesForCategory(ScrapCategory.ALL, "trend_gold_tola")
        assertEquals("trend_gold_tola", goldSeries.itemId)
        assertEquals(30, goldSeries.points.size)
    }

    @Test
    fun compositeIndex_neverFormatsPlusMinusSignInNote() {
        val index = PriceTrendRepository.getCompositeMarketIndex()
        index.points.forEach { pt ->
            assertFalse("Unexpected +- sign in note: ${pt.note}", pt.note.contains("+-"))
        }
        assertEquals(index.points.first().pricePkr, index.baseline30dPricePkr, 0.01)
        assertEquals(index.points.last().pricePkr, index.currentPricePkr, 0.01)
    }

    @Test
    fun buildSeries_anchorsFinalPointToCurrentLiveRate_andDeltasMatchConsecutivePrices() {
        val items = PriceTrendRepository.getBenchmarkItems(ScrapCategory.ALL)
        items.forEach { meta ->
            val series = PriceTrendRepository.buildSeries(meta)
            val livePrice = ScrapRepository.rates.value.firstOrNull { it.id == meta.rateId }?.pricePkr ?: meta.currentPrice
            assertEquals(livePrice, series.points.last().pricePkr, 0.1)
            assertEquals(livePrice, series.currentPricePkr, 0.1)
            assertEquals(0.0, series.points.first().changeFromPrevPkr, 0.01)
            for (i in 1 until series.points.size) {
                val expectedDelta = series.points[i].pricePkr - series.points[i - 1].pricePkr
                assertEquals(expectedDelta, series.points[i].changeFromPrevPkr, 0.2)
            }
        }
    }

    @Test
    fun formatSignedPkr_andWhatsAppReport_handleNegativeZeroAndTimeframesCleanly() {
        assertEquals("+Rs. 250", PriceTrendRepository.formatSignedPkr(250.0))
        assertEquals("-Rs. 250", PriceTrendRepository.formatSignedPkr(-250.0))
        assertEquals("Rs. 0", PriceTrendRepository.formatSignedPkr(0.0))
        assertEquals("Rs. 0", PriceTrendRepository.formatSignedPkr(-0.2))

        val full = PriceTrendRepository.getTrendSeriesForCategory(ScrapCategory.LAPTOPS, "trend_ssd_1tb")
        val sevenDay = PriceTrendRepository.filterSeriesByTimeframe(full, ChartTimeframe.SEVEN_DAYS)
        val report7d = PriceTrendRepository.formatWhatsAppReport(sevenDay, ChartTimeframe.SEVEN_DAYS)
        assertTrue(report7d.contains("7-DAY PRICE TREND REPORT"))
        assertFalse(report7d.contains("Rs. -"))
        assertFalse(report7d.contains("+-"))

        val report30d = PriceTrendRepository.formatWhatsAppReport(full, ChartTimeframe.THIRTY_DAYS)
        assertTrue(report30d.contains("30-DAY PRICE TREND REPORT"))
        assertFalse(report30d.contains("Rs. -"))
        assertFalse(report30d.contains("+-"))
    }
}
