package com.example.worker

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.example.data.model.MandiCity
import com.example.data.model.RemoteAppReleaseConfig
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapRateItem
import com.example.data.repository.PreferencesManager
import com.example.data.repository.ScrapRepository
import com.example.util.RateAlertNotifier
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

/**
 * Periodic WorkManager job that checks Firestore for:
 *  - New daily scrap & IC rates (notifies when prices shift)
 *  - Admin broadcast announcements
 *  - User's saved Target Rate Watchlist thresholds
 *  - Published app updates
 * Runs safely even when the app UI is closed, respecting notification permissions & toggle.
 */
class BackgroundRateCheckWorker(
    appContext: Context,
    workerParams: androidx.work.WorkerParameters
) : androidx.work.CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val ctx = applicationContext
        if (!PreferencesManager.isPriceAlertsEnabled(ctx)) {
            return Result.success()
        }

        // Hydrate cached rates & dealer profile before comparing cloud updates
        ScrapRepository.initLocal(ctx)

        return try {
            val db = obtainFirestore(ctx) ?: return Result.retry()

            val ratesDocs = withTimeoutOrNull(12_000L) {
                db.collection(COLLECTION_RATES).get().await().documents
            }
            val profileDoc = withTimeoutOrNull(8_000L) {
                db.collection(COLLECTION_PROFILE).document(DOC_PROFILE).get().await()
            }
            val releaseDoc = withTimeoutOrNull(6_000L) {
                db.collection(COLLECTION_APP_CONFIG).document(DOC_RELEASE).get().await()
            }

            if (ratesDocs == null && profileDoc == null && releaseDoc == null) {
                return if (runAttemptCount < 2) Result.retry() else Result.success()
            }

            ratesDocs?.let { docs ->
                val parsed = parseRateItems(docs)
                if (parsed.isNotEmpty() && ScrapRepository.isNewCatalogPayload(parsed)) {
                    ScrapRepository.mergeCloudRates(parsed, ctx)
                }
            }

            profileDoc?.let { doc ->
                if (doc.exists()) {
                    mergeProfileSnapshot(ctx, doc)
                }
            }

            releaseDoc?.let { doc ->
                if (doc.exists()) {
                    val code = doc.getLong("latestVersionCode")?.toInt() ?: BuildConfig.VERSION_CODE
                    val name = doc.getString("latestVersionName") ?: BuildConfig.VERSION_NAME
                    val msg = doc.getString("updateMessage") ?: ""
                    val url = doc.getString("updateDownloadUrl") ?: ""
                    val force = doc.getBoolean("isForceUpdate") ?: false
                    val hideIcForCustomers = doc.getBoolean("hideIcSearchRatesForCustomers") ?: true
                    val config = RemoteAppReleaseConfig(
                        latestVersionCode = code,
                        latestVersionName = name,
                        updateMessage = msg,
                        updateDownloadUrl = url,
                        isForceUpdate = force,
                        hideIcSearchRatesForCustomers = hideIcForCustomers
                    )
                    ScrapRepository.mergeRemoteReleaseConfig(ctx, config)
                    notifyAppUpdateIfNew(ctx, config)
                }
            }

            evaluateWatchlistInBackground(ctx)
            PreferencesManager.setLastBackgroundSyncAt(ctx, System.currentTimeMillis())
            Result.success()
        } catch (ce: kotlinx.coroutines.CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "Background rate check failed: ${e.message}")
            if (runAttemptCount < 2) Result.retry() else Result.success()
        }
    }

    private fun obtainFirestore(context: Context): FirebaseFirestore? {
        return try {
            FirebaseApp.initializeApp(context)
            com.example.util.configureAppCheck(context.applicationContext, null)
            val databaseId = context.getString(R.string.firestore_database_id)
            if (databaseId.isBlank() || databaseId == "(default)") return null
            FirebaseFirestore.getInstance(FirebaseApp.getInstance(), databaseId)
        } catch (e: Exception) {
            Log.w(TAG, "Firestore init failed in worker: ${e.message}")
            null
        }
    }

    private fun parseRateItems(docs: List<DocumentSnapshot>): List<ScrapRateItem> {
        val list = mutableListOf<ScrapRateItem>()
        for (doc in docs) {
            try {
                val id = com.example.util.InputSanitizer.sanitizeDocId(
                    doc.getString("id") ?: doc.id,
                    fallback = doc.id,
                    maxLen = 128
                )
                val name = (doc.getString("name") ?: "").trim().take(200)
                if (name.isBlank()) continue
                val urduName = (doc.getString("urduName") ?: "").trim().take(250)
                val catStr = doc.getString("category") ?: ScrapCategory.MOBILES.name
                val category = runCatching { ScrapCategory.valueOf(catStr) }.getOrDefault(ScrapCategory.MOBILES)
                val pricePkr = com.example.util.InputSanitizer.safeFiniteDouble(
                    doc.getDouble("pricePkr") ?: 0.0,
                    fallback = 0.0,
                    min = 0.0
                )
                val unit = (doc.getString("unit") ?: "Piece").trim().ifBlank { "Piece" }.take(40)
                val changePkr = com.example.util.InputSanitizer.safeFiniteDouble(
                    doc.getDouble("changePkr") ?: 0.0,
                    fallback = 0.0,
                    min = -10_000_000.0,
                    max = 10_000_000.0
                )
                val lowRange = com.example.util.InputSanitizer.safeFiniteDouble(
                    doc.getDouble("lowRangePkr") ?: (pricePkr * 0.9),
                    fallback = pricePkr * 0.9,
                    min = 0.0
                )
                val highRange = com.example.util.InputSanitizer.safeFiniteDouble(
                    doc.getDouble("highRangePkr") ?: (pricePkr * 1.1),
                    fallback = pricePkr * 1.1,
                    min = lowRange
                )
                val grade = (doc.getString("purityOrGrade") ?: "Grade A").trim().take(140)
                val desc = (doc.getString("description") ?: "").trim().take(1000)
                val hot = doc.getBoolean("isHotDemand") ?: false
                val featured = doc.getBoolean("isFeatured") ?: false

                list.add(
                    ScrapRateItem(
                        id = id,
                        name = name,
                        urduName = urduName,
                        category = category,
                        pricePkr = pricePkr,
                        unit = unit,
                        changePkr = changePkr,
                        lowRangePkr = lowRange,
                        highRangePkr = highRange,
                        purityOrGrade = grade,
                        description = desc,
                        isHotDemand = hot,
                        isFeatured = featured
                    )
                )
            } catch (_: Exception) {
                // skip malformed doc
            }
        }
        return list
    }

    private fun mergeProfileSnapshot(context: Context, snapshot: DocumentSnapshot) {
        ScrapRepository.mergeCloudProfile(
            context = context,
            name = snapshot.getString("dealerName") ?: ScrapRepository.DEALER_NAME,
            o1Name = snapshot.getString("dealerOwner1") ?: ScrapRepository.DEALER_OWNER_1,
            o1Phone = snapshot.getString("dealerPhone1") ?: ScrapRepository.DEALER_PHONE_1,
            o1Wa = snapshot.getString("dealerPhone1Wa") ?: ScrapRepository.DEALER_WHATSAPP_1,
            o2Name = snapshot.getString("dealerOwner2") ?: ScrapRepository.DEALER_OWNER_2,
            o2Phone = snapshot.getString("dealerPhone2") ?: ScrapRepository.DEALER_PHONE_2,
            o2Wa = snapshot.getString("dealerPhone2Wa") ?: ScrapRepository.DEALER_WHATSAPP_2,
            location = snapshot.getString("dealerLocation") ?: ScrapRepository.DEALER_LOCATION,
            specialty = snapshot.getString("dealerSpecialty") ?: ScrapRepository.DEALER_SPECIALTY,
            announcement = snapshot.getString("announcementText") ?: "",
            annEnabled = snapshot.getBoolean("isAnnouncementEnabled") ?: false,
            o3Name = snapshot.getString("dealerOwner3") ?: ScrapRepository.DEALER_OWNER_3,
            o3Phone = snapshot.getString("dealerPhone3") ?: ScrapRepository.DEALER_PHONE_3,
            o3Wa = snapshot.getString("dealerPhone3Wa") ?: ScrapRepository.DEALER_WHATSAPP_3
        )
    }

    private fun notifyAppUpdateIfNew(context: Context, config: RemoteAppReleaseConfig) {
        if (!config.isUpdateAvailable(BuildConfig.VERSION_CODE)) return
        val lastNotifiedVersion = PreferencesManager.getLastNotifiedRemoteVersionCode(context)
        if (config.latestVersionCode <= lastNotifiedVersion) return
        PreferencesManager.setLastNotifiedRemoteVersionCode(context, config.latestVersionCode)
        val isUrdu = PreferencesManager.getAppLanguage(context) == "ur"
        RateAlertNotifier.notifyAppUpdateAvailable(
            context = context,
            versionName = config.latestVersionName,
            message = config.updateMessage,
            isUrdu = isUrdu
        )
    }

    companion object {
        private const val TAG = "BackgroundRateWorker"
        private const val COLLECTION_RATES = "scrap_rates"
        private const val COLLECTION_PROFILE = "dealer_profile"
        private const val DOC_PROFILE = "profile"
        private const val COLLECTION_APP_CONFIG = "app_config"
        private const val DOC_RELEASE = "release"
        private const val ALERT_COOLDOWN_MS = 6L * 60L * 60L * 1000L

        /**
         * Evaluates saved customer Target Rate Watchlist thresholds cleanly in background or tests.
         * Returns the list of triggered item summaries that fired notifications.
         */
        fun evaluateWatchlistInBackground(
            context: Context,
            nowMs: Long = System.currentTimeMillis()
        ): List<String> {
            val rules = PreferencesManager.loadRateAlerts(context)
            if (rules.isEmpty()) return emptyList()

            val cityName = PreferencesManager.getDefaultCity(context)
            val city = runCatching { MandiCity.valueOf(cityName) }.getOrDefault(MandiCity.PAKPATTAN)
            val cityRates = ScrapRepository.getRatesForCity(city).associateBy { it.id }

            val triggeredSummaries = mutableListOf<String>()
            var changedAny = false
            val updatedRules = rules.map { rule ->
                if (!rule.isActive) return@map rule
                val current = cityRates[rule.rateItemId] ?: return@map rule
                val hit = if (rule.triggerWhenAbove) {
                    current.pricePkr >= rule.targetPricePkr
                } else {
                    current.pricePkr <= rule.targetPricePkr
                }
                val lastSent = rule.lastTriggeredAt ?: 0L
                if (hit && (nowMs - lastSent) > ALERT_COOLDOWN_MS) {
                    changedAny = true
                    triggeredSummaries.add("${rule.itemName} (Rs. ${current.pricePkr.roundToInt()})")
                    rule.copy(lastTriggeredAt = nowMs)
                } else {
                    rule
                }
            }

            if (changedAny) {
                PreferencesManager.saveRateAlerts(context, updatedRules)
                val isUrdu = PreferencesManager.getAppLanguage(context) == "ur"
                RateAlertNotifier.notifyTargetRateAlerts(
                    context = context,
                    triggeredNames = triggeredSummaries,
                    isUrdu = isUrdu
                )
            }
            return triggeredSummaries
        }
    }
}
