package com.example

import com.example.data.model.Customer
import com.example.data.model.MandiCity
import com.example.data.model.PosInvoice
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapLotItem
import com.example.data.model.ScrapRateItem
import com.example.data.repository.BundleLineItem
import com.example.data.repository.CashDrawerEntry
import com.example.data.repository.MandiUpgradesStore
import com.example.data.repository.SavedScrapBundle
import com.example.util.TrayIcScannerHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MandiUpgradesTest {

    private fun sampleRate(
        id: String = "rate_emcp_64g",
        name: String = "eMCP 64GB",
        price: Double = 3200.0
    ) = ScrapRateItem(
        id = id,
        name = name,
        urduName = "ای ایم سی پی",
        category = ScrapCategory.RAM,
        pricePkr = price,
        unit = "Piece",
        changePkr = 100.0,
        lowRangePkr = price - 200.0,
        highRangePkr = price + 200.0,
        purityOrGrade = "A+",
        description = "Test chip"
    )

    @Test
    fun safeBuyLimit_appliesRiskCutAndProfitMargin() {
        val calc = MandiUpgradesStore.calculateSafeBuyLimit(
            resaleValuePkr = 10_000.0,
            targetProfitPercent = 20.0,
            fixedProfitPkr = 0.0,
            riskCutPercent = 10.0
        )
        // After 10% risk cut = 9,000; 20% profit on 9,000 = 1,800; max buy = 7,200
        assertEquals(1_000.0, calc.effectiveRiskCutPkr, 0.01)
        assertEquals(1_800.0, calc.projectedProfitPkr, 0.01)
        assertEquals(7_200.0, calc.maxSafeBuyPricePkr, 0.01)
    }

    @Test
    fun safeBuyLimit_usesHigherOfFixedOrPercentProfit() {
        val calc = MandiUpgradesStore.calculateSafeBuyLimit(
            resaleValuePkr = 10_000.0,
            targetProfitPercent = 10.0,
            fixedProfitPkr = 2_500.0,
            riskCutPercent = 0.0
        )
        assertEquals(2_500.0, calc.projectedProfitPkr, 0.01)
        assertEquals(7_500.0, calc.maxSafeBuyPricePkr, 0.01)
    }

    @Test
    fun rateLockToken_hasValidPrefixAndTwoHourExpiry() {
        val now = 1_700_000_000_000L
        val token = MandiUpgradesStore.createRateLockToken(
            item = sampleRate(),
            cityName = "Pakpattan",
            lockedPricePkr = 3200.0,
            nowMillis = now
        )
        assertTrue(token.code.startsWith("MLK-"))
        assertEquals(8, token.code.length)
        assertEquals(now + MandiUpgradesStore.RATE_LOCK_DURATION_MS, token.expiresAt)
        assertFalse(token.isExpired(now + 1000L))
        assertTrue(token.isExpired(now + MandiUpgradesStore.RATE_LOCK_DURATION_MS))
        assertEquals(7200L, token.remainingSeconds(now))
    }

    @Test
    fun overdueUdhaar_filtersByDaysAndBuildsPoliteMessage() {
        val now = 1_700_000_000_000L
        val dayMs = 24L * 60L * 60L * 1000L
        val cust1 = Customer(id = "C1", name = "Ali Raza", phone = "03001111111", city = "Lahore", balanceDuePkr = 15_000.0)
        val cust2 = Customer(id = "C2", name = "Bilal", phone = "03002222222", city = "Multan", balanceDuePkr = 8_000.0)
        val invOld = PosInvoice(
            invoiceId = "MLK-001",
            customerName = "Ali Raza",
            customerPhone = "03001111111",
            customerCity = "Lahore",
            transactionType = "Purchase",
            items = emptyList(),
            grossTotalPkr = 15_000.0,
            totalDeductionPkr = 0.0,
            netPayablePkr = 15_000.0,
            amountPaidPkr = 0.0,
            balanceDuePkr = 15_000.0,
            paymentStatus = "Udhaar",
            timestamp = now - (10L * dayMs)
        )
        val invRecent = invOld.copy(
            invoiceId = "MLK-002",
            customerName = "Bilal",
            customerPhone = "03002222222",
            balanceDuePkr = 8_000.0,
            timestamp = now - (2L * dayMs)
        )

        val overdue7 = MandiUpgradesStore.computeOverdueUdhaar(
            customers = listOf(cust1, cust2),
            invoices = listOf(invOld, invRecent),
            minDays = 7,
            nowMillis = now
        )
        assertEquals(1, overdue7.size)
        assertEquals("C1", overdue7.first().customer.id)
        assertEquals(10, overdue7.first().daysOverdue)

        val msg = MandiUpgradesStore.buildUdhaarReminderMessage(
            entry = overdue7.first(),
            shopName = "Malik IC",
            ownerPhone = "03001234567",
            isUrdu = false
        )
        assertTrue(msg.contains("Ali Raza"))
        assertTrue(msg.contains("15,000"))
    }

    @Test
    fun bundleLiveTotal_computesFromCurrentCityRates() {
        val rates = listOf(
            sampleRate("r1", "IC 64G", 3000.0),
            sampleRate("r2", "IC 128G", 5500.0)
        )
        val bundle = SavedScrapBundle(
            id = "b1",
            name = "Weekly Mix",
            items = listOf(
                BundleLineItem("r1", "IC 64G", "Piece", 2.0),
                BundleLineItem("r2", "IC 128G", "Piece", 3.0)
            )
        )
        val total = MandiUpgradesStore.calculateBundleLiveTotal(bundle, rates)
        assertEquals(22_500.0, total, 0.01)
    }

    @Test
    fun backupJson_roundTripsAndRejectsInvalidSchema() {
        val rate = sampleRate("custom_1", "Gold RAM", 12000.0)
        val customer = Customer(id = "C1", name = "Usman", phone = "03009998888", city = "Karachi", balanceDuePkr = 2500.0)
        val invoice = PosInvoice(
            invoiceId = "MLK-999",
            customerName = "Usman",
            customerPhone = "03009998888",
            customerCity = "Karachi",
            transactionType = "Purchase",
            items = listOf(ScrapLotItem(id = "l1", name = "Gold RAM", unit = "KG", unitPricePkr = 12000.0, quantity = 1.0, deductionPercent = 0.0)),
            grossTotalPkr = 12000.0,
            totalDeductionPkr = 0.0,
            netPayablePkr = 12000.0,
            amountPaidPkr = 9500.0,
            balanceDuePkr = 2500.0,
            paymentStatus = "Partial",
            timestamp = 1_700_000_000_000L
        )
        val bundle = SavedScrapBundle(
            id = "b1",
            name = "Gold Lot",
            items = listOf(BundleLineItem("custom_1", "Gold RAM", "KG", 2.0))
        )

        val json = MandiUpgradesStore.exportFullBackupJson(
            rates = listOf(rate),
            cityMultipliers = mapOf(MandiCity.LAHORE to 1.05),
            customers = listOf(customer),
            invoices = listOf(invoice),
            bundles = listOf(bundle)
        )

        val parsed = MandiUpgradesStore.parseAndValidateBackupJson(json).getOrThrow()
        assertEquals(1, parsed.rates.size)
        assertEquals("Gold RAM", parsed.rates.first().name)
        assertEquals(1.05, parsed.cityMultipliers[MandiCity.LAHORE] ?: 0.0, 0.001)
        assertEquals(1, parsed.customers.size)
        assertEquals(1, parsed.invoices.size)
        assertEquals(1, parsed.bundles.size)

        val badResult = MandiUpgradesStore.parseAndValidateBackupJson("""{"schemaVersion":99}""")
        assertTrue(badResult.isFailure)
    }

    @Test
    fun dailyCashSummary_calculatesExpectedClosingCash() {
        val now = System.currentTimeMillis()
        val invoices = listOf(
            PosInvoice(
                invoiceId = "MLK-1",
                customerName = "Walk-in",
                customerPhone = "",
                customerCity = "Pakpattan",
                transactionType = "Purchase",
                items = emptyList(),
                grossTotalPkr = 20_000.0,
                totalDeductionPkr = 0.0,
                netPayablePkr = 20_000.0,
                amountPaidPkr = 12_000.0,
                balanceDuePkr = 8_000.0,
                paymentStatus = "Cash + Udhaar",
                timestamp = now
            ),
            PosInvoice(
                invoiceId = "MLK-2",
                customerName = "Bank Party",
                customerPhone = "",
                customerCity = "Lahore",
                transactionType = "Purchase",
                items = emptyList(),
                grossTotalPkr = 5_000.0,
                totalDeductionPkr = 0.0,
                netPayablePkr = 5_000.0,
                amountPaidPkr = 5_000.0,
                balanceDuePkr = 0.0,
                paymentStatus = "JazzCash Online",
                timestamp = now
            )
        )
        val entries = listOf(
            CashDrawerEntry("e1", "OPENING_CASH", 50_000.0, "Start", now),
            CashDrawerEntry("e2", "WASOOLI", 10_000.0, "Ali", now),
            CashDrawerEntry("e3", "EXPENSE", 2_000.0, "Chai/Fuel", now)
        )
        val summary = MandiUpgradesStore.computeDailyCashSummary(invoices, entries, now)
        // Expected closing = 50,000 + 10,000 - 12,000 (cash paid) - 2,000 (expense) = 46,000
        assertEquals(50_000.0, summary.openingCashPkr, 0.01)
        assertEquals(12_000.0, summary.cashPurchasesPaidPkr, 0.01)
        assertEquals(5_000.0, summary.onlineTransfersPaidPkr, 0.01)
        assertEquals(8_000.0, summary.udhaarGivenPkr, 0.01)
        assertEquals(10_000.0, summary.wasooliCollectedPkr, 0.01)
        assertEquals(2_000.0, summary.expensesPkr, 0.01)
        assertEquals(46_000.0, summary.expectedClosingCashPkr, 0.01)
        assertEquals(2, summary.billCount)
    }

    @Test
    fun trayOcrParser_ignoresNoiseAndGroupsMatchingChips() {
        val sampleOcr = """
            SAMSUNG CHINA 2024
            KMQE60013M
            KMQE60013M
            HYNIX KOREA
        """.trimIndent()
        val result = TrayIcScannerHelper.extractBatchTextFromOcr(sampleOcr)
        assertEquals(2, result.totalMatchedChips)
        assertTrue(result.detectedTextLines.contains("x2"))
        assertTrue(result.gbBreakdown.isNotEmpty())
    }
}
