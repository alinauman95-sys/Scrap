package com.example.data.repository

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.model.Customer
import com.example.data.model.DispatchBiltyRecord
import com.example.data.model.DispatchStatus
import com.example.data.model.PosInvoice
import com.example.data.model.ProfitEntryType
import com.example.data.model.ProfitLedgerEntry
import com.example.util.InputSanitizer
import com.example.util.OperationType
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val shopName: String = "",
    val phone: String = "",
    val preferredCity: String = "LAHORE",
    val preferredLanguage: String = "en",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCustomerRecord(
    @DocumentId val id: String = "",
    val name: String = "",
    val phone: String = "",
    val city: String = "Pakpattan",
    val shopName: String = "",
    val totalPurchasedPkr: Double = 0.0,
    val balanceDuePkr: Double = 0.0,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCustomer(): Customer = Customer(
        id = id,
        name = name,
        phone = phone,
        city = city,
        shopName = shopName,
        totalPurchasedPkr = totalPurchasedPkr,
        balanceDuePkr = balanceDuePkr,
        notes = notes
    )
}

@Keep
@IgnoreExtraProperties
data class CloudInvoiceRecord(
    @DocumentId val id: String = "",
    val invoiceId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerCity: String = "Pakpattan",
    val transactionType: String = "Purchase (خریداری)",
    val paymentStatus: String = "Paid Cash (نقد ادا)",
    val timestamp: Long = 0L,
    val grossTotalPkr: Double = 0.0,
    val totalDeductionPkr: Double = 0.0,
    val netPayablePkr: Double = 0.0,
    val amountPaidPkr: Double = 0.0,
    val balanceDuePkr: Double = 0.0,
    val itemsSummary: String = "",
    val itemCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toPosInvoice(): PosInvoice = PosInvoice(
        invoiceId = invoiceId.ifBlank { id },
        customerName = customerName,
        customerPhone = customerPhone,
        customerCity = customerCity,
        transactionType = transactionType,
        paymentStatus = paymentStatus,
        timestamp = timestamp,
        items = emptyList(),
        grossTotalPkr = grossTotalPkr,
        totalDeductionPkr = totalDeductionPkr,
        netPayablePkr = netPayablePkr,
        amountPaidPkr = amountPaidPkr,
        balanceDuePkr = balanceDuePkr
    )
}

