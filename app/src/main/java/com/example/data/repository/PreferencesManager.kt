package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapRateItem
import org.json.JSONArray
import org.json.JSONObject

object PreferencesManager {

    private const val PREFS_NAME = "malik_mobile_ic_prefs"
    private const val LEGACY_KEY_IS_LOGGED_IN = "is_dealer_logged_in"
    private const val LEGACY_KEY_REMEMBER_LOGIN = "remember_login_info"

    // Business Profile Keys
    private const val KEY_SHOP_NAME = "custom_shop_name"
    private const val KEY_OWNER_1_NAME = "custom_owner1_name"
    private const val KEY_OWNER_1_PHONE = "custom_owner1_phone"
    private const val KEY_OWNER_1_WHATSAPP = "custom_owner1_whatsapp"
    private const val KEY_OWNER_2_NAME = "custom_owner2_name"
    private const val KEY_OWNER_2_PHONE = "custom_owner2_phone"
    private const val KEY_OWNER_2_WHATSAPP = "custom_owner2_whatsapp"
    private const val KEY_OWNER_3_NAME = "custom_owner3_name"
    private const val KEY_OWNER_3_PHONE = "custom_owner3_phone"
    private const val KEY_OWNER_3_WHATSAPP = "custom_owner3_whatsapp"
    private const val KEY_SHOP_LOCATION = "custom_shop_location"
    private const val KEY_SHOP_SPECIALTY = "custom_shop_specialty"
    private const val KEY_ANNOUNCEMENT_TEXT = "custom_announcement_text"
    private const val KEY_ANNOUNCEMENT_ENABLED = "custom_announcement_enabled"

    // Custom Rates & Multipliers
    private const val KEY_RATES_JSON = "custom_rates_json_v3"
    private const val KEY_CITY_MULTIPLIERS_JSON = "custom_city_multipliers_json"

    private fun getPrefs(context: Context): SharedPreferences {
        return (context.applicationContext ?: context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun safeGetString(context: Context, key: String, default: String?): String? {
        return try {
            getPrefs(context).getString(key, default)
        } catch (_: Throwable) {
            default
        }
    }

    private fun safeGetBoolean(context: Context, key: String, default: Boolean): Boolean {
        return try {
            getPrefs(context).getBoolean(key, default)
        } catch (_: Throwable) {
            default
        }
    }

    private fun safeGetInt(context: Context, key: String, default: Int): Int {
        return try {
            getPrefs(context).getInt(key, default)
        } catch (_: Throwable) {
            default
        }
    }

    private fun safeGetLong(context: Context, key: String, default: Long): Long {
        return try {
            getPrefs(context).getLong(key, default)
        } catch (_: Throwable) {
            default
        }
    }

    private fun safeGetFloat(context: Context, key: String, default: Float): Float {
        return try {
            getPrefs(context).getFloat(key, default)
        } catch (_: Throwable) {
            default
        }
    }

    fun clearLoginInfo(context: Context) {
        runCatching {
            getPrefs(context).edit().apply {
                remove(LEGACY_KEY_IS_LOGGED_IN)
                remove(LEGACY_KEY_REMEMBER_LOGIN)
                apply()
            }
        }
    }

    fun clearSensitiveLedgerCache(context: Context) {
        runCatching {
            getPrefs(context).edit().apply {
                remove(KEY_CUSTOMERS_JSON)
                remove(KEY_INVOICES_JSON)
                remove(KEY_DISPATCHES_JSON)
                remove(KEY_PROFIT_ENTRIES_JSON)
                remove(KEY_CUSTOMER_LAST_RATES_JSON)
                apply()
            }
        }
    }

    fun clearRecoverableCaches(context: Context) {
        runCatching {
            getPrefs(context).edit().apply {
                remove(KEY_RATES_JSON)
                remove(KEY_CITY_MULTIPLIERS_JSON)
                remove(KEY_DAILY_RATE_SNAPSHOTS)
                remove(KEY_LEARNED_IC_CHIPS_JSON)
                remove(KEY_REMOTE_LATEST_VERSION_CODE)
                remove(KEY_REMOTE_LATEST_VERSION_NAME)
                remove(KEY_REMOTE_UPDATE_MESSAGE)
                remove(KEY_REMOTE_UPDATE_URL)
                remove(KEY_REMOTE_FORCE_UPDATE)
                remove(KEY_MACRO_USD_PKR)
                remove(KEY_MACRO_USD_PKR_PREV)
                remove(KEY_MACRO_GOLD_OZ_USD)
                remove(KEY_MACRO_GOLD_OZ_USD_PREV)
                remove(KEY_MACRO_FETCHED_AT)
                commit()
            }
        }
    }

    // --- Business Profile Customization ---
    fun getShopName(context: Context): String {
        return safeGetString(context, KEY_SHOP_NAME, "Malik Mobile IC Scrap Dealers") ?: "Malik Mobile IC Scrap Dealers"
    }

    fun setShopName(context: Context, name: String) {
        getPrefs(context).edit().putString(KEY_SHOP_NAME, name.trim()).apply()
    }

    fun getOwner1Name(context: Context): String {
        return safeGetString(context, KEY_OWNER_1_NAME, "Ali Malik") ?: "Ali Malik"
    }

    fun setOwner1Name(context: Context, name: String) {
        getPrefs(context).edit().putString(KEY_OWNER_1_NAME, name.trim()).apply()
    }

    fun getOwner1Phone(context: Context): String {
        return safeGetString(context, KEY_OWNER_1_PHONE, "03014243420") ?: "03014243420"
    }

    fun setOwner1Phone(context: Context, phone: String) {
        getPrefs(context).edit().putString(KEY_OWNER_1_PHONE, phone.trim()).apply()
    }

    fun getOwner1Whatsapp(context: Context): String {
        return safeGetString(context, KEY_OWNER_1_WHATSAPP, "923014243420") ?: "923014243420"
    }

    fun setOwner1Whatsapp(context: Context, whatsapp: String) {
        getPrefs(context).edit().putString(KEY_OWNER_1_WHATSAPP, whatsapp.trim()).apply()
    }

    fun getOwner2Name(context: Context): String {
        return safeGetString(context, KEY_OWNER_2_NAME, "Ali Shan") ?: "Ali Shan"
    }

    fun setOwner2Name(context: Context, name: String) {
        getPrefs(context).edit().putString(KEY_OWNER_2_NAME, name.trim()).apply()
    }

    fun getOwner2Phone(context: Context): String {
        return safeGetString(context, KEY_OWNER_2_PHONE, "03057377774") ?: "03057377774"
    }

    fun setOwner2Phone(context: Context, phone: String) {
        getPrefs(context).edit().putString(KEY_OWNER_2_PHONE, phone.trim()).apply()
    }

    fun getOwner2Whatsapp(context: Context): String {
        return safeGetString(context, KEY_OWNER_2_WHATSAPP, "923057377774") ?: "923057377774"
    }

    fun setOwner2Whatsapp(context: Context, whatsapp: String) {
        getPrefs(context).edit().putString(KEY_OWNER_2_WHATSAPP, whatsapp.trim()).apply()
    }

    fun getOwner3Name(context: Context): String {
        return safeGetString(context, KEY_OWNER_3_NAME, "Malik Rizwan") ?: "Malik Rizwan"
    }

    fun setOwner3Name(context: Context, name: String) {
        getPrefs(context).edit().putString(KEY_OWNER_3_NAME, name.trim()).apply()
    }

    fun getOwner3Phone(context: Context): String {
        return safeGetString(context, KEY_OWNER_3_PHONE, "03096990628") ?: "03096990628"
    }

    fun setOwner3Phone(context: Context, phone: String) {
        getPrefs(context).edit().putString(KEY_OWNER_3_PHONE, phone.trim()).apply()
    }

    fun getOwner3Whatsapp(context: Context): String {
        return safeGetString(context, KEY_OWNER_3_WHATSAPP, "923096990628") ?: "923096990628"
    }

    fun setOwner3Whatsapp(context: Context, whatsapp: String) {
        getPrefs(context).edit().putString(KEY_OWNER_3_WHATSAPP, whatsapp.trim()).apply()
    }

    fun getShopLocation(context: Context): String {
        return safeGetString(context, KEY_SHOP_LOCATION, "Near Bank Alfalah Islamic, Eid Gah Road, Pakpattan") ?: "Near Bank Alfalah Islamic, Eid Gah Road, Pakpattan"
    }

    fun setShopLocation(context: Context, location: String) {
        getPrefs(context).edit().putString(KEY_SHOP_LOCATION, location.trim()).apply()
    }

    fun getShopSpecialty(context: Context): String {
        return safeGetString(context, KEY_SHOP_SPECIALTY, "Wholesale Mobile Dead Boards, ICs & Scrap Lots") ?: "Wholesale Mobile Dead Boards, ICs & Scrap Lots"
    }

    fun setShopSpecialty(context: Context, specialty: String) {
        getPrefs(context).edit().putString(KEY_SHOP_SPECIALTY, specialty.trim()).apply()
    }

    fun getAnnouncementText(context: Context): String {
        return safeGetString(context, KEY_ANNOUNCEMENT_TEXT, "Today Pakpattan Mandi Rate Update: Best purchase rates for 5G dead boards & UFS chips! Call Ali Malik for bulk lot locking.") ?: ""
    }

    fun setAnnouncementText(context: Context, text: String) {
        getPrefs(context).edit().putString(KEY_ANNOUNCEMENT_TEXT, text.trim()).apply()
    }

    fun isAnnouncementEnabled(context: Context): Boolean {
        return safeGetBoolean(context, KEY_ANNOUNCEMENT_ENABLED, true)
    }

    fun setAnnouncementEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_ANNOUNCEMENT_ENABLED, enabled).apply()
    }

