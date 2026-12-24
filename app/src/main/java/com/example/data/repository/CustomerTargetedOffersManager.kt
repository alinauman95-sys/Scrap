package com.example.data.repository

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.BuildConfig
import com.example.R
import com.example.util.InputSanitizer
import com.example.util.OperationType
import com.example.util.RateAlertNotifier
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Keep
@IgnoreExtraProperties
data class CustomerTargetedOffer(
    val offerId: String = "",
    val targetType: String = "ALL", // ALL, CITY, OUTDATED, DEVICE
    val targetValue: String = "",
    val title: String = "",
    val message: String = "",
    val active: Boolean = true,
    val sentAt: Long = 0L,
    val sentByEmail: String = ""
)

data class OfferQuickPreset(
    val labelEn: String,
    val labelUr: String,
    val titleEn: String,
    val titleUr: String,
    val messageEn: String,
    val messageUr: String
)

/**
 * Manages Admin-only Live Customer VIP tags, notes, and targeted in-app rate offers
 * across `/app_installations/{deviceId}` (Admin update) and `/device_offers/{offerId}`.
 */
object CustomerTargetedOffersManager {

    private const val TAG = "CustomerOffers"
    private const val COLLECTION_INSTALLATIONS = "app_installations"
    private const val COLLECTION_DEVICE_OFFERS = "device_offers"
    const val BROADCAST_OFFER_DOC_ID = "broadcast_current"

    val ADMIN_TAG_PRESETS = listOf(
        "",
        "VIP Dealer",
        "Regular Seller",
        "Hot Buyer",
        "Follow-Up",
        "Bulk Lot",
        "Blocked"
    )

    fun buildDeviceOfferPresets(device: DeviceInstallationItem): List<OfferQuickPreset> {
        val city = CustomerAnalyticsManager.canonicalizeCityName(device.city)
        val presets = mutableListOf<OfferQuickPreset>()
        if (device.lastSearchedIc.isNotBlank()) {
            presets.add(
                OfferQuickPreset(
                    labelEn = "IC Bonus (${device.lastSearchedIc})",
                    labelUr = "آئی سی بونس (${device.lastSearchedIc})",
                    titleEn = "Special Rate for ${device.lastSearchedIc}",
                    titleUr = "${device.lastSearchedIc} پر خصوصی منڈی ریٹ",
                    messageEn = "We are paying +Rs. 150 bonus per lot today on ${device.lastSearchedIc} / matching boards in $city! Reply on WhatsApp to lock your rate.",
                    messageUr = "$city کے لیے آج ${device.lastSearchedIc} اور متعلقہ بورڈز پر فی لاٹ +150 روپے اضافی ریٹ! ریٹ لاک کرنے کے لیے واٹس ایپ پر رابطہ کریں۔"
                )
            )
        }
        if (device.lastQuoteTotalPkr >= 5_000.0) {
            val totalStr = device.lastQuoteTotalPkr.toInt()
            presets.add(
                OfferQuickPreset(
                    labelEn = "VIP Lot Deal (Rs. $totalStr)",
                    labelUr = "VIP لاٹ آفر (Rs. $totalStr)",
                    titleEn = "VIP Cash Rate on Your Lot",
                    titleUr = "آپ کے لاٹ پر نقد VIP آفر",
                    messageEn = "Confirmed cash counter & priority grading ready for your ~Rs. $totalStr scrap lot in $city. Contact Malik Mobile IC now!",
                    messageUr = "$city میں آپ کے تقریباً Rs. $totalStr کے لاٹ کے لیے فوری کیش اور خصوصی ریٹ تیار ہے۔ ابھی ملک موبائل آئی سی سے رابطہ کریں!"
                )
            )
        }
        presets.add(
            OfferQuickPreset(
                labelEn = "$city Urgent Purchase",
                labelUr = "$city فوری خریداری",
                titleEn = "Special $city Board Pickup Offer",
                titleUr = "$city کے لیے آج کی خصوصی خریداری آفر",
                messageEn = "Buying dead mobile boards, memory ICs & dual-chip sets at today's highest $city market rates. Share your lot photo on WhatsApp!",
                messageUr = "$city میں آج موبائل بورڈز اور میموری آئی سی کے سب سے بہترین نقد ریٹ! اپنے لاٹ کی تصویر واٹس ایپ کریں۔"
            )
        )
        return presets
    }

