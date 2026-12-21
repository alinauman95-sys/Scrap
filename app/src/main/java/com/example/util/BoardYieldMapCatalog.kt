package com.example.util

import com.example.data.model.ScrapRateItem
import kotlin.math.roundToInt

enum class BoardHardwareZoneId(val id: String) {
    STORAGE_IC("storage_ic"),
    CPU_SOC("cpu_soc"),
    PMIC_POWER("pmic_power"),
    RF_NETWORK("rf_network"),
    GOLD_CONNECTORS("gold_connectors")
}

enum class BoardGradeProfile(
    val id: String,
    val labelEn: String,
    val labelUr: String,
    val subtitleEn: String,
    val primaryStorageRateId: String,
    val fallbackStoragePricePkr: Double,
    val secondaryRecoveryPkrPerBoard: Double,
    val chipExamples: String
) {
    FLAGSHIP_5G_UFS(
        id = "flagship_5g",
        labelEn = "5G Flagship UFS",
        labelUr = "فائیو جی یو ایف ایس بورڈ",
        subtitleEn = "128GB uMCP / Discrete UFS + Snapdragon/Dimensity",
        primaryStorageRateId = "rate_3ic_128g",
        fallbackStoragePricePkr = 3500.0,
        secondaryRecoveryPkrPerBoard = 260.0,
        chipExamples = "Samsung KLUDG4UHDB, KM8V8001JM, SM8350 / MT6893"
    ),
    STANDARD_4G_EMCP(
        id = "standard_4g",
        labelEn = "4G eMCP Board",
        labelUr = "فور جی ای ایم سی پی بورڈ",
        subtitleEn = "128GB / 64GB BGA-221 eMCP + MediaTek/Snapdragon",
        primaryStorageRateId = "rate_emcp_128g",
        fallbackStoragePricePkr = 5700.0,
        secondaryRecoveryPkrPerBoard = 210.0,
        chipExamples = "KM3V6001CM-B705, KMRH60014A, MT6768 / SM6115"
    ),
    IPHONE_LOGIC_BOARD(
        id = "iphone_logic",
        labelEn = "iPhone Double Board",
        labelUr = "آئی فون ڈبل بورڈ",
        subtitleEn = "Dual-Layer Sandwich PCB + PCIe NAND + Gold Interposer",
        primaryStorageRateId = "rate_iphone",
        fallbackStoragePricePkr = 650.0,
        secondaryRecoveryPkrPerBoard = 340.0,
        chipExamples = "Apple PCIe NAND (BGA-110), A14/A15/A16 SoC, Interposer Pins"
    ),
    KEYPAD_SCRAP_PCB(
        id = "keypad_pcb",
        labelEn = "Keypad Scrap PCB",
        labelUr = "کی پیڈ سکریپ بورڈ",
        subtitleEn = "Nokia / 6531E / China Keypad High-Gold Contact PCB",
        primaryStorageRateId = "rate_nokia_pc",
        fallbackStoragePricePkr = 400.0,
        secondaryRecoveryPkrPerBoard = 95.0,
        chipExamples = "Nokia Original PCB, 6531E Single-Chip, Gold Keypad Dome Traces"
    )
}

data class BoardHardwareZoneSpec(
    val zoneId: BoardHardwareZoneId,
    val titleEn: String,
    val titleUr: String,
    val shortBadge: String,
    val leftFraction: Float,
    val topFraction: Float,
    val widthFraction: Float,
    val heightFraction: Float,
    val bgaPackage: String,
    val showBgaBallMacro: Boolean,
    val markingsSummary: String,
    val hardwareRoleEn: String,
    val hardwareRoleUr: String,
    val inspectionChecks: List<String>,
    val secondaryCatalogRateId: String,
    val fallbackSecondaryRatePkr: Double,
    val perBoardEstimateFraction: Double
)

data class ResolvedZoneMetrics(
    val spec: BoardHardwareZoneSpec,
    val primaryLinkedRate: ScrapRateItem?,
    val displayRatePkr: Double,
    val displayUnit: String,
    val perBoardYieldPkr: Double,
    val isPrimaryPayableChip: Boolean
)

