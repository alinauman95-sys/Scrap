package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapRateItem
import com.example.util.OperationType
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.example.util.InputSanitizer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class FirestoreRatesState {
    object Loading : FirestoreRatesState()
    data class Success(
        val rates: List<ScrapRateItem>,
        val lastUpdated: String,
        val isLive: Boolean,
        val totalCount: Int,
        val averagePricePkr: Double,
        val topGainer: ScrapRateItem?
    ) : FirestoreRatesState()
    data class Error(
        val message: String,
        val cachedRates: List<ScrapRateItem>
    ) : FirestoreRatesState()
}

enum class MobileComponentFilter(val displayName: String, val urduName: String, val emoji: String) {
    ALL("All Components", "تمام پارٹس", "📱"),
    MOTHERBOARDS("Motherboards", "موبائل بورڈز", "🔲"),
    MEMORY_ICS("Memory ICs", "میموری آئی سیز", "💾"),
    PROCESSORS("Processors", "سی پی یو چپس", "⚡"),
    BATTERIES("Batteries", "بیٹریاں (کلو)", "🔋"),
    DISPLAYS_FLEX("Displays & Flex", "پینلز و کیبلز", "🖥️")
}

object FirestoreDailyRatesRepository {

    private const val TAG = "FirestoreDailyRates"
    private const val COLLECTION_RATES = "scrap_rates"

    private var firestore: FirebaseFirestore? = null
    private var snapshotListener: ListenerRegistration? = null

    private val _ratesState = MutableStateFlow<FirestoreRatesState>(FirestoreRatesState.Loading)
    val ratesState: StateFlow<FirestoreRatesState> = _ratesState.asStateFlow()

