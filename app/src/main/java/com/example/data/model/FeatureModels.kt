package com.example.data.model

import kotlin.math.roundToInt

enum class DispatchStatus(
    val labelEn: String,
    val labelUr: String,
    val badgeEmoji: String
) {
    PACKED("Packed", "پیک شدہ", "📦"),
    IN_TRANSIT("In Transit", "راستے میں", "🚚"),
    DELIVERED("Delivered", "وصول ہو گیا", "✅"),
    SETTLED("Payment Settled", "حساب مکمل", "💰");

    fun nextStatus(): DispatchStatus = when (this) {
        PACKED -> IN_TRANSIT
        IN_TRANSIT -> DELIVERED
        DELIVERED -> SETTLED
        SETTLED -> SETTLED
    }
}

data class DispatchBiltyRecord(
    val id: String,
    val lotCode: String,
    val biltyNumber: String,
    val transportAdda: String,
    val destinationCity: String,
    val recipientName: String,
    val recipientPhone: String,
    val bagCount: Int = 1,
    val weightKg: Double = 0.0,
    val declaredValuePkr: Double = 0.0,
    val status: DispatchStatus = DispatchStatus.PACKED,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class RateAlertRule(
    val id: String,
    val rateItemId: String,
    val itemName: String,
    val targetPricePkr: Double,
    val triggerWhenAbove: Boolean = true,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val lastTriggeredAt: Long? = null
)

data class TriggeredRateAlert(
    val rule: RateAlertRule,
    val currentPricePkr: Double
)

enum class ProfitEntryType(val labelEn: String, val labelUr: String) {
    RESALE("Resale / Recovery", "فروخت / ریکوری"),
    EXPENSE("Transport / Labor Expense", "کرایہ / مزدوری خرچ")
}

data class ProfitLedgerEntry(
    val id: String,
    val title: String,
    val category: String,
    val entryType: ProfitEntryType,
    val amountPkr: Double,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class ProfitLedgerSummary(
    val posPurchasesPkr: Double,
    val posSalesPkr: Double,
    val manualResalesPkr: Double,
    val manualExpensesPkr: Double,
    val purchaseCount: Int,
    val saleCount: Int,
    val categoryTotals: Map<String, Double>
) {
    val totalInflowPkr: Double get() = posSalesPkr + manualResalesPkr
    val totalOutflowPkr: Double get() = posPurchasesPkr + manualExpensesPkr
    val netProfitPkr: Double get() = totalInflowPkr - totalOutflowPkr
    val marginPercent: Double
        get() = if (totalInflowPkr > 0.0) {
            ((netProfitPkr / totalInflowPkr) * 100.0).coerceIn(-999.0, 999.0)
        } else {
            0.0
        }
}

object ProfitLedgerCalculator {
    fun computeSummary(
        invoices: List<PosInvoice>,
        entries: List<ProfitLedgerEntry>
    ): ProfitLedgerSummary {
        var posPurchases = 0.0
        var posSales = 0.0
        var purchaseCount = 0
        var saleCount = 0
        val categoryTotals = linkedMapOf<String, Double>()

        invoices.forEach { inv ->
            val net = if (inv.netPayablePkr.isFinite() && inv.netPayablePkr >= 0.0) inv.netPayablePkr else 0.0
            val isSale = inv.transactionType.contains("Sale", ignoreCase = true) ||
                inv.transactionType.contains("فروخت")
            if (isSale) {
                posSales += net
                saleCount++
                categoryTotals["POS Sales"] = (categoryTotals["POS Sales"] ?: 0.0) + net
            } else {
                posPurchases += net
                purchaseCount++
                categoryTotals["POS Purchases"] = (categoryTotals["POS Purchases"] ?: 0.0) + net
            }
        }

        var manualResales = 0.0
        var manualExpenses = 0.0
        entries.forEach { entry ->
            val amt = if (entry.amountPkr.isFinite() && entry.amountPkr >= 0.0) entry.amountPkr else 0.0
            when (entry.entryType) {
                ProfitEntryType.RESALE -> {
                    manualResales += amt
                    val key = entry.category.ifBlank { "Resale" }
                    categoryTotals[key] = (categoryTotals[key] ?: 0.0) + amt
                }
                ProfitEntryType.EXPENSE -> {
                    manualExpenses += amt
                    val key = entry.category.ifBlank { "Expenses" }
                    categoryTotals[key] = (categoryTotals[key] ?: 0.0) - amt
                }
            }
        }

        return ProfitLedgerSummary(
            posPurchasesPkr = posPurchases,
            posSalesPkr = posSales,
            manualResalesPkr = manualResales,
            manualExpensesPkr = manualExpenses,
            purchaseCount = purchaseCount,
            saleCount = saleCount,
            categoryTotals = categoryTotals
        )
    }
}

data class BoardLotGradingSummary(
    val boardTypeName: String,
    val baseRatePkr: Double,
    val freshFullCount: Int,
    val strippedMissingIcCount: Int,
    val strippedPayoutPercent: Int = 25,
    val waterBurntCount: Int = 0,
    val waterBurntPayoutPercent: Int = 50
) {
    val totalCount: Int
        get() = (freshFullCount.coerceAtLeast(0) +
            strippedMissingIcCount.coerceAtLeast(0) +
            waterBurntCount.coerceAtLeast(0))

    val freshValuePkr: Double
        get() = freshFullCount.coerceAtLeast(0) * baseRatePkr.coerceAtLeast(0.0)

    val strippedValuePkr: Double
        get() = strippedMissingIcCount.coerceAtLeast(0) *
            baseRatePkr.coerceAtLeast(0.0) *
            (strippedPayoutPercent.coerceIn(0, 100) / 100.0)

    val waterBurntValuePkr: Double
        get() = waterBurntCount.coerceAtLeast(0) *
            baseRatePkr.coerceAtLeast(0.0) *
            (waterBurntPayoutPercent.coerceIn(0, 100) / 100.0)

    val grossFullValuePkr: Double
        get() = totalCount * baseRatePkr.coerceAtLeast(0.0)

    val netPayablePkr: Double
        get() = freshValuePkr + strippedValuePkr + waterBurntValuePkr

    val effectiveAverageRatePkr: Double
        get() = if (totalCount > 0) netPayablePkr / totalCount else 0.0

    val equivalentDeductionPercent: Double
        get() = if (grossFullValuePkr > 0.0) {
            (((grossFullValuePkr - netPayablePkr) / grossFullValuePkr) * 100.0).coerceIn(0.0, 100.0)
        } else {
            0.0
        }

    fun formatWhatsAppProof(): String {
        val shopName = com.example.data.repository.ScrapRepository.dealerName.value
        val shopLocation = com.example.data.repository.ScrapRepository.dealerLocation.value
        return buildString {
            append("🔍 *${shopName.uppercase()} — DEAD BOARD GRADING SLIP*\n")
            append("━━━━━━━━━━━━━━━━━━━━━━\n")
            append("📱 *Lot Type:* $boardTypeName\n")
            append("💵 *Fresh Full Rate:* Rs. ${baseRatePkr.roundToInt()} / Pc\n\n")
            append("✅ Fresh Full Boards: $freshFullCount pcs → Rs. ${freshValuePkr.roundToInt()}\n")
            if (strippedMissingIcCount > 0) {
                append("⚠️ Stripped / Missing IC ($strippedPayoutPercent%): $strippedMissingIcCount pcs → Rs. ${strippedValuePkr.roundToInt()}\n")
            }
            if (waterBurntCount > 0) {
                append("💧 Water / Burnt Cut ($waterBurntPayoutPercent%): $waterBurntCount pcs → Rs. ${waterBurntValuePkr.roundToInt()}\n")
            }
            append("━━━━━━━━━━━━━━━━━━━━━━\n")
            append("📦 *Total Boards:* $totalCount pcs\n")
            append("📊 *Effective Avg Rate:* Rs. ${effectiveAverageRatePkr.roundToInt()} / Pc\n")
            append("💰 *NET LOT PAYOUT: Rs. ${netPayablePkr.roundToInt()} PKR*\n")
            append("━━━━━━━━━━━━━━━━━━━━━━\n")
            append("$shopName • $shopLocation")
        }
    }
}

enum class LoyaltyTier(
    val titleEn: String,
    val titleUr: String,
    val emoji: String,
    val minVolumePkr: Double,
    val bonusPercent: Double
) {
    STANDARD("Standard Dealer", "عام دکاندار", "🏪", 0.0, 0.0),
    SILVER("Silver Partner", "سلور پارٹنر", "🥈", 50_000.0, 1.5),
    GOLD("Gold VIP Dealer", "گولڈ وی آئی پی", "🥇", 200_000.0, 3.0)
}

data class CustomerLoyaltyStatus(
    val tier: LoyaltyTier,
    val currentVolumePkr: Double,
    val nextTier: LoyaltyTier?,
    val remainingToNextTierPkr: Double,
    val progressFraction: Float
)

object CustomerLoyaltyEngine {
    fun evaluate(customer: Customer): CustomerLoyaltyStatus {
        val vol = if (customer.totalPurchasedPkr.isFinite() && customer.totalPurchasedPkr >= 0.0) {
            customer.totalPurchasedPkr
        } else {
            0.0
        }
        return when {
            vol >= LoyaltyTier.GOLD.minVolumePkr -> CustomerLoyaltyStatus(
                tier = LoyaltyTier.GOLD,
                currentVolumePkr = vol,
                nextTier = null,
                remainingToNextTierPkr = 0.0,
                progressFraction = 1.0f
            )
            vol >= LoyaltyTier.SILVER.minVolumePkr -> {
                val span = LoyaltyTier.GOLD.minVolumePkr - LoyaltyTier.SILVER.minVolumePkr
                val prog = ((vol - LoyaltyTier.SILVER.minVolumePkr) / span).toFloat().coerceIn(0f, 1f)
                CustomerLoyaltyStatus(
                    tier = LoyaltyTier.SILVER,
                    currentVolumePkr = vol,
                    nextTier = LoyaltyTier.GOLD,
                    remainingToNextTierPkr = (LoyaltyTier.GOLD.minVolumePkr - vol).coerceAtLeast(0.0),
                    progressFraction = prog
                )
            }
            else -> {
                val prog = (vol / LoyaltyTier.SILVER.minVolumePkr).toFloat().coerceIn(0f, 1f)
                CustomerLoyaltyStatus(
                    tier = LoyaltyTier.STANDARD,
                    currentVolumePkr = vol,
                    nextTier = LoyaltyTier.SILVER,
                    remainingToNextTierPkr = (LoyaltyTier.SILVER.minVolumePkr - vol).coerceAtLeast(0.0),
                    progressFraction = prog
                )
            }
        }
    }
}