@Keep
@IgnoreExtraProperties
data class CloudIcHistoryRecord(
    @DocumentId val id: String = "",
    val partNumber: String = "",
    val manufacturer: String = "",
    val chipType: String = "",
    val scrapValuePkr: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminUserDoc(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val label: String = "",
    val role: String = "partner_admin",
    val addedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudDispatchRecord(
    @DocumentId val id: String = "",
    val lotCode: String = "",
    val biltyNumber: String = "",
    val transportAdda: String = "",
    val destinationCity: String = "Lahore",
    val recipientName: String = "",
    val recipientPhone: String = "",
    val bagCount: Long = 1L,
    val weightKg: Double = 0.0,
    val declaredValuePkr: Double = 0.0,
    val status: String = "PACKED",
    val notes: String = "",
    val timestamp: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDispatchRecord(): DispatchBiltyRecord = DispatchBiltyRecord(
        id = id,
        lotCode = lotCode.ifBlank { id },
        biltyNumber = biltyNumber,
        transportAdda = transportAdda,
        destinationCity = destinationCity.ifBlank { "Lahore" },
        recipientName = recipientName,
        recipientPhone = recipientPhone,
        bagCount = bagCount.toInt().coerceIn(0, 10_000),
        weightKg = weightKg,
        declaredValuePkr = declaredValuePkr,
        status = runCatching { DispatchStatus.valueOf(status) }.getOrDefault(DispatchStatus.PACKED),
        notes = notes,
        timestamp = if (timestamp > 0L) timestamp else System.currentTimeMillis()
    )
}

@Keep
@IgnoreExtraProperties
data class CloudProfitEntryRecord(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "General",
    val entryType: String = "EXPENSE",
    val amountPkr: Double = 0.0,
    val notes: String = "",
    val timestamp: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toProfitLedgerEntry(): ProfitLedgerEntry = ProfitLedgerEntry(
        id = id,
        title = title,
        category = category,
        entryType = runCatching { ProfitEntryType.valueOf(entryType) }.getOrDefault(ProfitEntryType.EXPENSE),
        amountPkr = amountPkr,
        notes = notes,
        timestamp = if (timestamp > 0L) timestamp else System.currentTimeMillis()
    )
}

class UserDataRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun currentUid(): String? = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()

    private fun requireUserId(): String {
        return currentUid()
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.trim().replace(Regex("[^A-Za-z0-9_\\-]"), "_").take(100)
        return cleaned.ifBlank { "doc_" + System.currentTimeMillis() }
    }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String,
        shopName: String = "",
        phone: String = "",
        preferredCity: String = "LAHORE",
        preferredLanguage: String = "en"
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        val safeName = displayName.trim().ifBlank { "Malik Scrap User" }.take(80)
        val existing = try {
            docRef.get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }

        if (!existing.exists()) {
            val payload = mapOf(
                "userId" to uid,
                "displayName" to safeName,
                "email" to email.trim().take(120),
                "shopName" to shopName.trim().take(120),
                "phone" to phone.trim().take(40),
                "preferredCity" to preferredCity.trim().take(40),
                "preferredLanguage" to preferredLanguage.trim().take(16),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            try {
                docRef.set(payload).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, docRef.path)
                throw e
            }
        } else {
            val updates = mapOf(
                "displayName" to safeName,
                "email" to email.trim().take(120),
                "shopName" to shopName.trim().take(120),
                "phone" to phone.trim().take(40),
                "preferredCity" to preferredCity.trim().take(40),
                "preferredLanguage" to preferredLanguage.trim().take(16),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            try {
                docRef.set(updates, SetOptions.merge()).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, docRef.path)
                throw e
            }
        }
    }

    suspend fun getUserProfile(userId: String = requireUserId()): UserProfileDoc? {
        val docRef = db.collection("users").document(userId)
        return try {
            docRef.get().await()
                .toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }
    }

    fun observeCustomers(userId: String): Flow<List<CloudCustomerRecord>> = flow {
        val path = "users/$userId/customers"
        emitAll(
            db.collection("users").document(userId).collection("customers")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudCustomerRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && currentUid() == userId) {
                        handleFirestoreError(exToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveCustomer(customer: Customer): Result<String> = runCatching {
        val uid = requireUserId()
        val docId = sanitizeDocId(customer.id)
        val docRef = db.collection("users").document(uid).collection("customers").document(docId)
        val existing = try {
            docRef.get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }

        if (!existing.exists()) {
            val payload = mapOf(
                "name" to customer.name.trim().ifBlank { "Customer" }.take(100),
                "phone" to customer.phone.trim().ifBlank { "N/A" }.take(40),
                "city" to customer.city.trim().ifBlank { "Pakpattan" }.take(60),
                "shopName" to customer.shopName.trim().take(120),
                "totalPurchasedPkr" to InputSanitizer.safeFiniteDouble(customer.totalPurchasedPkr),
                "balanceDuePkr" to InputSanitizer.safeFiniteDouble(customer.balanceDuePkr),
                "notes" to customer.notes.trim().take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            try {
                docRef.set(payload).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, docRef.path)
                throw e
            }
        } else {
            val updates = mapOf(
                "name" to customer.name.trim().ifBlank { "Customer" }.take(100),
                "phone" to customer.phone.trim().ifBlank { "N/A" }.take(40),
                "city" to customer.city.trim().ifBlank { "Pakpattan" }.take(60),
                "shopName" to customer.shopName.trim().take(120),
                "totalPurchasedPkr" to InputSanitizer.safeFiniteDouble(customer.totalPurchasedPkr),
                "balanceDuePkr" to InputSanitizer.safeFiniteDouble(customer.balanceDuePkr),
                "notes" to customer.notes.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            try {
                docRef.set(updates, SetOptions.merge()).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, docRef.path)
                throw e
            }
        }
        docId
    }

    suspend fun deleteCustomer(customerId: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        val docId = sanitizeDocId(customerId)
        val docRef = db.collection("users").document(uid).collection("customers").document(docId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    fun observeInvoices(userId: String): Flow<List<CloudInvoiceRecord>> = flow {
        val path = "users/$userId/invoices"
        emitAll(
            db.collection("users").document(userId).collection("invoices")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudInvoiceRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && currentUid() == userId) {
                        handleFirestoreError(exToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveInvoice(invoice: PosInvoice): Result<String> = runCatching {
        val uid = requireUserId()
        val docId = sanitizeDocId(invoice.invoiceId)
        val docRef = db.collection("users").document(uid).collection("invoices").document(docId)
        val itemsSummary = invoice.items.joinToString(", ") { "${it.name} x${it.quantity}" }.take(600)
        val safeInvoiceId = invoice.invoiceId.trim().ifBlank { docId }.take(64)
        val payload = mapOf(
            "invoiceId" to safeInvoiceId,
            "customerName" to invoice.customerName.trim().ifBlank { "Walk-in" }.take(100),
            "customerPhone" to invoice.customerPhone.trim().ifBlank { "N/A" }.take(40),
            "customerCity" to invoice.customerCity.trim().ifBlank { "Pakpattan" }.take(60),
            "transactionType" to invoice.transactionType.trim().ifBlank { "Purchase" }.take(60),
            "paymentStatus" to invoice.paymentStatus.trim().ifBlank { "Cash" }.take(60),
            "timestamp" to invoice.timestamp.coerceAtLeast(0L),
            "grossTotalPkr" to InputSanitizer.safeFiniteDouble(invoice.grossTotalPkr),
            "totalDeductionPkr" to InputSanitizer.safeFiniteDouble(invoice.totalDeductionPkr),
            "netPayablePkr" to InputSanitizer.safeFiniteDouble(invoice.netPayablePkr),
            "amountPaidPkr" to InputSanitizer.safeFiniteDouble(invoice.amountPaidPkr),
            "balanceDuePkr" to InputSanitizer.safeFiniteDouble(invoice.balanceDuePkr),
            "itemsSummary" to itemsSummary,
            "itemCount" to invoice.items.size.coerceIn(0, 1000).toLong(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            docRef.set(payload).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
        docId
    }

    fun observeIcHistory(userId: String): Flow<List<CloudIcHistoryRecord>> = flow {
        val path = "users/$userId/ic_history"
        emitAll(
            db.collection("users").document(userId).collection("ic_history")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudIcHistoryRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                        .take(15)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && currentUid() == userId) {
                        handleFirestoreError(exToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveIcHistory(
        partNumber: String,
        manufacturer: String,
        chipType: String,
        scrapValuePkr: Double
    ): Result<String> = runCatching {
        val uid = requireUserId()
        val docId = sanitizeDocId(partNumber)
        val docRef = db.collection("users").document(uid).collection("ic_history").document(docId)
        val existing = try {
            docRef.get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }

        val safeScrapValue = InputSanitizer.safeFiniteDouble(scrapValuePkr)
        if (!existing.exists()) {
            val payload = mapOf(
                "partNumber" to partNumber.trim().ifBlank { docId }.take(64),
                "manufacturer" to manufacturer.trim().ifBlank { "Generic" }.take(80),
                "chipType" to chipType.trim().ifBlank { "Memory IC" }.take(100),
                "scrapValuePkr" to safeScrapValue,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            try {
                docRef.set(payload).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, docRef.path)
                throw e
            }
        } else {
            val updates = mapOf(
                "manufacturer" to manufacturer.trim().ifBlank { "Generic" }.take(80),
                "chipType" to chipType.trim().ifBlank { "Memory IC" }.take(100),
                "scrapValuePkr" to safeScrapValue,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            try {
                docRef.set(updates, SetOptions.merge()).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, docRef.path)
                throw e
            }
        }
        docId
    }

    sealed interface AdminCheckResult {
        data object Authorized : AdminCheckResult
        data object Denied : AdminCheckResult
        data class Error(val message: String) : AdminCheckResult
    }

    suspend fun verifyAdminStatus(
        uid: String,
        email: String?,
        isEmailVerified: Boolean
    ): AdminCheckResult {
        if (isBootstrappedAdminEmail(email)) {
            return if (isEmailVerified) {
                AdminCheckResult.Authorized
            } else {
                AdminCheckResult.Error(
                    "Admin email ($email) verified nahi hai. Baraye meherbani verified Google account se sign in karein."
                )
            }
        }
        val docRef = db.collection("admins").document(sanitizeDocId(uid))
        return try {
            val exists = withTimeout(12_000L) {
                docRef.get().await().exists()
            }
            if (exists) {
                AdminCheckResult.Authorized
            } else {
                AdminCheckResult.Denied
            }
        } catch (e: TimeoutCancellationException) {
            AdminCheckResult.Error(
                "Admin verification timeout ho gaya. Internet connection check karein aur dobara koshish karein."
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            AdminCheckResult.Error(
                "Admin verification complete nahi ho saki (${e.code.name}). Baraye meherbani internet connection check karein aur dobara koshish karein."
            )
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            AdminCheckResult.Error(
                "Admin verification failed. Baraye meherbani internet connection check karein aur dobara koshish karein."
            )
        }
    }

    suspend fun checkIsAdmin(uid: String, email: String?, isEmailVerified: Boolean): Boolean {
        return verifyAdminStatus(uid, email, isEmailVerified) is AdminCheckResult.Authorized
    }

    fun observePartnerAdmins(): Flow<List<AdminUserDoc>> = flow {
        val uid = requireUserId()
        val path = "admins"
        emitAll(
            db.collection("admins")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AdminUserDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && currentUid() == uid) {
                        handleFirestoreError(exToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun grantPartnerAdmin(
        partnerUid: String,
        partnerEmail: String = "",
        label: String = "Partner Admin"
    ): Result<Unit> = runCatching {
        val adminUid = requireUserId()
        val docId = sanitizeDocId(partnerUid)
        require(docId == partnerUid.trim() && docId.isNotBlank()) {
            "Invalid Firebase UID format"
        }
        val docRef = db.collection("admins").document(docId)
        val existing = try {
            docRef.get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }

        if (!existing.exists()) {
            val payload = mapOf(
                "uid" to docId,
                "email" to partnerEmail.trim().take(120),
                "label" to label.trim().ifBlank { "Partner Admin" }.take(80),
                "role" to "partner_admin",
                "addedBy" to adminUid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            try {
                docRef.set(payload).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, docRef.path)
                throw e
            }
        } else {
            val updates = mapOf(
                "email" to partnerEmail.trim().take(120),
                "label" to label.trim().ifBlank { "Partner Admin" }.take(80),
                "role" to "partner_admin",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            try {
                docRef.set(updates, SetOptions.merge()).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, docRef.path)
                throw e
            }
        }
    }

    suspend fun revokePartnerAdmin(partnerUid: String): Result<Unit> = runCatching {
        requireUserId()
        val docId = sanitizeDocId(partnerUid)
        val docRef = db.collection("admins").document(docId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    // --- Feature 4: Admin Parcel Dispatches & Bilty Tracker ---

    fun observeDispatches(userId: String): Flow<List<CloudDispatchRecord>> = flow {
        val path = "users/$userId/dispatches"
        emitAll(
            db.collection("users").document(userId).collection("dispatches")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudDispatchRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.timestamp }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && currentUid() == userId) {
                        handleFirestoreError(exToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveDispatch(record: DispatchBiltyRecord): Result<String> = runCatching {
        val uid = requireUserId()
        val docId = sanitizeDocId(record.id)
        val docRef = db.collection("users").document(uid).collection("dispatches").document(docId)
        val existing = try {
            docRef.get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }

        val commonFields = mapOf(
            "lotCode" to record.lotCode.trim().ifBlank { docId }.take(80),
            "biltyNumber" to record.biltyNumber.trim().take(80),
            "transportAdda" to record.transportAdda.trim().take(120),
            "destinationCity" to record.destinationCity.trim().ifBlank { "Lahore" }.take(80),
            "recipientName" to record.recipientName.trim().take(120),
            "recipientPhone" to record.recipientPhone.trim().take(40),
            "bagCount" to record.bagCount.coerceIn(0, 10_000).toLong(),
            "weightKg" to InputSanitizer.safeFiniteDouble(record.weightKg),
            "declaredValuePkr" to InputSanitizer.safeFiniteDouble(record.declaredValuePkr),
            "status" to record.status.name,
            "notes" to record.notes.trim().take(600),
            "timestamp" to record.timestamp.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            if (!existing.exists()) {
                docRef.set(commonFields + ("createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                docRef.set(commonFields, SetOptions.merge()).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (!existing.exists()) OperationType.CREATE else OperationType.UPDATE,
                docRef.path
            )
            throw e
        }
        docId
    }

    suspend fun deleteDispatch(dispatchId: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        val docId = sanitizeDocId(dispatchId)
        val docRef = db.collection("users").document(uid).collection("dispatches").document(docId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    // --- Feature 6: Admin Purchase-vs-Sale & Expense Profit Ledger ---

    fun observeProfitEntries(userId: String): Flow<List<CloudProfitEntryRecord>> = flow {
        val path = "users/$userId/profit_entries"
        emitAll(
            db.collection("users").document(userId).collection("profit_entries")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudProfitEntryRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.timestamp }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && currentUid() == userId) {
                        handleFirestoreError(exToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveProfitEntry(entry: ProfitLedgerEntry): Result<String> = runCatching {
        val uid = requireUserId()
        val docId = sanitizeDocId(entry.id)
        val docRef = db.collection("users").document(uid).collection("profit_entries").document(docId)
        val existing = try {
            docRef.get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }

        val commonFields = mapOf(
            "title" to entry.title.trim().ifBlank { "Mandi Entry" }.take(160),
            "category" to entry.category.trim().ifBlank { "General" }.take(80),
            "entryType" to entry.entryType.name,
            "amountPkr" to InputSanitizer.safeFiniteDouble(entry.amountPkr),
            "notes" to entry.notes.trim().take(600),
            "timestamp" to entry.timestamp.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            if (!existing.exists()) {
                docRef.set(commonFields + ("createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                docRef.set(commonFields, SetOptions.merge()).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (!existing.exists()) OperationType.CREATE else OperationType.UPDATE,
                docRef.path
            )
            throw e
        }
        docId
    }

    suspend fun deleteProfitEntry(entryId: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        val docId = sanitizeDocId(entryId)
        val docRef = db.collection("users").document(uid).collection("profit_entries").document(docId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    companion object {
        const val BOOTSTRAPPED_ADMIN_EMAIL = "aminashan052@gmail.com"
        const val ALI_SHAN_ADMIN_EMAIL = "malikman3706@gmail.com"
        val AUTHORIZED_ADMIN_EMAILS: Set<String> = setOf(
            BOOTSTRAPPED_ADMIN_EMAIL,
            ALI_SHAN_ADMIN_EMAIL
        )

        fun isBootstrappedAdminEmail(email: String?): Boolean {
            val clean = email?.trim()?.lowercase().orEmpty()
            return clean.isNotEmpty() && clean in AUTHORIZED_ADMIN_EMAILS
        }
    }
}
