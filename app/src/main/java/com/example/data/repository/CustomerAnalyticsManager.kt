package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.telephony.TelephonyManager
import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.example.util.OperationType
import com.example.util.RateAlertNotifier
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class LiveCustomerFilter(val labelEn: String, val labelUr: String) {
    ALL("All", "سب"),
    ONLINE_NOW("Online", "آن لائن"),
    ACTIVE_TODAY("Today", "آج فعال"),
    NEARBY_150KM("Nearby <150km", "قریبی <150km"),
    HIGH_INTENT("High Intent", "سودے والے"),
    UNCONTACTED_HOT("Follow-Up", "فالو اپ"),
    VIP_TAGGED("Tagged/VIP", "ٹیگ / VIP"),
    REGISTERED("Saved No.", "نمبر محفوظ"),
    REPEAT_BUYERS("Repeat 2+", "بار بار 2+"),
    NEW_TODAY("New Today", "آج نئے"),
    SIGNED_IN("Signed-In", "سائن اِن"),
    ALERTS_BLOCKED("Alerts Off", "الرٹ بند"),
    OUTDATED_APP("Old Version", "پرانا ورژن"),
    UNREGISTERED("No Phone", "بغیر نمبر")
}

enum class LeadPriorityTier(val labelEn: String, val labelUr: String) {
    HOT_LEAD("Hot Lead", "گرم سودا"),
    WARM_LEAD("Warm Lead", "دلچسپی"),
    RETURNING("Repeat", "پرانا گاہک"),
    NEW_INSTALL("New", "نیا کسٹمر")
}

enum class LiveCustomerSortOrder(val labelEn: String, val labelUr: String) {
    MOST_RECENT("Recent", "تازہ ترین"),
    NEAREST_FIRST("Nearest", "سب سے قریب"),
    SMART_LEAD_SCORE("Smart Score", "اسمارٹ اسکور"),
    HIGHEST_QUOTE_PKR("Top PKR", "زیادہ رقم"),
    MOST_VISITS("Most Visits", "زیادہ وزٹس"),
    OUTDATED_FIRST("Old App", "پرانا ورژن")
}

data class DeviceInstallationItem(
    val deviceId: String,
    val deviceModel: String,
    val city: String,
    val networkInfo: String = "Online",
    val customerPhone: String = "",
    val customerName: String = "",
    val lastActiveAgoMinutes: Long,
    val isOnline: Boolean,
    val appVersion: String,
    val language: String,
    val notificationsEnabled: Boolean = false,
    val notificationPermissionGranted: Boolean = false,
    val alertsSwitchEnabled: Boolean = true,
    val lastNotificationAt: Long = 0L,
    val isGuestDevice: Boolean = true,
    val lastActiveAt: Long = 0L,
    val lastActiveDate: String = "",
    val userId: String = "",
    val platform: String = "Android",
    val currentScreen: String = "",
    val lastSearchedIc: String = "",
    val lastViewedCategory: String = "",
    val quotesCount: Int = 0,
    val lastQuoteTotalPkr: Double = 0.0,
    val firstSeenAt: Long = 0L,
    val sessionCount: Int = 1,
    val adminTag: String = "",
    val adminNote: String = "",
    val directOfferText: String = "",
    val directOfferUpdatedAt: Long = 0L,
    val directOfferActive: Boolean = false,
    val leadScore: Int = 0,
    val leadTier: LeadPriorityTier = LeadPriorityTier.NEW_INSTALL,
    val hasClockSkew: Boolean = false,
    val isNewToday: Boolean = false,
    val distanceKm: Int? = null
) {
    val isHighIntent: Boolean
        get() = quotesCount > 0 || lastQuoteTotalPkr > 0.0 || lastSearchedIc.isNotBlank()

    val needsFollowUp: Boolean
        get() = isHighIntent && adminTag.isBlank() && !directOfferActive
}

data class CustomerAnalyticsData(
    val totalInstalledUsers: Int = 0,
    val onlineUsersNow: Int = 0,
    val activeToday: Int = 0,
    val registeredDealersCount: Int = 0,
    val notificationsEnabledCount: Int = 0,
    val notificationsBlockedCount: Int = 0,
    val notificationsDeliveredCount: Int = 0,
    val cityBreakdown: Map<String, Int> = emptyMap(),
    val networkBreakdown: Map<String, Int> = emptyMap(),
    val recentDevices: List<DeviceInstallationItem> = emptyList(),
    val isLoading: Boolean = false,
    val lastRefreshedTime: String = "Just now",
    val activeLastHour: Int = 0,
    val signedInUsersCount: Int = 0,
    val guestUsersCount: Int = 0,
    val unregisteredCount: Int = 0,
    val outdatedVersionCount: Int = 0,
    val urduUsersCount: Int = 0,
    val englishUsersCount: Int = 0,
    val versionBreakdown: Map<String, Int> = emptyMap(),
    val highIntentCount: Int = 0,
    val vipTaggedCount: Int = 0,
    val topSearchedIcs: Map<String, Int> = emptyMap(),
    val topViewedCategories: Map<String, Int> = emptyMap(),
    val activeScreensBreakdown: Map<String, Int> = emptyMap(),
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val newTodayCount: Int = 0,
    val repeatUsersCount: Int = 0,
    val directOffersActiveCount: Int = 0,
    val uncontactedHotLeadsCount: Int = 0,
    val totalPipelinePkr: Double = 0.0,
    val clockSkewDevicesCount: Int = 0,
    val nearby150KmCount: Int = 0,
    val referenceCity: String = "Pakpattan"
)

object CustomerAnalyticsManager {

    private const val TAG = "CustomerAnalytics"
    private const val COLLECTION_INSTALLATIONS = "app_installations"
    internal const val ONLINE_THRESHOLD_MS = 5 * 60 * 1000L // 5 minutes
    internal const val CLOCK_SKEW_TOLERANCE_MS = 3 * 60 * 1000L // 3 minutes ahead tolerance
    private const val ACTIVE_LAST_HOUR_MS = 60 * 60 * 1000L
    private const val HEARTBEAT_INTERVAL_MS = 2 * 60 * 1000L // 2 minutes
    private const val RESUME_THROTTLE_MS = 20_000L

    private var firestoreInstance: FirebaseFirestore? = null
    private var analyticsListener: ListenerRegistration? = null
    private var listeningAsAdmin: Boolean = false
    private var heartbeatJob: Job? = null

    @Volatile
    private var latestCityName: String = "Pakpattan"

    @Volatile
    private var latestLanguageCode: String = "ur"

    @Volatile
    private var latestExpectedVersionName: String = BuildConfig.VERSION_NAME

    @Volatile
    private var latestReferenceCity: String = "Pakpattan"

    @Volatile
    private var latestCurrentScreen: String = "Rates"

    @Volatile
    private var cachedRawDocs: List<RawInstallationDoc> = emptyList()

    @Volatile
    private var lastPresenceWriteAtMs: Long = 0L

    @Volatile
    private var lastPresenceSignature: String = ""

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _analyticsData = MutableStateFlow(CustomerAnalyticsData(isLoading = true))
    val analyticsData: StateFlow<CustomerAnalyticsData> = _analyticsData.asStateFlow()

    private data class CityGeoCoords(val lat: Double, val lng: Double)

