package com.example

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.Customer
import com.example.data.model.MandiCity
import com.example.data.model.ScrapRateItem
import com.example.data.repository.PreferencesManager
import com.example.data.repository.ScrapRepository
import com.example.ui.components.buildEscPosReceiptText
import com.example.ui.screens.CalculatorScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.ScrapViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
class PosQuickBillAndKhataRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        PreferencesManager.clearSensitiveLedgerCache(context)
        PreferencesManager.setAutoApplyCustomerLastRate(context, true)
        PreferencesManager.setTextScaleFactor(context, 1.0f)
        PreferencesManager.setDisplayScaleFactor(context, 1.0f)
        PreferencesManager.setOpenInPosByDefault(context, false)
        PreferencesManager.setPosFocusMode(context, false)
    }

    @After
    fun tearDown() {
        PreferencesManager.setTextScaleFactor(context, 1.0f)
        PreferencesManager.setDisplayScaleFactor(context, 1.0f)
        PreferencesManager.setOpenInPosByDefault(context, false)
        PreferencesManager.setPosFocusMode(context, false)
    }

    @Test
    fun customerLastRate_isRememberedPerCustomerIsolatedAndClearedOnLock() {
        val vm = ScrapViewModel()
        vm.setAdminModeForTest(true)

        val custA = Customer(
            id = "CUST-A",
            name = "Bilal Trader",
            phone = "03001112223",
            city = "Pakpattan",
            balanceDuePkr = 0.0
        )
        val custB = Customer(
            id = "CUST-B",
            name = "Usman Mobile",
            phone = "03009998887",
            city = "Sahiwal",
            balanceDuePkr = 0.0
        )
        vm.addOrUpdateCustomer(context, custA)
        vm.addOrUpdateCustomer(context, custB)
        vm.selectCustomer(custA)

        val catalogRate = ScrapRepository.getRatesForCity(MandiCity.PAKPATTAN).first()
        val negotiatedPrice = catalogRate.pricePkr + 350.0

        // Customer A sells item at custom negotiated price
        vm.addCustomLotItem(
            name = catalogRate.name,
            unit = catalogRate.unit,
            pricePkr = negotiatedPrice,
            quantity = 2.0,
            deduction = 5.0
        )
        vm.generatePosInvoice(
            context = context,
            customerName = custA.name,
            customerPhone = custA.phone,
            customerCity = custA.city,
            transactionType = "Purchase (خریداری)",
            paymentStatus = "Cash (نقد)",
            amountPaid = vm.totalNetPkr
        )
        vm.clearLot()

        // Verify persisted rate record & ViewModel lookup for Customer A
        val recA = vm.getCustomerLastRateForItem(custA, catalogRate.name)
        assertNotNull(recA)
        assertEquals(negotiatedPrice, recA!!.lastRatePkr, 0.01)
        assertEquals(5.0, recA.lastDeductionPercent, 0.01)

        // Adding the catalog item later for Customer A auto-applies Rs. negotiatedPrice
        vm.addRateToLot(catalogRate, quantity = 1.0)
        assertEquals(1, vm.lotItems.value.size)
        assertEquals(negotiatedPrice, vm.lotItems.value.first().unitPricePkr, 0.01)
        assertEquals(5.0, vm.lotItems.value.first().deductionPercent, 0.01)

        // Switching to Customer B does NOT leak Customer A's negotiated price
        vm.clearLot()
        vm.selectCustomer(custB)
        assertNull(vm.getCustomerLastRateForItem(custB, catalogRate.name))
        vm.addRateToLot(catalogRate, quantity = 1.0)
        assertEquals(catalogRate.pricePkr, vm.lotItems.value.first().unitPricePkr, 0.01)

        // Switching back to Customer A while Mandi item is in lot lets 1-tap applyCustomerLastRatesToCurrentLot update it
        vm.selectCustomer(custA)
        val updatedCount = vm.applyCustomerLastRatesToCurrentLot(custA)
        assertEquals(1, updatedCount)
        assertEquals(negotiatedPrice, vm.lotItems.value.first().unitPricePkr, 0.01)

        // Fresh ViewModel reload restores persisted last rates in Admin Mode
        val reloadedVm = ScrapViewModel()
        reloadedVm.setAdminModeForTest(true)
        reloadedVm.loadCustomers(context)
        val reloadedRec = reloadedVm.getCustomerLastRateForItem(custA, catalogRate.name)
        assertNotNull(reloadedRec)
        assertEquals(negotiatedPrice, reloadedRec!!.lastRatePkr, 0.01)

        // Sensitive cache clear / locking Admin removes all customer last rate memory
        reloadedVm.setAdminModeForTest(false)
        assertNull(reloadedVm.getCustomerLastRateForItem(custA, catalogRate.name))
        PreferencesManager.clearSensitiveLedgerCache(context)
        assertTrue(PreferencesManager.loadCustomerLastRates(context).isEmpty())
    }

    @Test
    fun khataBakayaRunningMath_handlesPartialUdhaarOverpaymentAndPdfExport() {
        val vm = ScrapViewModel()
        vm.setAdminModeForTest(true)

        val cust = Customer(
            id = "CUST-KHATA",
            name = "Haji Akram",
            phone = "03017776655",
            city = "Arifwala",
            balanceDuePkr = 2000.0
        )
        vm.addOrUpdateCustomer(context, cust)
        vm.selectCustomer(cust)

        // Bill 1: Rs. 10,000 net, Paid Rs. 4,000 -> Bill Udhaar 6,000 + Prev 2,000 = Total Khata 8,000
        vm.addCustomLotItem(name = "5G Flagship Board", unit = "Piece", pricePkr = 5000.0, quantity = 2.0, deduction = 0.0)
        val inv1 = vm.generatePosInvoice(
            context = context,
            customerName = cust.name,
            customerPhone = cust.phone,
            customerCity = cust.city,
            transactionType = "Purchase (خریداری)",
            paymentStatus = "Partial + Udhaar (نقد + ادھار)",
            amountPaid = 4000.0
        )
        assertEquals(2000.0, inv1.previousKhataBalancePkr, 0.01)
        assertEquals(6000.0, inv1.balanceDuePkr, 0.01)
        assertEquals(8000.0, inv1.totalKhataBalancePkr, 0.01)
        assertEquals(8000.0, vm.selectedCustomer.value!!.balanceDuePkr, 0.01)

        // Bill 2: Rs. 3,000 net, Paid Rs. 5,000 -> Overpayment of Rs. 2,000 reduces Khata 8,000 -> 6,000
        vm.clearLot()
        vm.addCustomLotItem(name = "Copper Coil Mix", unit = "KG", pricePkr = 1500.0, quantity = 2.0, deduction = 0.0)
        val inv2 = vm.generatePosInvoice(
            context = context,
            customerName = cust.name,
            customerPhone = cust.phone,
            customerCity = cust.city,
            transactionType = "Purchase (خریداری)",
            paymentStatus = "Cash (نقد)",
            amountPaid = 5000.0
        )
        assertEquals(8000.0, inv2.previousKhataBalancePkr, 0.01)
        assertEquals(0.0, inv2.balanceDuePkr, 0.01)
        assertEquals(6000.0, inv2.totalKhataBalancePkr, 0.01)
        assertEquals(6000.0, vm.selectedCustomer.value!!.balanceDuePkr, 0.01)

        // Reload invoices from PreferencesManager to verify Khata fields persist across restarts
        val persistedInvoices = PreferencesManager.loadInvoices(context)
        assertEquals(2, persistedInvoices.size)
        val reloadedInv1 = persistedInvoices.first { it.invoiceId == inv1.invoiceId }
        assertEquals(2000.0, reloadedInv1.previousKhataBalancePkr, 0.01)
        assertEquals(8000.0, reloadedInv1.totalKhataBalancePkr, 0.01)

        // Verify 58mm ESC/POS Receipt formatting includes Bill Udhaar, Prev Khata & Total Khata Due
        val escPos1 = buildEscPosReceiptText(inv1, "06-12-2026 11:00 AM")
        assertTrue(escPos1.contains("BILL UDHAAR DUE:   Rs. 6000"))
        assertTrue(escPos1.contains("PREV KHATA DUE:    Rs. 2000"))
        assertTrue(escPos1.contains("TOTAL KHATA DUE:   Rs. 8000"))

        val escPos2 = buildEscPosReceiptText(inv2, "06-12-2026 11:15 AM")
        assertTrue(escPos2.contains("PREV KHATA DUE:    Rs. 8000"))
        assertTrue(escPos2.contains("TOTAL KHATA DUE:   Rs. 6000"))
    }

    @Test
    fun editLotItemDialog_updatesRateQtyAndDeductionCleanly() {
        val sample = com.example.data.model.ScrapLotItem(
            id = "lot-1",
            name = "5G Flagship Board",
            unit = "Piece",
            unitPricePkr = 1500.0,
            quantity = 1.0,
            deductionPercent = 0.0
        )
        var savedRate = 0.0
        var savedQty = 0.0
        var savedDed = 0.0

        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.components.EditLotItemDialog(
                    item = sample,
                    customerLastRate = com.example.data.model.CustomerItemRateRecord(
                        customerKey = "id:CUST-1",
                        itemKey = "5g flagship board",
                        itemName = "5G Flagship Board",
                        unit = "Piece",
                        lastRatePkr = 1850.0,
                        lastDeductionPercent = 0.0,
                        lastQuantity = 2.0,
                        updatedAt = 1_760_000_000_000L
                    ),
                    mandiRatePkr = 1500.0,
                    onSave = { r, q, d, _ ->
                        savedRate = r
                        savedQty = q
                        savedDed = d
                    },
                    onDismiss = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("edit_item_rate_input").performTextReplacement("2500")
        composeTestRule.onNodeWithTag("edit_item_qty_input").performTextReplacement("2")
        composeTestRule.onNodeWithTag("edit_item_deduction_input").performTextReplacement("5")
        composeTestRule.onNodeWithTag("save_edited_lot_item_btn").performClick()
        composeTestRule.waitForIdle()

        assertEquals(2500.0, savedRate, 0.01)
        assertEquals(2.0, savedQty, 0.01)
        assertEquals(5.0, savedDed, 0.01)
    }

    @Test
    fun calculatorQuickBillAndKhataFilterUi_workEndToEnd() {
        val vm = ScrapViewModel()
        vm.setAdminModeForTest(true)

        val udhaarCust = Customer(
            id = "CUST-UDH",
            name = "Zafar Scrap",
            phone = "03005551234",
            city = "Pakpattan",
            balanceDuePkr = 3500.0
        )
        val clearCust = Customer(
            id = "CUST-CLR",
            name = "Nadeem Clear",
            phone = "03004441234",
            city = "Okara",
            balanceDuePkr = 0.0
        )
        vm.addOrUpdateCustomer(context, clearCust)
        vm.addOrUpdateCustomer(context, udhaarCust)
        vm.selectCustomer(udhaarCust)

        composeTestRule.setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculatorScreen(
                        viewModel = vm,
                        onNavigateToRates = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        // 1. Verify Quick Bill Search adds a matching Mandi catalog item in 1 tap
        val firstRate: ScrapRateItem = ScrapRepository.getRatesForCity(MandiCity.PAKPATTAN).first()
        composeTestRule.onNodeWithTag("pos_quick_search_input")
            .performTextInput(firstRate.name.take(8))
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("quick_search_add_${firstRate.id}").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, vm.lotItems.value.size)

        val addedLotId = vm.lotItems.value.first().id

        // 2. Edit item rate & quantity via ViewModel + verify inline UI reflects update & partial cash works
        vm.updateLotItem(addedLotId, unitPricePkr = 2500.0, quantity = 2.0, deductionPercent = 0.0)
        composeTestRule.waitForIdle()
        assertEquals(5000.0, vm.totalNetPkr, 0.01)

        // 3. Enter partial payment (Rs. 2000 paid out of Rs. 5000) -> Bill Udhaar 3000 + Prev 3500 = Total Khata 6500
        composeTestRule.onNodeWithTag("pos_main_lazy_column")
            .performScrollToNode(hasTestTag("pos_amount_paid_input"))
        composeTestRule.onNodeWithTag("pos_amount_paid_input").performTextReplacement("2000")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pos_running_khata_banner").assertIsDisplayed()
        composeTestRule.onNodeWithText("6500", substring = true).assertIsDisplayed()

        // 4. Open Customer Khata Manager and verify Bakaya banner + Udhaar filter
        composeTestRule.onNodeWithTag("customer_selector_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("khata_total_bakaya_text").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rs. 3,500 PKR", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Nadeem Clear", substring = true).assertIsDisplayed()

        composeTestRule.onNodeWithTag("khata_filter_udhaar_chip").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("customer_wasooli_btn_CUST-UDH").assertIsDisplayed()
        assertTrue(composeTestRule.onAllNodesWithTag("customer_wasooli_btn_CUST-CLR").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun posQuickToggles_fontScaleUpTo155_focusMode_andFastCustomAddWork() {
        val vm = ScrapViewModel()
        vm.setAdminModeForTest(true)

        composeTestRule.setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculatorScreen(
                        viewModel = vm,
                        onNavigateToRates = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        // 1. Subtabs visible initially; toggling Focus Mode hides subtabs cleanly & restores on second click
        composeTestRule.onNodeWithTag("calc_quotes_subtab").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pos_focus_mode_toggle").performClick()
        composeTestRule.waitForIdle()
        assertTrue(vm.isPosFocusMode.value)
        assertTrue(composeTestRule.onAllNodesWithTag("calc_quotes_subtab").fetchSemanticsNodes().isEmpty())

        composeTestRule.onNodeWithTag("pos_focus_mode_toggle").performClick()
        composeTestRule.waitForIdle()
        assertFalse(vm.isPosFocusMode.value)
        composeTestRule.onNodeWithTag("calc_quotes_subtab").assertIsDisplayed()

        // 2. Inline font scaling buttons A+ / A- step cleanly and allow scaling up to 155%
        composeTestRule.onNodeWithTag("pos_font_increase_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1.10f, vm.textScaleFactor.value, 0.01f)
        composeTestRule.onNodeWithTag("pos_font_decrease_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1.00f, vm.textScaleFactor.value, 0.01f)

        vm.setTextScaleFactor(1.55f, context)
        assertEquals(1.55f, PreferencesManager.getTextScaleFactor(context), 0.01f)
        vm.setTextScaleFactor(1.00f, context)

        // 3. Typing an unlisted item offers 1-tap "+ Custom" creation & fast +5 stepper works
        composeTestRule.onNodeWithTag("pos_quick_search_input")
            .performTextInput("Custom Copper Coil")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_search_add_custom_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("add_item_rate_input").performTextReplacement("1200")
        composeTestRule.onNodeWithTag("confirm_add_item_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(1, vm.lotItems.value.size)
        assertEquals("Custom Copper Coil", vm.lotItems.value.first().name)
        val lotId = vm.lotItems.value.first().id

        composeTestRule.onNodeWithTag("lot_item_plus5_$lotId").performClick()
        composeTestRule.waitForIdle()
        assertEquals(6.0, vm.lotItems.value.first().quantity, 0.01)
    }

    @Test
    fun openInPosByDefault_andQuickBillingToggleSwitchDirectlyToBilling() {
        PreferencesManager.setOpenInPosByDefault(context, true)
        val vm = ScrapViewModel()
        vm.loadLocalPreferences(context)
        assertEquals(AppTab.CALCULATOR, vm.currentTab.value)

        // Toggling from CALCULATOR returns to RATES, and toggling again jumps right back to CALCULATOR
        vm.toggleQuickBillingScreen()
        assertEquals(AppTab.RATES, vm.currentTab.value)
        vm.toggleQuickBillingScreen()
        assertEquals(AppTab.CALCULATOR, vm.currentTab.value)

        // Switching from IC_CHECKER remembers IC_CHECKER as return target
        vm.setTab(AppTab.IC_CHECKER)
        vm.toggleQuickBillingScreen()
        assertEquals(AppTab.CALCULATOR, vm.currentTab.value)
        vm.toggleQuickBillingScreen()
        assertEquals(AppTab.IC_CHECKER, vm.currentTab.value)
    }

    @Test
    fun displaySizeAndFontSize_scaleIndependentlyClampAndPersistInPosAndPreferences() {
        val vm = ScrapViewModel()
        vm.setAdminModeForTest(true)

        composeTestRule.setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculatorScreen(
                        viewModel = vm,
                        onNavigateToRates = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        // Strip is collapsed by default; tapping the % pill opens Display & Font controls
        assertTrue(composeTestRule.onAllNodesWithTag("pos_display_font_strip").fetchSemanticsNodes().isEmpty())
        composeTestRule.onNodeWithTag("pos_display_size_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pos_display_font_strip").assertIsDisplayed()

        // Display Size steps cleanly by 5% and clamps between 0.80f and 1.30f independently from textScaleFactor
        composeTestRule.onNodeWithTag("pos_display_decrease_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals(0.95f, vm.displayScaleFactor.value, 0.01f)
        assertEquals(1.00f, vm.textScaleFactor.value, 0.01f)

        composeTestRule.onNodeWithTag("pos_display_preset_85").performClick()
        composeTestRule.waitForIdle()
        assertEquals(0.85f, vm.displayScaleFactor.value, 0.01f)
        assertEquals(0.85f, PreferencesManager.getDisplayScaleFactor(context), 0.01f)

        vm.setDisplayScaleFactor(0.50f, context)
        assertEquals(0.80f, vm.displayScaleFactor.value, 0.01f)
        vm.setDisplayScaleFactor(1.80f, context)
        assertEquals(1.30f, vm.displayScaleFactor.value, 0.01f)

        // Increase Font Size separately, then verify Reset restores both Display (100%) and Font (100%)
        composeTestRule.onNodeWithTag("pos_font_increase_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1.10f, vm.textScaleFactor.value, 0.01f)

        composeTestRule.onNodeWithTag("pos_display_font_reset_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1.00f, vm.displayScaleFactor.value, 0.01f)
        assertEquals(1.00f, vm.textScaleFactor.value, 0.01f)

        // Fresh ViewModel reload restores persisted Display Scale Factor
        vm.setDisplayScaleFactor(1.15f, context)
        val reloadedVm = ScrapViewModel()
        reloadedVm.loadLocalPreferences(context)
        assertEquals(1.15f, reloadedVm.displayScaleFactor.value, 0.01f)
    }

    @Test
    fun posQuickSearch_decodesIcInlineAddsToBillAndShowsCameraButton() {
        val vm = ScrapViewModel()
        vm.setAdminModeForTest(true)

        composeTestRule.setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculatorScreen(
                        viewModel = vm,
                        onNavigateToRates = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        // Direct camera scan button is visible right inside the billing search box
        composeTestRule.onNodeWithTag("pos_quick_scan_ic_btn").assertIsDisplayed()

        // Typing an IC part number decodes it inline inside the billing search dropdown
        composeTestRule.onNodeWithTag("pos_quick_search_input").performTextInput("KMQE60013M")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pos_quick_ic_exact_match").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        assertEquals(1, vm.lotItems.value.size)
        val added = vm.lotItems.value.first()
        assertTrue(added.name.contains("KMQE60013M", ignoreCase = true))
        assertTrue(added.unitPricePkr > 0.0)
    }
}
