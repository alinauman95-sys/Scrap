package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.model.DecodedIcChip
import com.example.util.OperationType
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Locale

sealed class IcFirestoreSearchResult {
    object Idle : IcFirestoreSearchResult()
    data class Searching(val query: String) : IcFirestoreSearchResult()
    data class Found(
        val chip: DecodedIcChip,
        val isLiveFirestore: Boolean,
        val queryTimeMs: Long
    ) : IcFirestoreSearchResult()
    data class NotFound(
        val query: String,
        val suggestions: List<String>
    ) : IcFirestoreSearchResult()
    data class Error(val message: String) : IcFirestoreSearchResult()
}

object FirestoreIcRepository {

    private const val TAG = "FirestoreIcRepo"
    private const val COLLECTION_IC_SPECS = "ic_specifications"

    private var firestore: FirebaseFirestore? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _searchResult = MutableStateFlow<IcFirestoreSearchResult>(IcFirestoreSearchResult.Idle)
    val searchResult: StateFlow<IcFirestoreSearchResult> = _searchResult.asStateFlow()

    private val _popularChips = MutableStateFlow<List<DecodedIcChip>>(emptyList())
    val popularChips: StateFlow<List<DecodedIcChip>> = _popularChips.asStateFlow()

    @Synchronized
    fun init(context: Context) {
        val appCtx = context.applicationContext ?: context
        scope.launch {
            try {
                IcDecoderEngine.initFromAssets(appCtx)
            } catch (t: Throwable) {
                if (t is kotlinx.coroutines.CancellationException) throw t
                Log.e(TAG, "Failed to init IC decoder assets", t)
            }
        }
        if (firestore == null) {
            try {
                FirebaseApp.initializeApp(appCtx)
                val databaseId = appCtx.getString(R.string.firestore_database_id)
                require(databaseId.isNotBlank() && databaseId != "(default)") {
                    "firestore_database_id must not be blank or (default)"
                }
                val app = FirebaseApp.getInstance()
                firestore = FirebaseFirestore.getInstance(app, databaseId)
                Log.d(TAG, "Firestore initialized for IC Repository with DB: $databaseId")
            } catch (t: Throwable) {
                Log.e(TAG, "Failed to init Firestore for IC Repository", t)
            }
        }
        if (FirestoreRateSyncManager.isAdminVerified()) {
            seedInitialSpecsIfNeeded()
        }
    }