    private val scope = CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.IO)

    @Synchronized
    fun init(context: Context) {
        try {
            if (firestore == null) {
                FirebaseApp.initializeApp(context.applicationContext)
                val databaseId = context.applicationContext.getString(R.string.firestore_database_id)
                require(databaseId.isNotBlank() && databaseId != "(default)") {
                    "firestore_database_id must not be blank or (default)"
                }
                val app = FirebaseApp.getInstance()
                firestore = FirebaseFirestore.getInstance(app, databaseId)
                Log.d(TAG, "Firestore Daily Rates initialized with database: $databaseId")
            }
            if (snapshotListener == null) {
                startLiveListener(context)
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to initialize Firestore for daily rates", t)
            _ratesState.value = FirestoreRatesState.Error(
                message = t.localizedMessage ?: "Firestore connection failed",
                cachedRates = ScrapRepository.rates.value
            )
        }
    }

    @Synchronized
    fun stopListening() {
        snapshotListener?.remove()
        snapshotListener = null
    }

    /**
     * Connects real-time snapshot listener to Firestore collection
     */
    @Synchronized
    fun startLiveListener(context: Context) {
        val db = firestore ?: return
        val appCtx = context.applicationContext ?: context
        _ratesState.value = FirestoreRatesState.Loading

        snapshotListener?.remove()
        snapshotListener = db.collection(COLLECTION_RATES)
            .orderBy("pricePkr", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, COLLECTION_RATES)
                    Log.w(TAG, "Firestore snapshot error: ${error.message}", error)
                    _ratesState.value = FirestoreRatesState.Error(
                        message = "Offline or listening error: ${error.localizedMessage}",
                        cachedRates = ScrapRepository.rates.value
                    )
                    return@addSnapshotListener
                }

                if (snapshots != null && !snapshots.isEmpty) {
                    val items = mutableListOf<ScrapRateItem>()
                    for (doc in snapshots.documents) {
                        try {
                            val id = doc.getString("id") ?: doc.id
                            val name = doc.getString("name") ?: ""
                            val urduName = doc.getString("urduName") ?: ""
                            val catStr = doc.getString("category") ?: ScrapCategory.MOBILES.name
                            val category = try {
                                ScrapCategory.valueOf(catStr)
                            } catch (e: Exception) {
                                ScrapCategory.MOBILES
                            }
                            val pricePkr = InputSanitizer.safeFiniteDouble(doc.getDouble("pricePkr") ?: 0.0, fallback = 0.0, min = 0.0)
                            val unit = doc.getString("unit") ?: "Piece"
                            val changePkr = InputSanitizer.safeFiniteDouble(doc.getDouble("changePkr") ?: 0.0, fallback = 0.0, min = -10_000_000.0, max = 10_000_000.0)
                            val lowRangePkr = InputSanitizer.safeFiniteDouble(doc.getDouble("lowRangePkr") ?: (pricePkr * 0.9), fallback = pricePkr * 0.9, min = 0.0)
                            val highRangePkr = InputSanitizer.safeFiniteDouble(doc.getDouble("highRangePkr") ?: (pricePkr * 1.1), fallback = pricePkr * 1.1, min = lowRangePkr)
                            val purityOrGrade = doc.getString("purityOrGrade") ?: "Grade A"
                            val description = doc.getString("description") ?: ""
                            val isHotDemand = doc.getBoolean("isHotDemand") ?: false
                            val isFeatured = doc.getBoolean("isFeatured") ?: false

                            items.add(
                                ScrapRateItem(
                                    id = id,
                                    name = name,
                                    urduName = urduName,
                                    category = category,
                                    pricePkr = pricePkr,
                                    unit = unit,
                                    changePkr = changePkr,
                                    lowRangePkr = lowRangePkr,
                                    highRangePkr = highRangePkr,
                                    purityOrGrade = purityOrGrade,
                                    description = description,
                                    isHotDemand = isHotDemand,
                                    isFeatured = isFeatured
                                )
                            )
                        } catch (e: Exception) {
                            Log.w(TAG, "Error parsing doc ${doc.id}", e)
                        }
                    }

                    if (items.isNotEmpty()) {
                        if (ScrapRepository.isNewCatalogPayload(items)) {
                            val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                            val lastUpdated = sdf.format(Date())
                            val avg = items.map { it.pricePkr }.average()
                            val topGainer = items.maxByOrNull { it.changePkr }

                            _ratesState.value = FirestoreRatesState.Success(
                                rates = items,
                                lastUpdated = lastUpdated,
                                isLive = true,
                                totalCount = items.size,
                                averagePricePkr = avg,
                                topGainer = topGainer
                            )

                            // Keep local repository in sync
                            ScrapRepository.mergeCloudRates(items, appCtx)
                        } else {
                            // Cloud still holds legacy pre-v2 docs; show the updated local 82-item baseline
                            val baseline = ScrapRepository.baseRatesSnapshot()
                            _ratesState.value = FirestoreRatesState.Success(
                                rates = baseline,
                                lastUpdated = "Official 82-Item Baseline",
                                isLive = false,
                                totalCount = baseline.size,
                                averagePricePkr = if (baseline.isNotEmpty()) baseline.map { it.pricePkr }.average() else 0.0,
                                topGainer = baseline.maxByOrNull { it.changePkr }
                            )
                            if (FirestoreRateSyncManager.isAdminVerified()) {
                                FirestoreRateSyncManager.replaceAllRatesInCloud(baseline)
                            }
                        }
                    }
                } else if (snapshots != null && snapshots.isEmpty) {
                    // Seed initial baseline mobile components to Firestore
                    seedMobileRatesToFirestore(appCtx)
                }
            }
    }

    /**
     * Seeds initial baseline mobile components if cloud collection is empty
     */
    private fun seedMobileRatesToFirestore(context: Context) {
        val db = firestore ?: return
        if (!FirestoreRateSyncManager.isAdminVerified()) {
            val current = ScrapRepository.rates.value
            _ratesState.value = FirestoreRatesState.Success(
                rates = current,
                lastUpdated = "Local Baseline",
                isLive = false,
                totalCount = current.size,
                averagePricePkr = if (current.isNotEmpty()) current.map { it.pricePkr }.average() else 0.0,
                topGainer = current.maxByOrNull { it.changePkr }
            )
            return
        }
        scope.launch {
            try {
                val currentRates = ScrapRepository.rates.value
                currentRates.chunked(400).forEach { chunk ->
                    val batch = db.batch()
                    for (item in chunk) {
                        val safeId = InputSanitizer.sanitizeDocId(item.id, fallback = "rate_custom")
                        val ref = db.collection(COLLECTION_RATES).document(safeId)
                        val map = hashMapOf(
                            "id" to safeId,
                            "name" to item.name,
                            "urduName" to item.urduName,
                            "category" to item.category.name,
                            "pricePkr" to InputSanitizer.safeFiniteDouble(item.pricePkr, fallback = 0.0, min = 0.0),
                            "unit" to item.unit,
                            "changePkr" to InputSanitizer.safeFiniteDouble(item.changePkr, fallback = 0.0, min = -10_000_000.0, max = 10_000_000.0),
                            "lowRangePkr" to InputSanitizer.safeFiniteDouble(item.lowRangePkr, fallback = 0.0, min = 0.0),
                            "highRangePkr" to InputSanitizer.safeFiniteDouble(item.highRangePkr, fallback = 0.0, min = 0.0),
                            "purityOrGrade" to item.purityOrGrade,
                            "description" to item.description,
                            "isHotDemand" to item.isHotDemand,
                            "isFeatured" to item.isFeatured,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        batch.set(ref, map)
                    }
                    batch.commit().await()
                }
                Log.d(TAG, "Successfully seeded baseline mobile rates to Firestore")
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, COLLECTION_RATES)
                Log.e(TAG, "Failed to seed baseline mobile rates", e)
                val current = ScrapRepository.rates.value
                _ratesState.value = FirestoreRatesState.Success(
                    rates = current,
                    lastUpdated = "Local Baseline",
                    isLive = false,
                    totalCount = current.size,
                    averagePricePkr = if (current.isNotEmpty()) current.map { it.pricePkr }.average() else 0.0,
                    topGainer = current.maxByOrNull { it.changePkr }
                )
            }
        }
    }

    /**
     * Manually triggers a re-fetch from Firestore
     */
    fun refreshRates(context: Context) {
        init(context)
        startLiveListener(context)
    }

    /**
     * Filter items for mobile components
     */
    fun filterMobileRates(
        allRates: List<ScrapRateItem>,
        filter: MobileComponentFilter,
        query: String
    ): List<ScrapRateItem> {
        val queryTrimmed = query.trim().lowercase()

        return allRates.filter { item ->
            val matchesFilter = when (filter) {
                MobileComponentFilter.ALL -> true
                MobileComponentFilter.MOTHERBOARDS -> (item.category == ScrapCategory.MOBILES || item.id.contains("board") || item.name.contains("Board", ignoreCase = true)) && !item.id.startsWith("ic_")
                MobileComponentFilter.MEMORY_ICS -> item.category == ScrapCategory.RAM || item.id.startsWith("ic_") || item.id.startsWith("rate_emcp_") || item.id.startsWith("rate_3ic_") || item.id.startsWith("rate_2ic_") || item.id.startsWith("rate_ic_") || item.id.startsWith("rate_ssd_") || (item.name.contains("Memory", ignoreCase = true) && !item.name.contains("Board", ignoreCase = true))
                MobileComponentFilter.PROCESSORS -> item.category == ScrapCategory.CPU || item.name.contains("Processor", ignoreCase = true) || item.name.contains("CPU", ignoreCase = true)
                MobileComponentFilter.BATTERIES -> item.category == ScrapCategory.POWER_METALS && (item.id.contains("battery") || item.id.startsWith("rate_bat_") || item.name.contains("Battery", ignoreCase = true) || item.name.contains("Cell", ignoreCase = true))
                MobileComponentFilter.DISPLAYS_FLEX -> item.category == ScrapCategory.LCD_PANELS || item.id.contains("lcd") || item.name.contains("Display", ignoreCase = true) || item.name.contains("Flex", ignoreCase = true) || item.name.contains("Panel", ignoreCase = true)
            }

            val matchesQuery = if (queryTrimmed.isEmpty()) {
                true
            } else {
                item.name.lowercase().contains(queryTrimmed) ||
                item.urduName.lowercase().contains(queryTrimmed) ||
                item.description.lowercase().contains(queryTrimmed) ||
                item.purityOrGrade.lowercase().contains(queryTrimmed)
            }

            matchesFilter && matchesQuery
        }
    }
}