data class BoardProfileYieldSummary(
    val profile: BoardGradeProfile,
    val boardCount: Int,
    val primaryRateItem: ScrapRateItem?,
    val primaryPerBoardPkr: Double,
    val secondaryRecoveryPerBoardPkr: Double,
    val totalPerBoardPkr: Double,
    val batchPrimaryTotalPkr: Double,
    val batchCombinedTotalPkr: Double
)

object BoardYieldMapCatalog {

    // Normalized hotspot boxes aligned precisely to res/drawable/img_real_pcb_board_map_1797300809735.jpg (1200x896)
    val hardwareZones: List<BoardHardwareZoneSpec> = listOf(
        BoardHardwareZoneSpec(
            zoneId = BoardHardwareZoneId.STORAGE_IC,
            titleEn = "Storage Flash IC (ROM)",
            titleUr = "سٹوریج میموری آئی سی (اصل قیمت)",
            shortBadge = "UFS / eMCP",
            leftFraction = 0.105f,
            topFraction = 0.26f,
            widthFraction = 0.17f,
            heightFraction = 0.31f,
            bgaPackage = "BGA-254 / BGA-221 / BGA-153",
            showBgaBallMacro = true,
            markingsSummary = "KLUDG4UHDB-B0C1 • KM3V6001CM • H9HQ16AFAMMD",
            hardwareRoleEn = "Primary revenue chip on dead boards. Holds 80%+ of board scrap purchase value by GB capacity & generation.",
            hardwareRoleUr = "ڈیڈ موبائل بورڈ کا سب سے قیمتی پرزہ — اصل قیمت GB کیپیسٹی اور 3ic / EMCP / 2ic پر طے ہوتی ہے۔",
            inspectionChecks = listOf(
                "Check silicon die corners & resin underfill for heat cracks or missing BGA pads.",
                "Verify exact GB code (64GB / 128GB / 256GB) before locking piece rate vs 2ic/3ic.",
                "Watch for sanded or re-lasered fake top markings on repaired boards."
            ),
            secondaryCatalogRateId = "rate_3ic_128g",
            fallbackSecondaryRatePkr = 3500.0,
            perBoardEstimateFraction = 1.0
        ),
        BoardHardwareZoneSpec(
            zoneId = BoardHardwareZoneId.CPU_SOC,
            titleEn = "SoC / CPU Processor",
            titleUr = "سی پی یو پروسیسر آئی سی",
            shortBadge = "SoC / CPU",
            leftFraction = 0.305f,
            topFraction = 0.25f,
            widthFraction = 0.27f,
            heightFraction = 0.325f,
            bgaPackage = "BGA-PoP (Dual-Stack 0.35mm)",
            showBgaBallMacro = true,
            markingsSummary = "SM8350 • SM8550 • MT6893 • Exynos S5E • Apple A-Series",
            hardwareRoleEn = "Separate mobile CPU carries Rs. 0 discrete piece payout on Android boards; value is recovered in bulk sorted Kakda/IC KG lots via gold bond wires.",
            hardwareRoleUr = "موبائل کا اکیلا CPU الگ پیس ریٹ میں 0 روپے ہے، اس کا اصل فائدہ اکٹھے Kakda / IC کلو مال میں گولڈ وائر سے نکلتا ہے۔",
            inspectionChecks = listOf(
                "Inspect PoP upper LPDDR5 RAM package if stacked over Qualcomm/Dimensity die.",
                "Keep clean desoldered CPUs sorted separately for high-grade Kakda IC KG lots.",
                "Burnt black epoxy or drilled CPU cores lose precious-metal recovery weight."
            ),
            secondaryCatalogRateId = "rate_ic_kakda",
            fallbackSecondaryRatePkr = 7000.0,
            perBoardEstimateFraction = 0.42
        ),
        BoardHardwareZoneSpec(
            zoneId = BoardHardwareZoneId.PMIC_POWER,
            titleEn = "PMIC & Power Inductors",
            titleUr = "پاور مینجمنٹ آئی سی و کوائلز",
            shortBadge = "PMIC",
            leftFraction = 0.60f,
            topFraction = 0.21f,
            widthFraction = 0.275f,
            heightFraction = 0.295f,
            bgaPackage = "WLCSP / QFN + Ferrite Coils",
            showBgaBallMacro = false,
            markingsSummary = "PM8350 • MT6368 • BQ25980 • Grey 220/R22 Power Coils",
            hardwareRoleEn = "Power regulator ICs and copper-wound ferrite buck coils sorted into Transistor / Bulk Scrap IC batches after storage extraction.",
            hardwareRoleUr = "پاور آئی سی اور گرے کوائلز میں تانبا و ٹرانزسٹر آئی سی مال ہوتا ہے جو کلو کے حساب سے سکریپ میں بکتا ہے۔",
            inspectionChecks = listOf(
                "Remove metal EMI shield frames cleanly so solder weight doesn't dilute IC KG grade.",
                "Separate glass-die WLCSP PMICs from thick plastic QFN/Transistor ICs if refining.",
                "Check for water-damaged green copper corrosion around main battery PMIC rails."
            ),
            secondaryCatalogRateId = "rate_ic_transistor",
            fallbackSecondaryRatePkr = 1800.0,
            perBoardEstimateFraction = 0.20
        ),
        BoardHardwareZoneSpec(
            zoneId = BoardHardwareZoneId.RF_NETWORK,
            titleEn = "RF Front-End & Antenna Copper",
            titleUr = "آر ایف نیٹ ورک و گولڈ ٹریس",
            shortBadge = "RF / PA",
            leftFraction = 0.64f,
            topFraction = 0.53f,
            widthFraction = 0.265f,
            heightFraction = 0.285f,
            bgaPackage = "LGA RF Modules + Copper/Gold Traces",
            showBgaBallMacro = false,
            markingsSummary = "SKY58083 • QPM5677 • WCN6850 • Coaxial Gold Sockets",
            hardwareRoleEn = "Dense 5G power-amplifier modules & ENIG copper ground rings prized for gold bonding wires and stripped board KG weight (Malwali / Nokia KG).",
            hardwareRoleUr = "نیٹ ورک PA چپس اور سنہری تانبے کے رنگز سکریپ بورڈ کے کلو ریٹ اور ریکوری کو مضبوط بناتے ہیں۔",
            inspectionChecks = listOf(
                "Count intact RF PA modules (5G boards carry 3–5 PA ICs vs 1–2 on 4G boards).",
                "Verify gold coaxial sockets & exposed copper traces aren't snapped or cut away.",
                "Empty stripped PCBs move cleanly under Kachi Malwali / Nokia KG grades."
            ),
            secondaryCatalogRateId = "rate_other_kachi_mal",
            fallbackSecondaryRatePkr = 420.0,
            perBoardEstimateFraction = 0.16
        ),
        BoardHardwareZoneSpec(
            zoneId = BoardHardwareZoneId.GOLD_CONNECTORS,
            titleEn = "24K ENIG FPC & SIM Pins",
            titleUr = "گولڈ پلیٹڈ پنز و سم کنیکٹر",
            shortBadge = "GOLD PINS",
            leftFraction = 0.135f,
            topFraction = 0.62f,
            widthFraction = 0.49f,
            heightFraction = 0.205f,
            bgaPackage = "ENIG Gold Finger & B2B FPC Headers",
            showBgaBallMacro = false,
            markingsSummary = "40-Pin Display FPC • Nano-SIM Gold Contacts • Camera Flex Gold",
            hardwareRoleEn = "Flash-gold plated connector pins plus removable camera modules; high-yield scrap cameras pull top KG rates when sorted clean.",
            hardwareRoleUr = "ڈسپلے/بیٹری کنیکٹرز پر باریک گولڈ پلیٹنگ ہوتی ہے اور کیمرہ ماڈیولز الگ کلو میں مہنگے بکتے ہیں۔",
            inspectionChecks = listOf(
                "Detach Android/Keypad cameras separately before weighing stripped boards — higher KG payout.",
                "Inspect SIM tray & FPC rows for bright gold flash pins vs dull oxidized tin pins.",
                "Remove plastic battery stickers or double-sided foam tape to keep KG tare clean."
            ),
            secondaryCatalogRateId = "rate_cam_android",
            fallbackSecondaryRatePkr = 20000.0,
            perBoardEstimateFraction = 0.22
        )
    )

