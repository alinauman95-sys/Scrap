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
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import com.google.firebase.firestore.FirebaseFirestoreException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    val isGuestDevice: Boolean = true
)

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
    val lastRefreshedTime: String = "Just now"
)

object CustomerAnalyticsManager {

    private const val TAG = "CustomerAnalytics"
    private const val COLLECTION_INSTALLATIONS = "app_installations"
    private const val ONLINE_THRESHOLD_MS = 5 * 60 * 1000L // 5 minutes
    private const val HEARTBEAT_INTERVAL_MS = 2 * 60 * 1000L // 2 minutes

    private var firestoreInstance: FirebaseFirestore? = null
    private var analyticsListener: ListenerRegistration? = null
    private var listeningAsAdmin: Boolean = false
    private var heartbeatJob: Job? = null
    @Volatile
    private var latestCityName: String = "Pakpattan"
    @Volatile
    private var latestLanguageCode: String = "ur"
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _analyticsData = MutableStateFlow(CustomerAnalyticsData(isLoading = true))
    val analyticsData: StateFlow<CustomerAnalyticsData> = _analyticsData.asStateFlow()

    private fun normalizedDeviceDocId(context: Context): String {
        val raw = PreferencesManager.getOrCreateDeviceId(context)
            .replace(Regex("[^A-Za-z0-9_\\-]"), "_")
            .take(120)
        val prefixed = if (raw.startsWith("dev_")) raw else "dev_$raw"
        return if (prefixed.length >= 16) prefixed else prefixed.padEnd(16, '0')
    }

    private fun resolveUserId(docId: String): String {
        val authUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()?.takeIf { it.isNotBlank() }
        return authUid ?: "guest_$docId"
    }