    fun buildBroadcastOfferPresets(cityName: String, latestVersion: String): List<OfferQuickPreset> {
        val cleanCity = CustomerAnalyticsManager.canonicalizeCityName(cityName)
        return listOf(
            OfferQuickPreset(
                labelEn = "Today High Mandi Rate",
                labelUr = "آج کا تیز منڈی ریٹ",
                titleEn = "Live Mandi Rates Jumped Today!",
                titleUr = "آج منڈی ریٹس میں اضافہ!",
                messageEn = "Dead mobile boards, CPU & EMMC/UFS IC rates updated higher today. Lock your lot rate now at Malik Mobile IC!",
                messageUr = "موبائل مدر بورڈز، CPU اور میموری آئی سی کے ریٹ آج اپڈیٹ ہو چکے ہیں۔ اپنا لاٹ فروخت کرنے کے لیے ابھی ریٹ لاک کروائیں!"
            ),
            OfferQuickPreset(
                labelEn = "$cleanCity Special",
                labelUr = "$cleanCity خصوصی ریٹ",
                titleEn = "$cleanCity Dealers Special Bonus",
                titleUr = "$cleanCity ڈیلرز کے لیے خصوصی بونس",
                messageEn = "Extra premium payout today for $cleanCity dealers bringing 20+ mixed mobile boards or clean IC lots.",
                messageUr = "$cleanCity کے ڈیلرز کے لیے آج 20+ بورڈز یا صاف آئی سی لاٹ پر اضافی خصوصی ریٹ!"
            ),
            OfferQuickPreset(
                labelEn = "Update to v$latestVersion",
                labelUr = "ایپ اپڈیٹ v$latestVersion",
                titleEn = "New App Update v$latestVersion Available!",
                titleUr = "ایپ کا نیا ورژن v$latestVersion آ گیا ہے!",
                messageEn = "Update to v$latestVersion for faster IC scanner, verified 256GB UFS/eMMC codes, and instant live rate alerts.",
                messageUr = "نئے IC اسکینر اور 256GB چپس کے تصدیق شدہ ریٹس کے لیے اپنی ایپ v$latestVersion پر اپڈیٹ کریں!"
            )
        )
    }

    private var firestoreInstance: FirebaseFirestore? = null
    private var deviceOfferListener: ListenerRegistration? = null
    private var broadcastOfferListener: ListenerRegistration? = null
    private var listeningDeviceDocId: String? = null

    @Volatile
    private var latestPersonalOffer: CustomerTargetedOffer? = null

    @Volatile
    private var latestBroadcastOffer: CustomerTargetedOffer? = null

    @Volatile
    private var currentCityName: String = "Pakpattan"

    @Volatile
    private var lastNotifiedSentAt: Long = 0L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _activeCustomerOffer = MutableStateFlow<CustomerTargetedOffer?>(null)
    val activeCustomerOffer: StateFlow<CustomerTargetedOffer?> = _activeCustomerOffer.asStateFlow()

    private fun getFirestore(context: Context): FirebaseFirestore {
        firestoreInstance?.let { return it }
        val appCtx = context.applicationContext ?: context
        val databaseId = appCtx.getString(R.string.firestore_database_id)
        require(databaseId.isNotBlank() && databaseId != "(default)") {
            "firestore_database_id must not be blank or (default)"
        }
        if (FirebaseApp.getApps(appCtx).isEmpty()) {
            FirebaseApp.initializeApp(appCtx)
        }
        val app = FirebaseApp.getInstance()
        val instance = FirebaseFirestore.getInstance(app, databaseId)
        firestoreInstance = instance
        return instance
    }