    private val PAK_CITY_COORDINATES: Map<String, CityGeoCoords> = mapOf(
        "pakpattan" to CityGeoCoords(30.3430, 73.3894),
        "lahore" to CityGeoCoords(31.5204, 74.3587),
        "karachi" to CityGeoCoords(24.8607, 67.0011),
        "gujranwala" to CityGeoCoords(32.1877, 74.1945),
        "rawalpindi" to CityGeoCoords(33.5651, 73.0169),
        "islamabad" to CityGeoCoords(33.6844, 73.0479),
        "faisalabad" to CityGeoCoords(31.4504, 73.1350),
        "multan" to CityGeoCoords(30.1575, 71.5249),
        "peshawar" to CityGeoCoords(34.0151, 71.5249),
        "sahiwal" to CityGeoCoords(30.6682, 73.1114),
        "arifwala" to CityGeoCoords(30.2906, 73.0663),
        "okara" to CityGeoCoords(30.8081, 73.4458),
        "depalpur" to CityGeoCoords(30.6710, 73.6524),
        "burewala" to CityGeoCoords(30.1667, 72.6500),
        "vehari" to CityGeoCoords(30.0445, 72.3556),
        "bahawalnagar" to CityGeoCoords(29.9987, 73.2536),
        "bahawalpur" to CityGeoCoords(29.3956, 71.6836),
        "chichawatni" to CityGeoCoords(30.5301, 72.6915),
        "kasur" to CityGeoCoords(31.1165, 74.4467),
        "sheikhupura" to CityGeoCoords(31.7167, 73.9850),
        "sialkot" to CityGeoCoords(32.4945, 74.5229),
        "gujrat" to CityGeoCoords(32.5731, 74.0750),
        "jhelum" to CityGeoCoords(32.9425, 73.7257),
        "sargodha" to CityGeoCoords(32.0740, 72.6861),
        "jhang" to CityGeoCoords(31.2781, 72.3317),
        "toba tek singh" to CityGeoCoords(30.9713, 72.4827),
        "khanewal" to CityGeoCoords(30.3017, 71.9321),
        "lodhran" to CityGeoCoords(29.5405, 71.6336),
        "rahim yar khan" to CityGeoCoords(28.4202, 70.2952),
        "sadiqabad" to CityGeoCoords(28.3062, 70.1307),
        "hyderabad" to CityGeoCoords(25.3960, 68.3578),
        "sukkur" to CityGeoCoords(27.7131, 68.8492),
        "larkana" to CityGeoCoords(27.5590, 68.2120),
        "quetta" to CityGeoCoords(30.1798, 66.9750),
        "mardan" to CityGeoCoords(34.1986, 72.0404),
        "abbottabad" to CityGeoCoords(34.1688, 73.2215),
        "dera ghazi khan" to CityGeoCoords(30.0489, 70.6455),
        "muzaffargarh" to CityGeoCoords(30.0703, 71.1933),
        "mianwali" to CityGeoCoords(32.5839, 71.5370),
        "attock" to CityGeoCoords(33.7660, 72.3609),
        "chakwal" to CityGeoCoords(32.9328, 72.8630),
        "mirpur" to CityGeoCoords(33.1478, 73.7518),
        "muzaffarabad" to CityGeoCoords(34.3700, 73.4711),
        "hafizabad" to CityGeoCoords(32.0712, 73.6895),
        "mandi bahauddin" to CityGeoCoords(32.5870, 73.4912),
        "narowal" to CityGeoCoords(32.1020, 74.8730),
        "nankana sahib" to CityGeoCoords(31.4492, 73.7125),
        "chiniot" to CityGeoCoords(31.7200, 72.9789),
        "layyah" to CityGeoCoords(30.9613, 70.9390),
        "bhakkar" to CityGeoCoords(31.6253, 71.0657),
        "rajanpur" to CityGeoCoords(29.1041, 70.3297),
        "harappa" to CityGeoCoords(30.6317, 72.8653),
        "kamalia" to CityGeoCoords(30.7258, 72.6447),
        "punjab" to CityGeoCoords(31.1704, 72.7097)
    )

    internal fun normalizedDeviceDocId(context: Context): String {
        val raw = PreferencesManager.getOrCreateDeviceId(context)
            .replace(Regex("[^A-Za-z0-9_\\-]"), "_")
            .take(120)
        val prefixed = if (raw.startsWith("dev_")) raw else "dev_$raw"
        return if (prefixed.length >= 16) prefixed else prefixed.padEnd(16, '0')
    }

    internal fun canonicalizeCityName(rawCity: String?): String {
        val trimmed = rawCity?.trim().orEmpty()
        if (trimmed.isBlank()) return "Pakpattan"
        val matched = com.example.data.model.MandiCity.values().firstOrNull {
            it.name.equals(trimmed, ignoreCase = true) ||
                it.cityName.equals(trimmed, ignoreCase = true)
        }
        return matched?.cityName ?: trimmed.take(60)
    }

    private fun lookupCityCoords(cityName: String): CityGeoCoords? {
        val key = canonicalizeCityName(cityName).lowercase(Locale.ROOT)
        PAK_CITY_COORDINATES[key]?.let { return it }
        return PAK_CITY_COORDINATES.entries.firstOrNull { (known, _) ->
            key.contains(known) || known.contains(key)
        }?.value
    }