    private fun getFirestore(context: Context): FirebaseFirestore {
        firestoreInstance?.let { return it }
        val databaseId = context.applicationContext.getString(R.string.firestore_database_id)
        require(databaseId.isNotBlank() && databaseId != "(default)") {
            "firestore_database_id must not be blank or (default)"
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

        return hashMapOf(
            "userId" to (overrideUserId ?: resolveUserId(docId)),
            "deviceId" to docId,
            "deviceModel" to "$mfg ${Build.MODEL}".take(120),
            "appVersion" to BuildConfig.VERSION_NAME.take(32),
            "city" to cityName.take(60),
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
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    /**
     * Records app presence for EVERY customer device (including non-signed-in guests)
     * and starts the periodic live heartbeat.
     */
    fun recordPresence(context: Context, cityName: String, languageCode: String) {
        val appCtx = context.applicationContext
        latestCityName = cityName
        latestLanguageCode = languageCode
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
            } catch (_: Exception) {
                // Non-fatal telemetry failure
            }
        }
    }

    private fun startHeartbeat(context: Context) {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive) {
                delay(HEARTBEAT_INTERVAL_MS)
                try {
                    val db = getFirestore(context)
                    val docId = normalizedDeviceDocId(context)
                    val payload = buildDevicePayload(
                        context = context,
                        docId = docId,
                        cityName = latestCityName,
                        languageCode = latestLanguageCode
                    )
                    db.collection(COLLECTION_INSTALLATIONS)
                        .document(docId)
                        .set(payload, SetOptions.merge())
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
        PreferencesManager.setRegisteredCustomerName(appCtx, name)
        PreferencesManager.setRegisteredCustomerPhone(appCtx, phone)
        scope.launch {
            try {
                val db = getFirestore(appCtx)
                val docId = normalizedDeviceDocId(appCtx)
                val payload = buildDevicePayload(
                    context = appCtx,
                    docId = docId,
                    cityName = PreferencesManager.getDefaultCity(appCtx),
                    languageCode = PreferencesManager.getAppLanguage(appCtx),
                    overrideName = name,
                    overridePhone = phone
                )
                db.collection(COLLECTION_INSTALLATIONS)
                    .document(docId)
                    .set(payload, SetOptions.merge())
                    .addOnFailureListener { e ->
                        handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_INSTALLATIONS/$docId")
                    }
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
    fun startListeningToAnalytics(context: Context, isAdminView: Boolean = false) {
        if (analyticsListener != null && listeningAsAdmin == isAdminView) return
        analyticsListener?.remove()
        analyticsListener = null
        listeningAsAdmin = isAdminView
        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull() ?: return

        scope.launch {
            try {
                val db = getFirestore(context)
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
                            _analyticsData.value = _analyticsData.value.copy(isLoading = false)
                            return@addSnapshotListener
                        }

                        val now = System.currentTimeMillis()
                        val items = snapshot.documents.map { doc ->
                            val lastActive = doc.getLong("lastActiveAt") ?: 0L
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
                                lastNotificationAt = lastNotifAt
                            )
                        }
                        _analyticsData.value = aggregateInstallations(items, now)
                    }
            } catch (e: Exception) {
                Log.e(TAG, "Error starting analytics listener", e)
                _analyticsData.value = _analyticsData.value.copy(isLoading = false)
            }
        }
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
        val lastNotificationAt: Long
    )

    internal fun aggregateInstallations(
        docs: List<RawInstallationDoc>,
        nowMs: Long = System.currentTimeMillis()
    ): CustomerAnalyticsData {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(nowMs))
        var onlineCount = 0
        var activeTodayCount = 0
        var registeredCount = 0
        var notifEnabledCount = 0
        var notifBlockedCount = 0
        var notifDeliveredCount = 0
        val cityMap = mutableMapOf<String, Int>()
        val networkMap = mutableMapOf<String, Int>()
        val deviceList = mutableListOf<DeviceInstallationItem>()

        for (doc in docs) {
            val diffMs = nowMs - doc.lastActiveAt
            val isOnline = diffMs in 0..ONLINE_THRESHOLD_MS
            val diffMinutes = Math.max(0L, diffMs / (60 * 1000L))

            if (isOnline) onlineCount++
            if (doc.lastActiveDate == todayStr) activeTodayCount++
            if (doc.customerPhone.isNotBlank()) registeredCount++
            if (doc.notificationsEnabled) notifEnabledCount++ else notifBlockedCount++
            if (doc.lastNotificationAt > 0L) notifDeliveredCount++

            cityMap[doc.city] = (cityMap[doc.city] ?: 0) + 1
            val baseNet = when {
                doc.networkInfo.contains("Jazz", ignoreCase = true) -> "Jazz"
                doc.networkInfo.contains("Zong", ignoreCase = true) -> "Zong"
                doc.networkInfo.contains("Telenor", ignoreCase = true) -> "Telenor"
                doc.networkInfo.contains("Ufone", ignoreCase = true) -> "Ufone"
                doc.networkInfo.contains("Wi-Fi", ignoreCase = true) -> "Wi-Fi"
                else -> "Mobile Data"
            }
            networkMap[baseNet] = (networkMap[baseNet] ?: 0) + 1

            deviceList.add(
                DeviceInstallationItem(
                    deviceId = doc.docId,
                    deviceModel = doc.deviceModel,
                    city = doc.city,
                    networkInfo = doc.networkInfo,
                    customerPhone = doc.customerPhone,
                    customerName = doc.customerName,
                    lastActiveAgoMinutes = diffMinutes,
                    isOnline = isOnline,
                    appVersion = doc.appVersion,
                    language = doc.language,
                    notificationsEnabled = doc.notificationsEnabled,
                    notificationPermissionGranted = doc.notificationPermissionGranted,
                    alertsSwitchEnabled = doc.alertsSwitchEnabled,
                    lastNotificationAt = doc.lastNotificationAt,
                    isGuestDevice = doc.userId.startsWith("guest_") || doc.userId.isBlank()
                )
            )
        }

        deviceList.sortWith(
            compareByDescending<DeviceInstallationItem> { it.isOnline }
                .thenBy { it.lastActiveAgoMinutes }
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
            recentDevices = deviceList.take(200),
            isLoading = false,
            lastRefreshedTime = refreshTime
        )
    }

    fun refreshAnalytics(context: Context, isAdminView: Boolean = listeningAsAdmin) {
        analyticsListener?.remove()
        analyticsListener = null
        startListeningToAnalytics(context, isAdminView = isAdminView)
    }
}
