package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.IcDecoderEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Malik Mobile IC", appName)
  }

  @Test
  fun `asset json database loads cleanly and preserves fixed gb capacities`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    IcDecoderEngine.initFromAssets(context)
    assertTrue(IcDecoderEngine.getAllSampleCodes().size >= 1400)

    assertEquals("4GB", IcDecoderEngine.decode("KMKJS000VM-B309").romCapacity)
    assertEquals("16GB", IcDecoderEngine.decode("KMQE10013M-B318").romCapacity)
    assertEquals("16GB", IcDecoderEngine.decode("KMQB20013M-B419").romCapacity)
    assertEquals("32GB", IcDecoderEngine.decode("KMKLL000UM-B406").romCapacity)
    assertEquals("4GB", IcDecoderEngine.decode("KE4CN2L2HA5A2A").romCapacity)
    assertEquals("4GB", IcDecoderEngine.decode("JW713").romCapacity)
    assertEquals("16GB", IcDecoderEngine.decode("RS70BT7G4-S16G").romCapacity)
    assertEquals("512GB", IcDecoderEngine.decode("KM81A001MM-BC11").romCapacity)
  }

  @Test
  fun `non-admin ViewModel blocks privileged mutations and clears sensitive ledger cache`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = com.example.ui.viewmodel.ScrapViewModel()

    // Non-admin by default
    assertEquals(false, vm.isAdminMode.value)

    // Attempt unauthorized customer creation & deletion
    val injectedCustomer = com.example.data.model.Customer(
      id = "CUST-EVIL",
      name = "Unauthorized Inject",
      phone = "03001112233",
      city = "Lahore",
      balanceDuePkr = 99999.0
    )
    val initialCustomersCount = vm.customers.value.size
    vm.addOrUpdateCustomer(context, injectedCustomer)
    assertEquals(initialCustomersCount, vm.customers.value.size)

    // Attempt unauthorized city multiplier & batch rate alteration
    val beforeMultiplier = com.example.data.repository.ScrapRepository.cityMultipliers.value[
      com.example.data.model.MandiCity.LAHORE
    ] ?: 1.0
    vm.updateCityMultiplier(context, com.example.data.model.MandiCity.LAHORE, 1.99)
    val afterMultiplier = com.example.data.repository.ScrapRepository.cityMultipliers.value[
      com.example.data.model.MandiCity.LAHORE
    ] ?: 1.0
    assertEquals(beforeMultiplier, afterMultiplier, 0.001)

    // Offline walk-in POS invoice returns slip locally without persisting into admin ledger
    vm.addRateToLot(
      com.example.data.repository.MandiRateCatalog.officialRates.first(),
      quantity = 1.0
    )
    val invoicesBefore = vm.posInvoices.value.size
    val slip = vm.generatePosInvoice(
      context = context,
      customerName = "Walk-in Tester",
      customerPhone = "03001234567",
      customerCity = "Pakpattan",
      transactionType = "Purchase",
      paymentStatus = "Paid",
      amountPaid = Double.NaN
    )
    assertEquals("Walk-in Tester", slip.customerName)
    assertEquals(0.0, slip.amountPaidPkr, 0.001)
    assertEquals(invoicesBefore, vm.posInvoices.value.size)

    // Verify clearSensitiveLedgerCache wipes cached customer & invoice JSON payloads
    com.example.data.repository.PreferencesManager.saveCustomers(context, listOf(injectedCustomer))
    assertTrue(com.example.data.repository.PreferencesManager.loadCustomers(context).isNotEmpty())
    com.example.data.repository.PreferencesManager.clearSensitiveLedgerCache(context)
    assertTrue(com.example.data.repository.PreferencesManager.loadCustomers(context).isEmpty())
    assertTrue(com.example.data.repository.PreferencesManager.loadInvoices(context).isEmpty())
  }

  @Test
  fun `rate card bitmap generator, alert evaluation, and admin dispatch-profit guards work cleanly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = com.example.ui.viewmodel.ScrapViewModel()
    vm.loadLocalPreferences(context)

    // Feature 1: RateCardImageGenerator creates 1080px crisp PNG bitmap offline
    val rates = com.example.data.repository.MandiRateCatalog.officialRates
    val bmp = com.example.util.RateCardImageGenerator.generatePosterBitmap(
      rates = rates,
      city = com.example.data.model.MandiCity.PAKPATTAN,
      shopName = "Malik Mobile IC",
      location = "Pakpattan Mandi",
      announcement = "Top rates paid cash!",
      owner1Name = "Ali Malik",
      owner1Phone = "03014243420",
      owner2Name = "Ali Shan",
      owner2Phone = "03057377774",
      owner3Name = "Malik Rizwan",
      owner3Phone = "03096990628"
    )
    assertEquals(1080, bmp.width)
    assertTrue(bmp.height > 800)

    // Feature 5: Customer can add a Rate Alert Rule and it evaluates immediately when target is met
    val emcp128 = rates.first { it.id == "rate_emcp_128g" }
    vm.addRateAlertRule(context, emcp128, targetPricePkr = emcp128.pricePkr - 100.0, triggerWhenAbove = true)
    assertEquals(1, vm.rateAlerts.value.size)
    assertEquals(1, vm.triggeredAlerts.value.size)

    // Feature 4 & 6: Non-admin is strictly blocked from mutating Dispatches or Profit Ledger
    vm.addOrUpdateDispatch(
      context,
      com.example.data.model.DispatchBiltyRecord(
        id = "DSP-EVIL",
        lotCode = "LOT-99",
        biltyNumber = "BL-1",
        transportAdda = "Adda",
        destinationCity = "Lahore",
        recipientName = "X",
        recipientPhone = "0300"
      )
    )
    assertEquals(0, vm.dispatches.value.size)

    vm.addProfitEntry(
      context,
      com.example.data.model.ProfitLedgerEntry(
        id = "PRF-EVIL",
        title = "Unauthorized",
        category = "Sales",
        entryType = com.example.data.model.ProfitEntryType.RESALE,
        amountPkr = 50000.0
      )
    )
    assertEquals(0, vm.profitEntries.value.size)

    // Feature 7: VIP Bonus calculation removes deduction % and appends Gold +3% line item
    vm.addCustomLotItem("128GB eMCP", "Piece", pricePkr = 5000.0, quantity = 2.0, deduction = 10.0)
    val goldCustomer = com.example.data.model.Customer(
      id = "VIP-1",
      name = "Gold Shop",
      phone = "03001234567",
      city = "Pakpattan",
      totalPurchasedPkr = 250000.0
    )
    assertTrue(vm.applyVipBonusToCurrentLot(goldCustomer))
    // 2 * 5000 = 10000 base (0% cut) + 3% bonus (300) = 10300 PKR
    assertEquals(10300.0, vm.totalNetPkr, 0.01)
  }

  @Test
  fun `audit poc checks non-finite guards, poster file safety, and malformed cache resilience`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = com.example.ui.viewmodel.ScrapViewModel()

    // 1. PoC: RateCardImageGenerator handles NaN/Infinity rates safely & writes PNG cleanly into app cacheDir/rate_cards
    val nanRate = com.example.data.repository.MandiRateCatalog.officialRates.first().copy(
      pricePkr = Double.NaN,
      changePkr = Double.POSITIVE_INFINITY
    )
    val safeBmp = com.example.util.RateCardImageGenerator.generatePosterBitmap(
      rates = listOf(nanRate),
      city = com.example.data.model.MandiCity.PAKPATTAN,
      shopName = "Malik Mobile IC",
      location = "Pakpattan",
      announcement = "",
      owner1Name = "Ali Malik",
      owner1Phone = "03014243420",
      owner2Name = "Ali Shan",
      owner2Phone = "03057377774",
      owner3Name = "Malik Rizwan",
      owner3Phone = "03096990628"
    )
    val cachedPoster = com.example.util.RateCardImageGenerator.writePosterCacheFile(
      context,
      safeBmp,
      com.example.data.model.MandiCity.PAKPATTAN
    )
    assertTrue(cachedPoster.exists())
    assertTrue(cachedPoster.length() > 0L)
    assertTrue(cachedPoster.parentFile?.name == "rate_cards")

    // 2. PoC: VIP bonus on a cart containing NaN unit price does not throw IllegalArgumentException on roundToInt()
    vm.addCustomLotItem("Corrupt Item", "Piece", pricePkr = Double.NaN, quantity = 1.0, deduction = 10.0)
    val goldCustomer = com.example.data.model.Customer(
      id = "VIP-NAN",
      name = "Gold Tester",
      phone = "03001234567",
      city = "Pakpattan",
      totalPurchasedPkr = 250000.0
    )
    assertTrue(vm.applyVipBonusToCurrentLot(goldCustomer))
    assertEquals(0.0, vm.totalNetPkr, 0.01)

    // 3. PoC: Malformed entry in dispatches JSON does not wipe valid sibling records
    val prefs = context.getSharedPreferences("malik_mobile_ic_prefs", Context.MODE_PRIVATE)
    prefs.edit().putString(
      "admin_dispatches_bilty_json_v1",
      """[{"id":"","lotCode":""},{"notAnObject":123},{"id":"DSP-OK","lotCode":"LOT-5","destinationCity":"Lahore","bagCount":2,"weightKg":1.5,"declaredValuePkr":5000.0,"status":"PACKED"}]"""
    ).commit()
    val loadedDispatches = com.example.data.repository.PreferencesManager.loadDispatches(context)
    assertEquals(1, loadedDispatches.size)
    assertEquals("DSP-OK", loadedDispatches.first().id)

    // 4. PoC: Non-admin and invalid non-positive/NaN profit entries are rejected
    vm.addProfitEntry(
      context,
      com.example.data.model.ProfitLedgerEntry(
        id = "PRF-NAN",
        title = "Invalid",
        category = "Sales",
        entryType = com.example.data.model.ProfitEntryType.RESALE,
        amountPkr = Double.NaN
      )
    )
    assertEquals(0, vm.profitEntries.value.size)
  }

  @Test
  fun `whats new update banner shows once per versionCode and changelog dialog toggles cleanly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = context.getSharedPreferences("malik_mobile_ic_prefs", Context.MODE_PRIVATE)
    prefs.edit().remove("last_seen_changelog_version_code").commit()

    val vm = com.example.ui.viewmodel.ScrapViewModel()
    vm.loadLocalPreferences(context)
    assertEquals(true, vm.showWhatsNewBanner.value)
    assertEquals(false, vm.showChangelogDialog.value)

    // Opening and dismissing Changelog dialog persists BuildConfig.VERSION_CODE and hides banner
    vm.openChangelogDialog()
    assertEquals(true, vm.showChangelogDialog.value)

    vm.dismissChangelogDialog(context)
    assertEquals(false, vm.showChangelogDialog.value)
    assertEquals(false, vm.showWhatsNewBanner.value)
    assertEquals(
      BuildConfig.VERSION_CODE,
      com.example.data.repository.PreferencesManager.getLastSeenChangelogVersionCode(context)
    )

    // Subsequent launch on same versionCode stays dismissed
    val secondVm = com.example.ui.viewmodel.ScrapViewModel()
    secondVm.loadLocalPreferences(context)
    assertEquals(false, secondVm.showWhatsNewBanner.value)
  }

  @Test
  fun `remote app update detection shows banner, handles force-update, and blocks non-admin publisher`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.data.repository.PreferencesManager.clearRemoteReleaseConfig(context)
    com.example.data.repository.PreferencesManager.setDismissedRemoteVersionCode(context, -1)
    com.example.data.repository.ScrapRepository.mergeRemoteReleaseConfig(context, null)

    val vm = com.example.ui.viewmodel.ScrapViewModel()
    vm.loadLocalPreferences(context)
    assertEquals(false, vm.showRemoteUpdateBanner.value)
    assertEquals(false, vm.showRemoteUpdateDialog.value)

    // 1. Optional remote update published (versionCode = BuildConfig.VERSION_CODE + 1)
    val optionalRelease = com.example.data.model.RemoteAppReleaseConfig(
      latestVersionCode = BuildConfig.VERSION_CODE + 1,
      latestVersionName = "2.6",
      updateMessage = "New Mandi Rates + Faster Scanner",
      updateDownloadUrl = "https://play.google.com/store/apps/details?id=com.aistudio.apscraprates.oappee",
      isForceUpdate = false
    )
    com.example.data.repository.ScrapRepository.mergeRemoteReleaseConfig(context, optionalRelease)
    vm.evaluateRemoteReleaseUi(context, optionalRelease)
    assertEquals(true, vm.showRemoteUpdateBanner.value)
    assertEquals(false, vm.showRemoteUpdateDialog.value)

    // Dismissing optional banner persists versionCode and hides banner
    vm.dismissRemoteUpdateBanner(context)
    assertEquals(false, vm.showRemoteUpdateBanner.value)
    assertEquals(
      BuildConfig.VERSION_CODE + 1,
      com.example.data.repository.PreferencesManager.getDismissedRemoteVersionCode(context)
    )

    // 2. When a STILL NEWER version is published later (VERSION_CODE + 2), banner appears again
    val nextRelease = optionalRelease.copy(
      latestVersionCode = BuildConfig.VERSION_CODE + 2,
      latestVersionName = "2.7"
    )
    com.example.data.repository.ScrapRepository.mergeRemoteReleaseConfig(context, nextRelease)
    vm.evaluateRemoteReleaseUi(context, nextRelease)
    assertEquals(true, vm.showRemoteUpdateBanner.value)

    // 3. Mandatory (force) update shows both banner & dialog and refuses non-admin dismissal
    val forceRelease = nextRelease.copy(isForceUpdate = true)
    com.example.data.repository.ScrapRepository.mergeRemoteReleaseConfig(context, forceRelease)
    vm.evaluateRemoteReleaseUi(context, forceRelease)
    assertEquals(true, vm.showRemoteUpdateBanner.value)
    assertEquals(true, vm.showRemoteUpdateDialog.value)
    vm.dismissRemoteUpdateBanner(context)
    vm.dismissRemoteUpdateDialog()
    assertEquals(true, vm.showRemoteUpdateBanner.value)
    assertEquals(true, vm.showRemoteUpdateDialog.value)

    // 4. Non-admin is strictly blocked from publishing or clearing remote update config
    var publishAllowed = true
    var publishMsg = ""
    vm.publishRemoteAppUpdate(
      context = context,
      versionCode = BuildConfig.VERSION_CODE + 3,
      versionName = "2.8",
      message = "Hack",
      downloadUrl = "https://evil.example.com",
      isForceUpdate = true
    ) { ok, msg ->
      publishAllowed = ok
      publishMsg = msg
    }
    assertEquals(false, publishAllowed)
    assertTrue(publishMsg.contains("Admin", ignoreCase = true))

    var clearAllowed = true
    vm.clearRemoteAppUpdate(context) { ok, _ -> clearAllowed = ok }
    assertEquals(false, clearAllowed)

    // 5. Same-build remote config (matching installed VERSION_CODE) immediately unlocks force-update dialog
    val matchedRelease = forceRelease.copy(latestVersionCode = BuildConfig.VERSION_CODE)
    com.example.data.repository.ScrapRepository.mergeRemoteReleaseConfig(context, matchedRelease)
    vm.evaluateRemoteReleaseUi(context, matchedRelease)
    assertEquals(false, vm.showRemoteUpdateBanner.value)
    assertEquals(false, vm.showRemoteUpdateDialog.value)

    // 6. Stale cached config at or below BuildConfig.VERSION_CODE clears force flag on reload
    val loadedAfterMatch = com.example.data.repository.PreferencesManager.loadRemoteReleaseConfig(context)
    assertEquals(false, loadedAfterMatch.isForceUpdate)
    assertEquals(false, loadedAfterMatch.isUpdateAvailable(BuildConfig.VERSION_CODE))

    // 7. Turning isForceUpdate to false allows user to dismiss dialog cleanly
    val reopenedForce = forceRelease.copy()
    vm.evaluateRemoteReleaseUi(context, reopenedForce)
    assertEquals(true, vm.showRemoteUpdateDialog.value)
    val downgradedOptional = reopenedForce.copy(isForceUpdate = false)
    com.example.data.repository.ScrapRepository.mergeRemoteReleaseConfig(context, downgradedOptional)
    vm.evaluateRemoteReleaseUi(context, downgradedOptional)
    vm.dismissRemoteUpdateDialog()
    assertEquals(false, vm.showRemoteUpdateDialog.value)

    // 8. Clearing remote release resets state cleanly
    com.example.data.repository.ScrapRepository.mergeRemoteReleaseConfig(context, null)
    vm.evaluateRemoteReleaseUi(context, com.example.data.repository.ScrapRepository.remoteReleaseConfig.value)
    assertEquals(false, vm.showRemoteUpdateBanner.value)
    assertEquals(false, vm.showRemoteUpdateDialog.value)
  }

  @Test
  fun `non-admin ViewModel blocks single-page bulkUpdateAllRates`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.data.repository.ScrapRepository.resetToDefaultRates(null)
    val vm = com.example.ui.viewmodel.ScrapViewModel()
    vm.loadLocalPreferences(context)
    assertEquals(false, vm.isAdminMode.value)

    val first = vm.allRates.value.first()
    val updated = vm.bulkUpdateAllRates(context, mapOf(first.id to first.pricePkr + 999.0))
    assertEquals(0, updated)
    assertEquals(first.pricePkr, vm.allRates.value.first().pricePkr, 0.01)
  }

  @Test
  fun `non-admin ViewModel blocks resetRatesToDefault`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.data.repository.ScrapRepository.resetToDefaultRates(context)
    val vm = com.example.ui.viewmodel.ScrapViewModel()
    vm.loadLocalPreferences(context)
    assertEquals(false, vm.isAdminMode.value)

    val baseFirst = com.example.data.repository.ScrapRepository.rates.value.first()
    val customPrice = baseFirst.pricePkr + 450.0
    com.example.data.repository.ScrapRepository.updateItemRate(
      context = null,
      id = baseFirst.id,
      newPrice = customPrice,
      newChange = 450.0,
      newLow = customPrice * 0.9,
      newHigh = customPrice * 1.1
    )

    // Attempt unauthorized factory reset as a regular customer
    vm.resetRatesToDefault(context)
    assertEquals(customPrice, vm.allRates.value.first { it.id == baseFirst.id }.pricePkr, 0.01)

    // Restore clean repository baseline
    com.example.data.repository.ScrapRepository.resetToDefaultRates(context)
  }
}