    /**
     * Estimates approximate road distance (km) between a customer's registered Mandi City
     * and Admin's shop/reference city using Haversine formula with Pakistan highway road factor.
     */
    internal fun estimateCityDistanceKm(
        customerCity: String,
        baseCity: String = "Pakpattan"
    ): Int? {
        val custCanon = canonicalizeCityName(customerCity)
        val baseCanon = canonicalizeCityName(baseCity)
        if (custCanon.equals(baseCanon, ignoreCase = true)) return 0

        val c1 = lookupCityCoords(custCanon) ?: return null
        val c2 = lookupCityCoords(baseCanon) ?: return null

        val dLat = Math.toRadians(c2.lat - c1.lat)
        val dLon = Math.toRadians(c2.lng - c1.lng)
        val lat1Rad = Math.toRadians(c1.lat)
        val lat2Rad = Math.toRadians(c2.lat)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1Rad) * cos(lat2Rad) * sin(dLon / 2) * sin(dLon / 2)
        val c = 2.0 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
        val roadKm = 6371.0 * c * 1.18
        if (roadKm < 1.0) return 0
        if (roadKm < 25.0) return roadKm.roundToInt().coerceAtLeast(1)
        return (((roadKm + 2.5) / 5.0).toInt() * 5).coerceAtLeast(5)
    }

    internal fun formatDistanceLabel(
        distanceKm: Int?,
        customerCity: String,
        baseCity: String,
        isUrdu: Boolean
    ): String {
        return when {
            distanceKm == null -> if (isUrdu) "$customerCity (فاصلہ دستیاب نہیں)" else "$customerCity (Distance N/A)"
            distanceKm <= 0 -> if (isUrdu) "$baseCity میں (~0 km)" else "Same City (~0 km)"
            else -> if (isUrdu) "~$distanceKm km ($baseCity سے)" else "~$distanceKm km from $baseCity"
        }
    }

    private fun resolveUserId(docId: String): String {
        val authUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()?.takeIf { it.isNotBlank() }
        return authUid ?: "guest_$docId"
    }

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

    @Synchronized
    fun stopListening() {
        analyticsListener?.remove()
        analyticsListener = null
        listeningAsAdmin = false
        cachedRawDocs = emptyList()
        _analyticsData.value = CustomerAnalyticsData(isLoading = false)
    }

    @Synchronized
    fun stopHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = null
    }

    /**
     * Detects current connection type and cellular operator (e.g. Jazz 4G, Zong 4G, Wi-Fi).
     */
    fun detectNetworkInfo(context: Context): String {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager

            val activeNetwork = cm?.activeNetwork
            val caps = cm?.getNetworkCapabilities(activeNetwork)
            val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            val isCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

            val netOp = tm?.networkOperatorName?.takeIf { it.isNotBlank() }
            val simOp = tm?.simOperatorName?.takeIf { it.isNotBlank() }
            val operator = netOp ?: simOp

            when {
                isWifi && !operator.isNullOrBlank() -> "Wi-Fi ($operator)"
                isWifi -> "Wi-Fi Internet"
                isCellular && !operator.isNullOrBlank() -> "$operator 4G/5G"
                isCellular -> "Cellular 4G"
                !operator.isNullOrBlank() -> operator
                else -> "Mobile Internet"
            }
        } catch (e: Exception) {
            "Online"
        }
    }

    private fun buildDevicePayload(
        context: Context,
        docId: String,
        cityName: String,
        languageCode: String,
        overrideName: String? = null,
        overridePhone: String? = null,
        overrideLastNotifAt: Long? = null,
        overrideUserId: String? = null
    ): HashMap<String, Any> {
        val now = System.currentTimeMillis()
        val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(now))
        val net = detectNetworkInfo(context)
        val phone = (overridePhone ?: PreferencesManager.getRegisteredCustomerPhone(context)).trim().take(40)
        val name = (overrideName ?: PreferencesManager.getRegisteredCustomerName(context)).trim().take(120)
        val mfg = Build.MANUFACTURER.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString()
        }
        val permissionGranted = RateAlertNotifier.hasNotificationPermission(context)
        val alertsSwitch = PreferencesManager.isPriceAlertsEnabled(context)
        val notificationsActive = permissionGranted && alertsSwitch
        val lastNotifAt = (overrideLastNotifAt ?: PreferencesManager.getLastNotificationAt(context)).coerceAtLeast(0L)
        val lastSearchedIc = PreferencesManager.getLastSearchedIc(context).trim().take(64)
        val lastViewedCat = PreferencesManager.getLastViewedCategory(context).trim().take(60)
        val quotesCount = PreferencesManager.getQuotesCount(context).coerceIn(0, 100_000)
        val lastQuoteTotal = PreferencesManager.getLastQuoteTotalPkr(context).coerceIn(0.0, 1_000_000_000.0)
        val firstSeenAt = PreferencesManager.getOrCreateFirstSeenAt(context).coerceAtLeast(0L)
        val sessionCount = PreferencesManager.getSessionCount(context).coerceIn(1, 1_000_000)

        return hashMapOf(
            "userId" to (overrideUserId ?: resolveUserId(docId)),
            "deviceId" to docId,
            "deviceModel" to "$mfg ${Build.MODEL}".take(120),
            "appVersion" to BuildConfig.VERSION_NAME.take(32),
            "city" to canonicalizeCityName(cityName),
            "language" to languageCode.take(20),
            "networkInfo" to net.take(100),
            "customerPhone" to phone,
            "customerName" to name,
            "notificationsEnabled" to notificationsActive,
            "notificationPermissionGranted" to permissionGranted,
            "alertsSwitchEnabled" to alertsSwitch,
            "lastNotificationAt" to lastNotifAt,
            "lastActiveAt" to now,
            "lastActiveDate" to todayDate,
            "platform" to "Android",
            "currentScreen" to latestCurrentScreen.take(40),
            "lastSearchedIc" to lastSearchedIc,
            "lastViewedCategory" to lastViewedCat,
            "quotesCount" to quotesCount,
            "lastQuoteTotalPkr" to lastQuoteTotal,
            "firstSeenAt" to firstSeenAt,
            "sessionCount" to sessionCount,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    /**
     * Records app presence for EVERY customer device (including non-signed-in guests)
     * and starts the periodic live heartbeat. Rapid repeated calls with unchanged
     * metadata are throttled to protect battery and Firestore quota unless [force] is true.
     */
    fun recordPresence(
        context: Context,
        cityName: String,
        languageCode: String,
        currentScreen: String? = null,
        force: Boolean = false
    ) {
        val appCtx = context.applicationContext
        val cleanCity = canonicalizeCityName(cityName)
        latestCityName = cleanCity
        latestLanguageCode = languageCode
        if (!currentScreen.isNullOrBlank()) {
            latestCurrentScreen = currentScreen.trim().take(40)
        }

        val uidNow = runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty()
        val permNow = RateAlertNotifier.hasNotificationPermission(appCtx)
        val switchNow = PreferencesManager.isPriceAlertsEnabled(appCtx)
        val phoneNow = PreferencesManager.getRegisteredCustomerPhone(appCtx).trim()
        val nameNow = PreferencesManager.getRegisteredCustomerName(appCtx).trim()
        val icNow = PreferencesManager.getLastSearchedIc(appCtx).trim()
        val catNow = PreferencesManager.getLastViewedCategory(appCtx).trim()
        val quotesNow = PreferencesManager.getQuotesCount(appCtx)
        val signature = "$uidNow|$cleanCity|$languageCode|$permNow|$switchNow|$phoneNow|$nameNow|$latestCurrentScreen|$icNow|$catNow|$quotesNow"
        val now = System.currentTimeMillis()
        val shouldSkipThrottled = !force &&
            signature == lastPresenceSignature &&
            (now - lastPresenceWriteAtMs) < RESUME_THROTTLE_MS &&
            heartbeatJob?.isActive == true

        if (shouldSkipThrottled) return
        lastPresenceSignature = signature
        lastPresenceWriteAtMs = now

        scope.launch {
            try {
                val db = getFirestore(appCtx)
                val docId = normalizedDeviceDocId(appCtx)
                val deviceData = buildDevicePayload(
                    context = appCtx,
                    docId = docId,
                    cityName = cityName,
                    languageCode = languageCode
                )

                db.collection(COLLECTION_INSTALLATIONS)
                    .document(docId)
                    .set(deviceData, SetOptions.merge())
                    .addOnSuccessListener {
                        Log.d(TAG, "Device presence recorded for $docId (alerts=${deviceData["notificationsEnabled"]})")
                    }
                    .addOnFailureListener { e ->
                        val isUnauthRace = runCatching { Firebase.auth.currentUser == null }.getOrDefault(true) &&
                            (e as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                        if (!isUnauthRace) {
                            handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_INSTALLATIONS/$docId")
                        }
                        Log.w(TAG, "Failed to record presence for $docId: ${e.message}")
                    }

                if (heartbeatJob?.isActive != true) {
                    startHeartbeat(appCtx)
                }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (t: Throwable) {
                Log.w(TAG, "Error in recordPresence: ${t.message}")
            }
        }
    }

    /**
     * Releases an auth-claimed installation record back to `guest_<deviceId>` while the user is
     * still authenticated, allowing unauthenticated heartbeats to resume seamlessly after sign-out.
     */
    suspend fun detachSignedInUserBeforeSignOut(context: Context) {
        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: return
        val appCtx = context.applicationContext
        lastPresenceWriteAtMs = 0L
        lastPresenceSignature = ""
        withTimeoutOrNull(2_000L) {
            try {
                val db = getFirestore(appCtx)
                val docId = normalizedDeviceDocId(appCtx)
                val payload = buildDevicePayload(
                    context = appCtx,
                    docId = docId,
                    cityName = latestCityName,
                    languageCode = latestLanguageCode,
                    overrideUserId = "guest_$docId"
                )
                db.collection(COLLECTION_INSTALLATIONS)
                    .document(docId)
                    .set(payload, SetOptions.merge())
                    .await()
                Log.d(TAG, "Detached installation $docId from user $uid prior to sign-out")
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.w(TAG, "Failed to detach device before sign-out: ${e.message}")
            }
        }
    }

    /**
     * Updates the device document right after a notification is displayed on the customer's device
     * so Admin immediately sees delivery confirmation.
     */
    fun syncNotificationDeliveryTimestamp(context: Context, timestampMs: Long) {
        val appCtx = context.applicationContext
        scope.launch {
            try {
                val db = getFirestore(appCtx)
                val docId = normalizedDeviceDocId(appCtx)
                val payload = buildDevicePayload(
                    context = appCtx,
                    docId = docId,
                    cityName = latestCityName,
                    languageCode = latestLanguageCode,
                    overrideLastNotifAt = timestampMs
                )
                db.collection(COLLECTION_INSTALLATIONS)
                    .document(docId)
                    .set(payload, SetOptions.merge())
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (_: Exception) {
                // Non-fatal telemetry failure
            }
        }
    }

    private fun startHeartbeat(context: Context) {
        val appCtx = context.applicationContext ?: context
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive) {
                delay(HEARTBEAT_INTERVAL_MS)
                try {
                    val db = getFirestore(appCtx)
                    val docId = normalizedDeviceDocId(appCtx)
                    val payload = buildDevicePayload(
                        context = appCtx,
                        docId = docId,
                        cityName = latestCityName,
                        languageCode = latestLanguageCode
                    )
                    lastPresenceWriteAtMs = System.currentTimeMillis()
                    db.collection(COLLECTION_INSTALLATIONS)
                        .document(docId)
                        .set(payload, SetOptions.merge())
                } catch (ce: kotlinx.coroutines.CancellationException) {
                    throw ce
                } catch (_: Exception) {
                    // ignore transient background update errors
                }
            }
        }
    }

    /**
     * Updates customer phone number and shop name voluntarily provided by customer.
     */
    fun updateCustomerRegistration(context: Context, name: String, phone: String) {
        val appCtx = context.applicationContext
        val cleanName = name.trim().take(120)
        val cleanPhone = phone.trim().take(40)
        PreferencesManager.setRegisteredCustomerName(appCtx, cleanName)
        PreferencesManager.setRegisteredCustomerPhone(appCtx, cleanPhone)
        lastPresenceWriteAtMs = 0L
        lastPresenceSignature = ""
        scope.launch {
            try {
                val db = getFirestore(appCtx)
                val docId = normalizedDeviceDocId(appCtx)
                val payload = buildDevicePayload(
                    context = appCtx,
                    docId = docId,
                    cityName = canonicalizeCityName(PreferencesManager.getDefaultCity(appCtx)),
                    languageCode = PreferencesManager.getAppLanguage(appCtx),
                    overrideName = cleanName,
                    overridePhone = cleanPhone
                )
                db.collection(COLLECTION_INSTALLATIONS)
                    .document(docId)
                    .set(payload, SetOptions.merge())
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_INSTALLATIONS/$docId")
                    }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, COLLECTION_INSTALLATIONS)
                Log.w(TAG, "Error updating customer registration: ${e.message}")
            }
        }
    }

    /**
     * Starts listening to `/app_installations`.
     * When [isAdminView] is true, listens to all installation records permitted by Admin rules;
     * otherwise scopes strictly to the authenticated user's own devices.
     */
    fun startListeningToAnalytics(
        context: Context,
        isAdminView: Boolean = false,
        latestVersionName: String = latestExpectedVersionName,
        referenceCity: String = latestReferenceCity
    ) {
        latestExpectedVersionName = latestVersionName.ifBlank { BuildConfig.VERSION_NAME }
        latestReferenceCity = canonicalizeCityName(referenceCity)
        if (analyticsListener != null && listeningAsAdmin == isAdminView) return
        analyticsListener?.remove()
        analyticsListener = null
        listeningAsAdmin = isAdminView
        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
        if (uid.isNullOrBlank()) {
            _analyticsData.value = _analyticsData.value.copy(
                isLoading = false,
                isError = false,
                errorMessage = null
            )
            return
        }
        _analyticsData.value = _analyticsData.value.copy(isLoading = true, isError = false, errorMessage = null)

        val appCtx = context.applicationContext ?: context
        scope.launch {
            try {
                val db = getFirestore(appCtx)
                val query = if (isAdminView) {
                    db.collection(COLLECTION_INSTALLATIONS)
                } else {
                    db.collection(COLLECTION_INSTALLATIONS).whereEqualTo("userId", uid)
                }
                analyticsListener = query
                    .addSnapshotListener { snapshot, error ->
                        if (error != null || snapshot == null) {
                            if (error != null) {
                                handleFirestoreError(error, OperationType.LIST, COLLECTION_INSTALLATIONS)
                            }
                            Log.e(TAG, "Error fetching analytics", error)
                            _analyticsData.value = _analyticsData.value.copy(
                                isLoading = false,
                                isError = true,
                                errorMessage = error?.localizedMessage ?: "Failed to sync live customer analytics"
                            )
                            return@addSnapshotListener
                        }

                        val now = System.currentTimeMillis()
                        val items = snapshot.documents.map { doc ->
                            val lastActive = doc.getLong("lastActiveAt") ?: 0L
                            val serverUpdatedMs = doc.getTimestamp("updatedAt")?.toDate()?.time ?: 0L
                            val lastActiveDate = doc.getString("lastActiveDate") ?: ""
                            val userId = doc.getString("userId") ?: ""
                            val city = doc.getString("city") ?: "Pakpattan"
                            val model = doc.getString("deviceModel") ?: "Android Phone"
                            val version = doc.getString("appVersion") ?: "2.0"
                            val lang = doc.getString("language") ?: "ur"
                            val net = doc.getString("networkInfo") ?: "Mobile Data"
                            val phone = doc.getString("customerPhone") ?: ""
                            val name = doc.getString("customerName") ?: ""
                            val permGranted = doc.getBoolean("notificationPermissionGranted") ?: false
                            val alertsSwitch = doc.getBoolean("alertsSwitchEnabled") ?: true
                            val notifEnabled = doc.getBoolean("notificationsEnabled") ?: (permGranted && alertsSwitch)
                            val lastNotifAt = doc.getLong("lastNotificationAt") ?: 0L
                            val platform = doc.getString("platform") ?: "Android"
                            val currentScreen = doc.getString("currentScreen") ?: ""
                            val lastSearchedIc = doc.getString("lastSearchedIc") ?: ""
                            val lastViewedCategory = doc.getString("lastViewedCategory") ?: ""
                            val quotesCount = (doc.get("quotesCount") as? Number)?.toInt() ?: 0
                            val lastQuoteTotalPkr = (doc.get("lastQuoteTotalPkr") as? Number)?.toDouble() ?: 0.0
                            val firstSeenAt = (doc.get("firstSeenAt") as? Number)?.toLong() ?: 0L
                            val sessionCount = ((doc.get("sessionCount") as? Number)?.toInt() ?: 1).coerceAtLeast(1)
                            val adminTag = doc.getString("adminTag") ?: ""
                            val adminNote = doc.getString("adminNote") ?: ""
                            val directOfferText = doc.getString("directOfferText") ?: ""
                            val directOfferUpdatedAt = (doc.get("directOfferUpdatedAt") as? Number)?.toLong() ?: 0L
                            val directOfferActive = doc.getBoolean("directOfferActive") ?: false

                            RawInstallationDoc(
                                docId = doc.id,
                                userId = userId,
                                deviceModel = model,
                                city = city,
                                networkInfo = net,
                                customerPhone = phone,
                                customerName = name,
                                lastActiveAt = lastActive,
                                lastActiveDate = lastActiveDate,
                                appVersion = version,
                                language = lang,
                                notificationsEnabled = notifEnabled,
                                notificationPermissionGranted = permGranted,
                                alertsSwitchEnabled = alertsSwitch,
                                lastNotificationAt = lastNotifAt,
                                serverUpdatedAtMs = serverUpdatedMs,
                                platform = platform,
                                currentScreen = currentScreen,
                                lastSearchedIc = lastSearchedIc,
                                lastViewedCategory = lastViewedCategory,
                                quotesCount = quotesCount,
                                lastQuoteTotalPkr = lastQuoteTotalPkr,
                                firstSeenAt = firstSeenAt,
                                sessionCount = sessionCount,
                                adminTag = adminTag,
                                adminNote = adminNote,
                                directOfferText = directOfferText,
                                directOfferUpdatedAt = directOfferUpdatedAt,
                                directOfferActive = directOfferActive
                            )
                        }
                        cachedRawDocs = items
                        _analyticsData.value = aggregateInstallations(
                            docs = items,
                            nowMs = now,
                            latestVersionName = latestExpectedVersionName,
                            referenceCity = latestReferenceCity
                        )
                    }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.e(TAG, "Error starting analytics listener", e)
                _analyticsData.value = _analyticsData.value.copy(
                    isLoading = false,
                    isError = true,
                    errorMessage = e.localizedMessage
                )
            }
        }
    }

    /**
     * Re-evaluates relative "Online / Xm ago" timestamps & distances from the latest snapshot
     * without waiting for a new Firestore write.
     */
    fun recomputeRelativeTimes(
        latestVersionName: String = latestExpectedVersionName,
        referenceCity: String = latestReferenceCity
    ) {
        latestExpectedVersionName = latestVersionName.ifBlank { BuildConfig.VERSION_NAME }
        latestReferenceCity = canonicalizeCityName(referenceCity)
        val snapshotDocs = cachedRawDocs
        if (snapshotDocs.isEmpty()) return
        _analyticsData.value = aggregateInstallations(
            docs = snapshotDocs,
            nowMs = System.currentTimeMillis(),
            latestVersionName = latestExpectedVersionName,
            referenceCity = latestReferenceCity
        )
    }

    internal data class RawInstallationDoc(
        val docId: String,
        val userId: String,
        val deviceModel: String,
        val city: String,
        val networkInfo: String,
        val customerPhone: String,
        val customerName: String,
        val lastActiveAt: Long,
        val lastActiveDate: String,
        val appVersion: String,
        val language: String,
        val notificationsEnabled: Boolean,
        val notificationPermissionGranted: Boolean,
        val alertsSwitchEnabled: Boolean,
        val lastNotificationAt: Long,
        val serverUpdatedAtMs: Long = 0L,
        val platform: String = "Android",
        val currentScreen: String = "",
        val lastSearchedIc: String = "",
        val lastViewedCategory: String = "",
        val quotesCount: Int = 0,
        val lastQuoteTotalPkr: Double = 0.0,
        val firstSeenAt: Long = 0L,
        val sessionCount: Int = 1,
        val adminTag: String = "",
        val adminNote: String = "",
        val directOfferText: String = "",
        val directOfferUpdatedAt: Long = 0L,
        val directOfferActive: Boolean = false
    )

    internal fun isVersionOutdated(appVersion: String, latestVersionName: String): Boolean {
        val currentParts = appVersion.trim().split('.').mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
        val latestParts = latestVersionName.trim().split('.').mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
        if (currentParts.isEmpty() || latestParts.isEmpty()) return false
        val maxSize = maxOf(currentParts.size, latestParts.size)
        for (i in 0 until maxSize) {
            val cur = currentParts.getOrElse(i) { 0 }
            val lat = latestParts.getOrElse(i) { 0 }
            if (cur < lat) return true
            if (cur > lat) return false
        }
        return false
    }

    internal fun extractBaseNetworkLabel(networkInfo: String): String = when {
        networkInfo.contains("Jazz", ignoreCase = true) -> "Jazz"
        networkInfo.contains("Zong", ignoreCase = true) -> "Zong"
        networkInfo.contains("Telenor", ignoreCase = true) -> "Telenor"
        networkInfo.contains("Ufone", ignoreCase = true) -> "Ufone"
        networkInfo.contains("Wi-Fi", ignoreCase = true) -> "Wi-Fi"
        else -> "Mobile Data"
    }

    internal fun computeLeadScore(
        quotesCount: Int,
        lastQuoteTotalPkr: Double,
        lastSearchedIc: String,
        customerPhone: String,
        isOnline: Boolean,
        diffMinutes: Long,
        sessionCount: Int,
        notificationsEnabled: Boolean,
        isGuest: Boolean,
        adminTag: String
    ): Int {
        if (adminTag.equals("Blocked", ignoreCase = true)) return 0
        var score = 0
        if (lastQuoteTotalPkr >= 10_000.0) {
            score += 30
        } else if (lastQuoteTotalPkr > 0.0) {
            score += 20
        }
        if (quotesCount >= 2) {
            score += 15
        } else if (quotesCount == 1) {
            score += 10
        }
        if (lastSearchedIc.isNotBlank()) score += 15
        if (customerPhone.isNotBlank()) score += 15
        if (isOnline) {
            score += 12
        } else if (diffMinutes <= 60L) {
            score += 6
        }
        if (sessionCount >= 3) {
            score += 10
        } else if (sessionCount == 2) {
            score += 5
        }
        if (notificationsEnabled) score += 5
        if (!isGuest) score += 5
        return score.coerceIn(0, 100)
    }

    internal fun computeLeadPriorityTier(
        leadScore: Int,
        quotesCount: Int,
        lastQuoteTotalPkr: Double,
        lastSearchedIc: String,
        customerPhone: String,
        sessionCount: Int,
        adminTag: String
    ): LeadPriorityTier {
        if (adminTag.equals("Blocked", ignoreCase = true)) return LeadPriorityTier.RETURNING
        return when {
            leadScore >= 55 || lastQuoteTotalPkr >= 5_000.0 || quotesCount >= 2 -> LeadPriorityTier.HOT_LEAD
            leadScore >= 25 || quotesCount > 0 || lastQuoteTotalPkr > 0.0 ||
                lastSearchedIc.isNotBlank() || customerPhone.isNotBlank() -> LeadPriorityTier.WARM_LEAD
            sessionCount >= 2 -> LeadPriorityTier.RETURNING
            else -> LeadPriorityTier.NEW_INSTALL
        }
    }

    internal fun aggregateInstallations(
        docs: List<RawInstallationDoc>,
        nowMs: Long = System.currentTimeMillis(),
        latestVersionName: String = BuildConfig.VERSION_NAME,
        referenceCity: String = "Pakpattan"
    ): CustomerAnalyticsData {
        val canonicalRefCity = canonicalizeCityName(referenceCity)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = dateFormat.format(Date(nowMs))
        var onlineCount = 0
        var activeTodayCount = 0
        var activeLastHourCount = 0
        var registeredCount = 0
        var unregisteredCount = 0
        var signedInCount = 0
        var guestCount = 0
        var outdatedCount = 0
        var urduCount = 0
        var englishCount = 0
        var notifEnabledCount = 0
        var notifBlockedCount = 0
        var notifDeliveredCount = 0
        var highIntentCount = 0
        var vipTaggedCount = 0
        var newTodayCount = 0
        var repeatUsersCount = 0
        var directOffersActiveCount = 0
        var uncontactedHotLeadsCount = 0
        var totalPipelinePkr = 0.0
        var clockSkewDevicesCount = 0
        var nearby150KmCount = 0
        val cityMap = mutableMapOf<String, Int>()
        val networkMap = mutableMapOf<String, Int>()
        val versionMap = mutableMapOf<String, Int>()
        val searchedIcMap = mutableMapOf<String, Int>()
        val viewedCategoryMap = mutableMapOf<String, Int>()
        val activeScreensMap = mutableMapOf<String, Int>()
        val deviceList = mutableListOf<DeviceInstallationItem>()

        for (doc in docs) {
            val hasClockSkew = doc.serverUpdatedAtMs > 0L && doc.lastActiveAt > 0L &&
                kotlin.math.abs(doc.serverUpdatedAtMs - doc.lastActiveAt) > 120_000L
            // Prefer authoritative Firestore server timestamp if client clock differs >2 min
            val effectiveActiveAt = when {
                hasClockSkew -> doc.serverUpdatedAtMs
                doc.lastActiveAt > 0L -> maxOf(doc.lastActiveAt, doc.serverUpdatedAtMs)
                else -> doc.serverUpdatedAtMs
            }

            val diffMs = if (effectiveActiveAt > 0L) nowMs - effectiveActiveAt else Long.MAX_VALUE
            val isOnline = effectiveActiveAt > 0L && diffMs in -CLOCK_SKEW_TOLERANCE_MS..ONLINE_THRESHOLD_MS
            val isActiveLastHour = effectiveActiveAt > 0L && diffMs in -CLOCK_SKEW_TOLERANCE_MS..ACTIVE_LAST_HOUR_MS
            val diffMinutes = if (effectiveActiveAt > 0L) maxOf(0L, diffMs / (60 * 1000L)) else 999_999L
            val isGuest = doc.userId.startsWith("guest_") || doc.userId.isBlank()

            if (hasClockSkew) clockSkewDevicesCount++
            if (isOnline) onlineCount++
            if (isActiveLastHour) activeLastHourCount++
            if (doc.lastActiveDate == todayStr || isOnline) activeTodayCount++
            if (doc.customerPhone.isNotBlank()) registeredCount++ else unregisteredCount++
            if (isGuest) guestCount++ else signedInCount++
            if (doc.language.equals("ur", ignoreCase = true)) urduCount++ else englishCount++
            if (isVersionOutdated(doc.appVersion, latestVersionName)) outdatedCount++
            if (doc.notificationsEnabled) notifEnabledCount++ else notifBlockedCount++
            if (doc.lastNotificationAt > 0L) notifDeliveredCount++

            val cleanIc = doc.lastSearchedIc.trim().uppercase(Locale.ROOT)
            val cleanCat = doc.lastViewedCategory.trim()
            val cleanScreen = doc.currentScreen.trim()
            val cleanAdminTag = doc.adminTag.trim()
            val safeQuotesCount = doc.quotesCount.coerceAtLeast(0)
            val safeLastQuotePkr = doc.lastQuoteTotalPkr.coerceAtLeast(0.0).let {
                if (it.isFinite()) it else 0.0
            }
            val safeSessionCount = doc.sessionCount.coerceAtLeast(1)
            val isHighIntent = safeQuotesCount > 0 || safeLastQuotePkr > 0.0 || cleanIc.isNotBlank()
            val isNewToday = doc.firstSeenAt > 0L && dateFormat.format(Date(doc.firstSeenAt)) == todayStr

            if (isHighIntent) highIntentCount++
            if (cleanAdminTag.isNotBlank()) vipTaggedCount++
            if (isNewToday) newTodayCount++
            if (safeSessionCount >= 2) repeatUsersCount++
            if (doc.directOfferActive && doc.directOfferText.isNotBlank()) directOffersActiveCount++
            if (isHighIntent && cleanAdminTag.isBlank() && !doc.directOfferActive) uncontactedHotLeadsCount++
            if (safeLastQuotePkr > 0.0) totalPipelinePkr += safeLastQuotePkr

            if (cleanIc.isNotBlank()) {
                searchedIcMap[cleanIc] = (searchedIcMap[cleanIc] ?: 0) + 1
            }
            if (cleanCat.isNotBlank()) {
                viewedCategoryMap[cleanCat] = (viewedCategoryMap[cleanCat] ?: 0) + 1
            }
            if (isOnline && cleanScreen.isNotBlank()) {
                activeScreensMap[cleanScreen] = (activeScreensMap[cleanScreen] ?: 0) + 1
            }

            val cleanCity = canonicalizeCityName(doc.city)
            cityMap[cleanCity] = (cityMap[cleanCity] ?: 0) + 1
            val distanceKm = estimateCityDistanceKm(cleanCity, canonicalRefCity)
            if (distanceKm != null && distanceKm <= 150) {
                nearby150KmCount++
            }

            val baseNet = extractBaseNetworkLabel(doc.networkInfo)
            networkMap[baseNet] = (networkMap[baseNet] ?: 0) + 1

            val cleanVer = doc.appVersion.trim().ifBlank { "2.0" }
            versionMap[cleanVer] = (versionMap[cleanVer] ?: 0) + 1

            val score = computeLeadScore(
                quotesCount = safeQuotesCount,
                lastQuoteTotalPkr = safeLastQuotePkr,
                lastSearchedIc = cleanIc,
                customerPhone = doc.customerPhone,
                isOnline = isOnline,
                diffMinutes = diffMinutes,
                sessionCount = safeSessionCount,
                notificationsEnabled = doc.notificationsEnabled,
                isGuest = isGuest,
                adminTag = cleanAdminTag
            )
            val tier = computeLeadPriorityTier(
                leadScore = score,
                quotesCount = safeQuotesCount,
                lastQuoteTotalPkr = safeLastQuotePkr,
                lastSearchedIc = cleanIc,
                customerPhone = doc.customerPhone,
                sessionCount = safeSessionCount,
                adminTag = cleanAdminTag
            )

            deviceList.add(
                DeviceInstallationItem(
                    deviceId = doc.docId,
                    deviceModel = doc.deviceModel,
                    city = cleanCity,
                    networkInfo = doc.networkInfo,
                    customerPhone = doc.customerPhone,
                    customerName = doc.customerName,
                    lastActiveAgoMinutes = diffMinutes,
                    isOnline = isOnline,
                    appVersion = cleanVer,
                    language = doc.language,
                    notificationsEnabled = doc.notificationsEnabled,
                    notificationPermissionGranted = doc.notificationPermissionGranted,
                    alertsSwitchEnabled = doc.alertsSwitchEnabled,
                    lastNotificationAt = doc.lastNotificationAt,
                    isGuestDevice = isGuest,
                    lastActiveAt = effectiveActiveAt,
                    lastActiveDate = doc.lastActiveDate,
                    userId = doc.userId,
                    platform = doc.platform,
                    currentScreen = cleanScreen,
                    lastSearchedIc = cleanIc,
                    lastViewedCategory = cleanCat,
                    quotesCount = safeQuotesCount,
                    lastQuoteTotalPkr = safeLastQuotePkr,
                    firstSeenAt = doc.firstSeenAt.coerceAtLeast(0L),
                    sessionCount = safeSessionCount,
                    adminTag = cleanAdminTag,
                    adminNote = doc.adminNote.trim(),
                    directOfferText = doc.directOfferText.trim(),
                    directOfferUpdatedAt = doc.directOfferUpdatedAt.coerceAtLeast(0L),
                    directOfferActive = doc.directOfferActive,
                    leadScore = score,
                    leadTier = tier,
                    hasClockSkew = hasClockSkew,
                    isNewToday = isNewToday,
                    distanceKm = distanceKm
                )
            )
        }

        deviceList.sortWith(
            compareByDescending<DeviceInstallationItem> { it.isOnline }
                .thenBy { it.lastActiveAgoMinutes }
                .thenByDescending { it.leadScore }
                .thenByDescending { it.customerPhone.isNotBlank() }
        )

        val refreshTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(nowMs))
        return CustomerAnalyticsData(
            totalInstalledUsers = docs.size,
            onlineUsersNow = onlineCount,
            activeToday = activeTodayCount,
            registeredDealersCount = registeredCount,
            notificationsEnabledCount = notifEnabledCount,
            notificationsBlockedCount = notifBlockedCount,
            notificationsDeliveredCount = notifDeliveredCount,
            cityBreakdown = cityMap.toList().sortedByDescending { it.second }.toMap(),
            networkBreakdown = networkMap.toList().sortedByDescending { it.second }.toMap(),
            recentDevices = deviceList,
            isLoading = false,
            lastRefreshedTime = refreshTime,
            activeLastHour = activeLastHourCount,
            signedInUsersCount = signedInCount,
            guestUsersCount = guestCount,
            unregisteredCount = unregisteredCount,
            outdatedVersionCount = outdatedCount,
            urduUsersCount = urduCount,
            englishUsersCount = englishCount,
            versionBreakdown = versionMap.toList().sortedByDescending { it.second }.toMap(),
            highIntentCount = highIntentCount,
            vipTaggedCount = vipTaggedCount,
            topSearchedIcs = searchedIcMap.toList().sortedByDescending { it.second }.take(8).toMap(),
            topViewedCategories = viewedCategoryMap.toList().sortedByDescending { it.second }.take(6).toMap(),
            activeScreensBreakdown = activeScreensMap.toList().sortedByDescending { it.second }.toMap(),
            isError = false,
            errorMessage = null,
            newTodayCount = newTodayCount,
            repeatUsersCount = repeatUsersCount,
            directOffersActiveCount = directOffersActiveCount,
            uncontactedHotLeadsCount = uncontactedHotLeadsCount,
            totalPipelinePkr = totalPipelinePkr,
            clockSkewDevicesCount = clockSkewDevicesCount,
            nearby150KmCount = nearby150KmCount,
            referenceCity = canonicalRefCity
        )
    }

    internal fun sortDevices(
        devices: List<DeviceInstallationItem>,
        sortOrder: LiveCustomerSortOrder,
        latestVersionName: String = BuildConfig.VERSION_NAME
    ): List<DeviceInstallationItem> {
        return when (sortOrder) {
            LiveCustomerSortOrder.MOST_RECENT -> devices.sortedWith(
                compareByDescending<DeviceInstallationItem> { it.isOnline }
                    .thenBy { it.lastActiveAgoMinutes }
                    .thenByDescending { it.leadScore }
            )
            LiveCustomerSortOrder.NEAREST_FIRST -> devices.sortedWith(
                compareBy<DeviceInstallationItem> { it.distanceKm ?: Int.MAX_VALUE }
                    .thenByDescending { it.isOnline }
                    .thenBy { it.lastActiveAgoMinutes }
                    .thenByDescending { it.leadScore }
            )
            LiveCustomerSortOrder.SMART_LEAD_SCORE -> devices.sortedWith(
                compareByDescending<DeviceInstallationItem> { it.leadScore }
                    .thenByDescending { it.isOnline }
                    .thenBy { it.lastActiveAgoMinutes }
            )
            LiveCustomerSortOrder.HIGHEST_QUOTE_PKR -> devices.sortedWith(
                compareByDescending<DeviceInstallationItem> { it.lastQuoteTotalPkr }
                    .thenByDescending { it.quotesCount }
                    .thenByDescending { it.leadScore }
            )
            LiveCustomerSortOrder.MOST_VISITS -> devices.sortedWith(
                compareByDescending<DeviceInstallationItem> { it.sessionCount }
                    .thenByDescending { it.isOnline }
                    .thenBy { it.lastActiveAgoMinutes }
            )
            LiveCustomerSortOrder.OUTDATED_FIRST -> devices.sortedWith(
                compareByDescending<DeviceInstallationItem> { isVersionOutdated(it.appVersion, latestVersionName) }
                    .thenByDescending { it.isOnline }
                    .thenBy { it.lastActiveAgoMinutes }
            )
        }
    }

    internal fun filterDevices(
        devices: List<DeviceInstallationItem>,
        filter: LiveCustomerFilter,
        searchQuery: String = "",
        cityFilter: String? = null,
        networkFilter: String? = null,
        latestVersionName: String = BuildConfig.VERSION_NAME,
        todayDateStr: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    ): List<DeviceInstallationItem> {
        val cleanQuery = searchQuery.trim().lowercase(Locale.ROOT)
        val cleanCityFilter = cityFilter?.takeIf { it.isNotBlank() }?.let(::canonicalizeCityName)
        return devices.filter { device ->
            val matchesPrimary = when (filter) {
                LiveCustomerFilter.ALL -> true
                LiveCustomerFilter.ONLINE_NOW -> device.isOnline
                LiveCustomerFilter.ACTIVE_TODAY -> device.isOnline || device.lastActiveDate == todayDateStr
                LiveCustomerFilter.NEARBY_150KM -> device.distanceKm != null && device.distanceKm <= 150
                LiveCustomerFilter.HIGH_INTENT -> device.isHighIntent
                LiveCustomerFilter.UNCONTACTED_HOT -> device.needsFollowUp
                LiveCustomerFilter.VIP_TAGGED -> device.adminTag.isNotBlank() || device.adminNote.isNotBlank()
                LiveCustomerFilter.REGISTERED -> device.customerPhone.isNotBlank()
                LiveCustomerFilter.REPEAT_BUYERS -> device.sessionCount >= 2
                LiveCustomerFilter.NEW_TODAY -> device.isNewToday
                LiveCustomerFilter.SIGNED_IN -> !device.isGuestDevice
                LiveCustomerFilter.ALERTS_BLOCKED -> !device.notificationsEnabled
                LiveCustomerFilter.OUTDATED_APP -> isVersionOutdated(device.appVersion, latestVersionName)
                LiveCustomerFilter.UNREGISTERED -> device.customerPhone.isBlank()
            }
            val matchesCity = cleanCityFilter == null ||
                canonicalizeCityName(device.city).equals(cleanCityFilter, ignoreCase = true)
            val matchesNetwork = networkFilter.isNullOrBlank() ||
                extractBaseNetworkLabel(device.networkInfo).equals(networkFilter, ignoreCase = true)
            val matchesQuery = cleanQuery.isEmpty() ||
                device.customerName.lowercase(Locale.ROOT).contains(cleanQuery) ||
                device.customerPhone.lowercase(Locale.ROOT).contains(cleanQuery) ||
                device.deviceModel.lowercase(Locale.ROOT).contains(cleanQuery) ||
                device.city.lowercase(Locale.ROOT).contains(cleanQuery) ||
                device.networkInfo.lowercase(Locale.ROOT).contains(cleanQuery) ||
                device.appVersion.lowercase(Locale.ROOT).contains(cleanQuery) ||
                device.deviceId.lowercase(Locale.ROOT).contains(cleanQuery) ||
                device.lastSearchedIc.lowercase(Locale.ROOT).contains(cleanQuery) ||
                device.lastViewedCategory.lowercase(Locale.ROOT).contains(cleanQuery) ||
                device.currentScreen.lowercase(Locale.ROOT).contains(cleanQuery) ||
                device.adminTag.lowercase(Locale.ROOT).contains(cleanQuery) ||
                device.adminNote.lowercase(Locale.ROOT).contains(cleanQuery) ||
                device.leadTier.labelEn.lowercase(Locale.ROOT).contains(cleanQuery) ||
                (device.distanceKm != null && "${device.distanceKm}km".contains(cleanQuery))

            matchesPrimary && matchesCity && matchesNetwork && matchesQuery
        }
    }

    internal fun buildLiveAudienceSummaryReport(
        analytics: CustomerAnalyticsData,
        latestVersionName: String = BuildConfig.VERSION_NAME,
        isUrdu: Boolean = false,
        filteredDevices: List<DeviceInstallationItem>? = null,
        activeFilterLabel: String? = null
    ): String {
        val sb = StringBuilder()
        if (isUrdu) {
            sb.append("📊 *ملک موبائل آئی سی — لائیو کسٹمرز رپورٹ*\n")
            sb.append("🕒 اپڈیٹ: ${analytics.lastRefreshedTime}")
            if (!activeFilterLabel.isNullOrBlank()) {
                sb.append(" | 🔍 فلٹر: $activeFilterLabel (${filteredDevices?.size ?: analytics.totalInstalledUsers})")
            }
            sb.append("\n━━━━━━━━━━━━━━━━━━━\n")
            sb.append("🟢 ابھی آن لائن: *${analytics.onlineUsersNow}* | آخری 1 گھنٹہ: *${analytics.activeLastHour}*\n")
            sb.append("📱 کل انسٹالز: *${analytics.totalInstalledUsers}* (نئے آج: ${analytics.newTodayCount} • پرانے گاہک: ${analytics.repeatUsersCount})\n")
            sb.append("📅 آج کے فعال کسٹمرز: *${analytics.activeToday}* | 🔥 سودے والے: *${analytics.highIntentCount}* (فالو اپ باقی: ${analytics.uncontactedHotLeadsCount})\n")
            if (analytics.totalPipelinePkr > 0.0) {
                sb.append("💰 مجموعی کوٹ پائپ لائن: *Rs. ${analytics.totalPipelinePkr.toLong()} PKR*\n")
            }
            sb.append("📞 رجسٹرڈ نمبرز: *${analytics.registeredDealersCount}* | بغیر نمبر: ${analytics.unregisteredCount}\n")
            sb.append("🔔 الرٹس آن: *${analytics.notificationsEnabledCount}/${analytics.totalInstalledUsers}* (پہنچے: ${analytics.notificationsDeliveredCount})\n")
            if (analytics.outdatedVersionCount > 0) {
                sb.append("🚀 پرانے ورژن (< v$latestVersionName): *${analytics.outdatedVersionCount}*\n")
            }
        } else {
            sb.append("📊 *MALIK MOBILE IC — LIVE CUSTOMER REPORT*\n")
            sb.append("🕒 Refreshed: ${analytics.lastRefreshedTime}")
            if (!activeFilterLabel.isNullOrBlank()) {
                sb.append(" | 🔍 Filter: $activeFilterLabel (${filteredDevices?.size ?: analytics.totalInstalledUsers})")
            }
            sb.append("\n━━━━━━━━━━━━━━━━━━━\n")
            sb.append("🟢 Online Now: *${analytics.onlineUsersNow}* | Last 1h: *${analytics.activeLastHour}*\n")
            sb.append("📱 Total Installs: *${analytics.totalInstalledUsers}* (New Today: ${analytics.newTodayCount} • Repeat: ${analytics.repeatUsersCount})\n")
            sb.append("📅 Active Today: *${analytics.activeToday}* | 🔥 High Intent: *${analytics.highIntentCount}* (Follow-Up: ${analytics.uncontactedHotLeadsCount})\n")
            if (analytics.totalPipelinePkr > 0.0) {
                sb.append("💰 Quote Pipeline: *Rs. ${analytics.totalPipelinePkr.toLong()} PKR*\n")
            }
            sb.append("📞 Saved Numbers: *${analytics.registeredDealersCount}* | Unregistered: ${analytics.unregisteredCount}\n")
            sb.append("🔔 Alerts Active: *${analytics.notificationsEnabledCount}/${analytics.totalInstalledUsers}* (Delivered: ${analytics.notificationsDeliveredCount})\n")
            if (analytics.outdatedVersionCount > 0) {
                sb.append("🚀 Outdated App (< v$latestVersionName): *${analytics.outdatedVersionCount}*\n")
            }
        }
        if (analytics.topSearchedIcs.isNotEmpty()) {
            val hotIcs = analytics.topSearchedIcs.entries.take(5).joinToString(" • ") { "${it.key} (${it.value})" }
            sb.append("🔍 Top ICs: $hotIcs\n")
        }
        if (analytics.cityBreakdown.isNotEmpty()) {
            val topCities = analytics.cityBreakdown.entries.take(5).joinToString(" • ") { "${it.key} (${it.value})" }
            sb.append("🏙️ Top Cities: $topCities\n")
        }
        if (analytics.networkBreakdown.isNotEmpty()) {
            val topNets = analytics.networkBreakdown.entries.take(5).joinToString(" • ") { "${it.key} (${it.value})" }
            sb.append("📶 Networks: $topNets\n")
        }
        val sourceList = filteredDevices ?: analytics.recentDevices
        val highlightedList = sourceList
            .filter { it.customerPhone.isNotBlank() || it.isHighIntent || filteredDevices != null }
            .take(15)
        if (highlightedList.isNotEmpty()) {
            sb.append("━━━━━━━━━━━━━━━━━━━\n")
            sb.append(if (filteredDevices != null) "📋 *Filtered Customer Segment:*\n" else "📞 *Priority Contacts & Leads:*\n")
            highlightedList.forEachIndexed { idx, d ->
                val status = if (d.isOnline) "🟢 ONLINE" else "${d.lastActiveAgoMinutes}m ago"
                val title = d.customerName.ifBlank { d.deviceModel }
                val phonePart = if (d.customerPhone.isNotBlank()) " — ${d.customerPhone}" else ""
                val quotePart = if (d.lastQuoteTotalPkr > 0.0) " | Rs.${d.lastQuoteTotalPkr.toInt()}" else ""
                val tagSuffix = if (d.adminTag.isNotBlank()) " [${d.adminTag}]" else ""
                val distPart = d.distanceKm?.let { km -> if (km <= 0) " • ~0km" else " • ~${km}km" }.orEmpty()
                sb.append("${idx + 1}. $title$tagSuffix (${d.city}$distPart)$phonePart$quotePart [$status]\n")
            }
        }
        return sb.toString().trim()
    }

    /**
     * Admin-Only: Deletes a stale or test installation document from `/app_installations/{deviceId}`
     * and cleans up any corresponding `/device_offers/{deviceId}` document.
     */
    fun deleteDeviceInstallation(
        context: Context,
        deviceId: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val cleanId = com.example.util.InputSanitizer.sanitizeDocId(deviceId, "", 128)
        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
        if (cleanId.isBlank() || uid.isNullOrBlank()) {
            onComplete(false)
            return
        }
        val appCtx = context.applicationContext
        scope.launch {
            try {
                val db = getFirestore(appCtx)
                db.collection(COLLECTION_INSTALLATIONS)
                    .document(cleanId)
                    .delete()
                    .addOnSuccessListener {
                        db.collection("device_offers")
                            .document(cleanId)
                            .delete()
                            .addOnFailureListener { /* best effort cleanup */ }
                        cachedRawDocs = cachedRawDocs.filterNot { it.docId == cleanId }
                        _analyticsData.value = aggregateInstallations(
                            docs = cachedRawDocs,
                            nowMs = System.currentTimeMillis(),
                            latestVersionName = latestExpectedVersionName,
                            referenceCity = latestReferenceCity
                        )
                        onComplete(true)
                    }
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.DELETE, "$COLLECTION_INSTALLATIONS/$cleanId")
                        onComplete(false)
                    }
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, "$COLLECTION_INSTALLATIONS/$cleanId")
                onComplete(false)
            }
        }
    }

    fun refreshAnalytics(
        context: Context,
        isAdminView: Boolean = listeningAsAdmin,
        latestVersionName: String = latestExpectedVersionName,
        referenceCity: String = latestReferenceCity
    ) {
        analyticsListener?.remove()
        analyticsListener = null
        startListeningToAnalytics(
            context = context,
            isAdminView = isAdminView,
            latestVersionName = latestVersionName,
            referenceCity = referenceCity
        )
    }
}
