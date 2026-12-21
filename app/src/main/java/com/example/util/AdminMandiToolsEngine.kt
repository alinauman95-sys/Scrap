package com.example.util

import com.example.data.model.Customer
import com.example.data.model.PcbMetalGrade
import com.example.data.model.PosInvoice
import com.example.data.model.ScrapLotItem
import com.example.data.model.ScrapRateItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * 100% Offline Admin Mandi Tools Engine (Zero API, Zero Billing).
 * Powers all 6 Admin Control Center tools:
 * 1. Stealth Customer Buying Margin
 * 2. Mixed Bori / Lot Sample Estimator
 * 3. Laptop Purza-by-Purza Bundle Grader
 * 4. Customer Khata Statement & Udhaar Reminder Builder
 * 5. Scrap Quality & Fraud Inspection Checklist
 * 6. Gold / Copper Hold-vs-Sell Recovery Advisor
 */
object AdminMandiToolsEngine {

    // -----------------------------------------------------------------
    // 1. GAHAK-PROOF STEALTH MARGIN PRICING
    // -----------------------------------------------------------------
    fun sanitizeMarginPercent(percent: Double): Double {
        return InputSanitizer.safeFiniteDouble(percent, fallback = 12.0, min = 0.0, max = 50.0)
    }

    fun applyStealthBuyPrice(realMandiRatePkr: Double, marginPercent: Double): Double {
        val safeRate = InputSanitizer.safeFiniteDouble(realMandiRatePkr, fallback = 0.0, min = 0.0, max = 100_000_000.0)
        if (safeRate <= 0.0) return 0.0
        val safeMargin = sanitizeMarginPercent(marginPercent)
        val rawOffer = safeRate * (1.0 - safeMargin / 100.0)
        // Round to clean Mandi steps (nearest 10 PKR for larger rates, nearest 5 PKR for small rates)
        return when {
            rawOffer >= 500.0 -> (rawOffer / 10.0).roundToInt() * 10.0
            rawOffer >= 50.0 -> (rawOffer / 5.0).roundToInt() * 5.0
            else -> rawOffer.roundToInt().toDouble()
        }.coerceAtLeast(0.0)
    }

    // -----------------------------------------------------------------
    // 2. MIXED BORI / CONTAINER SAMPLE ESTIMATOR
    // -----------------------------------------------------------------
    data class SampleGradeSpec(
        val id: String,
        val title: String,
        val urduTitle: String,
        val rateId: String,
        val fallbackRatePkr: Double
    )

    data class SampleEstimationResult(
        val sampleBoardCount: Int,
        val sampleGrossValuePkr: Double,
        val averagePerUnitPkr: Double,
        val fullLotCount: Int,
        val fullLotGrossPkr: Double,
        val deductionPkr: Double,
        val netMarketValuePkr: Double,
        val maxSafeBidPkr: Double,
        val projectedMarginPkr: Double
    )

    val sampleGrades: List<SampleGradeSpec> = listOf(
        SampleGradeSpec("emcp_128", "128GB eMCP (2 IC)", "128 جی بی ای ایم سی پی", "rate_emcp_128g", 5700.0),
        SampleGradeSpec("emcp_64", "64GB eMCP (2 IC)", "64 جی بی ای ایم سی پی", "rate_emcp_64g", 4700.0),
        SampleGradeSpec("ufs_128", "128GB UFS (3 IC)", "128 جی بی 3 آئی سی", "rate_3ic_128g", 3500.0),
        SampleGradeSpec("emcp_32", "32GB eMCP (2 IC)", "32 جی بی ای ایم سی پی", "rate_emcp_32g", 1350.0),
        SampleGradeSpec("nokia_std", "Original Nokia Board", "اصل نوکیا بورڈ", "rate_nokia_pc", 400.0),
        SampleGradeSpec("china_keypad", "China / Keypad", "چائنا / کی پیڈ", "rate_china_nokia", 80.0)
    )

