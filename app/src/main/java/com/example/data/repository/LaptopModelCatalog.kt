package com.example.data.repository

import com.example.data.model.ScrapRateItem

enum class LaptopChipType(
    val id: String,
    val labelEn: String,
    val labelUr: String
) {
    ALL("all", "All Laptops", "تمام لیپ ٹاپ"),
    INTEL("intel", "Intel Chip Waly", "انٹیل چپ والے"),
    NON_INTEL("non_intel", "Bgair Intel Chip", "بغیر انٹیل چپ")
}

enum class LaptopGreenIcGrade(
    val id: String,
    val labelEn: String,
    val labelUr: String,
    val catalogRateId: String,
    val fallbackPricePerKgPkr: Double
) {
    ALL("all", "All Board Grades", "تمام بورڈ گریڈ", "rate_comp_laptop_green", 9000.0),
    GREEN_IC("green_ic", "Green IC Board", "گرین آئی سی بورڈ", "rate_comp_laptop_green", 9000.0),
    WITHOUT_GREEN_IC("no_green_ic", "Without Green IC", "بغیر گرین آئی سی", "rate_comp_laptop_nogreen", 3000.0)
}

data class LaptopModelEntry(
    val id: String,
    val brand: String,
    val modelName: String,
    val chipType: LaptopChipType,
    val cpuPlatform: String,
    val chipsetOrPch: String,
    val greenIcGrade: LaptopGreenIcGrade,
    val ramType: String,
    val storageType: String,
    val decodePartNumber: String,
    val icNote: String
)

data class ResolvedLaptopModel(
    val entry: LaptopModelEntry,
    val liveBoardRatePerKgPkr: Double,
    val linkedBoardRateItem: ScrapRateItem?,
    val decodedIcValuePkr: Double
)

/**
 * Curated Pakistan Laptop Models Database separated cleanly into:
 * 1) Intel-Chip Laptops (Core i3/i5/i7/i9, Core Ultra, Celeron/Pentium, Intel MacBooks)
 * 2) Non-Intel Laptops ("Bgair Intel Chip": AMD Ryzen/A-Series, Apple M1-M4 Silicon, Qualcomm Snapdragon, MediaTek ARM)
 *
 * Linked directly to live Mandi rates: Laptop Green IC (rate_comp_laptop_green) vs
 * Laptop Without Green IC (rate_comp_laptop_nogreen), plus clickable internal SSD/BIOS/eMMC ICs.
 */
object LaptopModelCatalog {

    val brands: List<String> = listOf(
        "All Brands",
        "Dell",
        "HP",
        "Lenovo",
        "Toshiba",
        "Sony VAIO",
        "Samsung",
        "Fujitsu / Panasonic",
        "Apple MacBook",
        "Asus",
        "Acer",
        "Microsoft Surface",
        "Chromebook"
    )