    // --- Scrap Rates List Persistence ---
    fun saveCustomRates(context: Context, rates: List<ScrapRateItem>) {
        try {
            val jsonArray = JSONArray()
            rates.forEach { item ->
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("urduName", item.urduName)
                    put("category", item.category.name)
                    put("pricePkr", item.pricePkr)
                    put("unit", item.unit)
                    put("changePkr", item.changePkr)
                    put("lowRangePkr", item.lowRangePkr)
                    put("highRangePkr", item.highRangePkr)
                    put("purityOrGrade", item.purityOrGrade)
                    put("description", item.description)
                    put("isFeatured", item.isFeatured)
                    put("isHotDemand", item.isHotDemand)
                }
                jsonArray.put(obj)
            }
            getPrefs(context).edit().putString(KEY_RATES_JSON, jsonArray.toString()).apply()
        } catch (e: Exception) {
            android.util.Log.w("PreferencesManager", "Preferences serialization error: ${e.message}")
        }
    }

    fun loadCustomRates(context: Context): List<ScrapRateItem>? {
        val jsonStr = safeGetString(context, KEY_RATES_JSON, null) ?: return null
        return try {
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<ScrapRateItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val catName = obj.optString("category", ScrapCategory.MOBILES.name)
                val category = try {
                    ScrapCategory.valueOf(catName)
                } catch (_: Exception) {
                    ScrapCategory.MOBILES
                }
                val safePrice = com.example.util.InputSanitizer.safeFiniteDouble(obj.getDouble("pricePkr"), fallback = 0.0, min = 0.0)
                val safeChange = com.example.util.InputSanitizer.safeFiniteDouble(obj.optDouble("changePkr", 0.0), fallback = 0.0, min = -10_000_000.0, max = 10_000_000.0)
                val safeLow = com.example.util.InputSanitizer.safeFiniteDouble(obj.optDouble("lowRangePkr", safePrice), fallback = safePrice, min = 0.0)
                val safeHigh = com.example.util.InputSanitizer.safeFiniteDouble(obj.optDouble("highRangePkr", safePrice), fallback = safePrice, min = safeLow)
                list.add(
                    ScrapRateItem(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        urduName = obj.optString("urduName", ""),
                        category = category,
                        pricePkr = safePrice,
                        unit = obj.optString("unit", "Piece"),
                        changePkr = safeChange,
                        lowRangePkr = safeLow,
                        highRangePkr = safeHigh,
                        purityOrGrade = obj.optString("purityOrGrade", "Grade A"),
                        description = obj.optString("description", ""),
                        isFeatured = obj.optBoolean("isFeatured", false),
                        isHotDemand = obj.optBoolean("isHotDemand", false)
                    )
                )
            }
            if (list.isNotEmpty()) list else null
        } catch (t: Throwable) {
            android.util.Log.w("PreferencesManager", "Preferences serialization error: ${t.message}")
            null
        }
    }

    fun clearCustomRates(context: Context) {
        runCatching { getPrefs(context).edit().remove(KEY_RATES_JSON).apply() }
    }

    fun hasSavedCustomRates(context: Context): Boolean {
        return !safeGetString(context, KEY_RATES_JSON, null).isNullOrBlank()
    }

    // --- City Multipliers Persistence ---
    fun saveCityMultipliers(context: Context, multipliers: Map<String, Double>) {
        try {
            val obj = JSONObject()
            multipliers.forEach { (city, mult) ->
                obj.put(city, mult)
            }
            getPrefs(context).edit().putString(KEY_CITY_MULTIPLIERS_JSON, obj.toString()).apply()
        } catch (t: Throwable) {
            android.util.Log.w("PreferencesManager", "Preferences serialization error: ${t.message}")
        }
    }

    fun loadCityMultipliers(context: Context): Map<String, Double>? {
        val jsonStr = safeGetString(context, KEY_CITY_MULTIPLIERS_JSON, null) ?: return null
        return try {
            val obj = JSONObject(jsonStr)
            val map = mutableMapOf<String, Double>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val rawVal = obj.optDouble(k, Double.NaN)
                if (rawVal.isFinite() && rawVal in 0.5..2.0) {
                    map[k] = rawVal
                }
            }
            if (map.isNotEmpty()) map else null
        } catch (_: Throwable) {
            null
        }
    }

    private const val KEY_CUSTOMERS_JSON = "custom_customers_json_v1"
    private const val KEY_INVOICES_JSON = "custom_invoices_json_v1"
    private const val KEY_RATE_ALERTS_JSON = "user_rate_alerts_json_v1"
    private const val KEY_DISPATCHES_JSON = "admin_dispatches_bilty_json_v1"
    private const val KEY_PROFIT_ENTRIES_JSON = "admin_profit_entries_json_v1"
    private const val KEY_CUSTOMER_LAST_RATES_JSON = "admin_customer_last_item_rates_v1"
    private const val KEY_AUTO_APPLY_CUSTOMER_RATE = "admin_auto_apply_customer_last_rate_v1"

    fun saveCustomers(context: Context, customers: List<com.example.data.model.Customer>) {
        try {
            val arr = JSONArray()
            customers.forEach { c ->
                val obj = JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("phone", c.phone)
                    put("city", c.city)
                    put("shopName", c.shopName)
                    put("totalPurchasedPkr", c.totalPurchasedPkr)
                    put("balanceDuePkr", c.balanceDuePkr)
                    put("notes", c.notes)
                }
                arr.put(obj)
            }
            getPrefs(context).edit().putString(KEY_CUSTOMERS_JSON, arr.toString()).apply()
        } catch (e: Exception) {
            android.util.Log.w("PreferencesManager", "Preferences serialization error: ${e.message}")
        }
    }

    fun loadCustomers(context: Context): List<com.example.data.model.Customer> {
        val jsonStr = safeGetString(context, KEY_CUSTOMERS_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<com.example.data.model.Customer>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    com.example.data.model.Customer(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        phone = obj.getString("phone"),
                        city = obj.optString("city", "Pakpattan"),
                        shopName = obj.optString("shopName", ""),
                        totalPurchasedPkr = obj.optDouble("totalPurchasedPkr", 0.0),
                        balanceDuePkr = obj.optDouble("balanceDuePkr", 0.0),
                        notes = obj.optString("notes", "")
                    )
                )
            }
            list
        } catch (t: Throwable) {
            android.util.Log.w("PreferencesManager", "Preferences serialization error: ${t.message}")
            emptyList()
        }
    }

    fun saveInvoices(context: Context, invoices: List<com.example.data.model.PosInvoice>) {
        try {
            val arr = JSONArray()
            invoices.take(30).forEach { inv ->
                val obj = JSONObject().apply {
                    put("invoiceId", inv.invoiceId)
                    put("customerName", inv.customerName)
                    put("customerPhone", inv.customerPhone)
                    put("customerCity", inv.customerCity)
                    put("transactionType", inv.transactionType)
                    put("paymentStatus", inv.paymentStatus)
                    put("timestamp", inv.timestamp)
                    put("grossTotalPkr", inv.grossTotalPkr)
                    put("totalDeductionPkr", inv.totalDeductionPkr)
                    put("netPayablePkr", inv.netPayablePkr)
                    put("amountPaidPkr", inv.amountPaidPkr)
                    put("balanceDuePkr", inv.balanceDuePkr)
                    put("previousKhataBalancePkr", inv.previousKhataBalancePkr)
                    put("totalKhataBalancePkr", inv.totalKhataBalancePkr)
                    val itemsArr = JSONArray()
                    inv.items.forEach { item ->
                        val iObj = JSONObject().apply {
                            put("id", item.id)
                            put("name", item.name)
                            put("unit", item.unit)
                            put("unitPricePkr", item.unitPricePkr)
                            put("quantity", item.quantity)
                            put("deductionPercent", item.deductionPercent)
                            put("notes", item.notes)
                        }
                        itemsArr.put(iObj)
                    }
                    put("items", itemsArr)
                }
                arr.put(obj)
            }
            getPrefs(context).edit().putString(KEY_INVOICES_JSON, arr.toString()).apply()
        } catch (t: Throwable) {
            android.util.Log.w("PreferencesManager", "Preferences serialization error: ${t.message}")
        }
    }

    fun loadInvoices(context: Context): List<com.example.data.model.PosInvoice> {
        val jsonStr = safeGetString(context, KEY_INVOICES_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<com.example.data.model.PosInvoice>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val itemsArr = obj.optJSONArray("items") ?: JSONArray()
                val itemsList = mutableListOf<com.example.data.model.ScrapLotItem>()
                for (j in 0 until itemsArr.length()) {
                    val itObj = itemsArr.getJSONObject(j)
                    itemsList.add(
                        com.example.data.model.ScrapLotItem(
                            id = itObj.getString("id"),
                            name = itObj.getString("name"),
                            unit = itObj.getString("unit"),
                            unitPricePkr = itObj.getDouble("unitPricePkr"),
                            quantity = itObj.getDouble("quantity"),
                            deductionPercent = itObj.optDouble("deductionPercent", 0.0),
                            notes = itObj.optString("notes", "")
                        )
                    )
                }
                val balDue = obj.optDouble("balanceDuePkr", 0.0).let { if (it.isFinite() && it >= 0.0) it else 0.0 }
                val prevKhata = obj.optDouble("previousKhataBalancePkr", 0.0).let { if (it.isFinite() && it >= 0.0) it else 0.0 }
                val totalKhata = obj.optDouble("totalKhataBalancePkr", balDue).let { if (it.isFinite() && it >= 0.0) it else balDue }
                list.add(
                    com.example.data.model.PosInvoice(
                        invoiceId = obj.getString("invoiceId"),
                        customerName = obj.getString("customerName"),
                        customerPhone = obj.getString("customerPhone"),
                        customerCity = obj.optString("customerCity", "Pakpattan"),
                        transactionType = obj.optString("transactionType", "Purchase (خریداری)"),
                        paymentStatus = obj.optString("paymentStatus", "Paid Cash (نقد ادا)"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        items = itemsList,
                        grossTotalPkr = obj.getDouble("grossTotalPkr"),
                        totalDeductionPkr = obj.getDouble("totalDeductionPkr"),
                        netPayablePkr = obj.getDouble("netPayablePkr"),
                        amountPaidPkr = obj.optDouble("amountPaidPkr", obj.getDouble("netPayablePkr")),
                        balanceDuePkr = balDue,
                        previousKhataBalancePkr = prevKhata,
                        totalKhataBalancePkr = totalKhata
                    )
                )
            }
            list
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun isAutoApplyCustomerLastRate(context: Context): Boolean {
        return safeGetBoolean(context, KEY_AUTO_APPLY_CUSTOMER_RATE, true)
    }

    fun setAutoApplyCustomerLastRate(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_AUTO_APPLY_CUSTOMER_RATE, enabled).apply()
    }

    fun saveCustomerLastRates(
        context: Context,
        records: List<com.example.data.model.CustomerItemRateRecord>
    ) {
        try {
            val arr = JSONArray()
            records.take(300).forEach { r ->
                val cleanCustomerKey = r.customerKey.trim().take(160)
                val cleanItemKey = r.itemKey.trim().take(160)
                val safeRate = com.example.util.InputSanitizer.safeFiniteDouble(r.lastRatePkr, fallback = 0.0, min = 0.0, max = 100_000_000.0)
                if (cleanCustomerKey.isNotBlank() && cleanItemKey.isNotBlank() && safeRate > 0.0) {
                    arr.put(
                        JSONObject().apply {
                            put("customerKey", cleanCustomerKey)
                            put("itemKey", cleanItemKey)
                            put("itemName", r.itemName.trim().take(140))
                            put("unit", r.unit.trim().ifBlank { "Piece" }.take(24))
                            put("lastRatePkr", safeRate)
                            put("lastDeductionPercent", com.example.util.InputSanitizer.safeFiniteDouble(r.lastDeductionPercent, fallback = 0.0, min = 0.0, max = 90.0))
                            put("lastQuantity", com.example.util.InputSanitizer.safeFiniteDouble(r.lastQuantity, fallback = 1.0, min = 0.1, max = 100_000.0))
                            put("updatedAt", r.updatedAt.coerceAtLeast(0L))
                        }
                    )
                }
            }
            getPrefs(context).edit().putString(KEY_CUSTOMER_LAST_RATES_JSON, arr.toString()).apply()
        } catch (_: Throwable) {}
    }

    fun loadCustomerLastRates(context: Context): List<com.example.data.model.CustomerItemRateRecord> {
        val raw = safeGetString(context, KEY_CUSTOMER_LAST_RATES_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<com.example.data.model.CustomerItemRateRecord>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val customerKey = obj.optString("customerKey", "").trim()
                val itemKey = obj.optString("itemKey", "").trim()
                val rate = obj.optDouble("lastRatePkr", 0.0)
                if (customerKey.isBlank() || itemKey.isBlank() || !rate.isFinite() || rate <= 0.0) continue
                list.add(
                    com.example.data.model.CustomerItemRateRecord(
                        customerKey = customerKey,
                        itemKey = itemKey,
                        itemName = obj.optString("itemName", itemKey).ifBlank { itemKey },
                        unit = obj.optString("unit", "Piece").ifBlank { "Piece" },
                        lastRatePkr = rate,
                        lastDeductionPercent = com.example.util.InputSanitizer.safeFiniteDouble(obj.optDouble("lastDeductionPercent", 0.0), fallback = 0.0, min = 0.0, max = 90.0),
                        lastQuantity = com.example.util.InputSanitizer.safeFiniteDouble(obj.optDouble("lastQuantity", 1.0), fallback = 1.0, min = 0.1, max = 100_000.0),
                        updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()).coerceAtLeast(0L)
                    )
                )
            }
            list
        } catch (_: Throwable) {
            emptyList()
        }
    }

    // --- Customer Saved Quotes / Khata Deal History ---
    private const val KEY_SAVED_QUOTES_JSON = "saved_quotes_khata_v1"

    fun saveSavedQuotes(context: Context, quotes: List<com.example.data.model.ScrapQuoteRecord>) {
        try {
            val arr = JSONArray()
            quotes.forEach { q ->
                val itemsArr = JSONArray()
                q.items.forEach { itm ->
                    itemsArr.put(
                        JSONObject().apply {
                            put("id", itm.id)
                            put("name", itm.name)
                            put("unit", itm.unit)
                            put("unitPricePkr", itm.unitPricePkr)
                            put("quantity", itm.quantity)
                            put("deductionPercent", itm.deductionPercent)
                        }
                    )
                }
                arr.put(
                    JSONObject().apply {
                        put("quoteId", q.quoteId)
                        put("customerName", q.customerName)
                        put("city", q.city)
                        put("timestamp", q.timestamp)
                        put("status", q.status)
                        put("items", itemsArr)
                        put("totalNetPkr", q.totalNetPkr)
                        put("notes", q.notes)
                    }
                )
            }
            getPrefs(context).edit().putString(KEY_SAVED_QUOTES_JSON, arr.toString()).apply()
        } catch (_: Throwable) {}
    }

    fun loadSavedQuotes(context: Context): List<com.example.data.model.ScrapQuoteRecord> {
        val raw = safeGetString(context, KEY_SAVED_QUOTES_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<com.example.data.model.ScrapQuoteRecord>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val itemsArr = obj.getJSONArray("items")
                val items = mutableListOf<com.example.data.model.ScrapLotItem>()
                for (j in 0 until itemsArr.length()) {
                    val iObj = itemsArr.getJSONObject(j)
                    items.add(
                        com.example.data.model.ScrapLotItem(
                            id = iObj.optString("id", java.util.UUID.randomUUID().toString()),
                            name = iObj.getString("name"),
                            unit = iObj.optString("unit", "Piece"),
                            unitPricePkr = iObj.getDouble("unitPricePkr"),
                            quantity = iObj.getDouble("quantity"),
                            deductionPercent = iObj.optDouble("deductionPercent", 0.0)
                        )
                    )
                }
                list.add(
                    com.example.data.model.ScrapQuoteRecord(
                        quoteId = obj.getString("quoteId"),
                        customerName = obj.optString("customerName", "My Scrap Lot"),
                        city = obj.optString("city", "Lahore"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        status = obj.optString("status", "Pending"),
                        items = items,
                        totalNetPkr = obj.optDouble("totalNetPkr", 0.0),
                        notes = obj.optString("notes", "")
                    )
                )
            }
            list
        } catch (_: Throwable) {
            emptyList()
        }
    }

    // --- App Settings & Customization ---
    private const val KEY_DARK_MODE = "app_dark_mode"
    private const val KEY_APP_LANGUAGE = "app_language"
    private const val KEY_DEFAULT_CITY = "default_mandi_city"
    private const val KEY_SHOW_URDU_SUBTITLES = "show_urdu_subtitles"
    private const val KEY_SHOW_PRICE_SPREAD = "show_price_spread"
    private const val KEY_COMPACT_NUMBERS = "compact_rate_numbers"
    private const val KEY_HIDE_IC_SEARCH_RATES = "hide_ic_search_rates"
    private const val KEY_SIMPLE_CUSTOMER_MODE = "simple_customer_mode"
    private const val KEY_PREFERRED_DEALER = "preferred_dealer_contact"
    private const val KEY_HAPTIC_FEEDBACK = "haptic_feedback_enabled"
    private const val KEY_PRICE_ALERTS = "price_alerts_enabled"
    private const val KEY_TEXT_SCALE_FACTOR = "app_text_scale_factor"
    private const val KEY_LAST_SEEN_CHANGELOG_VERSION_CODE = "last_seen_changelog_version_code"

    fun isDarkMode(context: Context): Boolean {
        return safeGetBoolean(context, KEY_DARK_MODE, false)
    }

    fun setDarkMode(context: Context, isDark: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_DARK_MODE, isDark).apply()
    }

    fun getAppLanguage(context: Context): String {
        return safeGetString(context, KEY_APP_LANGUAGE, "en") ?: "en"
    }

    fun setAppLanguage(context: Context, langCode: String) {
        getPrefs(context).edit().putString(KEY_APP_LANGUAGE, langCode).apply()
    }

    fun getDefaultCity(context: Context): String {
        return safeGetString(context, KEY_DEFAULT_CITY, "PAKPATTAN") ?: "PAKPATTAN"
    }

    fun setDefaultCity(context: Context, cityName: String) {
        getPrefs(context).edit().putString(KEY_DEFAULT_CITY, cityName).apply()
    }

    fun isShowUrduSubtitles(context: Context): Boolean {
        return safeGetBoolean(context, KEY_SHOW_URDU_SUBTITLES, true)
    }

    fun setShowUrduSubtitles(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_SHOW_URDU_SUBTITLES, enabled).apply()
    }

    fun isShowPriceSpread(context: Context): Boolean {
        return safeGetBoolean(context, KEY_SHOW_PRICE_SPREAD, true)
    }

    fun setShowPriceSpread(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_SHOW_PRICE_SPREAD, enabled).apply()
    }

    fun isCompactNumbers(context: Context): Boolean {
        return safeGetBoolean(context, KEY_COMPACT_NUMBERS, false)
    }

    fun setCompactNumbers(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_COMPACT_NUMBERS, enabled).apply()
    }

    fun isHideIcSearchRates(context: Context): Boolean {
        return safeGetBoolean(context, KEY_HIDE_IC_SEARCH_RATES, false)
    }

    fun setHideIcSearchRates(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_HIDE_IC_SEARCH_RATES, enabled).apply()
    }

    fun isSimpleCustomerMode(context: Context): Boolean {
        return safeGetBoolean(context, KEY_SIMPLE_CUSTOMER_MODE, true)
    }

    fun setSimpleCustomerMode(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_SIMPLE_CUSTOMER_MODE, enabled).apply()
    }

    fun getPreferredDealer(context: Context): String {
        return safeGetString(context, KEY_PREFERRED_DEALER, "MALIK_RIZWAN") ?: "MALIK_RIZWAN"
    }

    fun setPreferredDealer(context: Context, dealerKey: String) {
        getPrefs(context).edit().putString(KEY_PREFERRED_DEALER, dealerKey).apply()
    }

    fun isHapticFeedbackEnabled(context: Context): Boolean {
        return safeGetBoolean(context, KEY_HAPTIC_FEEDBACK, true)
    }

    fun getLastSeenChangelogVersionCode(context: Context): Int {
        return safeGetInt(context, KEY_LAST_SEEN_CHANGELOG_VERSION_CODE, -1)
    }

    fun setLastSeenChangelogVersionCode(context: Context, versionCode: Int) {
        getPrefs(context).edit().putInt(KEY_LAST_SEEN_CHANGELOG_VERSION_CODE, versionCode).apply()
    }

    fun setHapticFeedbackEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_HAPTIC_FEEDBACK, enabled).apply()
    }

    fun isPriceAlertsEnabled(context: Context): Boolean {
        return safeGetBoolean(context, KEY_PRICE_ALERTS, true)
    }

    fun setPriceAlertsEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_PRICE_ALERTS, enabled).apply()
    }

    private const val KEY_HAS_ASKED_NOTIF_PERM = "has_asked_notif_permission_v1"
    private const val KEY_LAST_NOTIF_AT = "last_notification_delivered_at"
    private const val KEY_LAST_NOTIF_ANNOUNCEMENT = "last_notified_announcement"
    private const val KEY_LAST_BG_SYNC_AT = "last_background_sync_at"
    private const val KEY_LAST_NOTIFIED_REMOTE_VER = "last_notified_remote_version_code"

    fun hasAskedNotificationPermission(context: Context): Boolean {
        return safeGetBoolean(context, KEY_HAS_ASKED_NOTIF_PERM, false)
    }

    fun setHasAskedNotificationPermission(context: Context, asked: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_HAS_ASKED_NOTIF_PERM, asked).apply()
    }

    fun getLastNotificationAt(context: Context): Long {
        return safeGetLong(context, KEY_LAST_NOTIF_AT, 0L).coerceAtLeast(0L)
    }

    fun setLastNotificationAt(context: Context, timestampMs: Long) {
        getPrefs(context).edit().putLong(KEY_LAST_NOTIF_AT, timestampMs.coerceAtLeast(0L)).apply()
    }

    fun getLastNotifiedAnnouncement(context: Context): String {
        return safeGetString(context, KEY_LAST_NOTIF_ANNOUNCEMENT, "") ?: ""
    }

    fun setLastNotifiedAnnouncement(context: Context, announcement: String) {
        getPrefs(context).edit().putString(KEY_LAST_NOTIF_ANNOUNCEMENT, announcement.trim()).apply()
    }

    fun getLastBackgroundSyncAt(context: Context): Long {
        return safeGetLong(context, KEY_LAST_BG_SYNC_AT, 0L).coerceAtLeast(0L)
    }

    fun setLastBackgroundSyncAt(context: Context, timestampMs: Long) {
        getPrefs(context).edit().putLong(KEY_LAST_BG_SYNC_AT, timestampMs.coerceAtLeast(0L)).apply()
    }

    fun getLastNotifiedRemoteVersionCode(context: Context): Int {
        return safeGetInt(context, KEY_LAST_NOTIFIED_REMOTE_VER, -1)
    }

    fun setLastNotifiedRemoteVersionCode(context: Context, versionCode: Int) {
        getPrefs(context).edit().putInt(KEY_LAST_NOTIFIED_REMOTE_VER, versionCode).apply()
    }

    private const val KEY_OPEN_IN_POS_BY_DEFAULT = "open_in_pos_by_default"
    private const val KEY_POS_FOCUS_MODE = "pos_focus_mode_v1"
    private const val KEY_DISPLAY_SCALE_FACTOR = "app_display_scale_factor"

    fun getTextScaleFactor(context: Context): Float {
        return safeGetFloat(context, KEY_TEXT_SCALE_FACTOR, 1.0f).coerceIn(0.85f, 1.55f)
    }

    fun setTextScaleFactor(context: Context, scaleFactor: Float) {
        getPrefs(context).edit().putFloat(KEY_TEXT_SCALE_FACTOR, scaleFactor.coerceIn(0.85f, 1.55f)).apply()
    }

    fun getDisplayScaleFactor(context: Context): Float {
        return safeGetFloat(context, KEY_DISPLAY_SCALE_FACTOR, 1.0f).coerceIn(0.80f, 1.30f)
    }

    fun setDisplayScaleFactor(context: Context, scaleFactor: Float) {
        getPrefs(context).edit().putFloat(KEY_DISPLAY_SCALE_FACTOR, scaleFactor.coerceIn(0.80f, 1.30f)).apply()
    }

    fun isOpenInPosByDefault(context: Context): Boolean {
        return safeGetBoolean(context, KEY_OPEN_IN_POS_BY_DEFAULT, false)
    }

    fun setOpenInPosByDefault(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_OPEN_IN_POS_BY_DEFAULT, enabled).apply()
    }

    fun isPosFocusMode(context: Context): Boolean {
        return safeGetBoolean(context, KEY_POS_FOCUS_MODE, false)
    }

    fun setPosFocusMode(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_POS_FOCUS_MODE, enabled).apply()
    }

    private const val KEY_DEVICE_UUID = "device_installation_uuid"

    @Synchronized
    fun getOrCreateDeviceId(context: Context): String {
        var id = safeGetString(context, KEY_DEVICE_UUID, null)
        if (id.isNullOrBlank() || id.length < 12) {
            id = "dev_" + java.util.UUID.randomUUID().toString().replace("-", "").take(16)
            runCatching { getPrefs(context).edit().putString(KEY_DEVICE_UUID, id).commit() }
        }
        return id
    }

    private const val KEY_REGISTERED_CUSTOMER_PHONE = "registered_customer_phone"
    private const val KEY_REGISTERED_CUSTOMER_NAME = "registered_customer_name"

    fun getRegisteredCustomerPhone(context: Context): String {
        return safeGetString(context, KEY_REGISTERED_CUSTOMER_PHONE, "") ?: ""
    }

    fun setRegisteredCustomerPhone(context: Context, phone: String) {
        getPrefs(context).edit().putString(KEY_REGISTERED_CUSTOMER_PHONE, phone.trim().take(40)).apply()
    }

    fun getRegisteredCustomerName(context: Context): String {
        return safeGetString(context, KEY_REGISTERED_CUSTOMER_NAME, "") ?: ""
    }

    fun setRegisteredCustomerName(context: Context, name: String) {
        getPrefs(context).edit().putString(KEY_REGISTERED_CUSTOMER_NAME, name.trim().take(120)).apply()
    }

    // --- Live Customer Insights Telemetry (Privacy-Safe Local Cache) ---
    private const val KEY_FIRST_SEEN_AT = "live_cust_first_seen_at_v1"
    private const val KEY_SESSION_COUNT = "live_cust_session_count_v1"
    private const val KEY_LAST_SEARCHED_IC = "live_cust_last_searched_ic_v1"
    private const val KEY_LAST_VIEWED_CATEGORY = "live_cust_last_viewed_category_v1"
    private const val KEY_QUOTES_COUNT = "live_cust_quotes_count_v1"
    private const val KEY_LAST_QUOTE_TOTAL_PKR = "live_cust_last_quote_total_pkr_v1"
    private const val KEY_LAST_QUOTE_RECORDED_AT = "live_cust_last_quote_recorded_at_v1"
    private const val KEY_DISMISSED_OFFER_SENT_AT = "live_cust_dismissed_offer_sent_at_v1"

    fun getOrCreateFirstSeenAt(context: Context): Long {
        val existing = safeGetLong(context, KEY_FIRST_SEEN_AT, 0L)
        if (existing > 0L) return existing
        val now = System.currentTimeMillis()
        runCatching { getPrefs(context).edit().putLong(KEY_FIRST_SEEN_AT, now).apply() }
        return now
    }

    fun getSessionCount(context: Context): Int {
        return safeGetInt(context, KEY_SESSION_COUNT, 1).coerceIn(1, 1_000_000)
    }

    fun incrementSessionCount(context: Context): Int {
        val next = (safeGetInt(context, KEY_SESSION_COUNT, 0) + 1).coerceIn(1, 1_000_000)
        runCatching { getPrefs(context).edit().putInt(KEY_SESSION_COUNT, next).apply() }
        getOrCreateFirstSeenAt(context)
        return next
    }

    fun getLastSearchedIc(context: Context): String {
        return safeGetString(context, KEY_LAST_SEARCHED_IC, "") ?: ""
    }

    fun setLastSearchedIc(context: Context, partCode: String) {
        val clean = cleanPrefText(partCode, 64)
        runCatching { getPrefs(context).edit().putString(KEY_LAST_SEARCHED_IC, clean).apply() }
    }

    fun getLastViewedCategory(context: Context): String {
        return safeGetString(context, KEY_LAST_VIEWED_CATEGORY, "") ?: ""
    }

    fun setLastViewedCategory(context: Context, categoryName: String) {
        val clean = cleanPrefText(categoryName, 60)
        runCatching { getPrefs(context).edit().putString(KEY_LAST_VIEWED_CATEGORY, clean).apply() }
    }

    fun getQuotesCount(context: Context): Int {
        return safeGetInt(context, KEY_QUOTES_COUNT, 0).coerceIn(0, 100_000)
    }

    fun getLastQuoteTotalPkr(context: Context): Double {
        val raw = safeGetString(context, KEY_LAST_QUOTE_TOTAL_PKR, "0.0")?.toDoubleOrNull() ?: 0.0
        return com.example.util.InputSanitizer.safeFiniteDouble(raw, fallback = 0.0, min = 0.0, max = 1_000_000_000.0)
    }

    fun recordQuoteActivity(context: Context, estimatedTotalPkr: Double): Int {
        val nextCount = (getQuotesCount(context) + 1).coerceIn(1, 100_000)
        val safeVal = com.example.util.InputSanitizer.safeFiniteDouble(estimatedTotalPkr, fallback = 0.0, min = 0.0, max = 1_000_000_000.0)
        val now = System.currentTimeMillis()
        runCatching {
            getPrefs(context).edit()
                .putInt(KEY_QUOTES_COUNT, nextCount)
                .putString(KEY_LAST_QUOTE_TOTAL_PKR, safeVal.toString())
                .putLong(KEY_LAST_QUOTE_RECORDED_AT, now)
                .apply()
        }
        return nextCount
    }

    fun recordEstimateOrShareActivity(
        context: Context,
        estimatedTotalPkr: Double,
        dedupeWindowMs: Long = 60_000L
    ): Int {
        val safeVal = com.example.util.InputSanitizer.safeFiniteDouble(estimatedTotalPkr, fallback = 0.0, min = 0.0, max = 1_000_000_000.0)
        if (safeVal <= 0.0) return getQuotesCount(context)
        val now = System.currentTimeMillis()
        val prevCount = getQuotesCount(context)
        val prevTotal = getLastQuoteTotalPkr(context)
        val lastAt = safeGetLong(context, KEY_LAST_QUOTE_RECORDED_AT, 0L)
        val isRecentSameLot = prevCount > 0 &&
            (now - lastAt) in 0L..dedupeWindowMs &&
            kotlin.math.abs(prevTotal - safeVal) < 1.0
        if (isRecentSameLot) {
            return prevCount
        }
        return recordQuoteActivity(context, safeVal)
    }

    fun getLastDismissedOfferSentAt(context: Context): Long {
        return safeGetLong(context, KEY_DISMISSED_OFFER_SENT_AT, 0L).coerceAtLeast(0L)
    }

    fun setLastDismissedOfferSentAt(context: Context, sentAt: Long) {
        runCatching {
            getPrefs(context).edit().putLong(KEY_DISMISSED_OFFER_SENT_AT, sentAt.coerceAtLeast(0L)).apply()
        }
    }

    private const val KEY_NOTIFIED_OFFER_SENT_AT = "last_notified_offer_sent_at_v1"

    fun getLastNotifiedOfferSentAt(context: Context): Long {
        return safeGetLong(context, KEY_NOTIFIED_OFFER_SENT_AT, 0L).coerceAtLeast(0L)
    }

    fun setLastNotifiedOfferSentAt(context: Context, sentAt: Long) {
        runCatching {
            getPrefs(context).edit().putLong(KEY_NOTIFIED_OFFER_SENT_AT, sentAt.coerceAtLeast(0L)).apply()
        }
    }

    // --- Feature 5: Customer Rate Alert Watchlist ---
    fun saveRateAlerts(context: Context, alerts: List<com.example.data.model.RateAlertRule>) {
        try {
            val arr = JSONArray()
            alerts.take(50).forEach { rule ->
                arr.put(
                    JSONObject().apply {
                        put("id", rule.id)
                        put("rateItemId", rule.rateItemId)
                        put("itemName", rule.itemName)
                        put("targetPricePkr", com.example.util.InputSanitizer.safeFiniteDouble(rule.targetPricePkr))
                        put("triggerWhenAbove", rule.triggerWhenAbove)
                        put("isActive", rule.isActive)
                        put("createdAt", rule.createdAt)
                        if (rule.lastTriggeredAt != null) put("lastTriggeredAt", rule.lastTriggeredAt)
                    }
                )
            }
            getPrefs(context).edit().putString(KEY_RATE_ALERTS_JSON, arr.toString()).apply()
        } catch (_: Exception) {}
    }

    fun loadRateAlerts(context: Context): List<com.example.data.model.RateAlertRule> {
        val raw = safeGetString(context, KEY_RATE_ALERTS_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<com.example.data.model.RateAlertRule>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id", "").trim()
                val rateItemId = obj.optString("rateItemId", "").trim()
                val itemName = obj.optString("itemName", "").trim()
                if (id.isBlank() || rateItemId.isBlank() || itemName.isBlank()) continue
                val target = obj.optDouble("targetPricePkr", 0.0)
                if (!target.isFinite() || target <= 0.0) continue
                list.add(
                    com.example.data.model.RateAlertRule(
                        id = id,
                        rateItemId = rateItemId,
                        itemName = itemName,
                        targetPricePkr = target,
                        triggerWhenAbove = obj.optBoolean("triggerWhenAbove", true),
                        isActive = obj.optBoolean("isActive", true),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()).coerceAtLeast(0L),
                        lastTriggeredAt = if (obj.has("lastTriggeredAt") && !obj.isNull("lastTriggeredAt")) obj.optLong("lastTriggeredAt") else null
                    )
                )
            }
            list
        } catch (_: Throwable) {
            emptyList()
        }
    }

    // --- Feature 4: Admin Dispatch & Bilty Tracker Cache ---
    fun saveDispatches(context: Context, list: List<com.example.data.model.DispatchBiltyRecord>) {
        try {
            val arr = JSONArray()
            list.take(80).forEach { d ->
                arr.put(
                    JSONObject().apply {
                        put("id", d.id)
                        put("lotCode", d.lotCode)
                        put("biltyNumber", d.biltyNumber)
                        put("transportAdda", d.transportAdda)
                        put("destinationCity", d.destinationCity)
                        put("recipientName", d.recipientName)
                        put("recipientPhone", d.recipientPhone)
                        put("bagCount", d.bagCount.coerceIn(0, 10_000))
                        put("weightKg", com.example.util.InputSanitizer.safeFiniteDouble(d.weightKg))
                        put("declaredValuePkr", com.example.util.InputSanitizer.safeFiniteDouble(d.declaredValuePkr))
                        put("status", d.status.name)
                        put("notes", d.notes)
                        put("timestamp", d.timestamp)
                    }
                )
            }
            getPrefs(context).edit().putString(KEY_DISPATCHES_JSON, arr.toString()).apply()
        } catch (_: Throwable) {}
    }

    fun loadDispatches(context: Context): List<com.example.data.model.DispatchBiltyRecord> {
        val raw = safeGetString(context, KEY_DISPATCHES_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<com.example.data.model.DispatchBiltyRecord>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id", "").trim()
                val lotCode = obj.optString("lotCode", "").trim()
                if (id.isBlank() || lotCode.isBlank()) continue
                val status = runCatching {
                    com.example.data.model.DispatchStatus.valueOf(obj.optString("status", "PACKED"))
                }.getOrDefault(com.example.data.model.DispatchStatus.PACKED)
                list.add(
                    com.example.data.model.DispatchBiltyRecord(
                        id = id,
                        lotCode = lotCode,
                        biltyNumber = obj.optString("biltyNumber", ""),
                        transportAdda = obj.optString("transportAdda", ""),
                        destinationCity = obj.optString("destinationCity", "Lahore").ifBlank { "Lahore" },
                        recipientName = obj.optString("recipientName", ""),
                        recipientPhone = obj.optString("recipientPhone", ""),
                        bagCount = obj.optInt("bagCount", 1).coerceIn(0, 10_000),
                        weightKg = com.example.util.InputSanitizer.safeFiniteDouble(obj.optDouble("weightKg", 0.0)),
                        declaredValuePkr = com.example.util.InputSanitizer.safeFiniteDouble(obj.optDouble("declaredValuePkr", 0.0)),
                        status = status,
                        notes = obj.optString("notes", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()).coerceAtLeast(0L)
                    )
                )
            }
            list
        } catch (_: Throwable) {
            emptyList()
        }
    }

    // --- Feature 6: Admin Profit Ledger Cache ---
    fun saveProfitEntries(context: Context, list: List<com.example.data.model.ProfitLedgerEntry>) {
        try {
            val arr = JSONArray()
            list.take(100).forEach { p ->
                arr.put(
                    JSONObject().apply {
                        put("id", p.id)
                        put("title", p.title)
                        put("category", p.category)
                        put("entryType", p.entryType.name)
                        put("amountPkr", com.example.util.InputSanitizer.safeFiniteDouble(p.amountPkr))
                        put("notes", p.notes)
                        put("timestamp", p.timestamp)
                    }
                )
            }
            getPrefs(context).edit().putString(KEY_PROFIT_ENTRIES_JSON, arr.toString()).apply()
        } catch (_: Throwable) {}
    }

    fun loadProfitEntries(context: Context): List<com.example.data.model.ProfitLedgerEntry> {
        val raw = safeGetString(context, KEY_PROFIT_ENTRIES_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<com.example.data.model.ProfitLedgerEntry>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id", "").trim()
                val title = obj.optString("title", "").trim()
                if (id.isBlank() || title.isBlank()) continue
                val type = runCatching {
                    com.example.data.model.ProfitEntryType.valueOf(obj.optString("entryType", "EXPENSE"))
                }.getOrDefault(com.example.data.model.ProfitEntryType.EXPENSE)
                list.add(
                    com.example.data.model.ProfitLedgerEntry(
                        id = id,
                        title = title,
                        category = obj.optString("category", "General").ifBlank { "General" },
                        entryType = type,
                        amountPkr = com.example.util.InputSanitizer.safeFiniteDouble(obj.optDouble("amountPkr", 0.0)),
                        notes = obj.optString("notes", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()).coerceAtLeast(0L)
                    )
                )
            }
            list
        } catch (_: Throwable) {
            emptyList()
        }
    }

    // --- Remote App Release Config Cache (Live Update Detection) ---
    private const val KEY_REMOTE_LATEST_VERSION_CODE = "remote_latest_version_code"
    private const val KEY_REMOTE_LATEST_VERSION_NAME = "remote_latest_version_name"
    private const val KEY_REMOTE_UPDATE_MESSAGE = "remote_update_message"
    private const val KEY_REMOTE_UPDATE_URL = "remote_update_download_url"
    private const val KEY_REMOTE_FORCE_UPDATE = "remote_is_force_update"
    private const val KEY_REMOTE_HIDE_IC_SEARCH_RATES_FOR_CUSTOMERS = "remote_hide_ic_search_rates_for_customers"
    private const val KEY_DISMISSED_REMOTE_VERSION_CODE = "dismissed_remote_version_code"

    fun isHideIcSearchRatesForCustomers(context: Context): Boolean {
        return safeGetBoolean(context, KEY_REMOTE_HIDE_IC_SEARCH_RATES_FOR_CUSTOMERS, true)
    }

    fun setHideIcSearchRatesForCustomers(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_REMOTE_HIDE_IC_SEARCH_RATES_FOR_CUSTOMERS, enabled).apply()
    }

    fun saveRemoteReleaseConfig(
        context: Context,
        config: com.example.data.model.RemoteAppReleaseConfig
    ) {
        getPrefs(context).edit()
            .putInt(KEY_REMOTE_LATEST_VERSION_CODE, config.latestVersionCode)
            .putString(KEY_REMOTE_LATEST_VERSION_NAME, config.latestVersionName)
            .putString(KEY_REMOTE_UPDATE_MESSAGE, config.updateMessage)
            .putString(KEY_REMOTE_UPDATE_URL, com.example.data.model.AppReleaseCatalog.sanitizeHttpsUpdateUrl(config.updateDownloadUrl))
            .putBoolean(KEY_REMOTE_FORCE_UPDATE, config.isForceUpdate)
            .putBoolean(KEY_REMOTE_HIDE_IC_SEARCH_RATES_FOR_CUSTOMERS, config.hideIcSearchRatesForCustomers)
            .apply()
    }

    fun loadRemoteReleaseConfig(context: Context): com.example.data.model.RemoteAppReleaseConfig {
        val hideIcForCustomers = isHideIcSearchRatesForCustomers(context)
        val code = safeGetInt(context, KEY_REMOTE_LATEST_VERSION_CODE, com.example.BuildConfig.VERSION_CODE)
            .coerceAtLeast(1)
        if (code <= com.example.BuildConfig.VERSION_CODE) {
            clearRemoteReleaseConfig(context)
            return com.example.data.model.RemoteAppReleaseConfig(
                hideIcSearchRatesForCustomers = hideIcForCustomers
            )
        }
        val name = safeGetString(context, KEY_REMOTE_LATEST_VERSION_NAME, com.example.BuildConfig.VERSION_NAME)
            ?.ifBlank { com.example.BuildConfig.VERSION_NAME }
            ?: com.example.BuildConfig.VERSION_NAME
        val msg = safeGetString(context, KEY_REMOTE_UPDATE_MESSAGE, "") ?: ""
        val url = com.example.data.model.AppReleaseCatalog.sanitizeHttpsUpdateUrl(
            safeGetString(context, KEY_REMOTE_UPDATE_URL, "") ?: ""
        )
        val force = safeGetBoolean(context, KEY_REMOTE_FORCE_UPDATE, false)
        return com.example.data.model.RemoteAppReleaseConfig(
            latestVersionCode = code,
            latestVersionName = name,
            updateMessage = msg,
            updateDownloadUrl = url,
            isForceUpdate = force,
            hideIcSearchRatesForCustomers = hideIcForCustomers
        )
    }

    fun clearRemoteReleaseConfig(context: Context) {
        runCatching {
            getPrefs(context).edit()
                .remove(KEY_REMOTE_LATEST_VERSION_CODE)
                .remove(KEY_REMOTE_LATEST_VERSION_NAME)
                .remove(KEY_REMOTE_UPDATE_MESSAGE)
                .remove(KEY_REMOTE_UPDATE_URL)
                .remove(KEY_REMOTE_FORCE_UPDATE)
                .apply()
        }
    }

    fun getDismissedRemoteVersionCode(context: Context): Int {
        return safeGetInt(context, KEY_DISMISSED_REMOTE_VERSION_CODE, -1)
    }

    fun setDismissedRemoteVersionCode(context: Context, versionCode: Int) {
        getPrefs(context).edit().putInt(KEY_DISMISSED_REMOTE_VERSION_CODE, versionCode).apply()
    }

    // --- Live Macro Market Cache (USD/PKR & XAU/USD Gold) + Real Daily Snapshots ---
    private const val KEY_MACRO_USD_PKR = "macro_usd_pkr_latest"
    private const val KEY_MACRO_USD_PKR_PREV = "macro_usd_pkr_prev"
    private const val KEY_MACRO_GOLD_OZ_USD = "macro_gold_oz_usd_latest"
    private const val KEY_MACRO_GOLD_OZ_USD_PREV = "macro_gold_oz_usd_prev"
    private const val KEY_MACRO_FETCHED_AT = "macro_fetched_at_millis"
    private const val KEY_DAILY_RATE_SNAPSHOTS = "daily_rate_history_snapshots_v1"

    fun saveMacroMarketQuote(
        context: Context,
        usdPkrRate: Double?,
        prevUsdPkrRate: Double?,
        goldOzUsd: Double?,
        prevGoldOzUsd: Double?,
        fetchedAtMillis: Long
    ) {
        runCatching {
            getPrefs(context).edit().apply {
                if (usdPkrRate != null && usdPkrRate.isFinite() && usdPkrRate > 0.0) {
                    putString(KEY_MACRO_USD_PKR, usdPkrRate.toString())
                }
                if (prevUsdPkrRate != null && prevUsdPkrRate.isFinite() && prevUsdPkrRate > 0.0) {
                    putString(KEY_MACRO_USD_PKR_PREV, prevUsdPkrRate.toString())
                }
                if (goldOzUsd != null && goldOzUsd.isFinite() && goldOzUsd > 0.0) {
                    putString(KEY_MACRO_GOLD_OZ_USD, goldOzUsd.toString())
                }
                if (prevGoldOzUsd != null && prevGoldOzUsd.isFinite() && prevGoldOzUsd > 0.0) {
                    putString(KEY_MACRO_GOLD_OZ_USD_PREV, prevGoldOzUsd.toString())
                }
                putLong(KEY_MACRO_FETCHED_AT, fetchedAtMillis)
                apply()
            }
        }
    }

    fun loadMacroMarketQuote(
        context: Context,
        fallbackGoldTolaPkr: Double = 400_000.0
    ): com.example.data.model.MacroMarketQuote {
        val usd = safeGetString(context, KEY_MACRO_USD_PKR, null)?.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
        val prevUsd = safeGetString(context, KEY_MACRO_USD_PKR_PREV, null)?.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
        val gold = safeGetString(context, KEY_MACRO_GOLD_OZ_USD, null)?.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
        val prevGold = safeGetString(context, KEY_MACRO_GOLD_OZ_USD_PREV, null)?.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
        val fetchedAt = safeGetLong(context, KEY_MACRO_FETCHED_AT, 0L)
        return com.example.data.model.MacroMarketQuote(
            usdPkrRate = usd,
            prevUsdPkrRate = prevUsd,
            goldOzUsd = gold,
            prevGoldOzUsd = prevGold,
            fallbackGoldTolaPkr = fallbackGoldTolaPkr,
            fetchedAtMillis = fetchedAt,
            isLiveOnline = false,
            statusNote = if (fetchedAt > 0L) "Cached" else "Baseline"
        )
    }

    fun saveDailyRateHistorySnapshot(
        context: Context,
        snapshot: com.example.data.model.DailyRateHistorySnapshot
    ) {
        try {
            val existing = loadDailyRateHistorySnapshots(context).toMutableList()
            val idx = existing.indexOfFirst { it.dateKey == snapshot.dateKey }
            if (idx >= 0) {
                existing[idx] = snapshot
            } else {
                existing.add(snapshot)
            }
            val sorted = existing.sortedBy { it.dateKey }.takeLast(30)
            val arr = JSONArray()
            sorted.forEach { s ->
                arr.put(
                    JSONObject().apply {
                        put("dateKey", s.dateKey)
                        put("timestampMillis", s.timestampMillis)
                        put("mobileBoardsAvgPkr", s.mobileBoardsAvgPkr)
                        put("overallAvgPkr", s.overallAvgPkr)
                        put("goldTolaPkr", s.goldTolaPkr)
                    }
                )
            }
            getPrefs(context).edit().putString(KEY_DAILY_RATE_SNAPSHOTS, arr.toString()).apply()
        } catch (_: Throwable) {}
    }

    fun loadDailyRateHistorySnapshots(context: Context): List<com.example.data.model.DailyRateHistorySnapshot> {
        val raw = safeGetString(context, KEY_DAILY_RATE_SNAPSHOTS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<com.example.data.model.DailyRateHistorySnapshot>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val dateKey = obj.optString("dateKey", "").trim()
                if (dateKey.isBlank()) continue
                list.add(
                    com.example.data.model.DailyRateHistorySnapshot(
                        dateKey = dateKey,
                        timestampMillis = obj.optLong("timestampMillis", 0L).coerceAtLeast(0L),
                        mobileBoardsAvgPkr = com.example.util.InputSanitizer.safeFiniteDouble(obj.optDouble("mobileBoardsAvgPkr", 0.0)),
                        overallAvgPkr = com.example.util.InputSanitizer.safeFiniteDouble(obj.optDouble("overallAvgPkr", 0.0)),
                        goldTolaPkr = com.example.util.InputSanitizer.safeFiniteDouble(obj.optDouble("goldTolaPkr", 400_000.0))
                    )
                )
            }
            list.sortedBy { it.dateKey }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    // --- Customer Personal Loyalty Volume Tracker ---
    private const val KEY_PERSONAL_TRADE_VOLUME_PKR = "personal_customer_trade_volume_pkr_v1"

    fun getPersonalTradeVolumePkr(context: Context): Double {
        val raw = safeGetString(context, KEY_PERSONAL_TRADE_VOLUME_PKR, "0.0")?.toDoubleOrNull() ?: 0.0
        return com.example.util.InputSanitizer.safeFiniteDouble(raw, fallback = 0.0, min = 0.0, max = 1_000_000_000.0)
    }

    fun addPersonalTradeVolumePkr(context: Context, deltaPkr: Double): Double {
        val safeDelta = com.example.util.InputSanitizer.safeFiniteDouble(deltaPkr, fallback = 0.0, min = 0.0, max = 100_000_000.0)
        val current = getPersonalTradeVolumePkr(context)
        val next = (current + safeDelta).coerceIn(0.0, 1_000_000_000.0)
        runCatching { getPrefs(context).edit().putString(KEY_PERSONAL_TRADE_VOLUME_PKR, next.toString()).apply() }
        return next
    }

    // --- Learned Online IC Specifications Cache (persisted across app launches) ---
    private const val KEY_LEARNED_IC_CHIPS_JSON = "learned_online_ic_chips_v1"

    private fun cleanPrefText(raw: String, maxLen: Int): String {
        return raw.replace(Regex("[\\u0000-\\u001F\\u007F]+"), " ").trim().take(maxLen)
    }

    fun saveLearnedIcChip(context: Context, chip: com.example.data.model.DecodedIcChip) {
        val part = cleanPrefText(chip.partNumber, 64).replace(" ", "").uppercase()
        if (part.isBlank()) return
        val existing = loadLearnedIcChips(context).toMutableList()
        existing.removeAll { it.partNumber.equals(part, ignoreCase = true) }
        existing.add(0, chip.copy(partNumber = part))
        saveLearnedIcChips(context, existing)
    }

    fun saveLearnedIcChips(context: Context, chips: List<com.example.data.model.DecodedIcChip>) {
        try {
            val arr = JSONArray()
            chips.take(500).forEach { chip ->
                val cleanPart = cleanPrefText(chip.partNumber, 64).replace(" ", "").uppercase()
                if (cleanPart.isBlank()) return@forEach
                arr.put(
                    JSONObject().apply {
                        put("partNumber", cleanPart)
                        put("manufacturer", cleanPrefText(chip.manufacturer, 100))
                        put("chipType", cleanPrefText(chip.chipType, 120))
                        put("romCapacity", cleanPrefText(chip.romCapacity, 64))
                        put("ramCapacity", cleanPrefText(chip.ramCapacity, 64))
                        put("bgaPackage", cleanPrefText(chip.bgaPackage, 64))
                        put("scrapValuePkr", com.example.util.InputSanitizer.safeFiniteDouble(chip.scrapValuePkr, fallback = 0.0, min = 0.0))
                        put("scrapRangePkr", cleanPrefText(chip.scrapRangePkr, 100))
                        put("scrapGrade", cleanPrefText(chip.scrapGrade, 80))
                        put("typicalPhones", cleanPrefText(chip.typicalPhones, 300))
                        put("description", cleanPrefText(chip.description, 800))
                        put("pinCount", chip.pinCount.coerceIn(0, 5000))
                        put("deviceCategory", cleanPrefText(chip.deviceCategory, 64))
                        put("generationEra", cleanPrefText(chip.generationEra, 64))
                        put("busSpeed", cleanPrefText(chip.busSpeed, 80))
                        put("operatingVoltage", cleanPrefText(chip.operatingVoltage, 80))
                        put("isCloudResult", chip.isCloudResult)
                    }
                )
            }
            getPrefs(context).edit().putString(KEY_LEARNED_IC_CHIPS_JSON, arr.toString()).commit()
        } catch (_: Throwable) {}
    }

    fun loadLearnedIcChips(context: Context): List<com.example.data.model.DecodedIcChip> {
        val raw = safeGetString(context, KEY_LEARNED_IC_CHIPS_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<com.example.data.model.DecodedIcChip>()
            for (i in 0 until arr.length().coerceAtMost(500)) {
                val obj = arr.optJSONObject(i) ?: continue
                val part = cleanPrefText(obj.optString("partNumber", ""), 64).replace(" ", "").uppercase()
                if (part.isBlank()) continue
                list.add(
                    com.example.data.model.DecodedIcChip(
                        partNumber = part,
                        manufacturer = cleanPrefText(obj.optString("manufacturer", "Semiconductor"), 100).ifBlank { "Semiconductor" },
                        chipType = cleanPrefText(obj.optString("chipType", "Mobile Memory IC"), 120).ifBlank { "Mobile Memory IC" },
                        romCapacity = cleanPrefText(obj.optString("romCapacity", "N/A"), 64).ifBlank { "N/A" },
                        ramCapacity = cleanPrefText(obj.optString("ramCapacity", "N/A"), 64).ifBlank { "N/A" },
                        bgaPackage = cleanPrefText(obj.optString("bgaPackage", "BGA-254"), 64).ifBlank { "BGA-254" },
                        scrapValuePkr = com.example.util.InputSanitizer.safeFiniteDouble(obj.optDouble("scrapValuePkr", 0.0), fallback = 0.0, min = 0.0),
                        scrapRangePkr = cleanPrefText(obj.optString("scrapRangePkr", "Market Rate"), 100),
                        scrapGrade = cleanPrefText(obj.optString("scrapGrade", "Grade A"), 80),
                        typicalPhones = cleanPrefText(obj.optString("typicalPhones", "Mobile Motherboard IC"), 300),
                        description = cleanPrefText(obj.optString("description", ""), 800),
                        pinCount = obj.optInt("pinCount", 254).coerceIn(0, 5000),
                        deviceCategory = cleanPrefText(obj.optString("deviceCategory", "Mobile Phone"), 64),
                        generationEra = cleanPrefText(obj.optString("generationEra", "Standard (32GB-64GB)"), 64),
                        busSpeed = cleanPrefText(obj.optString("busSpeed", "High Speed Bus"), 80),
                        operatingVoltage = cleanPrefText(obj.optString("operatingVoltage", "VCC: 2.95V - 3.3V / VCCQ: 1.2V - 1.8V"), 80),
                        isCloudResult = obj.optBoolean("isCloudResult", true)
                    )
                )
            }
            list
        } catch (_: Throwable) {
            emptyList()
        }
    }

    // --- Quick Access Bubble & Home Screen Widget Preferences ---
    private const val KEY_QUICK_BUBBLE_NOTIF_ENABLED = "quick_bubble_notif_enabled_v1"
    private const val KEY_IN_APP_FLOATING_BUBBLE_ENABLED = "in_app_floating_bubble_enabled_v1"
    private const val KEY_LAST_WIDGET_IC_CODE = "last_widget_ic_code_v1"
    private const val KEY_LAST_WIDGET_IC_SUMMARY = "last_widget_ic_summary_v1"
    private const val KEY_LAST_WIDGET_IC_PRICE = "last_widget_ic_price_v1"
    private const val KEY_LAST_WIDGET_IC_UPDATED_AT = "last_widget_ic_updated_at_v1"

    data class WidgetIcSnapshot(
        val code: String,
        val summary: String,
        val pricePkr: Double,
        val updatedAtMillis: Long
    )

    fun isQuickBubbleNotifEnabled(context: Context): Boolean {
        return safeGetBoolean(context, KEY_QUICK_BUBBLE_NOTIF_ENABLED, false)
    }

    fun setQuickBubbleNotifEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_QUICK_BUBBLE_NOTIF_ENABLED, enabled).apply()
    }

    fun isInAppFloatingBubbleEnabled(context: Context): Boolean {
        return safeGetBoolean(context, KEY_IN_APP_FLOATING_BUBBLE_ENABLED, true)
    }

    fun setInAppFloatingBubbleEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_IN_APP_FLOATING_BUBBLE_ENABLED, enabled).apply()
    }

    fun saveLastWidgetIcResult(
        context: Context,
        code: String,
        summary: String,
        pricePkr: Double
    ) {
        val cleanCode = cleanPrefText(code, 64).replace(" ", "").uppercase()
        if (cleanCode.isBlank()) return
        val cleanSummary = cleanPrefText(summary, 140)
        val safePrice = com.example.util.InputSanitizer.safeFiniteDouble(pricePkr, fallback = 0.0, min = 0.0)
        runCatching {
            getPrefs(context).edit()
                .putString(KEY_LAST_WIDGET_IC_CODE, cleanCode)
                .putString(KEY_LAST_WIDGET_IC_SUMMARY, cleanSummary)
                .putString(KEY_LAST_WIDGET_IC_PRICE, safePrice.toString())
                .putLong(KEY_LAST_WIDGET_IC_UPDATED_AT, System.currentTimeMillis())
                .apply()
        }
    }

    fun loadLastWidgetIcResult(context: Context): WidgetIcSnapshot? {
        val code = safeGetString(context, KEY_LAST_WIDGET_IC_CODE, null)?.trim()
        if (code.isNullOrBlank()) return null
        val summary = safeGetString(context, KEY_LAST_WIDGET_IC_SUMMARY, "") ?: ""
        val price = safeGetString(context, KEY_LAST_WIDGET_IC_PRICE, "0.0")?.toDoubleOrNull() ?: 0.0
        val updatedAt = safeGetLong(context, KEY_LAST_WIDGET_IC_UPDATED_AT, 0L).coerceAtLeast(0L)
        return WidgetIcSnapshot(
            code = code,
            summary = summary,
            pricePkr = com.example.util.InputSanitizer.safeFiniteDouble(price, fallback = 0.0, min = 0.0),
            updatedAtMillis = updatedAt
        )
    }

    // --- Admin Stealth Customer Margin & Offline Metals Settings (No API / No Billing) ---
    private const val KEY_ADMIN_STEALTH_ENABLED = "admin_stealth_customer_mode_v1"
    private const val KEY_ADMIN_STEALTH_MARGIN_PCT = "admin_stealth_margin_percent_v1"
    private const val KEY_ADMIN_COPPER_RATE_KG = "admin_offline_copper_rate_kg_v1"

    fun isStealthModeEnabled(context: Context): Boolean {
        return safeGetBoolean(context, KEY_ADMIN_STEALTH_ENABLED, false)
    }

    fun setStealthModeEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_ADMIN_STEALTH_ENABLED, enabled).apply()
    }

    fun getStealthMarginPercent(context: Context): Double {
        val raw = safeGetString(context, KEY_ADMIN_STEALTH_MARGIN_PCT, "12.0")?.toDoubleOrNull() ?: 12.0
        return com.example.util.AdminMandiToolsEngine.sanitizeMarginPercent(raw)
    }

    fun setStealthMarginPercent(context: Context, percent: Double) {
        val clean = com.example.util.AdminMandiToolsEngine.sanitizeMarginPercent(percent)
        getPrefs(context).edit().putString(KEY_ADMIN_STEALTH_MARGIN_PCT, clean.toString()).apply()
    }

    fun getOfflineCopperRateKg(context: Context): Double {
        val raw = safeGetString(context, KEY_ADMIN_COPPER_RATE_KG, "2400.0")?.toDoubleOrNull() ?: 2400.0
        return com.example.util.InputSanitizer.safeFiniteDouble(raw, fallback = 2400.0, min = 200.0, max = 50_000.0)
    }

    fun setOfflineCopperRateKg(context: Context, ratePerKgPkr: Double) {
        val clean = com.example.util.InputSanitizer.safeFiniteDouble(ratePerKgPkr, fallback = 2400.0, min = 200.0, max = 50_000.0)
        getPrefs(context).edit().putString(KEY_ADMIN_COPPER_RATE_KG, clean.toString()).apply()
    }

    private const val KEY_WA_BUBBLE_AUTO_SPEAK = "wa_bubble_auto_speak_v1"

    fun isWhatsAppBubbleAutoSpeak(context: Context): Boolean {
        return safeGetBoolean(context, KEY_WA_BUBBLE_AUTO_SPEAK, false)
    }

    fun setWhatsAppBubbleAutoSpeak(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_WA_BUBBLE_AUTO_SPEAK, enabled).apply()
    }

    // =========================================================================
    // EARBUD VOICE GB STEALTH SETTINGS (100% FREE, ZERO API, ADMIN CONFIGURABLE)
    // =========================================================================
    private const val KEY_EARBUD_WAKE_ENABLED = "earbud_wake_word_enabled_v1"
    private const val KEY_EARBUD_WAKE_WORD = "earbud_wake_word_value_v1"
    private const val KEY_EARBUD_STRICT_PREFIX = "earbud_strict_prefix_v1"
    private const val KEY_EARBUD_SILENT_FAIL = "earbud_silent_on_fail_v1"
    private const val KEY_EARBUD_VOLUME_TRIGGER = "earbud_volume_trigger_v1"
    private const val KEY_EARBUD_POCKET_BLACK = "earbud_pocket_black_v1"
    private const val KEY_EARBUD_ULTRA_SHORT = "earbud_ultra_short_v1"
    private const val KEY_EARBUD_ONLY_SAFETY = "earbud_only_safety_v1"
    private const val KEY_EARBUD_AUTO_LOOP = "earbud_auto_loop_v1"

    fun isEarbudWakeWordEnabled(context: Context): Boolean =
        safeGetBoolean(context, KEY_EARBUD_WAKE_ENABLED, true)

    fun setEarbudWakeWordEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_EARBUD_WAKE_ENABLED, enabled).apply()
    }

    fun getEarbudWakeWord(context: Context): String {
        val raw = safeGetString(context, KEY_EARBUD_WAKE_WORD, "check").orEmpty()
        return raw.trim().lowercase(java.util.Locale.ROOT).ifBlank { "check" }.take(20)
    }

    fun setEarbudWakeWord(context: Context, word: String) {
        val clean = word.trim().lowercase(java.util.Locale.ROOT).replace(Regex("[^a-z0-9]"), "").ifBlank { "check" }.take(20)
        getPrefs(context).edit().putString(KEY_EARBUD_WAKE_WORD, clean).apply()
    }

    fun isEarbudStrictPrefixEnabled(context: Context): Boolean =
        safeGetBoolean(context, KEY_EARBUD_STRICT_PREFIX, true)

    fun setEarbudStrictPrefixEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_EARBUD_STRICT_PREFIX, enabled).apply()
    }

    fun isEarbudSilentOnFailEnabled(context: Context): Boolean =
        safeGetBoolean(context, KEY_EARBUD_SILENT_FAIL, true)

    fun setEarbudSilentOnFailEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_EARBUD_SILENT_FAIL, enabled).apply()
    }

    fun isEarbudVolumeTriggerEnabled(context: Context): Boolean =
        safeGetBoolean(context, KEY_EARBUD_VOLUME_TRIGGER, true)

    fun setEarbudVolumeTriggerEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_EARBUD_VOLUME_TRIGGER, enabled).apply()
    }

    fun isEarbudPocketBlackEnabled(context: Context): Boolean =
        safeGetBoolean(context, KEY_EARBUD_POCKET_BLACK, true)

    fun setEarbudPocketBlackEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_EARBUD_POCKET_BLACK, enabled).apply()
    }

    fun isEarbudUltraShortWhisperEnabled(context: Context): Boolean =
        safeGetBoolean(context, KEY_EARBUD_ULTRA_SHORT, true)

    fun setEarbudUltraShortWhisperEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_EARBUD_ULTRA_SHORT, enabled).apply()
    }

    fun isEarbudOnlySafetyEnabled(context: Context): Boolean =
        safeGetBoolean(context, KEY_EARBUD_ONLY_SAFETY, false)

    fun setEarbudOnlySafetyEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_EARBUD_ONLY_SAFETY, enabled).apply()
    }

    fun isEarbudAutoLoopEnabled(context: Context): Boolean =
        safeGetBoolean(context, KEY_EARBUD_AUTO_LOOP, true)

    fun setEarbudAutoLoopEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_EARBUD_AUTO_LOOP, enabled).apply()
    }
}
