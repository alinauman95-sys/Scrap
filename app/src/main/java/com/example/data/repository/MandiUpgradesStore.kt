package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.model.Customer
import com.example.data.model.MandiCity
import com.example.data.model.PosInvoice
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapLotItem
import com.example.data.model.ScrapRateItem
import com.example.util.InputSanitizer
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.round

data class LotProofAttachment(
    val id: String,
    val invoiceId: String,
    val localPath: String,
    val caption: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class RateLockToken(
    val code: String,
    val itemId: String,
    val itemName: String,
    val lockedPricePkr: Double,
    val unit: String,
    val cityName: String,
    val createdAt: Long,
    val expiresAt: Long
) {
    fun isExpired(nowMillis: Long = System.currentTimeMillis()): Boolean = nowMillis >= expiresAt

    fun remainingSeconds(nowMillis: Long = System.currentTimeMillis()): Long =
        ((expiresAt - nowMillis) / 1000L).coerceAtLeast(0L)
}

data class OverdueUdhaarEntry(
    val customer: Customer,
    val daysOverdue: Int,
    val oldestUnpaidTimestamp: Long
)

data class BundleLineItem(
    val rateItemId: String,
    val name: String,
    val unit: String,
    val quantity: Double
)

data class SavedScrapBundle(
    val id: String,
    val name: String,
    val items: List<BundleLineItem>,
    val updatedAt: Long = System.currentTimeMillis()
)

data class AdminAuditEntry(
    val id: String,
    val actorEmail: String,
    val action: String,
    val target: String,
    val summary: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class BatchRateSnapshot(
    val timestamp: Long,
    val label: String,
    val pricesById: Map<String, Double>
)

data class CashDrawerEntry(
    val id: String,
    val type: String, // "OPENING_CASH" or "EXPENSE"
    val amountPkr: Double,
    val note: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class DailyCashSummary(
    val openingCashPkr: Double,
    val cashPurchasesPaidPkr: Double,
    val onlineTransfersPaidPkr: Double,
    val udhaarGivenPkr: Double,
    val wasooliCollectedPkr: Double,
    val expensesPkr: Double,
    val expectedClosingCashPkr: Double,
    val billCount: Int
)

data class SafeBuyCalculation(
    val maxSafeBuyPricePkr: Double,
    val projectedProfitPkr: Double,
    val effectiveRiskCutPkr: Double,
    val marginPercent: Double
)

data class ParsedBackupData(
    val exportedAt: Long,
    val rates: List<ScrapRateItem>,
    val cityMultipliers: Map<MandiCity, Double>,
    val customers: List<Customer>,
    val invoices: List<PosInvoice>,
    val bundles: List<SavedScrapBundle>
)

object MandiUpgradesStore {
    private const val PREFS_NAME = "malik_mandi_upgrades_prefs"
    private const val KEY_LOT_PROOFS = "lot_proof_attachments_json"
    private const val KEY_RATE_LOCKS = "rate_lock_tokens_json"
    private const val KEY_SAVED_BUNDLES = "saved_scrap_bundles_json"
    private const val KEY_AUDIT_LOG = "admin_audit_log_json"
    private const val KEY_LAST_BATCH_SNAPSHOT = "last_batch_rate_snapshot_json"
    private const val KEY_CASH_DRAWER_ENTRIES = "cash_drawer_entries_json"
    private const val MAX_AUDIT_ENTRIES = 100
    private const val MAX_BACKUP_CHARS = 2_500_000
    const val RATE_LOCK_DURATION_MS = 2L * 60L * 60L * 1000L // 2 hours
    const val MAX_LOT_PHOTOS_PER_BILL = 3

    private val secureRandom = SecureRandom()

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ------------------------------------------------------------------
    // Feature 2: Safe Buy Margin Calculator (Pure Math)
    // ------------------------------------------------------------------
    fun calculateSafeBuyLimit(
        resaleValuePkr: Double,
        targetProfitPercent: Double,
        fixedProfitPkr: Double,
        riskCutPercent: Double
    ): SafeBuyCalculation {
        val safeResale = if (resaleValuePkr.isFinite() && resaleValuePkr > 0.0) resaleValuePkr else 0.0
        val safeRiskPct = riskCutPercent.takeIf { it.isFinite() }?.coerceIn(0.0, 60.0) ?: 0.0
        val safeProfitPct = targetProfitPercent.takeIf { it.isFinite() }?.coerceIn(0.0, 80.0) ?: 0.0
        val safeFixedProfit = fixedProfitPkr.takeIf { it.isFinite() && fixedProfitPkr > 0.0 } ?: 0.0

        val riskCutAmount = safeResale * (safeRiskPct / 100.0)
        val afterRisk = (safeResale - riskCutAmount).coerceAtLeast(0.0)
        val pctProfit = afterRisk * (safeProfitPct / 100.0)
        val totalProfit = maxOf(pctProfit, safeFixedProfit)
        val maxBuy = (afterRisk - totalProfit).coerceAtLeast(0.0)
        val effectiveMargin = if (safeResale > 0.0) ((afterRisk - maxBuy) / safeResale) * 100.0 else 0.0
        return SafeBuyCalculation(
            maxSafeBuyPricePkr = round(maxBuy),
            projectedProfitPkr = round((afterRisk - maxBuy).coerceAtLeast(0.0)),
            effectiveRiskCutPkr = round(riskCutAmount),
            marginPercent = (round(effectiveMargin * 10.0) / 10.0)
        )
    }

    // ------------------------------------------------------------------
    // Feature 3: Photo Proof & Lot Condition Archive
    // ------------------------------------------------------------------
    fun loadAllLotProofs(context: Context): List<LotProofAttachment> = runCatching {
        val raw = prefs(context).getString(KEY_LOT_PROOFS, null) ?: return emptyList()
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val inv = obj.optString("invoiceId")
                val path = obj.optString("localPath")
                if (id.isNotBlank() && inv.isNotBlank() && path.isNotBlank()) {
                    add(
                        LotProofAttachment(
                            id = id,
                            invoiceId = inv,
                            localPath = path,
                            caption = obj.optString("caption", ""),
                            timestamp = obj.optLong("timestamp", 0L)
                        )
                    )
                }
            }
        }
    }.getOrDefault(emptyList())

    fun saveLotProofFromUri(
        context: Context,
        invoiceId: String,
        sourceUri: Uri,
        caption: String
    ): LotProofAttachment? {
        val cleanInvoiceId = InputSanitizer.sanitizeDocId(invoiceId, "bill", 48)
        val existing = loadAllLotProofs(context)
        if (existing.count { it.invoiceId == invoiceId } >= MAX_LOT_PHOTOS_PER_BILL) return null

        return runCatching {
            val dir = File(context.applicationContext.filesDir, "lot_proofs").apply { mkdirs() }
            val fileId = "proof_${System.currentTimeMillis()}_${secureRandom.nextInt(9999)}"
            val targetFile = File(dir, "${cleanInvoiceId}_$fileId.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                targetFile.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var total = 0L
                    val maxBytes = 6L * 1024L * 1024L // 6MB safety cap
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > maxBytes) {
                            runCatching { targetFile.delete() }
                            error("Photo exceeds 6MB limit")
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return null

            val entry = LotProofAttachment(
                id = fileId,
                invoiceId = invoiceId,
                localPath = targetFile.absolutePath,
                caption = InputSanitizer.cleanSingleLine(caption, "", 120),
                timestamp = System.currentTimeMillis()
            )
            persistLotProofs(context, existing + entry)
            entry
        }.getOrNull()
    }

    fun deleteLotProof(context: Context, proofId: String) {
        val existing = loadAllLotProofs(context)
        val target = existing.firstOrNull { it.id == proofId }
        if (target != null) {
            runCatching {
                val allowedDir = File(context.applicationContext.filesDir, "lot_proofs").canonicalFile
                val candidate = File(target.localPath).canonicalFile
                if (candidate.path.startsWith(allowedDir.path + File.separator)) {
                    candidate.delete()
                }
            }
        }
        persistLotProofs(context, existing.filterNot { it.id == proofId })
    }

    private fun persistLotProofs(context: Context, list: List<LotProofAttachment>) {
        val arr = JSONArray()
        list.takeLast(150).forEach { p ->
            arr.put(
                JSONObject()
                    .put("id", p.id)
                    .put("invoiceId", p.invoiceId)
                    .put("localPath", p.localPath)
                    .put("caption", p.caption)
                    .put("timestamp", p.timestamp)
            )
        }
        prefs(context).edit().putString(KEY_LOT_PROOFS, arr.toString()).apply()
    }

    // ------------------------------------------------------------------
    // Feature 4: Daily Rate-Lock Token (2-Hour Guarantee)
    // ------------------------------------------------------------------
    fun createRateLockToken(
        item: ScrapRateItem,
        cityName: String,
        lockedPricePkr: Double,
        nowMillis: Long = System.currentTimeMillis()
    ): RateLockToken {
        val chars = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"
        val suffix = buildString {
            repeat(4) { append(chars[secureRandom.nextInt(chars.length)]) }
        }
        return RateLockToken(
            code = "MLK-$suffix",
            itemId = item.id,
            itemName = item.name,
            lockedPricePkr = lockedPricePkr,
            unit = item.unit,
            cityName = cityName,
            createdAt = nowMillis,
            expiresAt = nowMillis + RATE_LOCK_DURATION_MS
        )
    }

    fun loadRateLocks(context: Context): List<RateLockToken> = runCatching {
        val raw = prefs(context).getString(KEY_RATE_LOCKS, null) ?: return emptyList()
        val arr = JSONArray(raw)
        val now = System.currentTimeMillis()
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val expires = o.optLong("expiresAt", 0L)
                if (expires > now) {
                    add(
                        RateLockToken(
                            code = o.optString("code"),
                            itemId = o.optString("itemId"),
                            itemName = o.optString("itemName"),
                            lockedPricePkr = o.optDouble("lockedPricePkr", 0.0),
                            unit = o.optString("unit", "Piece"),
                            cityName = o.optString("cityName", "Pakpattan"),
                            createdAt = o.optLong("createdAt", now),
                            expiresAt = expires
                        )
                    )
                }
            }
        }
    }.getOrDefault(emptyList())

    fun saveRateLocks(context: Context, locks: List<RateLockToken>) {
        val arr = JSONArray()
        locks.takeLast(20).forEach { l ->
            arr.put(
                JSONObject()
                    .put("code", l.code)
                    .put("itemId", l.itemId)
                    .put("itemName", l.itemName)
                    .put("lockedPricePkr", l.lockedPricePkr)
                    .put("unit", l.unit)
                    .put("cityName", l.cityName)
                    .put("createdAt", l.createdAt)
                    .put("expiresAt", l.expiresAt)
            )
        }
        prefs(context).edit().putString(KEY_RATE_LOCKS, arr.toString()).apply()
    }

    // ------------------------------------------------------------------
    // Feature 5: Overdue Udhaar Reminders Calculation
    // ------------------------------------------------------------------
    fun computeOverdueUdhaar(
        customers: List<Customer>,
        invoices: List<PosInvoice>,
        minDays: Int = 0,
        nowMillis: Long = System.currentTimeMillis()
    ): List<OverdueUdhaarEntry> {
        val dayMs = 24L * 60L * 60L * 1000L
        return customers
            .filter { it.balanceDuePkr > 0.0 }
            .map { cust ->
                val phoneDigits = cust.phone.filter { it.isDigit() }.takeLast(10)
                val matchingInvoices = invoices.filter { inv ->
                    val invDigits = inv.customerPhone.filter { it.isDigit() }.takeLast(10)
                    (phoneDigits.length >= 7 && invDigits == phoneDigits) ||
                        inv.customerName.equals(cust.name, ignoreCase = true)
                }
                val oldestUnpaid = matchingInvoices
                    .filter { it.balanceDuePkr > 0.0 || it.paymentStatus.contains("Udhaar", ignoreCase = true) }
                    .minOfOrNull { it.timestamp }
                    ?: matchingInvoices.maxOfOrNull { it.timestamp }
                    ?: nowMillis
                val days = ((nowMillis - oldestUnpaid) / dayMs).toInt().coerceAtLeast(0)
                OverdueUdhaarEntry(
                    customer = cust,
                    daysOverdue = days,
                    oldestUnpaidTimestamp = oldestUnpaid
                )
            }
            .filter { it.daysOverdue >= minDays }
            .sortedWith(compareByDescending<OverdueUdhaarEntry> { it.daysOverdue }.thenByDescending { it.customer.balanceDuePkr })
    }

    fun buildUdhaarReminderMessage(
        entry: OverdueUdhaarEntry,
        shopName: String,
        ownerPhone: String,
        isUrdu: Boolean
    ): String {
        val amt = String.format(Locale.US, "%,d", round(entry.customer.balanceDuePkr).toLong())
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(entry.oldestUnpaidTimestamp))
        return if (isUrdu) {
            buildString {
                append("السلام علیکم ${entry.customer.name} بھائی!\n")
                append("*$shopName* کی طرف سے ادھار کی یاد دہانی۔\n\n")
                append("آپ کے کھاتے میں *Rs. $amt* بقایا واجب الادا ہیں ")
                if (entry.daysOverdue > 0) append("(${entry.daysOverdue} دن پرانا • تاریخ: $dateStr)")
                append("۔\nبرائے مہربانی سہولت کے مطابق ادائیگی کر کے رسید بھیج دیں۔ شکریہ!\n")
                if (ownerPhone.isNotBlank()) append("📞 $ownerPhone")
            }
        } else {
            buildString {
                append("Assalam-o-Alaikum ${entry.customer.name} bhai! 🙏\n")
                append("Friendly payment reminder from *$shopName*.\n\n")
                append("Pending Khata balance: *Rs. $amt PKR*")
                if (entry.daysOverdue > 0) append(" (${entry.daysOverdue} day(s) pending since $dateStr)")
                append(".\nPlease arrange payment at your convenience and share screenshot if paid online. JazakAllah!\n")
                if (ownerPhone.isNotBlank()) append("📞 $ownerPhone")
            }
        }
    }

    // ------------------------------------------------------------------
    // Feature 6: Saved Scrap Bundles (Quick Re-Quote)
    // ------------------------------------------------------------------
    fun loadSavedBundles(context: Context): List<SavedScrapBundle> = runCatching {
        val raw = prefs(context).getString(KEY_SAVED_BUNDLES, null) ?: return emptyList()
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val itemsArr = o.optJSONArray("items") ?: JSONArray()
                val lines = buildList {
                    for (j in 0 until itemsArr.length()) {
                        val io = itemsArr.optJSONObject(j) ?: continue
                        val qty = io.optDouble("qty", 1.0).takeIf { it.isFinite() && it > 0.0 } ?: 1.0
                        add(
                            BundleLineItem(
                                rateItemId = io.optString("rateItemId"),
                                name = io.optString("name"),
                                unit = io.optString("unit", "Piece"),
                                quantity = qty
                            )
                        )
                    }
                }
                if (o.optString("name").isNotBlank() && lines.isNotEmpty()) {
                    add(
                        SavedScrapBundle(
                            id = o.optString("id"),
                            name = o.optString("name"),
                            items = lines,
                            updatedAt = o.optLong("updatedAt", 0L)
                        )
                    )
                }
            }
        }
    }.getOrDefault(emptyList())

    fun saveBundles(context: Context, bundles: List<SavedScrapBundle>) {
        val arr = JSONArray()
        bundles.take(30).forEach { b ->
            val itemsArr = JSONArray()
            b.items.forEach { line ->
                itemsArr.put(
                    JSONObject()
                        .put("rateItemId", line.rateItemId)
                        .put("name", line.name)
                        .put("unit", line.unit)
                        .put("qty", line.quantity)
                )
            }
            arr.put(
                JSONObject()
                    .put("id", b.id)
                    .put("name", b.name)
                    .put("items", itemsArr)
                    .put("updatedAt", b.updatedAt)
            )
        }
        prefs(context).edit().putString(KEY_SAVED_BUNDLES, arr.toString()).apply()
    }

    fun calculateBundleLiveTotal(
        bundle: SavedScrapBundle,
        liveRates: List<ScrapRateItem>
    ): Double {
        val byId = liveRates.associateBy { it.id }
        val byName = liveRates.associateBy { it.name.lowercase(Locale.ROOT) }
        return bundle.items.sumOf { line ->
            val matched = byId[line.rateItemId] ?: byName[line.name.lowercase(Locale.ROOT)]
            (matched?.pricePkr ?: 0.0) * line.quantity
        }
    }

    // ------------------------------------------------------------------
    // Feature 7: Admin Audit Log + Undo Last Batch Update
    // ------------------------------------------------------------------
    fun loadAuditLog(context: Context): List<AdminAuditEntry> = runCatching {
        val raw = prefs(context).getString(KEY_AUDIT_LOG, null) ?: return emptyList()
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    AdminAuditEntry(
                        id = o.optString("id"),
                        actorEmail = o.optString("actorEmail", "Admin"),
                        action = o.optString("action"),
                        target = o.optString("target"),
                        summary = o.optString("summary"),
                        timestamp = o.optLong("timestamp", 0L)
                    )
                )
            }
        }.sortedByDescending { it.timestamp }
    }.getOrDefault(emptyList())

    fun appendAuditEntry(
        context: Context,
        actorEmail: String,
        action: String,
        target: String,
        summary: String
    ): List<AdminAuditEntry> {
        val entry = AdminAuditEntry(
            id = "aud_${System.currentTimeMillis()}_${secureRandom.nextInt(999)}",
            actorEmail = actorEmail.ifBlank { "Admin" },
            action = action,
            target = target.take(80),
            summary = summary.take(220),
            timestamp = System.currentTimeMillis()
        )
        val updated = (listOf(entry) + loadAuditLog(context)).take(MAX_AUDIT_ENTRIES)
        val arr = JSONArray()
        updated.forEach { a ->
            arr.put(
                JSONObject()
                    .put("id", a.id)
                    .put("actorEmail", a.actorEmail)
                    .put("action", a.action)
                    .put("target", a.target)
                    .put("summary", a.summary)
                    .put("timestamp", a.timestamp)
            )
        }
        prefs(context).edit().putString(KEY_AUDIT_LOG, arr.toString()).apply()
        return updated
    }

    fun saveLastBatchSnapshot(context: Context, label: String, rates: List<ScrapRateItem>): BatchRateSnapshot {
        val prices = rates.associate { it.id to it.pricePkr }
        val snap = BatchRateSnapshot(
            timestamp = System.currentTimeMillis(),
            label = label.take(80),
            pricesById = prices
        )
        val pricesObj = JSONObject()
        prices.forEach { (id, price) -> pricesObj.put(id, price) }
        val root = JSONObject()
            .put("timestamp", snap.timestamp)
            .put("label", snap.label)
            .put("prices", pricesObj)
        prefs(context).edit().putString(KEY_LAST_BATCH_SNAPSHOT, root.toString()).apply()
        return snap
    }

    fun loadLastBatchSnapshot(context: Context): BatchRateSnapshot? = runCatching {
        val raw = prefs(context).getString(KEY_LAST_BATCH_SNAPSHOT, null) ?: return null
        val root = JSONObject(raw)
        val pricesObj = root.optJSONObject("prices") ?: return null
        val map = mutableMapOf<String, Double>()
        pricesObj.keys().forEach { k ->
            val v = pricesObj.optDouble(k, -1.0)
            if (v.isFinite() && v > 0.0) map[k] = v
        }
        if (map.isEmpty()) return null
        BatchRateSnapshot(
            timestamp = root.optLong("timestamp", 0L),
            label = root.optString("label", "Batch Update"),
            pricesById = map
        )
    }.getOrNull()

    fun clearLastBatchSnapshot(context: Context) {
        prefs(context).edit().remove(KEY_LAST_BATCH_SNAPSHOT).apply()
    }

    // ------------------------------------------------------------------
    // Feature 9: Full JSON Backup & Restore
    // ------------------------------------------------------------------
    fun exportFullBackupJson(
        rates: List<ScrapRateItem>,
        cityMultipliers: Map<MandiCity, Double>,
        customers: List<Customer>,
        invoices: List<PosInvoice>,
        bundles: List<SavedScrapBundle>
    ): String {
        val root = JSONObject()
        root.put("schemaVersion", 1)
        root.put("app", "Malik Mobile IC Scrap Dealers")
        root.put("exportedAt", System.currentTimeMillis())

        val ratesArr = JSONArray()
        rates.forEach { r ->
            ratesArr.put(
                JSONObject()
                    .put("id", r.id)
                    .put("name", r.name)
                    .put("urduName", r.urduName)
                    .put("category", r.category.name)
                    .put("pricePkr", r.pricePkr)
                    .put("unit", r.unit)
                    .put("changePkr", r.changePkr)
                    .put("lowRangePkr", r.lowRangePkr)
                    .put("highRangePkr", r.highRangePkr)
                    .put("purityOrGrade", r.purityOrGrade)
                    .put("description", r.description)
                    .put("isFeatured", r.isFeatured)
                    .put("isHotDemand", r.isHotDemand)
            )
        }
        root.put("rates", ratesArr)

        val multObj = JSONObject()
        cityMultipliers.forEach { (city, mult) -> multObj.put(city.name, mult) }
        root.put("cityMultipliers", multObj)

        val custArr = JSONArray()
        customers.forEach { c ->
            custArr.put(
                JSONObject()
                    .put("id", c.id)
                    .put("name", c.name)
                    .put("phone", c.phone)
                    .put("city", c.city)
                    .put("shopName", c.shopName)
                    .put("totalPurchasedPkr", c.totalPurchasedPkr)
                    .put("balanceDuePkr", c.balanceDuePkr)
                    .put("notes", c.notes)
            )
        }
        root.put("customers", custArr)

        val invArr = JSONArray()
        invoices.forEach { inv ->
            val itemsArr = JSONArray()
            inv.items.forEach { li ->
                itemsArr.put(
                    JSONObject()
                        .put("id", li.id)
                        .put("name", li.name)
                        .put("unit", li.unit)
                        .put("unitPricePkr", li.unitPricePkr)
                        .put("quantity", li.quantity)
                        .put("deductionPercent", li.deductionPercent)
                        .put("notes", li.notes)
                )
            }
            invArr.put(
                JSONObject()
                    .put("invoiceId", inv.invoiceId)
                    .put("customerName", inv.customerName)
                    .put("customerPhone", inv.customerPhone)
                    .put("customerCity", inv.customerCity)
                    .put("transactionType", inv.transactionType)
                    .put("paymentStatus", inv.paymentStatus)
                    .put("timestamp", inv.timestamp)
                    .put("items", itemsArr)
                    .put("grossTotalPkr", inv.grossTotalPkr)
                    .put("totalDeductionPkr", inv.totalDeductionPkr)
                    .put("netPayablePkr", inv.netPayablePkr)
                    .put("amountPaidPkr", inv.amountPaidPkr)
                    .put("balanceDuePkr", inv.balanceDuePkr)
                    .put("previousKhataBalancePkr", inv.previousKhataBalancePkr)
                    .put("totalKhataBalancePkr", inv.totalKhataBalancePkr)
                    .put("isAdminVerified", inv.isAdminVerified)
            )
        }
        root.put("invoices", invArr)

        val bunArr = JSONArray()
        bundles.forEach { b ->
            val itemsArr = JSONArray()
            b.items.forEach { li ->
                itemsArr.put(
                    JSONObject()
                        .put("rateItemId", li.rateItemId)
                        .put("name", li.name)
                        .put("unit", li.unit)
                        .put("qty", li.quantity)
                )
            }
            bunArr.put(
                JSONObject()
                    .put("id", b.id)
                    .put("name", b.name)
                    .put("items", itemsArr)
                    .put("updatedAt", b.updatedAt)
            )
        }
        root.put("bundles", bunArr)

        return root.toString(2)
    }

    fun parseAndValidateBackupJson(rawJson: String): Result<ParsedBackupData> = runCatching {
        if (rawJson.length > MAX_BACKUP_CHARS) error("Backup file too large (max 2.5MB)")
        val root = JSONObject(rawJson)
        val version = root.optInt("schemaVersion", -1)
        if (version != 1) error("Unsupported backup format")

        val rates = mutableListOf<ScrapRateItem>()
        root.optJSONArray("rates")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id").trim()
                val price = o.optDouble("pricePkr", -1.0)
                if (id.isBlank() || !price.isFinite() || price <= 0.0 || price > 100_000_000.0) continue
                val cat = runCatching { ScrapCategory.valueOf(o.optString("category")) }
                    .getOrDefault(ScrapCategory.MOBILES)
                rates.add(
                    ScrapRateItem(
                        id = id.take(80),
                        name = o.optString("name", id).take(200),
                        urduName = o.optString("urduName", "").take(250),
                        category = cat,
                        pricePkr = price,
                        unit = o.optString("unit", "Piece").take(40),
                        changePkr = InputSanitizer.safeFiniteDouble(o.optDouble("changePkr", 0.0), 0.0, -10_000_000.0, 10_000_000.0),
                        lowRangePkr = InputSanitizer.safeFiniteDouble(o.optDouble("lowRangePkr", price), price, 0.0, 100_000_000.0),
                        highRangePkr = InputSanitizer.safeFiniteDouble(o.optDouble("highRangePkr", price), price, 0.0, 100_000_000.0),
                        purityOrGrade = o.optString("purityOrGrade", "").take(140),
                        description = o.optString("description", "").take(1000),
                        isFeatured = o.optBoolean("isFeatured", false),
                        isHotDemand = o.optBoolean("isHotDemand", false)
                    )
                )
            }
        }

        val multipliers = mutableMapOf<MandiCity, Double>()
        root.optJSONObject("cityMultipliers")?.let { obj ->
            MandiCity.values().forEach { city ->
                if (obj.has(city.name)) {
                    val m = obj.optDouble(city.name, Double.NaN)
                    if (m.isFinite() && m in 0.5..2.0) multipliers[city] = m
                }
            }
        }

        val customers = mutableListOf<Customer>()
        root.optJSONArray("customers")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id").trim()
                val name = o.optString("name").trim()
                if (id.isBlank() || name.isBlank()) continue
                customers.add(
                    Customer(
                        id = id.take(80),
                        name = name.take(100),
                        phone = o.optString("phone", "").take(30),
                        city = o.optString("city", "Pakpattan").take(60),
                        shopName = o.optString("shopName", "").take(100),
                        totalPurchasedPkr = InputSanitizer.safeFiniteDouble(o.optDouble("totalPurchasedPkr", 0.0), 0.0, 0.0, 1_000_000_000.0),
                        balanceDuePkr = InputSanitizer.safeFiniteDouble(o.optDouble("balanceDuePkr", 0.0), 0.0, 0.0, 1_000_000_000.0),
                        notes = o.optString("notes", "").take(400)
                    )
                )
            }
        }

        val invoices = mutableListOf<PosInvoice>()
        root.optJSONArray("invoices")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val invId = o.optString("invoiceId").trim()
                if (invId.isBlank()) continue
                val items = mutableListOf<ScrapLotItem>()
                o.optJSONArray("items")?.let { ia ->
                    for (j in 0 until ia.length()) {
                        val io = ia.optJSONObject(j) ?: continue
                        val qty = io.optDouble("quantity", 1.0).takeIf { it.isFinite() && it > 0.0 } ?: 1.0
                        val price = io.optDouble("unitPricePkr", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                        items.add(
                            ScrapLotItem(
                                id = io.optString("id", "item_$j").take(80),
                                name = io.optString("name", "Scrap Item").take(140),
                                unit = io.optString("unit", "Piece").take(40),
                                unitPricePkr = price,
                                quantity = qty,
                                deductionPercent = InputSanitizer.safeFiniteDouble(io.optDouble("deductionPercent", 0.0), 0.0, 0.0, 100.0),
                                notes = io.optString("notes", "").take(250)
                            )
                        )
                    }
                }
                val net = InputSanitizer.safeFiniteDouble(o.optDouble("netPayablePkr", 0.0), 0.0, 0.0, 1_000_000_000.0)
                invoices.add(
                    PosInvoice(
                        invoiceId = invId.take(64),
                        customerName = o.optString("customerName", "Walk-in").take(100),
                        customerPhone = o.optString("customerPhone", "").take(30),
                        customerCity = o.optString("customerCity", "Pakpattan").take(60),
                        transactionType = o.optString("transactionType", "Purchase (خریداری)").take(60),
                        paymentStatus = o.optString("paymentStatus", "Paid Cash (نقد ادا)").take(60),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                        items = items,
                        grossTotalPkr = InputSanitizer.safeFiniteDouble(o.optDouble("grossTotalPkr", net), net, 0.0, 1_000_000_000.0),
                        totalDeductionPkr = InputSanitizer.safeFiniteDouble(o.optDouble("totalDeductionPkr", 0.0), 0.0, 0.0, 1_000_000_000.0),
                        netPayablePkr = net,
                        amountPaidPkr = InputSanitizer.safeFiniteDouble(o.optDouble("amountPaidPkr", net), net, 0.0, 1_000_000_000.0),
                        balanceDuePkr = InputSanitizer.safeFiniteDouble(o.optDouble("balanceDuePkr", 0.0), 0.0, 0.0, 1_000_000_000.0),
                        previousKhataBalancePkr = InputSanitizer.safeFiniteDouble(o.optDouble("previousKhataBalancePkr", 0.0), 0.0, 0.0, 1_000_000_000.0),
                        totalKhataBalancePkr = InputSanitizer.safeFiniteDouble(o.optDouble("totalKhataBalancePkr", 0.0), 0.0, 0.0, 1_000_000_000.0),
                        isAdminVerified = o.optBoolean("isAdminVerified", true)
                    )
                )
            }
        }

        val bundles = mutableListOf<SavedScrapBundle>()
        root.optJSONArray("bundles")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val lines = mutableListOf<BundleLineItem>()
                o.optJSONArray("items")?.let { ia ->
                    for (j in 0 until ia.length()) {
                        val io = ia.optJSONObject(j) ?: continue
                        val qty = io.optDouble("qty", 1.0).takeIf { it.isFinite() && it > 0.0 } ?: 1.0
                        lines.add(
                            BundleLineItem(
                                rateItemId = io.optString("rateItemId"),
                                name = io.optString("name"),
                                unit = io.optString("unit", "Piece"),
                                quantity = qty
                            )
                        )
                    }
                }
                if (o.optString("name").isNotBlank() && lines.isNotEmpty()) {
                    bundles.add(
                        SavedScrapBundle(
                            id = o.optString("id", "bun_$i"),
                            name = o.optString("name").take(80),
                            items = lines,
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        }

        ParsedBackupData(
            exportedAt = root.optLong("exportedAt", 0L),
            rates = rates,
            cityMultipliers = multipliers,
            customers = customers,
            invoices = invoices,
            bundles = bundles
        )
    }

    // ------------------------------------------------------------------
    // Feature 10: Daily Cash Drawer / Counter Closing Summary
    // ------------------------------------------------------------------
    fun loadCashDrawerEntries(context: Context): List<CashDrawerEntry> = runCatching {
        val raw = prefs(context).getString(KEY_CASH_DRAWER_ENTRIES, null) ?: return emptyList()
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val amt = o.optDouble("amountPkr", 0.0)
                if (!amt.isFinite() || amt < 0.0) continue
                add(
                    CashDrawerEntry(
                        id = o.optString("id"),
                        type = o.optString("type", "EXPENSE"),
                        amountPkr = amt,
                        note = o.optString("note", ""),
                        timestamp = o.optLong("timestamp", 0L)
                    )
                )
            }
        }.sortedByDescending { it.timestamp }
    }.getOrDefault(emptyList())

    fun saveCashDrawerEntries(context: Context, entries: List<CashDrawerEntry>) {
        val arr = JSONArray()
        entries.take(200).forEach { e ->
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("type", e.type)
                    .put("amountPkr", e.amountPkr)
                    .put("note", e.note)
                    .put("timestamp", e.timestamp)
            )
        }
        prefs(context).edit().putString(KEY_CASH_DRAWER_ENTRIES, arr.toString()).apply()
    }

    fun isSameLocalDay(t1: Long, t2: Long): Boolean {
        val c1 = Calendar.getInstance().apply { timeInMillis = t1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = t2 }
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
            c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
    }

    fun computeDailyCashSummary(
        invoices: List<PosInvoice>,
        entries: List<CashDrawerEntry>,
        dayMillis: Long = System.currentTimeMillis()
    ): DailyCashSummary {
        val todayInvoices = invoices.filter { isSameLocalDay(it.timestamp, dayMillis) }
        val todayEntries = entries.filter { isSameLocalDay(it.timestamp, dayMillis) }

        val openingCash = todayEntries.firstOrNull { it.type == "OPENING_CASH" }?.amountPkr ?: 0.0
        val expenses = todayEntries.filter { it.type == "EXPENSE" }.sumOf { it.amountPkr }
        val wasooli = todayEntries.filter { it.type == "WASOOLI" }.sumOf { it.amountPkr }

        var cashPaidOut = 0.0
        var onlinePaid = 0.0
        var udhaarGiven = 0.0
        todayInvoices.forEach { inv ->
            val isOnline = inv.paymentStatus.contains("Online", ignoreCase = true)
            if (isOnline) {
                onlinePaid += inv.amountPaidPkr
            } else {
                cashPaidOut += inv.amountPaidPkr
            }
            if (inv.balanceDuePkr > 0.0) {
                udhaarGiven += inv.balanceDuePkr
            }
        }
        val expectedClosing = openingCash + wasooli - cashPaidOut - expenses
        return DailyCashSummary(
            openingCashPkr = round(openingCash),
            cashPurchasesPaidPkr = round(cashPaidOut),
            onlineTransfersPaidPkr = round(onlinePaid),
            udhaarGivenPkr = round(udhaarGiven),
            wasooliCollectedPkr = round(wasooli),
            expensesPkr = round(expenses),
            expectedClosingCashPkr = round(expectedClosing),
            billCount = todayInvoices.size
        )
    }

    fun buildCashClosingReport(
        summary: DailyCashSummary,
        shopName: String,
        isUrdu: Boolean,
        dayMillis: Long = System.currentTimeMillis()
    ): String {
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(dayMillis))
        fun fmt(v: Double) = String.format(Locale.US, "%,d", round(v).toLong())
        return if (isUrdu) {
            buildString {
                append("*$shopName — روزانہ کیش ڈراور رپورٹ*\n")
                append("📅 $dateStr | بلز: ${summary.billCount}\n")
                append("──────────────────\n")
                append("اوپننگ کیش: Rs. ${fmt(summary.openingCashPkr)}\n")
                append("وصولی جمع: +Rs. ${fmt(summary.wasooliCollectedPkr)}\n")
                append("نقد خریداری: -Rs. ${fmt(summary.cashPurchasesPaidPkr)}\n")
                append("آنلائن ٹرانسفر: Rs. ${fmt(summary.onlineTransfersPaidPkr)}\n")
                append("ادھار دیا: Rs. ${fmt(summary.udhaarGivenPkr)}\n")
                append("روزمرہ اخراجات: -Rs. ${fmt(summary.expensesPkr)}\n")
                append("──────────────────\n")
                append("*متوقع کلوزنگ کیش: Rs. ${fmt(summary.expectedClosingCashPkr)}*")
            }
        } else {
            buildString {
                append("*$shopName — Daily Cash Drawer Closing*\n")
                append("📅 $dateStr | Bills: ${summary.billCount}\n")
                append("──────────────────\n")
                append("Opening Cash: Rs. ${fmt(summary.openingCashPkr)}\n")
                append("Wasooli Collected: +Rs. ${fmt(summary.wasooliCollectedPkr)}\n")
                append("Cash Purchases Paid: -Rs. ${fmt(summary.cashPurchasesPaidPkr)}\n")
                append("Online/Bank Transfers: Rs. ${fmt(summary.onlineTransfersPaidPkr)}\n")
                append("Udhaar Pending (Today): Rs. ${fmt(summary.udhaarGivenPkr)}\n")
                append("Counter Expenses: -Rs. ${fmt(summary.expensesPkr)}\n")
                append("──────────────────\n")
                append("*Expected Closing Cash: Rs. ${fmt(summary.expectedClosingCashPkr)}*")
            }
        }
    }
}