    val models: List<LaptopModelEntry> = listOf(
        // ============================================================
        // PART A: INTEL CHIP WALY LAPTOPS (Intel Core / Pentium / Xeon)
        // ============================================================
        // --- DELL OLD & VINTAGE INTEL ---
        LaptopModelEntry(
            id = "lap_dell_d630_old",
            brand = "Dell",
            modelName = "Dell Latitude D610 / D620 / D630 / D830 (Old)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Pentium M / Core 2 Duo T7300 (Vintage Old)",
            chipsetOrPch = "Intel 945GM / 965GM Northbridge + ICH7/ICH8M Southbridge",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 SO-DIMM + Socketed PGA CPU",
            storageType = "IDE PATA / 2.5\" SATA",
            decodePartNumber = "W25Q32JVSSIQ",
            icNote = "Classic old dual-chip board! Heavy Socket-M/P CPU + 965GM + ICH8M green/silver BGA ICs = prime Green IC scrap."
        ),
        LaptopModelEntry(
            id = "lap_dell_e6400_old",
            brand = "Dell",
            modelName = "Dell Latitude E6400 / E6410 / E6510 / E5400 (Old)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core 2 Duo P8600 / 1st Gen Core i5-520M",
            chipsetOrPch = "Intel GM45 / QM57 Green BGA PCH + ICH9M",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q32JVSSIQ",
            icNote = "Thick dark-green/blue E-series legacy board with high copper & gold pin weight; Socketed Intel CPU."
        ),
        LaptopModelEntry(
            id = "lap_dell_insp_1525_old",
            brand = "Dell",
            modelName = "Dell Inspiron 1525 / 1545 / N5010 / N5110 (Old)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core 2 Duo T5800 / 1st–2nd Gen i3/i5",
            chipsetOrPch = "Intel GM965 / GM45 / HM55 / HM67 Green PCH",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "Very common Pakistani old home laptop lot; N5010/N5110 often carries discrete ATI Radeon GPU + Green HM55/HM67."
        ),
        LaptopModelEntry(
            id = "lap_dell_vostro_1015_old",
            brand = "Dell",
            modelName = "Dell Vostro 1015 / 1510 / 2520 / Studio 1555 (Old)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core 2 Duo / 2nd–3rd Gen Core i3/i5",
            chipsetOrPch = "Intel GM45 / PM45 / HM75 Green BGA PCH",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "MX25L12873F",
            icNote = "Old Dell Vostro/Studio large PCB with socketed Intel CPU + Green PCH + Realtek RTL8111 LAN."
        ),
        LaptopModelEntry(
            id = "lap_dell_mini10_old",
            brand = "Dell",
            modelName = "Dell Inspiron Mini 10 / 1012 / Latitude 2100 (Old Netbook)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Atom N270 / N450 (Single Core Legacy)",
            chipsetOrPch = "Intel 945GSE / NM10 Low-Density Netbook PCB",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR2 SO-DIMM / On-Board",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q32JVSSIQ",
            icNote = "Small 10-inch old Atom netbook board; light weight & small NM10 chip -> usually Without Green IC grade."
        ),
        // --- DELL INTEL ---
        LaptopModelEntry(
            id = "lap_dell_e6420",
            brand = "Dell",
            modelName = "Dell Latitude E6420 / E6430",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5 / i7 (2nd & 3rd Gen)",
            chipsetOrPch = "Intel QM67 / QM77 Green BGA PCH Chip",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR3 SO-DIMM (Removable)",
            storageType = "2.5\" SATA HDD/SSD",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "Large green Intel QM67/QM77 PCH bridge chip on board -> qualifies as Laptop Green IC KG grade."
        ),
        LaptopModelEntry(
            id = "lap_dell_e5440",
            brand = "Dell",
            modelName = "Dell Latitude E5440 / E7440",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-4300U / i7 (4th Gen)",
            chipsetOrPch = "Intel Haswell-ULT MCP (Integrated PCH)",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR3L SO-DIMM (2 Slots)",
            storageType = "mSATA / 2.5\" SATA",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "Double-die green substrate Intel Haswell BGA processor + gold-rich Latitude PCB."
        ),
        LaptopModelEntry(
            id = "lap_dell_e7470",
            brand = "Dell",
            modelName = "Dell Latitude E7450 / E7470",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-5300U / i5-6300U (5th/6th Gen)",
            chipsetOrPch = "Intel Broadwell / Skylake-U Green BGA Package",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR3L / DDR4 SO-DIMM",
            storageType = "M.2 SATA / NVMe 2280",
            decodePartNumber = "W25Q128JVPIM",
            icNote = "Popular Pakpattan/Hall Road corporate lot model; clean green BGA CPU substrate."
        ),
        LaptopModelEntry(
            id = "lap_dell_5480",
            brand = "Dell",
            modelName = "Dell Latitude 5480 / 5490 / 7490",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-7300U / i5-8350U (7th/8th Gen)",
            chipsetOrPch = "Intel Kaby Lake-R Dual-Die Green PCB Substrate",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR4 SO-DIMM (2 Slots)",
            storageType = "M.2 NVMe 2280 (Removable)",
            decodePartNumber = "W25Q128JVPIM",
            icNote = "High-demand 8th Gen Intel board; pull DDR4 sticks & M.2 NVMe SSD separately before KG weigh."
        ),
        LaptopModelEntry(
            id = "lap_dell_5410",
            brand = "Dell",
            modelName = "Dell Latitude 5410 / 5420 / 7420",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-10310U / i5-1145G7 (10th/11th Gen)",
            chipsetOrPch = "Intel Comet/Tiger Lake-U BGA1449",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR4 SO-DIMM / Soldered LPDDR4X",
            storageType = "M.2 2230 / 2280 NVMe",
            decodePartNumber = "W25Q256JVEIQ",
            icNote = "Intel 10th/11th Gen PCB with large green CPU+PCH substrate + 256Mb SPI BIOS chip."
        ),
        LaptopModelEntry(
            id = "lap_dell_5430",
            brand = "Dell",
            modelName = "Dell Latitude 5430 / 5440 (12th/13th Gen)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-1235U / i7-1355U",
            chipsetOrPch = "Intel Alder/Raptor Lake Single SoC",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR4 / DDR5 SO-DIMM",
            storageType = "M.2 2230 NVMe",
            decodePartNumber = "W25Q256JVEQ",
            icNote = "Modern Intel 12th/13th Gen slim PCB lacks heavy legacy green PCH bridge -> graded by SSD + board KG."
        ),
        LaptopModelEntry(
            id = "lap_dell_insp_3521",
            brand = "Dell",
            modelName = "Dell Inspiron 3521 / 3542 / 3567",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i3 / i5 (3rd to 7th Gen)",
            chipsetOrPch = "Intel HM76 / Broadwell / Skylake-U",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR3L / DDR4 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "MX25L12873F",
            icNote = "Common home/office Intel laptop; green BGA package + optional AMD Radeon dGPU increases yield."
        ),
        LaptopModelEntry(
            id = "lap_dell_xps13_9310",
            brand = "Dell",
            modelName = "Dell XPS 13 9300 / 9310 / 9320",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i7-1165G7 / i7-1260P",
            chipsetOrPch = "Intel High-Density HDI + Soldered BGA SSD",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "Soldered LPDDR4X / LPDDR5",
            storageType = "Soldered BGA NVMe SSD (Samsung/Kioxia)",
            decodePartNumber = "KUS040202M-B000",
            icNote = "Check for soldered 512GB/1TB BGA SSD (KUS/KBG series) for piece-rate payout before scrapping board!"
        ),

        // --- HP INTEL ---
        LaptopModelEntry(
            id = "lap_hp_8470p",
            brand = "HP",
            modelName = "HP EliteBook 8460p / 8470p / ProBook 4540s",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-2520M / i5-3320M (2nd/3rd Gen)",
            chipsetOrPch = "Intel QM67 / QM77 / HM76 Green BGA PCH",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR3 SO-DIMM + Socketed PGA CPU",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "Socketed Intel i5/i7 CPU + large discrete Green PCH IC -> top Laptop Green IC scrap weight."
        ),
        LaptopModelEntry(
            id = "lap_hp_840g1",
            brand = "HP",
            modelName = "HP EliteBook 840 G1 / G2 / Folio 9470m",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-4300U / i5-5300U",
            chipsetOrPch = "Intel Haswell / Broadwell-U Green BGA",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR3L SO-DIMM",
            storageType = "M.2 2242 + 2.5\" SATA",
            decodePartNumber = "W25Q128JVPIM",
            icNote = "Thick multi-layer blue/green HP board with intact Intel BGA package."
        ),
        LaptopModelEntry(
            id = "lap_hp_840g3",
            brand = "HP",
            modelName = "HP EliteBook 840 G3 / G4 / 820 G3",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-6300U / i7-7600U (6th/7th Gen)",
            chipsetOrPch = "Intel Skylake / Kaby Lake-U Green BGA",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR4 SO-DIMM (2 Slots)",
            storageType = "M.2 NVMe + 2.5\" SATA",
            decodePartNumber = "W25Q128JVPIM",
            icNote = "Top wholesale volume model in Pakistan; verify DDR4 slots & M.2 slot before board weigh-in."
        ),
        LaptopModelEntry(
            id = "lap_hp_840g5",
            brand = "HP",
            modelName = "HP EliteBook 840 G5 / G6 / ZBook 14u G5",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-8350U / i7-8665U (8th Gen)",
            chipsetOrPch = "Intel Whiskey/Kaby Lake-R Green BGA + Thunderbolt",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR4 SO-DIMM",
            storageType = "M.2 NVMe 2280",
            decodePartNumber = "W25Q256JVEIQ",
            icNote = "Extra Thunderbolt & EC/BIOS BGA ICs on board; clean Green IC category."
        ),
        LaptopModelEntry(
            id = "lap_hp_840g7",
            brand = "HP",
            modelName = "HP EliteBook 840 G7 / G8",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-10310U / i5-1145G7 (10th/11th Gen)",
            chipsetOrPch = "Intel Comet / Tiger Lake-U BGA",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR4 SO-DIMM (2 Slots)",
            storageType = "M.2 NVMe 2280",
            decodePartNumber = "W25Q256JVEQ",
            icNote = "Large green Intel package + dual SO-DIMM + dual 256Mb BIOS ROMs."
        ),
        LaptopModelEntry(
            id = "lap_hp_probook_450",
            brand = "HP",
            modelName = "HP ProBook 450 G3 / G5 / G8 Intel",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-6200U / i5-8250U / i5-1135G7",
            chipsetOrPch = "Intel Skylake / Tiger Lake BGA",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR4 SO-DIMM",
            storageType = "M.2 NVMe + SATA",
            decodePartNumber = "GD25Q128CSIG",
            icNote = "Common Pakistani office fleet laptop; clean full-size Intel PCB with Green IC."
        ),
        LaptopModelEntry(
            id = "lap_hp_pavilion_15_intel",
            brand = "HP",
            modelName = "HP Pavilion 15 / Envy 13 / Spectre x360 Intel",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5/i7 (11th–13th Gen)",
            chipsetOrPch = "Intel Evo Thin HDI Board",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR4 / Soldered LPDDR4X",
            storageType = "M.2 NVMe / On-Board BGA SSD",
            decodePartNumber = "HFM512GD3FX",
            icNote = "Slim consumer Ultrabook board without heavy legacy green PCH; inspect for BGA NVMe IC."
        ),
        LaptopModelEntry(
            id = "lap_hp_victus_intel",
            brand = "HP",
            modelName = "HP Victus 15 / Omen 16 Intel Gaming",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-12450H / i7-13700H",
            chipsetOrPch = "Intel H-Series + HM670 PCH + RTX dGPU",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR4 / DDR5 SO-DIMM",
            storageType = "Dual M.2 NVMe Slots",
            decodePartNumber = "W25Q256JVEIQ",
            icNote = "Gaming board with large NVIDIA RTX GPU + HM670 Intel PCH chip + heavy gold VRM MOSFETs."
        ),

        // --- LENOVO INTEL ---
        LaptopModelEntry(
            id = "lap_len_t430",
            brand = "Lenovo",
            modelName = "Lenovo ThinkPad T430 / X230 / T530",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-3320M / i7-3520M (3rd Gen)",
            chipsetOrPch = "Intel QM77 Green BGA PCH Chip",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR3 SO-DIMM + Socketed CPU",
            storageType = "mSATA + 2.5\" SATA",
            decodePartNumber = "MX25L12873F",
            icNote = "Classic ThinkPad dual-IC green PCB (QM77 PCH + CPU) with high copper/gold density."
        ),
        LaptopModelEntry(
            id = "lap_len_t470",
            brand = "Lenovo",
            modelName = "Lenovo ThinkPad T460 / T470 / T480",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-6300U / i5-8350U (6th–8th Gen)",
            chipsetOrPch = "Intel Skylake / Kaby Lake-R Green BGA",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR4 SO-DIMM",
            storageType = "M.2 NVMe 2280 / 2242",
            decodePartNumber = "W25Q128JVPIM",
            icNote = "Heavy corporate ThinkPad board; always graded under Laptop Green IC."
        ),
        LaptopModelEntry(
            id = "lap_len_x1_c6",
            brand = "Lenovo",
            modelName = "Lenovo ThinkPad X1 Carbon Gen 6 / Gen 8",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i7-8650U / i7-10510U",
            chipsetOrPch = "Intel Green BGA SoC + Soldered LPDDR3",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "Soldered 8GB/16GB LPDDR3/4",
            storageType = "M.2 2280 NVMe",
            decodePartNumber = "W25Q256JVEIQ",
            icNote = "Compact high-gold ultrabook PCB + Thunderbolt controller chip."
        ),
        LaptopModelEntry(
            id = "lap_len_t14_intel",
            brand = "Lenovo",
            modelName = "Lenovo ThinkPad T14 Gen 1 / Gen 2 Intel",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-10310U / i5-1145G7",
            chipsetOrPch = "Intel Comet / Tiger Lake-U BGA",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "8GB/16GB Soldered + 1 SO-DIMM Slot",
            storageType = "M.2 2280 NVMe",
            decodePartNumber = "W25Q256JVEQ",
            icNote = "Partly soldered DDR4 RAM on board adds extra memory BGA weight."
        ),
        LaptopModelEntry(
            id = "lap_len_ideapad_intel",
            brand = "Lenovo",
            modelName = "Lenovo IdeaPad 3 / Slim 3 / V15 Intel",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i3-1115G4 / i5-1235U / Celeron N4020",
            chipsetOrPch = "Intel Single-Chip SoC (Thin Consumer PCB)",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "4GB/8GB Soldered DDR4 + 1 Slot",
            storageType = "M.2 2242 NVMe / eMMC",
            decodePartNumber = "GD25Q128CSIG",
            icNote = "Light consumer PCB without large discrete Green PCH; Celeron N-series goes in Without Green IC."
        ),
        LaptopModelEntry(
            id = "lap_len_legion_intel",
            brand = "Lenovo",
            modelName = "Lenovo Legion 5 / LOQ 15 Intel",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i7-11800H / i7-13620H",
            chipsetOrPch = "Intel HM570 / HM670 Green PCH + RTX GPU",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR4 / DDR5 SO-DIMM",
            storageType = "Dual M.2 NVMe",
            decodePartNumber = "W25Q512JVFIQ",
            icNote = "Heavy multi-layer gaming board with HM PCH + RTX dGPU + GDDR6 VRAM chips."
        ),

        // --- APPLE MACBOOK INTEL ---
        LaptopModelEntry(
            id = "lap_mac_air_intel",
            brand = "Apple MacBook",
            modelName = "MacBook Air 13\" A1466 / A1932 / A2179 (Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-5350U / i5-8210Y / i5-1030NG7",
            chipsetOrPch = "Intel Low-Power BGA + Apple T2 + Soldered SSD",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "Soldered LPDDR3 / LPDDR4X",
            storageType = "Apple Proprietary / On-Board BGA NAND",
            decodePartNumber = "AP-MAC-NAND-256G",
            icNote = "Intel MacBook board with T2 security IC + soldered LPDDR RAM + Apple NAND chips."
        ),
        LaptopModelEntry(
            id = "lap_mac_pro_intel",
            brand = "Apple MacBook",
            modelName = "MacBook Pro 13\"/16\" A1708 / A1989 / A2141 (Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5 / i7 / i9 (6th–9th Gen)",
            chipsetOrPch = "Intel H/U-Series + Discrete Radeon Pro + Soldered NAND",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "Soldered 16GB/32GB LPDDR4",
            storageType = "Soldered Apple PCIe NAND (256GB–1TB)",
            decodePartNumber = "AP-MAC-NAND-512G",
            icNote = "High-value scrap logic board: harvest Apple NAND chips + soldered RAM + Intel CPU/Radeon."
        ),

        // --- ASUS / ACER / SURFACE / CHROMEBOOK INTEL ---
        LaptopModelEntry(
            id = "lap_asus_x515_intel",
            brand = "Asus",
            modelName = "Asus VivoBook 15 X515 / X509 Intel",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i3-1005G1 / i5-1135G7",
            chipsetOrPch = "Intel Ice/Tiger Lake Thin Board",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "4GB Soldered DDR4 + 1 Slot",
            storageType = "M.2 NVMe + SATA",
            decodePartNumber = "W25Q128JVPIM",
            icNote = "Thin single-package consumer Asus board -> Laptop Without Green IC unless discrete GPU present."
        ),
        LaptopModelEntry(
            id = "lap_asus_rog_intel",
            brand = "Asus",
            modelName = "Asus ROG Strix G15 / TUF F15 Intel",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i7-10750H / i7-12700H",
            chipsetOrPch = "Intel HM470/HM670 Green PCH + RTX GPU",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR4 / DDR5 SO-DIMM",
            storageType = "Dual M.2 NVMe",
            decodePartNumber = "W25Q256JVEIQ",
            icNote = "Discrete Intel PCH + RTX graphics die + VRAM chips make it strong Green IC scrap."
        ),
        LaptopModelEntry(
            id = "lap_acer_aspire_intel",
            brand = "Acer",
            modelName = "Acer Aspire 5 A515 / Swift 3 Intel",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-8265U / i5-1135G7 / i5-1235U",
            chipsetOrPch = "Intel Whiskey/Tiger/Alder Lake U-Series",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR4 SO-DIMM",
            storageType = "M.2 NVMe 2280",
            decodePartNumber = "W25Q128JVPIM",
            icNote = "8th–11th Gen Aspire 5 boards fall in Green IC; 12th/13th Gen ultra-thin revisions drop to Without Green."
        ),
        LaptopModelEntry(
            id = "lap_surf_laptop5",
            brand = "Microsoft Surface",
            modelName = "Microsoft Surface Laptop 3/4/5 & Pro 8/9 (Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-1135G7 / i5-1235U (Evo)",
            chipsetOrPch = "Intel High-Density Compact PCB + BGA SSD",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "Soldered 8GB/16GB LPDDR4X",
            storageType = "Removable M.2 2230 / Soldered BGA SSD",
            decodePartNumber = "KBG40ZNS256G",
            icNote = "Compact low-weight Intel board; main value comes from soldered LPDDR RAM + Kioxia/SK Hynix BGA SSD."
        ),
        LaptopModelEntry(
            id = "lap_cb_dell3100_intel",
            brand = "Chromebook",
            modelName = "Dell Chromebook 3100 / HP 11 G8 EE (Intel Celeron)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Celeron N4020 / N4120",
            chipsetOrPch = "Intel Gemini Lake Single SoC + Soldered eMMC",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "Soldered 4GB LPDDR4",
            storageType = "32GB / 64GB On-Board BGA-153 eMMC",
            decodePartNumber = "KLMBG4GEAC-B001",
            icNote = "Even though CPU is Intel Celeron, N-series Chromebooks have NO Green PCH IC -> Without Green IC + eMMC recovery."
        ),
        LaptopModelEntry(
            id = "lap_len_11e_intel",
            brand = "Chromebook",
            modelName = "Lenovo 100e / 300e Gen 2 / Acer C740 (Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Celeron N4000 / 3205U",
            chipsetOrPch = "Single-Die SoC + On-Board eMMC/BGA",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "Soldered 4GB LPDDR4",
            storageType = "32GB / 64GB eMMC",
            decodePartNumber = "KLMCG8GE4A-A001",
            icNote = "Mass school Chromebook lots in Pakpattan/Lahore; priced under Without Green IC + 32GB/64GB eMMC chip."
        ),

        // --- HP / COMPAQ OLD & VINTAGE INTEL ---
        LaptopModelEntry(
            id = "lap_hp_cq40_intel_old",
            brand = "HP",
            modelName = "Compaq Presario CQ40 / CQ56 / CQ60 / CQ61 / HP G60 (Old Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Pentium Dual-Core T4200 / Core 2 Duo",
            chipsetOrPch = "Intel GL40 / GM45 Northbridge + ICH9M Southbridge",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q32JVSSIQ",
            icNote = "CAUTION: Same CQ40/CQ61 body also came in AMD! Intel variant has Socket-P Intel CPU + GM45 Green BGA."
        ),
        LaptopModelEntry(
            id = "lap_hp_dv6_intel_old",
            brand = "HP",
            modelName = "HP Pavilion dv4 / dv5 / dv6 / dv7 (Old Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core 2 Duo / 1st–2nd Gen Core i5/i7",
            chipsetOrPch = "Intel PM45 / HM55 / HM65 + NVIDIA/ATI dGPU",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA (Dual Bay on dv7)",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "Heavy old dv6 multimedia board: Socketed Intel i5/i7 CPU + Green PCH + dedicated Radeon/GeForce GPU die."
        ),
        LaptopModelEntry(
            id = "lap_hp_8440p_old",
            brand = "HP",
            modelName = "HP EliteBook 6930p / 8440p / 8540p / ProBook 4510s–4530s (Old)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core 2 Duo / 1st–2nd Gen Core i5-520M / 2410M",
            chipsetOrPch = "Intel GM45 / QM57 / HM65 Green BGA PCH",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "Iconic silver-chassis Hall Road wholesale lot boards; high gold-finger density + Green Intel QM57/HM65."
        ),
        LaptopModelEntry(
            id = "lap_hp_6460b_old",
            brand = "HP",
            modelName = "HP ProBook 6460b / 6470b / 6560b / Folio 13 (Old)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i5-2410M / i5-3320M (2nd/3rd Gen)",
            chipsetOrPch = "Intel QM67 / HM76 Green BGA PCH",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR3 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA / mSATA",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "6460b/6470b (ending in '0') are Intel Green IC boards; 6465b (ending in '5') are AMD Non-Intel!"
        ),
        LaptopModelEntry(
            id = "lap_hp_mini110_old",
            brand = "HP",
            modelName = "HP Mini 110 / 210 / 2140 / Compaq Mini CQ10 (Old Netbook)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Atom N270 / N450 / N455 (Legacy)",
            chipsetOrPch = "Intel 945GSE / NM10 Tiny Netbook Board",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q32JVSSIQ",
            icNote = "Old mini netbook PCB with tiny Atom die & zero large Green PCH -> Laptop Without Green IC."
        ),

        // --- IBM / LENOVO OLD & VINTAGE INTEL ---
        LaptopModelEntry(
            id = "lap_ibm_t42_old",
            brand = "Lenovo",
            modelName = "IBM ThinkPad T40 / T42 / T43 / R51 / X41 (Vintage Old)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Pentium M Banias / Dothan (Vintage 2003–2005)",
            chipsetOrPch = "Intel 855PM / 915PM Northbridge + ICH4/ICH6-M",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR1 / DDR2 SO-DIMM + Socketed CPU",
            storageType = "IDE PATA 2.5\"",
            decodePartNumber = "W25Q32JVSSIQ",
            icNote = "Heavy vintage IBM multi-layer board with ATI Mobility Radeon + 2 big Intel BGA bridges = rich gold yield."
        ),
        LaptopModelEntry(
            id = "lap_len_t60_old",
            brand = "Lenovo",
            modelName = "Lenovo ThinkPad T60 / T61 / R61 / X61 (Old)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core Duo T2400 / Core 2 Duo T7500",
            chipsetOrPch = "Intel 945GM / GM965 + ICH8M + Quadro NVS",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q32JVSSIQ",
            icNote = "Legendary heavy ThinkPad scrap PCB with dual Intel BGA ICs + Socketed Core 2 Duo CPU."
        ),
        LaptopModelEntry(
            id = "lap_len_t400_old",
            brand = "Lenovo",
            modelName = "Lenovo ThinkPad T400 / T410 / T420 / X200 / X220 (Old)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core 2 Duo P8600 / Core i5-520M / i5-2520M",
            chipsetOrPch = "Intel GM45 / QM57 / QM67 Green BGA PCH",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR3 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA / mSATA",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "Bulk corporate scrap staple in Lahore/Karachi; intact Intel Green PCH + Realtek LAN + socketed i5."
        ),
        LaptopModelEntry(
            id = "lap_len_g560_old",
            brand = "Lenovo",
            modelName = "Lenovo G560 / G570 / G580 / G50-70 / B570 / Z570 (Old Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i3/i5 (1st–4th Gen)",
            chipsetOrPch = "Intel HM55 / HM65 / HM76 Green PCH",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR3 / DDR3L SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "MX25L12873F",
            icNote = "High-volume consumer Lenovo old boards; Intel HM PCH + NVIDIA GeForce GT GPU on Z570/G580 models."
        ),

        // --- TOSHIBA / SONY VAIO / SAMSUNG / FUJITSU / PANASONIC OLD INTEL ---
        LaptopModelEntry(
            id = "lap_tosh_l500_old",
            brand = "Toshiba",
            modelName = "Toshiba Satellite L300 / L500 / L650 / L755 / A300 (Old Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core 2 Duo / 1st–2nd Gen Core i3/i5",
            chipsetOrPch = "Intel GM965 / GL40 / HM55 / HM65 Green PCH",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "Look for model number WITHOUT 'D' suffix (L650/L755 = Intel Green IC; L655D/L755D = AMD Non-Intel!)."
        ),
        LaptopModelEntry(
            id = "lap_tosh_c640_old",
            brand = "Toshiba",
            modelName = "Toshiba Satellite C640 / C660 / C850 / Tecra R840 / Portege R830 (Old)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i3-380M / i5-2450M / i5-3320M",
            chipsetOrPch = "Intel HM55 / HM65 / QM77 Green BGA PCH",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR3 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA",
            decodePartNumber = "GD25Q64CSIG",
            icNote = "Very common Japan/UK import scrap lot; blue/green Toshiba PCB with Intel Green PCH & Realtek LAN."
        ),
        LaptopModelEntry(
            id = "lap_sony_vpceb_old",
            brand = "Sony VAIO",
            modelName = "Sony VAIO VGN-FW / NW / VPCEB / VPCEA / SVE15 (Old Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core 2 Duo / 1st–3rd Gen Core i3/i5/i7",
            chipsetOrPch = "Intel PM45 / HM55 / HM76 + ATI/NVIDIA dGPU",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA",
            decodePartNumber = "MX25L12873F",
            icNote = "Dense multi-layer Sony VAIO board; almost always carries dedicated Radeon/GeForce BGA GPU + Green Intel PCH."
        ),
        LaptopModelEntry(
            id = "lap_sam_r519_old",
            brand = "Samsung",
            modelName = "Samsung NP-R519 / NP-RV510 / NP300E5C / NP350V5C (Old Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Dual-Core T4300 / 2nd–3rd Gen Core i3/i5",
            chipsetOrPch = "Intel GL40 / HM65 / HM76 Green BGA PCH",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "Samsung old Intel series (NP300E/NP350); note NP305/NP355 are AMD Non-Intel."
        ),
        LaptopModelEntry(
            id = "lap_fujitsu_a530_old",
            brand = "Fujitsu / Panasonic",
            modelName = "Fujitsu Lifebook A530 / AH531 / E751 / E752 / S761 (Old Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core i3/i5 (1st–3rd Gen Japan Lot)",
            chipsetOrPch = "Intel HM55 / HM65 / QM67 / QM77 Green PCH",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR3 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA",
            decodePartNumber = "RTL8111H",
            icNote = "Heavy Japanese-grade Fujitsu PCB in Karachi container lots; top-tier Green IC + Socketed Intel i5."
        ),
        LaptopModelEntry(
            id = "lap_panasonic_cf_old",
            brand = "Fujitsu / Panasonic",
            modelName = "Panasonic Toughbook CF-19 / CF-30 / CF-31 / CF-53 (Old Rugged)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core 2 Duo / 2nd–4th Gen Core i5",
            chipsetOrPch = "Intel GM45 / QM67 / QM77 Rugged MIL-STD Green Board",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM",
            storageType = "2.5\" SATA Caddy",
            decodePartNumber = "W25Q128JVPIM",
            icNote = "Extra-thick gold-plated Toughbook logic board with dual Green Intel chips & heavy tantalum/MLCC caps."
        ),

        // --- ACER / ASUS / APPLE OLD & VINTAGE INTEL ---
        LaptopModelEntry(
            id = "lap_acer_5738_old",
            brand = "Acer",
            modelName = "Acer Aspire 4736 / 5738 / 5742 / 5750 / TravelMate 5740 (Old Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core 2 Duo / 1st–2nd Gen Core i3/i5",
            chipsetOrPch = "Intel GM45 / HM55 / HM65 Green PCH",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "Aspire 57xx series are Intel Green IC; watch out for 55xx series (Aspire 5536/5552) which are AMD Non-Intel!"
        ),
        LaptopModelEntry(
            id = "lap_acer_one_d250_old",
            brand = "Acer",
            modelName = "Acer Aspire One D250 / D255 / D270 / Gateway LT28 (Old Netbook)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Atom N270 / N450 / N2600 (Legacy)",
            chipsetOrPch = "Intel 945GSE / NM10 Mini Netbook PCB",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "GD25Q64CSIG",
            icNote = "Small 10.1-inch netbook PCB with soldered low-power Atom & tiny NM10 -> Without Green IC grade."
        ),
        LaptopModelEntry(
            id = "lap_asus_k52_old",
            brand = "Asus",
            modelName = "Asus K50IJ / K52F / K53E / X54C / A53S (Old Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core 2 Duo / 1st–3rd Gen Core i3/i5",
            chipsetOrPch = "Intel GL40 / HM55 / HM65 / HM76 Green BGA",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM + Socketed CPU",
            storageType = "2.5\" SATA",
            decodePartNumber = "MX25L12873F",
            icNote = "Old brown/green Asus full-size laptop motherboard with Green Intel PCH & optional GT 520M/610M GPU."
        ),
        LaptopModelEntry(
            id = "lap_mac_a1278_old",
            brand = "Apple MacBook",
            modelName = "MacBook White A1181 / Pro Unibody A1278 / A1286 (2006–2012 Old Intel)",
            chipType = LaptopChipType.INTEL,
            cpuPlatform = "Intel Core 2 Duo / 2nd–3rd Gen i5/i7 (Legacy)",
            chipsetOrPch = "Intel 945GM / NVIDIA MCP79 / Intel HM65/HM77 + GeForce GPU",
            greenIcGrade = LaptopGreenIcGrade.GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM (2 Slots)",
            storageType = "2.5\" SATA HDD/SSD",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "Heavy black/dark-green Apple Unibody logic board with gold contact pads + discrete NVIDIA/AMD GPU on 15\" A1286."
        ),

        // ============================================================
        // PART B: BGAIR INTEL CHIP WALY LAPTOPS (Non-Intel: AMD / Apple M-Series / ARM)
        // ============================================================
        // --- HP NON-INTEL (AMD RYZEN & LEGACY A-SERIES) ---
        LaptopModelEntry(
            id = "lap_hp_845g7",
            brand = "HP",
            modelName = "HP EliteBook 845 G7 / G8 (AMD Ryzen PRO)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 5 PRO 4650U / 5650U",
            chipsetOrPch = "No Intel Chip • AMD Renoir/Cezanne Single SoC",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR4 SO-DIMM (2 Slots)",
            storageType = "M.2 NVMe 2280",
            decodePartNumber = "W25Q128JVPIM",
            icNote = "Bgair Intel chip (AMD Ryzen PRO): single-die CPU/PCH SoC -> Laptop Without Green IC KG grade."
        ),
        LaptopModelEntry(
            id = "lap_hp_845g10",
            brand = "HP",
            modelName = "HP EliteBook 845 G9 / G10 (AMD Ryzen 7040)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 7 PRO 6850U / 7840U",
            chipsetOrPch = "No Intel Chip • AMD Zen 3+/Zen 4 Single SoC",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR5 SO-DIMM",
            storageType = "M.2 PCIe Gen4 NVMe",
            decodePartNumber = "W25Q256JVEIQ",
            icNote = "Zero Intel chips on board; separate DDR5 RAM sticks & Gen4 NVMe before PCB scrapping."
        ),
        LaptopModelEntry(
            id = "lap_hp_445g8",
            brand = "HP",
            modelName = "HP ProBook 445 G7 / G8 / 455 G9 (AMD)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 5 4500U / 5600U / 5625U",
            chipsetOrPch = "No Intel Chip • AMD Single-Chip Mobile APU",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR4 SO-DIMM",
            storageType = "M.2 NVMe",
            decodePartNumber = "GD25Q128CSIG",
            icNote = "AMD APU board without Intel Green PCH; graded as Laptop Without Green IC."
        ),
        LaptopModelEntry(
            id = "lap_hp_envy_x360_amd",
            brand = "HP",
            modelName = "HP Envy x360 13 / Pavilion Aero 13 (AMD Ryzen)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 5 5500U / Ryzen 7 5800U / 7735U",
            chipsetOrPch = "No Intel Chip • Ultra-Thin AMD APU",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "Soldered 8GB/16GB LPDDR4X",
            storageType = "M.2 NVMe 2280",
            decodePartNumber = "W25Q128JVPIM",
            icNote = "Very lightweight ultra-thin board with NO Intel PCH; pull M.2 SSD separately."
        ),
        LaptopModelEntry(
            id = "lap_hp_victus_amd",
            brand = "HP",
            modelName = "HP Victus 15 / 16 & Omen 15 (AMD Ryzen Gaming)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 5 5600H / Ryzen 7 7840HS",
            chipsetOrPch = "No Intel Chip • AMD APU + NVIDIA RTX / Radeon dGPU",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR4 / DDR5 SO-DIMM",
            storageType = "M.2 NVMe",
            decodePartNumber = "W25Q256JVEQ",
            icNote = "Has NO Intel chip, but intact NVIDIA RTX GPU + GDDR6 VRAM chips give higher resale than plain office AMD."
        ),
        LaptopModelEntry(
            id = "lap_hp_g6_amd",
            brand = "HP",
            modelName = "HP Pavilion G6 / 15-af / 255 G7 (Legacy AMD A6/A8)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD A4 / A6 / A8 / E2 APU",
            chipsetOrPch = "No Intel Chip • AMD A70M FCH / Carrizo-L",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR3 / DDR4 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "Old budget AMD laptops; zero Intel silicon -> standard Laptop Without Green IC KG rate."
        ),

        // --- DELL NON-INTEL ---
        LaptopModelEntry(
            id = "lap_dell_5425_amd",
            brand = "Dell",
            modelName = "Dell Latitude 5425 / Inspiron 5415 / 5515 (AMD)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 5 5500U / Ryzen 7 5700U",
            chipsetOrPch = "No Intel Chip • AMD Lucienne APU",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR4 SO-DIMM (2 Slots)",
            storageType = "M.2 2230 / 2280 NVMe",
            decodePartNumber = "W25Q128JVPIM",
            icNote = "Looks identical to Dell Latitude 5420 body outside, but inside has AMD Ryzen (no Intel chip!)."
        ),
        LaptopModelEntry(
            id = "lap_dell_3525_amd",
            brand = "Dell",
            modelName = "Dell Inspiron 3505 / 3525 / Vostro 3515 (AMD)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Athlon Silver 3050U / Ryzen 5 5625U",
            chipsetOrPch = "No Intel Chip • AMD Single-Chip PCB",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR4 SO-DIMM",
            storageType = "M.2 NVMe",
            decodePartNumber = "GD25Q128CSIG",
            icNote = "Bgair Intel budget Dell board; always verify Ryzen/Athlon stamp on cooling fan/CPU die."
        ),
        LaptopModelEntry(
            id = "lap_dell_g15_amd",
            brand = "Dell",
            modelName = "Dell G15 5515 / 5525 / 5535 (AMD Ryzen Edition)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 7 5800H / 6800H / 7840HS",
            chipsetOrPch = "No Intel Chip • AMD APU + RTX dGPU",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR4 / DDR5 SO-DIMM",
            storageType = "Dual M.2 NVMe",
            decodePartNumber = "W25Q256JVEIQ",
            icNote = "Non-Intel gaming board; dGPU & dual VRMs still carry solid copper/gold recovery."
        ),

        // --- LENOVO NON-INTEL ---
        LaptopModelEntry(
            id = "lap_len_t495_amd",
            brand = "Lenovo",
            modelName = "Lenovo ThinkPad T495 / T14 Gen 1–3 (AMD Ryzen)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 5 PRO 3500U / 4650U / 6650U",
            chipsetOrPch = "No Intel Chip • AMD PRO Single SoC",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "Soldered DDR4/LPDDR5 + Optional Slot",
            storageType = "M.2 2280 NVMe",
            decodePartNumber = "W25Q128JVPIM",
            icNote = "CRITICAL MANDI CHECK: T14 Intel = Green IC, T14 AMD = No Intel Chip! Check CPU marking before buying."
        ),
        LaptopModelEntry(
            id = "lap_len_ideapad3_amd",
            brand = "Lenovo",
            modelName = "Lenovo IdeaPad 3 / IdeaPad 5 / Flex 5 (AMD Ryzen)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 3 5300U / Ryzen 5 5500U / 7520U",
            chipsetOrPch = "No Intel Chip • AMD Mendocino/Lucienne APU",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "4GB/8GB Soldered DDR4/LPDDR5",
            storageType = "M.2 2242 / 2280 NVMe",
            decodePartNumber = "MX25L12873F",
            icNote = "Bgair Intel consumer Lenovo series; soldered RAM chips add slight BGA weight only."
        ),
        LaptopModelEntry(
            id = "lap_len_legion5_amd",
            brand = "Lenovo",
            modelName = "Lenovo Legion 5 / Legion Slim 7 (AMD Ryzen)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 7 5800H / 6800H / 7735HS",
            chipsetOrPch = "No Intel Chip • AMD APU + NVIDIA RTX dGPU",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR4 / DDR5 SO-DIMM",
            storageType = "Dual M.2 NVMe",
            decodePartNumber = "W25Q256JVEQ",
            icNote = "Non-Intel gaming board; separate RTX dGPU & GDDR6 VRAM chips when grading dead boards."
        ),

        // --- APPLE SILICON NON-INTEL (M1 / M2 / M3 / M4) ---
        LaptopModelEntry(
            id = "lap_mac_m1_air",
            brand = "Apple MacBook",
            modelName = "MacBook Air 13\" M1 A2337 (Apple Silicon)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "Apple M1 Custom ARM SoC (No Intel Chip)",
            chipsetOrPch = "No Intel Chip • Apple Unified SoC + PoP LPDDR4X",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "8GB / 16GB On-Package Unified LPDDR4X",
            storageType = "Soldered Apple BGA PCIe NAND (256GB/512GB)",
            decodePartNumber = "AP-MAC-NAND-256G",
            icNote = "ZERO Intel chip inside! Value lies in desoldered Apple 256GB/512GB NAND chips + gold multi-layer board."
        ),
        LaptopModelEntry(
            id = "lap_mac_m2_m3_air",
            brand = "Apple MacBook",
            modelName = "MacBook Air 13\"/15\" M2 (A2681) & M3 (A3113)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "Apple M2 / M3 ARM SoC (No Intel Chip)",
            chipsetOrPch = "No Intel Chip • Apple Silicon Unified Architecture",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "On-Package LPDDR5 Unified",
            storageType = "Soldered Apple PCIe NVMe NAND (256GB–1TB)",
            decodePartNumber = "AP-MAC-M3-512G",
            icNote = "Non-Intel MacBook; harvest Apple NAND ICs (AP-MAC-M3-512G / 1TB) at piece SSD rates!"
        ),
        LaptopModelEntry(
            id = "lap_mac_pro_m_series",
            brand = "Apple MacBook",
            modelName = "MacBook Pro 14\"/16\" M1 Pro / M2 Pro / M3 Max / M4",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "Apple M1/M2/M3/M4 Pro & Max (No Intel Chip)",
            chipsetOrPch = "No Intel Chip • High-Layer Apple Silicon Board",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "On-Package High-Bandwidth LPDDR5",
            storageType = "Multi-Chip Apple PCIe NVMe (512GB–2TB)",
            decodePartNumber = "AP-MAC-M3-1TB",
            icNote = "Bgair Intel flagship MacBook board; contains 2–4 high-value Apple NAND ICs worth Rs. 3,000–10,000."
        ),

        // --- ASUS / ACER NON-INTEL ---
        LaptopModelEntry(
            id = "lap_asus_tuf_a15",
            brand = "Asus",
            modelName = "Asus TUF Gaming A15 / A17 (AMD Ryzen)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 5 4600H / Ryzen 7 6800H / 7735HS",
            chipsetOrPch = "No Intel Chip • AMD APU + RTX Graphics",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR4 / DDR5 SO-DIMM",
            storageType = "Dual M.2 NVMe",
            decodePartNumber = "W25Q256JVEIQ",
            icNote = "Non-Intel TUF 'A' series (Intel version is TUF 'F' series). Always check F vs A suffix!"
        ),
        LaptopModelEntry(
            id = "lap_asus_g14_amd",
            brand = "Asus",
            modelName = "Asus ROG Zephyrus G14 / VivoBook 15 OLED (AMD)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 7 5800HS / Ryzen 9 7940HS",
            chipsetOrPch = "No Intel Chip • Compact AMD High-Density Board",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "Soldered DDR4/LPDDR5 + 1 Slot",
            storageType = "M.2 NVMe",
            decodePartNumber = "KUS040202M-B000",
            icNote = "Bgair Intel high-spec AMD board; watch for soldered GPU/RAM chips."
        ),
        LaptopModelEntry(
            id = "lap_acer_nitro_amd",
            brand = "Acer",
            modelName = "Acer Nitro 5 AN515-44 / AN515-45 / Aspire 3 (AMD)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 5 4600H / 5600H / 7320U",
            chipsetOrPch = "No Intel Chip • AMD Single SoC",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR4 SO-DIMM / Soldered LPDDR5",
            storageType = "Dual M.2 NVMe + SATA",
            decodePartNumber = "GD25Q128CSIG",
            icNote = "Acer AN515-4x models are AMD (Non-Intel); AN515-5x models are Intel."
        ),

        // --- MICROSOFT SURFACE & CHROMEBOOK NON-INTEL (AMD / SNAPDRAGON / MEDIATEK) ---
        LaptopModelEntry(
            id = "lap_surf_amd_arm",
            brand = "Microsoft Surface",
            modelName = "Surface Laptop 4/5 (AMD) & Surface Laptop 7 (Snapdragon X)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Ryzen 5 4680U / Qualcomm Snapdragon X Elite",
            chipsetOrPch = "No Intel Chip • AMD Surface Edition / ARM SoC",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "Soldered LPDDR4X / LPDDR5X",
            storageType = "M.2 2230 NVMe / BGA UFS",
            decodePartNumber = "HFM256GDJTNG",
            icNote = "Bgair Intel Surface models; ARM Snapdragon X Edition shares mobile-style UFS/BGA PMIC architecture."
        ),
        LaptopModelEntry(
            id = "lap_cb_arm_mtk",
            brand = "Chromebook",
            modelName = "Lenovo Chromebook Duet / Acer Spin 311 / HP Chromebook (ARM/MTK)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "MediaTek Kompanio MT8183 / Snapdragon 7c (No Intel)",
            chipsetOrPch = "No Intel Chip • Mobile ARM Board + eMCP/eMMC",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "Soldered 4GB LPDDR4X",
            storageType = "64GB / 128GB eMMC / eMCP",
            decodePartNumber = "KMRH60014A-B614",
            icNote = "Built like a smartphone board! Value comes from 64GB/128GB eMCP/eMMC IC (Rs. 1,250–4,700) rather than laptop KG."
        ),

        // --- OLD & VINTAGE BGAIR INTEL LAPTOPS (Legacy AMD Turion/Athlon/E-Series & Apple PowerPC) ---
        LaptopModelEntry(
            id = "lap_hp_cq40_amd_old",
            brand = "HP",
            modelName = "Compaq Presario CQ40 / CQ56 / CQ60 / CQ61 (Old AMD)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Turion X2 RM-70 / Athlon II M300 / V120 (Old)",
            chipsetOrPch = "No Intel Chip • NVIDIA MCP67M / AMD M780G + SB700",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q32JVSSIQ",
            icNote = "Old CQ40/CQ61 AMD board: visually close to Intel CQ40, but has AMD Turion/Athlon socket -> Without Green IC."
        ),
        LaptopModelEntry(
            id = "lap_hp_dv6_amd_old",
            brand = "HP",
            modelName = "HP Pavilion dv4 / dv5 / dv6 / ProBook 4515s / 6465b (Old AMD)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Turion II / Phenom II N930 / A6-3400M (Old)",
            chipsetOrPch = "No Intel Chip • AMD RS880M + SB820M + Radeon HD",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "HP 4515s/4525s/6465b ('5' suffix) & dv5/dv6 AMD boards carry zero Intel chips -> Without Green IC KG grade."
        ),
        LaptopModelEntry(
            id = "lap_hp_dm1_amd_old",
            brand = "HP",
            modelName = "HP Pavilion dm1 / Mini 311 / 250 G1 / 255 G2–G5 (Old AMD E-Series)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD E-350 / E1-2100 / A4-5000 APU (No Intel)",
            chipsetOrPch = "No Intel Chip • AMD Brazos / Kabini FCH Single APU",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR3 / DDR3L SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "GD25Q64CSIG",
            icNote = "Low-power old AMD E1/E2 boards common in used laptop crates -> standard Laptop Without Green IC."
        ),
        LaptopModelEntry(
            id = "lap_dell_1501_amd_old",
            brand = "Dell",
            modelName = "Dell Inspiron 1501 / M5010 / M5030 / Vostro 1000 (Old AMD)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Turion 64 X2 / Athlon II P320 / E1-1200 (Old)",
            chipsetOrPch = "No Intel Chip • ATI Radeon Xpress 1150 / M880G",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q32JVSSIQ",
            icNote = "Dell M5010 looks identical to Intel N5010 outside, but inside is AMD Athlon/Phenom (No Intel Chip!)."
        ),
        LaptopModelEntry(
            id = "lap_len_g565_amd_old",
            brand = "Lenovo",
            modelName = "Lenovo G465 / G565 / G575 / G50-45 / ThinkPad E425 / E535 (Old AMD)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Athlon II / E-350 / A6-6310 / A8-4500M (Old)",
            chipsetOrPch = "No Intel Chip • AMD FCH Hudson-M1 / Kabini APU",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR3 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "MX25L12873F",
            icNote = "Lenovo models ending in '5' (G465/G565/G575/G50-45/E425) are AMD Non-Intel boards."
        ),
        LaptopModelEntry(
            id = "lap_tosh_c655d_amd_old",
            brand = "Toshiba",
            modelName = "Toshiba Satellite L500D / L655D / C655D / C850D / L755D (Old AMD)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Turion II / E-300 / C-50 / A6-3400M (No Intel)",
            chipsetOrPch = "No Intel Chip • AMD M880G / Hudson FCH",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR3 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "W25Q64JVSSIQ",
            icNote = "MANDI RULE: Any Toshiba Satellite ending with 'D' (C655D, L655D, C850D) is Bgair Intel (AMD)!"
        ),
        LaptopModelEntry(
            id = "lap_acer_5536_amd_old",
            brand = "Acer",
            modelName = "Acer Aspire 5536 / 5552 / 5250 / eMachines E640 / Gateway NV53 (Old AMD)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Athlon X2 QL-64 / Phenom II / C-60 / E-350 (Old)",
            chipsetOrPch = "No Intel Chip • AMD RS780M / A50M FCH",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR2 / DDR3 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "GD25Q64CSIG",
            icNote = "Classic old AMD scrap boards (Aspire 55xx / eMachines E640/E642); no Intel PCH -> Without Green IC."
        ),
        LaptopModelEntry(
            id = "lap_asus_k53u_amd_old",
            brand = "Asus",
            modelName = "Asus K50AF / K53U / X54H-AMD / X55U / F555L-AMD (Old AMD)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD Athlon II / C-50 / E-450 / A4-5000 (No Intel)",
            chipsetOrPch = "No Intel Chip • AMD Hudson M1/M3 APU PCB",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR3 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "RTL8111H",
            icNote = "Old brown Asus AMD boards (K53U / X55U); separate DDR3 RAM & DVD/SATA drive before KG weigh."
        ),
        LaptopModelEntry(
            id = "lap_sony_sam_amd_old",
            brand = "Sony VAIO",
            modelName = "Sony VAIO VPCYB / VPCEE / SVE151-AMD & Samsung NP305E5A (Old AMD)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "AMD E-350 / Athlon II P340 / A6-3420M (Old)",
            chipsetOrPch = "No Intel Chip • AMD Sabine / Brazos Non-Intel",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "DDR3 SO-DIMM",
            storageType = "2.5\" SATA",
            decodePartNumber = "ALC256",
            icNote = "Bgair Intel Sony VAIO 'EE/YB' & Samsung '305/355' AMD boards; graded as Laptop Without Green IC."
        ),
        LaptopModelEntry(
            id = "lap_mac_ibook_g4_old",
            brand = "Apple MacBook",
            modelName = "Apple iBook G3 / G4 & PowerBook G4 (A1054 / A1106 — Vintage PowerPC)",
            chipType = LaptopChipType.NON_INTEL,
            cpuPlatform = "IBM / Motorola PowerPC G3 / G4 RISC (Pre-Intel Vintage)",
            chipsetOrPch = "No Intel Chip • Apple Intrepid / UniNorth + ATI Radeon 9200/9700",
            greenIcGrade = LaptopGreenIcGrade.WITHOUT_GREEN_IC,
            ramType = "PC133 / DDR1 SO-DIMM",
            storageType = "IDE Ultra-ATA 2.5\"",
            decodePartNumber = "IS25LP128F",
            icNote = "Rare pre-2006 Apple PowerPC board (no Intel silicon inside); high-layer vintage PCB + ATI GPU."
        )
    )

