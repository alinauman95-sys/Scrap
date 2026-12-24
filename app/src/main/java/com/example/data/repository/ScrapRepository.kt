package com.example.data.repository

import com.example.data.model.MandiCity
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapRateItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object ScrapRepository {

    private val repoIoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    const val DEALER_NAME = "Malik Mobile IC Scrap Dealers"
    const val DEALER_OWNER_1 = "Ali Malik"
    const val DEALER_PHONE_1 = "03014243420"
    const val DEALER_WHATSAPP_1 = "923014243420"

    const val DEALER_OWNER_2 = "Ali Shan"
    const val DEALER_PHONE_2 = "03057377774"
    const val DEALER_WHATSAPP_2 = "923057377774"

    const val DEALER_OWNER_3 = "Malik Rizwan"
    const val DEALER_PHONE_3 = "03096990628"
    const val DEALER_WHATSAPP_3 = "923096990628"

    const val DEALER_LOCATION = "Near Bank Alfalah Islamic, Eid Gah Road, Pakpattan"
    const val DEALER_SPECIALTY = "Wholesale Mobile Dead Boards, ICs & Scrap Lots"

    private val baseRates: List<ScrapRateItem>
        get() = MandiRateCatalog.officialRates

    // Dynamic reactive business properties (editable by Admin)
    val dealerName = MutableStateFlow(DEALER_NAME)
    val dealerOwner1 = MutableStateFlow(DEALER_OWNER_1)
    val dealerPhone1 = MutableStateFlow(DEALER_PHONE_1)
    val dealerWhatsapp1 = MutableStateFlow(DEALER_WHATSAPP_1)
    val dealerOwner2 = MutableStateFlow(DEALER_OWNER_2)
    val dealerPhone2 = MutableStateFlow(DEALER_PHONE_2)
    val dealerWhatsapp2 = MutableStateFlow(DEALER_WHATSAPP_2)
    val dealerOwner3 = MutableStateFlow(DEALER_OWNER_3)
    val dealerPhone3 = MutableStateFlow(DEALER_PHONE_3)
    val dealerWhatsapp3 = MutableStateFlow(DEALER_WHATSAPP_3)
    private const val DEFAULT_ANNOUNCEMENT = "Today Pakpattan Mandi Rate Update: EMCP, 3ic, 2ic, Computer, RAM, SSD & Scrap IC rates updated! Call Ali Malik for bulk lot locking."

    val dealerLocation = MutableStateFlow(DEALER_LOCATION)
    val dealerSpecialty = MutableStateFlow(DEALER_SPECIALTY)
    val announcementText = MutableStateFlow(DEFAULT_ANNOUNCEMENT)
    val isAnnouncementEnabled = MutableStateFlow(true)
    val remoteReleaseConfig = MutableStateFlow(com.example.data.model.RemoteAppReleaseConfig())

    private val defaultCityMultipliers: Map<MandiCity, Double> = mapOf(
        MandiCity.PAKPATTAN to 1.0,
        MandiCity.LAHORE to 1.0,
        MandiCity.KARACHI to 1.02,
        MandiCity.GUJRANWALA to 1.01,
        MandiCity.RAWALPINDI to 0.98,
        MandiCity.FAISALABAD to 0.99,
        MandiCity.MULTAN to 0.97,
        MandiCity.PESHAWAR to 0.96
    )

    val cityMultipliers = MutableStateFlow<Map<MandiCity, Double>>(defaultCityMultipliers)

    private val _rates = MutableStateFlow(baseRates)
    val rates: StateFlow<List<ScrapRateItem>> = _rates.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(setOf("rate_emcp_128g", "rate_emcp_64g", "rate_3ic_128g", "rate_iphone"))
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    fun baseRatesSnapshot(): List<ScrapRateItem> = baseRates

    fun isNewCatalogPayload(items: List<ScrapRateItem>): Boolean {
        val officialIds = MandiRateCatalog.officialIds
        val matchedCount = items.count { it.id in officialIds }
        return matchedCount >= 50
    }

    fun init(context: android.content.Context) {
        initLocal(context)
        initCloudSync(context)
    }

    fun initLocal(context: android.content.Context) {
        // Load custom business profile
        dealerName.value = PreferencesManager.getShopName(context)
        dealerOwner1.value = PreferencesManager.getOwner1Name(context)
        dealerPhone1.value = PreferencesManager.getOwner1Phone(context)
        dealerWhatsapp1.value = PreferencesManager.getOwner1Whatsapp(context)
        dealerOwner2.value = PreferencesManager.getOwner2Name(context)
        dealerPhone2.value = PreferencesManager.getOwner2Phone(context)
        dealerWhatsapp2.value = PreferencesManager.getOwner2Whatsapp(context)
        dealerOwner3.value = PreferencesManager.getOwner3Name(context)
        dealerPhone3.value = PreferencesManager.getOwner3Phone(context)
        dealerWhatsapp3.value = PreferencesManager.getOwner3Whatsapp(context)
        dealerLocation.value = PreferencesManager.getShopLocation(context)
        dealerSpecialty.value = PreferencesManager.getShopSpecialty(context)
        announcementText.value = PreferencesManager.getAnnouncementText(context)
        isAnnouncementEnabled.value = PreferencesManager.isAnnouncementEnabled(context)
        remoteReleaseConfig.value = PreferencesManager.loadRemoteReleaseConfig(context)

        // Load custom rates if saved (strictly validate against 82-item catalog schema)
        val savedRates = PreferencesManager.loadCustomRates(context)
        if (savedRates != null && savedRates.isNotEmpty() && isNewCatalogPayload(savedRates)) {
            _rates.value = savedRates
        } else {
            PreferencesManager.clearCustomRates(context)
            _rates.value = baseRates
        }

        // Load city multipliers
        val savedMultipliers = PreferencesManager.loadCityMultipliers(context)
        if (savedMultipliers != null) {
            val updated = defaultCityMultipliers.toMutableMap()
            savedMultipliers.forEach { (cityName, mult) ->
                try {
                    val city = MandiCity.valueOf(cityName)
                    updated[city] = mult
                } catch (_: Exception) {}
            }
            cityMultipliers.value = updated
        }
    }

    fun initCloudSync(context: android.content.Context) {
        try {
            FirestoreRateSyncManager.init(context)
            FirestoreIcRepository.init(context)
        } catch (_: Throwable) {}
    }

    @Volatile
    private var hasReceivedCloudRatesOnce = false

    @Volatile
    private var hasReceivedCloudProfileOnce = false

    @Synchronized
    fun mergeCloudRates(cloudItems: List<ScrapRateItem>, context: android.content.Context?) {
        if (!isNewCatalogPayload(cloudItems)) return
        val orderMap = MandiRateCatalog.officialOrder
        val sanitized = cloudItems.map { item ->
            val safePrice = com.example.util.InputSanitizer.safeFiniteDouble(item.pricePkr, fallback = 0.0, min = 0.0)
            val safeLow = com.example.util.InputSanitizer.safeFiniteDouble(item.lowRangePkr, fallback = safePrice, min = 0.0)
            val safeHigh = com.example.util.InputSanitizer.safeFiniteDouble(item.highRangePkr, fallback = safePrice, min = safeLow)
            val safeChange = com.example.util.InputSanitizer.safeFiniteDouble(
                item.changePkr,
                fallback = 0.0,
                min = -10_000_000.0,
                max = 10_000_000.0
            )
            item.copy(
                pricePkr = safePrice,
                lowRangePkr = safeLow,
                highRangePkr = safeHigh,
                changePkr = safeChange
            )
        }
        val sorted = sanitized.sortedWith(
            compareBy<ScrapRateItem> { orderMap[it.id] ?: Int.MAX_VALUE }
        )
        val previousMap = _rates.value.associateBy { it.id }
        val shouldCheckDiff = context != null && (hasReceivedCloudRatesOnce || PreferencesManager.hasSavedCustomRates(context))
        val changedItems = if (shouldCheckDiff) {
            sorted.mapNotNull { newItem ->
                val old = previousMap[newItem.id]
                if (old != null && kotlin.math.abs(newItem.pricePkr - old.pricePkr) >= 1.0) {
                    newItem.name to (newItem.pricePkr - old.pricePkr)
                } else {
                    null
                }
            }
        } else {
            emptyList()
        }
        hasReceivedCloudRatesOnce = true
        _rates.value = sorted
        if (context != null) {
            val appCtx = context.applicationContext
            repoIoScope.launch {
                PreferencesManager.saveCustomRates(appCtx, sorted)
            }
            if (changedItems.isNotEmpty()) {
                com.example.util.RateAlertNotifier.notifyRateMovements(appCtx, changedItems)
            }
        }
    }

    fun mergeCloudProfile(
        context: android.content.Context?,
        name: String,
        o1Name: String,
        o1Phone: String,
        o1Wa: String,
        o2Name: String,
        o2Phone: String,
        o2Wa: String,
        location: String,
        specialty: String,
        announcement: String,
        annEnabled: Boolean,
        o3Name: String = dealerOwner3.value,
        o3Phone: String = dealerPhone3.value,
        o3Wa: String = dealerWhatsapp3.value
    ) {
        val prevAnnouncement = announcementText.value
        val lastNotified = context?.let { PreferencesManager.getLastNotifiedAnnouncement(it) }.orEmpty()
        val announcementUpdated = annEnabled &&
            announcement.isNotBlank() &&
            announcement.trim() != DEFAULT_ANNOUNCEMENT &&
            (
                (hasReceivedCloudProfileOnce && announcement != prevAnnouncement) ||
                    (context != null && announcement.trim() != lastNotified)
                )
        hasReceivedCloudProfileOnce = true

        dealerName.value = name
        dealerOwner1.value = o1Name
        dealerPhone1.value = o1Phone
        dealerWhatsapp1.value = o1Wa
        dealerOwner2.value = o2Name
        dealerPhone2.value = o2Phone
        dealerWhatsapp2.value = o2Wa
        dealerOwner3.value = o3Name
        dealerPhone3.value = o3Phone
        dealerWhatsapp3.value = o3Wa
        dealerLocation.value = location
        dealerSpecialty.value = specialty
        announcementText.value = announcement
        isAnnouncementEnabled.value = annEnabled

        if (context != null) {
            PreferencesManager.setShopName(context, name)
            PreferencesManager.setOwner1Name(context, o1Name)
            PreferencesManager.setOwner1Phone(context, o1Phone)
            PreferencesManager.setOwner1Whatsapp(context, o1Wa)
            PreferencesManager.setOwner2Name(context, o2Name)
            PreferencesManager.setOwner2Phone(context, o2Phone)
            PreferencesManager.setOwner2Whatsapp(context, o2Wa)
            PreferencesManager.setOwner3Name(context, o3Name)
            PreferencesManager.setOwner3Phone(context, o3Phone)
            PreferencesManager.setOwner3Whatsapp(context, o3Wa)
            PreferencesManager.setShopLocation(context, location)
            PreferencesManager.setShopSpecialty(context, specialty)
            PreferencesManager.setAnnouncementText(context, announcement)
            PreferencesManager.setAnnouncementEnabled(context, annEnabled)
            if (announcementUpdated) {
                PreferencesManager.setLastNotifiedAnnouncement(context, announcement)
                com.example.util.RateAlertNotifier.notifyAdminBroadcast(context, announcement)
            }
        }
    }

    fun mergeRemoteReleaseConfig(
        context: android.content.Context?,
        config: com.example.data.model.RemoteAppReleaseConfig?
    ) {
        if (config == null) {
            val preservedHide = if (context != null) {
                PreferencesManager.isHideIcSearchRatesForCustomers(context)
            } else {
                remoteReleaseConfig.value.hideIcSearchRatesForCustomers
            }
            val defaultConfig = com.example.data.model.RemoteAppReleaseConfig(
                hideIcSearchRatesForCustomers = preservedHide
            )
            remoteReleaseConfig.value = defaultConfig
            if (context != null) {
                PreferencesManager.clearRemoteReleaseConfig(context)
            }
            return
        }
        val clean = config.copy(
            latestVersionCode = config.latestVersionCode.coerceIn(1, 100_000),
            latestVersionName = config.latestVersionName.trim().ifBlank { com.example.BuildConfig.VERSION_NAME }.take(32),
            updateMessage = config.updateMessage.trim().take(600),
            updateDownloadUrl = com.example.data.model.AppReleaseCatalog.sanitizeHttpsUpdateUrl(config.updateDownloadUrl)
        )
        remoteReleaseConfig.value = clean
        if (context != null) {
            PreferencesManager.saveRemoteReleaseConfig(context, clean)
        }
    }

    @Synchronized
    fun mergeCloudMultipliers(context: android.content.Context?, multipliers: Map<MandiCity, Double>) {
        val updated = defaultCityMultipliers.toMutableMap()
        multipliers.forEach { (city, value) ->
            updated[city] = com.example.util.InputSanitizer.safeFiniteDouble(
                value,
                fallback = defaultCityMultipliers[city] ?: 1.0,
                min = 0.5,
                max = 2.0
            )
        }
        cityMultipliers.value = updated
        if (context != null) {
            val stringMap = updated.mapKeys { it.key.name }
            PreferencesManager.saveCityMultipliers(context, stringMap)
        }
    }

    fun updateBusinessProfile(
        context: android.content.Context,
        name: String,
        o1Name: String,
        o1Phone: String,
        o1Wa: String,
        o2Name: String,
        o2Phone: String,
        o2Wa: String,
        location: String,
        specialty: String,
        announcement: String,
        annEnabled: Boolean,
        o3Name: String = DEALER_OWNER_3,
        o3Phone: String = DEALER_PHONE_3,
        o3Wa: String = DEALER_WHATSAPP_3
    ) {
        val safeWa1 = com.example.util.InputSanitizer.normalizeWhatsAppNumber(o1Wa, DEALER_WHATSAPP_1)
        val safeWa2 = com.example.util.InputSanitizer.normalizeWhatsAppNumber(o2Wa, DEALER_WHATSAPP_2)
        val safeWa3 = com.example.util.InputSanitizer.normalizeWhatsAppNumber(o3Wa, DEALER_WHATSAPP_3)
        dealerName.value = name.trim().ifBlank { DEALER_NAME }
        dealerOwner1.value = o1Name.trim()
        dealerPhone1.value = o1Phone.trim()
        dealerWhatsapp1.value = safeWa1
        dealerOwner2.value = o2Name.trim()
        dealerPhone2.value = o2Phone.trim()
        dealerWhatsapp2.value = safeWa2
        dealerOwner3.value = o3Name.trim()
        dealerPhone3.value = o3Phone.trim()
        dealerWhatsapp3.value = safeWa3
        dealerLocation.value = location.trim().ifBlank { DEALER_LOCATION }
        dealerSpecialty.value = specialty.trim()
        announcementText.value = announcement.trim()
        isAnnouncementEnabled.value = annEnabled

        PreferencesManager.setShopName(context, dealerName.value)
        PreferencesManager.setOwner1Name(context, dealerOwner1.value)
        PreferencesManager.setOwner1Phone(context, dealerPhone1.value)
        PreferencesManager.setOwner1Whatsapp(context, safeWa1)
        PreferencesManager.setOwner2Name(context, dealerOwner2.value)
        PreferencesManager.setOwner2Phone(context, dealerPhone2.value)
        PreferencesManager.setOwner2Whatsapp(context, safeWa2)
        PreferencesManager.setOwner3Name(context, dealerOwner3.value)
        PreferencesManager.setOwner3Phone(context, dealerPhone3.value)
        PreferencesManager.setOwner3Whatsapp(context, safeWa3)
        PreferencesManager.setShopLocation(context, dealerLocation.value)
        PreferencesManager.setShopSpecialty(context, dealerSpecialty.value)
        PreferencesManager.setAnnouncementText(context, announcementText.value)
        PreferencesManager.setAnnouncementEnabled(context, annEnabled)

        try {
            FirestoreRateSyncManager.pushProfileToCloud(
                name = dealerName.value,
                o1Name = dealerOwner1.value,
                o1Phone = dealerPhone1.value,
                o1Wa = safeWa1,
                o2Name = dealerOwner2.value,
                o2Phone = dealerPhone2.value,
                o2Wa = safeWa2,
                location = dealerLocation.value,
                specialty = dealerSpecialty.value,
                announcement = announcementText.value,
                annEnabled = annEnabled,
                o3Name = dealerOwner3.value,
                o3Phone = dealerPhone3.value,
                o3Wa = safeWa3
            )
        } catch (_: Exception) {}
    }

    fun toggleFavorite(id: String) {
        val current = _favorites.value.toMutableSet()
        if (current.contains(id)) {
            current.remove(id)
        } else {
            current.add(id)
        }
        _favorites.value = current
    }

    fun updateItemRate(
        id: String,
        newPrice: Double,
        newChange: Double,
        newLow: Double,
        newHigh: Double
    ) {
        updateItemRate(null, id, newPrice, newChange, newLow, newHigh)
    }

    @Synchronized
    fun updateItemRate(
        context: android.content.Context?,
        id: String,
        newPrice: Double,
        newChange: Double,
        newLow: Double,
        newHigh: Double,
        newHotDemand: Boolean? = null,
        newFeatured: Boolean? = null,
        newGrade: String? = null,
        newDesc: String? = null,
        newUrduName: String? = null,
        newName: String? = null,
        newCategory: ScrapCategory? = null,
        newUnit: String? = null
    ) {
        val current = _rates.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index >= 0) {
            val existing = current[index]
            val safePrice = com.example.util.InputSanitizer.safeFiniteDouble(newPrice, fallback = existing.pricePkr, min = 0.0)
            val safeChange = com.example.util.InputSanitizer.safeFiniteDouble(newChange, fallback = existing.changePkr, min = -10_000_000.0, max = 10_000_000.0)
            val safeLow = com.example.util.InputSanitizer.safeFiniteDouble(newLow, fallback = existing.lowRangePkr, min = 0.0)
            val safeHigh = com.example.util.InputSanitizer.safeFiniteDouble(newHigh, fallback = existing.highRangePkr, min = safeLow)
            val updated = existing.copy(
                name = newName ?: existing.name,
                urduName = newUrduName ?: existing.urduName,
                category = newCategory ?: existing.category,
                pricePkr = safePrice,
                unit = newUnit ?: existing.unit,
                changePkr = safeChange,
                lowRangePkr = safeLow,
                highRangePkr = safeHigh,
                purityOrGrade = newGrade ?: existing.purityOrGrade,
                description = newDesc ?: existing.description,
                isHotDemand = newHotDemand ?: existing.isHotDemand,
                isFeatured = newFeatured ?: existing.isFeatured
            )
            current[index] = updated
            _rates.value = current
            if (context != null) {
                val appCtx = context.applicationContext
                repoIoScope.launch {
                    PreferencesManager.saveCustomRates(appCtx, current)
                    MarketSignalEngine.recordDailySnapshotIfAvailable(appCtx, current)
                }
            }
            try {
                FirestoreRateSyncManager.pushRateItemToCloud(updated)
            } catch (_: Exception) {}
        }
    }

    fun addNewItemRate(item: ScrapRateItem) {
        addNewItemRate(null, item)
    }

    @Synchronized
    fun addNewItemRate(context: android.content.Context?, item: ScrapRateItem) {
        val safePrice = com.example.util.InputSanitizer.safeFiniteDouble(item.pricePkr, fallback = 0.0, min = 0.0)
        val safeChange = com.example.util.InputSanitizer.safeFiniteDouble(item.changePkr, fallback = 0.0, min = -10_000_000.0, max = 10_000_000.0)
        val safeLow = com.example.util.InputSanitizer.safeFiniteDouble(item.lowRangePkr, fallback = safePrice, min = 0.0)
        val safeHigh = com.example.util.InputSanitizer.safeFiniteDouble(item.highRangePkr, fallback = safePrice, min = safeLow)
        val sanitized = item.copy(
            id = com.example.util.InputSanitizer.sanitizeDocId(item.id, fallback = "rate_custom_${System.currentTimeMillis()}"),
            pricePkr = safePrice,
            changePkr = safeChange,
            lowRangePkr = safeLow,
            highRangePkr = safeHigh
        )
        val current = _rates.value.toMutableList()
        current.add(0, sanitized)
        _rates.value = current
        if (context != null) {
            PreferencesManager.saveCustomRates(context.applicationContext ?: context, current)
        }
        try {
            FirestoreRateSyncManager.pushRateItemToCloud(sanitized)
        } catch (_: Exception) {}
    }

    @Synchronized
    fun deleteItemRate(context: android.content.Context?, id: String) {
        val current = _rates.value.toMutableList()
        current.removeAll { it.id == id }
        _rates.value = current
        if (context != null) {
            PreferencesManager.saveCustomRates(context.applicationContext ?: context, current)
        }
        try {
            FirestoreRateSyncManager.deleteRateItemFromCloud(id)
        } catch (_: Exception) {}
    }

    fun batchAdjustRates(
        context: android.content.Context?,
        category: ScrapCategory?,
        percentageChange: Double,
        fixedPkrChange: Double
    ) {
        val safePct = com.example.util.InputSanitizer.safeFiniteDouble(percentageChange, fallback = 0.0, min = -90.0, max = 500.0)
        val safeFixed = com.example.util.InputSanitizer.safeFiniteDouble(fixedPkrChange, fallback = 0.0, min = -1_000_000.0, max = 1_000_000.0)
        val current = _rates.value.toMutableList()
        val factor = 1.0 + (safePct / 100.0)
        for (i in current.indices) {
            val item = current[i]
            if (category == null || category == ScrapCategory.ALL || item.category == category) {
                val newPrice = Math.max(1.0, Math.round((item.pricePkr * factor + safeFixed) * 10.0) / 10.0)
                val newLow = Math.max(1.0, Math.round((item.lowRangePkr * factor + safeFixed) * 10.0) / 10.0)
                val newHigh = Math.max(newLow, Math.round((item.highRangePkr * factor + safeFixed) * 10.0) / 10.0)
                val newChange = Math.round((newPrice - item.pricePkr) * 10.0) / 10.0
                current[i] = item.copy(
                    pricePkr = newPrice,
                    lowRangePkr = newLow,
                    highRangePkr = newHigh,
                    changePkr = newChange
                )
            }
        }
        _rates.value = current
        if (context != null) {
            val appCtx = context.applicationContext
            repoIoScope.launch {
                PreferencesManager.saveCustomRates(appCtx, current)
                MarketSignalEngine.recordDailySnapshotIfAvailable(appCtx, current)
            }
        }
        try {
            FirestoreRateSyncManager.pushBatchRatesToCloud(current)
        } catch (_: Exception) {}
    }

    /**
     * Bulk updates individual item prices edited together from the 1-page Admin Quick Rate Sheet.
     * Recomputes daily changePkr and proportionally scales low/high market spread bounds.
     */
    fun bulkUpdateRates(
        context: android.content.Context?,
        priceUpdates: Map<String, Double>
    ): Int {
        if (priceUpdates.isEmpty()) return 0
        val current = _rates.value.toMutableList()
        val changedItems = mutableListOf<ScrapRateItem>()

        for (i in current.indices) {
            val item = current[i]
            val rawNew = priceUpdates[item.id] ?: continue
            if (!rawNew.isFinite() || rawNew <= 0.0) continue

            val clamped = com.example.util.InputSanitizer.safeFiniteDouble(
                value = rawNew,
                fallback = item.pricePkr,
                min = 1.0,
                max = 100_000_000.0
            )
            val newPrice = Math.round(clamped * 10.0) / 10.0
            if (kotlin.math.abs(newPrice - item.pricePkr) < 0.05) continue

            val ratio = if (item.pricePkr > 0.0) newPrice / item.pricePkr else 1.0
            val scaledLow = Math.max(1.0, Math.round(item.lowRangePkr * ratio * 10.0) / 10.0)
                .coerceAtMost(newPrice)
            val scaledHigh = Math.max(newPrice, Math.round(item.highRangePkr * ratio * 10.0) / 10.0)
            val newChange = Math.round((newPrice - item.pricePkr) * 10.0) / 10.0

            val updated = item.copy(
                pricePkr = newPrice,
                changePkr = newChange,
                lowRangePkr = scaledLow,
                highRangePkr = scaledHigh
            )
            current[i] = updated
            changedItems.add(updated)
        }

        if (changedItems.isEmpty()) return 0

        _rates.value = current
        if (context != null) {
            val appCtx = context.applicationContext
            repoIoScope.launch {
                PreferencesManager.saveCustomRates(appCtx, current)
                MarketSignalEngine.recordDailySnapshotIfAvailable(appCtx, current)
            }
        }
        try {
            FirestoreRateSyncManager.pushBatchRatesToCloud(changedItems)
        } catch (_: Exception) {}
        return changedItems.size
    }

    fun updateCityMultiplier(context: android.content.Context?, city: MandiCity, multiplier: Double) {
        val safeMult = com.example.util.InputSanitizer.safeFiniteDouble(multiplier, fallback = 1.0, min = 0.5, max = 2.0)
        val current = cityMultipliers.value.toMutableMap()
        current[city] = safeMult
        cityMultipliers.value = current
        if (context != null) {
            val stringMap = current.mapKeys { it.key.name }
            PreferencesManager.saveCityMultipliers(context, stringMap)
        }
        try {
            FirestoreRateSyncManager.pushCityMultipliersToCloud(current)
        } catch (_: Exception) {}
    }

    fun resetToDefaultRates(context: android.content.Context? = null) {
        _rates.value = baseRates
        cityMultipliers.value = defaultCityMultipliers
        if (context != null) {
            PreferencesManager.clearCustomRates(context)
        }
        try {
            FirestoreRateSyncManager.replaceAllRatesInCloud(baseRates)
        } catch (_: Exception) {}
    }

    fun getRatesForCity(city: MandiCity): List<ScrapRateItem> {
        val mult = cityMultipliers.value[city] ?: 1.0
        return _rates.value.map { item ->
            val adjustedPrice = (item.pricePkr * mult).let { Math.round(it * 10.0) / 10.0 }
            val adjustedLow = (item.lowRangePkr * mult).let { Math.round(it * 10.0) / 10.0 }
            val adjustedHigh = (item.highRangePkr * mult).let { Math.round(it * 10.0) / 10.0 }
            item.copy(
                pricePkr = adjustedPrice,
                lowRangePkr = adjustedLow,
                highRangePkr = adjustedHigh
            )
        }
    }

    fun isAuthorizedAdminEmail(email: String?): Boolean {
        return UserDataRepository.isBootstrappedAdminEmail(email)
    }
}
