package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.model.Customer
import com.example.data.model.PosInvoice
import com.example.data.model.ScrapLotItem
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

class UserDataRepositoryRuleTest : FirestoreEmulatorTestBase() {

    private suspend fun setAuthEmailVerified(email: String, verified: Boolean) = withContext(Dispatchers.IO) {
        val user = checkNotNull(auth.currentUser) { "Must be signed in" }
        val uid = user.uid
        val url = URL("http://127.0.0.1:9099/identitytoolkit.googleapis.com/v1/projects/demo-no-project/accounts:update")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer owner")
        }
        val body = """{"localId":"$uid","emailVerified":$verified}"""
        conn.outputStream.use { it.write(body.toByteArray()) }
        val code = conn.responseCode
        conn.disconnect()
        check(code in 200..299) { "Auth emulator admin accounts:update failed with HTTP $code" }
        auth.signOut()
        signInTestUser(email)
        check(auth.currentUser?.isEmailVerified == verified) {
            "Expected emailVerified=$verified for $email, got ${auth.currentUser?.isEmailVerified}"
        }
    }

    @Test
    fun ensureUserProfile_andCustomerCrud_succeedsForAuthenticatedOwner() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val repo = UserDataRepository(firestore)

        val profileRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            repo.ensureUserProfile(
                displayName = "Ali Malik",
                email = ALICE_EMAIL,
                shopName = "Malik Mobile IC",
                phone = "03014243420",
                preferredCity = "PAKPATTAN",
                preferredLanguage = "ur"
            )
        }
        assertTrue("ensureUserProfile failed: ${profileRes.exceptionOrNull()}", profileRes.isSuccess)

        val profile = withTimeout(DEFAULT_TIMEOUT_MS) { repo.getUserProfile(aliceUid) }
        assertNotNull(profile)
        assertEquals("Ali Malik", profile?.displayName)

        val custId = "cust_" + UUID.randomUUID().toString().take(8)
        val customer = Customer(
            id = custId,
            name = "Haji Electronics",
            phone = "03001234567",
            city = "Pakpattan",
            shopName = "Haji Telecom",
            totalPurchasedPkr = 12000.0,
            balanceDuePkr = 2000.0,
            notes = "VIP customer"
        )
        val saveRes = withTimeout(DEFAULT_TIMEOUT_MS) { repo.saveCustomer(customer) }
        assertTrue("saveCustomer failed: ${saveRes.exceptionOrNull()}", saveRes.isSuccess)

        val observed = withTimeout(FLOW_TIMEOUT_MS) {
            repo.observeCustomers(aliceUid).first { list -> list.any { it.id == custId } }
        }
        assertTrue(observed.any { it.id == custId && it.name == "Haji Electronics" })

        val delRes = withTimeout(DEFAULT_TIMEOUT_MS) { repo.deleteCustomer(custId) }
        assertTrue("deleteCustomer failed: ${delRes.exceptionOrNull()}", delRes.isSuccess)
    }

    @Test
    fun saveInvoice_andIcHistory_succeedsForAuthenticatedOwner() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val repo = UserDataRepository(firestore)

        val invId = "MLK_" + UUID.randomUUID().toString().take(10)
        val invoice = PosInvoice(
            invoiceId = invId,
            customerName = "Ali Scrap",
            customerPhone = "03057377774",
            customerCity = "Lahore",
            transactionType = "Purchase",
            paymentStatus = "Paid Cash",
            timestamp = System.currentTimeMillis(),
            items = listOf(
                ScrapLotItem(
                    id = "item_1",
                    name = "5G Motherboards",
                    unit = "Piece",
                    unitPricePkr = 1450.0,
                    quantity = 2.0,
                    deductionPercent = 0.0
                )
            ),
            grossTotalPkr = 2900.0,
            totalDeductionPkr = 0.0,
            netPayablePkr = 2900.0,
            amountPaidPkr = 2900.0,
            balanceDuePkr = 0.0
        )

        val invRes = withTimeout(DEFAULT_TIMEOUT_MS) { repo.saveInvoice(invoice) }
        assertTrue("saveInvoice failed: ${invRes.exceptionOrNull()}", invRes.isSuccess)

        val observedInvoices = withTimeout(FLOW_TIMEOUT_MS) {
            repo.observeInvoices(aliceUid).first { list -> list.any { it.invoiceId == invId } }
        }
        assertTrue(observedInvoices.any { it.invoiceId == invId })

        val histRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            repo.saveIcHistory(
                partNumber = "SM8750-AB",
                manufacturer = "Qualcomm Snapdragon",
                chipType = "Snapdragon 8 Elite SoC",
                scrapValuePkr = 520.0
            )
        }
        assertTrue("saveIcHistory failed: ${histRes.exceptionOrNull()}", histRes.isSuccess)

        val observedHistory = withTimeout(FLOW_TIMEOUT_MS) {
            repo.observeIcHistory(aliceUid).first { list -> list.any { it.partNumber == "SM8750-AB" } }
        }
        assertTrue(observedHistory.any { it.partNumber == "SM8750-AB" })
    }

    @Test
    fun observeCustomers_crossUserAccess_failsWithPermissionDenied() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = UserDataRepository(firestore)
        val custId = "cust_" + UUID.randomUUID().toString().take(8)
        withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.saveCustomer(
                Customer(
                    id = custId,
                    name = "Private Ledger",
                    phone = "03009998877",
                    city = "Pakpattan",
                    shopName = "Private",
                    totalPurchasedPkr = 5000.0,
                    balanceDuePkr = 1000.0
                )
            ).getOrThrow()
        }

        signInTestUser(BOB_EMAIL)
        val bobRepo = UserDataRepository(firestore)
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                bobRepo.observeCustomers(aliceUid).first()
            }
            fail("Expected cross-user observeCustomers to fail with PERMISSION_DENIED")
        } catch (e: Exception) {
            val fsEx = checkNotNull(e.unwrapFirestoreException()) {
                "Expected nested FirebaseFirestoreException, got $e"
            }
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, fsEx.code)
        }
    }

    @Test
    fun observeCustomers_unauthenticatedUser_failsWithPermissionDenied() = runBlocking {
        auth.signOut()
        val repo = UserDataRepository(firestore)
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                repo.observeCustomers("alice_unauth_uid").first()
            }
            fail("Expected unauthenticated observeCustomers to fail with PERMISSION_DENIED")
        } catch (e: Exception) {
            val fsEx = checkNotNull(e.unwrapFirestoreException()) {
                "Expected nested FirebaseFirestoreException, got $e"
            }
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, fsEx.code)
        }
    }

    @Test
    fun checkIsAdmin_andPartnerAdminGrantRevoke_enforcesVerifiedAdminRules() = runBlocking {
        val repo = UserDataRepository(firestore)

        // Regular non-admin user is denied admin status and cannot write to /admins
        val bobUid = signInTestUser(BOB_EMAIL)
        setAuthEmailVerified(BOB_EMAIL, true)
        assertFalse(withTimeout(DEFAULT_TIMEOUT_MS) { repo.checkIsAdmin(bobUid, BOB_EMAIL, true) })
        val unauthorizedGrant = withTimeout(DEFAULT_TIMEOUT_MS) {
            repo.grantPartnerAdmin(bobUid, BOB_EMAIL, "Self Promotion")
        }
        assertTrue(unauthorizedGrant.isFailure)
        val unauthEx = checkNotNull(unauthorizedGrant.exceptionOrNull()?.unwrapFirestoreException())
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, unauthEx.code)

        // Unverified email spoofing bootstrapped admin email fails checkIsAdmin & rules
        val adminUid = signInTestUser(UserDataRepository.BOOTSTRAPPED_ADMIN_EMAIL)
        setAuthEmailVerified(UserDataRepository.BOOTSTRAPPED_ADMIN_EMAIL, false)
        assertFalse(withTimeout(DEFAULT_TIMEOUT_MS) {
            repo.checkIsAdmin(adminUid, UserDataRepository.BOOTSTRAPPED_ADMIN_EMAIL, false)
        })

        // Verified bootstrapped admin succeeds in checkIsAdmin & can grant/revoke partner admins
        setAuthEmailVerified(UserDataRepository.BOOTSTRAPPED_ADMIN_EMAIL, true)
        assertTrue(withTimeout(DEFAULT_TIMEOUT_MS) {
            repo.checkIsAdmin(adminUid, UserDataRepository.BOOTSTRAPPED_ADMIN_EMAIL, true)
        })

        val grantRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            repo.grantPartnerAdmin(bobUid, BOB_EMAIL, "Ali Shan Partner")
        }
        assertTrue("grantPartnerAdmin failed: ${grantRes.exceptionOrNull()}", grantRes.isSuccess)

        // Now Bob's UID passes checkIsAdmin via /admins/{uid}
        signInTestUser(BOB_EMAIL)
        setAuthEmailVerified(BOB_EMAIL, true)
        assertTrue(withTimeout(DEFAULT_TIMEOUT_MS) { repo.checkIsAdmin(bobUid, BOB_EMAIL, true) })

        // Cleanup partner grant as verified bootstrapped admin
        signInTestUser(UserDataRepository.BOOTSTRAPPED_ADMIN_EMAIL)
        setAuthEmailVerified(UserDataRepository.BOOTSTRAPPED_ADMIN_EMAIL, true)
        val revokeRes = withTimeout(DEFAULT_TIMEOUT_MS) { repo.revokePartnerAdmin(bobUid) }
        assertTrue("revokePartnerAdmin failed: ${revokeRes.exceptionOrNull()}", revokeRes.isSuccess)
    }

    @Test
    fun publicCatalogRates_unauthenticatedCustomerCanRead_cannotWrite() = runBlocking {
        // Seed a valid rate item as verified bootstrapped admin
        signInTestUser(UserDataRepository.BOOTSTRAPPED_ADMIN_EMAIL)
        setAuthEmailVerified(UserDataRepository.BOOTSTRAPPED_ADMIN_EMAIL, true)

        val rateId = "rate_" + UUID.randomUUID().toString().take(8)
        withTimeout(DEFAULT_TIMEOUT_MS) {
            firestore.collection("scrap_rates").document(rateId).set(
                mapOf(
                    "id" to rateId,
                    "name" to "5G Motherboards",
                    "urduName" to "5 جی مدر بورڈز",
                    "category" to "BOARDS",
                    "pricePkr" to 1450.0,
                    "unit" to "Piece",
                    "changePkr" to 50.0,
                    "lowRangePkr" to 1350.0,
                    "highRangePkr" to 1550.0,
                    "purityOrGrade" to "Grade A",
                    "description" to "Verified mandi rate",
                    "isFeatured" to true,
                    "isHotDemand" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

        // Unauthenticated customer reads rate cleanly
        auth.signOut()
        val snap = withTimeout(DEFAULT_TIMEOUT_MS) {
            firestore.collection("scrap_rates").document(rateId).get().await()
        }
        assertTrue(snap.exists())
        assertEquals("5G Motherboards", snap.getString("name"))

        // Unauthenticated customer write MUST fail with PERMISSION_DENIED
        try {
            withTimeout(DEFAULT_TIMEOUT_MS) {
                firestore.collection("scrap_rates").document(rateId).update("pricePkr", 1.0).await()
            }
            fail("Expected unauthenticated rate update to fail with PERMISSION_DENIED")
        } catch (e: Exception) {
            val fsEx = checkNotNull(e.unwrapFirestoreException()) {
                "Expected nested FirebaseFirestoreException, got $e"
            }
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, fsEx.code)
        }
    }

    private companion object {
        const val ALICE_EMAIL = "alice@test.com"
        const val BOB_EMAIL = "bob@test.com"
        const val DEFAULT_TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 3000L
    }
}
