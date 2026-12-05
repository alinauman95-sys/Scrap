package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.auth.signOutFromGoogle
import com.example.data.model.AppLanguage
import com.example.data.model.AppReleaseCatalog
import com.example.data.model.BoardLotGradingSummary
import com.example.data.model.Customer
import com.example.data.model.CustomerLoyaltyEngine
import com.example.data.model.CustomerLoyaltyStatus
import com.example.data.model.DecodedIcChip
import com.example.data.model.DispatchBiltyRecord
import com.example.data.model.DispatchStatus
import com.example.data.model.LoyaltyTier
import com.example.data.model.MacroMarketQuote
import com.example.data.model.MandiCity
import com.example.data.model.MarketForecastSignal
import com.example.data.model.MarketOutlookLevel
import com.example.data.model.PosInvoice
import com.example.data.model.PreferredDealer
import com.example.data.model.ProfitEntryType
import com.example.data.model.ProfitLedgerEntry
import com.example.data.model.RateAlertRule
import com.example.data.model.RemoteAppReleaseConfig
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapLotItem
import com.example.data.model.ScrapQuoteRecord
import com.example.data.model.ScrapRateItem
import com.example.data.model.TriggeredRateAlert
import com.example.util.AppInviteHelper
import com.example.util.InputSanitizer
import com.example.util.ParsedVoiceLotItem
import com.example.util.RateAlertNotifier
import com.example.worker.RateSyncWorkScheduler
import com.example.data.repository.AdminUserDoc
import com.example.data.repository.CustomerAnalyticsManager
import com.example.data.repository.FirestoreDailyRatesRepository
import com.example.data.repository.FirestoreIcRepository
import com.example.data.repository.FirestoreRateSyncManager
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.IcFirestoreSearchResult
import com.example.data.repository.MarketSignalEngine
import com.example.data.repository.PreferencesManager
import com.example.data.repository.ScrapRepository
import com.example.data.repository.UserDataRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class AppTab(val title: String, val urduTitle: String) {
    RATES("Scrap Rates", "ریٹس بورڈ"),
    FIRESTORE_RATES("Live Cloud Rates", "لائیو کلاؤڈ ریٹس"),
    TRENDS("30D Trends", "ریٹس ٹرینڈز"),
    IC_CHECKER("IC Checker", "آئی سی چیکر"),
    CALCULATOR("Lot Calculator", "حساب کتاب"),
    MALIK_IC("Malik IC Details", "ملک آئی سی"),
    GUIDE("IC Pinout Guide", "رہنما گائیڈ"),
    ADMIN_PANEL("Admin Customization", "ایڈمن سیٹنگز")
}

enum class RateSortOrder {
    DEFAULT,
    PRICE_HIGH_LOW,
    PRICE_LOW_HIGH,
    BIGGEST_GAIN
}

sealed class OnlineIcSearchState {
    data object Idle : OnlineIcSearchState()
    data class Searching(val query: String) : OnlineIcSearchState()
    data class Found(
        val query: String,
        val chip: DecodedIcChip,
        val sourceLabel: String,
        val savedToDatabase: Boolean
    ) : OnlineIcSearchState()
    data class NotFound(val query: String) : OnlineIcSearchState()
    data class Error(val query: String, val message: String) : OnlineIcSearchState()
}

class ScrapViewModel : ViewModel() {

    private var userDataRepository: UserDataRepository? = null
    private var appContextRef: Context? = null
    private var activeCloudUid: String? = null
    private var customersSyncJob: Job? = null
    private var invoicesSyncJob: Job? = null
    private var icHistorySyncJob: Job? = null
    private var partnerAdminsSyncJob: Job? = null
    private var dispatchesSyncJob: Job? = null
    private var profitEntriesSyncJob: Job? = null
    private var adminCheckJob: Job? = null
    private var pendingAdminAction: (() -> Unit)? = null

    private val startupExceptionHandler = CoroutineExceptionHandler { _, throwable ->
        android.util.Log.e("ScrapViewModel", "Handled background coroutine error", throwable)
    }

    private fun currentFirebaseUser(): FirebaseUser? =
        runCatching { Firebase.auth.currentUser }.getOrNull()

    // Active Navigation
    private val _currentTab = MutableStateFlow(AppTab.RATES)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _trendSelectedCategory = MutableStateFlow(ScrapCategory.MOBILES)
    val trendSelectedCategory: StateFlow<ScrapCategory> = _trendSelectedCategory.asStateFlow()

    fun setTab(tab: AppTab) {
        if (tab == AppTab.ADMIN_PANEL && !_isAdminMode.value) {
            requestAdminAccess {
                _currentTab.value = AppTab.ADMIN_PANEL
            }
            return
        }
        _currentTab.value = tab
    }

    fun navigateToTrends(category: ScrapCategory = ScrapCategory.MOBILES) {
        _trendSelectedCategory.value = category
        _currentTab.value = AppTab.TRENDS
    }

    fun navigateToAdminPanel() {
        if (_isAdminMode.value) {
            _currentTab.value = AppTab.ADMIN_PANEL
        } else {
            requestAdminAccess {
                _currentTab.value = AppTab.ADMIN_PANEL
            }
        }
    }

