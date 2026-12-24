package com.example

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.Customer
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.PreferencesManager
import com.example.ui.screens.CalculatorScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ScrapViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class PosDuplicateKhataAndCustomerSelectionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        PreferencesManager.clearSensitiveLedgerCache(context)
        PreferencesManager.setTextScaleFactor(context, 1.0f)
        PreferencesManager.setDisplayScaleFactor(context, 1.0f)
        PreferencesManager.setOpenInPosByDefault(context, false)
        PreferencesManager.setPosFocusMode(context, false)
    }

    @Test
    fun adminPosBill_clearsLotAndCustomPaid_whileReceiptKeepsItems() {
        val vm = ScrapViewModel()
        vm.setAdminModeForTest(true)

        val cust = Customer(
            id = "CUST-DUP",
            name = "Tariq Scrap",
            phone = "03001234567",
            city = "Pakpattan",
            balanceDuePkr = 1000.0
        )
        vm.addOrUpdateCustomer(context, cust)
        vm.selectCustomer(cust)
        vm.addCustomLotItem(
            name = "Unique POS Lot Item",
            unit = "Piece",
            pricePkr = 5000.0,
            quantity = 1.0,
            deduction = 0.0
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculatorScreen(viewModel = vm, onNavigateToRates = {})
                }
            }
        }
        composeTestRule.waitForIdle()

        // Enter custom paid amount Rs. 1000 (so Rs. 4000 Udhaar)
        composeTestRule.onNodeWithTag("pos_main_lazy_column")
            .performScrollToNode(hasTestTag("pos_amount_paid_input"))
        composeTestRule.onNodeWithTag("pos_amount_paid_input").performTextReplacement("1000")
        composeTestRule.waitForIdle()

        // Tap "POS Bill"
        composeTestRule.onNodeWithTag("generate_pos_invoice_button").performClick()
        composeTestRule.waitForIdle()

        // Lot must already be cleared immediately after creating an admin-verified invoice
        assertTrue("Lot should be cleared after admin POS Bill", vm.lotItems.value.isEmpty())
        assertEquals(1, vm.posInvoices.value.size)
        val savedInv = vm.posInvoices.value.first()
        assertTrue(savedInv.isAdminVerified)
        assertEquals(1, savedInv.items.size)
        assertEquals("Unique POS Lot Item", savedInv.items.first().name)
        assertEquals(5000.0, vm.selectedCustomer.value?.balanceDuePkr ?: 0.0, 0.01)

        // Receipt dialog must still display the saved item and invoice ID
        composeTestRule.onNode(
            hasText("Unique POS Lot Item", substring = true) and hasAnyAncestor(isDialog())
        ).assertIsDisplayed()
        composeTestRule.onNode(
            hasText(savedInv.invoiceId, substring = true) and hasAnyAncestor(isDialog())
        ).assertIsDisplayed()

        // Dismiss receipt via Done & Clear, then add a new item and verify stale "1000" paid input was reset
        composeTestRule.onNodeWithText("Done & Clear").performClick()
        composeTestRule.waitForIdle()
        vm.addCustomLotItem(
            name = "Next Lot Item",
            unit = "Piece",
            pricePkr = 3200.0,
            quantity = 1.0,
            deduction = 0.0
        )
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pos_main_lazy_column")
            .performScrollToNode(hasTestTag("pos_amount_paid_input"))
        composeTestRule.onNodeWithTag("pos_amount_paid_input").assertTextContains("3200")
    }

    @Test
    fun customerEstimate_doesNotClearLot() {
        val vm = ScrapViewModel()
        vm.setAdminModeForTest(false)
        vm.addCustomLotItem(
            name = "Customer Estimate Board",
            unit = "Piece",
            pricePkr = 2500.0,
            quantity = 1.0,
            deduction = 0.0
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculatorScreen(viewModel = vm, onNavigateToRates = {})
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("generate_pos_invoice_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals("Estimate must NOT clear the lot", 1, vm.lotItems.value.size)
        assertTrue("Estimate must NOT save to admin invoices", vm.posInvoices.value.isEmpty())
        composeTestRule.onNode(
            hasText("Customer Estimate Board", substring = true) and hasAnyAncestor(isDialog())
        ).assertIsDisplayed()
    }

    @Test
    fun cloudSyncAndLoadCustomers_keepWalkInAndRefreshSelectedById() {
        val vm = ScrapViewModel()
        vm.setAdminModeForTest(true)
        assertNull(vm.selectedCustomer.value)

        val custA = Customer(id = "CUST-A", name = "Ali", phone = "03001111111", city = "Pakpattan", balanceDuePkr = 1000.0)
        val custB = Customer(id = "CUST-B", name = "Bilal", phone = "03002222222", city = "Lahore", balanceDuePkr = 2000.0)

        // Cloud sync with Walk-in selected must keep Walk-in (null)
        vm.applySyncedCustomers(context, listOf(custA, custB))
        assertNull(vm.selectedCustomer.value)

        // Reloading from local storage with Walk-in selected must also keep Walk-in (null)
        val reloaded = ScrapViewModel()
        reloaded.setAdminModeForTest(true)
        reloaded.loadCustomers(context)
        assertNull(reloaded.selectedCustomer.value)

        // Selecting custB and syncing an updated custB refreshes custB by id without switching to custA
        vm.selectCustomer(custB)
        val custBUpdated = custB.copy(name = "Bilal Trader", balanceDuePkr = 9500.0)
        vm.applySyncedCustomers(context, listOf(custA, custBUpdated))
        assertEquals("CUST-B", vm.selectedCustomer.value?.id)
        assertEquals("Bilal Trader", vm.selectedCustomer.value?.name)
        assertEquals(9500.0, vm.selectedCustomer.value?.balanceDuePkr ?: 0.0, 0.01)

        // If the selected customer disappears in cloud sync, fall back to Walk-in (null)
        vm.applySyncedCustomers(context, listOf(custA))
        assertNull(vm.selectedCustomer.value)
    }

    @Test
    fun deleteCustomer_selectsWalkInWhenDeletedCustomerWasSelected() {
        val vm = ScrapViewModel()
        vm.setAdminModeForTest(true)

        val custA = Customer(id = "CUST-1", name = "Ahmed", phone = "03001110001", city = "Pakpattan")
        val custB = Customer(id = "CUST-2", name = "Hamza", phone = "03002220002", city = "Multan")
        vm.addOrUpdateCustomer(context, custA)
        vm.addOrUpdateCustomer(context, custB)

        // Deleting a non-selected customer keeps the selected customer intact
        vm.selectCustomer(custA)
        vm.deleteCustomer(context, custB.id)
        assertEquals(custA.id, vm.selectedCustomer.value?.id)

        // Deleting the selected customer selects Walk-in (null), not any remaining customer
        vm.addOrUpdateCustomer(context, custB)
        assertEquals(custA.id, vm.selectedCustomer.value?.id)
        vm.deleteCustomer(context, custA.id)
        assertNull(vm.selectedCustomer.value)
    }

    @Test
    fun savingPaymentOrEditingCustomer_neverSwitchesSelectedCustomer() {
        val vm = ScrapViewModel()
        vm.setAdminModeForTest(true)

        val custA = Customer(id = "CUST-PAY-A", name = "Kamran", phone = "03003330001", city = "Pakpattan", balanceDuePkr = 5000.0)
        val custB = Customer(id = "CUST-PAY-B", name = "Salman", phone = "03003330002", city = "Sahiwal", balanceDuePkr = 3000.0)

        // Adding while Walk-in is selected must NOT switch away from Walk-in
        vm.addOrUpdateCustomer(context, custA)
        vm.addOrUpdateCustomer(context, custB)
        assertNull(vm.selectedCustomer.value)

        // Recording a Wasooli payment while Walk-in is selected must keep Walk-in selected
        vm.recordCustomerPayment(
            context = context,
            customer = custA,
            amountPaidPkr = 1500.0,
            paymentMethod = "Cash",
            sendWhatsAppReceipt = false
        )
        assertNull(vm.selectedCustomer.value)
        assertEquals(3500.0, vm.customers.value.first { it.id == custA.id }.balanceDuePkr, 0.01)

        // Selecting custB, then paying or editing custA must NOT switch selectedCustomer to custA
        vm.selectCustomer(custB)
        vm.recordCustomerPayment(
            context = context,
            customer = vm.customers.value.first { it.id == custA.id },
            amountPaidPkr = 500.0,
            paymentMethod = "Online",
            sendWhatsAppReceipt = false
        )
        assertEquals(custB.id, vm.selectedCustomer.value?.id)
        assertEquals(3000.0, vm.customers.value.first { it.id == custA.id }.balanceDuePkr, 0.01)

        vm.addOrUpdateCustomer(context, custA.copy(name = "Kamran Edited"))
        assertEquals(custB.id, vm.selectedCustomer.value?.id)

        // Editing the ALREADY selected customer refreshes its fields in place
        vm.addOrUpdateCustomer(context, custB.copy(name = "Salman Updated"))
        assertEquals(custB.id, vm.selectedCustomer.value?.id)
        assertEquals("Salman Updated", vm.selectedCustomer.value?.name)
    }

    @Test
    fun icCatalog_runtimeDistinctCountMatchesUserGuide() {
        IcDecoderEngine.initFromAssets(context)
        val count = IcDecoderEngine.getAllCatalogChips().size
        assertNotNull(count)
        assertEquals("Guide IC count should match IcDecoderEngine catalog size", 1776, count)
    }
}