    fun calculateMixedLotFromSample(
        countsByGradeId: Map<String, Int>,
        fullLotQuantity: Int,
        damageDeductionPercent: Double,
        targetProfitMarginPercent: Double,
        cityRates: List<ScrapRateItem>
    ): SampleEstimationResult {
        val rateMap = cityRates.associateBy { it.id }
        var sampleCount = 0
        var sampleGross = 0.0

        sampleGrades.forEach { spec ->
            val qty = (countsByGradeId[spec.id] ?: 0).coerceIn(0, 10_000)
            if (qty > 0) {
                val unitPrice = InputSanitizer.safeFiniteDouble(
                    rateMap[spec.rateId]?.pricePkr ?: spec.fallbackRatePkr,
                    fallback = spec.fallbackRatePkr,
                    min = 0.0
                )
                sampleCount += qty
                sampleGross += qty * unitPrice
            }
        }

        val avgUnit = if (sampleCount > 0) sampleGross / sampleCount else 0.0
        val safeLotQty = fullLotQuantity.coerceIn(0, 1_000_000)
        val fullGross = avgUnit * safeLotQty

        val safeDedPct = InputSanitizer.safeFiniteDouble(damageDeductionPercent, fallback = 0.0, min = 0.0, max = 60.0)
        val safeMarginPct = sanitizeMarginPercent(targetProfitMarginPercent)

        val dedPkr = fullGross * (safeDedPct / 100.0)
        val netMarket = (fullGross - dedPkr).coerceAtLeast(0.0)
        val safeBid = (netMarket * (1.0 - safeMarginPct / 100.0)).coerceAtLeast(0.0)
        val projectedMargin = (netMarket - safeBid).coerceAtLeast(0.0)

        return SampleEstimationResult(
            sampleBoardCount = sampleCount,
            sampleGrossValuePkr = sampleGross,
            averagePerUnitPkr = avgUnit,
            fullLotCount = safeLotQty,
            fullLotGrossPkr = fullGross,
            deductionPkr = dedPkr,
            netMarketValuePkr = netMarket,
            maxSafeBidPkr = safeBid,
            projectedMarginPkr = projectedMargin
        )
    }

    // -----------------------------------------------------------------
    // 3. LAPTOP PURZA-BY-PURZA BUNDLE GRADER
    // -----------------------------------------------------------------
    data class LaptopBundleInput(
        val greenBoardKg: Double = 0.0,
        val noGreenBoardKg: Double = 0.0,
        val goldenRamPieces: Int = 0,
        val ddr4EightGbPieces: Int = 0,
        val ssd256Pieces: Int = 0,
        val hardDiskBoardKg: Double = 0.0,
        val p4CpuBoardKg: Double = 0.0,
        val purchaseCostPaidPkr: Double = 0.0
    )

    data class LaptopBundleResult(
        val breakdownLines: List<ScrapLotItem>,
        val totalResaleValuePkr: Double,
        val purchaseCostPkr: Double,
        val netProfitPkr: Double
    )

    fun evaluateLaptopBundle(
        input: LaptopBundleInput,
        cityRates: List<ScrapRateItem>
    ): LaptopBundleResult {
        val rateMap = cityRates.associateBy { it.id }
        fun rate(id: String, fallback: Double): Double =
            InputSanitizer.safeFiniteDouble(rateMap[id]?.pricePkr ?: fallback, fallback = fallback, min = 0.0)

        val lines = mutableListOf<ScrapLotItem>()
        fun addIfPositive(idSuffix: String, name: String, unit: String, price: Double, qty: Double) {
            val safeQty = InputSanitizer.safeFiniteDouble(qty, fallback = 0.0, min = 0.0, max = 100_000.0)
            if (safeQty > 0.0 && price > 0.0) {
                lines.add(
                    ScrapLotItem(
                        id = "lap_bundle_$idSuffix",
                        name = name,
                        unit = unit,
                        unitPricePkr = price,
                        quantity = safeQty,
                        deductionPercent = 0.0,
                        notes = "Laptop Bundle Grader"
                    )
                )
            }
        }

        addIfPositive("green", "Laptop Green IC", "KG", rate("rate_comp_laptop_green", 9000.0), input.greenBoardKg)
        addIfPositive("nogreen", "Laptop Without Green IC", "KG", rate("rate_comp_laptop_nogreen", 3000.0), input.noGreenBoardKg)
        addIfPositive("gram", "Golden Ram", "Piece", rate("rate_comp_golden_ram", 400.0), input.goldenRamPieces.toDouble())
        addIfPositive("ddr4", "PC4 8GB", "Piece", rate("rate_pc4_8g", 2000.0), input.ddr4EightGbPieces.toDouble())
        addIfPositive("ssd256", "SSD 256GB", "Piece", rate("rate_ssd_256g", 1800.0), input.ssd256Pieces.toDouble())
        addIfPositive("hdd", "Hardisk", "KG", rate("rate_comp_hardisk", 1150.0), input.hardDiskBoardKg)
        addIfPositive("p4", "P4 Bord", "KG", rate("rate_comp_p4", 2900.0), input.p4CpuBoardKg)

        val totalResale = lines.sumOf { it.netTotal }
        val cost = InputSanitizer.safeFiniteDouble(input.purchaseCostPaidPkr, fallback = 0.0, min = 0.0)
        return LaptopBundleResult(
            breakdownLines = lines,
            totalResaleValuePkr = totalResale,
            purchaseCostPkr = cost,
            netProfitPkr = totalResale - cost
        )
    }