    /**
     * Seeds initial EMMC, eMCP, uMCP, and UFS chips to Firestore if collection is empty
     */
    private fun seedInitialSpecsIfNeeded() {
        val db = firestore ?: return
        if (!FirestoreRateSyncManager.isAdminVerified()) return
        scope.launch {
            try {
                val snapshot = db.collection(COLLECTION_IC_SPECS).limit(3).get().await()
                if (snapshot.isEmpty) {
                    Log.d(TAG, "Seeding popular EMMC / eMCP / UFS models to Firestore...")
                    val sampleChips = listOf(
                        // 2026 Flagship UFS 4.0 / uMCP5 / Apple NVMe
                        DecodedIcChip(
                            partNumber = "KLUFG8RHHD-B0G1",
                            manufacturer = "Samsung Electronics",
                            chipType = "UFS 4.0 Flash Storage",
                            romCapacity = "512 GB",
                            ramCapacity = "N/A (Standalone)",
                            bgaPackage = "BGA-153",
                            scrapValuePkr = 4800.0,
                            scrapRangePkr = "Rs. 4512 - Rs. 5088",
                            scrapGrade = "512GB 2ic / UFS",
                            typicalPhones = "Galaxy S24 Ultra, S25 Ultra, Xiaomi 14 Ultra, OnePlus 12",
                            description = "Samsung V-NAND V7 512GB UFS 4.0 flagship high-speed flash.",
                            pinCount = 153,
                            deviceCategory = "Mobile Phone",
                            generationEra = "Ultra Flagship (512GB-2TB)",
                            busSpeed = "UFS 4.0 Dual-Lane (4200 MB/s)",
                            operatingVoltage = "VCC: 2.5V / VCCQ: 1.2V"
                        ),
                        DecodedIcChip(
                            partNumber = "HN8T26DEHK",
                            manufacturer = "SK Hynix",
                            chipType = "UFS 4.0 4D NAND Flash",
                            romCapacity = "512 GB",
                            ramCapacity = "N/A (Standalone)",
                            bgaPackage = "BGA-153",
                            scrapValuePkr = 4800.0,
                            scrapRangePkr = "Rs. 4512 - Rs. 5088",
                            scrapGrade = "512GB 2ic / UFS",
                            typicalPhones = "Vivo X100, iQOO 12, OnePlus 12, Realme GT 6",
                            description = "SK Hynix 512GB UFS 4.0 high-speed mobile NAND.",
                            pinCount = 153,
                            deviceCategory = "Mobile Phone",
                            generationEra = "Ultra Flagship (512GB-2TB)",
                            busSpeed = "UFS 4.0 Dual-Lane (4200 MB/s)",
                            operatingVoltage = "VCC: 2.5V / VCCQ: 1.2V"
                        ),
                        DecodedIcChip(
                            partNumber = "KMJIA001CM-B515",
                            manufacturer = "Samsung Electronics",
                            chipType = "uMCP (UFS 3.1 + LPDDR5)",
                            romCapacity = "256 GB",
                            ramCapacity = "12 GB LPDDR5",
                            bgaPackage = "BGA-254",
                            scrapValuePkr = 4600.0,
                            scrapRangePkr = "Rs. 4324 - Rs. 4876",
                            scrapGrade = "256GB 3ic LPDDR",
                            typicalPhones = "Poco F5, Redmi Note 13 Pro, Vivo V30 Pro, Realme 12 Pro+",
                            description = "Samsung uMCP5 256GB UFS 3.1 + 12GB LPDDR5 BGA-254 combo IC.",
                            pinCount = 254,
                            deviceCategory = "Mobile Phone",
                            generationEra = "Mainstream (128GB-256GB)",
                            busSpeed = "UFS 3.1 + LPDDR5",
                            operatingVoltage = "VCC: 2.5V / VCCQ: 1.2V"
                        ),
                        DecodedIcChip(
                            partNumber = "KM81A001MM-BC11",
                            manufacturer = "Samsung Electronics",
                            chipType = "uMCP (UFS + LPDDR4X)",
                            romCapacity = "512 GB",
                            ramCapacity = "12 GB LPDDR4X",
                            bgaPackage = "BGA-254",
                            scrapValuePkr = 5800.0,
                            scrapRangePkr = "Rs. 5450 - Rs. 6150",
                            scrapGrade = "512GB 3ic / uMCP",
                            typicalPhones = "Motorola Edge 50 Series, Transsion / Xiaomi 512GB Phones",
                            description = "Datasheet-verified 512GB UFS memory package with 12GB LPDDR4X RAM.",
                            pinCount = 254,
                            deviceCategory = "Mobile Phone",
                            generationEra = "Ultra Flagship (512GB-2TB)",
                            busSpeed = "UFS 3.1 + LPDDR4X",
                            operatingVoltage = "VCC: 2.5V / VCCQ: 1.2V"
                        ),
                        DecodedIcChip(
                            partNumber = "AP-IP16-1TB-NVME",
                            manufacturer = "Apple Custom Silicon",
                            chipType = "Apple Custom NVMe NAND Flash",
                            romCapacity = "1 TB",
                            ramCapacity = "A18 Pro Controller Interface",
                            bgaPackage = "BGA-110",
                            scrapValuePkr = 3200.0,
                            scrapRangePkr = "Rs. 2900 - Rs. 3600",
                            scrapGrade = "Grade A+ (Highest Recovery)",
                            typicalPhones = "iPhone 16 Pro, iPhone 16 Pro Max",
                            description = "High purity gold bond wire and multi-die PCIe NVMe NAND storage array.",
                            pinCount = 110,
                            deviceCategory = "MacBook / Apple",
                            generationEra = "Ultra Flagship (512GB-2TB)",
                            busSpeed = "PCIe Gen4 NVMe 4-Lane",
                            operatingVoltage = "VCC: 3.3V / VCCQ: 1.8V"
                        ),
                        // UFS uMCP
                        DecodedIcChip(
                            partNumber = "KM8F9001JM-B813",
                            manufacturer = "Samsung Electronics",
                            chipType = "uMCP (UFS + LPDDR4X)",
                            romCapacity = "256 GB",
                            ramCapacity = "8 GB LPDDR4X",
                            bgaPackage = "BGA-254",
                            scrapValuePkr = 4600.0,
                            scrapRangePkr = "Rs. 4324 - Rs. 4876",
                            scrapGrade = "256GB 3ic LPDDR",
                            typicalPhones = "Samsung A15/A54, Tecno Spark 20 Pro, Vivo V27, Oppo Reno 8",
                            description = "Datasheet-verified 256GB UFS + 8GB LPDDR4X single-package mobile memory IC.",
                            pinCount = 254,
                            deviceCategory = "Mobile Phone",
                            generationEra = "Mainstream (128GB-256GB)",
                            busSpeed = "UFS 2.2/3.1 + LPDDR4X",
                            operatingVoltage = "VCC: 2.5V / VCCQ: 1.2V"
                        ),
                        DecodedIcChip(
                            partNumber = "KLUDG8V1EE-B0C1",
                            manufacturer = "Samsung Electronics",
                            chipType = "UFS 3.1 Flash Memory",
                            romCapacity = "128 GB",
                            ramCapacity = "N/A (Standalone)",
                            bgaPackage = "BGA-153",
                            scrapValuePkr = 450.0,
                            scrapRangePkr = "Rs. 400 - Rs. 500",
                            scrapGrade = "Grade A",
                            typicalPhones = "Redmi Note 10 Pro, Poco X3 Pro, Realme GT",
                            description = "High-speed 128GB UFS 3.1 memory for 5G smartphones.",
                            pinCount = 153,
                            deviceCategory = "Mobile Phone",
                            generationEra = "Mainstream (128GB-256GB)",
                            busSpeed = "UFS 3.1 Gear 4 (2100 MB/s)",
                            operatingVoltage = "VCC: 3.3V / VCCQ: 1.2V"
                        ),
                        // eMCP / uMCP (BGA-254 / BGA-221)
                        DecodedIcChip(
                            partNumber = "KM3H6001CA-B515",
                            manufacturer = "Samsung Electronics",
                            chipType = "eMCP (eMMC 5.1 + LPDDR4X)",
                            romCapacity = "64 GB",
                            ramCapacity = "6 GB LPDDR4X",
                            bgaPackage = "BGA-254",
                            scrapValuePkr = 4700.0,
                            scrapRangePkr = "Rs. 4418 - Rs. 4982",
                            scrapGrade = "64GB EMCP Rate",
                            typicalPhones = "Redmi Note 8 Pro (64GB), Realme 6, Oppo A91",
                            description = "Datasheet-verified 64GB eMMC 5.1 + 6GB LPDDR4X 254-ball combo IC.",
                            pinCount = 254,
                            deviceCategory = "Mobile Phone",
                            generationEra = "Standard (32GB-64GB)",
                            busSpeed = "eMMC 5.1 + LPDDR4X",
                            operatingVoltage = "VCC: 3.3V / VDD1: 1.8V / VDD2: 1.1V"
                        ),
                        DecodedIcChip(
                            partNumber = "H9HP52ACPMMDAR",
                            manufacturer = "SK Hynix",
                            chipType = "eMCP (eMMC 5.1 + LPDDR4X)",
                            romCapacity = "64 GB",
                            ramCapacity = "4 GB LPDDR4X",
                            bgaPackage = "BGA-254",
                            scrapValuePkr = 4700.0,
                            scrapRangePkr = "Rs. 4418 - Rs. 4982",
                            scrapGrade = "64GB EMCP Rate",
                            typicalPhones = "Redmi Note 9, Poco M2, Realme C15/7i, Oppo A53",
                            description = "Datasheet-verified SK Hynix 64GB eMMC 5.1 + 4GB LPDDR4X 254-ball eMCP.",
                            pinCount = 254,
                            deviceCategory = "Mobile Phone",
                            generationEra = "Standard (32GB-64GB)",
                            busSpeed = "eMMC 5.1 + LPDDR4X",
                            operatingVoltage = "VCC: 3.3V / VCCQ: 1.8V"
                        ),
                        DecodedIcChip(
                            partNumber = "KMDP6001AM-B425",
                            manufacturer = "Samsung Electronics",
                            chipType = "eMCP (eMMC 5.1 + LPDDR4X)",
                            romCapacity = "64 GB",
                            ramCapacity = "4 GB LPDDR4X",
                            bgaPackage = "BGA-254",
                            scrapValuePkr = 4700.0,
                            scrapRangePkr = "Rs. 4418 - Rs. 4982",
                            scrapGrade = "64GB EMCP Rate",
                            typicalPhones = "Redmi Note 9, Samsung A12/A21s, Infinix Hot 10S, Vivo Y20",
                            description = "Datasheet-verified 64GB eMMC 5.1 + 4GB LPDDR4X BGA-254 eMCP chip.",
                            pinCount = 254,
                            deviceCategory = "Mobile Phone",
                            generationEra = "Standard (32GB-64GB)",
                            busSpeed = "eMMC 5.1 + LPDDR4X",
                            operatingVoltage = "VCC: 3.3V / VDD1: 1.8V / VDD2: 1.1V"
                        ),
                        DecodedIcChip(
                            partNumber = "KMRX1000BM-B614",
                            manufacturer = "Samsung Electronics",
                            chipType = "eMCP (eMMC 5.1 + LPDDR3)",
                            romCapacity = "32 GB",
                            ramCapacity = "3 GB LPDDR3",
                            bgaPackage = "BGA-221",
                            scrapValuePkr = 1350.0,
                            scrapRangePkr = "Rs. 1269 - Rs. 1431",
                            scrapGrade = "32GB EMCP Rate",
                            typicalPhones = "Redmi 7A, Samsung J6+, Infinix Hot 8",
                            description = "32GB budget phone IC. Highly common in scrap lots.",
                            pinCount = 221,
                            deviceCategory = "Mobile Phone",
                            generationEra = "Standard (32GB-64GB)",
                            busSpeed = "eMMC 5.1 HS400 (400 MB/s)",
                            operatingVoltage = "VCC: 3.3V / VCCQ: 1.8V"
                        ),
                        // Standalone eMMC
                        DecodedIcChip(
                            partNumber = "KLMAG2WE4A-A001",
                            manufacturer = "Samsung Electronics",
                            chipType = "eMMC 4.5 Flash",
                            romCapacity = "16 GB",
                            ramCapacity = "N/A (Standalone)",
                            bgaPackage = "BGA-153",
                            scrapValuePkr = 300.0,
                            scrapRangePkr = "Rs. 282 - Rs. 318",
                            scrapGrade = "16GB 2ic Rate",
                            typicalPhones = "Galaxy S3, Galaxy Note 2, Huawei G700",
                            description = "Legacy 16GB eMMC 4.5 flash memory.",
                            pinCount = 153,
                            deviceCategory = "Mobile Phone",
                            generationEra = "Legacy (4GB-16GB)",
                            busSpeed = "eMMC 4.5 HS200 (200 MB/s)",
                            operatingVoltage = "VCC: 3.3V / VCCQ: 1.8V"
                        ),
                        // Micron
                        DecodedIcChip(
                            partNumber = "MT29TZZZ7D7EKKBT",
                            manufacturer = "Micron Technology",
                            chipType = "eMCP (eMMC 5.1 + LPDDR3)",
                            romCapacity = "32 GB",
                            ramCapacity = "3 GB LPDDR3",
                            bgaPackage = "BGA-221",
                            scrapValuePkr = 1350.0,
                            scrapRangePkr = "Rs. 1269 - Rs. 1431",
                            scrapGrade = "32GB EMCP Rate",
                            typicalPhones = "Motorola Moto G5 Plus / E4 Plus, Lenovo / Oppo A57",
                            description = "Datasheet-verified Micron 256Gb (32GB) eMMC + 24Gb (3GB) LPDDR3 eMCP.",
                            pinCount = 221,
                            deviceCategory = "Mobile Phone",
                            generationEra = "Standard (32GB-64GB)",
                            busSpeed = "eMMC 5.1 + LPDDR3",
                            operatingVoltage = "VCC: 3.3V / VCCQ: 1.8V"
                        ),
                        // Kioxia (Toshiba)
                        DecodedIcChip(
                            partNumber = "THGBMHG8C2LBAIL",
                            manufacturer = "Kioxia / Toshiba",
                            chipType = "UFS 2.1 Flash Memory",
                            romCapacity = "32 GB",
                            ramCapacity = "N/A (Standalone)",
                            bgaPackage = "BGA-153",
                            scrapValuePkr = 160.0,
                            scrapRangePkr = "Rs. 130 - Rs. 190",
                            scrapGrade = "Grade B+",
                            typicalPhones = "Huawei Mate 9, Google Pixel 2, Sony Xperia XZ",
                            description = "First-generation BiCS 3D NAND UFS memory chip.",
                            pinCount = 153,
                            deviceCategory = "Mobile Phone",
                            generationEra = "Standard (32GB-64GB)",
                            busSpeed = "UFS 2.1 HS-G3 (11.6 Gbps)",
                            operatingVoltage = "VCC: 3.3V / VCCQ: 1.8V"
                        ),
                        // Laptop / BGA SSD
                        DecodedIcChip(
                            partNumber = "KUS040202M-B000",
                            manufacturer = "Samsung Electronics",
                            chipType = "Laptop PM991a BGA NVMe SSD",
                            romCapacity = "512 GB",
                            ramCapacity = "N/A (Host Memory Buffer)",
                            bgaPackage = "BGA-499",
                            scrapValuePkr = 1850.0,
                            scrapRangePkr = "Rs. 1600 - Rs. 2100",
                            scrapGrade = "Grade A+ (Premium Laptop)",
                            typicalPhones = "Surface Pro 7, Dell XPS 13, Lenovo ThinkPad X1 Fold",
                            description = "Ultra-compact single-chip BGA PCIe 3.0 x4 NVMe SSD for slim ultrabooks.",
                            pinCount = 499,
                            deviceCategory = "Laptop & Ultrabook",
                            generationEra = "Ultra Flagship (512GB-2TB)",
                            busSpeed = "PCIe Gen3 x4 NVMe 1.4 (3100 MB/s)",
                            operatingVoltage = "3.3V Core Rail"
                        )
                    )

                    val liveSeedChips = sampleChips.map { IcDecoderEngine.applyLiveRates(it) }
                    val batch = db.batch()
                    for (chip in liveSeedChips) {
                        val docId = normalizeDocId(chip.partNumber)
                        val ref = db.collection(COLLECTION_IC_SPECS).document(docId)
                        batch.set(ref, chipToFirestoreMap(chip), SetOptions.merge())
                    }
                    batch.commit().await()
                    Log.d(TAG, "Successfully seeded ${sampleChips.size} IC specifications to Firestore")
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.w(TAG, "Error checking/seeding IC specs: ${e.message}")
            }
        }
    }

    /**
     * Search EMMC, eMCP, or UFS IC model number in Firestore.
     */
    fun searchIcModel(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isBlank()) {
            _searchResult.value = IcFirestoreSearchResult.Idle
            return
        }

        val startTime = System.currentTimeMillis()
        _searchResult.value = IcFirestoreSearchResult.Searching(query)

        scope.launch {
            val db = firestore
            val cleanQuery = query.uppercase(Locale.getDefault())
            val docId = normalizeDocId(cleanQuery)

            var foundChip: DecodedIcChip? = null
            var isLiveFromFirestore = false

            // 1. Direct Firestore document query
            if (db != null) {
                try {
                    val directDoc = db.collection(COLLECTION_IC_SPECS).document(docId).get().await()
                    if (directDoc.exists()) {
                        foundChip = parseFirestoreChip(directDoc.data)
                        isLiveFromFirestore = true
                    } else {
                        // 2. Prefix query in Firestore where partNumber startsWith cleanQuery
                        val querySnap = db.collection(COLLECTION_IC_SPECS)
                            .whereGreaterThanOrEqualTo("partNumber", cleanQuery)
                            .whereLessThanOrEqualTo("partNumber", cleanQuery + "\uf8ff")
                            .limit(1)
                            .get()
                            .await()

                        if (!querySnap.isEmpty) {
                            val doc = querySnap.documents[0]
                            foundChip = parseFirestoreChip(doc.data)
                            isLiveFromFirestore = true
                        }
                    }
                } catch (e: Exception) {
                    handleFirestoreError(e, OperationType.GET, "$COLLECTION_IC_SPECS/$docId")
                    Log.w(TAG, "Firestore query exception: ${e.message}")
                }
            }

            // 3. Fallback to local IcDecoderEngine
            if (foundChip == null) {
                val localDecoded = IcDecoderEngine.decode(cleanQuery)
                if (!IcDecoderEngine.isUnverifiedChip(localDecoded)) {
                    foundChip = localDecoded
                    isLiveFromFirestore = false

                    // Cache discovered chip to Firestore only when authenticated as verified Admin
                    if (db != null && FirestoreRateSyncManager.isAdminVerified()) {
                        try {
                            db.collection(COLLECTION_IC_SPECS).document(docId)
                                .set(chipToFirestoreMap(localDecoded), SetOptions.merge())
                                .addOnFailureListener { err ->
                                    handleFirestoreError(err, OperationType.WRITE, "$COLLECTION_IC_SPECS/$docId")
                                }
                            Log.d(TAG, "Cached decoded chip to Firestore: ${localDecoded.partNumber}")
                        } catch (e: Exception) {
                            handleFirestoreError(e, OperationType.WRITE, "$COLLECTION_IC_SPECS/$docId")
                        }
                    }
                }
            }

            val elapsedMs = System.currentTimeMillis() - startTime

            if (foundChip != null) {
                val liveChip = IcDecoderEngine.applyLiveRates(foundChip).copy(isCloudResult = isLiveFromFirestore)
                _searchResult.value = IcFirestoreSearchResult.Found(
                    chip = liveChip,
                    isLiveFirestore = isLiveFromFirestore,
                    queryTimeMs = elapsedMs
                )
            } else {
                // Return suggested chips that might match part of query
                val suggestions = listOf(
                    "KLUFG8RHHD-B0G1",
                    "KMJIA001CM-B515",
                    "KM8V8001JM-B813",
                    "KM8F9001JM-B813",
                    "HN8T26DEHK",
                    "H9RT1G66ABMPR",
                    "H9HP52ACPMMDAR",
                    "KMDP6001AM-B425",
                    "THGJFGT2T85BAIL",
                    "KMRX1000BM-B614"
                ).filter { it.contains(cleanQuery.take(4), ignoreCase = true) }
                    .ifEmpty { listOf("KLUFG8RHHD-B0G1", "KM8V8001JM-B813", "KM3V6001CM-B705", "KMDP6001AM-B425") }

                _searchResult.value = IcFirestoreSearchResult.NotFound(
                    query = cleanQuery,
                    suggestions = suggestions
                )
            }
        }
    }