    private fun parseOfferDoc(doc: DocumentSnapshot): CustomerTargetedOffer? {
        if (!doc.exists()) return null
        val title = doc.getString("title")?.trim().orEmpty()
        val message = doc.getString("message")?.trim().orEmpty()
        val active = doc.getBoolean("active") ?: false
        if (!active || title.isBlank() || message.isBlank()) return null
        return CustomerTargetedOffer(
            offerId = doc.getString("offerId") ?: doc.id,
            targetType = (doc.getString("targetType") ?: "ALL").uppercase(),
            targetValue = doc.getString("targetValue")?.trim().orEmpty(),
            title = title,
            message = message,
            active = true,
            sentAt = (doc.get("sentAt") as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
            sentByEmail = doc.getString("sentByEmail")?.trim().orEmpty()
        )
    }

    internal fun selectMatchingOffer(
        personalOffer: CustomerTargetedOffer?,
        broadcastOffer: CustomerTargetedOffer?,
        cityName: String,
        appVersionName: String,
        dismissedSentAt: Long
    ): CustomerTargetedOffer? {
        val canonicalCustomerCity = CustomerAnalyticsManager.canonicalizeCityName(cityName)
        val candidates = listOfNotNull(personalOffer, broadcastOffer)
            .filter { it.active && it.title.isNotBlank() && it.message.isNotBlank() }
            .filter { it.sentAt > dismissedSentAt }
            .filter { offer ->
                when (offer.targetType.uppercase()) {
                    "ALL", "DEVICE" -> true
                    "CITY" -> offer.targetValue.isBlank() ||
                        CustomerAnalyticsManager.canonicalizeCityName(offer.targetValue)
                            .equals(canonicalCustomerCity, ignoreCase = true)
                    "OUTDATED" -> offer.targetValue.isBlank() ||
                        CustomerAnalyticsManager.isVersionOutdated(appVersionName, offer.targetValue)
                    else -> false
                }
            }
        // Prefer direct personal DEVICE offer first if active, otherwise latest broadcast
        return candidates.maxWithOrNull(
            compareBy<CustomerTargetedOffer> { it.targetType.equals("DEVICE", ignoreCase = true) }
                .thenBy { it.sentAt }
        )
    }

    private fun recomputeActiveOffer(context: Context) {
        val appCtx = context.applicationContext
        val dismissedSentAt = PreferencesManager.getLastDismissedOfferSentAt(appCtx)
        val matched = selectMatchingOffer(
            personalOffer = latestPersonalOffer,
            broadcastOffer = latestBroadcastOffer,
            cityName = currentCityName,
            appVersionName = BuildConfig.VERSION_NAME,
            dismissedSentAt = dismissedSentAt
        )
        _activeCustomerOffer.value = matched
        val persistedNotified = PreferencesManager.getLastNotifiedOfferSentAt(appCtx)
        val effectiveLastNotified = maxOf(lastNotifiedSentAt, persistedNotified)
        if (matched != null && matched.sentAt > effectiveLastNotified) {
            lastNotifiedSentAt = matched.sentAt
            PreferencesManager.setLastNotifiedOfferSentAt(appCtx, matched.sentAt)
            RateAlertNotifier.notifyTargetedOffer(
                context = appCtx,
                offerTitle = matched.title,
                offerMessage = matched.message
            )
        }
    }

    fun startListeningForCustomerOffers(context: Context, cityName: String) {
        val appCtx = context.applicationContext
        currentCityName = CustomerAnalyticsManager.canonicalizeCityName(cityName)
        val docId = CustomerAnalyticsManager.normalizedDeviceDocId(appCtx)

        if (deviceOfferListener != null && broadcastOfferListener != null && listeningDeviceDocId == docId) {
            recomputeActiveOffer(appCtx)
            return
        }

        stopListeningForCustomerOffers()
        listeningDeviceDocId = docId

        scope.launch {
            try {
                val db = getFirestore(appCtx)
                deviceOfferListener = db.collection(COLLECTION_DEVICE_OFFERS)
                    .document(docId)
                    .addSnapshotListener { snap, error ->
                        if (error != null) {
                            Log.w(TAG, "Device offer listener skipped: ${error.message}")
                            return@addSnapshotListener
                        }
                        latestPersonalOffer = snap?.let(::parseOfferDoc)
                        recomputeActiveOffer(appCtx)
                    }

                broadcastOfferListener = db.collection(COLLECTION_DEVICE_OFFERS)
                    .document(BROADCAST_OFFER_DOC_ID)
                    .addSnapshotListener { snap, error ->
                        if (error != null) {
                            Log.w(TAG, "Broadcast offer listener skipped: ${error.message}")
                            return@addSnapshotListener
                        }
                        latestBroadcastOffer = snap?.let(::parseOfferDoc)
                        recomputeActiveOffer(appCtx)
                    }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.w(TAG, "Unable to listen for targeted customer offers: ${e.message}")
            }
        }
    }

    fun updateCustomerCityContext(context: Context, cityName: String) {
        currentCityName = CustomerAnalyticsManager.canonicalizeCityName(cityName)
        recomputeActiveOffer(context)
    }

    @Synchronized
    fun stopListeningForCustomerOffers() {
        deviceOfferListener?.remove()
        deviceOfferListener = null
        broadcastOfferListener?.remove()
        broadcastOfferListener = null
        listeningDeviceDocId = null
        latestPersonalOffer = null
        latestBroadcastOffer = null
    }

    fun dismissCustomerOffer(context: Context, offer: CustomerTargetedOffer) {
        val appCtx = context.applicationContext
        PreferencesManager.setLastDismissedOfferSentAt(appCtx, offer.sentAt.coerceAtLeast(System.currentTimeMillis()))
        _activeCustomerOffer.value = null
    }

    /**
     * Admin-Only: Saves VIP/priority tag and private notes on a customer's live installation doc.
     */
    fun updateAdminCustomerAnnotation(
        context: Context,
        deviceId: String,
        adminTag: String,
        adminNote: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val cleanId = InputSanitizer.sanitizeDocId(deviceId, "", 128)
        val authUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
        if (cleanId.isBlank() || authUid.isNullOrBlank() || !FirestoreRateSyncManager.isAdminVerified()) {
            onComplete(false)
            return
        }
        val cleanTag = InputSanitizer.cleanSingleLine(adminTag, fallback = "", maxLen = 40)
        val cleanNote = InputSanitizer.cleanMultiLine(adminNote, maxLen = 300)
        val appCtx = context.applicationContext
        val updates = hashMapOf<String, Any>(
            "adminTag" to cleanTag,
            "adminNote" to cleanNote,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        scope.launch {
            try {
                getFirestore(appCtx)
                    .collection(COLLECTION_INSTALLATIONS)
                    .document(cleanId)
                    .update(updates)
                    .addOnSuccessListener { onComplete(true) }
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_INSTALLATIONS/$cleanId")
                        onComplete(false)
                    }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_INSTALLATIONS/$cleanId")
                onComplete(false)
            }
        }
    }

    /**
     * Admin-Only: Sends a live direct rate offer to a single customer device (updates both
     * `/app_installations/{deviceId}` status and `/device_offers/{deviceId}`).
     */
    fun sendDirectOfferToDevice(
        context: Context,
        deviceId: String,
        title: String,
        message: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val cleanId = InputSanitizer.sanitizeDocId(deviceId, "", 128)
        val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
        val cleanTitle = InputSanitizer.cleanSingleLine(title, fallback = "Special Malik IC Offer", maxLen = 120)
        val cleanMsg = InputSanitizer.cleanMultiLine(message, maxLen = 400)
        if (cleanId.isBlank() || currentUser == null || cleanMsg.isBlank() || !FirestoreRateSyncManager.isAdminVerified()) {
            onComplete(false)
            return
        }
        val nowMs = System.currentTimeMillis()
        val appCtx = context.applicationContext
        val db = getFirestore(appCtx)

        val offerPayload = hashMapOf<String, Any>(
            "offerId" to cleanId,
            "targetType" to "DEVICE",
            "targetValue" to cleanId,
            "title" to cleanTitle,
            "message" to cleanMsg,
            "active" to true,
            "sentAt" to nowMs,
            "sentByEmail" to (currentUser.email ?: "").take(120),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val installUpdates = hashMapOf<String, Any>(
            "directOfferText" to cleanMsg,
            "directOfferUpdatedAt" to nowMs,
            "directOfferActive" to true,
            "updatedAt" to FieldValue.serverTimestamp()
        )

        scope.launch {
            try {
                db.collection(COLLECTION_DEVICE_OFFERS)
                    .document(cleanId)
                    .set(offerPayload, SetOptions.merge())
                    .addOnSuccessListener {
                        db.collection(COLLECTION_INSTALLATIONS)
                            .document(cleanId)
                            .update(installUpdates)
                            .addOnSuccessListener { onComplete(true) }
                            .addOnFailureListener { e ->
                                handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_INSTALLATIONS/$cleanId")
                                onComplete(true) // Offer doc itself succeeded
                            }
                    }
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_DEVICE_OFFERS/$cleanId")
                        onComplete(false)
                    }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_DEVICE_OFFERS/$cleanId")
                onComplete(false)
            }
        }
    }

    fun clearDirectOfferForDevice(
        context: Context,
        deviceId: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val cleanId = InputSanitizer.sanitizeDocId(deviceId, "", 128)
        val authUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
        if (cleanId.isBlank() || authUid.isNullOrBlank() || !FirestoreRateSyncManager.isAdminVerified()) {
            onComplete(false)
            return
        }
        val appCtx = context.applicationContext
        val db = getFirestore(appCtx)
        val nowMs = System.currentTimeMillis()

        val installUpdates = hashMapOf<String, Any>(
            "directOfferText" to "",
            "directOfferUpdatedAt" to nowMs,
            "directOfferActive" to false,
            "updatedAt" to FieldValue.serverTimestamp()
        )

        scope.launch {
            try {
                db.collection(COLLECTION_INSTALLATIONS)
                    .document(cleanId)
                    .update(installUpdates)
                    .addOnSuccessListener {
                        db.collection(COLLECTION_DEVICE_OFFERS)
                            .document(cleanId)
                            .delete()
                            .addOnFailureListener { e ->
                                Log.w(TAG, "Best-effort offer doc delete skipped: ${e.message}")
                            }
                        onComplete(true)
                    }
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_INSTALLATIONS/$cleanId")
                        onComplete(false)
                    }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_INSTALLATIONS/$cleanId")
                onComplete(false)
            }
        }
    }