    // -----------------------------------------------------------------
    // 4. CUSTOMER KHATA STATEMENT & UDHAAR REMINDER BUILDER
    // -----------------------------------------------------------------
    data class CustomerKhataSummary(
        val customer: Customer,
        val matchingInvoices: List<PosInvoice>,
        val totalBilledPkr: Double,
        val totalPaidPkr: Double,
        val pendingUdhaarPkr: Double
    )

    fun buildCustomerKhataSummary(
        customer: Customer,
        allInvoices: List<PosInvoice>
    ): CustomerKhataSummary {
        val cleanPhone = customer.phone.filter { it.isDigit() }.takeLast(10)
        val matched = allInvoices.filter { inv ->
            val invPhone = inv.customerPhone.filter { it.isDigit() }.takeLast(10)
            (cleanPhone.length >= 7 && invPhone == cleanPhone) ||
                inv.customerName.trim().equals(customer.name.trim(), ignoreCase = true)
        }.sortedByDescending { it.timestamp }

        val totalBilled = matched.sumOf { it.netPayablePkr }
        val totalPaid = matched.sumOf { it.amountPaidPkr }
        val pending = customer.balanceDuePkr.coerceAtLeast(0.0)

        return CustomerKhataSummary(
            customer = customer,
            matchingInvoices = matched,
            totalBilledPkr = totalBilled,
            totalPaidPkr = totalPaid,
            pendingUdhaarPkr = pending
        )
    }

    fun formatKhataWhatsAppReminder(
        summary: CustomerKhataSummary,
        shopName: String,
        dealerPhone: String
    ): String {
        val dateFmt = SimpleDateFormat("dd MMM yy", Locale.getDefault())
        val c = summary.customer
        val sb = StringBuilder()
        sb.append("Assalam-o-Alaikum *${c.name}* bhai,\n")
        sb.append("📒 *KHATA / LEDGER STATEMENT — $shopName*\n")
        if (c.city.isNotBlank()) sb.append("📍 City: ${c.city}\n")
        sb.append("--------------------------------\n")
        sb.append("• Total Ledger Billed: Rs. ${"%,d".format(summary.totalBilledPkr.roundToInt())}\n")
        sb.append("• Total Cash Paid: Rs. ${"%,d".format(summary.totalPaidPkr.roundToInt())}\n")
        sb.append("🚨 *PENDING BAKAYA / UDHAAR: Rs. ${"%,d".format(summary.pendingUdhaarPkr.roundToInt())} PKR*\n")
        if (summary.matchingInvoices.isNotEmpty()) {
            sb.append("\n🧾 *Recent Bills (${summary.matchingInvoices.size}):*\n")
            summary.matchingInvoices.take(5).forEachIndexed { idx, inv ->
                val d = dateFmt.format(Date(inv.timestamp))
                sb.append("${idx + 1}. ${inv.invoiceId} ($d) — Rs. ${inv.netPayablePkr.toInt()} | Paid Rs. ${inv.amountPaidPkr.toInt()}\n")
            }
        }
        sb.append("\nBrahe meharbani apna bakaya clear/confirm farma dein.\nShukriya — $shopName ($dealerPhone)")
        return sb.toString()
    }

    // -----------------------------------------------------------------
    // 5. SCRAP QUALITY & FRAUD INSPECTION CHECKLIST
    // -----------------------------------------------------------------
    data class ScrapFraudCheckItem(
        val id: String,
        val title: String,
        val urduTitle: String,
        val riskLevel: String,
        val suggestedDeductionPct: Int,
        val inspectionTipEn: String,
        val inspectionTipUr: String
    )