    fun resolveZoneMetrics(
        zoneId: BoardHardwareZoneId,
        profile: BoardGradeProfile,
        cityRates: List<ScrapRateItem>
    ): ResolvedZoneMetrics {
        val spec = hardwareZones.first { it.zoneId == zoneId }
        val rateById = cityRates.associateBy { it.id }

        if (zoneId == BoardHardwareZoneId.STORAGE_IC) {
            val matched = rateById[profile.primaryStorageRateId]
            val price = InputSanitizer.safeFiniteDouble(
                matched?.pricePkr ?: profile.fallbackStoragePricePkr,
                fallback = profile.fallbackStoragePricePkr,
                min = 0.0,
                max = 100_000_000.0
            )
            return ResolvedZoneMetrics(
                spec = spec,
                primaryLinkedRate = matched,
                displayRatePkr = price,
                displayUnit = matched?.unit ?: "Piece",
                perBoardYieldPkr = price,
                isPrimaryPayableChip = true
            )
        }

        val secondaryMatched = rateById[spec.secondaryCatalogRateId]
        val catalogRate = InputSanitizer.safeFiniteDouble(
            secondaryMatched?.pricePkr ?: spec.fallbackSecondaryRatePkr,
            fallback = spec.fallbackSecondaryRatePkr,
            min = 0.0,
            max = 100_000_000.0
        )
        val perBoardContrib = InputSanitizer.safeFiniteDouble(
            (profile.secondaryRecoveryPkrPerBoard * spec.perBoardEstimateFraction).roundToInt().toDouble(),
            fallback = 0.0,
            min = 0.0,
            max = 1_000_000.0
        )
        return ResolvedZoneMetrics(
            spec = spec,
            primaryLinkedRate = secondaryMatched,
            displayRatePkr = catalogRate,
            displayUnit = secondaryMatched?.unit ?: "KG",
            perBoardYieldPkr = perBoardContrib,
            isPrimaryPayableChip = false
        )
    }

