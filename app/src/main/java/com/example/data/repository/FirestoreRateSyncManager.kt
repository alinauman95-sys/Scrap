package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.model.MandiCity
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapRateItem
import com.example.util.InputSanitizer
import com.example.util.OperationType
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

enum class CloudSyncStatus {
    IDLE,
    SYNCING,
    SYNCED,
    OFFLINE,
    ERROR
}

object FirestoreRateSyncManager {

    private const val TAG = "FirestoreRateSync"
    private const val COLLECTION_RATES = "scrap_rates"
    private const val COLLECTION_PROFILE = "dealer_profile"
    private const val DOC_PROFILE = "profile"
    private const val COLLECTION_MULTIPLIERS = "city_multipliers"
    private const val DOC_MULTIPLIERS = "ratios"
    private const val COLLECTION_APP_CONFIG = "app_config"
    private const val DOC_RELEASE = "release"

    private var firestore: FirebaseFirestore? = null
    private var ratesListener: ListenerRegistration? = null
    private var profileListener: ListenerRegistration? = null
    private var multipliersListener: ListenerRegistration? = null
    private var releaseConfigListener: ListenerRegistration? = null

    private val _syncStatus = MutableStateFlow(CloudSyncStatus.IDLE)
    val syncStatus: StateFlow<CloudSyncStatus> = _syncStatus.asStateFlow()

    private val _lastSyncTime = MutableStateFlow("")
    val lastSyncTime: StateFlow<String> = _lastSyncTime.asStateFlow()

    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val isMigratingCatalog = AtomicBoolean(false)

    @Volatile
    private var adminVerified: Boolean = false

    fun setAdminVerified(verified: Boolean) {
        adminVerified = verified
    }