    val fraudChecklist: List<ScrapFraudCheckItem> = listOf(
        ScrapFraudCheckItem(
            id = "chk_missing_ic",
            title = "Cut / Missing Storage & Reballed IC",
            urduTitle = "نکلی ہوئی یا ہیٹ گن سے اتری آئی سی",
            riskLevel = "HIGH LOSS",
            suggestedDeductionPct = 100,
            inspectionTipEn = "Check glue/flux around eMCP or UFS with a torch. A board missing its main storage IC drops to zero IC value (junk PCB only).",
            inspectionTipUr = "ٹارچ سے ای ایم سی پی یا یو ایف ایس کے اردگرد فلکس یا ٹوٹے پرنٹ چیک کریں۔ اگر مین آئی سی اتری ہو تو صرف کچرا بورڈ ریٹ لگائیں۔"
        ),
        ScrapFraudCheckItem(
            id = "chk_ram_vs_storage",
            title = "3-IC Board RAM-Only Trap (K3 / MT62 / NT6)",
            urduTitle = "3 آئی سی بورڈ پر صرف ریم چیک کرنے کی غلطی",
            riskLevel = "HIGH LOSS",
            suggestedDeductionPct = 0,
            inspectionTipEn = "Never price a board from Samsung K3 or Hynix RAM label alone! Always check the separate BGA-153 UFS/eMMC chip next to CPU.",
            inspectionTipUr = "کبھی صرف ریم (K3/MT62) دیکھ کر ریٹ نہ لگائیں — سی پی یو کے ساتھ لگی الگ سٹوریج آئی سی (UFS/eMMC) سے اصل ریٹ نکلتا ہے۔"
        ),
        ScrapFraudCheckItem(
            id = "chk_fake_green_laptop",
            title = "Laptop Single-Die SoC Graded as 'Green IC'",
            urduTitle = "بغیر گرین آئی سی لیپ ٹاپ کو گرین آئی سی سمجھنا",
            riskLevel = "MEDIUM LOSS",
            suggestedDeductionPct = 65,
            inspectionTipEn = "Check Toshiba 'D' (C655D), HP '5' (845/6465b), ThinkPad AMD, and Celeron Chromebooks. No discrete green Intel PCH = Rs. 3,000/KG, NOT Rs. 9,000/KG!",
            inspectionTipUr = "توشیبا 'D'، ایچ پی 845/6465b اور اے ایم ڈی بورڈز بغیر گرین آئی سی (3,000/کلو) ہوتے ہیں، گرین آئی سی (9,000/کلو) نہیں!"
        ),
        ScrapFraudCheckItem(
            id = "chk_water_corrosion",
            title = "Water Damage & Green Copper Corrosion",
            urduTitle = "پانی اور زنگ (کائی) لگا ہوا بورڈ",
            riskLevel = "MEDIUM LOSS",
            suggestedDeductionPct = 15,
            inspectionTipEn = "Greenish-white oxidation under shields rots BGA pads and drops yield. Apply 15%–25% weight/rate deduction before weighing.",
            inspectionTipUr = "اسٹیل شیڈ کے نیچے سبز یا سفید زنگ لگی ہو تو آئی سی بالز خراب ہوتی ہیں — 15% سے 25% کٹوتی لگائیں۔"
        ),
        ScrapFraudCheckItem(
            id = "chk_burnt_pcb",
            title = "Short-Burnt CPU / Blistered PCB Layers",
            urduTitle = "جلا ہوا یا پھولا ہوا بورڈ",
            riskLevel = "HIGH LOSS",
            suggestedDeductionPct = 35,
            inspectionTipEn = "Bubbled or charred PCB layers near power IC indicate blown internal dies; deduct 30%–50% or drop one capacity grade down.",
            inspectionTipUr = "پاور آئی سی کے پاس جلا یا پھولا ہوا بورڈ ہو تو اندرونی ڈائی شارٹ ہوتی ہے، 30% سے 50% کٹوتی لگائیں۔"
        ),
        ScrapFraudCheckItem(
            id = "chk_copy_iphone",
            title = "Fake / China Copy iPhone Board in Original Housing",
            urduTitle = "اصلی باڈی میں چائنا کاپی آئی فون بورڈ",
            riskLevel = "MEDIUM LOSS",
            suggestedDeductionPct = 85,
            inspectionTipEn = "Look for dual-layer sandwiched RF logic + Apple NAND markings. A MediaTek/Spreadtrum copy board pays Keypad China rate only!",
            inspectionTipUr = "ایپل بورڈ میں MTK یا SPD چپ لگی ہو تو وہ کاپی چائنا بورڈ ہے — اصل آئی فون ریٹ ہرگز نہ لگائیں۔"
        ),
        ScrapFraudCheckItem(
            id = "chk_missing_gold_fingers",
            title = "Clipped Gold Fingers on RAM / Laptop Sticks",
            urduTitle = "کٹی ہوئی گولڈ فنگر (ریم یا کارڈ)",
            riskLevel = "LOW-MEDIUM",
            suggestedDeductionPct = 20,
            inspectionTipEn = "RAM sticks with trimmed gold edge pins or missing BGA DRAM packages drop from Golden RAM grade to Plan RAM grade.",
            inspectionTipUr = "اگر ریم کی سنہری پٹی کٹی ہو یا چپس اتری ہوں تو گولڈن ریم کے بجائے پلین ریم ریٹ لگائیں۔"
        )
    )