    fun calculateProfileYield(
        profile: BoardGradeProfile,
        boardCount: Int,
        cityRates: List<ScrapRateItem>
    ): BoardProfileYieldSummary {
        val safeCount = boardCount.coerceIn(1, 10_000)
        val storageMetrics = resolveZoneMetrics(BoardHardwareZoneId.STORAGE_IC, profile, cityRates)
        val secondaryTotalPerBoard = listOf(
            BoardHardwareZoneId.CPU_SOC,
            BoardHardwareZoneId.PMIC_POWER,
            BoardHardwareZoneId.RF_NETWORK,
            BoardHardwareZoneId.GOLD_CONNECTORS
        ).sumOf { zone ->
            resolveZoneMetrics(zone, profile, cityRates).perBoardYieldPkr
        }

        val primaryPerBoard = storageMetrics.perBoardYieldPkr
        val combinedPerBoard = InputSanitizer.safeFiniteDouble(
            primaryPerBoard + secondaryTotalPerBoard,
            fallback = primaryPerBoard,
            min = 0.0,
            max = 100_000_000.0
        )

        return BoardProfileYieldSummary(
            profile = profile,
            boardCount = safeCount,
            primaryRateItem = storageMetrics.primaryLinkedRate,
            primaryPerBoardPkr = primaryPerBoard,
            secondaryRecoveryPerBoardPkr = secondaryTotalPerBoard,
            totalPerBoardPkr = combinedPerBoard,
            batchPrimaryTotalPkr = primaryPerBoard * safeCount,
            batchCombinedTotalPkr = combinedPerBoard * safeCount
        )
    }
}