    /**
     * Direct suspend lookup in Firestore ic_specifications collection.
     */
    suspend fun findChipInFirestore(rawQuery: String): DecodedIcChip? {
        val db = firestore ?: return null
        val cleanQuery = rawQuery.trim().uppercase(Locale.getDefault())
        if (cleanQuery.isBlank()) return null
        val docId = normalizeDocId(cleanQuery)
        return try {
            val directDoc = db.collection(COLLECTION_IC_SPECS).document(docId).get().await()
            if (directDoc.exists()) {
                parseFirestoreChip(directDoc.data)
            } else {
                val querySnap = db.collection(COLLECTION_IC_SPECS)
                    .whereGreaterThanOrEqualTo("partNumber", cleanQuery)
                    .whereLessThanOrEqualTo("partNumber", cleanQuery + "\uf8ff")
                    .limit(1)
                    .get()
                    .await()
                if (!querySnap.isEmpty) {
                    parseFirestoreChip(querySnap.documents[0].data)
                } else {
                    null
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "$COLLECTION_IC_SPECS/$docId")
            Log.w(TAG, "Suspend Firestore lookup failed: ${e.message}")
            null
        }
    }

    /**
     * Allows verified Admin to register new custom IC model specifications to Firestore.
     */
    suspend fun saveIcSpecificationSuspend(chip: DecodedIcChip): Boolean {
        val db = firestore ?: return false
        if (!FirestoreRateSyncManager.isAdminVerified()) return false
        return try {
            val docId = normalizeDocId(chip.partNumber)
            db.collection(COLLECTION_IC_SPECS).document(docId)
                .set(chipToFirestoreMap(chip), SetOptions.merge())
                .await()
            true
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, COLLECTION_IC_SPECS)
            Log.e(TAG, "Failed to save IC to Firestore", e)
            false
        }
    }