    // -----------------------------------------------------------------
    // 6. GOLD / COPPER RECOVERY & HOLD-VS-SELL ADVISOR (100% OFFLINE)
    // -----------------------------------------------------------------
    enum class HoldSellVerdict(val badge: String, val urduBadge: String) {
        HOLD("HOLD & REFINE / WAIT", "اسٹاک ہولڈ کریں (منافع زیادہ)"),
        BALANCED("FAIR MARKET — SPLIT", "درمیانی منڈی (آدھا بیچیں)"),
        SELL_NOW("SELL NOW AT MANDI", "آج بیچنا بہتر ہے (کیش کریں)")
    }

    data class HoldSellAnalysis(
        val grade: PcbMetalGrade,
        val weightKg: Double,
        val goldGramsRecovered: Double,
        val copperKgRecovered: Double,
        val metalRecoveryPkr: Double,
        val rawBoardCostPkr: Double,
        val spreadPercent: Double,
        val verdict: HoldSellVerdict,
        val summaryEn: String,
        val summaryUr: String
    )

    fun analyzeHoldVsSell(
        grade: PcbMetalGrade,
        weightKg: Double,
        goldRatePerTolaPkr: Double,
        copperRatePerKgPkr: Double,
        liveBoardBuyRatePerKgPkr: Double
    ): HoldSellAnalysis {
        val safeWeight = InputSanitizer.safeFiniteDouble(weightKg, fallback = 10.0, min = 0.1, max = 100_000.0)
        val safeGoldTola = InputSanitizer.safeFiniteDouble(goldRatePerTolaPkr, fallback = 400_000.0, min = 50_000.0, max = 5_000_000.0)
        val safeCopperKg = InputSanitizer.safeFiniteDouble(copperRatePerKgPkr, fallback = 2400.0, min = 200.0, max = 50_000.0)
        val safeBoardRate = InputSanitizer.safeFiniteDouble(liveBoardBuyRatePerKgPkr, fallback = grade.typicalRatePkrPerKg, min = 100.0)

        val gramsPerTola = 11.664
        val goldGrams = (grade.goldMgPerKg * safeWeight) / 1000.0
        val copperKg = (grade.copperPercent / 100.0) * safeWeight

        val metalPkr = goldGrams * (safeGoldTola / gramsPerTola) + (copperKg * safeCopperKg)
        val boardCost = safeBoardRate * safeWeight
        val spreadPct = if (boardCost > 0.0) ((metalPkr - boardCost) / boardCost) * 100.0 else 0.0

        val verdict = when {
            spreadPct >= 14.0 -> HoldSellVerdict.HOLD
            spreadPct >= 2.0 -> HoldSellVerdict.BALANCED
            else -> HoldSellVerdict.SELL_NOW
        }

        val summaryEn = when (verdict) {
            HoldSellVerdict.HOLD ->
                "Metal recovery beats Mandi cash by +${spreadPct.roundToInt()}%. Holding or refining yields higher return than quick sale."
            HoldSellVerdict.BALANCED ->
                "Spread is modest (+${spreadPct.roundToInt()}%). Safe to sell high-liquidity lots now and keep clean gold-rich boards."
            HoldSellVerdict.SELL_NOW ->
                "Mandi board price is near/above raw metal recovery (${spreadPct.roundToInt()}%). Better to cash out at current Mandi rate."
        }
        val summaryUr = when (verdict) {
            HoldSellVerdict.HOLD ->
                "سونے اور تانبے کی ریکوری منڈی کی قیمت سے +${spreadPct.roundToInt()}% زیادہ ہے۔ مال ہولڈ یا ریفائن کرنا بہتر ہے۔"
            HoldSellVerdict.BALANCED ->
                "فرق صرف +${spreadPct.roundToInt()}% ہے — ضرورت کے مطابق آدھا مال بیچ کر کیش کر لیں۔"
            HoldSellVerdict.SELL_NOW ->
                "موجودہ منڈی ریٹ سونے/تانبے کی لاگت سے بہتر ہے (${spreadPct.roundToInt()}%) — آج بیچنا فائدے مند ہے۔"
        }

        return HoldSellAnalysis(
            grade = grade,
            weightKg = safeWeight,
            goldGramsRecovered = goldGrams,
            copperKgRecovered = copperKg,
            metalRecoveryPkr = metalPkr,
            rawBoardCostPkr = boardCost,
            spreadPercent = spreadPct,
            verdict = verdict,
            summaryEn = summaryEn,
            summaryUr = summaryUr
        )
    }
}