    /**
     * Admin-Only: Sends a targeted in-app rate offer campaign to ALL, CITY, or OUTDATED devices.
     */
    fun sendTargetedBroadcastOffer(
        context: Context,
        targetType: String,
        targetValue: String,
        title: String,
        message: String,
        active: Boolean = true,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
        val safeType = targetType.uppercase().takeIf { it in setOf("ALL", "CITY", "OUTDATED") } ?: "ALL"
        val cleanTitle = InputSanitizer.cleanSingleLine(title, fallback = "Live Mandi Special Offer", maxLen = 120)
        val cleanMsg = InputSanitizer.cleanMultiLine(message, maxLen = 500).ifBlank { "-" }
        if (currentUser == null || !FirestoreRateSyncManager.isAdminVerified()) {
            onComplete(false)
            return
        }
        val nowMs = System.currentTimeMillis()
        val appCtx = context.applicationContext
        val payload = hashMapOf<String, Any>(
            "offerId" to BROADCAST_OFFER_DOC_ID,
            "targetType" to safeType,
            "targetValue" to targetValue.trim().take(128),
            "title" to cleanTitle,
            "message" to cleanMsg,
            "active" to active,
            "sentAt" to nowMs,
            "sentByEmail" to (currentUser.email ?: "").take(120),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        scope.launch {
            try {
                getFirestore(appCtx)
                    .collection(COLLECTION_DEVICE_OFFERS)
                    .document(BROADCAST_OFFER_DOC_ID)
                    .set(payload, SetOptions.merge())
                    .addOnSuccessListener { onComplete(true) }
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_DEVICE_OFFERS/$BROADCAST_OFFER_DOC_ID")
                        onComplete(false)
                    }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_DEVICE_OFFERS/$BROADCAST_OFFER_DOC_ID")
                onComplete(false)
            }
        }
    }
}