    /**
     * Allows verified Admin to register new custom IC model specifications to Firestore
     */
    fun saveIcSpecificationToFirestore(chip: DecodedIcChip, onComplete: (Boolean) -> Unit) {
        val db = firestore
        if (db == null || !FirestoreRateSyncManager.isAdminVerified()) {
            onComplete(false)
            return
        }

        scope.launch {
            val ok = saveIcSpecificationSuspend(chip)
            onComplete(ok)
        }
    }

    fun resetSearch() {
        _searchResult.value = IcFirestoreSearchResult.Idle
    }

    private fun normalizeDocId(raw: String): String {
        val sanitized = raw.trim()
            .uppercase(Locale.getDefault())
            .replace(Regex("[^A-Z0-9_\\-]"), "_")
            .take(120)
        return sanitized.ifBlank { "IC_UNKNOWN" }
    }

    private fun chipToFirestoreMap(chip: DecodedIcChip): Map<String, Any> {
        return mapOf(
            "partNumber" to chip.partNumber.trim().ifBlank { "UNKNOWN" }.take(80),
            "manufacturer" to chip.manufacturer.trim().ifBlank { "Generic" }.take(100),
            "chipType" to chip.chipType.trim().ifBlank { "Memory IC" }.take(140),
            "romCapacity" to chip.romCapacity.trim().ifBlank { "N/A" }.take(80),
            "ramCapacity" to chip.ramCapacity.trim().take(80),
            "bgaPackage" to chip.bgaPackage.trim().ifBlank { "BGA" }.take(80),
            "scrapValuePkr" to com.example.util.InputSanitizer.safeFiniteDouble(chip.scrapValuePkr, fallback = 0.0, min = 0.0),
            "scrapRangePkr" to chip.scrapRangePkr.trim().take(100),
            "scrapGrade" to chip.scrapGrade.trim().take(100),
            "typicalPhones" to chip.typicalPhones.trim().take(300),
            "description" to chip.description.trim().take(1000),
            "pinCount" to chip.pinCount.coerceIn(0, 5000),
            "deviceCategory" to chip.deviceCategory.trim().take(80),
            "generationEra" to chip.generationEra.trim().take(80),
            "busSpeed" to chip.busSpeed.trim().take(100),
            "operatingVoltage" to chip.operatingVoltage.trim().take(100),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    private fun parseFirestoreChip(data: Map<String, Any?>?): DecodedIcChip? {
        if (data == null) return null
        return try {
            val partNumber = data["partNumber"] as? String ?: ""
            if (partNumber.isBlank()) return null

            DecodedIcChip(
                partNumber = partNumber,
                manufacturer = data["manufacturer"] as? String ?: "Generic",
                chipType = data["chipType"] as? String ?: "eMMC/UFS Memory",
                romCapacity = data["romCapacity"] as? String ?: "N/A",
                ramCapacity = data["ramCapacity"] as? String ?: "N/A",
                bgaPackage = data["bgaPackage"] as? String ?: "BGA-153",
                scrapValuePkr = (data["scrapValuePkr"] as? Number)?.toDouble() ?: 0.0,
                scrapRangePkr = data["scrapRangePkr"] as? String ?: "Market Rate",
                scrapGrade = data["scrapGrade"] as? String ?: "Grade A",
                typicalPhones = data["typicalPhones"] as? String ?: "Android / Mobile Motherboards",
                description = data["description"] as? String ?: "",
                pinCount = (data["pinCount"] as? Number)?.toInt() ?: 153,
                deviceCategory = data["deviceCategory"] as? String ?: "Mobile Phone",
                generationEra = data["generationEra"] as? String ?: "Standard",
                busSpeed = data["busSpeed"] as? String ?: "High Speed Bus",
                operatingVoltage = data["operatingVoltage"] as? String ?: "VCC: 3.3V / VCCQ: 1.8V",
                isCloudResult = true
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing chip from Firestore data", e)
            null
        }
    }
}