    // Rates Screen Filters
    private val _selectedCity = MutableStateFlow(MandiCity.LAHORE)
    val selectedCity: StateFlow<MandiCity> = _selectedCity.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ScrapCategory.ALL)
    val selectedCategory: StateFlow<ScrapCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(RateSortOrder.DEFAULT)
    val sortOrder: StateFlow<RateSortOrder> = _sortOrder.asStateFlow()

    private val _onlyFavorites = MutableStateFlow(false)
    val onlyFavorites: StateFlow<Boolean> = _onlyFavorites.asStateFlow()

    fun setCity(city: MandiCity) {
        _selectedCity.value = city
        appContextRef?.let {
            evaluatePriceAlerts(it)
            recordAppLaunch(it)
        }
    }

    fun setDefaultCity(city: MandiCity, context: Context) {
        _selectedCity.value = city
        PreferencesManager.setDefaultCity(context, city.name)
        syncUserProfileMetadata(context)
        recordAppLaunch(context)
    }

    // --- App Language & Settings Customization ---
    private val _appLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val _isUrdu = MutableStateFlow(false)
    val isUrdu: StateFlow<Boolean> = _isUrdu.asStateFlow()

    private val _showSettingsSheet = MutableStateFlow(false)
    val showSettingsSheet: StateFlow<Boolean> = _showSettingsSheet.asStateFlow()

    private val _showWhatsNewBanner = MutableStateFlow(false)
    val showWhatsNewBanner: StateFlow<Boolean> = _showWhatsNewBanner.asStateFlow()

    private val _showChangelogDialog = MutableStateFlow(false)
    val showChangelogDialog: StateFlow<Boolean> = _showChangelogDialog.asStateFlow()

    val remoteReleaseConfig: StateFlow<RemoteAppReleaseConfig> = ScrapRepository.remoteReleaseConfig

    private val _showRemoteUpdateBanner = MutableStateFlow(false)
    val showRemoteUpdateBanner: StateFlow<Boolean> = _showRemoteUpdateBanner.asStateFlow()

    private val _showRemoteUpdateDialog = MutableStateFlow(false)
    val showRemoteUpdateDialog: StateFlow<Boolean> = _showRemoteUpdateDialog.asStateFlow()

    // Leading Board Rate Direction Advisor (Gold + USD/PKR + Catalog Momentum)
    private val _macroQuote = MutableStateFlow(MacroMarketQuote())
    private val _marketSignal = MutableStateFlow(
        MarketSignalEngine.computeSignal(ScrapRepository.rates.value, _macroQuote.value)
    )
    val marketSignal: StateFlow<MarketForecastSignal> = _marketSignal.asStateFlow()

    private val _isRefreshingMarketSignal = MutableStateFlow(false)
    val isRefreshingMarketSignal: StateFlow<Boolean> = _isRefreshingMarketSignal.asStateFlow()

    fun recomputeMarketSignal(context: Context? = appContextRef) {
        val snapshots = if (context != null) {
            PreferencesManager.loadDailyRateHistorySnapshots(context.applicationContext)
        } else {
            emptyList()
        }
        _marketSignal.value = MarketSignalEngine.computeSignal(
            rates = ScrapRepository.rates.value,
            macroQuote = _macroQuote.value,
            snapshots = snapshots
        )
    }

    fun refreshLiveMacroSignals(context: Context, forceNetwork: Boolean = false) {
        val appCtx = context.applicationContext
        val goldFallback = ScrapRepository.rates.value
            .firstOrNull { it.id == "rate_other_gold" }?.pricePkr ?: 400_000.0

        val cached = PreferencesManager.loadMacroMarketQuote(appCtx, goldFallback)
        if (_macroQuote.value.fetchedAtMillis == 0L && cached.fetchedAtMillis > 0L) {
            _macroQuote.value = cached
            recomputeMarketSignal(appCtx)
        }

        val isRobolectric = android.os.Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
        val cacheAgeMs = System.currentTimeMillis() - cached.fetchedAtMillis
        val shouldFetch = !isRobolectric && (forceNetwork || cached.fetchedAtMillis == 0L || cacheAgeMs > 2 * 60 * 60 * 1000L)
        if (!shouldFetch || _isRefreshingMarketSignal.value) return

        viewModelScope.launch {
            _isRefreshingMarketSignal.value = true
            try {
                val live = MarketSignalEngine.fetchLiveMacroMarketQuote(appCtx, goldFallback)
                _macroQuote.value = live
                recomputeMarketSignal(appCtx)
            } finally {
                _isRefreshingMarketSignal.value = false
            }
        }
    }

    fun publishAdminMarketSignal(
        context: Context,
        outlook: MarketOutlookLevel,
        customReason: String
    ) {
        if (!_isAdminMode.value) return
        val reasonTrimmed = customReason.trim().take(240)
        val header = when (outlook) {
            MarketOutlookLevel.STRONG_UP -> "📈 MARKET SIGNAL (${outlook.shortBadge}): ریٹس بڑھنے کا امکان"
            MarketOutlookLevel.SLIGHT_UP -> "📈 MARKET SIGNAL (${outlook.shortBadge}): ہلکی تیزی"
            MarketOutlookLevel.STABLE -> "⚖️ MARKET SIGNAL (${outlook.shortBadge}): ریٹس مستحکم"
            MarketOutlookLevel.SLIGHT_DOWN -> "📉 MARKET SIGNAL (${outlook.shortBadge}): ہلکا مندا دباؤ"
            MarketOutlookLevel.STRONG_DOWN -> "📉 MARKET SIGNAL (${outlook.shortBadge}): مندی کا دباؤ — جلدی سودا کریں"
        }
        val fullMsg = if (reasonTrimmed.isNotEmpty()) "$header • $reasonTrimmed" else header
        ScrapRepository.updateBusinessProfile(
            context = context,
            name = ScrapRepository.dealerName.value,
            o1Name = ScrapRepository.dealerOwner1.value,
            o1Phone = ScrapRepository.dealerPhone1.value,
            o1Wa = ScrapRepository.dealerWhatsapp1.value,
            o2Name = ScrapRepository.dealerOwner2.value,
            o2Phone = ScrapRepository.dealerPhone2.value,
            o2Wa = ScrapRepository.dealerWhatsapp2.value,
            location = ScrapRepository.dealerLocation.value,
            specialty = ScrapRepository.dealerSpecialty.value,
            announcement = fullMsg,
            annEnabled = true,
            o3Name = ScrapRepository.dealerOwner3.value,
            o3Phone = ScrapRepository.dealerPhone3.value,
            o3Wa = ScrapRepository.dealerWhatsapp3.value
        )
    }

    fun openSettings() {
        _showSettingsSheet.value = true
    }

    fun closeSettings() {
        _showSettingsSheet.value = false
    }

    fun openChangelogDialog() {
        _showChangelogDialog.value = true
    }

    fun dismissChangelogDialog(context: Context) {
        _showChangelogDialog.value = false
        dismissWhatsNewBanner(context)
    }

    fun dismissWhatsNewBanner(context: Context) {
        _showWhatsNewBanner.value = false
        PreferencesManager.setLastSeenChangelogVersionCode(context.applicationContext, BuildConfig.VERSION_CODE)
    }

    fun evaluateRemoteReleaseUi(
        context: Context? = appContextRef,
        config: RemoteAppReleaseConfig = ScrapRepository.remoteReleaseConfig.value
    ) {
        val available = config.isUpdateAvailable(BuildConfig.VERSION_CODE)
        if (!available) {
            _showRemoteUpdateBanner.value = false
            _showRemoteUpdateDialog.value = false
            return
        }
        val dismissedCode = context?.let {
            PreferencesManager.getDismissedRemoteVersionCode(it.applicationContext)
        } ?: -1
        _showRemoteUpdateBanner.value = config.isForceUpdate || dismissedCode < config.latestVersionCode
        if (config.isForceUpdate && !_isAdminMode.value) {
            _showRemoteUpdateDialog.value = true
        }
    }

    fun openRemoteUpdateDialog() {
        _showRemoteUpdateDialog.value = true
    }

    fun dismissRemoteUpdateDialog() {
        if (!remoteReleaseConfig.value.isForceUpdate || _isAdminMode.value) {
            _showRemoteUpdateDialog.value = false
        }
    }

    fun dismissRemoteUpdateBanner(context: Context) {
        val config = remoteReleaseConfig.value
        if (config.isForceUpdate && !_isAdminMode.value) return
        _showRemoteUpdateBanner.value = false
        PreferencesManager.setDismissedRemoteVersionCode(context.applicationContext, config.latestVersionCode)
    }

    fun launchAppUpdate(context: Context) {
        val config = remoteReleaseConfig.value
        val safeUrl = AppReleaseCatalog.sanitizeHttpsUpdateUrl(config.updateDownloadUrl)
        if (safeUrl.isNotEmpty()) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    if (_isUrdu.value) "براؤزر لنک نہیں کھل سکا، واٹس ایپ سے APK حاصل کریں۔"
                    else "Could not open download link; opening dealer WhatsApp.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        val waMessage = if (_isUrdu.value) {
            "Assalam-o-Alaikum, Malik Mobile IC! Mujhe app ka naya version v${config.latestVersionName} (Build ${config.latestVersionCode}) ka latest APK link bhej dein."
        } else {
            "Assalam-o-Alaikum, Malik Mobile IC! Please share the latest app update APK/link for v${config.latestVersionName} (Build ${config.latestVersionCode})."
        }
        contactPreferredDealerWhatsApp(context, waMessage)
    }

    fun publishRemoteAppUpdate(
        context: Context,
        versionCode: Int,
        versionName: String,
        message: String,
        downloadUrl: String,
        isForceUpdate: Boolean,
        onComplete: (Boolean, String) -> Unit
    ) {
        if (!_isAdminMode.value) {
            onComplete(false, "Verified Admin login required to publish app updates.")
            return
        }
        if (versionCode !in 1..100_000) {
            onComplete(false, "Version code must be between 1 and 100000.")
            return
        }
        val cleanName = versionName.trim().take(32)
        if (cleanName.isBlank()) {
            onComplete(false, "Version name cannot be empty (e.g. 2.6).")
            return
        }
        val rawUrl = downloadUrl.trim().take(500)
        val safeUrl = if (rawUrl.isEmpty()) "" else AppReleaseCatalog.sanitizeHttpsUpdateUrl(rawUrl)
        if (rawUrl.isNotEmpty() && safeUrl.isEmpty()) {
            onComplete(false, "Download link must start with https:// (or leave blank for WhatsApp APK).")
            return
        }
        val config = RemoteAppReleaseConfig(
            latestVersionCode = versionCode,
            latestVersionName = cleanName,
            updateMessage = message.trim().take(600),
            updateDownloadUrl = safeUrl,
            isForceUpdate = isForceUpdate
        )
        FirestoreRateSyncManager.pushAppReleaseConfigToCloud(config) { success, err ->
            viewModelScope.launch {
                if (success) {
                    ScrapRepository.mergeRemoteReleaseConfig(context.applicationContext, config)
                    evaluateRemoteReleaseUi(context.applicationContext, config)
                    onComplete(true, "Live update v$cleanName (Build $versionCode) published to all customers!")
                } else {
                    onComplete(false, err ?: "Failed to publish app update.")
                }
            }
        }
    }

    fun clearRemoteAppUpdate(
        context: Context,
        onComplete: (Boolean, String) -> Unit
    ) {
        if (!_isAdminMode.value) {
            onComplete(false, "Verified Admin login required.")
            return
        }
        FirestoreRateSyncManager.clearAppReleaseConfigFromCloud { success, err ->
            viewModelScope.launch {
                if (success) {
                    ScrapRepository.mergeRemoteReleaseConfig(context.applicationContext, null)
                    evaluateRemoteReleaseUi(context.applicationContext, ScrapRepository.remoteReleaseConfig.value)
                    onComplete(true, "Remote update alert cleared.")
                } else {
                    onComplete(false, err ?: "Failed to clear update alert.")
                }
            }
        }
    }

    fun setAppLanguage(language: AppLanguage, context: Context) {
        _appLanguage.value = language
        _isUrdu.value = language == AppLanguage.URDU
        PreferencesManager.setAppLanguage(context, language.code)
        syncUserProfileMetadata(context)
        recordAppLaunch(context)
    }

    fun toggleAppLanguage(context: Context) {
        val newLang = if (_isUrdu.value) AppLanguage.ENGLISH else AppLanguage.URDU
        setAppLanguage(newLang, context)
    }

    // --- Dark & Day Theme Mode ---
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun setDarkMode(isDark: Boolean, context: Context) {
        _isDarkMode.value = isDark
        PreferencesManager.setDarkMode(context, isDark)
    }

    fun toggleDarkMode(context: Context) {
        setDarkMode(!_isDarkMode.value, context)
    }

    private val _showUrduSubtitles = MutableStateFlow(true)
    val showUrduSubtitles: StateFlow<Boolean> = _showUrduSubtitles.asStateFlow()

    fun setShowUrduSubtitles(show: Boolean, context: Context) {
        _showUrduSubtitles.value = show
        PreferencesManager.setShowUrduSubtitles(context, show)
    }

    private val _showPriceSpread = MutableStateFlow(true)
    val showPriceSpread: StateFlow<Boolean> = _showPriceSpread.asStateFlow()

    fun setShowPriceSpread(show: Boolean, context: Context) {
        _showPriceSpread.value = show
        PreferencesManager.setShowPriceSpread(context, show)
    }

    private val _compactNumbers = MutableStateFlow(false)
    val compactNumbers: StateFlow<Boolean> = _compactNumbers.asStateFlow()

    fun setCompactNumbers(compact: Boolean, context: Context) {
        _compactNumbers.value = compact
        PreferencesManager.setCompactNumbers(context, compact)
    }

    private val _preferredDealer = MutableStateFlow(PreferredDealer.MALIK_RIZWAN)
    val preferredDealer: StateFlow<PreferredDealer> = _preferredDealer.asStateFlow()

    fun setPreferredDealer(dealer: PreferredDealer, context: Context) {
        _preferredDealer.value = dealer
        PreferencesManager.setPreferredDealer(context, dealer.name)
    }

    private val _hapticFeedbackEnabled = MutableStateFlow(true)
    val hapticFeedbackEnabled: StateFlow<Boolean> = _hapticFeedbackEnabled.asStateFlow()

    fun setHapticFeedbackEnabled(enabled: Boolean, context: Context) {
        _hapticFeedbackEnabled.value = enabled
        PreferencesManager.setHapticFeedbackEnabled(context, enabled)
    }

    private val _priceAlertsEnabled = MutableStateFlow(true)
    val priceAlertsEnabled: StateFlow<Boolean> = _priceAlertsEnabled.asStateFlow()

    fun setPriceAlertsEnabled(enabled: Boolean, context: Context) {
        _priceAlertsEnabled.value = enabled
        PreferencesManager.setPriceAlertsEnabled(context, enabled)
        if (enabled) {
            RateSyncWorkScheduler.schedulePeriodicRateCheck(context)
        } else {
            RateSyncWorkScheduler.cancelPeriodicRateCheck(context)
        }
        recordAppLaunch(context)
    }

    fun shareAppInvite(context: Context, preferWhatsApp: Boolean = false) {
        val config = remoteReleaseConfig.value
        val (reachUrl, hasDirectUrl) = AppInviteHelper.resolveAppReachUrl(
            remoteDownloadUrl = config.updateDownloadUrl,
            preferredDealerWa = ScrapRepository.dealerWhatsapp1.value,
            shopName = dealerName.value
        )
        val message = AppInviteHelper.buildAppInviteMessage(
            shopName = dealerName.value,
            city = _selectedCity.value,
            location = dealerLocation.value,
            appUrl = reachUrl,
            hasDirectDownloadUrl = hasDirectUrl,
            owner1Name = dealerOwner1.value,
            owner1Phone = dealerPhone1.value,
            owner2Name = dealerOwner2.value,
            owner2Phone = dealerPhone2.value,
            isUrdu = _isUrdu.value
        )
        AppInviteHelper.shareAppInvite(
            context = context,
            message = message,
            preferWhatsApp = preferWhatsApp
        )
    }

    private val _textScaleFactor = MutableStateFlow(1.0f)
    val textScaleFactor: StateFlow<Float> = _textScaleFactor.asStateFlow()

    fun setTextScaleFactor(scale: Float, context: Context) {
        val clamped = ((scale.coerceIn(0.85f, 1.40f) * 20f).roundToInt() / 20f)
        _textScaleFactor.value = clamped
        PreferencesManager.setTextScaleFactor(context, clamped)
    }

    fun increaseTextSize(context: Context) {
        setTextScaleFactor(_textScaleFactor.value + 0.10f, context)
    }

    fun decreaseTextSize(context: Context) {
        setTextScaleFactor(_textScaleFactor.value - 0.10f, context)
    }

    fun contactPreferredDealerWhatsApp(context: Context, customMessage: String? = null) {
        when (_preferredDealer.value) {
            PreferredDealer.MALIK_RIZWAN -> contactMalikRizwanWhatsApp(context, customMessage)
            PreferredDealer.ALI_MALIK -> contactAliMalikWhatsApp(context, customMessage)
            PreferredDealer.ALI_SHAN -> contactAliShanWhatsApp(context, customMessage)
        }
    }

    fun dialPreferredDealer(context: Context) {
        when (_preferredDealer.value) {
            PreferredDealer.MALIK_RIZWAN -> dialMalikRizwan(context)
            PreferredDealer.ALI_MALIK -> dialAliMalik(context)
            PreferredDealer.ALI_SHAN -> dialAliShan(context)
        }
    }

    fun setCategory(category: ScrapCategory) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOrder(order: RateSortOrder) {
        _sortOrder.value = order
    }

    fun toggleFavoritesFilter() {
        _onlyFavorites.value = !_onlyFavorites.value
    }

    fun toggleFavorite(id: String) {
        ScrapRepository.toggleFavorite(id)
    }

    val favorites = ScrapRepository.favorites
    val allRates = ScrapRepository.rates
    val dealerName = ScrapRepository.dealerName
    val dealerOwner1 = ScrapRepository.dealerOwner1
    val dealerPhone1 = ScrapRepository.dealerPhone1
    val dealerWhatsapp1 = ScrapRepository.dealerWhatsapp1
    val dealerOwner2 = ScrapRepository.dealerOwner2
    val dealerPhone2 = ScrapRepository.dealerPhone2
    val dealerOwner3 = ScrapRepository.dealerOwner3
    val dealerPhone3 = ScrapRepository.dealerPhone3
    val dealerWhatsapp3 = ScrapRepository.dealerWhatsapp3
    val dealerLocation = ScrapRepository.dealerLocation
    val dealerSpecialty = ScrapRepository.dealerSpecialty
    val announcementText = ScrapRepository.announcementText
    val isAnnouncementEnabled = ScrapRepository.isAnnouncementEnabled
    val cityMultipliers = ScrapRepository.cityMultipliers

    val syncStatus = com.example.data.repository.FirestoreRateSyncManager.syncStatus
    val lastSyncTime = com.example.data.repository.FirestoreRateSyncManager.lastSyncTime

    fun triggerManualSync(context: Context) {
        com.example.data.repository.FirestoreRateSyncManager.triggerManualSync(context)
    }

    fun triggerImmediateBackgroundCheck(context: Context) {
        val appCtx = context.applicationContext
        RateSyncWorkScheduler.triggerImmediateCheck(appCtx)
        triggerManualSync(appCtx)
        evaluatePriceAlerts(appCtx)
        PreferencesManager.setLastBackgroundSyncAt(appCtx, System.currentTimeMillis())
    }

    // IC Firestore Model Search
    val icFirestoreResult = com.example.data.repository.FirestoreIcRepository.searchResult

    fun searchIcInFirestore(model: String) {
        com.example.data.repository.FirestoreIcRepository.searchIcModel(model)
    }

    fun resetIcSearch() {
        com.example.data.repository.FirestoreIcRepository.resetSearch()
    }

    // Live Daily Scrap Rates from Firestore
    val firestoreRatesState = com.example.data.repository.FirestoreDailyRatesRepository.ratesState

    fun refreshFirestoreDailyRates(context: Context) {
        com.example.data.repository.FirestoreDailyRatesRepository.refreshRates(context)
    }

    // Customer Analytics & Online Presence Tracking
    val customerAnalytics = com.example.data.repository.CustomerAnalyticsManager.analyticsData

    fun recordAppLaunch(context: Context) {
        com.example.data.repository.CustomerAnalyticsManager.recordPresence(
            context = context,
            cityName = _selectedCity.value.cityName,
            languageCode = _appLanguage.value.code
        )
    }

    fun startListeningToAnalytics(context: Context) {
        com.example.data.repository.CustomerAnalyticsManager.startListeningToAnalytics(
            context = context,
            isAdminView = _isAdminMode.value
        )
    }

    fun refreshAnalytics(context: Context) {
        com.example.data.repository.CustomerAnalyticsManager.refreshAnalytics(
            context = context,
            isAdminView = _isAdminMode.value
        )
    }

    fun updateCustomerRegistration(context: Context, name: String, phone: String) {
        CustomerAnalyticsManager.updateCustomerRegistration(context, name, phone)
        syncUserProfileMetadata(context, overrideShopName = name, overridePhone = phone)
    }

    fun getRegisteredCustomerPhone(context: Context): String =
        PreferencesManager.getRegisteredCustomerPhone(context)

    fun getRegisteredCustomerName(context: Context): String =
        PreferencesManager.getRegisteredCustomerName(context)

    // Admin / Dealer Google Auth Gate (Replaces PIN for Admin Panel & Admin Khata only; customers do not log in)
    private val _isAdminMode = MutableStateFlow(false)
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    private val _showAdminAuthDialog = MutableStateFlow(false)
    val showAdminAuthDialog: StateFlow<Boolean> = _showAdminAuthDialog.asStateFlow()

    private val _isVerifyingAdmin = MutableStateFlow(false)
    val isVerifyingAdmin: StateFlow<Boolean> = _isVerifyingAdmin.asStateFlow()

    private val _adminAuthError = MutableStateFlow<String?>(null)
    val adminAuthError: StateFlow<String?> = _adminAuthError.asStateFlow()

    private val _partnerAdmins = MutableStateFlow<List<AdminUserDoc>>(emptyList())
    val partnerAdmins: StateFlow<List<AdminUserDoc>> = _partnerAdmins.asStateFlow()

    fun checkAutoLogin(context: Context) {
        // Legacy PIN persistence is retired; Admin Mode is unlocked exclusively via verified Google Sign-In.
    }

    fun requestAdminAccess(onUnlocked: (() -> Unit)? = null) {
        if (_isAdminMode.value) {
            onUnlocked?.invoke()
            return
        }
        pendingAdminAction = onUnlocked
        _adminAuthError.value = null
        _showAdminAuthDialog.value = true
    }

    fun dismissAdminAuthDialog() {
        _showAdminAuthDialog.value = false
        _adminAuthError.value = null
        pendingAdminAction = null
    }

    fun onAuthStateChanged(context: Context, user: FirebaseUser?) {
        val appContext = context.applicationContext
        adminCheckJob?.cancel()

        if (user == null) {
            val hadSignedInUser = activeCloudUid != null || _isAdminMode.value
            _isVerifyingAdmin.value = false
            _isAdminMode.value = false
            FirestoreRateSyncManager.setAdminVerified(false)
            _adminAuthError.value = null
            PreferencesManager.clearSensitiveLedgerCache(appContext)
            if (_currentTab.value == AppTab.ADMIN_PANEL) {
                _currentTab.value = AppTab.RATES
            }
            stopCloudSync()
            if (hadSignedInUser) {
                recordAppLaunch(appContext)
            }
            return
        }

        _isVerifyingAdmin.value = true
        _adminAuthError.value = null
        adminCheckJob = viewModelScope.launch(startupExceptionHandler) {
            try {
                val repo = UserDataRepository(appContext)
                val isAuthorized = repo.checkIsAdmin(
                    uid = user.uid,
                    email = user.email,
                    isEmailVerified = user.isEmailVerified
                )
                _isVerifyingAdmin.value = false
                if (isAuthorized) {
                    _isAdminMode.value = true
                    FirestoreRateSyncManager.setAdminVerified(true)
                    _adminAuthError.value = null
                    _showAdminAuthDialog.value = false
                    startAuthenticatedCloudSync(appContext, user)
                    val action = pendingAdminAction
                    pendingAdminAction = null
                    action?.invoke()
                } else {
                    _isAdminMode.value = false
                    FirestoreRateSyncManager.setAdminVerified(false)
                    PreferencesManager.clearSensitiveLedgerCache(appContext)
                    stopCloudSync(clearState = false)
                    if (_currentTab.value == AppTab.ADMIN_PANEL) {
                        _currentTab.value = AppTab.RATES
                    }
                    // Record customer installation presence & optional customer profile cleanly without admin privileges
                    userDataRepository = repo
                    activeCloudUid = user.uid
                    recordAppLaunch(appContext)
                    syncUserProfileMetadata(appContext)
                    _adminAuthError.value = if (_showAdminAuthDialog.value) {
                        "Access Denied: ${user.email ?: "This account"} Admin ke liye authorized nahi hai. Baraye meherbani Malik Mobile IC Admin Google account (${UserDataRepository.BOOTSTRAPPED_ADMIN_EMAIL}) se sign in karein. (UID: ${user.uid})"
                    } else {
                        null
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                _isVerifyingAdmin.value = false
                android.util.Log.e("ScrapViewModel", "Admin/customer auth sync failed", t)
            }
        }
    }

    /**
     * Loads device-local UI settings & public read-only live rate streams WITHOUT forcing customer login.
     */
    fun loadLocalPreferences(context: Context) {
        val appContext = context.applicationContext ?: context
        appContextRef = appContext
        runCatching { ScrapRepository.initLocal(appContext) }
            .onFailure { android.util.Log.e("ScrapViewModel", "initLocal failed", it) }
        // Public read-only live rate & IC catalog listeners for customers
        runCatching { ScrapRepository.initCloudSync(appContext) }
            .onFailure { android.util.Log.e("ScrapViewModel", "initCloudSync failed", it) }
        runCatching { FirestoreDailyRatesRepository.init(appContext) }
            .onFailure { android.util.Log.e("ScrapViewModel", "Daily rates init failed", it) }

        viewModelScope.launch(Dispatchers.IO + startupExceptionHandler) {
            try {
                IcDecoderEngine.initFromAssets(appContext)
                IcDecoderEngine.warmUpCache()
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                android.util.Log.e("ScrapViewModel", "IC decoder warmup failed", t)
            }
        }

        val savedLang = PreferencesManager.getAppLanguage(appContext)
        val initialLang = if (savedLang == "ur") AppLanguage.URDU else AppLanguage.ENGLISH
        _appLanguage.value = initialLang
        _isUrdu.value = initialLang == AppLanguage.URDU

        val savedCityName = PreferencesManager.getDefaultCity(appContext)
        val initialCity = try {
            MandiCity.valueOf(savedCityName)
        } catch (_: Exception) {
            MandiCity.PAKPATTAN
        }
        _selectedCity.value = initialCity

        _showUrduSubtitles.value = PreferencesManager.isShowUrduSubtitles(appContext)
        _showPriceSpread.value = PreferencesManager.isShowPriceSpread(appContext)
        _compactNumbers.value = PreferencesManager.isCompactNumbers(appContext)
        _hapticFeedbackEnabled.value = PreferencesManager.isHapticFeedbackEnabled(appContext)
        _priceAlertsEnabled.value = PreferencesManager.isPriceAlertsEnabled(appContext)
        _textScaleFactor.value = PreferencesManager.getTextScaleFactor(appContext)
        _isDarkMode.value = PreferencesManager.isDarkMode(appContext)

        runCatching { RateAlertNotifier.ensureChannel(appContext) }
        _savedQuotes.value = runCatching { PreferencesManager.loadSavedQuotes(appContext) }.getOrDefault(emptyList())
        runCatching { recomputePersonalLoyalty(appContext) }
        _rateAlerts.value = runCatching { PreferencesManager.loadRateAlerts(appContext) }.getOrDefault(emptyList())
        runCatching { evaluatePriceAlerts(appContext) }

        val lastSeenVersionCode = PreferencesManager.getLastSeenChangelogVersionCode(appContext)
        _showWhatsNewBanner.value = AppReleaseCatalog.hasUnseenUpdate(
            lastSeenVersionCode = lastSeenVersionCode,
            currentVersionCode = BuildConfig.VERSION_CODE
        )
        runCatching { evaluateRemoteReleaseUi(appContext, ScrapRepository.remoteReleaseConfig.value) }

        val savedDealer = PreferencesManager.getPreferredDealer(appContext)
        _preferredDealer.value = try {
            PreferredDealer.valueOf(savedDealer)
        } catch (_: Exception) {
            PreferredDealer.MALIK_RIZWAN
        }

        val goldFallback = ScrapRepository.rates.value
            .firstOrNull { it.id == "rate_other_gold" }?.pricePkr ?: 400_000.0
        _macroQuote.value = PreferencesManager.loadMacroMarketQuote(appContext, goldFallback)
        runCatching { recomputeMarketSignal(appContext) }
        viewModelScope.launch(Dispatchers.IO + startupExceptionHandler) {
            try {
                MarketSignalEngine.recordDailySnapshotIfAvailable(appContext, ScrapRepository.rates.value)
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                android.util.Log.w("ScrapViewModel", "Daily snapshot skipped", t)
            }
        }
        // Register every customer install (guest or signed-in) and start live 2-min heartbeat
        runCatching { recordAppLaunch(appContext) }
        // Ensure background WorkManager periodic rate & announcement sync stays scheduled
        if (_priceAlertsEnabled.value) {
            runCatching { RateSyncWorkScheduler.schedulePeriodicRateCheck(appContext) }
        }
    }

    fun loadPersistedData(context: Context) {
        loadLocalPreferences(context)
        loadCustomers(context)
    }

    /**
     * Starts private Admin Firestore cloud sync strictly AFTER verified Admin Google Sign-In succeeds.
     */
    fun startAuthenticatedCloudSync(context: Context, user: FirebaseUser) {
        val appContext = context.applicationContext
        if (activeCloudUid == user.uid && customersSyncJob?.isActive == true) {
            return
        }
        stopCloudSync(clearState = false)
        activeCloudUid = user.uid

        val repo = UserDataRepository(appContext)
        userDataRepository = repo

        loadCustomers(appContext)
        com.example.data.repository.FirestoreRateSyncManager.triggerManualSync(appContext)
        FirestoreDailyRatesRepository.refreshRates(appContext)
        recordAppLaunch(appContext)
        startListeningToAnalytics(appContext)

        viewModelScope.launch {
            repo.ensureUserProfile(
                displayName = user.displayName ?: PreferencesManager.getRegisteredCustomerName(appContext).ifBlank { "Malik Scrap Admin" },
                email = user.email ?: "",
                shopName = PreferencesManager.getRegisteredCustomerName(appContext),
                phone = PreferencesManager.getRegisteredCustomerPhone(appContext),
                preferredCity = _selectedCity.value.name,
                preferredLanguage = _appLanguage.value.code
            )
        }

        customersSyncJob = viewModelScope.launch {
            repo.observeCustomers(user.uid)
                .catch { /* logged inside repository */ }
                .collect { cloudList ->
                    val mapped = cloudList.map { it.toCustomer() }
                    _customers.value = mapped
                    PreferencesManager.saveCustomers(appContext, mapped)
                    if (_isAdminMode.value && _selectedCustomer.value == null && mapped.isNotEmpty()) {
                        _selectedCustomer.value = mapped.firstOrNull()
                    }
                }
        }

        invoicesSyncJob = viewModelScope.launch {
            repo.observeInvoices(user.uid)
                .catch { /* logged inside repository */ }
                .collect { cloudInvoices ->
                    val localMap = _posInvoices.value.associateBy { it.invoiceId }
                    val merged = cloudInvoices.map { record ->
                        val base = record.toPosInvoice()
                        val localItems = localMap[base.invoiceId]?.items ?: emptyList()
                        base.copy(items = localItems)
                    }
                    _posInvoices.value = merged
                    PreferencesManager.saveInvoices(appContext, merged)
                }
        }

        icHistorySyncJob = viewModelScope.launch {
            repo.observeIcHistory(user.uid)
                .catch { /* logged inside repository */ }
                .collect { history ->
                    _searchHistory.value = history.map { it.partNumber }.filter { it.isNotBlank() }
                }
        }

        partnerAdminsSyncJob = viewModelScope.launch {
            repo.observePartnerAdmins()
                .catch { /* non-fatal if read fails */ }
                .collect { list ->
                    _partnerAdmins.value = list
                }
        }

        dispatchesSyncJob = viewModelScope.launch {
            repo.observeDispatches(user.uid)
                .catch { /* logged inside repository */ }
                .collect { cloudDispatches ->
                    val mapped = cloudDispatches.map { it.toDispatchRecord() }
                    _dispatches.value = mapped
                    PreferencesManager.saveDispatches(appContext, mapped)
                }
        }

        profitEntriesSyncJob = viewModelScope.launch {
            repo.observeProfitEntries(user.uid)
                .catch { /* logged inside repository */ }
                .collect { cloudEntries ->
                    val mapped = cloudEntries.map { it.toProfitLedgerEntry() }
                    _profitEntries.value = mapped
                    PreferencesManager.saveProfitEntries(appContext, mapped)
                }
        }
    }

    private fun syncUserProfileMetadata(
        context: Context,
        overrideShopName: String? = null,
        overridePhone: String? = null
    ) {
        val user = currentFirebaseUser() ?: return
        val appContext = context.applicationContext
        val repo = userDataRepository ?: UserDataRepository(appContext).also { userDataRepository = it }
        viewModelScope.launch {
            repo.ensureUserProfile(
                displayName = user.displayName ?: if (_isAdminMode.value) "Malik Scrap Admin" else "Malik Scrap Customer",
                email = user.email ?: "",
                shopName = overrideShopName ?: PreferencesManager.getRegisteredCustomerName(appContext),
                phone = overridePhone ?: PreferencesManager.getRegisteredCustomerPhone(appContext),
                preferredCity = _selectedCity.value.name,
                preferredLanguage = _appLanguage.value.code
            )
        }
    }

    fun stopCloudSync(clearState: Boolean = true) {
        customersSyncJob?.cancel()
        customersSyncJob = null
        invoicesSyncJob?.cancel()
        invoicesSyncJob = null
        icHistorySyncJob?.cancel()
        icHistorySyncJob = null
        partnerAdminsSyncJob?.cancel()
        partnerAdminsSyncJob = null
        dispatchesSyncJob?.cancel()
        dispatchesSyncJob = null
        profitEntriesSyncJob?.cancel()
        profitEntriesSyncJob = null
        activeCloudUid = null
        userDataRepository = null

        CustomerAnalyticsManager.stopListening()

        if (clearState) {
            _customers.value = emptyList()
            _selectedCustomer.value = null
            _posInvoices.value = emptyList()
            _searchHistory.value = emptyList()
            _partnerAdmins.value = emptyList()
            _dispatches.value = emptyList()
            _profitEntries.value = emptyList()
        }
    }

    fun grantPartnerAdminAccess(
        context: Context,
        partnerUid: String,
        partnerEmail: String,
        label: String
    ) {
        if (!_isAdminMode.value) return
        val repo = userDataRepository ?: UserDataRepository(context.applicationContext)
        viewModelScope.launch {
            val res = repo.grantPartnerAdmin(partnerUid, partnerEmail, label)
            if (res.isSuccess) {
                Toast.makeText(context, "Partner Admin added to cloud allowlist!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    context,
                    "Failed: ${res.exceptionOrNull()?.localizedMessage ?: "Invalid UID or permissions"}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun revokePartnerAdminAccess(context: Context, partnerUid: String) {
        if (!_isAdminMode.value) return
        val repo = userDataRepository ?: UserDataRepository(context.applicationContext)
        viewModelScope.launch {
            val res = repo.revokePartnerAdmin(partnerUid)
            if (res.isSuccess) {
                Toast.makeText(context, "Partner Admin access removed.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Failed to revoke access.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun lockAdminMode(
        context: Context,
        credentialManager: CredentialManager? = null,
        scope: CoroutineScope? = null
    ) {
        val appCtx = context.applicationContext
        _isAdminMode.value = false
        FirestoreRateSyncManager.setAdminVerified(false)
        _selectedCustomer.value = null
        pendingAdminAction = null
        if (_currentTab.value == AppTab.ADMIN_PANEL) {
            _currentTab.value = AppTab.RATES
        }
        PreferencesManager.clearLoginInfo(appCtx)
        PreferencesManager.clearSensitiveLedgerCache(appCtx)
        stopCloudSync()
        if (credentialManager != null) {
            signOutFromGoogle(
                credentialManager = credentialManager,
                scope = viewModelScope,
                onBeforeSignOut = {
                    CustomerAnalyticsManager.detachSignedInUserBeforeSignOut(appCtx)
                }
            )
        } else {
            viewModelScope.launch {
                withContext(NonCancellable) {
                    CustomerAnalyticsManager.detachSignedInUserBeforeSignOut(appCtx)
                    runCatching { Firebase.auth.signOut() }
                }
            }
        }
    }

    fun signOutCustomer(
        context: Context,
        credentialManager: CredentialManager? = null
    ) {
        val appCtx = context.applicationContext
        CustomerAnalyticsManager.stopListening()
        if (credentialManager != null) {
            signOutFromGoogle(
                credentialManager = credentialManager,
                scope = viewModelScope,
                onBeforeSignOut = {
                    CustomerAnalyticsManager.detachSignedInUserBeforeSignOut(appCtx)
                }
            )
        } else {
            viewModelScope.launch {
                withContext(NonCancellable) {
                    CustomerAnalyticsManager.detachSignedInUserBeforeSignOut(appCtx)
                    runCatching { Firebase.auth.signOut() }
                }
            }
        }
    }

    fun updateBusinessProfile(
        context: Context,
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
        o3Name: String = ScrapRepository.DEALER_OWNER_3,
        o3Phone: String = ScrapRepository.DEALER_PHONE_3,
        o3Wa: String = ScrapRepository.DEALER_WHATSAPP_3
    ) {
        if (!_isAdminMode.value) return
        ScrapRepository.updateBusinessProfile(
            context = context,
            name = name,
            o1Name = o1Name,
            o1Phone = o1Phone,
            o1Wa = o1Wa,
            o2Name = o2Name,
            o2Phone = o2Phone,
            o2Wa = o2Wa,
            location = location,
            specialty = specialty,
            announcement = announcement,
            annEnabled = annEnabled,
            o3Name = o3Name,
            o3Phone = o3Phone,
            o3Wa = o3Wa
        )
    }

    fun updateRateItem(id: String, newPrice: Double, newChange: Double, newLow: Double, newHigh: Double) {
        if (!_isAdminMode.value) return
        ScrapRepository.updateItemRate(id, newPrice, newChange, newLow, newHigh)
    }

    fun updateRateItemFull(
        context: Context,
        id: String,
        newName: String,
        newUrdu: String,
        newCat: ScrapCategory,
        newPrice: Double,
        newUnit: String,
        newChange: Double,
        newLow: Double,
        newHigh: Double,
        newGrade: String,
        newDesc: String,
        newHot: Boolean,
        newFeat: Boolean
    ) {
        if (!_isAdminMode.value) return
        ScrapRepository.updateItemRate(
            context = context,
            id = id,
            newPrice = newPrice,
            newChange = newChange,
            newLow = newLow,
            newHigh = newHigh,
            newHotDemand = newHot,
            newFeatured = newFeat,
            newGrade = newGrade,
            newDesc = newDesc,
            newUrduName = newUrdu,
            newName = newName,
            newCategory = newCat,
            newUnit = newUnit
        )
    }

    fun addNewScrapRateItem(
        name: String,
        urduName: String,
        category: ScrapCategory,
        pricePkr: Double,
        unit: String,
        changePkr: Double,
        lowRangePkr: Double,
        highRangePkr: Double,
        grade: String,
        description: String
    ) {
        if (!_isAdminMode.value) return
        val newItem = ScrapRateItem(
            id = "custom_" + System.currentTimeMillis(),
            name = name,
            urduName = urduName,
            category = category,
            pricePkr = pricePkr,
            unit = unit,
            changePkr = changePkr,
            lowRangePkr = lowRangePkr,
            highRangePkr = highRangePkr,
            purityOrGrade = grade,
            description = description,
            isFeatured = true,
            isHotDemand = true
        )
        ScrapRepository.addNewItemRate(newItem)
    }

    fun addNewScrapRateItemPersisted(context: Context, item: ScrapRateItem) {
        if (!_isAdminMode.value) return
        ScrapRepository.addNewItemRate(context, item)
    }

    fun deleteScrapRateItem(context: Context, id: String) {
        if (!_isAdminMode.value) return
        ScrapRepository.deleteItemRate(context, id)
    }

    fun batchAdjustRates(context: Context, category: ScrapCategory?, percentageChange: Double, fixedPkrChange: Double) {
        if (!_isAdminMode.value) return
        ScrapRepository.batchAdjustRates(context, category, percentageChange, fixedPkrChange)
    }

    fun bulkUpdateAllRates(context: Context, priceUpdates: Map<String, Double>): Int {
        if (!_isAdminMode.value) return 0
        return ScrapRepository.bulkUpdateRates(context.applicationContext, priceUpdates)
    }

    fun updateCityMultiplier(context: Context, city: MandiCity, multiplier: Double) {
        if (!_isAdminMode.value) return
        ScrapRepository.updateCityMultiplier(context, city, multiplier)
    }

    fun resetRatesToDefault(context: Context? = null) {
        ScrapRepository.resetToDefaultRates(context)
    }

    // Filtered rates derived
    fun getFilteredRates(): List<ScrapRateItem> {
        val baseList = ScrapRepository.getRatesForCity(_selectedCity.value)
        val query = _searchQuery.value.trim().lowercase()
        val favs = favorites.value

        var filtered = baseList.filter { item ->
            val matchesCategory = _selectedCategory.value == ScrapCategory.ALL || item.category == _selectedCategory.value
            val matchesSearch = query.isEmpty() ||
                    item.name.lowercase().contains(query) ||
                    item.urduName.lowercase().contains(query) ||
                    item.description.lowercase().contains(query)
            val matchesFav = !_onlyFavorites.value || favs.contains(item.id)
            matchesCategory && matchesSearch && matchesFav
        }

        filtered = when (_sortOrder.value) {
            RateSortOrder.DEFAULT -> filtered
            RateSortOrder.PRICE_HIGH_LOW -> filtered.sortedByDescending { it.pricePkr }
            RateSortOrder.PRICE_LOW_HIGH -> filtered.sortedBy { it.pricePkr }
            RateSortOrder.BIGGEST_GAIN -> filtered.sortedByDescending { it.changePkr }
        }

        return filtered
    }

    // IC Checker (starts empty — no pre-filled sample query or fake search history)
    private fun emptyDecodedIc(): DecodedIcChip = DecodedIcChip(
        partNumber = "",
        manufacturer = "",
        chipType = "",
        romCapacity = "",
        ramCapacity = "",
        bgaPackage = "",
        scrapValuePkr = 0.0,
        scrapRangePkr = "",
        scrapGrade = "",
        typicalPhones = "",
        description = ""
    )

    private val _icQuery = MutableStateFlow("")
    val icQuery: StateFlow<String> = _icQuery.asStateFlow()

    private val _decodedChip = MutableStateFlow<DecodedIcChip>(emptyDecodedIc())
    val decodedChip: StateFlow<DecodedIcChip> = _decodedChip.asStateFlow()

    private val _searchHistory = MutableStateFlow<List<String>>(emptyList())
    val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()

    val learnedChipsRevision: StateFlow<Int> = IcDecoderEngine.learnedChipsRevision

    private val _onlineIcSearchState = MutableStateFlow<OnlineIcSearchState>(OnlineIcSearchState.Idle)
    val onlineIcSearchState: StateFlow<OnlineIcSearchState> = _onlineIcSearchState.asStateFlow()
    private var onlineIcSearchJob: Job? = null

    fun onIcQueryChanged(query: String) {
        _icQuery.value = query
        if (query.isNotBlank()) {
            _decodedChip.value = IcDecoderEngine.decode(query)
        } else {
            _decodedChip.value = emptyDecodedIc()
            if (_onlineIcSearchState.value !is OnlineIcSearchState.Searching) {
                _onlineIcSearchState.value = OnlineIcSearchState.Idle
            }
        }
    }

    fun performIcSearch(code: String) {
        val clean = code.trim()
        if (clean.isBlank()) return
        _icQuery.value = clean
        val result = IcDecoderEngine.decode(clean)
        _decodedChip.value = result
        FirestoreIcRepository.searchIcModel(clean)
        val currentHistory = _searchHistory.value.toMutableList()
        currentHistory.remove(clean)
        currentHistory.add(0, clean)
        _searchHistory.value = currentHistory.take(15)

        val repo = userDataRepository
        if (repo != null && currentFirebaseUser() != null && _isAdminMode.value && result.partNumber.isNotBlank()) {
            viewModelScope.launch {
                repo.saveIcHistory(
                    partNumber = result.partNumber,
                    manufacturer = result.manufacturer,
                    chipType = result.chipType,
                    scrapValuePkr = result.scrapValuePkr
                )
            }
        }
    }

    /**
     * Triggers an asynchronous background lookup (Firestore -> Firebase AI Logic Gemini)
     * for unverified IC part numbers, updates the decoded result, and persists discovered chips
     * into the database so future searches & scans resolve immediately offline.
     */
    fun searchUnknownIcOnline(context: Context, rawQuery: String = _icQuery.value) {
        val clean = com.example.data.repository.OnlineIcLookupRepository.sanitizePartQuery(rawQuery)
        if (clean == null) {
            val trimmed = rawQuery.trim()
            if (trimmed.length >= 3) {
                _onlineIcSearchState.value = OnlineIcSearchState.Error(
                    query = trimmed.take(48),
                    message = "Enter a valid IC part code (letters, digits, -, _, ., / only)."
                )
            }
            return
        }
        val appCtx = context.applicationContext
        onlineIcSearchJob?.cancel()
        _onlineIcSearchState.value = OnlineIcSearchState.Searching(clean)

        onlineIcSearchJob = viewModelScope.launch(Dispatchers.IO) {
            when (val res = com.example.data.repository.OnlineIcLookupRepository.lookupAndPersist(appCtx, clean)) {
                is com.example.data.repository.OnlineIcLookupResult.Found -> {
                    _onlineIcSearchState.value = OnlineIcSearchState.Found(
                        query = clean,
                        chip = res.chip,
                        sourceLabel = res.sourceLabel,
                        savedToDatabase = res.savedToDatabase
                    )
                    val currentActive = _icQuery.value.trim().uppercase(Locale.ROOT).replace(" ", "")
                    if (currentActive == clean || currentActive.isBlank()) {
                        if (currentActive.isBlank()) {
                            _icQuery.value = res.chip.partNumber
                        }
                        _decodedChip.value = res.chip
                    }
                    val currentHistory = _searchHistory.value.toMutableList()
                    currentHistory.remove(res.chip.partNumber)
                    currentHistory.add(0, res.chip.partNumber)
                    _searchHistory.value = currentHistory.take(15)

                    val repo = userDataRepository
                    if (repo != null && currentFirebaseUser() != null && _isAdminMode.value) {
                        repo.saveIcHistory(
                            partNumber = res.chip.partNumber,
                            manufacturer = res.chip.manufacturer,
                            chipType = res.chip.chipType,
                            scrapValuePkr = res.chip.scrapValuePkr
                        )
                    }
                }
                is com.example.data.repository.OnlineIcLookupResult.NotFound -> {
                    _onlineIcSearchState.value = OnlineIcSearchState.NotFound(res.query)
                }
                is com.example.data.repository.OnlineIcLookupResult.Error -> {
                    _onlineIcSearchState.value = OnlineIcSearchState.Error(clean, res.message)
                }
            }
        }
    }

    fun viewOnlineFoundChip(chip: DecodedIcChip) {
        _icQuery.value = chip.partNumber
        _decodedChip.value = IcDecoderEngine.applyLiveRates(chip)
    }

    fun clearOnlineSearchStatus() {
        if (_onlineIcSearchState.value !is OnlineIcSearchState.Searching) {
            _onlineIcSearchState.value = OnlineIcSearchState.Idle
        }
    }

    fun queryFirestore(code: String = _icQuery.value) {
        if (code.isNotBlank()) {
            performIcSearch(code)
        }
    }

    // Calculator / Lot Ledger (starts empty at Rs. 0 PKR ready for a fresh POS bill)
    private val _lotItems = MutableStateFlow<List<ScrapLotItem>>(emptyList())
    val lotItems: StateFlow<List<ScrapLotItem>> = _lotItems.asStateFlow()

    fun addRateToLot(item: ScrapRateItem, quantity: Double = 1.0) {
        val current = _lotItems.value.toMutableList()
        val existingIndex = current.indexOfFirst { it.name == item.name }
        if (existingIndex >= 0) {
            val existing = current[existingIndex]
            current[existingIndex] = existing.copy(quantity = existing.quantity + quantity)
        } else {
            current.add(
                ScrapLotItem(
                    id = UUID.randomUUID().toString(),
                    name = item.name,
                    unit = item.unit,
                    unitPricePkr = item.pricePkr,
                    quantity = quantity,
                    deductionPercent = 0.0
                )
            )
        }
        _lotItems.value = current
    }

    fun addDecodedIcToLot(chip: DecodedIcChip, quantity: Double = 1.0) {
        val current = _lotItems.value.toMutableList()
        val capLabel = IcDecoderEngine.getDisplayCapacityLabel(chip)
        current.add(
            ScrapLotItem(
                id = UUID.randomUUID().toString(),
                name = "IC: ${chip.partNumber} ($capLabel)",
                unit = "Piece",
                unitPricePkr = chip.scrapValuePkr,
                quantity = quantity,
                deductionPercent = 0.0
            )
        )
        _lotItems.value = current
    }

    /**
     * Multi-Chip Board Rule: Only add Storage (ROM) chips with payable scrapValuePkr > 0.
     * Discrete RAM and CPU/SoC/PMIC carry Rs. 0 separate price on mobile boards and are excluded.
     */
    fun addMultiChipsToLot(chips: List<DecodedIcChip>) {
        val payableStorage = chips.filter { IcDecoderEngine.isStorageMemoryChip(it) && it.scrapValuePkr > 0.0 }
        if (payableStorage.isEmpty()) return
        val current = _lotItems.value.toMutableList()
        payableStorage.forEach { chip ->
            val capLabel = IcDecoderEngine.getDisplayCapacityLabel(chip)
            current.add(
                ScrapLotItem(
                    id = UUID.randomUUID().toString(),
                    name = "Board Storage: ${chip.partNumber} ($capLabel)",
                    unit = "Piece",
                    unitPricePkr = chip.scrapValuePkr,
                    quantity = 1.0,
                    deductionPercent = 0.0
                )
            )
        }
        _lotItems.value = current
    }

    // Customer Saved Quotes & Khata Deal History
    private val _savedQuotes = MutableStateFlow<List<ScrapQuoteRecord>>(emptyList())
    val savedQuotes: StateFlow<List<ScrapQuoteRecord>> = _savedQuotes.asStateFlow()

    fun saveCurrentLotAsQuote(
        context: Context,
        customerLabel: String,
        city: String = _selectedCity.value.cityName,
        notes: String = "",
        status: String = "Pending"
    ): ScrapQuoteRecord? {
        val items = _lotItems.value
        if (items.isEmpty()) return null
        val cleanName = customerLabel.trim().ifBlank {
            PreferencesManager.getRegisteredCustomerName(context).ifBlank { "My Scrap Lot" }
        }
        val quoteId = "QT-" + (System.currentTimeMillis() % 1000000) + "-" + (10..99).random()
        val record = ScrapQuoteRecord(
            quoteId = quoteId,
            customerName = cleanName,
            city = city.ifBlank { _selectedCity.value.cityName },
            timestamp = System.currentTimeMillis(),
            status = status,
            items = items.map { it.copy(id = UUID.randomUUID().toString()) },
            totalNetPkr = totalNetPkr,
            notes = notes.trim()
        )
        val updated = listOf(record) + _savedQuotes.value
        _savedQuotes.value = updated
        PreferencesManager.saveSavedQuotes(context.applicationContext, updated)
        recomputePersonalLoyalty(context.applicationContext)
        return record
    }

    fun updateQuoteStatus(context: Context, quoteId: String, newStatus: String) {
        val updated = _savedQuotes.value.map {
            if (it.quoteId == quoteId) it.copy(status = newStatus) else it
        }
        _savedQuotes.value = updated
        PreferencesManager.saveSavedQuotes(context.applicationContext, updated)
    }

    fun deleteSavedQuote(context: Context, quoteId: String) {
        val updated = _savedQuotes.value.filterNot { it.quoteId == quoteId }
        _savedQuotes.value = updated
        PreferencesManager.saveSavedQuotes(context.applicationContext, updated)
    }

    fun loadQuoteIntoLot(quote: ScrapQuoteRecord) {
        _lotItems.value = quote.items.map { it.copy(id = UUID.randomUUID().toString()) }
    }

    fun shareQuoteToWhatsApp(context: Context, quote: ScrapQuoteRecord) {
        val sb = StringBuilder()
        sb.append("📒 *MALIK MOBILE IC - SAVED SCRAP QUOTE*\n")
        sb.append("🔖 *Ref:* ${quote.quoteId} | *Status:* ${quote.status}\n")
        sb.append("👤 *Seller/Lot:* ${quote.customerName} (${quote.city})\n")
        sb.append("━━━━━━━━━━━━━━━━━━━\n")
        quote.items.forEachIndexed { idx, item ->
            sb.append("${idx + 1}. *${item.name}* • ${item.quantity} ${item.unit} @ Rs. ${item.unitPricePkr.toInt()} = *Rs. ${item.netTotal.toInt()}*\n")
        }
        sb.append("━━━━━━━━━━━━━━━━━━━\n")
        sb.append("✅ *NET QUOTE VALUE: Rs. ${quote.totalNetPkr.toInt()} PKR*\n")
        if (quote.notes.isNotBlank()) {
            sb.append("📝 Note: ${quote.notes}\n")
        }
        sb.append("Please confirm today's purchasing rate at Eid Gah Road Pakpattan.")
        contactPreferredDealerWhatsApp(context, sb.toString())
    }

    fun addCustomLotItem(name: String, unit: String, pricePkr: Double, quantity: Double, deduction: Double) {
        val cleanName = name.trim().take(120)
        if (cleanName.isBlank()) return
        val safePrice = InputSanitizer.safeFiniteDouble(pricePkr, fallback = 0.0, min = 0.0, max = 100_000_000.0)
        val safeQty = InputSanitizer.safeFiniteDouble(quantity, fallback = 1.0, min = 0.1, max = 100_000.0)
        val safeDed = InputSanitizer.safeFiniteDouble(deduction, fallback = 0.0, min = 0.0, max = 90.0)
        val current = _lotItems.value.toMutableList()
        current.add(
            ScrapLotItem(
                id = UUID.randomUUID().toString(),
                name = cleanName,
                unit = unit.trim().ifBlank { "Piece" }.take(24),
                unitPricePkr = safePrice,
                quantity = safeQty,
                deductionPercent = safeDed
            )
        )
        _lotItems.value = current
    }

    fun removeLotItem(id: String) {
        _lotItems.value = _lotItems.value.filter { it.id != id }
    }

    fun updateLotItemQuantity(id: String, newQuantity: Double) {
        val safeQty = InputSanitizer.safeFiniteDouble(newQuantity, fallback = 1.0, min = 0.1, max = 100_000.0)
        _lotItems.value = _lotItems.value.map {
            if (it.id == id) it.copy(quantity = safeQty) else it
        }
    }

    fun clearLot() {
        _lotItems.value = emptyList()
    }

    val totalGrossPkr: Double
        get() = _lotItems.value.sumOf { InputSanitizer.safeFiniteDouble(it.grossTotal, fallback = 0.0, min = 0.0, max = 1_000_000_000.0) }

    val totalDeductionPkr: Double
        get() = _lotItems.value.sumOf { InputSanitizer.safeFiniteDouble(it.deductionAmount, fallback = 0.0, min = 0.0, max = 1_000_000_000.0) }

    val totalNetPkr: Double
        get() = _lotItems.value.sumOf { InputSanitizer.safeFiniteDouble(it.netTotal, fallback = 0.0, min = 0.0, max = 1_000_000_000.0) }

    // Customers Management & POS Invoices
    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers.asStateFlow()

    private val _selectedCustomer = MutableStateFlow<Customer?>(null)
    val selectedCustomer: StateFlow<Customer?> = _selectedCustomer.asStateFlow()

    private val _posInvoices = MutableStateFlow<List<PosInvoice>>(emptyList())
    val posInvoices: StateFlow<List<PosInvoice>> = _posInvoices.asStateFlow()

    fun loadCustomers(context: Context) {
        if (_isAdminMode.value) {
            val loaded = PreferencesManager.loadCustomers(context)
            _customers.value = loaded
            if (_selectedCustomer.value == null && loaded.isNotEmpty()) {
                _selectedCustomer.value = loaded.firstOrNull()
            }
            _posInvoices.value = PreferencesManager.loadInvoices(context)
            _dispatches.value = PreferencesManager.loadDispatches(context)
            _profitEntries.value = PreferencesManager.loadProfitEntries(context)
        } else {
            _customers.value = emptyList()
            _selectedCustomer.value = null
            _posInvoices.value = emptyList()
            _dispatches.value = emptyList()
            _profitEntries.value = emptyList()
        }
    }

    fun selectCustomer(customer: Customer?) {
        _selectedCustomer.value = customer
    }

    fun addOrUpdateCustomer(context: Context, customer: Customer) {
        if (!_isAdminMode.value) return
        val current = _customers.value.toMutableList()
        val index = current.indexOfFirst { it.id == customer.id }
        if (index >= 0) {
            current[index] = customer
        } else {
            current.add(0, customer)
        }
        _customers.value = current
        _selectedCustomer.value = customer
        PreferencesManager.saveCustomers(context, current)

        val repo = userDataRepository
        if (repo != null && currentFirebaseUser() != null) {
            viewModelScope.launch {
                repo.saveCustomer(customer)
            }
        }
    }

    fun deleteCustomer(context: Context, id: String) {
        if (!_isAdminMode.value) return
        val current = _customers.value.toMutableList()
        current.removeAll { it.id == id }
        _customers.value = current
        if (_selectedCustomer.value?.id == id) {
            _selectedCustomer.value = current.firstOrNull()
        }
        PreferencesManager.saveCustomers(context, current)

        val repo = userDataRepository
        if (repo != null && currentFirebaseUser() != null) {
            viewModelScope.launch {
                repo.deleteCustomer(id)
            }
        }
    }

    fun generatePosInvoice(
        context: Context,
        customerName: String,
        customerPhone: String,
        customerCity: String,
        transactionType: String,
        paymentStatus: String,
        amountPaid: Double
    ): PosInvoice {
        val currentItems = _lotItems.value.toList()
        val gross = InputSanitizer.safeFiniteDouble(totalGrossPkr)
        val ded = InputSanitizer.safeFiniteDouble(totalDeductionPkr)
        val net = InputSanitizer.safeFiniteDouble(totalNetPkr)
        val safePaid = InputSanitizer.safeFiniteDouble(amountPaid)
        val balance = (net - safePaid).coerceAtLeast(0.0)

        val invoiceId = "MLK-" + (System.currentTimeMillis() % 1000000) + "-" + (100..999).random()
        val invoice = PosInvoice(
            invoiceId = invoiceId,
            customerName = customerName.ifBlank { "Walk-in Scrap Seller" },
            customerPhone = customerPhone.ifBlank { "N/A" },
            customerCity = customerCity.ifBlank { "Pakpattan" },
            transactionType = transactionType,
            paymentStatus = paymentStatus,
            timestamp = System.currentTimeMillis(),
            items = currentItems,
            grossTotalPkr = gross,
            totalDeductionPkr = ded,
            netPayablePkr = net,
            amountPaidPkr = safePaid,
            balanceDuePkr = balance
        )

        if (_isAdminMode.value) {
            val invList = _posInvoices.value.toMutableList()
            invList.add(0, invoice)
            _posInvoices.value = invList
            PreferencesManager.saveInvoices(context, invList)

            val repo = userDataRepository
            if (repo != null && currentFirebaseUser() != null) {
                viewModelScope.launch {
                    repo.saveInvoice(invoice)
                }
            }

            val cust = _selectedCustomer.value
            if (cust != null) {
                val updatedCust = cust.copy(
                    totalPurchasedPkr = cust.totalPurchasedPkr + net,
                    balanceDuePkr = cust.balanceDuePkr + balance
                )
                addOrUpdateCustomer(context, updatedCust)
            }
        }

        return invoice
    }

    fun shareInvoiceSlipWhatsApp(context: Context, invoice: PosInvoice, toPhone: String? = null) {
        val sb = StringBuilder()
        sb.append("🧾 *MALIK MOBILE IC SCRAP DEALERS - POS BILL*\n")
        sb.append("📍 *Location:* ${ScrapRepository.DEALER_LOCATION}\n")
        sb.append("📞 Ali Malik: ${ScrapRepository.DEALER_PHONE_1} | Ali Shan: ${ScrapRepository.DEALER_PHONE_2} | Malik Rizwan: ${ScrapRepository.DEALER_PHONE_3}\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("🔹 *Bill No:* ${invoice.invoiceId}\n")
        sb.append("👤 *Customer:* ${invoice.customerName} (${invoice.customerCity})\n")
        sb.append("📱 *Phone:* ${invoice.customerPhone}\n")
        sb.append("📌 *Type:* ${invoice.transactionType} | *Payment:* ${invoice.paymentStatus}\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        invoice.items.forEachIndexed { idx, itm ->
            sb.append("${idx + 1}. *${itm.name}*\n")
            sb.append("   • ${itm.quantity} ${itm.unit} @ Rs. ${itm.unitPricePkr.toInt()}\n")
            if (itm.deductionPercent > 0) {
                sb.append("   • Deduction: ${itm.deductionPercent}% (-Rs. ${itm.deductionAmount.toInt()})\n")
            }
            sb.append("   • Subtotal: *Rs. ${itm.netTotal.toInt()}*\n")
        }
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("💰 *Gross Total: Rs. ${invoice.grossTotalPkr.toInt()} PKR*\n")
        if (invoice.totalDeductionPkr > 0) {
            sb.append("📉 *Total Deductions: -Rs. ${invoice.totalDeductionPkr.toInt()} PKR*\n")
        }
        sb.append("✅ *NET PAYABLE: Rs. ${invoice.netPayablePkr.toInt()} PKR*\n")
        sb.append("💵 *Amount Paid: Rs. ${invoice.amountPaidPkr.toInt()} PKR*\n")
        if (invoice.balanceDuePkr > 0) {
            sb.append("⚠️ *Balance Due (ادھار): Rs. ${invoice.balanceDuePkr.toInt()} PKR*\n")
        }
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("Shukriya for trading with Malik IC Scrap! Direct Mandi Rates verified.")

        val targetPhone = resolveWhatsAppNumber(toPhone.orEmpty())
        openWhatsApp(context, targetPhone, ScrapRepository.DEALER_PHONE_1, sb.toString())
    }

    fun shareCustomerLedgerWhatsApp(context: Context, customer: Customer) {
        val customerInvoices = _posInvoices.value.filter {
            it.customerName.equals(customer.name, ignoreCase = true) ||
                (customer.phone.isNotBlank() && customer.phone != "N/A" && it.customerPhone == customer.phone)
        }
        val sb = StringBuilder()
        sb.append("📒 *MALIK MOBILE IC - CUSTOMER KHATA STATEMENT*\n")
        sb.append("📍 *Location:* ${ScrapRepository.DEALER_LOCATION}\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("👤 *Customer:* ${customer.name}\n")
        if (customer.shopName.isNotBlank()) {
            sb.append("🏪 *Shop:* ${customer.shopName}\n")
        }
        sb.append("📱 *Phone:* ${customer.phone.ifBlank { "N/A" }} | 🏙️ *City:* ${customer.city}\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("💼 *Total Trade Volume:* Rs. ${customer.totalPurchasedPkr.toInt()} PKR\n")
        if (customer.balanceDuePkr > 0) {
            sb.append("⚠️ *PENDING UDHAAR (واجب الادا بقایا): Rs. ${customer.balanceDuePkr.toInt()} PKR*\n")
        } else {
            sb.append("✅ *Balance Status:* Clear (کوئی ادھار باقی نہیں)\n")
        }
        if (customerInvoices.isNotEmpty()) {
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
            sb.append("🧾 *Recent Invoices (${customerInvoices.size}):*\n")
            customerInvoices.take(5).forEachIndexed { idx, inv ->
                sb.append("${idx + 1}. ${inv.invoiceId} • Rs. ${inv.netPayablePkr.toInt()} (${inv.paymentStatus})")
                if (inv.balanceDuePkr > 0) {
                    sb.append(" | Due: Rs. ${inv.balanceDuePkr.toInt()}")
                }
                sb.append("\n")
            }
        }
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("📞 Contact: Ali Malik (${ScrapRepository.DEALER_PHONE_1}) / Ali Shan (${ScrapRepository.DEALER_PHONE_2})")

        val waNumber = resolveWhatsAppNumber(customer.phone)
        openWhatsApp(context, waNumber, customer.phone.ifBlank { ScrapRepository.DEALER_PHONE_1 }, sb.toString())
    }

    fun recordCustomerPayment(
        context: Context,
        customer: Customer,
        amountPaidPkr: Double,
        paymentMethod: String,
        sendWhatsAppReceipt: Boolean
    ) {
        if (!_isAdminMode.value) return
        if (!amountPaidPkr.isFinite() || amountPaidPkr <= 0.0) {
            Toast.makeText(context, "Please enter a valid Wasooli amount.", Toast.LENGTH_SHORT).show()
            return
        }

        val previousBalance = customer.balanceDuePkr
        val newBalance = (previousBalance - amountPaidPkr).coerceAtLeast(0.0)
        val updatedCustomer = customer.copy(balanceDuePkr = newBalance)
        addOrUpdateCustomer(context, updatedCustomer)

        Toast.makeText(
            context,
            "Wasooli recorded: Rs. ${amountPaidPkr.toInt()} • Remaining Udhaar: Rs. ${newBalance.toInt()}",
            Toast.LENGTH_LONG
        ).show()

        if (sendWhatsAppReceipt) {
            val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            val sb = StringBuilder()
            sb.append("💵 *MALIK MOBILE IC - UDHAAR WASOOLI RECEIPT*\n")
            sb.append("📍 *Location:* ${ScrapRepository.DEALER_LOCATION}\n")
            sb.append("🗓️ *Date:* $dateStr\n")
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
            sb.append("👤 *Customer:* ${customer.name}\n")
            if (customer.shopName.isNotBlank()) {
                sb.append("🏪 *Shop:* ${customer.shopName}\n")
            }
            sb.append("🏙️ *City:* ${customer.city}\n")
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
            sb.append("📌 *Previous Udhaar (سابقہ ادھار):* Rs. ${previousBalance.toInt()} PKR\n")
            sb.append("✅ *Amount Received (وصول شدہ رقم):* Rs. ${amountPaidPkr.toInt()} PKR\n")
            sb.append("💳 *Payment Method:* $paymentMethod\n")
            if (newBalance > 0) {
                sb.append("⚠️ *Remaining Udhaar (بقایا ادھار):* Rs. ${newBalance.toInt()} PKR\n")
            } else {
                sb.append("🎉 *Balance Status:* ALL CLEAR (مکمل کھاتہ صاف)\n")
            }
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
            sb.append("Shukriya! Ali Malik (${ScrapRepository.DEALER_PHONE_1}) | Ali Shan (${ScrapRepository.DEALER_PHONE_2})")

            val waNumber = resolveWhatsAppNumber(customer.phone)
            openWhatsApp(context, waNumber, customer.phone.ifBlank { ScrapRepository.DEALER_PHONE_1 }, sb.toString())
        }
    }

    private fun resolveWhatsAppNumber(phone: String): String {
        return InputSanitizer.normalizeWhatsAppNumber(phone, ScrapRepository.DEALER_WHATSAPP_1)
    }


    // External Dealer Integrations (Malik Mobile IC Scrap Dealers - Ali Malik & Ali Shan)
    fun contactAliMalikWhatsApp(context: Context, customMessage: String? = null) {
        val defaultMsg = "Assalam-o-Alaikum Ali Malik bhai (Malik Mobile IC Scrap Dealers),\n\nI am contacting you regarding mobile scrap boards & IC rates at Eid Gah Road, Pakpattan. Please provide today's best purchasing quotation."
        val message = customMessage ?: defaultMsg
        openWhatsApp(context, ScrapRepository.DEALER_WHATSAPP_1, ScrapRepository.DEALER_PHONE_1, message)
    }

    fun dialAliMalik(context: Context) {
        dialPhone(context, ScrapRepository.DEALER_PHONE_1)
    }

    fun contactAliShanWhatsApp(context: Context, customMessage: String? = null) {
        val defaultMsg = "Assalam-o-Alaikum Ali Shan bhai (Malik Mobile IC Scrap Dealers),\n\nI am contacting you regarding mobile scrap boards & IC rates at Eid Gah Road, Pakpattan. Please provide today's best purchasing quotation."
        val message = customMessage ?: defaultMsg
        openWhatsApp(context, ScrapRepository.DEALER_WHATSAPP_2, ScrapRepository.DEALER_PHONE_2, message)
    }

    fun dialAliShan(context: Context) {
        dialPhone(context, ScrapRepository.DEALER_PHONE_2)
    }

    fun contactMalikRizwanWhatsApp(context: Context, customMessage: String? = null) {
        val defaultMsg = "Assalam-o-Alaikum Malik Rizwan bhai (Malik Mobile IC Scrap Dealers),\n\nI am contacting you regarding mobile scrap boards & IC rates at Eid Gah Road, Pakpattan. Please provide today's best purchasing quotation."
        val message = customMessage ?: defaultMsg
        openWhatsApp(context, ScrapRepository.DEALER_WHATSAPP_3, ScrapRepository.DEALER_PHONE_3, message)
    }

    fun dialMalikRizwan(context: Context) {
        dialPhone(context, ScrapRepository.DEALER_PHONE_3)
    }

    private fun openWhatsApp(context: Context, whatsappNumber: String, fallbackPhone: String, message: String) {
        val safeNumber = InputSanitizer.normalizeWhatsAppNumber(whatsappNumber, ScrapRepository.DEALER_WHATSAPP_1)
        try {
            val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.toString())
            val uri = Uri.parse("https://wa.me/$safeNumber?text=$encoded")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open WhatsApp. Dialing $fallbackPhone directly...", Toast.LENGTH_SHORT).show()
            dialPhone(context, fallbackPhone)
        }
    }

    private fun dialPhone(context: Context, phone: String) {
        val safePhone = InputSanitizer.sanitizeDialPhone(phone)
        if (safePhone.isBlank()) {
            Toast.makeText(context, "No valid phone number provided.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", safePhone, null))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Phone: $safePhone", Toast.LENGTH_LONG).show()
        }
    }

    fun shareLotToWhatsApp(context: Context, toAliShan: Boolean = false, toMalikRizwan: Boolean = false) {
        val items = _lotItems.value
        if (items.isEmpty()) {
            Toast.makeText(context, "Please add items to your lot first", Toast.LENGTH_SHORT).show()
            return
        }

        val sb = StringBuilder()
        sb.append("📋 *MALIK MOBILE IC SCRAP DEALERS*\n")
        sb.append("📍 *Location:* ${ScrapRepository.DEALER_LOCATION}\n")
        sb.append("📞 Ali Malik: ${ScrapRepository.DEALER_PHONE_1} | Ali Shan: ${ScrapRepository.DEALER_PHONE_2} | Malik Rizwan: ${ScrapRepository.DEALER_PHONE_3}\n")
        sb.append("━━━━━━━━━━━━━━━━━━━\n\n")

        items.forEachIndexed { index, item ->
            sb.append("${index + 1}. *${item.name}*\n")
            sb.append("   • Qty: ${item.quantity} ${item.unit} @ Rs. ${item.unitPricePkr.toInt()}\n")
            if (item.deductionPercent > 0) {
                sb.append("   • Deduction: ${item.deductionPercent}% (-Rs. ${item.deductionAmount.toInt()})\n")
            }
            sb.append("   • Net: *Rs. ${item.netTotal.toInt()}*\n\n")
        }

        sb.append("━━━━━━━━━━━━━━━━━━━\n")
        sb.append("💰 *Gross Total: Rs. ${totalGrossPkr.toInt()}*\n")
        sb.append("📉 *Total Deductions: Rs. ${totalDeductionPkr.toInt()}*\n")
        sb.append("✅ *NET PAYABLE: Rs. ${totalNetPkr.toInt()} PKR*\n\n")
        sb.append("Please confirm if you accept this scrap lot for purchase at Eid Gah Road Pakpattan. Thank you!")

        if (toMalikRizwan) {
            contactMalikRizwanWhatsApp(context, sb.toString())
        } else if (toAliShan) {
            contactAliShanWhatsApp(context, sb.toString())
        } else {
            contactAliMalikWhatsApp(context, sb.toString())
        }
    }

    // =========================================================================
    // FEATURES 2 - 7 STATE FLOWS & BUSINESS ACTIONS
    // =========================================================================

    // Feature 2: Missing-IC & Dead Board Lot Grader
    fun addGradedBoardLot(summary: BoardLotGradingSummary) {
        if (summary.totalCount <= 0 || summary.netPayablePkr <= 0.0) return
        val breakdownLabel = buildString {
            append("${summary.boardTypeName} (${summary.totalCount} pcs: ${summary.freshFullCount} Full")
            if (summary.strippedMissingIcCount > 0) {
                append(", ${summary.strippedMissingIcCount} Stripped @${summary.strippedPayoutPercent}%")
            }
            if (summary.waterBurntCount > 0) {
                append(", ${summary.waterBurntCount} Burnt @${summary.waterBurntPayoutPercent}%")
            }
            append(")")
        }
        val current = _lotItems.value.toMutableList()
        current.add(
            ScrapLotItem(
                id = UUID.randomUUID().toString(),
                name = breakdownLabel,
                unit = "Lot",
                unitPricePkr = InputSanitizer.safeFiniteDouble(summary.netPayablePkr),
                quantity = 1.0,
                deductionPercent = 0.0,
                notes = "Base Rs. ${summary.baseRatePkr.roundToInt()}/pc • Avg Rs. ${summary.effectiveAverageRatePkr.roundToInt()}/pc"
            )
        )
        _lotItems.value = current
    }

    fun shareBoardGradingProofWhatsApp(context: Context, summary: BoardLotGradingSummary) {
        contactPreferredDealerWhatsApp(context, summary.formatWhatsAppProof())
    }

    // Feature 3: Hands-Free Voice-to-Bill Lot Builder
    fun addVoiceParsedItems(items: List<ParsedVoiceLotItem>) {
        if (items.isEmpty()) return
        items.forEach { parsed ->
            addRateToLot(
                item = parsed.rateItem.copy(unit = parsed.unit),
                quantity = parsed.quantity
            )
        }
    }

    // Feature 4: Admin Parcel Dispatches & Bilty Tracker (Cloud + Encrypted Admin Cache)
    private val _dispatches = MutableStateFlow<List<DispatchBiltyRecord>>(emptyList())
    val dispatches: StateFlow<List<DispatchBiltyRecord>> = _dispatches.asStateFlow()

    fun addOrUpdateDispatch(context: Context, record: DispatchBiltyRecord) {
        if (!_isAdminMode.value) return
        val sanitized = record.copy(
            id = InputSanitizer.sanitizeDocId(record.id, "DSP-${UUID.randomUUID().toString().take(8).uppercase()}"),
            lotCode = record.lotCode.trim().ifBlank { "LOT-1" }.take(80),
            biltyNumber = record.biltyNumber.trim().take(80),
            transportAdda = record.transportAdda.trim().take(120),
            destinationCity = record.destinationCity.trim().ifBlank { "Lahore" }.take(80),
            recipientName = record.recipientName.trim().take(120),
            recipientPhone = InputSanitizer.sanitizeDialPhone(record.recipientPhone).take(40),
            bagCount = record.bagCount.coerceIn(0, 10_000),
            weightKg = InputSanitizer.safeFiniteDouble(record.weightKg, fallback = 0.0, min = 0.0, max = 100_000.0),
            declaredValuePkr = InputSanitizer.safeFiniteDouble(record.declaredValuePkr, fallback = 0.0, min = 0.0, max = 100_000_000.0),
            notes = record.notes.trim().take(600),
            timestamp = record.timestamp.coerceAtLeast(0L)
        )
        val current = _dispatches.value.toMutableList()
        val idx = current.indexOfFirst { it.id == sanitized.id }
        if (idx >= 0) {
            current[idx] = sanitized
        } else {
            current.add(0, sanitized)
        }
        _dispatches.value = current
        PreferencesManager.saveDispatches(context.applicationContext, current)

        val repo = userDataRepository
        if (repo != null && currentFirebaseUser() != null) {
            viewModelScope.launch {
                repo.saveDispatch(sanitized)
            }
        }
    }

    fun advanceDispatchStatus(context: Context, dispatchId: String) {
        if (!_isAdminMode.value) return
        val target = _dispatches.value.firstOrNull { it.id == dispatchId } ?: return
        val next = target.status.nextStatus()
        if (next == target.status) return
        addOrUpdateDispatch(context, target.copy(status = next))
    }

    fun deleteDispatch(context: Context, dispatchId: String) {
        if (!_isAdminMode.value) return
        val updated = _dispatches.value.filterNot { it.id == dispatchId }
        _dispatches.value = updated
        PreferencesManager.saveDispatches(context.applicationContext, updated)

        val repo = userDataRepository
        if (repo != null && currentFirebaseUser() != null) {
            viewModelScope.launch {
                repo.deleteDispatch(dispatchId)
            }
        }
    }

    fun shareDispatchBiltyWhatsApp(context: Context, record: DispatchBiltyRecord) {
        val sb = StringBuilder()
        sb.append("🚚 *MALIK MOBILE IC — DISPATCH & BILTY SLIP*\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("📦 *Lot Code:* ${record.lotCode}\n")
        if (record.biltyNumber.isNotBlank()) {
            sb.append("🧾 *Bilty / Adda Slip #:* ${record.biltyNumber}\n")
        }
        if (record.transportAdda.isNotBlank()) {
            sb.append("🚌 *Transport Adda:* ${record.transportAdda}\n")
        }
        sb.append("🏙️ *Destination:* ${record.destinationCity}\n")
        sb.append("🛍️ *Bags / Cartons:* ${record.bagCount} | *Weight:* ${record.weightKg} KG\n")
        sb.append("💰 *Declared Value:* Rs. ${record.declaredValuePkr.roundToInt()} PKR\n")
        sb.append("📌 *Current Status:* ${record.status.badgeEmoji} ${record.status.labelEn} (${record.status.labelUr})\n")
        if (record.recipientName.isNotBlank()) {
            sb.append("👤 *Party:* ${record.recipientName}\n")
        }
        if (record.notes.isNotBlank()) {
            sb.append("📝 *Note:* ${record.notes}\n")
        }
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("Sent via Malik Mobile IC Scrap Dealers • ${ScrapRepository.DEALER_PHONE_1}")

        val targetPhone = InputSanitizer.normalizeWhatsAppNumber(
            record.recipientPhone,
            ScrapRepository.DEALER_WHATSAPP_1
        )
        openWhatsApp(context, targetPhone, record.recipientPhone.ifBlank { ScrapRepository.DEALER_PHONE_1 }, sb.toString())
    }

    // Feature 5: Customer Target Rate Watchlist Alerts
    private val _rateAlerts = MutableStateFlow<List<RateAlertRule>>(emptyList())
    val rateAlerts: StateFlow<List<RateAlertRule>> = _rateAlerts.asStateFlow()

    private val _triggeredAlerts = MutableStateFlow<List<TriggeredRateAlert>>(emptyList())
    val triggeredAlerts: StateFlow<List<TriggeredRateAlert>> = _triggeredAlerts.asStateFlow()

    private val _dismissedAlertBanner = MutableStateFlow(false)
    val dismissedAlertBanner: StateFlow<Boolean> = _dismissedAlertBanner.asStateFlow()

    fun addRateAlertRule(
        context: Context,
        item: ScrapRateItem,
        targetPricePkr: Double,
        triggerWhenAbove: Boolean = true
    ) {
        val safeTarget = InputSanitizer.safeFiniteDouble(targetPricePkr, fallback = item.pricePkr, min = 1.0, max = 100_000_000.0)
        val rule = RateAlertRule(
            id = "ALT-" + UUID.randomUUID().toString().take(8).uppercase(),
            rateItemId = item.id,
            itemName = item.name,
            targetPricePkr = safeTarget,
            triggerWhenAbove = triggerWhenAbove,
            isActive = true
        )
        val updated = listOf(rule) + _rateAlerts.value.filterNot {
            it.rateItemId == item.id && it.triggerWhenAbove == triggerWhenAbove
        }
        _rateAlerts.value = updated
        _dismissedAlertBanner.value = false
        PreferencesManager.saveRateAlerts(context.applicationContext, updated)
        evaluatePriceAlerts(context.applicationContext)
    }

    fun toggleRateAlertRule(context: Context, ruleId: String) {
        val updated = _rateAlerts.value.map {
            if (it.id == ruleId) it.copy(isActive = !it.isActive) else it
        }
        _rateAlerts.value = updated
        PreferencesManager.saveRateAlerts(context.applicationContext, updated)
        evaluatePriceAlerts(context.applicationContext)
    }

    fun deleteRateAlertRule(context: Context, ruleId: String) {
        val updated = _rateAlerts.value.filterNot { it.id == ruleId }
        _rateAlerts.value = updated
        PreferencesManager.saveRateAlerts(context.applicationContext, updated)
        evaluatePriceAlerts(context.applicationContext)
    }

    fun dismissTriggeredAlertBanner() {
        _dismissedAlertBanner.value = true
    }

    fun evaluatePriceAlerts(context: Context) {
        val rules = _rateAlerts.value
        if (rules.isEmpty()) {
            _triggeredAlerts.value = emptyList()
            return
        }
        val cityRates = ScrapRepository.getRatesForCity(_selectedCity.value).associateBy { it.id }
        val now = System.currentTimeMillis()
        val cooldownMs = 6L * 60L * 60L * 1000L
        val triggeredList = mutableListOf<TriggeredRateAlert>()
        val newlyTriggeredNames = mutableListOf<String>()
        var updatedAnyTimestamp = false

        val nextRules = rules.map { rule ->
            if (!rule.isActive) return@map rule
            val currentRate = cityRates[rule.rateItemId] ?: return@map rule
            val hit = if (rule.triggerWhenAbove) {
                currentRate.pricePkr >= rule.targetPricePkr
            } else {
                currentRate.pricePkr <= rule.targetPricePkr
            }
            if (hit) {
                triggeredList.add(TriggeredRateAlert(rule = rule, currentPricePkr = currentRate.pricePkr))
                val lastSent = rule.lastTriggeredAt ?: 0L
                if (now - lastSent > cooldownMs) {
                    newlyTriggeredNames.add("${rule.itemName} (Rs. ${currentRate.pricePkr.roundToInt()})")
                    updatedAnyTimestamp = true
                    rule.copy(lastTriggeredAt = now)
                } else {
                    rule
                }
            } else {
                rule
            }
        }

        _triggeredAlerts.value = triggeredList
        if (updatedAnyTimestamp) {
            _rateAlerts.value = nextRules
            _dismissedAlertBanner.value = false
            PreferencesManager.saveRateAlerts(context.applicationContext, nextRules)
            RateAlertNotifier.notifyTargetRateAlerts(
                context = context.applicationContext,
                triggeredNames = newlyTriggeredNames,
                isUrdu = _isUrdu.value
            )
        }
    }

    fun bookTriggeredAlertWhatsApp(context: Context, triggered: TriggeredRateAlert) {
        val dir = if (triggered.rule.triggerWhenAbove) "reached target >= " else "dropped to <= "
        val msg = "Assalam-o-Alaikum, Malik Mobile IC! Rate alert hit for *${triggered.rule.itemName}* ($dir Rs. ${triggered.rule.targetPricePkr.roundToInt()}). Today's ${_selectedCity.value.cityName} rate is *Rs. ${triggered.currentPricePkr.roundToInt()}*. I want to lock/book my scrap lot at this rate!"
        contactPreferredDealerWhatsApp(context, msg)
    }

    // Feature 6: Admin Purchase-vs-Sale & Expense Profit Ledger
    private val _profitEntries = MutableStateFlow<List<ProfitLedgerEntry>>(emptyList())
    val profitEntries: StateFlow<List<ProfitLedgerEntry>> = _profitEntries.asStateFlow()

    fun addProfitEntry(context: Context, entry: ProfitLedgerEntry) {
        if (!_isAdminMode.value) return
        if (!entry.amountPkr.isFinite() || entry.amountPkr <= 0.0) return
        val sanitized = entry.copy(
            id = InputSanitizer.sanitizeDocId(entry.id, "PRF-${UUID.randomUUID().toString().take(8).uppercase()}"),
            title = entry.title.trim().ifBlank { entry.entryType.labelEn }.take(160),
            category = entry.category.trim().ifBlank { "General" }.take(80),
            amountPkr = InputSanitizer.safeFiniteDouble(entry.amountPkr, fallback = 1.0, min = 0.01, max = 100_000_000.0),
            notes = entry.notes.trim().take(600),
            timestamp = entry.timestamp.coerceAtLeast(0L)
        )
        val updated = listOf(sanitized) + _profitEntries.value.filterNot { it.id == sanitized.id }
        _profitEntries.value = updated
        PreferencesManager.saveProfitEntries(context.applicationContext, updated)

        val repo = userDataRepository
        if (repo != null && currentFirebaseUser() != null) {
            viewModelScope.launch {
                repo.saveProfitEntry(sanitized)
            }
        }
    }

    fun deleteProfitEntry(context: Context, entryId: String) {
        if (!_isAdminMode.value) return
        val updated = _profitEntries.value.filterNot { it.id == entryId }
        _profitEntries.value = updated
        PreferencesManager.saveProfitEntries(context.applicationContext, updated)

        val repo = userDataRepository
        if (repo != null && currentFirebaseUser() != null) {
            viewModelScope.launch {
                repo.deleteProfitEntry(entryId)
            }
        }
    }

    // Feature 7: VIP Loyalty Bonus Application on POS Lot
    fun applyVipBonusToCurrentLot(customer: Customer): Boolean {
        val status = CustomerLoyaltyEngine.evaluate(customer)
        if (status.tier == LoyaltyTier.STANDARD) return false
        val nonBonusItems = _lotItems.value.filterNot { it.name.startsWith("VIP Loyalty Bonus") }
        if (nonBonusItems.isEmpty()) return false

        // Waive deductions to 0% for VIP tier partners and add transparent tier bonus line
        val zeroedItems = nonBonusItems.map { it.copy(deductionPercent = 0.0) }
        val rawTotal = zeroedItems.sumOf { InputSanitizer.safeFiniteDouble(it.netTotal, fallback = 0.0, min = 0.0, max = 100_000_000.0) }
        val baseTotal = InputSanitizer.safeFiniteDouble(rawTotal, fallback = 0.0, min = 0.0, max = 100_000_000.0)
        val rawBonus = baseTotal * (status.tier.bonusPercent / 100.0)
        val bonusAmount = InputSanitizer.safeFiniteDouble(rawBonus, fallback = 0.0, min = 0.0, max = 100_000_000.0)
            .roundToInt()
            .toDouble()

        val finalList = if (bonusAmount > 0.0) {
            zeroedItems + ScrapLotItem(
                id = UUID.randomUUID().toString(),
                name = "VIP Loyalty Bonus (${status.tier.emoji} ${status.tier.titleEn} +${status.tier.bonusPercent}%)",
                unit = "Bonus",
                unitPricePkr = bonusAmount,
                quantity = 1.0,
                deductionPercent = 0.0,
                notes = "0% Moisture/Cut + ${status.tier.bonusPercent}% Tier Volume Reward"
            )
        } else {
            zeroedItems
        }
        _lotItems.value = finalList
        return true
    }

    // Personal Customer VIP Loyalty Card State (Works for all customers & regular dealers)
    private val _personalLoyaltyStatus = MutableStateFlow(
        CustomerLoyaltyEngine.evaluate(Customer(id = "self", name = "Dealer", phone = ""))
    )
    val personalLoyaltyStatus: StateFlow<CustomerLoyaltyStatus> = _personalLoyaltyStatus.asStateFlow()

    fun recomputePersonalLoyalty(context: Context? = appContextRef) {
        val quotesTotal = _savedQuotes.value.sumOf {
            InputSanitizer.safeFiniteDouble(it.totalNetPkr, fallback = 0.0, min = 0.0, max = 100_000_000.0)
        }
        val persistedVol = context?.let { PreferencesManager.getPersonalTradeVolumePkr(it.applicationContext) } ?: 0.0
        val effectiveVol = maxOf(quotesTotal, persistedVol).coerceIn(0.0, 1_000_000_000.0)
        _personalLoyaltyStatus.value = CustomerLoyaltyEngine.evaluate(
            Customer(
                id = "self",
                name = context?.let { PreferencesManager.getRegisteredCustomerName(it.applicationContext) }?.ifBlank { "Dealer" } ?: "Dealer",
                phone = context?.let { PreferencesManager.getRegisteredCustomerPhone(it.applicationContext) } ?: "",
                totalPurchasedPkr = effectiveVol
            )
        )
    }

    fun recordSellerPhotoQuoteActivity(context: Context, estimatedMidPkr: Double) {
        val appCtx = context.applicationContext
        val safeEst = InputSanitizer.safeFiniteDouble(estimatedMidPkr, fallback = 0.0, min = 0.0, max = 50_000_000.0)
        if (safeEst > 0.0) {
            PreferencesManager.addPersonalTradeVolumePkr(appCtx, safeEst)
            recomputePersonalLoyalty(appCtx)
        }
    }

    fun claimPersonalVipWhatsApp(context: Context) {
        val status = _personalLoyaltyStatus.value
        val name = PreferencesManager.getRegisteredCustomerName(context.applicationContext).ifBlank { "Regular Dealer" }
        val phone = PreferencesManager.getRegisteredCustomerPhone(context.applicationContext)
        val phoneLine = if (phone.isNotBlank()) " ($phone)" else ""
        val msg = buildString {
            append("🏅 *MALIK MOBILE IC — DEALER LOYALTY CHECK-IN*\n")
            append("👤 *Dealer:* $name$phoneLine\n")
            append("🎖️ *Current Tier:* ${status.tier.emoji} ${status.tier.titleEn} (+${status.tier.bonusPercent}% Bonus)\n")
            append("💰 *App Trade/Quote Volume:* Rs. ${status.currentVolumePkr.roundToInt()} PKR\n")
            append("🏙️ *Mandi City:* ${_selectedCity.value.cityName}\n\n")
            append("Assalam-o-Alaikum! I am ready to book a scrap lot with my dealer tier benefits.")
        }
        contactPreferredDealerWhatsApp(context, msg)
    }

    init {
        viewModelScope.launch(startupExceptionHandler) {
            FirestoreIcRepository.searchResult
                .catch { t -> android.util.Log.e("ScrapViewModel", "IC search flow error", t) }
                .collect { result ->
                    if (result is IcFirestoreSearchResult.Found) {
                        val liveChip = IcDecoderEngine.applyLiveRates(result.chip)
                        _decodedChip.value = liveChip
                        val repo = userDataRepository
                        if (repo != null && currentFirebaseUser() != null && _isAdminMode.value && liveChip.partNumber.isNotBlank()) {
                            viewModelScope.launch(startupExceptionHandler) {
                                repo.saveIcHistory(
                                    partNumber = liveChip.partNumber,
                                    manufacturer = liveChip.manufacturer,
                                    chipType = liveChip.chipType,
                                    scrapValuePkr = liveChip.scrapValuePkr
                                )
                            }
                        }
                    }
                }
        }
        viewModelScope.launch(startupExceptionHandler) {
            ScrapRepository.rates
                .catch { t -> android.util.Log.e("ScrapViewModel", "Rates flow error", t) }
                .collect {
                    runCatching {
                        appContextRef?.let { ctx ->
                            evaluatePriceAlerts(ctx)
                            recomputeMarketSignal(ctx)
                        } ?: recomputeMarketSignal(null)
                    }
                }
        }
        viewModelScope.launch(startupExceptionHandler) {
            ScrapRepository.remoteReleaseConfig
                .catch { t -> android.util.Log.e("ScrapViewModel", "Remote config flow error", t) }
                .collect { config ->
                    runCatching { evaluateRemoteReleaseUi(appContextRef, config) }
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        CustomerAnalyticsManager.stopListening()
        CustomerAnalyticsManager.stopHeartbeat()
    }
}