    fun isAdminVerified(): Boolean =
        adminVerified && runCatching { Firebase.auth.currentUser }.getOrNull() != null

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
                Log.d(TAG, "Firestore initialized successfully with database: $databaseId")
            }
            if (ratesListener == null) {
                startListening(context.applicationContext)
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to initialize Firestore", t)
            _syncStatus.value = CloudSyncStatus.ERROR
        }
    }

    @Synchronized
    fun stopListening() {
        ratesListener?.remove()
        ratesListener = null
        profileListener?.remove()
        profileListener = null
        multipliersListener?.remove()
        multipliersListener = null
        releaseConfigListener?.remove()
        releaseConfigListener = null
        _syncStatus.value = CloudSyncStatus.IDLE
    }

    private fun startListening(context: Context) {
        val db = firestore ?: return
        _syncStatus.value = CloudSyncStatus.SYNCING

        // 1. Real-time listener for Scrap Rates catalog (received by all users)
        ratesListener?.remove()
        ratesListener = db.collection(COLLECTION_RATES)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, COLLECTION_RATES)
                    Log.w(TAG, "Listen failed for rates", error)
                    _syncStatus.value = CloudSyncStatus.OFFLINE
                    return@addSnapshotListener
                }

                if (snapshots != null && !snapshots.isEmpty) {
                    val cloudItems = mutableListOf<ScrapRateItem>()
                    for (doc in snapshots.documents) {
                        try {
                            val id = doc.getString("id") ?: doc.id
                            val name = doc.getString("name") ?: ""
                            val urduName = doc.getString("urduName") ?: ""
                            val catString = doc.getString("category") ?: ScrapCategory.MOBILES.name
                            val category = try {
                                ScrapCategory.valueOf(catString)
                            } catch (e: Exception) {
                                ScrapCategory.MOBILES
                            }
                            val pricePkr = doc.getDouble("pricePkr") ?: 0.0
                            val unit = doc.getString("unit") ?: "Piece"
                            val changePkr = doc.getDouble("changePkr") ?: 0.0
                            val lowRangePkr = doc.getDouble("lowRangePkr") ?: (pricePkr * 0.9)
                            val highRangePkr = doc.getDouble("highRangePkr") ?: (pricePkr * 1.1)
                            val purityOrGrade = doc.getString("purityOrGrade") ?: "Grade A"
                            val description = doc.getString("description") ?: ""
                            val isHotDemand = doc.getBoolean("isHotDemand") ?: false
                            val isFeatured = doc.getBoolean("isFeatured") ?: false

                            cloudItems.add(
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
                            Log.w(TAG, "Error parsing item doc: ${doc.id}", e)
                        }
                    }

                    if (cloudItems.isNotEmpty()) {
                        if (ScrapRepository.isNewCatalogPayload(cloudItems)) {
                            ScrapRepository.mergeCloudRates(cloudItems, context)
                            updateSyncSuccess()
                        } else {
                            // Legacy pre-v2 catalog in Firestore: keep local 82 official items intact.
                            // Only verified Admin triggers automatic cloud migration.
                            if (isAdminVerified() && !isMigratingCatalog.get()) {
                                replaceAllRatesInCloud(ScrapRepository.baseRatesSnapshot())
                            } else {
                                updateSyncSuccess()
                            }
                        }
                    }
                } else if (snapshots != null && snapshots.isEmpty) {
                    // Seed initial cloud data only when signed in as verified Admin
                    seedInitialDataToCloud()
                }
            }

        // 2. Real-time listener for Dealer Profile and Broadcast Banner
        profileListener?.remove()
        profileListener = db.collection(COLLECTION_PROFILE).document(DOC_PROFILE)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.GET, "$COLLECTION_PROFILE/$DOC_PROFILE")
                    Log.w(TAG, "Listen failed for profile", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val name = snapshot.getString("dealerName") ?: ScrapRepository.DEALER_NAME
                    val o1Name = snapshot.getString("dealerOwner1") ?: ScrapRepository.DEALER_OWNER_1
                    val o1Phone = snapshot.getString("dealerPhone1") ?: ScrapRepository.DEALER_PHONE_1
                    val o1Wa = snapshot.getString("dealerPhone1Wa") ?: ScrapRepository.DEALER_WHATSAPP_1
                    val o2Name = snapshot.getString("dealerOwner2") ?: ScrapRepository.DEALER_OWNER_2
                    val o2Phone = snapshot.getString("dealerPhone2") ?: ScrapRepository.DEALER_PHONE_2
                    val o2Wa = snapshot.getString("dealerPhone2Wa") ?: ScrapRepository.DEALER_WHATSAPP_2
                    val o3Name = snapshot.getString("dealerOwner3") ?: ScrapRepository.DEALER_OWNER_3
                    val o3Phone = snapshot.getString("dealerPhone3") ?: ScrapRepository.DEALER_PHONE_3
                    val o3Wa = snapshot.getString("dealerPhone3Wa") ?: ScrapRepository.DEALER_WHATSAPP_3
                    val loc = snapshot.getString("dealerLocation") ?: ScrapRepository.DEALER_LOCATION
                    val spec = snapshot.getString("dealerSpecialty") ?: ScrapRepository.DEALER_SPECIALTY
                    val annText = snapshot.getString("announcementText") ?: ""
                    val annEnabled = snapshot.getBoolean("isAnnouncementEnabled") ?: false

                    ScrapRepository.mergeCloudProfile(
                        context = context,
                        name = name,
                        o1Name = o1Name,
                        o1Phone = o1Phone,
                        o1Wa = o1Wa,
                        o2Name = o2Name,
                        o2Phone = o2Phone,
                        o2Wa = o2Wa,
                        location = loc,
                        specialty = spec,
                        announcement = annText,
                        annEnabled = annEnabled,
                        o3Name = o3Name,
                        o3Phone = o3Phone,
                        o3Wa = o3Wa
                    )
                }
            }

        // 3. Real-time listener for Regional Mandi Multipliers
        multipliersListener?.remove()
        multipliersListener = db.collection(COLLECTION_MULTIPLIERS).document(DOC_MULTIPLIERS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.GET, "$COLLECTION_MULTIPLIERS/$DOC_MULTIPLIERS")
                    Log.w(TAG, "Listen failed for multipliers", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val data = snapshot.data
                    if (data != null) {
                        val parsed = mutableMapOf<MandiCity, Double>()
                        for ((key, value) in data) {
                            try {
                                val city = MandiCity.valueOf(key)
                                val rawMult = (value as? Number)?.toDouble() ?: 1.0
                                if (rawMult.isFinite() && rawMult in 0.5..2.0) {
                                    parsed[city] = rawMult
                                }
                            } catch (e: Exception) {
                                // ignore unknown city key
                            }
                        }
                        if (parsed.isNotEmpty()) {
                            ScrapRepository.mergeCloudMultipliers(context, parsed)
                        }
                    }
                }
            }

        // 4. Real-time listener for Remote App Release Config (Public Read -> notifies old clients of new APK/Play update)
        releaseConfigListener?.remove()
        releaseConfigListener = db.collection(COLLECTION_APP_CONFIG).document(DOC_RELEASE)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.GET, "$COLLECTION_APP_CONFIG/$DOC_RELEASE")
                    Log.w(TAG, "Listen failed for app_config/release", error)
                    return@addSnapshotListener
                }
                applyRemoteReleaseSnapshot(context, snapshot)
            }
    }

    private fun applyRemoteReleaseSnapshot(
        context: Context,
        snapshot: DocumentSnapshot?
    ): com.example.data.model.RemoteAppReleaseConfig {
        if (snapshot != null && snapshot.exists()) {
            val code = snapshot.getLong("latestVersionCode")?.toInt()
                ?: com.example.BuildConfig.VERSION_CODE
            val name = snapshot.getString("latestVersionName")
                ?: com.example.BuildConfig.VERSION_NAME
            val message = snapshot.getString("updateMessage") ?: ""
            val url = snapshot.getString("updateDownloadUrl") ?: ""
            val force = snapshot.getBoolean("isForceUpdate") ?: false
            val hideIcRatesForCustomers = snapshot.getBoolean("hideIcSearchRatesForCustomers") ?: true

            ScrapRepository.mergeRemoteReleaseConfig(
                context = context,
                config = com.example.data.model.RemoteAppReleaseConfig(
                    latestVersionCode = code,
                    latestVersionName = name,
                    updateMessage = message,
                    updateDownloadUrl = url,
                    isForceUpdate = force,
                    hideIcSearchRatesForCustomers = hideIcRatesForCustomers
                )
            )
        } else {
            ScrapRepository.mergeRemoteReleaseConfig(context = context, config = null)
        }
        return ScrapRepository.remoteReleaseConfig.value
    }

    /**
     * Fetches the latest app_config/release directly from Firestore server (bypassing stale local cache)
     * so newly updated apps or cleared force-update locks unlock immediately.
     */
    fun refreshRemoteReleaseConfigNow(
        context: Context,
        onComplete: ((Boolean, com.example.data.model.RemoteAppReleaseConfig?, String?) -> Unit)? = null
    ) {
        val appCtx = context.applicationContext ?: context
        if (firestore == null) {
            init(appCtx)
        }
        val db = firestore
        if (db == null) {
            onComplete?.invoke(false, ScrapRepository.remoteReleaseConfig.value, "Firestore not ready yet.")
            return
        }
        val docRef = db.collection(COLLECTION_APP_CONFIG).document(DOC_RELEASE)
        docRef.get(Source.SERVER)
            .addOnSuccessListener { snapshot ->
                val updated = applyRemoteReleaseSnapshot(appCtx, snapshot)
                updateSyncSuccess()
                onComplete?.invoke(true, updated, null)
            }
            .addOnFailureListener { serverErr ->
                docRef.get()
                    .addOnSuccessListener { cached ->
                        val updated = applyRemoteReleaseSnapshot(appCtx, cached)
                        onComplete?.invoke(false, updated, serverErr.localizedMessage)
                    }
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.GET, "$COLLECTION_APP_CONFIG/$DOC_RELEASE")
                        onComplete?.invoke(false, null, e.localizedMessage)
                    }
            }
    }

    private fun updateSyncSuccess() {
        _syncStatus.value = CloudSyncStatus.SYNCED
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        _lastSyncTime.value = sdf.format(Date())
    }

    /**
     * Seeds initial base rates to Firestore when cloud database is empty
     */
    private fun seedInitialDataToCloud() {
        val db = firestore ?: return
        if (!isAdminVerified()) return
        syncScope.launch {
            try {
                val batch = db.batch()
                val currentRates = ScrapRepository.rates.value
                for (item in currentRates) {
                    val safeId = InputSanitizer.sanitizeDocId(item.id, fallback = "rate_${item.hashCode()}")
                    val docRef = db.collection(COLLECTION_RATES).document(safeId)
                    batch.set(docRef, itemToMap(item.copy(id = safeId)))
                }

                // Profile seed
                val profileRef = db.collection(COLLECTION_PROFILE).document(DOC_PROFILE)
                batch.set(
                    profileRef,
                    mapOf(
                        "dealerName" to ScrapRepository.dealerName.value,
                        "dealerOwner1" to ScrapRepository.dealerOwner1.value,
                        "dealerPhone1" to ScrapRepository.dealerPhone1.value,
                        "dealerPhone1Wa" to ScrapRepository.dealerWhatsapp1.value,
                        "dealerOwner2" to ScrapRepository.dealerOwner2.value,
                        "dealerPhone2" to ScrapRepository.dealerPhone2.value,
                        "dealerPhone2Wa" to ScrapRepository.dealerWhatsapp2.value,
                        "dealerOwner3" to ScrapRepository.dealerOwner3.value,
                        "dealerPhone3" to ScrapRepository.dealerPhone3.value,
                        "dealerPhone3Wa" to ScrapRepository.dealerWhatsapp3.value,
                        "dealerLocation" to ScrapRepository.dealerLocation.value,
                        "dealerSpecialty" to ScrapRepository.dealerSpecialty.value,
                        "announcementText" to ScrapRepository.announcementText.value,
                        "isAnnouncementEnabled" to ScrapRepository.isAnnouncementEnabled.value,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                batch.commit()
                    .addOnSuccessListener {
                        Log.d(TAG, "Successfully seeded baseline catalog to Firestore cloud")
                        updateSyncSuccess()
                    }
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.WRITE, COLLECTION_RATES)
                    }
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, COLLECTION_RATES)
                Log.e(TAG, "Error seeding data", e)
            }
        }
    }

    /**
     * Called by Admin when modifying or creating an item. Immediately updates cloud for all users.
     */
    fun pushRateItemToCloud(item: ScrapRateItem) {
        val db = firestore ?: return
        if (!isAdminVerified()) return
        val safeId = InputSanitizer.sanitizeDocId(item.id, fallback = "rate_custom")
        syncScope.launch {
            try {
                db.collection(COLLECTION_RATES).document(safeId)
                    .set(itemToMap(item.copy(id = safeId)), SetOptions.merge())
                    .addOnSuccessListener {
                        Log.d(TAG, "Rate item pushed to cloud: $safeId")
                        updateSyncSuccess()
                    }
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_RATES/$safeId")
                        Log.e(TAG, "Failed to push item to cloud", e)
                    }
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_RATES/$safeId")
                Log.e(TAG, "Exception pushing item", e)
            }
        }
    }

    /**
     * Called by Admin when deleting an item
     */
    fun deleteRateItemFromCloud(id: String) {
        val db = firestore ?: return
        if (!isAdminVerified()) return
        val safeId = InputSanitizer.sanitizeDocId(id, fallback = "")
        if (safeId.isBlank()) return
        syncScope.launch {
            try {
                db.collection(COLLECTION_RATES).document(safeId)
                    .delete()
                    .addOnSuccessListener {
                        Log.d(TAG, "Rate item deleted from cloud: $safeId")
                        updateSyncSuccess()
                    }
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.DELETE, "$COLLECTION_RATES/$safeId")
                    }
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, "$COLLECTION_RATES/$safeId")
                Log.e(TAG, "Exception deleting item", e)
            }
        }
    }

    /**
     * Called by Admin when performing batch updates across categories
     */
    fun pushBatchRatesToCloud(items: List<ScrapRateItem>) {
        val db = firestore ?: return
        if (!isAdminVerified() || items.isEmpty()) return
        syncScope.launch {
            try {
                items.chunked(400).forEach { chunk ->
                    val batch = db.batch()
                    for (item in chunk) {
                        val safeId = InputSanitizer.sanitizeDocId(item.id, fallback = "rate_custom")
                        val docRef = db.collection(COLLECTION_RATES).document(safeId)
                        batch.set(docRef, itemToMap(item.copy(id = safeId)), SetOptions.merge())
                    }
                    batch.commit().await()
                }
                Log.d(TAG, "Batch rates pushed to cloud: ${items.size} items")
                updateSyncSuccess()
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, COLLECTION_RATES)
                Log.e(TAG, "Exception in batch push", e)
            }
        }
    }

    /**
     * Replaces the entire Firestore rates collection with the given catalog,
     * deleting any stale legacy documents that are no longer in the target catalog.
     */
    fun replaceAllRatesInCloud(items: List<ScrapRateItem>) {
        val db = firestore ?: return
        if (!isAdminVerified()) return
        if (!isMigratingCatalog.compareAndSet(false, true)) return
        syncScope.launch {
            try {
                val existingSnapshot = db.collection(COLLECTION_RATES).get().await()
                val sanitizedItems = items.map { item ->
                    val safeId = InputSanitizer.sanitizeDocId(item.id, fallback = "rate_custom")
                    item.copy(id = safeId)
                }
                val targetIds = sanitizedItems.map { it.id }.toSet()
                val staleIds = existingSnapshot.documents.map { it.id }.filter { it !in targetIds }

                val ops = mutableListOf<(com.google.firebase.firestore.WriteBatch) -> Unit>()
                for (staleId in staleIds) {
                    val ref = db.collection(COLLECTION_RATES).document(staleId)
                    ops.add { batch -> batch.delete(ref) }
                }
                for (item in sanitizedItems) {
                    val ref = db.collection(COLLECTION_RATES).document(item.id)
                    val map = itemToMap(item)
                    ops.add { batch -> batch.set(ref, map, SetOptions.merge()) }
                }

                ops.chunked(400).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { op -> op(batch) }
                    batch.commit().await()
                }
                Log.d(TAG, "Replaced cloud rates catalog: ${sanitizedItems.size} items, ${staleIds.size} legacy deleted")
                updateSyncSuccess()
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, COLLECTION_RATES)
                Log.e(TAG, "Exception replacing cloud rates catalog", e)
            } finally {
                isMigratingCatalog.set(false)
            }
        }
    }

    /**
     * Called by Admin when updating business profile and broadcast banner
     */
    fun pushProfileToCloud(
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
        o3Name: String = ScrapRepository.dealerOwner3.value,
        o3Phone: String = ScrapRepository.dealerPhone3.value,
        o3Wa: String = ScrapRepository.dealerWhatsapp3.value
    ) {
        val db = firestore ?: return
        if (!isAdminVerified()) return
        syncScope.launch {
            try {
                val doc = mapOf(
                    "dealerName" to name.trim().ifBlank { ScrapRepository.DEALER_NAME }.take(160),
                    "dealerOwner1" to o1Name.trim().take(100),
                    "dealerPhone1" to o1Phone.trim().take(40),
                    "dealerPhone1Wa" to InputSanitizer.normalizeWhatsAppNumber(o1Wa, ScrapRepository.DEALER_WHATSAPP_1),
                    "dealerOwner2" to o2Name.trim().take(100),
                    "dealerPhone2" to o2Phone.trim().take(40),
                    "dealerPhone2Wa" to InputSanitizer.normalizeWhatsAppNumber(o2Wa, ScrapRepository.DEALER_WHATSAPP_2),
                    "dealerOwner3" to o3Name.trim().take(100),
                    "dealerPhone3" to o3Phone.trim().take(40),
                    "dealerPhone3Wa" to InputSanitizer.normalizeWhatsAppNumber(o3Wa, ScrapRepository.DEALER_WHATSAPP_3),
                    "dealerLocation" to location.trim().ifBlank { ScrapRepository.DEALER_LOCATION }.take(240),
                    "dealerSpecialty" to specialty.trim().take(240),
                    "announcementText" to announcement.trim().take(600),
                    "isAnnouncementEnabled" to annEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection(COLLECTION_PROFILE).document(DOC_PROFILE)
                    .set(doc, SetOptions.merge())
                    .addOnSuccessListener {
                        Log.d(TAG, "Profile pushed to cloud successfully")
                        updateSyncSuccess()
                    }
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_PROFILE/$DOC_PROFILE")
                    }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_PROFILE/$DOC_PROFILE")
                Log.e(TAG, "Exception pushing profile", e)
            }
        }
    }

    /**
     * Called by Admin when modifying city multipliers
     */
    fun pushCityMultipliersToCloud(multipliers: Map<MandiCity, Double>) {
        val db = firestore ?: return
        if (!isAdminVerified()) return
        syncScope.launch {
            try {
                val doc = HashMap<String, Any>()
                multipliers.forEach { (city, value) ->
                    doc[city.name] = InputSanitizer.safeFiniteDouble(value, fallback = 1.0, min = 0.5, max = 2.0)
                }
                doc["updatedAt"] = FieldValue.serverTimestamp()
                db.collection(COLLECTION_MULTIPLIERS).document(DOC_MULTIPLIERS)
                    .set(doc, SetOptions.merge())
                    .addOnSuccessListener {
                        Log.d(TAG, "City multipliers pushed to cloud successfully")
                        updateSyncSuccess()
                    }
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_MULTIPLIERS/$DOC_MULTIPLIERS")
                    }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_MULTIPLIERS/$DOC_MULTIPLIERS")
                Log.e(TAG, "Exception pushing multipliers", e)
            }
        }
    }

    /**
     * Called by Admin to publish a live app update notification to all customers running older versions.
     */
    fun pushAppReleaseConfigToCloud(
        config: com.example.data.model.RemoteAppReleaseConfig,
        onComplete: ((Boolean, String?) -> Unit)? = null
    ) {
        val db = firestore
        if (db == null) {
            onComplete?.invoke(false, "Firestore is not initialized yet.")
            return
        }
        if (!isAdminVerified()) {
            onComplete?.invoke(false, "Verified Admin Google Sign-In required.")
            return
        }
        val safeCode = config.latestVersionCode.coerceIn(1, 100_000)
        val safeName = config.latestVersionName.trim().ifBlank { com.example.BuildConfig.VERSION_NAME }.take(32)
        val safeMessage = config.updateMessage.trim().take(600)
        val rawUrl = config.updateDownloadUrl.trim().take(500)
        val safeUrl = if (rawUrl.isEmpty()) {
            ""
        } else {
            com.example.data.model.AppReleaseCatalog.sanitizeHttpsUpdateUrl(rawUrl)
        }
        if (rawUrl.isNotEmpty() && safeUrl.isEmpty()) {
            onComplete?.invoke(false, "Download link must start with https:// (or leave blank for WhatsApp APK).")
            return
        }

        val payload = hashMapOf<String, Any>(
            "latestVersionCode" to safeCode,
            "latestVersionName" to safeName,
            "updateMessage" to safeMessage,
            "updateDownloadUrl" to safeUrl,
            "isForceUpdate" to config.isForceUpdate,
            "hideIcSearchRatesForCustomers" to config.hideIcSearchRatesForCustomers,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        syncScope.launch {
            try {
                db.collection(COLLECTION_APP_CONFIG).document(DOC_RELEASE)
                    .set(payload)
                    .addOnSuccessListener {
                        Log.d(TAG, "Published remote release config v$safeName ($safeCode)")
                        updateSyncSuccess()
                        onComplete?.invoke(true, null)
                    }
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_APP_CONFIG/$DOC_RELEASE")
                        onComplete?.invoke(false, e.localizedMessage ?: "Failed to publish update notice.")
                    }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_APP_CONFIG/$DOC_RELEASE")
                onComplete?.invoke(false, e.localizedMessage ?: "Failed to publish update notice.")
            }
        }
    }

    /**
     * Called by Admin to toggle whether PKR rates are hidden in IC Search across all customer devices.
     */
    fun updateCustomerIcRatesHiddenInCloud(
        hide: Boolean,
        onComplete: ((Boolean, String?) -> Unit)? = null
    ) {
        val current = ScrapRepository.remoteReleaseConfig.value
        val updated = current.copy(hideIcSearchRatesForCustomers = hide)
        pushAppReleaseConfigToCloud(updated, onComplete)
    }

    /**
     * Called by Admin to clear/retract the live remote update notice.
     */
    fun clearAppReleaseConfigFromCloud(onComplete: ((Boolean, String?) -> Unit)? = null) {
        val db = firestore ?: run {
            onComplete?.invoke(false, "Firestore is not initialized yet.")
            return
        }
        if (!isAdminVerified()) {
            onComplete?.invoke(false, "Verified Admin Google Sign-In required.")
            return
        }
        syncScope.launch {
            try {
                db.collection(COLLECTION_APP_CONFIG).document(DOC_RELEASE)
                    .delete()
                    .addOnSuccessListener {
                        updateSyncSuccess()
                        onComplete?.invoke(true, null)
                    }
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.DELETE, "$COLLECTION_APP_CONFIG/$DOC_RELEASE")
                        onComplete?.invoke(false, e.localizedMessage ?: "Failed to clear update notice.")
                    }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, "$COLLECTION_APP_CONFIG/$DOC_RELEASE")
                onComplete?.invoke(false, e.localizedMessage ?: "Failed to clear update notice.")
            }
        }
    }

    /**
     * Manual sync trigger
     */
    fun triggerManualSync(context: Context) {
        _syncStatus.value = CloudSyncStatus.SYNCING
        init(context.applicationContext)
        startListening(context.applicationContext)
    }

    private fun itemToMap(item: ScrapRateItem): Map<String, Any> {
        val safePrice = InputSanitizer.safeFiniteDouble(item.pricePkr, fallback = 0.0, min = 0.0)
        val safeLow = InputSanitizer.safeFiniteDouble(item.lowRangePkr, fallback = safePrice, min = 0.0)
        val safeHigh = InputSanitizer.safeFiniteDouble(item.highRangePkr, fallback = safePrice, min = safeLow)
        val safeChange = InputSanitizer.safeFiniteDouble(item.changePkr, fallback = 0.0, min = -10_000_000.0, max = 10_000_000.0)
        return mapOf(
            "id" to InputSanitizer.sanitizeDocId(item.id, fallback = "rate_custom", maxLen = 128),
            "name" to item.name.trim().ifBlank { "Scrap Item" }.take(200),
            "urduName" to item.urduName.trim().take(250),
            "category" to item.category.name.take(40),
            "pricePkr" to safePrice,
            "unit" to item.unit.trim().ifBlank { "Piece" }.take(40),
            "changePkr" to safeChange,
            "lowRangePkr" to safeLow,
            "highRangePkr" to safeHigh,
            "purityOrGrade" to item.purityOrGrade.trim().take(140),
            "description" to item.description.trim().take(1000),
            "isHotDemand" to item.isHotDemand,
            "isFeatured" to item.isFeatured,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}