    fun searchModels(
        chipType: LaptopChipType,
        brand: String,
        greenGrade: LaptopGreenIcGrade,
        query: String,
        cityRates: List<ScrapRateItem> = ScrapRepository.rates.value
    ): List<ResolvedLaptopModel> {
        val q = query.trim().lowercase()
        val rateById = cityRates.associateBy { it.id }

        return models.filter { entry ->
            val matchChipType = chipType == LaptopChipType.ALL || entry.chipType == chipType
            val matchBrand = brand == "All Brands" || entry.brand.equals(brand, ignoreCase = true)
            val matchGrade = greenGrade == LaptopGreenIcGrade.ALL || entry.greenIcGrade == greenGrade
            val matchQuery = q.isEmpty() ||
                entry.modelName.lowercase().contains(q) ||
                entry.brand.lowercase().contains(q) ||
                entry.cpuPlatform.lowercase().contains(q) ||
                entry.chipsetOrPch.lowercase().contains(q) ||
                entry.decodePartNumber.lowercase().contains(q) ||
                entry.ramType.lowercase().contains(q) ||
                entry.storageType.lowercase().contains(q) ||
                entry.icNote.lowercase().contains(q)

            matchChipType && matchBrand && matchGrade && matchQuery
        }.map { entry ->
            val linkedItem = rateById[entry.greenIcGrade.catalogRateId]
            val boardRate = linkedItem?.pricePkr ?: entry.greenIcGrade.fallbackPricePerKgPkr
            val decodedIc = IcDecoderEngine.decode(entry.decodePartNumber)
            ResolvedLaptopModel(
                entry = entry,
                liveBoardRatePerKgPkr = boardRate,
                linkedBoardRateItem = linkedItem,
                decodedIcValuePkr = decodedIc.scrapValuePkr
            )
        }
    }
}
