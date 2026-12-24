package com.example

import com.example.data.model.AppLanguage
import com.example.data.model.MandiCity
import com.example.data.model.PreferredDealer
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapLotItem
import com.example.data.model.ScrapRateItem
import com.example.data.repository.FirestoreDailyRatesRepository
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.IcScannerEngine
import com.example.data.repository.MobileComponentFilter
import com.example.data.repository.ScrapRepository
import com.example.ui.i18n.AppStrings
import com.example.ui.viewmodel.AppTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testIcDecoder_samsungExactMatch() {
        val chip = IcDecoderEngine.decode("KMQE10013M-B318")
        assertEquals("Samsung Electronics", chip.manufacturer)
        assertEquals("16 GB", chip.romCapacity)
        assertEquals("2 GB LPDDR3", chip.ramCapacity)
        assertEquals("BGA-221", chip.bgaPackage)
        assertEquals(500.0, chip.scrapValuePkr, 0.01)
    }

    @Test
    fun testIcDecoder_heuristicParser() {
        val parsed = IcDecoderEngine.decode("KMDP6001AM-B425")
        assertNotNull(parsed)
        assertEquals("64 GB", parsed.romCapacity)
        assertEquals("4 GB LPDDR4X", parsed.ramCapacity)
        assertEquals("BGA-254", parsed.bgaPackage)
    }

    @Test
    fun testScrapLotCalculations() {
        val item = ScrapLotItem(
            id = "test_1",
            name = "5G Motherboards",
            unit = "Piece",
            unitPricePkr = 1000.0,
            quantity = 10.0,
            deductionPercent = 5.0
        )
        assertEquals(10000.0, item.grossTotal, 0.01)
        assertEquals(500.0, item.deductionAmount, 0.01)
        assertEquals(9500.0, item.netTotal, 0.01)
    }

    @Test
    fun testScrapRepository_dealerDetails() {
        assertEquals("Ali Malik", ScrapRepository.DEALER_OWNER_1)
        assertEquals("03014243420", ScrapRepository.DEALER_PHONE_1)
        assertEquals("Ali Shan", ScrapRepository.DEALER_OWNER_2)
        assertEquals("03057377774", ScrapRepository.DEALER_PHONE_2)
        assertEquals("Malik Rizwan", ScrapRepository.DEALER_OWNER_3)
        assertEquals("03096990628", ScrapRepository.DEALER_PHONE_3)
        val pakpattanRates = ScrapRepository.getRatesForCity(MandiCity.PAKPATTAN)
        assertTrue(pakpattanRates.isNotEmpty())
    }

    @Test
    fun testIcDecoder_laptopBgaSsd() {
        val ssd = IcDecoderEngine.decode("KUS040202M-B000")
        assertEquals("Samsung Electronics", ssd.manufacturer)
        assertEquals("Laptop & Ultrabook", ssd.deviceCategory)
        assertEquals("512 GB", ssd.romCapacity)
        assertEquals("BGA SSD (16x20mm)", ssd.bgaPackage)
        assertTrue(ssd.scrapValuePkr >= 1000.0)
    }

    @Test
    fun testIcDecoder_ultraCapacityUfs() {
        val chip = IcDecoderEngine.decode("KLUGN1K2YA-B0C1")
        assertEquals("Samsung Electronics", chip.manufacturer)
        assertEquals("1 TB", chip.romCapacity)
        assertEquals("BGA-153", chip.bgaPackage)
        assertEquals("Ultra Flagship (512GB-2TB)", chip.generationEra)
        assertTrue(chip.scrapValuePkr >= 1100.0)
    }

    @Test
    fun testIcDecoder_macBookNand() {
        val appleChip = IcDecoderEngine.decode("AP-MAC-NAND-512G")
        assertEquals("Apple Custom Silicon", appleChip.manufacturer)
        assertEquals("MacBook / Apple", appleChip.deviceCategory)
        assertEquals("512 GB", appleChip.romCapacity)
        assertTrue(appleChip.bgaPackage.contains("BGA-110"))
    }

    @Test
    fun testIcDecoder_laptopBiosFlash() {
        val bios = IcDecoderEngine.decode("W25Q128JVPIM")
        assertEquals("Winbond Electronics", bios.manufacturer)
        assertEquals("BIOS / SPI", bios.deviceCategory)
        assertTrue(bios.romCapacity.contains("16 MB"))
        assertTrue(bios.bgaPackage.contains("WSON-8"))
    }

    @Test
    fun testIcDecoder_databaseFiltering() {
        val laptopChips = IcDecoderEngine.getFilteredChips(category = "Laptop & Ultrabook")
        assertTrue(laptopChips.isNotEmpty())
        laptopChips.forEach {
            assertEquals("Laptop & Ultrabook", it.deviceCategory)
        }

        val samsungMobile = IcDecoderEngine.getFilteredChips(company = "Samsung", category = "Mobile Phone")
        assertTrue(samsungMobile.isNotEmpty())
    }

    @Test
    fun testIcDecoder_upgraded2026Chips() {
        // Test verified SK Hynix 1TB UFS 4.0 flagship chip
        val chip1tb = IcDecoderEngine.decode("HN8T35DZHK")
        assertEquals("SK Hynix", chip1tb.manufacturer)
        assertEquals("1 TB", chip1tb.romCapacity)
        assertEquals("Ultra Flagship (512GB-2TB)", chip1tb.generationEra)
        assertTrue(chip1tb.scrapValuePkr >= 5000.0)

        // Test Samsung 512GB + 12GB uMCP verified chip
        val umcp512 = IcDecoderEngine.decode("KM81A001MM-BC11")
        assertEquals("Samsung Electronics", umcp512.manufacturer)
        assertEquals("512 GB", umcp512.romCapacity)
        assertTrue(umcp512.ramCapacity.contains("12 GB"))

        // Test Apple iPhone 16 Pro Max 1TB NVMe
        val apple16 = IcDecoderEngine.decode("AP-IP16-1TB-NVME")
        assertEquals("Apple Custom Silicon", apple16.manufacturer)
        assertEquals("1 TB", apple16.romCapacity)
        assertTrue(apple16.scrapValuePkr >= 3000.0)

        // Test Snapdragon 8 Elite SoC
        val soc = IcDecoderEngine.decode("SM8750-AB")
        assertEquals("Qualcomm Snapdragon", soc.manufacturer)
        assertTrue(soc.chipType.contains("Snapdragon 8 Elite"))
    }

    @Test
    fun testIcDecoder_sortOrderOldToNewAndNewToOld() {
        val newestFirst = IcDecoderEngine.getFilteredChips(sortOrder = IcDecoderEngine.IcSortOrder.NEWEST_FIRST)
        val oldestFirst = IcDecoderEngine.getFilteredChips(sortOrder = IcDecoderEngine.IcSortOrder.OLDEST_FIRST)

        assertTrue(newestFirst.isNotEmpty())
        assertTrue(oldestFirst.isNotEmpty())

        // In newestFirst, the first element should be Ultra Flagship
        assertEquals("Ultra Flagship (512GB-2TB)", newestFirst.first().generationEra)

        // In oldestFirst, the first element should be Legacy
        assertEquals("Legacy (4GB-16GB)", oldestFirst.first().generationEra)
    }

    @Test
    fun testHardwareScrapCategories() {
        val allRates = ScrapRepository.rates.value
        assertTrue(allRates.isNotEmpty())

        val mobileItems = allRates.filter { it.category == com.example.data.model.ScrapCategory.MOBILES }
        assertTrue(mobileItems.isNotEmpty())

        val laptopItems = allRates.filter { it.category == com.example.data.model.ScrapCategory.LAPTOPS }
        assertTrue(laptopItems.isNotEmpty())

        val cpuItems = allRates.filter { it.category == com.example.data.model.ScrapCategory.CPU }
        assertTrue(cpuItems.isNotEmpty())

        val ramItems = allRates.filter { it.category == com.example.data.model.ScrapCategory.RAM }
        assertTrue(ramItems.isNotEmpty())

        val lcdItems = allRates.filter { it.category == com.example.data.model.ScrapCategory.LCD_PANELS }
        assertTrue(lcdItems.isNotEmpty())

        val metalItems = allRates.filter { it.category == com.example.data.model.ScrapCategory.POWER_METALS }
        assertTrue(metalItems.isNotEmpty())
    }

    @Test
    fun testPriceTrendRepository_30DayPointsGenerated() {
        val series = com.example.data.repository.PriceTrendRepository.getTrendSeriesForCategory(com.example.data.model.ScrapCategory.MOBILES)
        assertEquals(30, series.points.size)
        assertTrue(series.currentPricePkr > 0.0)
        assertTrue(series.high30d >= series.low30d)
        assertTrue(series.points.first().day == 1)
        assertTrue(series.points.last().day == 30)
    }

    @Test
    fun testPriceTrendRepository_allHardwareCategoriesHaveTrends() {
        val categories = listOf(
            com.example.data.model.ScrapCategory.MOBILES,
            com.example.data.model.ScrapCategory.LAPTOPS,
            com.example.data.model.ScrapCategory.CPU,
            com.example.data.model.ScrapCategory.RAM,
            com.example.data.model.ScrapCategory.LCD_PANELS,
            com.example.data.model.ScrapCategory.POWER_METALS
        )

        categories.forEach { cat ->
            val series = com.example.data.repository.PriceTrendRepository.getTrendSeriesForCategory(cat)
            assertEquals(30, series.points.size)
            assertTrue(series.itemName.isNotEmpty())
            assertTrue(series.unit.isNotEmpty())
        }
    }

    @Test
    fun testPriceTrendRepository_compositeMarketIndex() {
        val indexSeries = com.example.data.repository.PriceTrendRepository.getCompositeMarketIndex()
        assertEquals(30, indexSeries.points.size)
        assertEquals(com.example.data.model.ScrapCategory.ALL, indexSeries.category)
        assertTrue(indexSeries.currentPricePkr > 800.0)
    }

    @Test
    fun testPriceTrendRepository_timeframeFiltering() {
        val fullSeries = com.example.data.repository.PriceTrendRepository.getTrendSeriesForCategory(com.example.data.model.ScrapCategory.LAPTOPS)
        assertEquals(30, fullSeries.points.size)

        val sevenDaySeries = com.example.data.repository.PriceTrendRepository.filterSeriesByTimeframe(
            fullSeries,
            com.example.data.model.ChartTimeframe.SEVEN_DAYS
        )
        assertEquals(7, sevenDaySeries.points.size)

        val fifteenDaySeries = com.example.data.repository.PriceTrendRepository.filterSeriesByTimeframe(
            fullSeries,
            com.example.data.model.ChartTimeframe.FIFTEEN_DAYS
        )
        assertEquals(15, fifteenDaySeries.points.size)
    }

    @Test
    fun testPriceTrendRepository_whatsAppReportFormatting() {
        val series = com.example.data.repository.PriceTrendRepository.getTrendSeriesForCategory(com.example.data.model.ScrapCategory.CPU)
        val report = com.example.data.repository.PriceTrendRepository.formatWhatsAppReport(series)
        assertTrue(report.contains("MALIK MOBILE IC SCRAP DEALERS"))
        assertTrue(report.contains("03014243420"))
        assertTrue(report.contains("03057377774"))
        assertTrue(report.contains("Pakpattan"))
        assertTrue(report.contains("30-DAY PRICE TREND REPORT"))
    }

    @Test
    fun testIcDecoder_emmcModelSpecs() {
        val chip = IcDecoderEngine.decode("KLMAG2WE4A-A001")
        assertEquals("Samsung Electronics", chip.manufacturer)
        assertTrue(chip.chipType.contains("eMMC", ignoreCase = true))
        assertEquals("16 GB", chip.romCapacity)
        assertEquals("BGA-153", chip.bgaPackage)
        assertTrue(chip.busSpeed.contains("eMMC", ignoreCase = true))
        assertTrue(chip.operatingVoltage.isNotEmpty())
    }

    @Test
    fun testIcDecoder_emcpModelSpecs() {
        val chip = IcDecoderEngine.decode("KM3H6001CA-B515")
        assertEquals("Samsung Electronics", chip.manufacturer)
        assertTrue(chip.chipType.contains("eMCP") || chip.chipType.contains("MCP"))
        assertEquals("64 GB", chip.romCapacity)
        assertEquals("6 GB LPDDR4X", chip.ramCapacity)
        assertEquals("BGA-254", chip.bgaPackage)
        assertTrue(chip.busSpeed.contains("eMMC") || chip.busSpeed.contains("LPDDR"))
        assertTrue(chip.operatingVoltage.contains("VCC") || chip.operatingVoltage.contains("VDD"))
    }

    @Test
    fun testIcDecoder_ufsModelSpecs() {
        val chip = IcDecoderEngine.decode("KM8F9001JM-B813")
        assertEquals("Samsung Electronics", chip.manufacturer)
        assertTrue(chip.chipType.contains("uMCP"))
        assertEquals("256 GB", chip.romCapacity)
        assertEquals("8 GB LPDDR4X", chip.ramCapacity)
        assertTrue(chip.bgaPackage.contains("BGA-254"))
        assertTrue(chip.scrapValuePkr >= 4000.0)

        // Standalone UFS
        val ufsStandalone = IcDecoderEngine.decode("KLUDG4U1EA-B0C1")
        assertEquals("Samsung Electronics", ufsStandalone.manufacturer)
        assertTrue(ufsStandalone.chipType.contains("UFS"))
        assertEquals("128 GB", ufsStandalone.romCapacity)
        assertEquals("BGA-153", ufsStandalone.bgaPackage)
    }

    @Test
    fun testFirestoreDailyRates_filterMobileComponents() {
        val sampleItems = listOf(
            ScrapRateItem(
                id = "board_5g_ufs",
                name = "5G Flagship Motherboards (UFS 3.1/4.0)",
                urduName = "فائیو جی اسمارٹ بورڈ",
                category = ScrapCategory.MOBILES,
                pricePkr = 1450.0,
                unit = "Piece",
                changePkr = 50.0,
                lowRangePkr = 1350.0,
                highRangePkr = 1600.0,
                purityOrGrade = "Grade A+",
                description = "Dead 5G Android motherboards"
            ),
            ScrapRateItem(
                id = "ic_ufs_4",
                name = "UFS 4.0 Clean Memory IC (BGA-153)",
                urduName = "یو ایف ایس 4.0 آئی سی",
                category = ScrapCategory.RAM,
                pricePkr = 450.0,
                unit = "Piece",
                changePkr = 20.0,
                lowRangePkr = 400.0,
                highRangePkr = 500.0,
                purityOrGrade = "Grade A",
                description = "Tested harvested chips"
            ),
            ScrapRateItem(
                id = "battery_phone_kg",
                name = "Dead Mobile Lithium Batteries (Per KG)",
                urduName = "موبائل بیٹریاں",
                category = ScrapCategory.POWER_METALS,
                pricePkr = 850.0,
                unit = "KG",
                changePkr = 10.0,
                lowRangePkr = 800.0,
                highRangePkr = 900.0,
                purityOrGrade = "Lithium Cobalt",
                description = "Dry sorted batteries"
            )
        )

        // Filter: Motherboards
        val boards = FirestoreDailyRatesRepository.filterMobileRates(sampleItems, MobileComponentFilter.MOTHERBOARDS, "")
        assertEquals(1, boards.size)
        assertEquals("board_5g_ufs", boards[0].id)

        // Filter: Memory ICs
        val ics = FirestoreDailyRatesRepository.filterMobileRates(sampleItems, MobileComponentFilter.MEMORY_ICS, "")
        assertEquals(1, ics.size)
        assertEquals("ic_ufs_4", ics[0].id)

        // Filter: Batteries
        val batteries = FirestoreDailyRatesRepository.filterMobileRates(sampleItems, MobileComponentFilter.BATTERIES, "")
        assertEquals(1, batteries.size)
        assertEquals("battery_phone_kg", batteries[0].id)

        // Search Query
        val searchResult = FirestoreDailyRatesRepository.filterMobileRates(sampleItems, MobileComponentFilter.ALL, "lithium")
        assertEquals(1, searchResult.size)
        assertEquals("battery_phone_kg", searchResult[0].id)

        // AppTab Enum verification
        assertEquals("Live Cloud Rates", AppTab.FIRESTORE_RATES.title)
    }

    @Test
    fun testLanguageAndSettingsCustomization() {
        assertEquals("ur", AppLanguage.URDU.code)
        assertEquals("en", AppLanguage.ENGLISH.code)

        // Preferred Dealers
        assertEquals("03096990628", PreferredDealer.MALIK_RIZWAN.phone)
        assertEquals("03014243420", PreferredDealer.ALI_MALIK.phone)
        assertEquals("03057377774", PreferredDealer.ALI_SHAN.phone)

        // Bilingual UI String Helper
        assertEquals("Rates", AppStrings.tabRates(isUrdu = false))
        assertEquals("ریٹس بورڈ", AppStrings.tabRates(isUrdu = true))

        assertEquals("Live Cloud", AppStrings.tabLiveCloud(isUrdu = false))
        assertEquals("لائیو کلاؤڈ", AppStrings.tabLiveCloud(isUrdu = true))

        assertEquals("Settings & Customization", AppStrings.settingsTitle(isUrdu = false))
        assertEquals("سیٹنگز اور ترتیبات", AppStrings.settingsTitle(isUrdu = true))

        assertEquals("WhatsApp Deal", AppStrings.whatsAppDeal(isUrdu = false))
        assertEquals("واٹس ایپ سودا", AppStrings.whatsAppDeal(isUrdu = true))
    }

    @Test
    fun testDayAndNightModeSettings() {
        assertEquals("Day & Night Mode (دن اور رات کا موڈ)", AppStrings.sectionTheme(isUrdu = false))
        assertEquals("دن اور رات کا موڈ (تھیم)", AppStrings.sectionTheme(isUrdu = true))

        assertEquals("Day Mode (Light)", AppStrings.modeDay(isUrdu = false))
        assertEquals("ڈے موڈ (لائٹ)", AppStrings.modeDay(isUrdu = true))

        assertEquals("Night Mode (Dark)", AppStrings.modeNight(isUrdu = false))
        assertEquals("نائٹ موڈ (ڈارک)", AppStrings.modeNight(isUrdu = true))
    }

    @Test
    fun testCustomerAnalyticsDataModels() {
        val device = com.example.data.repository.DeviceInstallationItem(
            deviceId = "dev_12345",
            deviceModel = "Samsung Galaxy S22",
            city = "Pakpattan",
            networkInfo = "Jazz 4G/5G",
            customerPhone = "03001234567",
            customerName = "Haji Scrap Dealer",
            lastActiveAgoMinutes = 2,
            isOnline = true,
            appVersion = "2.0",
            language = "ur"
        )
        assertTrue(device.isOnline)
        assertEquals("Pakpattan", device.city)
        assertEquals("Jazz 4G/5G", device.networkInfo)
        assertEquals("03001234567", device.customerPhone)
        assertEquals("Haji Scrap Dealer", device.customerName)

        val analytics = com.example.data.repository.CustomerAnalyticsData(
            totalInstalledUsers = 45,
            onlineUsersNow = 7,
            activeToday = 22,
            registeredDealersCount = 14,
            cityBreakdown = mapOf("Pakpattan" to 25, "Lahore" to 15, "Karachi" to 5),
            networkBreakdown = mapOf("Jazz" to 20, "Zong" to 15, "Wi-Fi" to 10),
            recentDevices = listOf(device),
            isLoading = false
        )
        assertEquals(45, analytics.totalInstalledUsers)
        assertEquals(7, analytics.onlineUsersNow)
        assertEquals(22, analytics.activeToday)
        assertEquals(14, analytics.registeredDealersCount)
        assertEquals(25, analytics.cityBreakdown["Pakpattan"])
        assertEquals(20, analytics.networkBreakdown["Jazz"])
    }

    @Test
    fun testIcScannerEngine_strictValidationAndNoiseRejection() {
        // Valid Samsung laser markings
        val samsungValid = com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
            listOf("SEC 242", "KM8V8001JM-B813", "KOREA")
        )
        assertEquals("KM8V8001JM-B813", samsungValid)

        // Valid SK Hynix laser markings
        val hynixValid = com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
            listOf("SK hynix", "H9HP52ACPMMDAR", "MALAYSIA")
        )
        assertEquals("H9HP52ACPMMDAR", hynixValid)

        // Noise / Glare / Non-IC Motherboard labels MUST return null (No false match!)
        val motherboardLabel = com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
            listOf("SEC", "KOREA", "2412", "REV 1.0", "MAIN PCB", "MADE IN CHINA")
        )
        assertEquals(null, motherboardLabel)

        // Faint / Blurry incomplete characters MUST NOT guess a fake IC
        val blurryNoise = com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
            listOf("XX", "123", "ABC", "DOT", "ROHS")
        )
        assertEquals(null, blurryNoise)
    }

    @Test
    fun testIcScannerEngine_memoryOnlyModeFiltersNeighboringChips() {
        // When a Snapdragon SoC is detected alongside noise, memoryOnly = true must ignore the SoC
        val socIgnored = com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
            lines = listOf("SM8750-AB", "W25Q128JVPIM"),
            memoryOnly = true
        )
        assertEquals(null, socIgnored)

        // When a Memory IC is present alongside a CPU SoC, memoryOnly = true locks directly onto the Memory IC
        val memoryPicked = com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
            lines = listOf("SM8750-AB", "KM8V8001JM-B813"),
            memoryOnly = true
        )
        assertEquals("KM8V8001JM-B813", memoryPicked)

        // With memoryOnly = false (All Chips), SoC still resolves as expected
        val allChips = com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
            lines = listOf("SM8750-AB"),
            memoryOnly = false
        )
        assertEquals("SM8750-AB", allChips)
    }

    @Test
    fun testAllMemoryBrands_decoderAndScannerCoverage() {
        // Micron FBGA short codes & LPDDR5X
        val jyChip = IcDecoderEngine.decode("JY685")
        assertTrue(jyChip.manufacturer.contains("Micron"))
        assertEquals("BGA-221", jyChip.bgaPackage)

        val d8Ram = IcDecoderEngine.decode("D8VRW")
        assertTrue(d8Ram.manufacturer.contains("Micron"))
        assertTrue(d8Ram.ramCapacity.contains("16 GB"))

        // YMTC real PCB markings (make sure 8A2TB does NOT falsely parse as 2 TB!)
        val ymtc128 = IcDecoderEngine.decode("YMUS8A4TB3A2C1")
        assertEquals("YMTC (Yangtze Memory)", ymtc128.manufacturer)
        assertEquals("128 GB", ymtc128.romCapacity)

        val ymtcUnseen = IcDecoderEngine.decode("YMEC8A2TB3A2C3")
        assertEquals("YMTC (Yangtze Memory)", ymtcUnseen.manufacturer)
        assertEquals("128 GB", ymtcUnseen.romCapacity)

        // BIWIN, Hosin Global, CXMT, Rayson, SCY, FORESEE, Apple OEM
        assertEquals("BIWIN Storage", IcDecoderEngine.decode("BWCTAKJ21X128G").manufacturer)
        assertEquals("Hosin Global", IcDecoderEngine.decode("HAC09-1280BRAC").manufacturer)
        assertEquals("CXMT (ChangXin Memory)", IcDecoderEngine.decode("CXDB5CCAM-MK").manufacturer)
        assertEquals("Rayson", IcDecoderEngine.decode("RS70BT7G4-S16G").manufacturer)
        assertEquals("SCY", IcDecoderEngine.decode("E128CSAG2ABE00").manufacturer)
        assertEquals("FORESEE / Longsys", IcDecoderEngine.decode("FEUDNN256G-C2G07").manufacturer)
        assertEquals("Apple Custom Silicon", IcDecoderEngine.decode("K5A3RF5864").manufacturer)

        // Scanner OCR recognition for unseen variants across brands
        val biwinScan = com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
            listOf("BIWIN", "BWCTASC21P64G", "CHINA"),
            memoryOnly = true
        )
        assertEquals("BWCTASC21P64G", biwinScan)

        val cxmtScan = com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
            listOf("CXMT", "CXDB6CCDM-MA"),
            memoryOnly = true
        )
        assertEquals("CXDB6CCDM-MA", cxmtScan)

        val fbgaScan = com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
            listOf("MT", "J9X25", "CHINA"),
            memoryOnly = true
        )
        assertEquals("J9X25", fbgaScan)
    }

    @Test
    fun testCpuSocPmicAndRfCoverage() {
        // SoCs / CPUs
        val dimensity = IcDecoderEngine.decode("MT6991")
        assertEquals("MediaTek", dimensity.manufacturer)
        assertEquals("Mobile Phone", dimensity.deviceCategory)
        assertTrue(dimensity.bgaPackage.contains("CPU"))
        assertTrue(dimensity.scrapValuePkr >= 350.0)

        val exynos = IcDecoderEngine.decode("S5E9945")
        assertEquals("Samsung Exynos", exynos.manufacturer)
        assertTrue(exynos.bgaPackage.contains("CPU"))

        val unisoc = IcDecoderEngine.decode("UMS9230")
        assertEquals("Unisoc (SPD)", unisoc.manufacturer)
        assertTrue(unisoc.bgaPackage.contains("CPU"))

        val kirin = IcDecoderEngine.decode("HI6290")
        assertEquals("HiSilicon Kirin", kirin.manufacturer)
        assertTrue(kirin.chipType.contains("SoC"))

        // PMICs & Charging ICs (ensure MT63xx goes to PMIC and not MediaTek SoC, SMB goes to Charging)
        val mtkPmic = IcDecoderEngine.decode("MT6368")
        assertEquals("MediaTek PMIC", mtkPmic.manufacturer)
        assertTrue(mtkPmic.deviceCategory.contains("PMIC"))

        val qcomPmic = IcDecoderEngine.decode("PM8550")
        assertEquals("Qualcomm PMIC", qcomPmic.manufacturer)
        assertTrue(qcomPmic.deviceCategory.contains("PMIC"))

        val smbCharger = IcDecoderEngine.decode("SMB1390")
        assertEquals("Qualcomm PMIC", smbCharger.manufacturer)
        assertTrue(smbCharger.chipType.contains("Charging"))

        val scCharger = IcDecoderEngine.decode("SC8551")
        assertEquals("Southchip / TI", scCharger.manufacturer)
        assertTrue(scCharger.deviceCategory.contains("PMIC"))

        // RF & Audio
        val rfIc = IcDecoderEngine.decode("SKY58083-11")
        assertEquals("Skyworks RF", rfIc.manufacturer)
        assertTrue(rfIc.deviceCategory.contains("RF"))

        // Scanner All-Chips mode picks CPU / PMIC / RF while Memory-Only mode ignores them
        assertEquals(
            null,
            com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
                listOf("PM8550", "SC8551"),
                memoryOnly = true
            )
        )
        assertEquals(
            "PM8550",
            com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
                listOf("PM8550", "KOREA"),
                memoryOnly = false
            )
        )
        assertEquals(
            "MT6991",
            com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
                listOf("ARM", "MT6991", "TAIWAN"),
                memoryOnly = false
            )
        )
    }

    @Test
    fun testOfficial82ItemMandiRateCatalog() {
        val rates = com.example.data.repository.MandiRateCatalog.officialRates
        assertEquals(82, rates.size)
        assertEquals(82, rates.map { it.id }.toSet().size)

        fun byId(id: String) = rates.first { it.id == id }

        assertEquals(5700.0, byId("rate_emcp_128g").pricePkr, 0.01)
        assertEquals(100.0, byId("rate_emcp_128g").changePkr, 0.01)
        assertEquals("Piece", byId("rate_emcp_128g").unit)

        assertEquals(280.0, byId("rate_emcp_8g").pricePkr, 0.01)
        assertEquals(-20.0, byId("rate_emcp_8g").changePkr, 0.01)

        assertEquals(7000.0, byId("rate_emcp_512g").pricePkr, 0.01)
        assertEquals(0.0, byId("rate_emcp_512g").changePkr, 0.01)

        assertEquals(25500.0, byId("rate_nokia_kg").pricePkr, 0.01)
        assertEquals("KG", byId("rate_nokia_kg").unit)
        assertEquals(-500.0, byId("rate_nokia_kg").changePkr, 0.01)

        assertEquals(45000.0, byId("rate_cam_keypad").pricePkr, 0.01)
        assertEquals("KG", byId("rate_cam_keypad").unit)

        assertEquals(9000.0, byId("rate_comp_laptop_green").pricePkr, 0.01)
        assertEquals(600.0, byId("rate_comp_psu_tarwali").pricePkr, 0.01)
        assertEquals(20.0, byId("rate_comp_psu_tarwali").changePkr, 0.01)

        assertEquals(10000.0, byId("rate_ssd_2tb").pricePkr, 0.01)
        assertEquals(-4000.0, byId("rate_ssd_2tb").changePkr, 0.01)

        assertEquals(400000.0, byId("rate_other_gold").pricePkr, 0.01)
        assertEquals(-20000.0, byId("rate_other_gold").changePkr, 0.01)

        assertEquals(7000.0, byId("rate_ic_kakda").pricePkr, 0.01)
        assertEquals("KG", byId("rate_ic_kakda").unit)

        // Legacy cloud payload vs new catalog payload guard (including legacy rate_* and custom_* IDs!)
        val legacyPayload = listOf(
            byId("rate_emcp_128g").copy(id = "board_5g_ufs"),
            byId("rate_emcp_128g").copy(id = "rate_steel_iron", name = "Steel & Iron Scrap"),
            byId("rate_emcp_128g").copy(id = "rate_touch_glass", name = "Broken Mobile Touch Digitizer Glass Scrap"),
            byId("rate_emcp_128g").copy(id = "custom_old_item")
        )
        assertEquals(false, ScrapRepository.isNewCatalogPayload(legacyPayload))
        assertEquals(true, ScrapRepository.isNewCatalogPayload(rates))
        // Even if Admin deletes a few items or adds custom items, catalog remains recognized
        assertEquals(true, ScrapRepository.isNewCatalogPayload(rates.drop(10) + legacyPayload.last()))
    }

    @Test
    fun testAuditFixes_goldTrendAndStrings() {
        val mobilesSeries = com.example.data.repository.PriceTrendRepository.getTrendSeriesForCategory(ScrapCategory.MOBILES)
        assertEquals("128GB EMCP", mobilesSeries.itemName)
        assertEquals(5700.0, mobilesSeries.currentPricePkr, 0.01)
        assertEquals(30, mobilesSeries.points.size)

        val powerMetalsItems = com.example.data.repository.PriceTrendRepository.getBenchmarkItems(ScrapCategory.POWER_METALS)
        val goldMeta = powerMetalsItems.firstOrNull { it.id == "trend_gold_tola" }
        assertNotNull(goldMeta)
        val goldSeries = com.example.data.repository.PriceTrendRepository.getTrendSeriesForCategory(
            ScrapCategory.POWER_METALS,
            "trend_gold_tola"
        )
        assertEquals(400000.0, goldSeries.currentPricePkr, 0.01)
        assertEquals(30, goldSeries.points.size)

        val allBenchmarks = com.example.data.repository.PriceTrendRepository.getBenchmarkItems(ScrapCategory.ALL)
        assertTrue(allBenchmarks.size >= 12)
        allBenchmarks.forEach { meta ->
            val s = com.example.data.repository.PriceTrendRepository.buildSeries(meta)
            assertEquals(30, s.points.size)
            assertTrue(s.currentPricePkr > 0.0)
        }

        val adminEn = AppStrings.openAdminPanel(isUrdu = false)
        val adminUr = AppStrings.openAdminPanel(isUrdu = true)
        assertTrue(!adminEn.contains("PIN", ignoreCase = true))
        assertTrue(!adminUr.contains("پن کوڈ"))
    }

    @Test
    fun testIcDecoder_gbBasedMandiRates() {
        // eMCP official GB rates verified against datasheets (4GB=200, 16GB=500, 32GB=1350, 64GB=4700, 128GB=5700)
        assertEquals(200.0, IcDecoderEngine.decode("KMKJS000VM-B309").scrapValuePkr, 0.01) // 4GB eMCP
        assertEquals(500.0, IcDecoderEngine.decode("KMQE10013M-B318").scrapValuePkr, 0.01) // 16GB eMCP
        assertEquals(1350.0, IcDecoderEngine.decode("KMRX1000BM-B614").scrapValuePkr, 0.01) // 32GB eMCP
        assertEquals(4700.0, IcDecoderEngine.decode("KMRH60014A-B614").scrapValuePkr, 0.01) // 64GB eMCP
        assertEquals(4700.0, IcDecoderEngine.decode("KMDP6001AM-B425").scrapValuePkr, 0.01) // 64GB eMCP
        assertEquals(4700.0, IcDecoderEngine.decode("KM3H6001CA-B515").scrapValuePkr, 0.01) // 64GB eMCP
        assertEquals(5700.0, IcDecoderEngine.decode("KM3V6001CM-B705").scrapValuePkr, 0.01) // 128GB eMCP

        // uMCP / 3ic LPDDR official GB rates verified (128GB=3500, 256GB=4600)
        assertEquals(3500.0, IcDecoderEngine.decode("KM8V8001JM-B813").scrapValuePkr, 0.01) // 128GB uMCP
        assertEquals(4600.0, IcDecoderEngine.decode("KM8F9001JM-B813").scrapValuePkr, 0.01) // 256GB uMCP

        // Discrete eMMC / UFS -> 2ic EMMC official GB rates (16GB=300, 32GB=600, 64GB=1250, 128GB=2100, 256GB=3700)
        assertEquals(300.0, IcDecoderEngine.decode("KLMAG2WE4A-A001").scrapValuePkr, 0.01) // 16GB eMMC
        assertEquals(600.0, IcDecoderEngine.decode("KLMBG4GEAC-B001").scrapValuePkr, 0.01) // 32GB eMMC
        assertEquals(1250.0, IcDecoderEngine.decode("KLMCG8GE4A-A001").scrapValuePkr, 0.01) // 64GB eMMC
        assertEquals(2100.0, IcDecoderEngine.decode("KLUDG4U1EA-B0C1").scrapValuePkr, 0.01) // 128GB Discrete UFS
        assertEquals(3700.0, IcDecoderEngine.decode("KLUEG8UHDB-C2D1").scrapValuePkr, 0.01) // 256GB Discrete UFS

        // Laptop / Apple BGA SSD -> Official SSD/M.2 GB rates (256GB=1800, 512GB=3000, 1TB=5000)
        assertEquals(1800.0, IcDecoderEngine.decode("KUS030202M-B000").scrapValuePkr, 0.01) // 256GB SSD
        assertEquals(3000.0, IcDecoderEngine.decode("KUS040202M-B000").scrapValuePkr, 0.01) // 512GB SSD
        assertEquals(5000.0, IcDecoderEngine.decode("AP-IP16-1TB-NVME").scrapValuePkr, 0.01) // 1TB NVMe

        // Filtered list also reflects updated GB prices (distinct entries)
        val filtered = IcDecoderEngine.getFilteredChips(company = "Samsung")
        val emcp128 = filtered.first { it.partNumber == "KM3V6001CM-B705" }
        assertEquals(5700.0, emcp128.scrapValuePkr, 0.01)

        // Legacy cloud-cached chip payload gets normalized to live GB-based Mandi rate
        val staleCloudChip = emcp128.copy(scrapValuePkr = 280.0, isCloudResult = true)
        val liveNormalized = IcDecoderEngine.applyLiveRates(staleCloudChip)
        assertEquals(5700.0, liveNormalized.scrapValuePkr, 0.01)

        // Partner 3 cloud profile merge updates reactive StateFlows cleanly
        ScrapRepository.mergeCloudProfile(
            context = null,
            name = ScrapRepository.DEALER_NAME,
            o1Name = ScrapRepository.DEALER_OWNER_1,
            o1Phone = ScrapRepository.DEALER_PHONE_1,
            o1Wa = ScrapRepository.DEALER_WHATSAPP_1,
            o2Name = ScrapRepository.DEALER_OWNER_2,
            o2Phone = ScrapRepository.DEALER_PHONE_2,
            o2Wa = ScrapRepository.DEALER_WHATSAPP_2,
            location = ScrapRepository.DEALER_LOCATION,
            specialty = ScrapRepository.DEALER_SPECIALTY,
            announcement = "",
            annEnabled = false,
            o3Name = "Malik Rizwan Updated",
            o3Phone = "03001112233",
            o3Wa = "923001112233"
        )
        assertEquals("Malik Rizwan Updated", ScrapRepository.dealerOwner3.value)
        assertEquals("03001112233", ScrapRepository.dealerPhone3.value)
        assertEquals("923001112233", ScrapRepository.dealerWhatsapp3.value)
    }

    @Test
    fun testTextScaleAndIcCacheWarmup() {
        IcDecoderEngine.warmUpCache()
        val first = IcDecoderEngine.getFilteredChips(sortOrder = IcDecoderEngine.IcSortOrder.NEWEST_FIRST)
        val second = IcDecoderEngine.getFilteredChips(sortOrder = IcDecoderEngine.IcSortOrder.NEWEST_FIRST)
        assertTrue(first.isNotEmpty())
        assertEquals(first.size, second.size)
        assertEquals(first.first().partNumber, second.first().partNumber)

        val vm = com.example.ui.viewmodel.ScrapViewModel()
        assertEquals(1.0f, vm.textScaleFactor.value, 0.001f)
    }

    @Test
    fun testCxmtLpddr4xDecodingAndDisplayBadge() {
        val cxmt8Misread = IcDecoderEngine.decode("CXDB8CCAM")
        assertEquals("CXMT (ChangXin Memory)", cxmt8Misread.manufacturer)
        assertEquals("3GB LPDDR4X", cxmt8Misread.ramCapacity)
        assertEquals("3GB LPDDR4X", IcDecoderEngine.getDisplayCapacityLabel(cxmt8Misread))
        assertTrue(IcDecoderEngine.isDiscreteRamChip(cxmt8Misread))
        assertEquals(0.0, cxmt8Misread.scrapValuePkr, 0.01) // Strict Mandi rule: Discrete RAM carries Rs. 0

        val cxmt4 = IcDecoderEngine.decode("CXDB4ZZZ")
        assertEquals("2GB LPDDR4X", cxmt4.ramCapacity)
        assertEquals(0.0, cxmt4.scrapValuePkr, 0.01)

        val cxmt5 = IcDecoderEngine.decode("CXDB5CCZZ")
        assertEquals("4GB LPDDR4X", cxmt5.ramCapacity)
        assertEquals(0.0, cxmt5.scrapValuePkr, 0.01)

        val cxmtC = IcDecoderEngine.decode("CXDBCCCZZ")
        assertEquals("6GB LPDDR4X", cxmtC.ramCapacity)
        assertEquals(0.0, cxmtC.scrapValuePkr, 0.01)

        val cxmt6 = IcDecoderEngine.decode("CXDB6CCZZ")
        assertEquals("8GB LPDDR4X", cxmt6.ramCapacity)
        assertEquals(0.0, cxmt6.scrapValuePkr, 0.01)

        val scanned = com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
            listOf("cxmt", "CXDB8CCAM", "-MK 2216"),
            memoryOnly = true
        )
        assertNotNull(scanned)
        assertTrue(scanned!!.startsWith("CXDB"))
    }

    @Test
    fun testMultiChipBoardStorageOnlyRuleAndPhoneLookupAndQuotes() {
        // Feature #1: Multi-Chip Board scan sums ONLY Storage (ROM) price; RAM & CPU carry Rs. 0
        val boardRes = com.example.data.repository.IcScannerEngine.buildMultiChipBoardResult(
            candidateCodes = listOf("KM3V6001CM-B705", "CXDB8CCAM", "MT6768"),
            method = "Unit Test Multi-Chip"
        )
        assertTrue(boardRes is com.example.data.repository.IcScanResult.MultiChipBoard)
        val multi = boardRes as com.example.data.repository.IcScanResult.MultiChipBoard
        assertEquals(3, multi.chips.size)
        // KM3V6001CM-B705 is verified 128GB eMCP = Rs. 5700; CXDB8CCAM (3GB RAM) = Rs. 0; MT6768 (CPU) = Rs. 0 in board mode
        assertEquals(5700.0, multi.storageOnlyTotalPkr, 0.01)
        val ramItem = multi.chips.first { it.partNumber == "CXDB8CCAM" }
        assertEquals(com.example.data.repository.BoardChipRole.RAM_ONLY, ramItem.role)
        assertEquals(0.0, ramItem.storagePayablePkr, 0.01)

        // ViewModel addMultiChipsToLot skips discrete RAM & adds only storage chips
        val vm = com.example.ui.viewmodel.ScrapViewModel()
        vm.addMultiChipsToLot(multi.chips.map { it.decodedChip })
        assertEquals(1, vm.lotItems.value.size)
        assertEquals(5700.0, vm.totalNetPkr, 0.01)

        // Feature #4: Phone Model -> Inside IC Lookup computes live storage-only board rates
        val sparkResults = com.example.data.repository.PhoneModelIcCatalog.searchModels("Tecno", "Spark 20")
        assertTrue(sparkResults.isNotEmpty())
        assertTrue(sparkResults.first().boardStorageValuePkr > 0.0)
        val allPhones = com.example.data.repository.PhoneModelIcCatalog.searchModels("All Brands", "")
        assertTrue(allPhones.size >= 40)

        // Every PhoneModelIcCatalog entry must resolve to a storage chip whose decoded GB matches declared storageSpec
        allPhones.forEach { resolved ->
            val decoded = IcDecoderEngine.decode(resolved.entry.storagePartNumber)
            val declaredDigits = Regex("(128GB|256GB|64GB|32GB|1TB)").find(resolved.entry.storageSpec)?.value
            if (declaredDigits != null) {
                val expectedClean = declaredDigits.replace("GB", " GB").replace("TB", " TB")
                assertEquals(
                    "Phone ${resolved.entry.id} (${resolved.entry.storagePartNumber}) ROM mismatch",
                    expectedClean,
                    decoded.romCapacity
                )
            }
            assertTrue(resolved.boardStorageValuePkr > 0.0)
        }

        // Feature #2: SavedQuote model preserves items and net total
        val quote = com.example.data.model.ScrapQuoteRecord(
            quoteId = "QT-101",
            customerName = "Ali Electronics",
            city = "Pakpattan",
            timestamp = 1700000000000L,
            status = "Pending",
            items = vm.lotItems.value,
            totalNetPkr = vm.totalNetPkr
        )
        assertEquals(5700.0, quote.totalNetPkr, 0.01)
    }

    @Test
    fun testDatasheetAudit_verifiedCapacitiesAndHeuristicSafety() {
        // Samsung verified legacy/mid/flagship capacities
        assertEquals("4 GB", IcDecoderEngine.decode("KMKJS000VM-B309").romCapacity)
        assertEquals("16 GB", IcDecoderEngine.decode("KMQE10013M-B318").romCapacity)
        assertEquals("16 GB", IcDecoderEngine.decode("KMQ820013M-B419").romCapacity)
        assertEquals("64 GB", IcDecoderEngine.decode("KMDP6001AM-B425").romCapacity)
        assertEquals("64 GB", IcDecoderEngine.decode("KMDH6001DA-B422").romCapacity)
        assertEquals("64 GB", IcDecoderEngine.decode("KM3H6001CA-B515").romCapacity)
        assertEquals("128 GB", IcDecoderEngine.decode("KM3V6001CM-B705").romCapacity)
        assertEquals("128 GB", IcDecoderEngine.decode("KMDV6001DM-B620").romCapacity)
        assertEquals("128 GB", IcDecoderEngine.decode("KM8V8001JM-B813").romCapacity)
        assertEquals("256 GB", IcDecoderEngine.decode("KM8F9001JM-B813").romCapacity)
        assertEquals("128 GB", IcDecoderEngine.decode("KLUDG8J1EB-B0E1").romCapacity)
        assertEquals("256 GB", IcDecoderEngine.decode("KLUEG8J1EB-B0E1").romCapacity)

        // SK Hynix verified capacities & Discrete LPDDR5 RAM rule (H9JCNNNBK3MLYR)
        assertEquals("4 GB", IcDecoderEngine.decode("H9TP32A8JDBC").romCapacity)
        assertEquals("16 GB", IcDecoderEngine.decode("H9TQ17ABJTMC").romCapacity)
        assertEquals("32 GB", IcDecoderEngine.decode("H9TQ27ADFTMC").romCapacity)
        assertEquals("64 GB", IcDecoderEngine.decode("H9HP52ACPMMDAR").romCapacity)
        assertEquals("128 GB", IcDecoderEngine.decode("H9HQ16AFAMMD").romCapacity)
        assertEquals("256 GB", IcDecoderEngine.decode("H9HQ22AFAMMD").romCapacity)
        assertEquals("64 GB", IcDecoderEngine.decode("H28U72301AMR").romCapacity)
        assertEquals("128 GB", IcDecoderEngine.decode("H28U82301AMR").romCapacity)
        assertEquals("128 GB", IcDecoderEngine.decode("HN8T05DEHK").romCapacity)
        assertEquals("256 GB", IcDecoderEngine.decode("HN8T15DEHK").romCapacity)
        assertEquals("512 GB", IcDecoderEngine.decode("HN8T25DEHK").romCapacity)
        assertEquals("128 GB", IcDecoderEngine.decode("HN8T06ZHKX").romCapacity)

        val hynixLpddr5 = IcDecoderEngine.decode("H9JCNNNBK3MLYR")
        assertTrue(IcDecoderEngine.isDiscreteRamChip(hynixLpddr5))
        assertEquals(0.0, hynixLpddr5.scrapValuePkr, 0.01)

        // Micron verified capacities
        assertEquals("16 GB", IcDecoderEngine.decode("MT29TZZZ5D6EKFRL").romCapacity)
        assertEquals("32 GB", IcDecoderEngine.decode("MT29TZZZ7D7EKKBT").romCapacity)
        assertEquals("32 GB", IcDecoderEngine.decode("MT29TZZZ8D8EKFRL").romCapacity)
        assertEquals("32 GB", IcDecoderEngine.decode("MT29TZZZAD9GKFRL").romCapacity)
        assertEquals("64 GB", IcDecoderEngine.decode("MT29VZZZAD8HQKWL").romCapacity)
        assertEquals("128 GB", IcDecoderEngine.decode("MT29VZZZBD9HQKWL").romCapacity)
        assertEquals("4 GB", IcDecoderEngine.decode("JW889").romCapacity)
        assertEquals("4 GB", IcDecoderEngine.decode("JW925").romCapacity)
        assertEquals("8 GB", IcDecoderEngine.decode("JW962").romCapacity)

        // Kioxia / Toshiba verified
        assertEquals("256 GB", IcDecoderEngine.decode("THGAF8T1T83BAIR").romCapacity)

        // Heuristic JEDEC density code checks (KLM*, KLU*, H28U*, MTFC*)
        assertEquals("16 GB", IcDecoderEngine.decode("KLMAG1JETD-B041").romCapacity)
        assertEquals("128 GB", IcDecoderEngine.decode("KLMDG8UCTA-B041").romCapacity)
        assertEquals("64 GB", IcDecoderEngine.decode("H28U74301AMR").romCapacity)
        assertEquals("128 GB", IcDecoderEngine.decode("MTFC128GAVAE-4M").romCapacity)

        // Unknown codes without explicit GB markers MUST NOT fabricate fake 64GB pricing
        val unknown = IcDecoderEngine.decode("UNKNOWN-XYZ-99")
        assertEquals("Unverified (Check Datasheet)", unknown.romCapacity)
        assertEquals(0.0, unknown.scrapValuePkr, 0.01)
    }

    @Test
    fun testSecurity_inputSanitizerAndNumericBounds() {
        // WhatsApp normalization preserves inner '0' digits (fixes old replace("0","92") bug) & strips URI injection
        assertEquals(
            "923014243420",
            com.example.util.InputSanitizer.normalizeWhatsAppNumber("03014243420", "923014243420")
        )
        assertEquals(
            "923014243420",
            com.example.util.InputSanitizer.normalizeWhatsAppNumber("+92 301-4243420&text=evil", "923014243420")
        )
        assertEquals(
            "923057377774",
            com.example.util.InputSanitizer.normalizeWhatsAppNumber("00923057377774", "923014243420")
        )
        assertEquals(
            "923014243420",
            com.example.util.InputSanitizer.normalizeWhatsAppNumber("abc", "923014243420")
        )

        // Dial phone strips schemes, punctuation, and query payloads
        assertEquals("+923014243420", com.example.util.InputSanitizer.sanitizeDialPhone("+92 (301) 424-3420;ext=99"))
        assertEquals("", com.example.util.InputSanitizer.sanitizeDialPhone("tel:invalid"))

        // Firestore/file ID sanitization blocks path traversal and disallowed chars
        assertEquals("etc_passwd", com.example.util.InputSanitizer.sanitizeDocId("../../etc/passwd", "fallback"))
        assertEquals("MLK-123_45", com.example.util.InputSanitizer.sanitizeDocId("MLK-123_45", "fallback"))
        assertEquals("fallback", com.example.util.InputSanitizer.sanitizeDocId("///", "fallback"))
        assertTrue(!com.example.util.InputSanitizer.isValidFirestoreId("../secret"))
        assertTrue(com.example.util.InputSanitizer.isValidFirestoreId("rate_emcp_128g"))

        // Finite numeric guards reject NaN / Infinity and clamp out-of-range figures
        assertEquals(0.0, com.example.util.InputSanitizer.safeFiniteDouble(Double.NaN, fallback = 0.0), 0.001)
        assertEquals(10.0, com.example.util.InputSanitizer.safeFiniteDouble(Double.POSITIVE_INFINITY, fallback = 10.0), 0.001)
        assertEquals(100_000_000.0, com.example.util.InputSanitizer.safeFiniteDouble(9.9e12), 0.001)
        assertEquals(0.0, com.example.util.InputSanitizer.safeFiniteDouble(-500.0, min = 0.0), 0.001)

        // City multiplier parser rejects invalid/out-of-bounds values (allowed range: 0.5 .. 2.0)
        assertEquals(null, com.example.util.InputSanitizer.parseCityMultiplier("NaN"))
        assertEquals(null, com.example.util.InputSanitizer.parseCityMultiplier("0.49"))
        assertEquals(null, com.example.util.InputSanitizer.parseCityMultiplier("2.01"))
        assertEquals(1.05, com.example.util.InputSanitizer.parseCityMultiplier("1.05")!!, 0.001)
    }

    @Test
    fun testFeatures2to7_graderVoiceProfitDispatchAndLoyalty() {
        // Feature 2: Dead Board Lot Grader
        val grading = com.example.data.model.BoardLotGradingSummary(
            boardTypeName = "5G Smart Board",
            baseRatePkr = 1000.0,
            freshFullCount = 10,
            strippedMissingIcCount = 4,
            strippedPayoutPercent = 25,
            waterBurntCount = 2,
            waterBurntPayoutPercent = 50
        )
        assertEquals(16, grading.totalCount)
        assertEquals(10000.0, grading.freshValuePkr, 0.01)
        assertEquals(1000.0, grading.strippedValuePkr, 0.01)
        assertEquals(1000.0, grading.waterBurntValuePkr, 0.01)
        assertEquals(12000.0, grading.netPayablePkr, 0.01)
        assertEquals(750.0, grading.effectiveAverageRatePkr, 0.01)
        val proof = grading.formatWhatsAppProof()
        assertTrue(proof.contains("12000"))
        assertTrue(proof.contains("Stripped / Missing IC"))

        // Feature 3: VoiceLotCommandParser (English + Roman-Urdu)
        val catalog = com.example.data.repository.MandiRateCatalog.officialRates
        val parsed = com.example.util.VoiceLotCommandParser.parseCommand(
            "das dana 128gb emcp aur 5 kilo nokia board",
            catalog
        )
        assertEquals(2, parsed.size)
        assertEquals(10.0, parsed[0].quantity, 0.01)
        assertTrue(parsed[0].rateItem.id.contains("128g") || parsed[0].rateItem.name.contains("128", ignoreCase = true))
        assertEquals(5.0, parsed[1].quantity, 0.01)
        assertEquals("KG", parsed[1].unit)

        // Feature 4: DispatchStatus progression
        assertEquals(
            com.example.data.model.DispatchStatus.IN_TRANSIT,
            com.example.data.model.DispatchStatus.PACKED.nextStatus()
        )
        assertEquals(
            com.example.data.model.DispatchStatus.DELIVERED,
            com.example.data.model.DispatchStatus.IN_TRANSIT.nextStatus()
        )
        assertEquals(
            com.example.data.model.DispatchStatus.SETTLED,
            com.example.data.model.DispatchStatus.DELIVERED.nextStatus()
        )

        // Feature 6: ProfitLedgerCalculator
        val invBuy = com.example.data.model.PosInvoice(
            invoiceId = "INV-B1",
            customerName = "Seller",
            customerPhone = "0300",
            customerCity = "Pakpattan",
            transactionType = "Purchase (خریداری)",
            paymentStatus = "Cash",
            timestamp = 1L,
            items = emptyList(),
            grossTotalPkr = 10000.0,
            totalDeductionPkr = 0.0,
            netPayablePkr = 10000.0
        )
        val invSale = invBuy.copy(
            invoiceId = "INV-S1",
            transactionType = "Sale (فروخت)",
            netPayablePkr = 13500.0
        )
        val exp = com.example.data.model.ProfitLedgerEntry(
            id = "PRF-1",
            title = "Cargo Bilty",
            category = "Transport",
            entryType = com.example.data.model.ProfitEntryType.EXPENSE,
            amountPkr = 500.0
        )
        val profitSummary = com.example.data.model.ProfitLedgerCalculator.computeSummary(
            invoices = listOf(invBuy, invSale),
            entries = listOf(exp)
        )
        assertEquals(13500.0, profitSummary.totalInflowPkr, 0.01)
        assertEquals(10500.0, profitSummary.totalOutflowPkr, 0.01)
        assertEquals(3000.0, profitSummary.netProfitPkr, 0.01)

        // Feature 7: CustomerLoyaltyEngine
        val std = com.example.data.model.CustomerLoyaltyEngine.evaluate(
            com.example.data.model.Customer("c1", "A", "0300", "Pakpattan", totalPurchasedPkr = 15000.0)
        )
        assertEquals(com.example.data.model.LoyaltyTier.STANDARD, std.tier)
        assertEquals(35000.0, std.remainingToNextTierPkr, 0.01)

        val silver = com.example.data.model.CustomerLoyaltyEngine.evaluate(
            com.example.data.model.Customer("c2", "B", "0301", "Lahore", totalPurchasedPkr = 100000.0)
        )
        assertEquals(com.example.data.model.LoyaltyTier.SILVER, silver.tier)
        assertEquals(1.5, silver.tier.bonusPercent, 0.01)

        val gold = com.example.data.model.CustomerLoyaltyEngine.evaluate(
            com.example.data.model.Customer("c3", "C", "0302", "Karachi", totalPurchasedPkr = 250000.0)
        )
        assertEquals(com.example.data.model.LoyaltyTier.GOLD, gold.tier)
        assertEquals(3.0, gold.tier.bonusPercent, 0.01)
    }

    @Test
    fun testSecurity_voiceLotParserSpacedGbAndBounds() {
        val catalog = com.example.data.repository.MandiRateCatalog.officialRates

        // Spaced capacity ("128 gb emcp") must NOT be misread as quantity 128.0
        val implicitQty = com.example.util.VoiceLotCommandParser.parseCommand("128 gb emcp", catalog)
        assertEquals(1, implicitQty.size)
        assertEquals(1.0, implicitQty[0].quantity, 0.01)
        assertTrue(implicitQty[0].rateItem.id.contains("128g"))

        // Explicit quantity + spaced capacity ("5 piece 256 gb ufs") picks qty=5 and 256GB item
        val explicitQty = com.example.util.VoiceLotCommandParser.parseCommand("5 piece 256 gb ufs", catalog)
        assertEquals(1, explicitQty.size)
        assertEquals(5.0, explicitQty[0].quantity, 0.01)
        assertTrue(explicitQty[0].rateItem.name.contains("256", ignoreCase = true))

        // Oversized adversarial transcript (>20 clauses / extreme qty) is safely bounded
        val spamClauses = (1..30).joinToString(",") { "999999 piece 128gb emcp" }
        val bounded = com.example.util.VoiceLotCommandParser.parseCommand(spamClauses, catalog)
        assertTrue(bounded.size <= 20)
        bounded.forEach { assertEquals(1.0, it.quantity, 0.01) } // 999999 rejected as out of 0.1..50_000 range
    }

    @Test
    fun testAppReleaseCatalog_versionsAndUnseenUpdateLogic() {
        val releases = com.example.data.model.AppReleaseCatalog.releases
        assertTrue(releases.size >= 3)
        // Unique version codes ordered descending (newest first)
        val codes = releases.map { it.versionCode }
        assertEquals(codes.distinct(), codes)
        assertEquals(codes.sortedDescending(), codes)

        // Current BuildConfig version matches latest catalog entry
        val latest = com.example.data.model.AppReleaseCatalog.latestRelease()
        assertEquals(BuildConfig.VERSION_CODE, latest.versionCode)
        assertEquals(BuildConfig.VERSION_NAME, latest.versionName)
        releases.forEach { rel ->
            assertTrue(rel.highlightsEn.isNotEmpty())
            assertTrue(rel.highlightsUr.isNotEmpty())
        }

        // Update visibility logic
        assertTrue(com.example.data.model.AppReleaseCatalog.hasUnseenUpdate(lastSeenVersionCode = -1, currentVersionCode = 3))
        assertTrue(com.example.data.model.AppReleaseCatalog.hasUnseenUpdate(lastSeenVersionCode = 2, currentVersionCode = 3))
        assertEquals(false, com.example.data.model.AppReleaseCatalog.hasUnseenUpdate(lastSeenVersionCode = 3, currentVersionCode = 3))

        // Remote release config detection & strict HTTPS link sanitization
        val remoteSame = com.example.data.model.RemoteAppReleaseConfig(latestVersionCode = 3, latestVersionName = "2.5")
        val remoteNewer = com.example.data.model.RemoteAppReleaseConfig(latestVersionCode = 4, latestVersionName = "2.6")
        assertEquals(false, remoteSame.isUpdateAvailable(currentVersionCode = 3))
        assertTrue(remoteNewer.isUpdateAvailable(currentVersionCode = 3))

        assertEquals(
            "https://play.google.com/store/apps/details?id=com.aistudio.apscraprates.oappee",
            com.example.data.model.AppReleaseCatalog.sanitizeHttpsUpdateUrl(
                "  https://play.google.com/store/apps/details?id=com.aistudio.apscraprates.oappee  "
            )
        )
        assertEquals("", com.example.data.model.AppReleaseCatalog.sanitizeHttpsUpdateUrl("http://insecure.example.com/app.apk"))
        assertEquals("", com.example.data.model.AppReleaseCatalog.sanitizeHttpsUpdateUrl("javascript:alert(1)"))
        assertEquals("", com.example.data.model.AppReleaseCatalog.sanitizeHttpsUpdateUrl("https://play.google.com@evil.example/app.apk"))
        assertEquals("", com.example.data.model.AppReleaseCatalog.sanitizeHttpsUpdateUrl("https://"))
        assertEquals("", com.example.data.model.AppReleaseCatalog.sanitizeHttpsUpdateUrl("https://localhost/app.apk"))
        assertEquals("", com.example.data.model.AppReleaseCatalog.sanitizeHttpsUpdateUrl("https://127.0.0.1/app.apk"))
        assertEquals("", com.example.data.model.AppReleaseCatalog.sanitizeHttpsUpdateUrl("https://169.254.169.254/latest/meta-data/"))
        assertEquals("", com.example.data.model.AppReleaseCatalog.sanitizeHttpsUpdateUrl("https://play.google.com/store\nevil"))
    }

    @Test
    fun testBulkUpdateRates_singlePageMultiItemUpdatesAndGuards() {
        com.example.data.repository.ScrapRepository.resetToDefaultRates(null)
        val initial = com.example.data.repository.ScrapRepository.rates.value
        assertTrue(initial.size >= 80)

        val itemA = initial[0]
        val itemB = initial[1]
        val itemC = initial[2]

        val newPriceA = itemA.pricePkr + 250.0
        val newPriceB = (itemB.pricePkr - 100.0).coerceAtLeast(10.0)

        val updatedCount = com.example.data.repository.ScrapRepository.bulkUpdateRates(
            context = null,
            priceUpdates = mapOf(
                itemA.id to newPriceA,
                itemB.id to newPriceB,
                itemC.id to Double.NaN, // invalid -> skipped
                "non_existent_id" to 500.0 // unknown -> skipped
            )
        )
        assertEquals(2, updatedCount)

        val after = com.example.data.repository.ScrapRepository.rates.value.associateBy { it.id }
        val afterA = after[itemA.id]!!
        val afterB = after[itemB.id]!!
        val afterC = after[itemC.id]!!

        assertEquals(newPriceA, afterA.pricePkr, 0.05)
        assertEquals(250.0, afterA.changePkr, 0.05)
        assertTrue(afterA.lowRangePkr <= afterA.pricePkr && afterA.pricePkr <= afterA.highRangePkr)

        assertEquals(newPriceB, afterB.pricePkr, 0.05)
        assertEquals(itemC.pricePkr, afterC.pricePkr, 0.01)

        // Clean up singleton state
        com.example.data.repository.ScrapRepository.resetToDefaultRates(null)
    }

    @Test
    fun testMarketSignalEngine_parsingAndDirectionSignals() {
        assertEquals(278.45, com.example.data.repository.MarketSignalEngine.parseUsdPkrJson("""{"result":"success","rates":{"PKR":278.451}}""")!!, 0.01)
        assertEquals(null, com.example.data.repository.MarketSignalEngine.parseUsdPkrJson("""{"rates":{"PKR":-5}}"""))
        assertEquals(2645.5, com.example.data.repository.MarketSignalEngine.parseGoldOzUsdJson("""{"symbol":"XAU","price":2645.5}""")!!, 0.01)
        assertEquals(null, com.example.data.repository.MarketSignalEngine.parseGoldOzUsdJson("not-json"))

        val baseRates = com.example.data.repository.ScrapRepository.baseRatesSnapshot()
        val bullishRates = baseRates.map { it.copy(changePkr = 150.0) }
        val bullishSignal = com.example.data.repository.MarketSignalEngine.computeSignal(
            rates = bullishRates,
            macroQuote = com.example.data.model.MacroMarketQuote(
                usdPkrRate = 281.0,
                prevUsdPkrRate = 278.5,
                goldOzUsd = 2700.0,
                prevGoldOzUsd = 2640.0,
                isLiveOnline = true
            )
        )
        assertEquals(com.example.data.model.MarketOutlookLevel.STRONG_UP, bullishSignal.outlook)
        assertTrue(bullishSignal.momentumScore >= 32)
        assertEquals(bullishRates.size, bullishSignal.upItemsCount)

        val bearishRates = baseRates.map { it.copy(changePkr = -200.0) }
        val bearishSignal = com.example.data.repository.MarketSignalEngine.computeSignal(
            rates = bearishRates,
            macroQuote = com.example.data.model.MacroMarketQuote(
                usdPkrRate = 276.0,
                prevUsdPkrRate = 279.0,
                goldOzUsd = 2580.0,
                prevGoldOzUsd = 2660.0,
                isLiveOnline = true
            )
        )
        assertEquals(com.example.data.model.MarketOutlookLevel.STRONG_DOWN, bearishSignal.outlook)
        assertTrue(bearishSignal.momentumScore <= -32)

        // Offline fallback with zero macro quotes still yields safe valid signal
        val offlineNeutral = com.example.data.repository.MarketSignalEngine.computeSignal(
            rates = baseRates.map { it.copy(changePkr = 0.0) },
            macroQuote = com.example.data.model.MacroMarketQuote()
        )
        assertEquals(com.example.data.model.MarketOutlookLevel.STABLE, offlineNeutral.outlook)
    }

    @Test
    fun testMobileMemoryGbCodesAndLaserAliasesUpgrade() {
        // 1. User-reported laser OCR chip: H90T0GECN6 -> H9QT0GECN6X145 (128GB UFS + 6GB LPDDR4X uMCP)
        val h90t = IcDecoderEngine.decode("H90T0GECN6")
        assertEquals("H9QT0GECN6X145", h90t.partNumber)
        assertEquals("SK Hynix", h90t.manufacturer)
        assertEquals("128 GB", h90t.romCapacity)
        assertEquals("6 GB LPDDR4X", h90t.ramCapacity)
        assertEquals("BGA-254", h90t.bgaPackage)
        assertEquals(3500.0, h90t.scrapValuePkr, 0.01)

        val h9qto = IcDecoderEngine.decode("H90TOG6CN6")
        assertEquals("H9QT0G6CN6X146", h9qto.partNumber)
        assertEquals("128 GB", h9qto.romCapacity)
        assertEquals("8 GB LPDDR4X", h9qto.ramCapacity)
        assertEquals(3500.0, h9qto.scrapValuePkr, 0.01)

        // 2. Unlisted SK Hynix H9QT/H9RT/H9HQ/H9TQ/HN8T codes decode ROM & RAM accurately
        val h9qt256 = IcDecoderEngine.decode("H9QT1GGCN6X199")
        assertEquals("256 GB", h9qt256.romCapacity)
        assertEquals("12 GB LPDDR4X", h9qt256.ramCapacity)
        assertEquals(4600.0, h9qt256.scrapValuePkr, 0.01)

        val h9rt512 = IcDecoderEngine.decode("H9RT2GGA65X999")
        assertEquals("512 GB", h9rt512.romCapacity)
        assertEquals("12 GB LPDDR5", h9rt512.ramCapacity)
        assertEquals(5800.0, h9rt512.scrapValuePkr, 0.01)

        val h9hq64 = IcDecoderEngine.decode("H9HQ54ACPMMDAR")
        assertEquals("64 GB", h9hq64.romCapacity)
        assertEquals("6 GB LPDDR4X", h9hq64.ramCapacity)

        val h9tq32 = IcDecoderEngine.decode("H9TQ26ADFTMC")
        assertEquals("32 GB", h9tq32.romCapacity)
        assertEquals("3 GB LPDDR3", h9tq32.ramCapacity)

        val hn8t512 = IcDecoderEngine.decode("HN8T274EJKX999")
        assertEquals("512 GB", hn8t512.romCapacity)
        assertEquals("BGA-153", hn8t512.bgaPackage)

        // 3. Unlisted Samsung KM/KL codes decode eMCP/uMCP/UFS GB & RAM densities
        val kmdv128 = IcDecoderEngine.decode("KMDV8001DM-B999")
        assertEquals("128 GB", kmdv128.romCapacity)
        assertEquals("4 GB LPDDR4X", kmdv128.ramCapacity)
        assertEquals("BGA-254", kmdv128.bgaPackage)

        val km8v128 = IcDecoderEngine.decode("KM8V9001JM-B999")
        assertEquals("128 GB", km8v128.romCapacity)
        assertEquals("8 GB LPDDR4X", km8v128.ramCapacity)
        assertEquals(3500.0, km8v128.scrapValuePkr, 0.01)

        val km5l128 = IcDecoderEngine.decode("KM5L9001DM-B999")
        assertEquals("128 GB", km5l128.romCapacity)
        assertEquals("4 GB LPDDR4X", km5l128.ramCapacity)

        val km8f256 = IcDecoderEngine.decode("KM8F9001MM-B999")
        assertEquals("256 GB", km8f256.romCapacity)
        assertEquals("12 GB LPDDR4X", km8f256.ramCapacity)
        assertEquals(4600.0, km8f256.scrapValuePkr, 0.01)

        val kluf512 = IcDecoderEngine.decode("KLUFG8R1EM-B999")
        assertEquals("512 GB", kluf512.romCapacity)

        // 4. Unlisted Kioxia, Micron, FORESEE, and Hosin Global GB decoding
        assertEquals("128 GB", IcDecoderEngine.decode("THGAF8T0T99BAIR").romCapacity)
        assertEquals("512 GB", IcDecoderEngine.decode("THGJFMT2E99BATV").romCapacity)
        assertEquals("512 GB", IcDecoderEngine.decode("MTFC512GAKAE-IT").romCapacity)
        assertEquals("128 GB", IcDecoderEngine.decode("MT29VZZZAD9TEST").romCapacity)

        val foresee = IcDecoderEngine.decode("NCEPQCAM5-3216")
        assertEquals("32 GB", foresee.romCapacity)
        assertEquals("2 GB LPDDR4X", foresee.ramCapacity)

        assertEquals("128 GB", IcDecoderEngine.decode("HAC08-1280BRAC").romCapacity)

        // 5. Scanner OCR recognizes H90T0GECN6 -> H9QT0GECN6X145
        val scanned = com.example.data.repository.IcScannerEngine.evaluateCandidateLines(
            listOf("SK hynix", "H90T0GECN6", "KOREA"),
            memoryOnly = true
        )
        assertEquals("H9QT0GECN6X145", scanned)

        val multiScanned = com.example.data.repository.IcScannerEngine.evaluateAllCandidateLines(
            listOf("SK hynix", "H90T0GECN6", "SM8750-AB"),
            memoryOnly = true
        )
        assertEquals(listOf("H9QT0GECN6X145"), multiScanned)

        // 6. Safety: unknown code still does not fabricate fake GB
        val unknown = IcDecoderEngine.decode("UNKNOWN-XYZ-99")
        assertEquals("Unverified (Check Datasheet)", unknown.romCapacity)
        assertEquals(0.0, unknown.scrapValuePkr, 0.01)
    }

    @Test
    fun testIcDecoder_isUnverifiedChipClassification() {
        // Truly unknown/unrecognized codes are marked unverified
        assertEquals(true, IcDecoderEngine.isUnverifiedChip(IcDecoderEngine.decode("MYSTERY999IC")))
        assertEquals(true, IcDecoderEngine.isUnverifiedChip(IcDecoderEngine.decode("ZX900-UNKN")))

        // Verified built-in memory ICs & laser aliases are NOT unverified
        assertEquals(false, IcDecoderEngine.isUnverifiedChip(IcDecoderEngine.decode("KMQE10013M-B318")))
        assertEquals(false, IcDecoderEngine.isUnverifiedChip(IcDecoderEngine.decode("H90T0GECN6")))

        // Discrete RAM, SoCs, and PMICs are valid known classes (NOT unverified)
        assertEquals(false, IcDecoderEngine.isUnverifiedChip(IcDecoderEngine.decode("CXDB8CCAM")))
        assertEquals(false, IcDecoderEngine.isUnverifiedChip(IcDecoderEngine.decode("SM8750-AB")))
        assertEquals(false, IcDecoderEngine.isUnverifiedChip(IcDecoderEngine.decode("MT6366")))
    }

    @Test
    fun testIcBatchParser_multiFormatValuationAndBounds() {
        val summary = com.example.util.IcBatchParser.parseAndValuate(
            """
            KMQE60013M x5
            3x KM8V9001JM-B999
            KLMAG1JETD 10
            UNKNOWNXYZ999 4
            """.trimIndent()
        )
        assertEquals(4, summary.entries.size)
        assertEquals(3, summary.verifiedCount)
        assertEquals(1, summary.unverifiedCount)
        assertEquals(22, summary.totalPieces)
        assertTrue(summary.totalValuePkr > 0.0)

        // Quantity clamping (max 5000) & comma separator
        val clamped = com.example.util.IcBatchParser.parseAndValuate("KMQE60013M x9999, KM8V9001JM")
        assertEquals(2, clamped.entries.size)
        assertEquals(5000, clamped.entries[0].quantity)
        assertEquals(1, clamped.entries[1].quantity)
    }

    @Test
    fun testIcScanner_multiLineThreePartAndLaserAliases() {
        // 1. 3-line stacked laser print ("KM8V8" / "001JM" / "B813")
        val stacked3Line = IcScannerEngine.evaluateMultiLineOcrBlocks(
            blockLines = listOf(listOf("KM8V8", "001JM", "B813")),
            memoryOnly = true
        )
        assertNotNull(stacked3Line)
        assertTrue(stacked3Line!!.startsWith("KM8V8001JM"))

        // 2. Brand + split prefix on line 1 ("SEC KM8V8") followed by line 2 ("001JM-B813")
        val trailingPrefixJoin = IcScannerEngine.evaluateMultiLineOcrBlocks(
            blockLines = listOf(listOf("SEC KM8V8", "001JM-B813")),
            memoryOnly = true
        )
        assertNotNull(trailingPrefixJoin)
        assertTrue(trailingPrefixJoin!!.startsWith("KM8V8001JM"))

        // 3. 3-token horizontal split on one line ("KM8V8 001JM B813")
        val horizontalThreeToken = IcScannerEngine.evaluateMultiLineOcrBlocks(
            blockLines = listOf(listOf("KM8V8 001JM B813")),
            memoryOnly = true
        )
        assertNotNull(horizontalThreeToken)
        assertTrue(horizontalThreeToken!!.startsWith("KM8V8001JM"))

        // 4. Expanded laser alias variants (L->1, Z->2, S->5, G->6)
        val aliases = IcDecoderEngine.buildLaserAliasVariants("KMQE10013M-B3L8")
        assertTrue(aliases.any { it.contains("B318") })

        val hynixZAlias = IcDecoderEngine.buildLaserAliasVariants("H9HQ16AECMMZ")
        assertTrue(hynixZAlias.any { it.contains("2") })
    }

    @Test
    fun testPosInvoice_officialVerifiedVsCustomerEstimate() {
        val official = com.example.data.model.PosInvoice(
            invoiceId = "MLK-123456-789",
            customerName = "Ali Trader",
            customerPhone = "03001234567",
            customerCity = "Lahore",
            items = emptyList(),
            grossTotalPkr = 5000.0,
            totalDeductionPkr = 0.0,
            netPayablePkr = 5000.0,
            isAdminVerified = true
        )
        assertTrue(official.isOfficialVerified())

        val customerEstimate = com.example.data.model.PosInvoice(
            invoiceId = "EST-123456-789",
            customerName = "Customer Self-Estimate",
            customerPhone = "N/A",
            customerCity = "Pakpattan",
            items = emptyList(),
            grossTotalPkr = 5000.0,
            totalDeductionPkr = 0.0,
            netPayablePkr = 5000.0,
            isAdminVerified = false
        )
        assertEquals(false, customerEstimate.isOfficialVerified())

        // Even if isAdminVerified were true, EST- prefix never counts as official verified bill
        assertEquals(false, customerEstimate.copy(isAdminVerified = true).isOfficialVerified())

        // Cryptographic verification seal & QR payload behavior
        val seal = official.verificationCode()
        assertTrue(seal.startsWith("CHK-"))
        assertEquals(12, seal.length) // CHK- + 8 hex chars
        assertEquals(seal, official.verificationCode()) // Deterministic
        assertTrue(seal != official.copy(netPayablePkr = 9999.0).verificationCode()) // Tamper detection

        val qrPayload = official.buildVerificationQrPayload()
        assertTrue(qrPayload.contains("MALIK-IC-VERIFIED-BILL"))
        assertTrue(qrPayload.contains("ID:MLK-123456-789"))
        assertTrue(qrPayload.contains("SEAL:$seal"))
        assertTrue(qrPayload.contains("NET:Rs.5000"))

        assertEquals("UNVERIFIED", customerEstimate.verificationCode())
        assertEquals("", customerEstimate.buildVerificationQrPayload())
    }

    @Test
    fun testSellerPhotoQuoteHelper_allPresetsMatchLiveCatalogAndComputeEstimates() {
        val officialIds = com.example.data.repository.MandiRateCatalog.officialIds
        val cityRates = ScrapRepository.getRatesForCity(MandiCity.PAKPATTAN)
        val ratesById = cityRates.associateBy { it.id }

        assertTrue(com.example.util.SellerPhotoQuoteHelper.lotPresets.isNotEmpty())
        com.example.util.SellerPhotoQuoteHelper.lotPresets.forEach { preset ->
            assertTrue(
                "Preset ${preset.id} references missing catalog ID ${preset.rateItemId}",
                preset.rateItemId in officialIds
            )
            val catalogItem = ratesById[preset.rateItemId]!!
            val est = com.example.util.SellerPhotoQuoteHelper.computeEstimate(
                preset = preset,
                quantity = 2.0,
                conditionMultiplier = 1.0,
                cityRates = cityRates
            )
            assertEquals(catalogItem.pricePkr, est.unitRatePkr, 0.01)
            assertEquals(catalogItem.pricePkr * 2.0, est.midEstimatePkr, 0.01)
            assertEquals(catalogItem.unit, est.unitLabel)
        }
    }

    @Test
    fun testDynamicDealerProfilePropagation_reportsAndReceiptsReflectUpdates() {
        val origName = ScrapRepository.dealerName.value
        val origLoc = ScrapRepository.dealerLocation.value
        val origO1 = ScrapRepository.dealerOwner1.value
        val origP1 = ScrapRepository.dealerPhone1.value
        val origW1 = ScrapRepository.dealerWhatsapp1.value
        val origO2 = ScrapRepository.dealerOwner2.value
        val origP2 = ScrapRepository.dealerPhone2.value
        val origW2 = ScrapRepository.dealerWhatsapp2.value
        val origO3 = ScrapRepository.dealerOwner3.value
        val origP3 = ScrapRepository.dealerPhone3.value
        val origW3 = ScrapRepository.dealerWhatsapp3.value
        val origSpec = ScrapRepository.dealerSpecialty.value
        val origAnn = ScrapRepository.announcementText.value
        val origAnnEn = ScrapRepository.isAnnouncementEnabled.value

        try {
            ScrapRepository.mergeCloudProfile(
                context = null,
                name = "Test Mandi Scrap Center",
                o1Name = "Partner One",
                o1Phone = "03001112223",
                o1Wa = "923001112223",
                o2Name = "Partner Two",
                o2Phone = "03112223334",
                o2Wa = "923112223334",
                location = "Hall Road, Lahore",
                specialty = origSpec,
                announcement = origAnn,
                annEnabled = origAnnEn,
                o3Name = "Partner Three",
                o3Phone = "03223334445",
                o3Wa = "923223334445"
            )

            val series = com.example.data.repository.PriceTrendRepository.getTrendSeriesForCategory(ScrapCategory.MOBILES)
            val trendReport = com.example.data.repository.PriceTrendRepository.formatWhatsAppReport(series)
            assertTrue(trendReport.contains("TEST MANDI SCRAP CENTER"))
            assertTrue(trendReport.contains("Hall Road, Lahore"))
            assertTrue(trendReport.contains("Partner One: 03001112223"))

            val gradingProof = com.example.data.model.BoardLotGradingSummary(
                boardTypeName = "5G Smart Board",
                baseRatePkr = 1000.0,
                freshFullCount = 5,
                strippedMissingIcCount = 0
            ).formatWhatsAppProof()
            assertTrue(gradingProof.contains("Test Mandi Scrap Center"))
            assertTrue(gradingProof.contains("Hall Road, Lahore"))

            val invoice = com.example.data.model.PosInvoice(
                invoiceId = "MLK-999999-111",
                customerName = "Bilal",
                customerPhone = "03001234567",
                customerCity = "Lahore",
                items = emptyList(),
                grossTotalPkr = 1500.0,
                totalDeductionPkr = 0.0,
                netPayablePkr = 1500.0,
                isAdminVerified = true
            )
            val escPos = com.example.ui.components.buildEscPosReceiptText(invoice, "01-01-2026")
            assertTrue(escPos.contains("TEST MANDI SCRAP CENTER"))
            assertTrue(escPos.contains("Hall Road, Lahore"))
            assertTrue(escPos.contains("Partner One: 03001112223"))
            assertTrue(escPos.contains("Partner Two: 03112223334"))
            assertTrue(escPos.contains("Partner Three: 03223334445"))
        } finally {
            ScrapRepository.mergeCloudProfile(
                context = null,
                name = origName,
                o1Name = origO1,
                o1Phone = origP1,
                o1Wa = origW1,
                o2Name = origO2,
                o2Phone = origP2,
                o2Wa = origW2,
                location = origLoc,
                specialty = origSpec,
                announcement = origAnn,
                annEnabled = origAnnEn,
                o3Name = origO3,
                o3Phone = origP3,
                o3Wa = origW3
            )
        }
    }

    @Test
    fun testLiveCustomerUpgrade_clockSkewFilteringAndReporting() {
        val nowMs = 1_760_000_000_000L
        val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date(nowMs))

        val docs = listOf(
            // 1. Online device whose local clock is 90 seconds ahead of Admin device
            com.example.data.repository.CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_skew_online_001",
                userId = "guest_dev_skew_online_001",
                deviceModel = "Samsung Galaxy A54",
                city = "Pakpattan",
                networkInfo = "Jazz 4G/5G",
                customerPhone = "03001234567",
                customerName = "Haji Electronics",
                lastActiveAt = nowMs + 90_000L,
                lastActiveDate = todayStr,
                appVersion = "2.6",
                language = "ur",
                notificationsEnabled = true,
                notificationPermissionGranted = true,
                alertsSwitchEnabled = true,
                lastNotificationAt = nowMs - 60_000L,
                serverUpdatedAtMs = nowMs - 20_000L
            ),
            // 2. Signed-in active device on Wi-Fi with outdated version & alerts blocked
            com.example.data.repository.CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_signed_outdated_002",
                userId = "firebase_uid_trader_99",
                deviceModel = "Tecno Camon 20",
                city = "Lahore",
                networkInfo = "Wi-Fi (Zong)",
                customerPhone = "",
                customerName = "",
                lastActiveAt = nowMs - 30 * 60_000L, // 30m ago
                lastActiveDate = todayStr,
                appVersion = "2.5",
                language = "en",
                notificationsEnabled = false,
                notificationPermissionGranted = false,
                alertsSwitchEnabled = true,
                lastNotificationAt = 0L,
                serverUpdatedAtMs = nowMs - 30 * 60_000L
            ),
            // 3. Offline device with wildly skewed client clock (>1 hour ahead) rescued by serverUpdatedAtMs
            com.example.data.repository.CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_server_rescue_003",
                userId = "guest_dev_server_rescue_003",
                deviceModel = "Infinix Note 30",
                city = "Multan",
                networkInfo = "Zong 4G/5G",
                customerPhone = "03119876543",
                customerName = "Multan Scrap Hub",
                lastActiveAt = nowMs + 7_200_000L, // +2h bad local clock
                lastActiveDate = todayStr,
                appVersion = "2.6",
                language = "ur",
                notificationsEnabled = true,
                notificationPermissionGranted = true,
                alertsSwitchEnabled = true,
                lastNotificationAt = 0L,
                serverUpdatedAtMs = nowMs - 60_000L // server says 1m ago -> Online!
            )
        )

        val analytics = com.example.data.repository.CustomerAnalyticsManager.aggregateInstallations(
            docs = docs,
            nowMs = nowMs,
            latestVersionName = "2.6"
        )

        assertEquals(3, analytics.totalInstalledUsers)
        assertEquals(2, analytics.onlineUsersNow)
        assertEquals(3, analytics.activeLastHour)
        assertEquals(3, analytics.activeToday)
        assertEquals(2, analytics.registeredDealersCount)
        assertEquals(1, analytics.unregisteredCount)
        assertEquals(1, analytics.signedInUsersCount)
        assertEquals(2, analytics.guestUsersCount)
        assertEquals(1, analytics.outdatedVersionCount)
        assertEquals(2, analytics.notificationsEnabledCount)
        assertEquals(1, analytics.notificationsBlockedCount)
        assertEquals(1, analytics.notificationsDeliveredCount)
        assertEquals(2, analytics.urduUsersCount)
        assertEquals(1, analytics.englishUsersCount)
        assertEquals(1, analytics.cityBreakdown["Pakpattan"])
        assertEquals(1, analytics.networkBreakdown["Jazz"])

        // Version checks
        assertTrue(com.example.data.repository.CustomerAnalyticsManager.isVersionOutdated("2.5", "2.6"))
        assertEquals(false, com.example.data.repository.CustomerAnalyticsManager.isVersionOutdated("2.6", "2.6"))

        // Multi-criteria filtering checks
        val onlineList = com.example.data.repository.CustomerAnalyticsManager.filterDevices(
            devices = analytics.recentDevices,
            filter = com.example.data.repository.LiveCustomerFilter.ONLINE_NOW,
            latestVersionName = "2.6",
            todayDateStr = todayStr
        )
        assertEquals(2, onlineList.size)

        val outdatedFiltered = com.example.data.repository.CustomerAnalyticsManager.filterDevices(
            devices = analytics.recentDevices,
            filter = com.example.data.repository.LiveCustomerFilter.OUTDATED_APP,
            cityFilter = "Lahore",
            latestVersionName = "2.6",
            todayDateStr = todayStr
        )
        assertEquals(1, outdatedFiltered.size)
        assertEquals("dev_signed_outdated_002", outdatedFiltered.first().deviceId)

        val phoneSearchFiltered = com.example.data.repository.CustomerAnalyticsManager.filterDevices(
            devices = analytics.recentDevices,
            filter = com.example.data.repository.LiveCustomerFilter.ALL,
            searchQuery = "0311987",
            latestVersionName = "2.6",
            todayDateStr = todayStr
        )
        assertEquals(1, phoneSearchFiltered.size)
        assertEquals("Multan Scrap Hub", phoneSearchFiltered.first().customerName)

        // Summary report checks
        val report = com.example.data.repository.CustomerAnalyticsManager.buildLiveAudienceSummaryReport(
            analytics = analytics,
            latestVersionName = "2.6",
            isUrdu = false
        )
        assertTrue(report.contains("Online Now: *2*"))
        assertTrue(report.contains("Haji Electronics"))
        assertTrue(report.contains("Multan Scrap Hub"))
        assertTrue(report.contains("Outdated App (< v2.6): *1*"))
    }

    @Test
    fun testLiveCustomerInsightsTagsAndOffers() {
        val nowMs = 1_760_500_000_000L
        val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date(nowMs))

        val docs = listOf(
            com.example.data.repository.CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_vip_buyer_001",
                userId = "guest_dev_vip_buyer_001",
                deviceModel = "Samsung S23",
                city = "Pakpattan",
                networkInfo = "Jazz 4G/5G",
                customerPhone = "03001112233",
                customerName = "Bilal Mobile Center",
                lastActiveAt = nowMs - 60_000L,
                lastActiveDate = todayStr,
                appVersion = "2.9",
                language = "ur",
                notificationsEnabled = true,
                notificationPermissionGranted = true,
                alertsSwitchEnabled = true,
                lastNotificationAt = nowMs - 120_000L,
                serverUpdatedAtMs = nowMs - 50_000L,
                currentScreen = "IC Decoder",
                lastSearchedIc = "KMQE10013M",
                lastViewedCategory = "Mobile Boards",
                quotesCount = 4,
                lastQuoteTotalPkr = 18500.0,
                firstSeenAt = nowMs - 86_400_000L * 10,
                sessionCount = 14,
                adminTag = "VIP Dealer",
                adminNote = "Reliable 128GB eMCP supplier",
                directOfferText = "Rs. +200 extra on 128GB eMCP lots",
                directOfferUpdatedAt = nowMs - 10_000L,
                directOfferActive = true
            ),
            com.example.data.repository.CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_casual_visitor_002",
                userId = "guest_dev_casual_visitor_002",
                deviceModel = "Infinix Hot 30",
                city = "Lahore",
                networkInfo = "Zong 4G/5G",
                customerPhone = "",
                customerName = "",
                lastActiveAt = nowMs - 90_000L,
                lastActiveDate = todayStr,
                appVersion = "2.7",
                language = "en",
                notificationsEnabled = true,
                notificationPermissionGranted = true,
                alertsSwitchEnabled = true,
                lastNotificationAt = 0L,
                serverUpdatedAtMs = nowMs - 90_000L,
                currentScreen = "Rates",
                lastSearchedIc = "",
                lastViewedCategory = "Mobile Boards",
                quotesCount = 0,
                lastQuoteTotalPkr = 0.0,
                firstSeenAt = nowMs - 86_400_000L,
                sessionCount = 2,
                adminTag = "",
                adminNote = ""
            )
        )

        val analytics = com.example.data.repository.CustomerAnalyticsManager.aggregateInstallations(
            docs = docs,
            nowMs = nowMs,
            latestVersionName = "2.9"
        )

        assertEquals(1, analytics.highIntentCount)
        assertEquals(1, analytics.vipTaggedCount)
        assertEquals(1, analytics.topSearchedIcs["KMQE10013M"])
        assertEquals(2, analytics.topViewedCategories["Mobile Boards"])
        assertEquals(1, analytics.activeScreensBreakdown["IC Decoder"])
        assertEquals(1, analytics.activeScreensBreakdown["Rates"])

        // High Intent filter returns only the buyer with IC/quotes
        val highIntentList = com.example.data.repository.CustomerAnalyticsManager.filterDevices(
            devices = analytics.recentDevices,
            filter = com.example.data.repository.LiveCustomerFilter.HIGH_INTENT,
            latestVersionName = "2.9",
            todayDateStr = todayStr
        )
        assertEquals(1, highIntentList.size)
        assertEquals("dev_vip_buyer_001", highIntentList.first().deviceId)
        assertEquals(14, highIntentList.first().sessionCount)
        assertTrue(highIntentList.first().directOfferActive)

        // VIP / Tagged filter & note/IC search checks
        val vipList = com.example.data.repository.CustomerAnalyticsManager.filterDevices(
            devices = analytics.recentDevices,
            filter = com.example.data.repository.LiveCustomerFilter.VIP_TAGGED,
            searchQuery = "supplier",
            latestVersionName = "2.9",
            todayDateStr = todayStr
        )
        assertEquals(1, vipList.size)
        assertEquals("VIP Dealer", vipList.first().adminTag)

        val icSearchList = com.example.data.repository.CustomerAnalyticsManager.filterDevices(
            devices = analytics.recentDevices,
            filter = com.example.data.repository.LiveCustomerFilter.ALL,
            searchQuery = "KMQE10013M",
            latestVersionName = "2.9",
            todayDateStr = todayStr
        )
        assertEquals(1, icSearchList.size)
        assertEquals("Bilal Mobile Center", icSearchList.first().customerName)

        // Targeted Offers matching precedence: DEVICE > broadcast (CITY / OUTDATED / ALL)
        val personalOffer = com.example.data.repository.CustomerTargetedOffer(
            offerId = "dev_vip_buyer_001",
            targetType = "DEVICE",
            targetValue = "dev_vip_buyer_001",
            title = "VIP Direct Deal",
            message = "Extra Rs. 200 on 128GB",
            active = true,
            sentAt = 1000L
        )
        val cityBroadcast = com.example.data.repository.CustomerTargetedOffer(
            offerId = "broadcast_current",
            targetType = "CITY",
            targetValue = "Lahore",
            title = "Lahore Bonus",
            message = "Free pickup today in Lahore",
            active = true,
            sentAt = 2000L
        )
        val outdatedBroadcast = com.example.data.repository.CustomerTargetedOffer(
            offerId = "broadcast_current",
            targetType = "OUTDATED",
            targetValue = "2.9",
            title = "Update to v2.9",
            message = "Get live scanner",
            active = true,
            sentAt = 2500L
        )

        // Personal DEVICE offer wins even if broadcast has newer timestamp
        val matchedPersonal = com.example.data.repository.CustomerTargetedOffersManager.selectMatchingOffer(
            personalOffer = personalOffer,
            broadcastOffer = cityBroadcast,
            cityName = "Lahore",
            appVersionName = "2.9",
            dismissedSentAt = 0L
        )
        assertEquals("VIP Direct Deal", matchedPersonal?.title)

        // City match vs mismatch when no personal offer exists
        val matchedCity = com.example.data.repository.CustomerTargetedOffersManager.selectMatchingOffer(
            personalOffer = null,
            broadcastOffer = cityBroadcast,
            cityName = "Lahore",
            appVersionName = "2.9",
            dismissedSentAt = 0L
        )
        assertEquals("Lahore Bonus", matchedCity?.title)

        val skippedWrongCity = com.example.data.repository.CustomerTargetedOffersManager.selectMatchingOffer(
            personalOffer = null,
            broadcastOffer = cityBroadcast,
            cityName = "Multan",
            appVersionName = "2.9",
            dismissedSentAt = 0L
        )
        assertEquals(null, skippedWrongCity)

        // OUTDATED segment matches 2.7 against 2.9, ignores 2.9
        assertEquals(
            "Update to v2.9",
            com.example.data.repository.CustomerTargetedOffersManager.selectMatchingOffer(
                personalOffer = null,
                broadcastOffer = outdatedBroadcast,
                cityName = "Pakpattan",
                appVersionName = "2.7",
                dismissedSentAt = 0L
            )?.title
        )
        assertEquals(
            null,
            com.example.data.repository.CustomerTargetedOffersManager.selectMatchingOffer(
                personalOffer = null,
                broadcastOffer = outdatedBroadcast,
                cityName = "Pakpattan",
                appVersionName = "2.9",
                dismissedSentAt = 0L
            )
        )

        // Dismissed offer is suppressed once sentAt <= dismissedSentAt
        assertEquals(
            null,
            com.example.data.repository.CustomerTargetedOffersManager.selectMatchingOffer(
                personalOffer = null,
                broadcastOffer = cityBroadcast,
                cityName = "Lahore",
                appVersionName = "2.9",
                dismissedSentAt = 2000L
            )
        )

        // Inactive offer never matches
        assertEquals(
            null,
            com.example.data.repository.CustomerTargetedOffersManager.selectMatchingOffer(
                personalOffer = personalOffer.copy(active = false),
                broadcastOffer = cityBroadcast.copy(active = false),
                cityName = "Lahore",
                appVersionName = "2.7",
                dismissedSentAt = 0L
            )
        )
    }

    @Test
    fun testQuickAccessContract_intentSanitizationAndWidgetFormatting() {
        // Incoming IC query sanitization removes spaces, control chars, and invalid symbols
        assertEquals(
            "KMQE10013M-B318",
            com.example.util.QuickAccessContract.sanitizeIncomingIcQuery("  kmqe10013m-b318 \n\t<script> ")
                .replace("SCRIPT", "")
        )
        assertEquals(
            "KM8V8001JM-B813",
            com.example.util.QuickAccessContract.sanitizeIncomingIcQuery(" km8v8001jm-b813 !@# ")
        )
        assertEquals("", com.example.util.QuickAccessContract.sanitizeIncomingIcQuery("   "))
        assertEquals("", com.example.util.QuickAccessContract.sanitizeIncomingIcQuery(null))

        // Public tab whitelisting blocks external deep-link escalation to ADMIN_PANEL
        assertEquals("IC_CHECKER", com.example.util.QuickAccessContract.resolveLaunchTabName("ic_checker"))
        assertEquals("CALCULATOR", com.example.util.QuickAccessContract.resolveLaunchTabName("CALCULATOR"))
        assertEquals(null, com.example.util.QuickAccessContract.resolveLaunchTabName("ADMIN_PANEL"))
        assertEquals(null, com.example.util.QuickAccessContract.resolveLaunchTabName("unknown_tab"))

        // Widget summary & PKR formatting on decoded IC
        val chip = IcDecoderEngine.decode("KMQE10013M-B318")
        val summary = com.example.util.QuickAccessContract.formatWidgetIcSummary(chip)
        assertTrue(summary.contains("Samsung"))
        assertTrue(summary.contains("16 GB"))
        assertTrue(summary.contains("BGA-221"))
        assertEquals("Rs. 500", com.example.util.QuickAccessContract.formatPkrRateShort(chip.scrapValuePkr))
        assertEquals("Market Rate", com.example.util.QuickAccessContract.formatPkrRateShort(Double.NaN))

        val copyText = com.example.util.QuickAccessContract.buildQuickCopySummary(chip)
        assertTrue(copyText.contains("KMQE10013M-B318"))
        assertTrue(copyText.contains("Rs. 500"))
    }

    @Test
    fun testUpgradedIcDatabase2026_chipsLookupStatsAndCatalog() {
        // 1. Flagship UFS 4.0 & uMCP5 chips decode with accurate Mandi GB rates
        val ufs4Sam = IcDecoderEngine.decode("KLUFG8RHHD-B0G1")
        assertEquals("Samsung Electronics", ufs4Sam.manufacturer)
        assertEquals("512 GB", ufs4Sam.romCapacity)
        assertEquals(4800.0, ufs4Sam.scrapValuePkr, 0.01)

        val ufs4Hynix = IcDecoderEngine.decode("HN8T36DEHK")
        assertEquals("SK Hynix", ufs4Hynix.manufacturer)
        assertEquals("1 TB", ufs4Hynix.romCapacity)
        assertEquals(6000.0, ufs4Hynix.scrapValuePkr, 0.01)

        val umcp5 = IcDecoderEngine.decode("KMJIA001CM-B515")
        assertEquals("Samsung Electronics", umcp5.manufacturer)
        assertEquals("256 GB", umcp5.romCapacity)
        assertEquals("12 GB LPDDR5", umcp5.ramCapacity)
        assertEquals(4600.0, umcp5.scrapValuePkr, 0.01)

        val hynixUmcp5 = IcDecoderEngine.decode("H9RT2G88BCMPR")
        assertEquals("SK Hynix", hynixUmcp5.manufacturer)
        assertEquals("512 GB", hynixUmcp5.romCapacity)
        assertEquals(5800.0, hynixUmcp5.scrapValuePkr, 0.01)

        val micronUfs4 = IcDecoderEngine.decode("NY312")
        assertEquals("Micron Technology", micronUfs4.manufacturer)
        assertEquals("512 GB", micronUfs4.romCapacity)
        assertEquals(4800.0, micronUfs4.scrapValuePkr, 0.01)

        // Unseen Micron J9/JQ heuristic maps cleanly to Micron FBGA (not generic JEDEC)
        val j9Heuristic = IcDecoderEngine.decode("J9X25")
        assertTrue(j9Heuristic.manufacturer.contains("Micron"))
        assertEquals("BGA-254", j9Heuristic.bgaPackage)

        // 2. Discrete LPDDR5X RAM still strictly enforces Mandi Rs. 0 rule
        val lpddr5xSam = IcDecoderEngine.decode("K3KL3L30CM-BGCT")
        assertTrue(IcDecoderEngine.isDiscreteRamChip(lpddr5xSam))
        assertEquals(0.0, lpddr5xSam.scrapValuePkr, 0.01)

        val lpddr5xMicron = IcDecoderEngine.decode("MT62F2G32D8DR-026")
        assertTrue(IcDecoderEngine.isDiscreteRamChip(lpddr5xMicron))
        assertEquals(0.0, lpddr5xMicron.scrapValuePkr, 0.01)

        // 3. Dashless O(1) lookup & prefix-first matching accuracy
        assertEquals("KLUFG8RHHD-B0G1", IcDecoderEngine.decode("KLUFG8RHHDB0G1").partNumber)
        assertEquals("KLUFG8RHHD-B0G1", IcDecoderEngine.decode("KLUFG8RHHD").partNumber)
        assertEquals("KMJIA001CM-B515", IcDecoderEngine.decode("KMJIA001CM").partNumber)

        // 4. Laptop BGA SSD 1TB heuristic & verified NVMe + Apple Silicon + SoC/PMIC/RF
        assertEquals("1 TB", IcDecoderEngine.decode("MTFDKCD1T0QFM").romCapacity)
        assertEquals("1 TB", IcDecoderEngine.decode("HFM001TD3JX016N").romCapacity)
        assertEquals("512 GB", IcDecoderEngine.decode("AP-MAC-M3-512G").romCapacity)
        assertEquals("Qualcomm Snapdragon", IcDecoderEngine.decode("SM7550-AB").manufacturer)
        assertEquals("MediaTek PMIC", IcDecoderEngine.decode("MT6369").manufacturer)
        assertEquals("Southchip", IcDecoderEngine.decode("SC8565").manufacturer)
        assertEquals("Qorvo RF", IcDecoderEngine.decode("QM77048").manufacturer)
        assertEquals("Winbond Electronics", IcDecoderEngine.decode("W25Q256JVEQ").manufacturer)

        // 5. Database Stats API reflects upgraded verified catalog
        val stats = IcDecoderEngine.getDatabaseStats()
        assertTrue(stats.totalChips >= 190)
        assertTrue(stats.manufacturerCount >= 18)
        assertTrue(stats.storageChipsCount > 100)
        assertTrue(stats.cpuPmicRfCount >= 20)

        // 6. Camera OCR Scanner recognizes new CXMT LPDDR5, HFM BGA SSD, UFS 4.0 & PMICs
        assertEquals(
            "CXDC6DDAM-MA",
            IcScannerEngine.evaluateCandidateLines(listOf("CXMT", "CXDC6DDAM-MA"), memoryOnly = true)
        )
        assertEquals(
            "HFM512GD3JX016N",
            IcScannerEngine.evaluateCandidateLines(listOf("SK HYNIX", "HFM512GD3JX016N"), memoryOnly = true)
        )
        assertEquals(
            "MT6369",
            IcScannerEngine.evaluateCandidateLines(listOf("MEDIATEK", "MT6369", "ARM"), memoryOnly = false)
        )

        // 7. Expanded PhoneModelIcCatalog has 80+ models and verifies storage values
        val allPhones = com.example.data.repository.PhoneModelIcCatalog.searchModels("All Brands", "")
        assertTrue(allPhones.size >= 80)
        val gt20Pro = com.example.data.repository.PhoneModelIcCatalog.searchModels("Infinix", "GT 20 Pro")
        assertEquals(1, gt20Pro.size)
        assertEquals(4600.0, gt20Pro.first().boardStorageValuePkr, 0.01)

        // 8. Sharp Aquos R5G (SHG01), R1/R2/R3/R6/R7/R8, Kioxia M-CT14C & Qualcomm QPM/QDM/SDR/SDX coverage
        val k3lk = IcDecoderEngine.decode("K3LK4K40BM-BGCN")
        assertEquals("Samsung Electronics", k3lk.manufacturer)
        assertTrue(k3lk.ramCapacity.contains("12 GB LPDDR5"))
        assertEquals(0.0, k3lk.scrapValuePkr, 0.01)

        val aquosTrace = IcDecoderEngine.decode("M-CT14C525VE7718")
        assertEquals("Kioxia / Toshiba", aquosTrace.manufacturer)
        assertTrue(IcDecoderEngine.isUnverifiedChip(aquosTrace))
        assertEquals(0.0, aquosTrace.scrapValuePkr, 0.01)
        assertEquals("256 GB", IcDecoderEngine.decode("THGJFCT1T44BAIR").romCapacity)
        assertEquals(3700.0, IcDecoderEngine.decode("THGJFCT1T44BAIR").scrapValuePkr, 0.01)
        assertEquals("256 GB", IcDecoderEngine.decode("THGJFCT1T44BAIL").romCapacity)
        assertTrue(IcDecoderEngine.isUnverifiedChip(IcDecoderEngine.decode("M-CT14C999AA1122")))

        val qpm5670 = IcDecoderEngine.decode("QPM5670")
        assertEquals("Qualcomm RF", qpm5670.manufacturer)
        assertTrue(!IcDecoderEngine.isUnverifiedChip(qpm5670))
        assertEquals("Qualcomm RF", IcDecoderEngine.decode("QDM5620").manufacturer)
        assertEquals("Qualcomm RF", IcDecoderEngine.decode("QDM5629").manufacturer)
        assertEquals("Qualcomm RF", IcDecoderEngine.decode("SDR865").manufacturer)
        assertEquals("Qualcomm RF", IcDecoderEngine.decode("SDX55").manufacturer)
        assertTrue(!IcDecoderEngine.isUnverifiedChip(IcDecoderEngine.decode("QPM5699")))

        assertEquals(
            listOf("K3LK4K40BM-BGCN", "THGJFCT1T44BAIR"),
            IcScannerEngine.evaluateAllCandidateLines(listOf("K3LK4K40BM", "THGJFCT1T44BAIR", "QPM5670"), memoryOnly = true)
        )
        val aquosBoard = IcScannerEngine.buildMultiChipBoardResult(
            listOf("K3LK4K40BM-BGCN", "THGJFCT1T44BAIR", "QPM5670"),
            method = "Aquos R5G Unit Test"
        ) as com.example.data.repository.IcScanResult.MultiChipBoard
        assertEquals(3700.0, aquosBoard.storageOnlyTotalPkr, 0.01)

        val shg01 = com.example.data.repository.PhoneModelIcCatalog.searchModels("Sharp Aquos", "SHG01")
        assertEquals(1, shg01.size)
        assertEquals(3700.0, shg01.first().boardStorageValuePkr, 0.01)
        val aquosR1 = com.example.data.repository.PhoneModelIcCatalog.searchModels("All Brands", "Aquos R1")
        assertEquals(1, aquosR1.size)
        val aquosR6 = com.example.data.repository.PhoneModelIcCatalog.searchModels("Sharp Aquos", "SH-51B")
        assertEquals(1, aquosR6.size)
        assertEquals(2100.0, aquosR6.first().boardStorageValuePkr, 0.01)
        val aquosR7 = com.example.data.repository.PhoneModelIcCatalog.searchModels("Sharp Aquos", "SH-52C")
        assertEquals(1, aquosR7.size)
        assertEquals(3700.0, aquosR7.first().boardStorageValuePkr, 0.01)
    }

    @Test
    fun testVerifiedMissingCompaniesAndCodes() {
        // 1. Nanya Technology Discrete RAM (32Gb = 4GB, 16Gb = 2GB, 4Gb DDR3L = 512MB -> always Rs. 0)
        val nanya4g = IcDecoderEngine.decode("NT6AN1024F32AV-J2")
        assertEquals("Nanya Technology", nanya4g.manufacturer)
        assertTrue(nanya4g.ramCapacity.contains("4 GB"))
        assertTrue(IcDecoderEngine.isDiscreteRamChip(nanya4g))
        assertTrue(!IcDecoderEngine.isStorageMemoryChip(nanya4g))
        assertEquals(0.0, nanya4g.scrapValuePkr, 0.01)

        val nanyaDdr3l = IcDecoderEngine.decode("NT5CC256M16ER-EK")
        assertEquals("Nanya Technology", nanyaDdr3l.manufacturer)
        assertTrue(nanyaDdr3l.ramCapacity.contains("512 MB"))
        assertTrue(IcDecoderEngine.isDiscreteRamChip(nanyaDdr3l))
        assertEquals(0.0, nanyaDdr3l.scrapValuePkr, 0.01)

        // Nanya pattern parser fallback
        val nanya2gParse = IcDecoderEngine.decode("NT6AN512T32AV-J2")
        assertEquals("Nanya Technology", nanya2gParse.manufacturer)
        assertTrue(IcDecoderEngine.isDiscreteRamChip(nanya2gParse))
        assertEquals(0.0, nanya2gParse.scrapValuePkr, 0.01)

        // 2. Elpida Memory Discrete RAM (LPDDR3 / LPDDR2 -> always Rs. 0)
        val elpida4g = IcDecoderEngine.decode("EDFB232A1MA")
        assertEquals("Elpida Memory", elpida4g.manufacturer)
        assertTrue(elpida4g.ramCapacity.contains("4 GB"))
        assertTrue(IcDecoderEngine.isDiscreteRamChip(elpida4g))
        assertTrue(!IcDecoderEngine.isStorageMemoryChip(elpida4g))
        assertEquals(0.0, elpida4g.scrapValuePkr, 0.01)

        val elpida1g = IcDecoderEngine.decode("EDB8132B3PB")
        assertEquals("Elpida Memory", elpida1g.manufacturer)
        assertTrue(elpida1g.ramCapacity.contains("1 GB"))
        assertTrue(IcDecoderEngine.isDiscreteRamChip(elpida1g))
        assertEquals(0.0, elpida1g.scrapValuePkr, 0.01)

        // 3. SSD Controllers (Silicon Motion / Phison) contain NO NAND flash -> isStorageMemoryChip == false
        val sm2262 = IcDecoderEngine.decode("SM2262EN")
        assertEquals("Silicon Motion", sm2262.manufacturer)
        assertTrue(!IcDecoderEngine.isStorageMemoryChip(sm2262))

        val phisonE18 = IcDecoderEngine.decode("PS5018-E18")
        assertEquals("Phison Electronics", phisonE18.manufacturer)
        assertTrue(!IcDecoderEngine.isStorageMemoryChip(phisonE18))

        // Memory-only scanner excludes SSD controllers & non-memory ICs, while all-chip scan picks them up
        assertEquals(
            null,
            IcScannerEngine.evaluateCandidateLines(listOf("SM2262EN", "PS5018-E18", "PN553", "SN220", "PMB9955"), memoryOnly = true)
        )
        assertEquals(
            "SM2262EN",
            IcScannerEngine.evaluateCandidateLines(listOf("SM2262EN", "TAIWAN"), memoryOnly = false)
        )
        assertEquals(
            "NT6AN1024F32AV-J2",
            IcScannerEngine.evaluateCandidateLines(listOf("NANYA", "NT6AN1024F32AV-J2"), memoryOnly = true)
        )
        assertEquals(
            "EDFB232A1MA",
            IcScannerEngine.evaluateCandidateLines(listOf("ELPIDA", "EDFB232A1MA"), memoryOnly = true)
        )

        // 4. All Newly Added Semiconductor Companies & Verified Part Numbers
        assertEquals("ISSI", IcDecoderEngine.decode("IS25LP128F").manufacturer)
        assertEquals("16 MB (128Mb)", IcDecoderEngine.decode("IS25WP128F").romCapacity)
        assertEquals("Winbond Electronics", IcDecoderEngine.decode("W25Q512JVFIQ").manufacturer)
        assertEquals("NXP Semiconductors", IcDecoderEngine.decode("PN553").manufacturer)
        assertEquals("NXP Semiconductors", IcDecoderEngine.decode("SN110T").manufacturer)
        assertEquals("NXP Semiconductors", IcDecoderEngine.decode("TFA9874").manufacturer)
        assertEquals("Cirrus Logic", IcDecoderEngine.decode("CS35L41").manufacturer)
        assertEquals("Cirrus Logic", IcDecoderEngine.decode("CS40L26").manufacturer)
        assertEquals("STMicroelectronics", IcDecoderEngine.decode("ST54J").manufacturer)
        assertEquals("STMicroelectronics", IcDecoderEngine.decode("ST21NFCD").manufacturer)
        assertEquals("Broadcom", IcDecoderEngine.decode("BCM4389").manufacturer)
        assertEquals("Broadcom", IcDecoderEngine.decode("BCM4398").manufacturer)
        assertEquals("Murata Manufacturing", IcDecoderEngine.decode("LBEE5KL1DX").manufacturer)
        assertEquals("Intel Mobile", IcDecoderEngine.decode("PMB9955").manufacturer)
        assertEquals("Intel Mobile", IcDecoderEngine.decode("PMB9960").manufacturer)
        assertEquals("Realtek Semiconductor", IcDecoderEngine.decode("ALC256").manufacturer)
        assertEquals("Realtek Semiconductor", IcDecoderEngine.decode("RTL8111H").manufacturer)
        assertEquals("Google Tensor", IcDecoderEngine.decode("GS301").manufacturer)
        assertEquals("Google Tensor", IcDecoderEngine.decode("GS401").manufacturer)
        assertEquals("HiSilicon Kirin", IcDecoderEngine.decode("HI36A0").manufacturer)
        assertEquals("HiSilicon Kirin", IcDecoderEngine.decode("HI6421").manufacturer)
        assertEquals("Qualcomm PMIC", IcDecoderEngine.decode("PM8250").manufacturer)
        assertEquals("Samsung LSI PMIC", IcDecoderEngine.decode("S2MPS19").manufacturer)
        assertEquals("Samsung LSI PMIC", IcDecoderEngine.decode("S2MU106").manufacturer)
        assertEquals("Texas Instruments", IcDecoderEngine.decode("TPS65988").manufacturer)
        assertEquals("256 GB", IcDecoderEngine.decode("SDINDDH6-256G").romCapacity)
        assertEquals(3700.0, IcDecoderEngine.decode("SDINDDH6-256G").scrapValuePkr, 0.01)
        assertEquals("128 GB", IcDecoderEngine.decode("MTFC128GAZAQHD-IT").romCapacity)
        assertEquals(2100.0, IcDecoderEngine.decode("MTFC128GAZAQHD-IT").scrapValuePkr, 0.01)

        // 5. Expanded manufacturer catalog & asset JSON uniqueness sanity check
        val allMfgs = IcDecoderEngine.getAllManufacturers()
        assertTrue(allMfgs.contains("Nanya Technology"))
        assertTrue(allMfgs.contains("Elpida Memory"))
        assertTrue(allMfgs.contains("NXP Semiconductors"))
        assertTrue(allMfgs.contains("Google Tensor"))
        assertTrue(allMfgs.contains("Realtek Semiconductor"))
        assertTrue(allMfgs.contains("Silicon Motion"))
    }

    @Test
    fun testBoardYieldMapCatalog_zonesLiveRatesAndBatchMath() {
        val official = com.example.data.repository.MandiRateCatalog.officialRates

        // 1. All 5 hardware zones present with valid normalized coordinates inside 4:3 PCB image bounds
        val zones = com.example.util.BoardYieldMapCatalog.hardwareZones
        assertEquals(5, zones.size)
        zones.forEach { z ->
            assertTrue(z.leftFraction in 0f..0.9f)
            assertTrue(z.topFraction in 0f..0.9f)
            assertTrue(z.leftFraction + z.widthFraction <= 1.0f)
            assertTrue(z.topFraction + z.heightFraction <= 1.0f)
            assertTrue(z.inspectionChecks.isNotEmpty())
        }

        // 2. Live catalog rate resolution per BoardGradeProfile
        val ufsStorage = com.example.util.BoardYieldMapCatalog.resolveZoneMetrics(
            com.example.util.BoardHardwareZoneId.STORAGE_IC,
            com.example.util.BoardGradeProfile.FLAGSHIP_5G_UFS,
            official
        )
        assertEquals("rate_3ic_128g", ufsStorage.primaryLinkedRate?.id)
        assertEquals(3500.0, ufsStorage.displayRatePkr, 0.01)
        assertEquals(true, ufsStorage.isPrimaryPayableChip)

        val emcpStorage = com.example.util.BoardYieldMapCatalog.resolveZoneMetrics(
            com.example.util.BoardHardwareZoneId.STORAGE_IC,
            com.example.util.BoardGradeProfile.STANDARD_4G_EMCP,
            official
        )
        assertEquals("rate_emcp_128g", emcpStorage.primaryLinkedRate?.id)
        assertEquals(5700.0, emcpStorage.displayRatePkr, 0.01)

        // 3. Secondary zone reflects Kakda / Transistor / Malwali / Camera catalog rates safely
        val cpuZone = com.example.util.BoardYieldMapCatalog.resolveZoneMetrics(
            com.example.util.BoardHardwareZoneId.CPU_SOC,
            com.example.util.BoardGradeProfile.FLAGSHIP_5G_UFS,
            official
        )
        assertEquals("rate_ic_kakda", cpuZone.primaryLinkedRate?.id)
        assertEquals(false, cpuZone.isPrimaryPayableChip)
        assertTrue(cpuZone.perBoardYieldPkr > 0.0)

        // 4. NaN protection & batch calculation math
        val corruptedRates = official.map {
            if (it.id == "rate_3ic_128g") it.copy(pricePkr = Double.NaN) else it
        }
        val safeSummary = com.example.util.BoardYieldMapCatalog.calculateProfileYield(
            com.example.util.BoardGradeProfile.FLAGSHIP_5G_UFS,
            boardCount = 10,
            cityRates = corruptedRates
        )
        assertEquals(3500.0, safeSummary.primaryPerBoardPkr, 0.01)
        assertEquals(35000.0, safeSummary.batchPrimaryTotalPkr, 0.01)
        assertEquals(260.0, safeSummary.secondaryRecoveryPerBoardPkr, 5.0)
        assertEquals(safeSummary.totalPerBoardPkr * 10, safeSummary.batchCombinedTotalPkr, 0.01)

        // 5. Admin-only Board Map tab exists
        assertEquals("Board Map", com.example.ui.screens.AdminSection.BOARD_MAP.title)
    }

    @Test
    fun testLaptopModelCatalog_intelAndNonIntelCoverage() {
        val official = com.example.data.repository.MandiRateCatalog.officialRates
        val models = com.example.data.repository.LaptopModelCatalog.models

        // 1. Rich Intel + Non-Intel catalog coverage (including all old/vintage models) with unique IDs
        assertTrue(models.size >= 75)
        assertEquals(models.size, models.map { it.id }.toSet().size)

        val intelModels = com.example.data.repository.LaptopModelCatalog.searchModels(
            chipType = com.example.data.repository.LaptopChipType.INTEL,
            brand = "All Brands",
            greenGrade = com.example.data.repository.LaptopGreenIcGrade.ALL,
            query = "",
            cityRates = official
        )
        val nonIntelModels = com.example.data.repository.LaptopModelCatalog.searchModels(
            chipType = com.example.data.repository.LaptopChipType.NON_INTEL,
            brand = "All Brands",
            greenGrade = com.example.data.repository.LaptopGreenIcGrade.ALL,
            query = "",
            cityRates = official
        )

        assertTrue(intelModels.size >= 45)
        assertTrue(nonIntelModels.size >= 28)
        assertTrue(intelModels.all { it.entry.chipType == com.example.data.repository.LaptopChipType.INTEL })
        assertTrue(nonIntelModels.all { it.entry.chipType == com.example.data.repository.LaptopChipType.NON_INTEL })

        // Verify Intel models include both modern and vintage/old Dell, HP, Compaq, IBM/Lenovo, Toshiba, Sony VAIO, Toughbook & Apple
        assertTrue(intelModels.any { it.entry.modelName.contains("840 G3") })
        assertTrue(intelModels.any { it.entry.modelName.contains("D630") })
        assertTrue(intelModels.any { it.entry.modelName.contains("T42") })
        assertTrue(intelModels.any { it.entry.modelName.contains("CQ40") })
        assertTrue(intelModels.any { it.entry.modelName.contains("Toshiba") })
        assertTrue(intelModels.any { it.entry.modelName.contains("Sony VAIO") })
        assertTrue(intelModels.any { it.entry.modelName.contains("Toughbook") })
        assertTrue(intelModels.any { it.entry.modelName.contains("A1278") })

        // Verify Non-Intel models include legacy AMD Turion/Athlon/C655D, PowerPC G4, Ryzen, Apple M1-M4, Snapdragon X & ARM Chromebooks
        assertTrue(nonIntelModels.any { it.entry.cpuPlatform.contains("Ryzen", ignoreCase = true) })
        assertTrue(nonIntelModels.any { it.entry.cpuPlatform.contains("Turion", ignoreCase = true) })
        assertTrue(nonIntelModels.any { it.entry.modelName.contains("C655D") })
        assertTrue(nonIntelModels.any { it.entry.cpuPlatform.contains("PowerPC", ignoreCase = true) })
        assertTrue(nonIntelModels.any { it.entry.cpuPlatform.contains("Apple M1", ignoreCase = true) || it.entry.cpuPlatform.contains("Apple M", ignoreCase = true) })
        assertTrue(nonIntelModels.any { it.entry.cpuPlatform.contains("Snapdragon", ignoreCase = true) })
        assertTrue(nonIntelModels.any { it.entry.brand == "Chromebook" })
        assertTrue(com.example.data.repository.LaptopModelCatalog.brands.containsAll(listOf("Toshiba", "Sony VAIO", "Samsung", "Fujitsu / Panasonic")))

        // 2. Green IC vs Without Green IC rate linkage + live rate override propagation
        val greenResults = com.example.data.repository.LaptopModelCatalog.searchModels(
            chipType = com.example.data.repository.LaptopChipType.ALL,
            brand = "All Brands",
            greenGrade = com.example.data.repository.LaptopGreenIcGrade.GREEN_IC,
            query = "",
            cityRates = official
        )
        val nonGreenResults = com.example.data.repository.LaptopModelCatalog.searchModels(
            chipType = com.example.data.repository.LaptopChipType.ALL,
            brand = "All Brands",
            greenGrade = com.example.data.repository.LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            query = "",
            cityRates = official
        )
        assertTrue(greenResults.isNotEmpty())
        assertTrue(nonGreenResults.isNotEmpty())
        assertTrue(greenResults.all { it.liveBoardRatePerKgPkr == 9000.0 && it.linkedBoardRateItem?.id == "rate_comp_laptop_green" })
        assertTrue(nonGreenResults.all { it.liveBoardRatePerKgPkr == 3000.0 && it.linkedBoardRateItem?.id == "rate_comp_laptop_nogreen" })

        val customRates = official.map {
            if (it.id == "rate_comp_laptop_green") it.copy(pricePkr = 10500.0) else it
        }
        val customGreen = com.example.data.repository.LaptopModelCatalog.searchModels(
            chipType = com.example.data.repository.LaptopChipType.INTEL,
            brand = "HP",
            greenGrade = com.example.data.repository.LaptopGreenIcGrade.GREEN_IC,
            query = "840 G3",
            cityRates = customRates
        )
        assertEquals(1, customGreen.size)
        assertEquals(10500.0, customGreen.first().liveBoardRatePerKgPkr, 0.01)

        // 3. Every decodePartNumber across all 50+ laptop entries must resolve cleanly in IcDecoderEngine
        models.forEach { entry ->
            assertTrue("Blank field in ${entry.id}", entry.modelName.isNotBlank() && entry.cpuPlatform.isNotBlank() && entry.decodePartNumber.isNotBlank())
            val decoded = IcDecoderEngine.decode(entry.decodePartNumber)
            assertTrue(
                "Unverified decodePartNumber ${entry.decodePartNumber} on ${entry.id}",
                !decoded.chipType.contains("Unverified", ignoreCase = true) && !decoded.manufacturer.contains("Unverified", ignoreCase = true)
            )
        }
    }

    @Test
    fun testAdminMandiToolsEngine_allSixOfflineToolsAndGuards() {
        val official = com.example.data.repository.MandiRateCatalog.officialRates

        // 1. Stealth pricing & numeric hygiene
        assertEquals(5020.0, com.example.util.AdminMandiToolsEngine.applyStealthBuyPrice(5700.0, 12.0), 0.01)
        assertEquals(5700.0, com.example.util.AdminMandiToolsEngine.applyStealthBuyPrice(5700.0, 0.0), 0.01)
        assertEquals(0.0, com.example.util.AdminMandiToolsEngine.applyStealthBuyPrice(-100.0, 12.0), 0.01)
        assertEquals(12.0, com.example.util.AdminMandiToolsEngine.sanitizeMarginPercent(Double.NaN), 0.01)
        assertEquals(50.0, com.example.util.AdminMandiToolsEngine.sanitizeMarginPercent(95.0), 0.01)

        // 2. Mixed Bori / Lot Sample Estimator
        val sampleRes = com.example.util.AdminMandiToolsEngine.calculateMixedLotFromSample(
            countsByGradeId = mapOf("emcp_128" to 2, "emcp_64" to 3, "ufs_128" to 2),
            fullLotQuantity = 100,
            damageDeductionPercent = 10.0,
            targetProfitMarginPercent = 10.0,
            cityRates = official
        )
        // Sample gross = 2*5700 + 3*4700 + 2*3500 = 11400 + 14100 + 7000 = 32500 across 7 boards
        assertEquals(7, sampleRes.sampleBoardCount)
        assertEquals(32500.0, sampleRes.sampleGrossValuePkr, 0.01)
        assertTrue(sampleRes.maxSafeBidPkr > 0.0 && sampleRes.projectedMarginPkr > 0.0)
        assertEquals(sampleRes.netMarketValuePkr - sampleRes.maxSafeBidPkr, sampleRes.projectedMarginPkr, 0.01)

        // 3. Laptop Purza-by-Purza Value Grader
        val lapRes = com.example.util.AdminMandiToolsEngine.evaluateLaptopBundle(
            input = com.example.util.AdminMandiToolsEngine.LaptopBundleInput(
                greenBoardKg = 2.0,       // 2 * 9000 = 18000
                noGreenBoardKg = 1.0,     // 1 * 3000 = 3000
                goldenRamPieces = 5,      // 5 * 400 = 2000
                ddr4EightGbPieces = 2,    // 2 * 2000 = 4000
                ssd256Pieces = 2,         // 2 * 1800 = 3600
                hardDiskBoardKg = 1.0,    // 1 * 1150 = 1150
                p4CpuBoardKg = 1.0,       // 1 * 2900 = 2900
                purchaseCostPaidPkr = 25000.0
            ),
            cityRates = official
        )
        assertEquals(7, lapRes.breakdownLines.size)
        assertEquals(34650.0, lapRes.totalResaleValuePkr, 0.01)
        assertEquals(9650.0, lapRes.netProfitPkr, 0.01)

        // 4. Customer Khata Summary & WhatsApp Reminder
        val customer = com.example.data.model.Customer(
            id = "cust_1",
            name = "Bilal Scrapper",
            phone = "03001234567",
            city = "Sahiwal",
            balanceDuePkr = 14500.0
        )
        val invoices = listOf(
            com.example.data.model.PosInvoice(
                invoiceId = "INV-101",
                customerName = "Bilal Scrapper",
                customerPhone = "923001234567",
                customerCity = "Sahiwal",
                items = emptyList(),
                grossTotalPkr = 30000.0,
                totalDeductionPkr = 0.0,
                netPayablePkr = 30000.0,
                amountPaidPkr = 15500.0
            )
        )
        val khata = com.example.util.AdminMandiToolsEngine.buildCustomerKhataSummary(customer, invoices)
        assertEquals(1, khata.matchingInvoices.size)
        assertEquals(30000.0, khata.totalBilledPkr, 0.01)
        assertEquals(14500.0, khata.pendingUdhaarPkr, 0.01)
        val reminder = com.example.util.AdminMandiToolsEngine.formatKhataWhatsAppReminder(khata, "Malik IC", "03014243420")
        assertTrue(reminder.contains("Bilal Scrapper") && reminder.contains("INV-101") && reminder.contains("14,500"))

        // 5. Scrap Quality & Fraud Checklist
        assertTrue(com.example.util.AdminMandiToolsEngine.fraudChecklist.size >= 7)
        assertTrue(com.example.util.AdminMandiToolsEngine.fraudChecklist.all { it.title.isNotBlank() && it.urduTitle.isNotBlank() })

        // 6. Gold / Copper Hold-vs-Sell Advisor
        val highGoldHold = com.example.util.AdminMandiToolsEngine.analyzeHoldVsSell(
            grade = com.example.data.model.PcbMetalGrade.ALL_GRADES.first(),
            weightKg = 10.0,
            goldRatePerTolaPkr = 420_000.0,
            copperRatePerKgPkr = 2600.0,
            liveBoardBuyRatePerKgPkr = 5000.0
        )
        assertEquals(com.example.util.AdminMandiToolsEngine.HoldSellVerdict.HOLD, highGoldHold.verdict)

        val highBoardCashSell = com.example.util.AdminMandiToolsEngine.analyzeHoldVsSell(
            grade = com.example.data.model.PcbMetalGrade.ALL_GRADES.first(),
            weightKg = 10.0,
            goldRatePerTolaPkr = 300_000.0,
            copperRatePerKgPkr = 2000.0,
            liveBoardBuyRatePerKgPkr = 120000.0
        )
        assertEquals(com.example.util.AdminMandiToolsEngine.HoldSellVerdict.SELL_NOW, highBoardCashSell.verdict)

        // 7. Admin-Only Guard on ViewModel Stealth Mode
        val vm = com.example.ui.viewmodel.ScrapViewModel()
        vm.setStealthModeEnabled(true) // Blocked when isAdminMode == false
        assertEquals(false, vm.isStealthModeEnabled.value)
        assertEquals(5700.0, vm.getEffectiveDisplayPrice(5700.0), 0.01)

        vm.setAdminModeForTest(true)
        vm.setStealthMarginPercent(12.0)
        vm.setStealthModeEnabled(true)
        assertEquals(true, vm.isStealthModeEnabled.value)
        assertEquals(5020.0, vm.getEffectiveDisplayPrice(5700.0), 0.01)

        // Turning off admin resets stealth automatically
        vm.setAdminModeForTest(false)
        assertEquals(false, vm.isStealthModeEnabled.value)
        assertEquals(5700.0, vm.getEffectiveDisplayPrice(5700.0), 0.01)
    }

    @Test
    fun testWhatsAppOverlayHelper_multiChipStealthAndRoles() {
        val storageChip = IcDecoderEngine.decode("KM8V7001JM-B810")
        val ramChip = IcDecoderEngine.decode("K3LK7K70BM-BGCN")
        val cpuChip = IcDecoderEngine.decode("SM8450")

        val multiResult = com.example.data.repository.IcScanResult.MultiChipBoard(
            chips = listOf(
                com.example.data.repository.BoardDetectedChip(
                    partNumber = storageChip.partNumber,
                    decodedChip = storageChip,
                    role = com.example.data.repository.BoardChipRole.STORAGE,
                    storagePayablePkr = storageChip.scrapValuePkr
                ),
                com.example.data.repository.BoardDetectedChip(
                    partNumber = ramChip.partNumber,
                    decodedChip = ramChip,
                    role = com.example.data.repository.BoardChipRole.RAM_ONLY,
                    storagePayablePkr = 0.0
                ),
                com.example.data.repository.BoardDetectedChip(
                    partNumber = cpuChip.partNumber,
                    decodedChip = cpuChip,
                    role = com.example.data.repository.BoardChipRole.CPU_OTHER,
                    storagePayablePkr = 0.0
                )
            ),
            storageOnlyTotalPkr = storageChip.scrapValuePkr,
            method = "Offline ML Kit Multi-Chip OCR"
        )

        val liveModel = com.example.util.WhatsAppOverlayHelper.buildOverlayDisplayModel(
            result = multiResult,
            isUrdu = false,
            stealthActive = false,
            stealthMarginPct = 10.0
        )
        assertTrue(liveModel.found)
        assertTrue(liveModel.capacityHeadline.contains("128 GB"))
        assertTrue(liveModel.chipsBreakdown.contains("RAM Rs. 0"))
        assertTrue(liveModel.chipsBreakdown.contains("CPU/PMIC (Rs. 0)"))
        assertEquals(null, liveModel.stealthOfferLine)
        assertEquals("KM8V7001JM-B810", liveModel.detectedPartNumber)

        val stealthModel = com.example.util.WhatsAppOverlayHelper.buildOverlayDisplayModel(
            result = multiResult,
            isUrdu = true,
            stealthActive = true,
            stealthMarginPct = 10.0
        )
        assertNotNull(stealthModel.stealthOfferLine)
        assertTrue(stealthModel.stealthOfferLine!!.contains("-10%"))
        assertTrue(stealthModel.speechText.contains("اسٹوریج"))

        // RAM-only board photo should warn cleanly with Rs. 0
        val ramOnlyResult = com.example.data.repository.IcScanResult.MultiChipBoard(
            chips = listOf(
                com.example.data.repository.BoardDetectedChip(
                    partNumber = ramChip.partNumber,
                    decodedChip = ramChip,
                    role = com.example.data.repository.BoardChipRole.RAM_ONLY,
                    storagePayablePkr = 0.0
                )
            ),
            storageOnlyTotalPkr = 0.0,
            method = "Offline ML Kit Multi-Chip OCR"
        )
        val ramOnlyModel = com.example.util.WhatsAppOverlayHelper.buildOverlayDisplayModel(
            result = ramOnlyResult,
            isUrdu = false,
            stealthActive = true,
            stealthMarginPct = 10.0
        )
        assertTrue(ramOnlyModel.capacityHeadline.contains("RAM / CPU Only"))
        assertEquals(null, ramOnlyModel.stealthOfferLine)

        // Blurry/Unrecognized fallback
        val blurry = com.example.util.WhatsAppOverlayHelper.buildOverlayDisplayModel(
            result = com.example.data.repository.IcScanResult.Unrecognized(
                rawDetectedText = "XYZ",
                reason = "Too blurry",
                reasonUrdu = "تصویر دھندلی ہے"
            ),
            isUrdu = false,
            stealthActive = false,
            stealthMarginPct = 10.0
        )
        assertEquals(false, blurry.found)
    }

    @Test
    fun testAuthorizedAdminEmails_includesOwnerAndAliShan() {
        assertTrue(ScrapRepository.isAuthorizedAdminEmail("aminashan052@gmail.com"))
        assertTrue(ScrapRepository.isAuthorizedAdminEmail("malikman3706@gmail.com"))
        assertTrue(ScrapRepository.isAuthorizedAdminEmail("  Malikman3706@Gmail.com  "))
        assertEquals(false, ScrapRepository.isAuthorizedAdminEmail("random@gmail.com"))
        assertEquals(false, ScrapRepository.isAuthorizedAdminEmail(""))
        assertEquals(false, ScrapRepository.isAuthorizedAdminEmail(null))
    }
}
