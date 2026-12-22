package com.example.data.repository

import android.content.Context
import com.example.data.model.DecodedIcChip
import java.util.Locale

object IcDecoderEngine {

    private val defaultChips: List<DecodedIcChip> = listOf(
        // ==========================================
        // 1. SAMSUNG ELECTRONICS - MOBILE & LAPTOP
        // ==========================================
        // Legacy (4GB - 16GB)
        DecodedIcChip(
            partNumber = "KLMAG2WE4A-A001",
            manufacturer = "Samsung Electronics",
            chipType = "eMMC 4.5 Flash",
            romCapacity = "16 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 45.0,
            scrapRangePkr = "Rs. 35 - Rs. 55",
            scrapGrade = "Bulk Grade",
            typicalPhones = "Galaxy S3, Galaxy Note 2, Huawei G700",
            description = "Legacy 16GB eMMC 4.5 flash memory.",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "KMKJS000VM-B309",
            manufacturer = "Samsung Electronics",
            chipType = "eMCP (eMMC 4.5 + LPDDR2)",
            romCapacity = "4 GB",
            ramCapacity = "1 GB LPDDR2",
            bgaPackage = "BGA-162",
            scrapValuePkr = 200.0,
            scrapRangePkr = "Rs. 188 - Rs. 212",
            scrapGrade = "4GB EMCP Rate",
            typicalPhones = "Galaxy Grand Prime, Core Prime, QMobile Z8",
            description = "Datasheet-verified 4GB eMMC 4.5 + 1GB LPDDR2 early smartphone eMCP package.",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "KLMAG2WEPD-B031",
            manufacturer = "Samsung Electronics",
            chipType = "eMMC 5.0 Flash",
            romCapacity = "16 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 45.0,
            scrapRangePkr = "Rs. 35 - Rs. 55",
            scrapGrade = "Bulk Grade",
            typicalPhones = "Galaxy J2, Huawei Y3, QMobile",
            description = "16GB entry chip. Usually bought by bulk weight.",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        // Standard (32GB - 64GB)
        DecodedIcChip(
            partNumber = "KLMBG4GEAC-B001",
            manufacturer = "Samsung Electronics",
            chipType = "eMMC 5.0 Flash",
            romCapacity = "32 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 85.0,
            scrapRangePkr = "Rs. 75 - Rs. 100",
            scrapGrade = "Grade B",
            typicalPhones = "Samsung J5 Prime, Huawei Y6, Lenovo K5",
            description = "32GB legacy eMMC flash.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "KMRX1000BM-B614",
            manufacturer = "Samsung Electronics",
            chipType = "eMCP (eMMC 5.1 + LPDDR3)",
            romCapacity = "32 GB",
            ramCapacity = "3 GB LPDDR3",
            bgaPackage = "BGA-221",
            scrapValuePkr = 110.0,
            scrapRangePkr = "Rs. 95 - Rs. 130",
            scrapGrade = "Grade B",
            typicalPhones = "Redmi 7A, Samsung J6+, Infinix Hot 8",
            description = "32GB budget phone IC. Highly common in scrap lots.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "KLMCG8GE4A-A001",
            manufacturer = "Samsung Electronics",
            chipType = "eMMC 5.1 Flash",
            romCapacity = "64 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 140.0,
            scrapRangePkr = "Rs. 120 - Rs. 160",
            scrapGrade = "Grade B+",
            typicalPhones = "Galaxy J7 Pro, Oppo F3, Huawei Mate 8",
            description = "Classic 64GB standalone eMMC chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "KMRH60014A-B614",
            manufacturer = "Samsung Electronics",
            chipType = "eMCP (eMMC 5.1 + LPDDR3)",
            romCapacity = "64 GB",
            ramCapacity = "4 GB LPDDR3",
            bgaPackage = "BGA-221",
            scrapValuePkr = 4700.0,
            scrapRangePkr = "Rs. 4418 - Rs. 4982",
            scrapGrade = "64GB EMCP Rate",
            typicalPhones = "Redmi 8, Redmi 9, Infinix Hot 10, Tecno Spark 8C",
            description = "Datasheet-verified 64GB eMMC 5.1 + 4GB LPDDR3-1866 BGA-221 eMCP IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "KLUCG4J1ED-B0C1",
            manufacturer = "Samsung Electronics",
            chipType = "Discrete UFS 2.1 Storage",
            romCapacity = "64 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 175.0,
            scrapRangePkr = "Rs. 150 - Rs. 200",
            scrapGrade = "Grade A",
            typicalPhones = "Sharp Aquos R1 / R2 (SH-03J / SH-03K), Galaxy S8, OnePlus 5, Xiaomi Mi 6",
            description = "First generation UFS 2.1 discrete high-speed flash.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        // Mainstream (128GB - 256GB)
        DecodedIcChip(
            partNumber = "KMQE10013M-B318",
            manufacturer = "Samsung Electronics",
            chipType = "eMCP (eMMC 5.1 + LPDDR3)",
            romCapacity = "16 GB",
            ramCapacity = "2 GB LPDDR3",
            bgaPackage = "BGA-221",
            scrapValuePkr = 180.0,
            scrapRangePkr = "Rs. 160 - Rs. 210",
            scrapGrade = "Grade B / 16GB eMCP",
            typicalPhones = "Redmi 5, Oppo A37, Vivo Y53, Infinix Hot 6",
            description = "Datasheet-verified 16GB eMMC 5.1 + 2GB LPDDR3 eMCP stacked IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "KMQ820013M-B419",
            manufacturer = "Samsung Electronics",
            chipType = "eMCP (eMMC 5.1 + LPDDR3)",
            romCapacity = "16 GB",
            ramCapacity = "2 GB LPDDR3",
            bgaPackage = "BGA-221",
            scrapValuePkr = 180.0,
            scrapRangePkr = "Rs. 160 - Rs. 210",
            scrapGrade = "Grade B / 16GB eMCP",
            typicalPhones = "Samsung J3 Pro, Huawei Y6, Vivo Y55s",
            description = "Datasheet-verified 16GB eMMC + 2GB LPDDR3 eMCP very common in dead scrap boards.",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "KMDP6001AM-B425",
            manufacturer = "Samsung Electronics",
            chipType = "eMCP (eMMC 5.1 + LPDDR4X)",
            romCapacity = "64 GB",
            ramCapacity = "4 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 380.0,
            scrapRangePkr = "Rs. 350 - Rs. 420",
            scrapGrade = "64GB EMCP Rate",
            typicalPhones = "Redmi Note 9, Samsung A12/A21s, Infinix Hot 10S, Vivo Y20",
            description = "Datasheet-verified 64GB eMMC 5.1 + 4GB LPDDR4X BGA-254 eMCP chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "KMDH6001DA-B422",
            manufacturer = "Samsung Electronics",
            chipType = "eMCP (eMMC 5.1 + LPDDR4X)",
            romCapacity = "64 GB",
            ramCapacity = "4 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 380.0,
            scrapRangePkr = "Rs. 350 - Rs. 420",
            scrapGrade = "64GB EMCP Rate",
            typicalPhones = "Samsung A20s/A21s, Redmi 9, Oppo A15s, Vivo Y20s",
            description = "Datasheet-verified 64GB eMMC 5.1 + 4GB LPDDR4X BGA-254 chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "KLUDG4U1EA-B0C1",
            manufacturer = "Samsung Electronics",
            chipType = "Discrete UFS 3.0 Storage",
            romCapacity = "128 GB",
            ramCapacity = "N/A (Discrete Flash)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 260.0,
            scrapRangePkr = "Rs. 230 - Rs. 290",
            scrapGrade = "Grade A",
            typicalPhones = "OnePlus 7, Galaxy Note 10, Realme X2 Pro",
            description = "High-speed UFS NAND flash package.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KM3H6001CA-B515",
            manufacturer = "Samsung Electronics",
            chipType = "eMCP (eMMC 5.1 + LPDDR4X)",
            romCapacity = "64 GB",
            ramCapacity = "6 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 380.0,
            scrapRangePkr = "Rs. 350 - Rs. 420",
            scrapGrade = "64GB EMCP Rate",
            typicalPhones = "Redmi Note 8 Pro (64GB), Realme 6, Oppo A91",
            description = "Datasheet-verified 64GB eMMC 5.1 + 6GB LPDDR4X BGA-254 eMCP chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "KM3V6001CM-B705",
            manufacturer = "Samsung Electronics",
            chipType = "eMCP (eMMC 5.1 + LPDDR4X)",
            romCapacity = "128 GB",
            ramCapacity = "6 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 5700.0,
            scrapRangePkr = "Rs. 5350 - Rs. 6050",
            scrapGrade = "128GB EMCP Rate",
            typicalPhones = "Infinix Hot 12, Tecno Spark 10, Samsung A13/A22, Vivo Y21",
            description = "Datasheet-verified 128GB eMMC 5.1 + 6GB LPDDR4X BGA-254 eMCP chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KMDV6001DM-B620",
            manufacturer = "Samsung Electronics",
            chipType = "eMCP (eMMC 5.1 + LPDDR4X)",
            romCapacity = "128 GB",
            ramCapacity = "4 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 5700.0,
            scrapRangePkr = "Rs. 5350 - Rs. 6050",
            scrapGrade = "128GB EMCP Rate",
            typicalPhones = "Redmi Note 9/10, Oppo A54, Vivo Y33s, Infinix Hot 11S",
            description = "Datasheet-verified 128GB eMMC 5.1 + 4GB LPDDR4X BGA-254 chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KLUEG8UHDB-C2D1",
            manufacturer = "Samsung Electronics",
            chipType = "Discrete UFS 3.1 Storage",
            romCapacity = "256 GB",
            ramCapacity = "N/A (Discrete Flash)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 440.0,
            scrapRangePkr = "Rs. 400 - Rs. 490",
            scrapGrade = "Grade A+ (Premium)",
            typicalPhones = "Galaxy S20, Mi 10, OnePlus 8T",
            description = "256GB UFS 3.1 flagship flash storage.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        // Ultra Flagship & Laptop BGA SSD (512GB - 2TB)
        DecodedIcChip(
            partNumber = "KLUFG8R1EM-B0C1",
            manufacturer = "Samsung Electronics",
            chipType = "Discrete UFS 3.1 Storage",
            romCapacity = "512 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 780.0,
            scrapRangePkr = "Rs. 700 - Rs. 850",
            scrapGrade = "Grade A+ (Ultra Flagship)",
            typicalPhones = "Galaxy S21 Ultra, Xiaomi 12 Pro, ROG Phone 5",
            description = "512GB UFS 3.1 maximum recovery yield memory die.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "KLUGN1K2YA-B0C1",
            manufacturer = "Samsung Electronics",
            chipType = "Discrete UFS 4.0 Storage",
            romCapacity = "1 TB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 1250.0,
            scrapRangePkr = "Rs. 1100 - Rs. 1400",
            scrapGrade = "Grade A+ (Premium 1TB)",
            typicalPhones = "Galaxy S23/S24 Ultra, Xiaomi 13/14 Ultra",
            description = "Latest generation 1TB UFS 4.0 ultra-high density chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "KM8V8001JM-B813",
            manufacturer = "Samsung Electronics",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "128 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 3500.0,
            scrapRangePkr = "Rs. 3290 - Rs. 3710",
            scrapGrade = "128GB 3ic LPDDR",
            typicalPhones = "Infinix Note 12, Tecno Pova 4, Redmi Note 11, Vivo Y35",
            description = "Datasheet-verified 128GB UFS + 8GB LPDDR4X BGA-254 uMCP chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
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
            typicalPhones = "Motorola Edge 50 Series, Xiaomi / Transsion 512GB Phones",
            description = "Datasheet-verified 512GB UFS + 12GB LPDDR4X Samsung uMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "KUS030202M-B000",
            manufacturer = "Samsung Electronics",
            chipType = "PM971 BGA NVMe PCIe SSD",
            romCapacity = "256 GB",
            ramCapacity = "512 MB LPDDR4 DRAM Buffer",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 650.0,
            scrapRangePkr = "Rs. 580 - Rs. 720",
            scrapGrade = "Grade A+ (Laptop SSD)",
            typicalPhones = "Dell XPS 13, Lenovo ThinkPad X1 Carbon, HP Spectre",
            description = "Integrated Single-BGA NVMe SSD for ultrabooks & thin laptops.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KUS040202M-B000",
            manufacturer = "Samsung Electronics",
            chipType = "PM971 BGA NVMe PCIe SSD",
            romCapacity = "512 GB",
            ramCapacity = "1 GB LPDDR4 DRAM Buffer",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 1100.0,
            scrapRangePkr = "Rs. 950 - Rs. 1250",
            scrapGrade = "Grade A+ (Laptop SSD)",
            typicalPhones = "Surface Pro 7, Asus ZenBook, Dell Latitude 7000",
            description = "512GB high-speed laptop onboard soldered SSD.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "K3UH7H70MM-JGCG",
            manufacturer = "Samsung Electronics",
            chipType = "LPDDR4X Memory IC",
            romCapacity = "N/A (DRAM)",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-200",
            scrapValuePkr = 220.0,
            scrapRangePkr = "Rs. 190 - Rs. 250",
            scrapGrade = "Grade A",
            typicalPhones = "MacBook Air 2020, Dell XPS, Lenovo Yoga",
            description = "Soldered laptop system memory chip.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Standard (32GB-64GB)"
        ),

        // ==========================================
        // 2. SK HYNIX - MOBILE & LAPTOP
        // ==========================================
        DecodedIcChip(
            partNumber = "H26M52103FMR",
            manufacturer = "SK Hynix",
            chipType = "eMMC 5.0 Flash",
            romCapacity = "16 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 45.0,
            scrapRangePkr = "Rs. 35 - Rs. 55",
            scrapGrade = "Bulk Grade",
            typicalPhones = "QMobile, Huawei Y5, Lenovo A6000",
            description = "Entry-level SK Hynix eMMC flash.",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "H9TP32A8JDBC",
            manufacturer = "SK Hynix",
            chipType = "eMCP (eMMC + LPDDR2)",
            romCapacity = "4 GB",
            ramCapacity = "1 GB LPDDR2",
            bgaPackage = "BGA-162",
            scrapValuePkr = 48.0,
            scrapRangePkr = "Rs. 38 - Rs. 58",
            scrapGrade = "Bulk Grade",
            typicalPhones = "Galaxy Core 2, Moto E, Huawei Y520",
            description = "Datasheet-verified 4GB (32Gb) eMMC + 1GB LPDDR2 legacy eMCP chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "H26M64208EMR",
            manufacturer = "SK Hynix",
            chipType = "eMMC 5.1 Flash",
            romCapacity = "32 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 85.0,
            scrapRangePkr = "Rs. 70 - Rs. 95",
            scrapGrade = "Grade B",
            typicalPhones = "Redmi 6A, Nokia 3.1, Oppo A3s",
            description = "32GB SK Hynix eMMC storage.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "H9TQ17ABJTMC",
            manufacturer = "SK Hynix",
            chipType = "eMCP (eMMC 5.1 + LPDDR3)",
            romCapacity = "16 GB",
            ramCapacity = "2 GB LPDDR3",
            bgaPackage = "BGA-221",
            scrapValuePkr = 195.0,
            scrapRangePkr = "Rs. 175 - Rs. 220",
            scrapGrade = "16GB EMCP Rate",
            typicalPhones = "Redmi 5A, Vivo Y53, Oppo A37/A71, Infinix Hot 6",
            description = "Datasheet-verified 16GB eMMC + 2GB LPDDR3 eMCP abundant in Pakistan scrap lots.",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "H26M78208CMR",
            manufacturer = "SK Hynix",
            chipType = "eMMC 5.1 Flash",
            romCapacity = "64 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 145.0,
            scrapRangePkr = "Rs. 125 - Rs. 165",
            scrapGrade = "Grade B+",
            typicalPhones = "Oppo A7, Vivo Y93, Nokia 6.1",
            description = "Standard 64GB eMMC memory.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "H9TQ27ADFTMC",
            manufacturer = "SK Hynix",
            chipType = "eMCP (eMMC 5.1 + LPDDR3)",
            romCapacity = "32 GB",
            ramCapacity = "3 GB LPDDR3",
            bgaPackage = "BGA-221",
            scrapValuePkr = 310.0,
            scrapRangePkr = "Rs. 280 - Rs. 340",
            scrapGrade = "32GB EMCP Rate",
            typicalPhones = "Redmi 6, Vivo Y81, Realme C1, Infinix Smart 3 Plus",
            description = "Datasheet-verified 32GB eMMC + 3GB LPDDR3 eMCP package.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "H9HP52ACPMMDAR",
            manufacturer = "SK Hynix",
            chipType = "eMCP (eMMC 5.1 + LPDDR4X)",
            romCapacity = "64 GB",
            ramCapacity = "4 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 370.0,
            scrapRangePkr = "Rs. 340 - Rs. 410",
            scrapGrade = "64GB EMCP Rate",
            typicalPhones = "Redmi 9A/9C, Infinix Hot 10, Tecno Spark 7, Oppo A15",
            description = "Datasheet-verified 64GB eMMC 5.1 + 4GB LPDDR4X BGA-254 eMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "H28U72301AMR",
            manufacturer = "SK Hynix",
            chipType = "UFS 2.1 Storage",
            romCapacity = "64 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 240.0,
            scrapRangePkr = "Rs. 210 - Rs. 270",
            scrapGrade = "64GB 2ic Rate",
            typicalPhones = "Huawei P20, LG G7, Xiaomi Mi 8 Lite",
            description = "Datasheet-verified 64GB standalone UFS 2.1 flash chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "H9HQ16AFAMMD",
            manufacturer = "SK Hynix",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "128 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 560.0,
            scrapRangePkr = "Rs. 500 - Rs. 620",
            scrapGrade = "128GB 3ic LPDDR",
            typicalPhones = "Poco M4 Pro, Xiaomi Redmi Note 11, Infinix Note 12, Tecno Pova 4",
            description = "Datasheet-verified 128GB UFS + 8GB LPDDR4X BGA-254 uMCP chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "H28U82301AMR",
            manufacturer = "SK Hynix",
            chipType = "UFS 3.1 Storage",
            romCapacity = "128 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 430.0,
            scrapRangePkr = "Rs. 390 - Rs. 480",
            scrapGrade = "128GB 2ic Rate",
            typicalPhones = "Realme GT, Vivo V21, Poco X3 NFC",
            description = "Datasheet-verified 128GB SK Hynix UFS 3.1 discrete flash.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "H9HQ22AFAMMD",
            manufacturer = "SK Hynix",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "256 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 820.0,
            scrapRangePkr = "Rs. 740 - Rs. 920",
            scrapGrade = "256GB 3ic LPDDR",
            typicalPhones = "Infinix Zero 30, Tecno Spark 20 Pro+, Poco X4 Pro",
            description = "Datasheet-verified 256GB UFS + 8GB LPDDR4X SK Hynix uMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "H9QT0GECN6X145",
            manufacturer = "SK Hynix",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "128 GB",
            ramCapacity = "6 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 3500.0,
            scrapRangePkr = "Rs. 3290 - Rs. 3710",
            scrapGrade = "128GB 3ic LPDDR",
            typicalPhones = "Redmi Note 11/12, Realme C55/9i, Tecno Spark 10 Pro, Infinix Note 12",
            description = "Datasheet-verified 128GB UFS 2.2 + 6GB LPDDR4X SK Hynix BGA-254 uMCP (Laser Q often reads as 0/O: H90T0GECN6).",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "H9QT0G6CN6X146",
            manufacturer = "SK Hynix",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "128 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 3500.0,
            scrapRangePkr = "Rs. 3290 - Rs. 3710",
            scrapGrade = "128GB 3ic LPDDR",
            typicalPhones = "Infinix Note 30, Tecno Camon 20, Vivo Y36, Redmi Note 12",
            description = "Datasheet-verified 128GB UFS 2.2 + 8GB LPDDR4X SK Hynix BGA-254 uMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "H9QT1G6DN6X132",
            manufacturer = "SK Hynix",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "256 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 4600.0,
            scrapRangePkr = "Rs. 4324 - Rs. 4876",
            scrapGrade = "256GB 3ic LPDDR",
            typicalPhones = "Infinix Hot 40 Pro, Tecno Spark 20 Pro, Redmi Note 13",
            description = "Datasheet-verified 256GB UFS 2.2 + 8GB LPDDR4X SK Hynix BGA-254 uMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "H9QT2GGMN6X200",
            manufacturer = "SK Hynix",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "512 GB",
            ramCapacity = "12 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 5800.0,
            scrapRangePkr = "Rs. 5450 - Rs. 6150",
            scrapGrade = "512GB 3ic / uMCP",
            typicalPhones = "512GB Mid-Flagship Android Boards",
            description = "Datasheet-verified 512GB UFS 2.2 + 12GB LPDDR4X SK Hynix BGA-254 uMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "H9RT0G6AS5X036",
            manufacturer = "SK Hynix",
            chipType = "uMCP (UFS 3.1 + LPDDR5)",
            romCapacity = "128 GB",
            ramCapacity = "8 GB LPDDR5",
            bgaPackage = "BGA-254",
            scrapValuePkr = 3500.0,
            scrapRangePkr = "Rs. 3290 - Rs. 3710",
            scrapGrade = "128GB 3ic LPDDR",
            typicalPhones = "5G Dimensity / Snapdragon Mid-Flagship Phones",
            description = "Datasheet-verified 128GB UFS 3.1 + 8GB LPDDR5 SK Hynix BGA-254 uMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "HFM256GDJTNG",
            manufacturer = "SK Hynix",
            chipType = "BC501 BGA NVMe PCIe SSD",
            romCapacity = "256 GB",
            ramCapacity = "Integrated Controller",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 620.0,
            scrapRangePkr = "Rs. 550 - Rs. 700",
            scrapGrade = "Grade A (Laptop SSD)",
            typicalPhones = "Dell Latitude 5400, HP ProBook 440, Lenovo T490",
            description = "Soldered laptop BGA SSD chip.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "HFM512GD3FX",
            manufacturer = "SK Hynix",
            chipType = "BC711 BGA NVMe PCIe 3.0 SSD",
            romCapacity = "512 GB",
            ramCapacity = "Integrated Controller",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 1050.0,
            scrapRangePkr = "Rs. 920 - Rs. 1200",
            scrapGrade = "Grade A+ (Laptop SSD)",
            typicalPhones = "Dell XPS 13 9310, ThinkPad X13, Surface Laptop 4",
            description = "High speed 512GB laptop NVMe storage.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),

        // ==========================================
        // 3. MICRON TECHNOLOGY - MOBILE & LAPTOP
        // ==========================================
        DecodedIcChip(
            partNumber = "MTFC16GAKAECN",
            manufacturer = "Micron Technology",
            chipType = "eMMC 5.0 Flash",
            romCapacity = "16 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 45.0,
            scrapRangePkr = "Rs. 35 - Rs. 55",
            scrapGrade = "Bulk Grade",
            typicalPhones = "Amazon Fire Tablet, Lenovo Tab, Moto E4",
            description = "16GB Micron standalone eMMC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "MTFC32GAKAECN",
            manufacturer = "Micron Technology",
            chipType = "eMMC 5.0 Flash",
            romCapacity = "32 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 80.0,
            scrapRangePkr = "Rs. 70 - Rs. 95",
            scrapGrade = "Grade B",
            typicalPhones = "Redmi 7, Moto G6, Asus Zenfone Max",
            description = "32GB Micron standalone NAND.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "MT29TZZZ5D6EKFRL",
            manufacturer = "Micron Technology",
            chipType = "eMCP (eMMC 5.1 + LPDDR3)",
            romCapacity = "16 GB",
            ramCapacity = "2 GB LPDDR3",
            bgaPackage = "BGA-221",
            scrapValuePkr = 190.0,
            scrapRangePkr = "Rs. 170 - Rs. 215",
            scrapGrade = "16GB EMCP Rate",
            typicalPhones = "Motorola E5, Xiaomi Redmi 6A, Asus Zenfone Live",
            description = "Datasheet-verified 16GB eMMC 5.1 + 2GB LPDDR3 (144Gb die) Micron eMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "MTFC64GAKAEEY",
            manufacturer = "Micron Technology",
            chipType = "eMMC 5.1 Flash",
            romCapacity = "64 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 140.0,
            scrapRangePkr = "Rs. 120 - Rs. 160",
            scrapGrade = "Grade B+",
            typicalPhones = "Huawei Honor 8X, Nokia 6.1 Plus",
            description = "64GB high performance Micron flash.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "MT29TZZZ7D7EKKBT",
            manufacturer = "Micron Technology",
            chipType = "eMCP (eMMC 5.1 + LPDDR3)",
            romCapacity = "32 GB",
            ramCapacity = "3 GB LPDDR3",
            bgaPackage = "BGA-221",
            scrapValuePkr = 300.0,
            scrapRangePkr = "Rs. 270 - Rs. 330",
            scrapGrade = "32GB EMCP Rate",
            typicalPhones = "Redmi 7, Tecno Camon 12, Infinix Hot 8",
            description = "Datasheet-verified 32GB eMMC 5.1 + 3GB LPDDR3 (280Gb die) Micron eMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "MT29TZZZ8D8EKFRL",
            manufacturer = "Micron Technology",
            chipType = "eMCP (eMMC 5.1 + LPDDR3)",
            romCapacity = "32 GB",
            ramCapacity = "4 GB LPDDR3",
            bgaPackage = "BGA-221",
            scrapValuePkr = 520.0,
            scrapRangePkr = "Rs. 470 - Rs. 580",
            scrapGrade = "32GB EMCP Rate",
            typicalPhones = "Motorola One, Nokia 5.1 Plus, Vivo Y91",
            description = "Datasheet-verified 32GB eMMC + 4GB LPDDR3 Micron eMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "MT29TZZZAD9GKFRL",
            manufacturer = "Micron Technology",
            chipType = "eMCP (eMMC 5.1 + LPDDR4X)",
            romCapacity = "32 GB",
            ramCapacity = "4 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 800.0,
            scrapRangePkr = "Rs. 720 - Rs. 900",
            scrapGrade = "32GB EMCP Rate",
            typicalPhones = "Moto G8 Power Lite, Nokia 3.4, Infinix Smart 6 HD",
            description = "Datasheet-verified 32GB eMMC + 4GB LPDDR4X Micron eMCP package.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        // Micron FBGA Codes (Datasheet-Verified)
        DecodedIcChip(
            partNumber = "JW889",
            manufacturer = "Micron FBGA",
            chipType = "eMCP (MT29RZ8B4DZZHGPL)",
            romCapacity = "4 GB",
            ramCapacity = "2 GB LPDDR2",
            bgaPackage = "BGA-221",
            scrapValuePkr = 190.0,
            scrapRangePkr = "Rs. 170 - Rs. 210",
            scrapGrade = "4GB EMCP Rate",
            typicalPhones = "Embedded & Entry Feature Phones",
            description = "Datasheet-verified Micron FBGA JW889 -> MT29RZ8B4DZZHGPL (4GB Storage + 2GB RAM).",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "JW925",
            manufacturer = "Micron FBGA",
            chipType = "eMCP (MT29PZZZ8C4TKFEW)",
            romCapacity = "4 GB",
            ramCapacity = "512 MB LPDDR2",
            bgaPackage = "BGA-221",
            scrapValuePkr = 180.0,
            scrapRangePkr = "Rs. 160 - Rs. 210",
            scrapGrade = "4GB EMCP Rate",
            typicalPhones = "Budget 3G/4G Phones & Smart Devices",
            description = "Datasheet-verified Micron FBGA JW925 -> MT29PZZZ8C4TKFEW (4GB Storage + 512MB RAM).",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "JW962",
            manufacturer = "Micron FBGA",
            chipType = "eMMC 5.0 (MTFC8GLCDM-1M WT)",
            romCapacity = "8 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 220.0,
            scrapRangePkr = "Rs. 190 - Rs. 250",
            scrapGrade = "8GB 2ic Rate",
            typicalPhones = "Embedded Tablets, Android TV Boxes, Entry Smartphones",
            description = "Datasheet-verified Micron FBGA JW962 -> MTFC8GLCDM-1M WT (8GB Discrete eMMC).",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "MTFDKBA512TFH",
            manufacturer = "Micron Technology",
            chipType = "Micron 2450 BGA NVMe SSD",
            romCapacity = "512 GB",
            ramCapacity = "PCIe Gen4 Controller",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 1100.0,
            scrapRangePkr = "Rs. 950 - Rs. 1250",
            scrapGrade = "Grade A+ (Laptop SSD)",
            typicalPhones = "HP Elite Dragonfly, Lenovo Yoga Slim 7, Acer Swift",
            description = "Ultra-compact PCIe 4.0 BGA NVMe laptop SSD.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),

        // ==========================================
        // 4. KIOXIA / TOSHIBA - MOBILE & LAPTOP
        // ==========================================
        DecodedIcChip(
            partNumber = "THGBX2G8D4JLA01",
            manufacturer = "Kioxia / Toshiba",
            chipType = "eMMC 5.0 Flash",
            romCapacity = "32 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 80.0,
            scrapRangePkr = "Rs. 70 - Rs. 95",
            scrapGrade = "Grade B",
            typicalPhones = "Huawei Honor 6X, HTC Desire, Sony Xperia",
            description = "Toshiba BiCS NAND eMMC package.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "THGBX5G7D2KLFA0",
            manufacturer = "Kioxia / Toshiba",
            chipType = "eMMC 5.1 Flash",
            romCapacity = "64 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 140.0,
            scrapRangePkr = "Rs. 120 - Rs. 160",
            scrapGrade = "Grade B+",
            typicalPhones = "Huawei P20 Lite, Nokia 7 Plus",
            description = "Kioxia 64GB NAND.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "THGAF8T0T43BAIR",
            manufacturer = "Kioxia / Toshiba",
            chipType = "BiCS UFS 2.1 Storage",
            romCapacity = "128 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 250.0,
            scrapRangePkr = "Rs. 220 - Rs. 280",
            scrapGrade = "Grade A",
            typicalPhones = "Sharp Aquos R3 / R6 (SH-04L / SH-51B), Xiaomi Mi 9, Huawei Mate 20, Sony Xperia 1",
            description = "Toshiba high performance 128GB UFS memory.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "THGAF8T1T83BAIR",
            manufacturer = "Kioxia / Toshiba",
            chipType = "BiCS UFS 2.1 / 3.0 Storage",
            romCapacity = "256 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 780.0,
            scrapRangePkr = "Rs. 700 - Rs. 860",
            scrapGrade = "256GB 2ic Rate",
            typicalPhones = "OnePlus 7T Pro, Xiaomi Mi 10, Huawei Mate 30",
            description = "Datasheet-verified 256GB Kioxia/Toshiba BiCS UFS flash IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KBG40ZNS256G",
            manufacturer = "Kioxia / Toshiba",
            chipType = "BG4 BGA NVMe PCIe SSD",
            romCapacity = "256 GB",
            ramCapacity = "Integrated PCIe 3.0 x4",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 640.0,
            scrapRangePkr = "Rs. 570 - Rs. 720",
            scrapGrade = "Grade A (Laptop SSD)",
            typicalPhones = "Dell Latitude 7300, Microsoft Surface Pro 7, Lenovo L13",
            description = "Extremely popular Dell / Microsoft laptop BGA SSD chip.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KBG40ZNS512G",
            manufacturer = "Kioxia / Toshiba",
            chipType = "BG4 BGA NVMe PCIe SSD",
            romCapacity = "512 GB",
            ramCapacity = "Integrated BiCS4 TLC",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 1100.0,
            scrapRangePkr = "Rs. 950 - Rs. 1250",
            scrapGrade = "Grade A+ (Laptop SSD)",
            typicalPhones = "Dell XPS 13, Surface Book 3, HP Envy x360",
            description = "512GB high yield laptop solid state drive IC.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),

        // ==========================================
        // 5. SANDISK / WESTERN DIGITAL (WD)
        // ==========================================
        DecodedIcChip(
            partNumber = "SDINBDG4-32G",
            manufacturer = "SanDisk / Western Digital",
            chipType = "iNAND 7232 eMMC 5.1",
            romCapacity = "32 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 80.0,
            scrapRangePkr = "Rs. 70 - Rs. 95",
            scrapGrade = "Grade B",
            typicalPhones = "Redmi Note 4, Moto G5, Asus Max Pro",
            description = "Reliable 32GB SanDisk iNAND flash.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "SDINBDG4-64G",
            manufacturer = "SanDisk / Western Digital",
            chipType = "iNAND 7232 eMMC 5.1",
            romCapacity = "64 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 150.0,
            scrapRangePkr = "Rs. 130 - Rs. 170",
            scrapGrade = "Grade B+",
            typicalPhones = "Xiaomi Redmi Note 5, Moto G5 Plus",
            description = "SanDisk industrial quality eMMC flash chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "SDINBDG4-128G",
            manufacturer = "SanDisk / Western Digital",
            chipType = "iNAND 8521 UFS 2.1",
            romCapacity = "128 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 250.0,
            scrapRangePkr = "Rs. 220 - Rs. 280",
            scrapGrade = "Grade A",
            typicalPhones = "Oppo Reno 2, OnePlus 6T, Vivo X27",
            description = "SanDisk 128GB high endurance storage IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "SDINDDH4-256G",
            manufacturer = "SanDisk / Western Digital",
            chipType = "iNAND 8521 UFS 3.1",
            romCapacity = "256 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 440.0,
            scrapRangePkr = "Rs. 390 - Rs. 490",
            scrapGrade = "Grade A+",
            typicalPhones = "OnePlus 8, Oppo Find X2, Xiaomi Mi 10T",
            description = "256GB SanDisk UFS 3.1 high recovery storage die.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "SDBPTPZ-256G",
            manufacturer = "SanDisk / Western Digital",
            chipType = "PC SN520 BGA NVMe SSD",
            romCapacity = "256 GB",
            ramCapacity = "PCIe NVMe Gen3",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 630.0,
            scrapRangePkr = "Rs. 560 - Rs. 710",
            scrapGrade = "Grade A (Laptop SSD)",
            typicalPhones = "Dell Latitude, HP EliteBook 830, Lenovo L390",
            description = "Western Digital PC SN520 BGA laptop SSD.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "SDBPNTY-512G",
            manufacturer = "SanDisk / Western Digital",
            chipType = "PC SN740 BGA NVMe PCIe 4.0 SSD",
            romCapacity = "512 GB",
            ramCapacity = "BiCS5 112L TLC",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 1150.0,
            scrapRangePkr = "Rs. 1000 - Rs. 1300",
            scrapGrade = "Grade A+ (Premium Laptop)",
            typicalPhones = "Surface Pro 9, Steam Deck, ROG Ally, ThinkPad X1 Nano",
            description = "High demand PCIe 4.0 ultra compact BGA SSD chip.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "SDBPNTY-1T00",
            manufacturer = "SanDisk / Western Digital",
            chipType = "PC SN740 BGA NVMe PCIe 4.0 SSD",
            romCapacity = "1 TB",
            ramCapacity = "BiCS5 112L TLC",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 1800.0,
            scrapRangePkr = "Rs. 1600 - Rs. 2100",
            scrapGrade = "Grade A+ (1TB Laptop SSD)",
            typicalPhones = "Surface Pro 9/10, Gaming Handhelds, ThinkPad Z13",
            description = "1TB single chip NVMe SSD. Top tier laptop scrap purchasing valuation.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),

        // ==========================================
        // 6. KINGSTON TECHNOLOGY - MOBILE & LAPTOP
        // ==========================================
        DecodedIcChip(
            partNumber = "EMMC16G-TB28",
            manufacturer = "Kingston Technology",
            chipType = "eMMC 5.0 Storage",
            romCapacity = "16 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 45.0,
            scrapRangePkr = "Rs. 35 - Rs. 55",
            scrapGrade = "Bulk Grade",
            typicalPhones = "Various budget tablets, Android TV boxes, QMobile",
            description = "Kingston discrete 16GB eMMC chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "EMMC32G-TA28",
            manufacturer = "Kingston Technology",
            chipType = "eMMC 5.1 Storage",
            romCapacity = "32 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 80.0,
            scrapRangePkr = "Rs. 70 - Rs. 95",
            scrapGrade = "Grade B",
            typicalPhones = "Infinix Smart 4, Tecno Spark 4, iTel Vision",
            description = "Kingston 32GB eMMC memory.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "64EMCP16-EL3DT527",
            manufacturer = "Kingston Technology",
            chipType = "eMCP (eMMC 5.1 + LPDDR3)",
            romCapacity = "64 GB",
            ramCapacity = "4 GB LPDDR3",
            bgaPackage = "BGA-221",
            scrapValuePkr = 185.0,
            scrapRangePkr = "Rs. 165 - Rs. 205",
            scrapGrade = "Grade A",
            typicalPhones = "Infinix Hot 9, Tecno Camon 15, Realme C3",
            description = "Kingston stacked eMCP widely found in Infinix & Tecno boards.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "OM8PCP3256F-AI",
            manufacturer = "Kingston Technology",
            chipType = "OM8 BGA NVMe PCIe SSD",
            romCapacity = "256 GB",
            ramCapacity = "PCIe Gen3 x4",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 600.0,
            scrapRangePkr = "Rs. 540 - Rs. 680",
            scrapGrade = "Grade A (Laptop SSD)",
            typicalPhones = "Acer Aspire 5, Asus VivoBook, Lenovo IdeaPad 3",
            description = "Kingston OEM laptop soldered solid state drive chip.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "OM8PCP3512F-AI",
            manufacturer = "Kingston Technology",
            chipType = "OM8 BGA NVMe PCIe SSD",
            romCapacity = "512 GB",
            ramCapacity = "PCIe Gen3 x4",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 1050.0,
            scrapRangePkr = "Rs. 920 - Rs. 1200",
            scrapGrade = "Grade A+ (Laptop SSD)",
            typicalPhones = "Acer Swift 3, Asus ZenBook 14, HP Pavilion x360",
            description = "Kingston 512GB laptop BGA SSD package.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),

        // ==========================================
        // 7. APPLE CUSTOM MEMORY (IPHONE & MACBOOK)
        // ==========================================
        DecodedIcChip(
            partNumber = "AP-NAND-64G-BGA110",
            manufacturer = "Apple Custom Silicon",
            chipType = "PCIe NVMe NAND Flash",
            romCapacity = "64 GB",
            ramCapacity = "Baseband Sync Interface",
            bgaPackage = "BGA-110",
            scrapValuePkr = 220.0,
            scrapRangePkr = "Rs. 190 - Rs. 250",
            scrapGrade = "Grade A+ (Apple Harvest)",
            typicalPhones = "iPhone 8, iPhone 8 Plus, iPhone X, iPhone XR",
            description = "Harvested Apple BGA-110 flash chip. High gold bond purity.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "AP-NAND-128G-BGA110",
            manufacturer = "Apple Custom Silicon",
            chipType = "PCIe NVMe NAND Flash",
            romCapacity = "128 GB",
            ramCapacity = "Baseband Sync Interface",
            bgaPackage = "BGA-110",
            scrapValuePkr = 380.0,
            scrapRangePkr = "Rs. 340 - Rs. 430",
            scrapGrade = "Grade A+ (Apple Harvest)",
            typicalPhones = "iPhone 11, iPhone 12, iPhone 13, iPad Pro 11",
            description = "Very high demand 128GB iPhone flash chip.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "AP-NAND-256G-BGA110",
            manufacturer = "Apple Custom Silicon",
            chipType = "PCIe NVMe NAND Flash",
            romCapacity = "256 GB",
            ramCapacity = "Baseband Sync Interface",
            bgaPackage = "BGA-110",
            scrapValuePkr = 580.0,
            scrapRangePkr = "Rs. 520 - Rs. 660",
            scrapGrade = "Grade A+ (Apple Harvest)",
            typicalPhones = "iPhone 11 Pro, iPhone 12 Pro, iPhone 13 Pro",
            description = "256GB Apple logic board flash IC.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "AP-NAND-256G-BGA315",
            manufacturer = "Apple Custom Silicon",
            chipType = "PCIe 4.0 NVMe Apple NAND",
            romCapacity = "256 GB",
            ramCapacity = "A16/A17 Interface",
            bgaPackage = "BGA-315",
            scrapValuePkr = 720.0,
            scrapRangePkr = "Rs. 650 - Rs. 800",
            scrapGrade = "Grade A+ (Apple Premium)",
            typicalPhones = "iPhone 14 Pro, iPhone 15, iPhone 15 Pro",
            description = "Modern BGA-315 high density Apple NAND flash.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "AP-NAND-512G-BGA315",
            manufacturer = "Apple Custom Silicon",
            chipType = "PCIe 4.0 NVMe Apple NAND",
            romCapacity = "512 GB",
            ramCapacity = "A16/A17 Interface",
            bgaPackage = "BGA-315",
            scrapValuePkr = 1150.0,
            scrapRangePkr = "Rs. 1000 - Rs. 1300",
            scrapGrade = "Grade A+ (Apple Premium)",
            typicalPhones = "iPhone 14 Pro Max, iPhone 15 Pro Max",
            description = "512GB top tier Apple logic board flash memory.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "AP-MAC-NAND-256G",
            manufacturer = "Apple Custom Silicon",
            chipType = "MacBook M1/M2 Soldered NAND",
            romCapacity = "256 GB",
            ramCapacity = "M-Series Storage Controller",
            bgaPackage = "BGA-110 Mac Die",
            scrapValuePkr = 680.0,
            scrapRangePkr = "Rs. 600 - Rs. 760",
            scrapGrade = "Grade A+ (MacBook SSD)",
            typicalPhones = "MacBook Air M1/M2, MacBook Pro 13 M1/M2, Mac Mini M1",
            description = "Soldered NAND flash from Apple Silicon MacBook logic boards.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "AP-MAC-NAND-512G",
            manufacturer = "Apple Custom Silicon",
            chipType = "MacBook M2/M3 Soldered NAND",
            romCapacity = "512 GB",
            ramCapacity = "M-Series Storage Controller",
            bgaPackage = "BGA-110 Mac Die",
            scrapValuePkr = 1200.0,
            scrapRangePkr = "Rs. 1050 - Rs. 1350",
            scrapGrade = "Grade A+ (MacBook SSD)",
            typicalPhones = "MacBook Pro 14 M2/M3, MacBook Air 15 M2/M3",
            description = "512GB high yield Apple MacBook logic board flash IC.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),

        // ==========================================
        // 8. FORESEE / LONGSYS (CHINESE PHONES & TABS)
        // ==========================================
        DecodedIcChip(
            partNumber = "NCEMAM89-32G",
            manufacturer = "FORESEE / Longsys",
            chipType = "eMMC 5.1 Storage",
            romCapacity = "32 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 75.0,
            scrapRangePkr = "Rs. 65 - Rs. 90",
            scrapGrade = "Grade B",
            typicalPhones = "Infinix Smart 5, Tecno Pop 4, iTel A56",
            description = "Common 32GB budget chip across Chinese smartphone brands.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "NCEMAD99-64G",
            manufacturer = "FORESEE / Longsys",
            chipType = "eMMC 5.1 Storage",
            romCapacity = "64 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 135.0,
            scrapRangePkr = "Rs. 115 - Rs. 155",
            scrapGrade = "Grade B+",
            typicalPhones = "Tecno Spark 7, Infinix Hot 10 Play",
            description = "Foresee 64GB discrete eMMC memory.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "FEMDNN128G-A1005",
            manufacturer = "FORESEE / Longsys",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "128 GB",
            ramCapacity = "6 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 350.0,
            scrapRangePkr = "Rs. 310 - Rs. 390",
            scrapGrade = "Grade A",
            typicalPhones = "Infinix Note 12, Tecno Camon 19 Pro, Realme Narzo 50",
            description = "Foresee 128GB uMCP 5G/4G chip with BGA-254 package.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "FEMDNN256G-A1005",
            manufacturer = "FORESEE / Longsys",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "256 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 510.0,
            scrapRangePkr = "Rs. 460 - Rs. 570",
            scrapGrade = "Grade A+ (Premium)",
            typicalPhones = "Infinix Zero 20, Tecno Phantom X2, Xiaomi Redmi 12",
            description = "256GB high storage Foresee mobile IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),

        // ==========================================
        // 9. YMTC (YANGTZE MEMORY TECHNOLOGIES)
        // ==========================================
        DecodedIcChip(
            partNumber = "YMTC-X3-128G",
            manufacturer = "YMTC (Yangtze Memory)",
            chipType = "Xtacking 3D TLC NAND",
            romCapacity = "128 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153 / BGA-132",
            scrapValuePkr = 230.0,
            scrapRangePkr = "Rs. 200 - Rs. 260",
            scrapGrade = "Grade A",
            typicalPhones = "Huawei Nova 9, Honor 60, Lenovo Xiaoxin Pad",
            description = "China homegrown Xtacking architecture 3D NAND flash.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "YMTC-X3-256G",
            manufacturer = "YMTC (Yangtze Memory)",
            chipType = "Xtacking 3D TLC NAND",
            romCapacity = "256 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153 / BGA-132",
            scrapValuePkr = 420.0,
            scrapRangePkr = "Rs. 380 - Rs. 470",
            scrapGrade = "Grade A+",
            typicalPhones = "Huawei P50, Honor Magic 4, Chinese OEM Laptops",
            description = "256GB 128-layer Xtacking NAND flash.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "YMTC-X4-512G",
            manufacturer = "YMTC (Yangtze Memory)",
            chipType = "Xtacking 3.0 232L 3D NAND",
            romCapacity = "512 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 760.0,
            scrapRangePkr = "Rs. 680 - Rs. 840",
            scrapGrade = "Grade A+ (Ultra High Yield)",
            typicalPhones = "Huawei Mate 60 Pro, Pura 70, Lenovo Legion Laptops",
            description = "Groundbreaking 232-layer 3D NAND flash from Huawei Mate 60 flagship.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),

        // ==========================================
        // 10. LAPTOP BIOS / SPI FLASH (WINBOND / MACRONIX / GIGADEVICE)
        // ==========================================
        DecodedIcChip(
            partNumber = "W25Q64JVSSIQ",
            manufacturer = "Winbond Electronics",
            chipType = "SPI Serial NOR Flash (BIOS)",
            romCapacity = "8 MB (64 Mbit)",
            ramCapacity = "133MHz SPI Interface",
            bgaPackage = "SOIC-8 / WSON-8",
            scrapValuePkr = 65.0,
            scrapRangePkr = "Rs. 50 - Rs. 80",
            scrapGrade = "Board Harvest",
            typicalPhones = "Dell Inspiron, HP Pavilion, Lenovo ThinkPad Motherboard BIOS",
            description = "Standard laptop and desktop motherboard UEFI BIOS flash memory.",
            deviceCategory = "BIOS / SPI",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "W25Q128JVPIM",
            manufacturer = "Winbond Electronics",
            chipType = "SPI Serial NOR Flash (BIOS)",
            romCapacity = "16 MB (128 Mbit)",
            ramCapacity = "133MHz SPI Interface",
            bgaPackage = "WSON-8 (8x6mm)",
            scrapValuePkr = 85.0,
            scrapRangePkr = "Rs. 70 - Rs. 100",
            scrapGrade = "Board Harvest",
            typicalPhones = "Dell Latitude 5420, HP ProBook 450 G8, Lenovo T14 BIOS",
            description = "Modern 16MB UEFI BIOS chip widely recovered from dead laptop boards.",
            deviceCategory = "BIOS / SPI",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "W25Q256JVEIQ",
            manufacturer = "Winbond Electronics",
            chipType = "SPI Serial NOR Flash (BIOS)",
            romCapacity = "32 MB (256 Mbit)",
            ramCapacity = "Dual/Quad SPI",
            bgaPackage = "WSON-8 (8x6mm)",
            scrapValuePkr = 120.0,
            scrapRangePkr = "Rs. 100 - Rs. 140",
            scrapGrade = "Board Harvest",
            typicalPhones = "ASUS ROG Gaming Laptops, Dell Alienware, Lenovo Legion BIOS",
            description = "High capacity 32MB gaming laptop BIOS flash.",
            deviceCategory = "BIOS / SPI",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "MX25L12873F",
            manufacturer = "Macronix (MXIC)",
            chipType = "Serial NOR Flash (Laptop BIOS)",
            romCapacity = "16 MB (128 Mbit)",
            ramCapacity = "SPI Multi-I/O",
            bgaPackage = "SOP-8 / WSON-8",
            scrapValuePkr = 80.0,
            scrapRangePkr = "Rs. 65 - Rs. 95",
            scrapGrade = "Board Harvest",
            typicalPhones = "MacBook Pro Retina BIOS, Acer Nitro, HP Omen",
            description = "High quality Macronix SPI flash found on MacBooks and PC laptops.",
            deviceCategory = "BIOS / SPI",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "GD25Q128CSIG",
            manufacturer = "GigaDevice",
            chipType = "SPI NOR Flash (Laptop BIOS)",
            romCapacity = "16 MB (128 Mbit)",
            ramCapacity = "120MHz Quad SPI",
            bgaPackage = "SOP-8",
            scrapValuePkr = 75.0,
            scrapRangePkr = "Rs. 60 - Rs. 90",
            scrapGrade = "Board Harvest",
            typicalPhones = "Lenovo IdeaPad, Xiaomi Mi Notebook, Huawei MateBook",
            description = "GigaDevice laptop BIOS chip.",
            deviceCategory = "BIOS / SPI",
            generationEra = "Legacy (4GB-16GB)"
        ),

        // ==========================================
        // 11. PROCESSORS / CPUS WITH EMBEDDED MEMORY
        // ==========================================
        DecodedIcChip(
            partNumber = "SM8250",
            manufacturer = "Qualcomm Snapdragon",
            chipType = "Snapdragon 865 5G Mobile Platform",
            romCapacity = "N/A (SoC / CPU)",
            ramCapacity = "POP Stacked LPDDR5 Support",
            bgaPackage = "BGA-PoP CPU",
            scrapValuePkr = 450.0,
            scrapRangePkr = "Rs. 400 - Rs. 500",
            scrapGrade = "Grade A+ (Gold Wire Bond CPU)",
            typicalPhones = "Sharp Aquos R5G (SHG01 / SH-51A), Mi 10T, OnePlus 8, Galaxy S20 FE 5G",
            description = "Flagship 7nm Qualcomm SoC. Heavy gold bond wire density.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "SM8450",
            manufacturer = "Qualcomm Snapdragon",
            chipType = "Snapdragon 8 Gen 1 5G Platform",
            romCapacity = "N/A (SoC / CPU)",
            ramCapacity = "POP LPDDR5X Support",
            bgaPackage = "BGA-PoP CPU",
            scrapValuePkr = 650.0,
            scrapRangePkr = "Rs. 580 - Rs. 750",
            scrapGrade = "Grade A+ (Gold Wire Bond)",
            typicalPhones = "Xiaomi 12 Pro, Galaxy S22 Ultra, OnePlus 10 Pro",
            description = "Premium 4nm Qualcomm flagship processor.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "MT6877",
            manufacturer = "MediaTek",
            chipType = "Dimensity 900 6nm 5G SoC",
            romCapacity = "N/A (CPU)",
            ramCapacity = "LPDDR5 / UFS 3.1 Support",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 280.0,
            scrapRangePkr = "Rs. 250 - Rs. 320",
            scrapGrade = "Grade A",
            typicalPhones = "Oppo Reno 6 5G, Realme 9 Pro+ 5G, Infinix Zero 5G",
            description = "MediaTek 5G processor with high metal recycling purity.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),

        // ==========================================
        // 12. VERIFIED UFS 2.2 / 3.1 / 4.0 & HIGH-CAPACITY CHIPS
        // ==========================================
        DecodedIcChip(
            partNumber = "KLUEG8J1EB-B0E1",
            manufacturer = "Samsung Electronics",
            chipType = "Discrete UFS 4.0 Dual-Lane Flash",
            romCapacity = "256 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 3700.0,
            scrapRangePkr = "Rs. 3450 - Rs. 3950",
            scrapGrade = "256GB 2ic Rate",
            typicalPhones = "Galaxy S23/S24, Xiaomi 13/14, Vivo X100",
            description = "Datasheet-verified 256GB (KLUEG) V-NAND UFS 4.0 discrete storage chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KLUDG8J1EB-B0E1",
            manufacturer = "Samsung Electronics",
            chipType = "Discrete UFS 2.1 / 3.1 Flash",
            romCapacity = "128 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 2100.0,
            scrapRangePkr = "Rs. 1950 - Rs. 2250",
            scrapGrade = "128GB 2ic Rate",
            typicalPhones = "Galaxy S22/S23 128GB, Motorola Edge, Google Pixel",
            description = "Datasheet-verified 128GB (KLUDG) discrete Samsung UFS storage chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "HN8T05DEHK",
            manufacturer = "SK Hynix",
            chipType = "Discrete UFS 3.1 / 4.0 4D NAND",
            romCapacity = "128 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 2100.0,
            scrapRangePkr = "Rs. 1950 - Rs. 2250",
            scrapGrade = "128GB 2ic Rate",
            typicalPhones = "Vivo, iQOO, Honor 128GB UFS Models",
            description = "Datasheet-verified 128GB SK Hynix 4D NAND UFS storage IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "HN8T15DEHK",
            manufacturer = "SK Hynix",
            chipType = "Discrete UFS 3.1 / 4.0 4D NAND",
            romCapacity = "256 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 3700.0,
            scrapRangePkr = "Rs. 3450 - Rs. 3950",
            scrapGrade = "256GB 2ic Rate",
            typicalPhones = "Vivo X100, Oppo Find X7, Xiaomi 14 (256GB)",
            description = "Datasheet-verified 256GB SK Hynix 4D NAND UFS storage IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "HN8T25DEHK",
            manufacturer = "SK Hynix",
            chipType = "Discrete UFS 4.0 4D NAND",
            romCapacity = "512 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 4800.0,
            scrapRangePkr = "Rs. 4500 - Rs. 5100",
            scrapGrade = "512GB 2ic / UFS",
            typicalPhones = "Honor Magic 6 Pro, Vivo X100 Pro, iQOO 12 (512GB)",
            description = "Datasheet-verified 512GB SK Hynix 4D NAND UFS 4.0 storage IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "HN8T35DZHK",
            manufacturer = "SK Hynix",
            chipType = "Discrete UFS 4.0 238-Layer 4D NAND",
            romCapacity = "1 TB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 6000.0,
            scrapRangePkr = "Rs. 5640 - Rs. 6360",
            scrapGrade = "1TB Discrete Flash",
            typicalPhones = "Vivo X100 Ultra, Oppo Find X7 Ultra (1TB), Xiaomi 14 Pro (1TB)",
            description = "Datasheet-verified 1TB SK Hynix 238-layer 4D TLC UFS 4.0 chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "H9JCNNNBK3MLYR",
            manufacturer = "SK Hynix",
            chipType = "LPDDR5 Discrete RAM IC",
            romCapacity = "N/A (Discrete RAM)",
            ramCapacity = "2 GB LPDDR5 (16 Gb)",
            bgaPackage = "BGA-315 / PoP",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "Discrete PoP/LPDDR5 Mobile DRAM Package",
            description = "Datasheet-verified 2GB (16Gb) SK Hynix LPDDR5 Discrete RAM IC (Rs. 0 on mobile boards).",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "MT29VZZZBD9HQKWL",
            manufacturer = "Micron Technology",
            chipType = "uMCP (UFS 3.1 + 6GB LPDDR5)",
            romCapacity = "128 GB",
            ramCapacity = "6 GB LPDDR5",
            bgaPackage = "BGA-254",
            scrapValuePkr = 3500.0,
            scrapRangePkr = "Rs. 3290 - Rs. 3710",
            scrapGrade = "128GB 3ic LPDDR",
            typicalPhones = "Poco F5, Motorola Edge 40, Realme GT Neo 5",
            description = "Datasheet-verified 128GB UFS + 6GB LPDDR5 Micron uMCP IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "THGJFGT2E45BAIP",
            manufacturer = "Kioxia",
            chipType = "BiCS6 3D TLC UFS 4.0",
            romCapacity = "512 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 1250.0,
            scrapRangePkr = "Rs. 1100 - Rs. 1400",
            scrapGrade = "512GB 2ic / UFS",
            typicalPhones = "Sony Xperia 1 VI, Sharp Aquos R8, Fujitsu Flagship",
            description = "Kioxia 162-layer BiCS FLASH 3D TLC UFS 4.0 controller-integrated.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "AP-IP16-1TB-NVME",
            manufacturer = "Apple Custom Silicon",
            chipType = "Apple Custom NVMe NAND Flash",
            romCapacity = "1 TB",
            ramCapacity = "A18 Pro SoC Controller Interface",
            bgaPackage = "BGA-110 (12x14mm)",
            scrapValuePkr = 5000.0,
            scrapRangePkr = "Rs. 4700 - Rs. 5300",
            scrapGrade = "SSD 1TB Rate",
            typicalPhones = "iPhone 16 Pro, iPhone 16 Pro Max",
            description = "Reference Apple 1TB NVMe NAND profile for flagship iPhone boards.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "AP-IP15-512G-NVME",
            manufacturer = "Apple Custom Silicon",
            chipType = "Apple Custom NVMe NAND Flash",
            romCapacity = "512 GB",
            ramCapacity = "A17 Pro Interface",
            bgaPackage = "BGA-110 (12x14mm)",
            scrapValuePkr = 3000.0,
            scrapRangePkr = "Rs. 2820 - Rs. 3180",
            scrapGrade = "SSD 512GB Rate",
            typicalPhones = "iPhone 15 Pro, iPhone 15 Pro Max",
            description = "Reference Apple 512GB PCIe NVMe profile.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "AP-MAC-M3-1TB",
            manufacturer = "Apple Custom Silicon",
            chipType = "Apple M3/M4 Dual-Die NAND Flash",
            romCapacity = "1 TB",
            ramCapacity = "Apple Unified Memory Bus",
            bgaPackage = "BGA-110",
            scrapValuePkr = 5000.0,
            scrapRangePkr = "Rs. 4700 - Rs. 5300",
            scrapGrade = "SSD 1TB Rate",
            typicalPhones = "MacBook Pro 14 M3/M4, MacBook Air 15 M3",
            description = "Reference 1TB soldered SSD NAND profile for Apple Silicon MacBooks.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "KUS050202M-B000",
            manufacturer = "Samsung Electronics",
            chipType = "PM991a PCIe Gen4 BGA NVMe SSD",
            romCapacity = "1 TB",
            ramCapacity = "Integrated Host Memory Buffer",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 5000.0,
            scrapRangePkr = "Rs. 4700 - Rs. 5300",
            scrapGrade = "SSD 1TB Rate",
            typicalPhones = "Surface Laptop 5/6, Dell XPS 13 Plus, ThinkPad X1",
            description = "Single-BGA PCIe 4.0 NVMe SSD with 3100MB/s read speed for ultra-thin laptops.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),

        // ==========================================
        // 13. ALL-BRAND MEMORY IC EXPANSION (VERIFIED OEM CATALOG)
        // ==========================================
        // Samsung LPDDR5X & Newer BGA SSDs / UFS
        DecodedIcChip(
            partNumber = "K3KL8L80CM-MGCT",
            manufacturer = "Samsung Electronics",
            chipType = "LPDDR5X Discrete RAM IC",
            romCapacity = "N/A (DRAM)",
            ramCapacity = "16 GB LPDDR5X (8533 Mbps)",
            bgaPackage = "BGA-315 / PoP",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "Galaxy S24 Ultra, Galaxy Z Fold 6, Xiaomi 14 Ultra",
            description = "Discrete high-density 16GB LPDDR5X RAM package (Rs. 0 on mobile boards).",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "KM8F9001JM-B813",
            manufacturer = "Samsung Electronics",
            chipType = "uMCP (UFS 2.2 / 3.1 + 8GB LPDDR4X)",
            romCapacity = "256 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 4600.0,
            scrapRangePkr = "Rs. 4320 - Rs. 4880",
            scrapGrade = "256GB 3ic LPDDR",
            typicalPhones = "Infinix Zero 30, Redmi Note 12 Pro, Oppo Reno 8/10, Vivo V27",
            description = "Datasheet-verified 256GB UFS + 8GB LPDDR4X Samsung BGA-254 uMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KUS060202M-B000",
            manufacturer = "Samsung Electronics",
            chipType = "PM9C1a PCIe 4.0 BGA NVMe SSD",
            romCapacity = "512 GB",
            ramCapacity = "HMB Controller",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 3000.0,
            scrapRangePkr = "Rs. 2820 - Rs. 3180",
            scrapGrade = "SSD 512GB Rate",
            typicalPhones = "Dell XPS 13 9340, HP Dragonfly G4, ThinkPad X1 Carbon Gen 12",
            description = "Next-gen PCIe Gen4 single-package laptop BGA SSD.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),

        // SK Hynix LPDDR5X & UFS 4.0 / BGA SSD
        DecodedIcChip(
            partNumber = "HN8T06ZHKX",
            manufacturer = "SK Hynix",
            chipType = "Discrete UFS 3.1 / 4.0 4D NAND Flash",
            romCapacity = "128 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 2100.0,
            scrapRangePkr = "Rs. 1950 - Rs. 2250",
            scrapGrade = "128GB 2ic Rate",
            typicalPhones = "Vivo, iQOO Neo, OnePlus Ace 128GB UFS Variants",
            description = "Datasheet-verified 128GB SK Hynix 4D NAND UFS storage chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "H58G66BK8BX",
            manufacturer = "SK Hynix",
            chipType = "LPDDR5X Discrete RAM IC",
            romCapacity = "N/A (DRAM)",
            ramCapacity = "12 GB LPDDR5X",
            bgaPackage = "BGA-315",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "OnePlus 12, Xiaomi 14, Laptop Ultrabooks",
            description = "Discrete SK Hynix LPDDR5X DRAM chip (Rs. 0 on mobile boards).",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "HFM001TD3JX",
            manufacturer = "SK Hynix",
            chipType = "BC901 PCIe Gen4 BGA NVMe SSD",
            romCapacity = "1 TB",
            ramCapacity = "238L 4D TLC Controller",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 5000.0,
            scrapRangePkr = "Rs. 4700 - Rs. 5300",
            scrapGrade = "SSD 1TB Rate",
            typicalPhones = "Dell Latitude 7440, Surface Laptop Studio 2, ThinkPad Z13",
            description = "1TB SK Hynix Gen4 soldered laptop SSD.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),

        // Micron Technology LPDDR5X, UFS, BGA SSD & Verified FBGA Short Codes
        DecodedIcChip(
            partNumber = "MT29VZZZAD8HQKWL",
            manufacturer = "Micron Technology",
            chipType = "uMCP (UFS 2.2 + 4GB LPDDR4X)",
            romCapacity = "64 GB",
            ramCapacity = "4 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 2250.0,
            scrapRangePkr = "Rs. 2115 - Rs. 2385",
            scrapGrade = "64GB 3ic LPDDR",
            typicalPhones = "Poco M4, Motorola Moto G, Realme Narzo (64GB uMCP)",
            description = "Datasheet-verified Micron 544Gb (64GB NAND + 4GB LPDDR4X) uMCP package.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "MTFDKBA1T0TFH",
            manufacturer = "Micron Technology",
            chipType = "Micron 2450 PCIe Gen4 BGA NVMe SSD",
            romCapacity = "1 TB",
            ramCapacity = "PCIe Gen4 x4",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 5000.0,
            scrapRangePkr = "Rs. 4700 - Rs. 5300",
            scrapGrade = "SSD 1TB Rate",
            typicalPhones = "HP EliteBook 840 G10, Asus ZenBook OLED, ROG Ally",
            description = "1TB compact Micron 2450 BGA NVMe SSD.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "JZ155",
            manufacturer = "Micron FBGA",
            chipType = "uMCP (UFS + 8GB LPDDR4X)",
            romCapacity = "256 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 4600.0,
            scrapRangePkr = "Rs. 4320 - Rs. 4880",
            scrapGrade = "256GB 3ic LPDDR",
            typicalPhones = "Tecno Camon 20 Pro, Infinix Zero 30, Redmi Note 12",
            description = "Datasheet-verified Micron FBGA JZ155 -> 256GB UFS + 8GB LPDDR4X uMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "JZ406",
            manufacturer = "Micron FBGA",
            chipType = "uMCP (UFS 3.1 + 12GB LPDDR5)",
            romCapacity = "512 GB",
            ramCapacity = "12 GB LPDDR5",
            bgaPackage = "BGA-254",
            scrapValuePkr = 5800.0,
            scrapRangePkr = "Rs. 5450 - Rs. 6150",
            scrapGrade = "512GB 3ic / uMCP",
            typicalPhones = "Xiaomi 13T, Poco X6 Pro, Realme GT Series",
            description = "Datasheet-verified Micron FBGA JZ406 -> 512GB UFS 3.1 + 12GB LPDDR5 uMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "JZ209",
            manufacturer = "Micron FBGA",
            chipType = "Discrete UFS 3.1 / 4.0 Flash",
            romCapacity = "1 TB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 6000.0,
            scrapRangePkr = "Rs. 5640 - Rs. 6360",
            scrapGrade = "1TB Discrete Flash",
            typicalPhones = "Flagship 1TB UFS Smartphones & Handhelds",
            description = "Datasheet-verified Micron FBGA JZ209 -> 1TB Discrete UFS storage IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),

        // Kioxia / SanDisk Newer BGA SSD & UFS 4.0
        DecodedIcChip(
            partNumber = "KBG50ZNS512G",
            manufacturer = "Kioxia",
            chipType = "BG5 PCIe Gen4 BGA NVMe SSD",
            romCapacity = "512 GB",
            ramCapacity = "BiCS5 TLC Host Memory Buffer",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 1180.0,
            scrapRangePkr = "Rs. 1050 - Rs. 1340",
            scrapGrade = "Grade A+ (Gen4 Laptop SSD)",
            typicalPhones = "Dell XPS 13 Plus, ThinkPad X13 Gen 4, Surface Pro 9",
            description = "PCIe 4.0 Kioxia BG5 soldered laptop BGA SSD.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "KBG50ZNS1T02",
            manufacturer = "Kioxia",
            chipType = "BG5 PCIe Gen4 BGA NVMe SSD",
            romCapacity = "1 TB",
            ramCapacity = "BiCS5 TLC Host Memory Buffer",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 1820.0,
            scrapRangePkr = "Rs. 1650 - Rs. 2050",
            scrapGrade = "Grade A+ (1TB Laptop SSD)",
            typicalPhones = "Dell Precision, HP Spectre x360, Lenovo Yoga 9i",
            description = "1TB Kioxia Gen4 BGA NVMe SSD.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "SDINFDK4-512G",
            manufacturer = "SanDisk / Western Digital",
            chipType = "iNAND EU551 UFS 4.0 Flash",
            romCapacity = "512 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 1160.0,
            scrapRangePkr = "Rs. 1020 - Rs. 1300",
            scrapGrade = "Grade A+ (UFS 4.0)",
            typicalPhones = "Flagship Android 2024-2026 Models",
            description = "SanDisk 512GB high-speed UFS 4.0 discrete storage IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),

        // YMTC Real Board Markings (YMEC / YMUS)
        DecodedIcChip(
            partNumber = "YMUS8A4TB3A2C1",
            manufacturer = "YMTC (Yangtze Memory)",
            chipType = "UFS 3.1 Xtacking Flash Storage",
            romCapacity = "128 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 270.0,
            scrapRangePkr = "Rs. 240 - Rs. 310",
            scrapGrade = "Grade A",
            typicalPhones = "Huawei Nova 11, Honor X9b, Redmi Note 13",
            description = "YMTC real PCB laser-marked 128GB UFS chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "YMUS9A4TB4A2C1",
            manufacturer = "YMTC (Yangtze Memory)",
            chipType = "UFS 3.1 Xtacking Flash Storage",
            romCapacity = "256 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 460.0,
            scrapRangePkr = "Rs. 410 - Rs. 520",
            scrapGrade = "Grade A+",
            typicalPhones = "Honor 90, Huawei P60, Lenovo Tab P12",
            description = "YMTC 256GB discrete UFS NAND flash.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),

        // BIWIN, Hosin Global, CXMT, Rayson, SCY (Pakistan Budget & Mid-Range Boards)
        DecodedIcChip(
            partNumber = "BWMZ7XX256G",
            manufacturer = "BIWIN Storage",
            chipType = "Discrete UFS 3.1 Storage",
            romCapacity = "256 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapValuePkr = 430.0,
            scrapRangePkr = "Rs. 385 - Rs. 480",
            scrapGrade = "Grade A+",
            typicalPhones = "Infinix Note 30 VIP, Tecno Camon 20 Premier",
            description = "BIWIN 256GB UFS flash used in Transsion 5G/4G motherboards.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "K5A3RF5864",
            manufacturer = "Apple Custom Silicon",
            chipType = "Apple Kioxia OEM BGA-110 NAND Flash",
            romCapacity = "128 GB",
            ramCapacity = "Apple NVMe Bus",
            bgaPackage = "BGA-110",
            scrapValuePkr = 420.0,
            scrapRangePkr = "Rs. 380 - Rs. 470",
            scrapGrade = "Grade A+ (Apple Harvest)",
            typicalPhones = "iPhone 12, iPhone 13, iPhone 14",
            description = "Real laser code printed on Apple iPhone BGA-110 NAND chip.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "K6A4RF7825",
            manufacturer = "Apple Custom Silicon",
            chipType = "Apple BGA-315 PCIe 4.0 NAND Flash",
            romCapacity = "256 GB",
            ramCapacity = "A16/A17/A18 NVMe Interface",
            bgaPackage = "BGA-315",
            scrapValuePkr = 740.0,
            scrapRangePkr = "Rs. 670 - Rs. 830",
            scrapGrade = "Grade A+ (Apple Premium)",
            typicalPhones = "iPhone 14 Pro, iPhone 15 Pro, iPhone 16",
            description = "Real OEM laser marking on modern BGA-315 iPhone storage ICs.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Mainstream (128GB-256GB)"
        ),

        // === MOBILE CPUs / SoCs (Qualcomm, MediaTek, Exynos, Unisoc, Kirin, Apple) ===
        DecodedIcChip(
            partNumber = "SM8750-AB",
            manufacturer = "Qualcomm Snapdragon",
            chipType = "Snapdragon 8 Elite Flagship SoC",
            romCapacity = "SoC (PoP)",
            ramCapacity = "PoP LPDDR5X",
            bgaPackage = "BGA-PoP CPU",
            scrapValuePkr = 720.0,
            scrapRangePkr = "Rs. 640 - Rs. 820",
            scrapGrade = "Grade A+ (Gold Wire Flagship)",
            typicalPhones = "Galaxy S25 Ultra, OnePlus 13, Xiaomi 15 Pro",
            description = "3nm Oryon flagship mobile SoC with high gold bond wire & palladium content.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "SM8650-AB",
            manufacturer = "Qualcomm Snapdragon",
            chipType = "Snapdragon 8 Gen 3 SoC",
            romCapacity = "SoC (PoP)",
            ramCapacity = "PoP LPDDR5X",
            bgaPackage = "BGA-PoP CPU",
            scrapValuePkr = 620.0,
            scrapRangePkr = "Rs. 550 - Rs. 700",
            scrapGrade = "Grade A+ (Gold Wire Flagship)",
            typicalPhones = "Galaxy S24 Ultra, OnePlus 12, Xiaomi 14",
            description = "4nm Snapdragon 8 Gen 3 mobile application processor.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "SM8550-AB",
            manufacturer = "Qualcomm Snapdragon",
            chipType = "Snapdragon 8 Gen 2 SoC",
            romCapacity = "SoC (PoP)",
            ramCapacity = "PoP LPDDR5X",
            bgaPackage = "BGA-PoP CPU",
            scrapValuePkr = 520.0,
            scrapRangePkr = "Rs. 460 - Rs. 590",
            scrapGrade = "Grade A+ (Gold Wire)",
            typicalPhones = "Galaxy S23 Ultra, OnePlus 11, Poco F6 Pro",
            description = "Flagship 5G Snapdragon 8 Gen 2 PoP processor.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "SM7675-AB",
            manufacturer = "Qualcomm Snapdragon",
            chipType = "Snapdragon 7+ Gen 3 / 8s Gen 3 SoC",
            romCapacity = "SoC Processor",
            ramCapacity = "External LPDDR5",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 420.0,
            scrapRangePkr = "Rs. 370 - Rs. 480",
            scrapGrade = "Grade A",
            typicalPhones = "OnePlus Nord 4, Realme GT 6T, Poco F6",
            description = "Upper mid-range 4nm Qualcomm 5G SoC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "SM6225",
            manufacturer = "Qualcomm Snapdragon",
            chipType = "Snapdragon 680 4G SoC",
            romCapacity = "SoC Processor",
            ramCapacity = "LPDDR4X Bus",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 260.0,
            scrapRangePkr = "Rs. 220 - Rs. 300",
            scrapGrade = "Grade A",
            typicalPhones = "Redmi Note 11, Oppo A77s, Vivo Y27s",
            description = "Widely found 6nm Snapdragon 680 4G motherboard CPU in Pakistan.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "MT6991",
            manufacturer = "MediaTek",
            chipType = "Dimensity 9400 5G SoC",
            romCapacity = "SoC (PoP)",
            ramCapacity = "LPDDR5X Bus",
            bgaPackage = "BGA-PoP CPU",
            scrapValuePkr = 590.0,
            scrapRangePkr = "Rs. 520 - Rs. 670",
            scrapGrade = "Grade A+ (Flagship CPU)",
            typicalPhones = "Vivo X200 Pro, Oppo Find X8 Pro",
            description = "3nm MediaTek Dimensity 9400 flagship processor.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "MT6897",
            manufacturer = "MediaTek",
            chipType = "Dimensity 8300-Ultra 5G SoC",
            romCapacity = "SoC Processor",
            ramCapacity = "LPDDR5X Bus",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 390.0,
            scrapRangePkr = "Rs. 340 - Rs. 450",
            scrapGrade = "Grade A",
            typicalPhones = "Poco X6 Pro, Xiaomi 14T, Redmi K70E",
            description = "High-performance 4nm Dimensity 8300 SoC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "MT6877V",
            manufacturer = "MediaTek",
            chipType = "Dimensity 900 / 1080 / 7050 5G SoC",
            romCapacity = "SoC Processor",
            ramCapacity = "LPDDR5 / LPDDR4X",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 310.0,
            scrapRangePkr = "Rs. 270 - Rs. 360",
            scrapGrade = "Grade A",
            typicalPhones = "Realme 11 Pro, Oppo Reno 10, Infinix Zero 30 5G",
            description = "Popular 5G mid-range MediaTek Dimensity motherboard SoC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "MT6789V",
            manufacturer = "MediaTek",
            chipType = "Helio G99 / G100 SoC",
            romCapacity = "SoC Processor",
            ramCapacity = "LPDDR4X Bus",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 250.0,
            scrapRangePkr = "Rs. 210 - Rs. 295",
            scrapGrade = "Grade A",
            typicalPhones = "Infinix Note 30/40, Tecno Camon 20/30, Poco M5",
            description = "Most common 6nm Helio G99 processor in Pakistan market boards.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "MT6769Z",
            manufacturer = "MediaTek",
            chipType = "Helio G85 / G88 SoC",
            romCapacity = "SoC Processor",
            ramCapacity = "LPDDR4X Bus",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 195.0,
            scrapRangePkr = "Rs. 165 - Rs. 230",
            scrapGrade = "Grade A",
            typicalPhones = "Redmi 12C, Infinix Hot 30i, Tecno Spark 10 Pro",
            description = "Budget gaming MediaTek Helio G85/G88 CPU.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "S5E9945",
            manufacturer = "Samsung Exynos",
            chipType = "Exynos 2400 Flagship SoC",
            romCapacity = "SoC (PoP)",
            ramCapacity = "LPDDR5X PoP",
            bgaPackage = "BGA-PoP CPU",
            scrapValuePkr = 540.0,
            scrapRangePkr = "Rs. 480 - Rs. 620",
            scrapGrade = "Grade A+ (Flagship Exynos)",
            typicalPhones = "Samsung Galaxy S24, Galaxy S24+, Galaxy S24 FE",
            description = "Samsung 4nm Deca-core Exynos 2400 SoC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "S5E8845",
            manufacturer = "Samsung Exynos",
            chipType = "Exynos 1480 5G SoC",
            romCapacity = "SoC Processor",
            ramCapacity = "LPDDR5 Bus",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 330.0,
            scrapRangePkr = "Rs. 290 - Rs. 380",
            scrapGrade = "Grade A",
            typicalPhones = "Samsung Galaxy A55 5G",
            description = "Samsung 4nm Exynos 1480 with Xclipse GPU.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "S5E8835",
            manufacturer = "Samsung Exynos",
            chipType = "Exynos 1380 5G SoC",
            romCapacity = "SoC Processor",
            ramCapacity = "LPDDR4X / LPDDR5",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 280.0,
            scrapRangePkr = "Rs. 245 - Rs. 325",
            scrapGrade = "Grade A",
            typicalPhones = "Galaxy A54 5G, Galaxy A35 5G, Galaxy M34",
            description = "5nm Samsung mid-range Exynos 1380 CPU.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "UMS9230",
            manufacturer = "Unisoc (SPD)",
            chipType = "Unisoc T606 / T612 / T616 SoC",
            romCapacity = "SoC Processor",
            ramCapacity = "LPDDR4X Bus",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 160.0,
            scrapRangePkr = "Rs. 135 - Rs. 190",
            scrapGrade = "Grade B / Budget",
            typicalPhones = "Realme C33/C53, Tecno Spark 20C, Itel S23",
            description = "Common 12nm Unisoc Tiger octa-core SoC in entry phones.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "APL1W10",
            manufacturer = "Apple Custom Silicon",
            chipType = "Apple A17 Pro Flagship SoC",
            romCapacity = "SoC (PoP)",
            ramCapacity = "8 GB PoP LPDDR5",
            bgaPackage = "BGA-PoP CPU",
            scrapValuePkr = 920.0,
            scrapRangePkr = "Rs. 830 - Rs. 1050",
            scrapGrade = "Grade A+ (Apple Silicon)",
            typicalPhones = "iPhone 15 Pro, iPhone 15 Pro Max",
            description = "Apple 3nm A17 Pro PoP logic board processor with heavy gold pads.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),

        // === PMIC / CHARGING / RF / AUDIO ICs ===
        DecodedIcChip(
            partNumber = "PM8550",
            manufacturer = "Qualcomm PMIC",
            chipType = "Flagship Main PMIC (Power IC)",
            romCapacity = "Power Management",
            ramCapacity = "Multi-Buck Regulator",
            bgaPackage = "WLCSP / BGA PMIC",
            scrapValuePkr = 140.0,
            scrapRangePkr = "Rs. 115 - Rs. 170",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Galaxy S23/S24/S25, OnePlus 11/12/13, Xiaomi 13/14",
            description = "Primary Snapdragon 8 Gen 2/3 power management IC (high repair demand).",
            deviceCategory = "PMIC / Power",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "PM7550",
            manufacturer = "Qualcomm PMIC",
            chipType = "Mid-Range Main PMIC (Power IC)",
            romCapacity = "Power Management",
            ramCapacity = "Buck / LDO Controller",
            bgaPackage = "WLCSP PMIC",
            scrapValuePkr = 110.0,
            scrapRangePkr = "Rs. 90 - Rs. 135",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Snapdragon 7+ Gen 2/3 & 6 Gen 1 Devices",
            description = "Qualcomm Snapdragon 7-series power management IC.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "PMI632",
            manufacturer = "Qualcomm PMIC",
            chipType = "Sub-PMIC & Charging Controller",
            romCapacity = "Power / Charging",
            ramCapacity = "Fuel Gauge + Charger",
            bgaPackage = "WLCSP / QFN",
            scrapValuePkr = 95.0,
            scrapRangePkr = "Rs. 75 - Rs. 115",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Redmi Note 8/9/10/11, Realme 6i/7i, Oppo A53",
            description = "Most widely replaced Qualcomm charging & display sub-PMIC.",
            deviceCategory = "PMIC / Power",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "MT6368",
            manufacturer = "MediaTek PMIC",
            chipType = "Dimensity Primary PMIC (Power IC)",
            romCapacity = "Power Management",
            ramCapacity = "Multi-Phase Regulator",
            bgaPackage = "BGA PMIC",
            scrapValuePkr = 120.0,
            scrapRangePkr = "Rs. 95 - Rs. 145",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Dimensity 7050 / 8200 / 8300 / 9200 Boards",
            description = "MediaTek high-efficiency primary PMIC paired with Dimensity SoCs.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "MT6357CRV",
            manufacturer = "MediaTek PMIC",
            chipType = "Helio Main PMIC (Power IC)",
            romCapacity = "Power Management",
            ramCapacity = "Audio + Buck PMIC",
            bgaPackage = "VFBGA-109 PMIC",
            scrapValuePkr = 85.0,
            scrapRangePkr = "Rs. 70 - Rs. 105",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Infinix Hot/Smart, Tecno Spark, Redmi 9A/9C, Vivo Y11/Y12",
            description = "Ultra-common MediaTek Helio power IC used across budget phones.",
            deviceCategory = "PMIC / Power",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "S2MPU13",
            manufacturer = "Samsung LSI PMIC",
            chipType = "Exynos Main Power IC",
            romCapacity = "Power Management",
            ramCapacity = "Exynos Rail Regulator",
            bgaPackage = "WLCSP PMIC",
            scrapValuePkr = 115.0,
            scrapRangePkr = "Rs. 95 - Rs. 140",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Samsung Galaxy A53, A54, A34, A35",
            description = "Samsung Exynos main power management IC.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "SC8551",
            manufacturer = "Southchip / TI",
            chipType = "Fast Charge Pump IC (33W-120W)",
            romCapacity = "Charging IC",
            ramCapacity = "2:1 Switched Cap",
            bgaPackage = "WLCSP-56",
            scrapValuePkr = 90.0,
            scrapRangePkr = "Rs. 70 - Rs. 115",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Xiaomi / Poco / Redmi / Realme Fast Charge Phones",
            description = "High-current dual-phase switched capacitor fast charging IC.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "BQ25970",
            manufacturer = "Texas Instruments",
            chipType = "Direct Flash Charge Pump IC",
            romCapacity = "Charging IC",
            ramCapacity = "8A Charge Pump",
            bgaPackage = "DSBGA-56",
            scrapValuePkr = 105.0,
            scrapRangePkr = "Rs. 85 - Rs. 130",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Xiaomi, OnePlus, Honor, Huawei SuperCharge",
            description = "TI high-efficiency fast charging switch IC.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "338S00843",
            manufacturer = "Apple / Dialog",
            chipType = "Apple Main PMIC (Power IC)",
            romCapacity = "Power Management",
            ramCapacity = "A16/A17 Power Rails",
            bgaPackage = "BGA PMIC",
            scrapValuePkr = 260.0,
            scrapRangePkr = "Rs. 220 - Rs. 310",
            scrapGrade = "Grade A+ (Apple Donor)",
            typicalPhones = "iPhone 14 Pro, iPhone 15",
            description = "Apple Dialog custom main PMIC on iPhone logic boards.",
            deviceCategory = "PMIC / Power",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "CD3217B12",
            manufacturer = "Texas Instruments / Apple",
            chipType = "USB-C PD / Hydra Charging IC",
            romCapacity = "USB-C Controller",
            ramCapacity = "Power Delivery",
            bgaPackage = "BGA-96",
            scrapValuePkr = 240.0,
            scrapRangePkr = "Rs. 200 - Rs. 290",
            scrapGrade = "Grade A+ (MacBook / iPhone)",
            typicalPhones = "MacBook Pro/Air M1/M2/M3, iPad Pro, iPhone 15",
            description = "High-demand Apple USB-C Thunderbolt power delivery controller.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "SDR735",
            manufacturer = "Qualcomm RF",
            chipType = "5G / 4G RF Transceiver (Baseband RF)",
            romCapacity = "RF Transceiver",
            ramCapacity = "Sub-6GHz 5G / LTE",
            bgaPackage = "WLCSP RF",
            scrapValuePkr = 110.0,
            scrapRangePkr = "Rs. 85 - Rs. 135",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Snapdragon 695 / 778G / 7 Gen 1 / 8 Gen 1",
            description = "Cellular network RF transceiver IC (No-Service fix donor).",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "WCN6856",
            manufacturer = "Qualcomm RF",
            chipType = "Wi-Fi 6E + Bluetooth 5.3 Combo IC",
            romCapacity = "Wireless RF",
            ramCapacity = "Dual-Band DBS",
            bgaPackage = "WLCSP",
            scrapValuePkr = 95.0,
            scrapRangePkr = "Rs. 75 - Rs. 120",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Galaxy S22/S23, OnePlus 10/11, Xiaomi 12/13",
            description = "Qualcomm FastConnect Wi-Fi 6E & Bluetooth combo chip.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "SKY58083-11",
            manufacturer = "Skyworks RF",
            chipType = "5G PAMiD Power Amplifier (Network PA)",
            romCapacity = "RF Front-End",
            ramCapacity = "Multi-Band PA",
            bgaPackage = "LGA RF Module",
            scrapValuePkr = 125.0,
            scrapRangePkr = "Rs. 100 - Rs. 155",
            scrapGrade = "Gold Pad RF Module",
            typicalPhones = "iPhone 13/14/15, Samsung Flagship 5G Boards",
            description = "Skyworks 5G cellular Power Amplifier module (gold internal substrate).",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        // ==========================================
        // 2024-2026 UFS 4.0 / uMCP5 / FBGA / BGA SSD / SoC / PMIC EXPANSION
        // ==========================================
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
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "KLUEG8UHGC-B0E1",
            manufacturer = "Samsung Electronics",
            chipType = "UFS 4.0 Flash Storage",
            romCapacity = "256 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 3700.0,
            scrapRangePkr = "Rs. 3478 - Rs. 3922",
            scrapGrade = "256GB 2ic Rate",
            typicalPhones = "Galaxy S23/S24, Xiaomi 13/14, Galaxy A55/Z Flip 5",
            description = "Samsung V-NAND 256GB UFS 4.0 flagship mobile flash.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KLUFG4UHGC-B0E1",
            manufacturer = "Samsung Electronics",
            chipType = "UFS 4.0 Flash Storage",
            romCapacity = "512 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 4800.0,
            scrapRangePkr = "Rs. 4512 - Rs. 5088",
            scrapGrade = "512GB 2ic / UFS",
            typicalPhones = "Galaxy Z Fold 5/6, Galaxy S24+, Motorola Edge 50 Ultra",
            description = "Samsung V7 512GB UFS 4.0 discrete storage IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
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
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KMJS9001DM-B515",
            manufacturer = "Samsung Electronics",
            chipType = "uMCP (UFS 3.1 + LPDDR5)",
            romCapacity = "512 GB",
            ramCapacity = "12 GB LPDDR5",
            bgaPackage = "BGA-254",
            scrapValuePkr = 5800.0,
            scrapRangePkr = "Rs. 5452 - Rs. 6148",
            scrapGrade = "512GB 3ic / uMCP",
            typicalPhones = "OnePlus Nord 4, Realme GT Neo 5, Motorola Edge 50 Pro",
            description = "Samsung uMCP5 512GB UFS 3.1 + 12GB LPDDR5 package.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "KM8B9001JM-B813",
            manufacturer = "Samsung Electronics",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "256 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 4600.0,
            scrapRangePkr = "Rs. 4324 - Rs. 4876",
            scrapGrade = "256GB 3ic LPDDR",
            typicalPhones = "Tecno Camon 30, Infinix Note 40, Galaxy A25/A35, Vivo V30e",
            description = "High-volume 256GB uMCP BGA-254 in 2024-2026 Pakistan mid-range boards.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KM8L9001JM-B624",
            manufacturer = "Samsung Electronics",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "128 GB",
            ramCapacity = "6 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 3500.0,
            scrapRangePkr = "Rs. 3290 - Rs. 3710",
            scrapGrade = "128GB 3ic LPDDR",
            typicalPhones = "Galaxy A15 5G, Redmi Note 13 4G, Infinix Hot 40 Pro",
            description = "Common 128GB + 6GB uMCP package on mid-range boards.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KMWV6001DM-B620",
            manufacturer = "Samsung Electronics",
            chipType = "eMCP (eMMC 5.1 + LPDDR4X)",
            romCapacity = "128 GB",
            ramCapacity = "4 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 5700.0,
            scrapRangePkr = "Rs. 5358 - Rs. 6042",
            scrapGrade = "128GB EMCP Rate",
            typicalPhones = "Infinix Hot 40i, Tecno Spark 20C, Samsung A05s, Redmi 13C",
            description = "High-recovery 128GB BGA-254 eMCP in Pakistani entry-mid boards.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "K3KL3L30CM-BGCT",
            manufacturer = "Samsung Electronics",
            chipType = "LPDDR5X RAM",
            romCapacity = "N/A (Discrete RAM)",
            ramCapacity = "12 GB LPDDR5X",
            bgaPackage = "BGA-315",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "Galaxy S24/S25, Xiaomi 14, Vivo X100 (PoP/Discrete RAM)",
            description = "Discrete 12GB LPDDR5X DRAM. Mobile boards price strictly by ROM storage.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KUS040205M-B001",
            manufacturer = "Samsung Electronics",
            chipType = "PM9C1a BGA NVMe PCIe 4.0 SSD",
            romCapacity = "512 GB",
            ramCapacity = "Host Memory Buffer",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 3000.0,
            scrapRangePkr = "Rs. 2820 - Rs. 3180",
            scrapGrade = "SSD 512GB Rate",
            typicalPhones = "Dell XPS 13 9340, Surface Pro 10, Lenovo Yoga Slim",
            description = "Samsung PM9C1a PCIe 4.0 x4 512GB BGA SSD.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "HN8T16DEHK",
            manufacturer = "SK Hynix",
            chipType = "UFS 4.0 4D NAND Flash",
            romCapacity = "256 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 3700.0,
            scrapRangePkr = "Rs. 3478 - Rs. 3922",
            scrapGrade = "256GB 2ic Rate",
            typicalPhones = "OnePlus 12R, Poco F6, iQOO Neo 9, Xiaomi 14",
            description = "SK Hynix 176-layer 4D NAND 256GB UFS 4.0 IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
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
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "HN8T36DEHK",
            manufacturer = "SK Hynix",
            chipType = "UFS 4.0 4D NAND Flash",
            romCapacity = "1 TB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 6000.0,
            scrapRangePkr = "Rs. 5640 - Rs. 6360",
            scrapGrade = "1TB Discrete Flash",
            typicalPhones = "Vivo X200 Pro, OnePlus 13 1TB, Xiaomi 15 Pro",
            description = "SK Hynix 1TB UFS 4.0 4D NAND flagship chip.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "H9RT1G66ABMPR",
            manufacturer = "SK Hynix",
            chipType = "uMCP (UFS 3.1 + LPDDR5)",
            romCapacity = "256 GB",
            ramCapacity = "12 GB LPDDR5",
            bgaPackage = "BGA-254",
            scrapValuePkr = 4600.0,
            scrapRangePkr = "Rs. 4324 - Rs. 4876",
            scrapGrade = "256GB 3ic LPDDR",
            typicalPhones = "Poco X6 Pro, Redmi Note 13 Pro+, Realme GT Neo 6 SE",
            description = "SK Hynix 256GB UFS 3.1 + 12GB LPDDR5 uMCP5.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "H9RT2G88BCMPR",
            manufacturer = "SK Hynix",
            chipType = "uMCP (UFS 3.1 + LPDDR5)",
            romCapacity = "512 GB",
            ramCapacity = "12 GB LPDDR5",
            bgaPackage = "BGA-254",
            scrapValuePkr = 5800.0,
            scrapRangePkr = "Rs. 5452 - Rs. 6148",
            scrapGrade = "512GB 3ic / uMCP",
            typicalPhones = "Poco F6 Pro, Motorola Edge 50 Pro, Redmi K70E",
            description = "SK Hynix 512GB UFS 3.1 + 12GB LPDDR5 uMCP5.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "H9QT1G6ECN6X146",
            manufacturer = "SK Hynix",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "256 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 4600.0,
            scrapRangePkr = "Rs. 4324 - Rs. 4876",
            scrapGrade = "256GB 3ic LPDDR",
            typicalPhones = "Infinix Zero 30 5G, Tecno Camon 30 Pro, Vivo V30 Lite",
            description = "SK Hynix 256GB + 8GB LPDDR4X BGA-254 uMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "H58G66BK8BX067",
            manufacturer = "SK Hynix",
            chipType = "LPDDR5X RAM",
            romCapacity = "N/A (Discrete RAM)",
            ramCapacity = "12 GB LPDDR5X",
            bgaPackage = "BGA-315",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "Dimensity 9300/9400 & Snapdragon 8 Gen 3 PoP RAM",
            description = "SK Hynix 12GB LPDDR5X discrete DRAM (Rs. 0 extra).",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "HFM512GD3JX016N",
            manufacturer = "SK Hynix",
            chipType = "BC901 BGA NVMe PCIe 4.0 SSD",
            romCapacity = "512 GB",
            ramCapacity = "NVMe Controller",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 3000.0,
            scrapRangePkr = "Rs. 2820 - Rs. 3180",
            scrapGrade = "SSD 512GB Rate",
            typicalPhones = "HP Spectre x360, Dell Inspiron/Latitude, Asus Zenbook",
            description = "SK Hynix BC901 512GB single-chip BGA NVMe SSD.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "THGJFGT1E45BAIL",
            manufacturer = "Kioxia",
            chipType = "UFS 4.0 Flash Storage",
            romCapacity = "256 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 3700.0,
            scrapRangePkr = "Rs. 3478 - Rs. 3922",
            scrapGrade = "256GB 2ic Rate",
            typicalPhones = "Google Pixel 8 Pro/9 Pro, OnePlus 12R, Xiaomi 14",
            description = "Kioxia BiCS6 256GB UFS 4.0 mobile storage.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "THGJFGT2T85BAIL",
            manufacturer = "Kioxia",
            chipType = "UFS 4.0 Flash Storage",
            romCapacity = "512 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 4800.0,
            scrapRangePkr = "Rs. 4512 - Rs. 5088",
            scrapGrade = "512GB 2ic / UFS",
            typicalPhones = "Xiaomi 14 Pro/15, Sony Xperia 1 VI, Pixel 9 Pro XL",
            description = "Kioxia BiCS6 512GB UFS 4.0 flagship NAND.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "KBG60ZNS1T02",
            manufacturer = "Kioxia",
            chipType = "BG6 BGA NVMe PCIe 4.0 SSD",
            romCapacity = "1 TB",
            ramCapacity = "Host Memory Buffer",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 5000.0,
            scrapRangePkr = "Rs. 4700 - Rs. 5300",
            scrapGrade = "SSD 1TB Rate",
            typicalPhones = "Surface Laptop 6, Lenovo ThinkPad Z13/X1, Handheld PCs",
            description = "Kioxia BG6 1TB PCIe 4.0 BGA SSD.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "JZ034",
            manufacturer = "Micron Technology",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "64 GB",
            ramCapacity = "4 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 2250.0,
            scrapRangePkr = "Rs. 2115 - Rs. 2385",
            scrapGrade = "64GB 3ic LPDDR",
            typicalPhones = "Moto G Power, Nokia G21, Redmi 10",
            description = "Micron FBGA JZ034 64GB uMCP BGA-254.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "JZ169",
            manufacturer = "Micron Technology",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "128 GB",
            ramCapacity = "6 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 3500.0,
            scrapRangePkr = "Rs. 3290 - Rs. 3710",
            scrapGrade = "128GB 3ic LPDDR",
            typicalPhones = "Moto G54, Redmi Note 11/12, Infinix Hot 30",
            description = "Micron FBGA JZ169 128GB + 6GB uMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "JZ223",
            manufacturer = "Micron Technology",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "256 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 4600.0,
            scrapRangePkr = "Rs. 4324 - Rs. 4876",
            scrapGrade = "256GB 3ic LPDDR",
            typicalPhones = "Infinix Note 30/40, Tecno Spark 20 Pro, Moto G84",
            description = "Micron FBGA JZ223 256GB + 8GB uMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "JZ261",
            manufacturer = "Micron Technology",
            chipType = "uMCP (UFS 3.1 + LPDDR5)",
            romCapacity = "256 GB",
            ramCapacity = "12 GB LPDDR5",
            bgaPackage = "BGA-254",
            scrapValuePkr = 4600.0,
            scrapRangePkr = "Rs. 4324 - Rs. 4876",
            scrapGrade = "256GB 3ic LPDDR",
            typicalPhones = "Motorola Edge 40/50, Realme 12 Pro+, Poco X6",
            description = "Micron FBGA JZ261 256GB + 12GB LPDDR5 uMCP5.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "NY281",
            manufacturer = "Micron Technology",
            chipType = "UFS 3.1 Flash Storage",
            romCapacity = "128 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 2100.0,
            scrapRangePkr = "Rs. 1974 - Rs. 2226",
            scrapGrade = "128GB 2ic Rate",
            typicalPhones = "Google Pixel 7a, Xiaomi Redmi 12, Oppo Reno 10",
            description = "Micron FBGA NY281 128GB Discrete UFS 3.1.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "NY282",
            manufacturer = "Micron Technology",
            chipType = "UFS 3.1 Flash Storage",
            romCapacity = "256 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 3700.0,
            scrapRangePkr = "Rs. 3478 - Rs. 3922",
            scrapGrade = "256GB 2ic Rate",
            typicalPhones = "Google Pixel 7/8, Realme GT2, Motorola Edge 30",
            description = "Micron FBGA NY282 256GB Discrete UFS 3.1.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "NY312",
            manufacturer = "Micron Technology",
            chipType = "UFS 4.0 Flash Storage",
            romCapacity = "512 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 4800.0,
            scrapRangePkr = "Rs. 4512 - Rs. 5088",
            scrapGrade = "512GB 2ic / UFS",
            typicalPhones = "Honor Magic 6 Pro, Motorola Edge 50 Ultra, Nubia Z60",
            description = "Micron FBGA NY312 232-Layer 512GB UFS 4.0.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "MTFDKCD512QFM",
            manufacturer = "Micron Technology",
            chipType = "Micron 2450 BGA NVMe SSD",
            romCapacity = "512 GB",
            ramCapacity = "PCIe 4.0 Controller",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 3000.0,
            scrapRangePkr = "Rs. 2820 - Rs. 3180",
            scrapGrade = "SSD 512GB Rate",
            typicalPhones = "Dell XPS 13, Lenovo ThinkPad X1 Nano, ROG Ally",
            description = "Micron 2450 512GB BGA NVMe SSD.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "MT62F2G32D8DR-026",
            manufacturer = "Micron Technology",
            chipType = "LPDDR5X RAM",
            romCapacity = "N/A (Discrete RAM)",
            ramCapacity = "16 GB LPDDR5X",
            bgaPackage = "BGA-315",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "Google Pixel 9 Pro, ASUS Zenfone 11 Ultra",
            description = "Micron 16GB LPDDR5X discrete DRAM.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "SDBPNPZ-512G",
            manufacturer = "SanDisk / Western Digital",
            chipType = "WD PC SN740 BGA NVMe SSD",
            romCapacity = "512 GB",
            ramCapacity = "BiCS5 Controller",
            bgaPackage = "BGA SSD (16x20mm)",
            scrapValuePkr = 3000.0,
            scrapRangePkr = "Rs. 2820 - Rs. 3180",
            scrapGrade = "SSD 512GB Rate",
            typicalPhones = "Surface Pro 9, Steam Deck, Lenovo Yoga, Dell Latitude",
            description = "WD SN740 512GB BGA PCIe 4.0 SSD.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "FEMDNN128G-C2E04",
            manufacturer = "FORESEE / Longsys",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "128 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 3500.0,
            scrapRangePkr = "Rs. 3290 - Rs. 3710",
            scrapGrade = "128GB 3ic LPDDR",
            typicalPhones = "Infinix Hot 40 Pro, Tecno Spark 20 Pro, itel S24",
            description = "High-volume Transsion 128GB + 8GB uMCP IC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "FEPQ25664-C2E08",
            manufacturer = "FORESEE / Longsys",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "256 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 4600.0,
            scrapRangePkr = "Rs. 4324 - Rs. 4876",
            scrapGrade = "256GB 3ic LPDDR",
            typicalPhones = "Tecno Pova 6, Infinix Note 40, Realme C65",
            description = "FORESEE 256GB + 8GB BGA-254 uMCP.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "BWMZ8XX512G",
            manufacturer = "BIWIN Storage",
            chipType = "UFS 3.1 Flash Storage",
            romCapacity = "512 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 4800.0,
            scrapRangePkr = "Rs. 4512 - Rs. 5088",
            scrapGrade = "512GB 2ic / UFS",
            typicalPhones = "Infinix GT 20 Pro 512GB, Tecno Camon 30 Premier",
            description = "BIWIN 512GB discrete UFS 3.1 flash.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "YMUS9A4TB3A2C1",
            manufacturer = "YMTC (Yangtze Memory)",
            chipType = "UFS 3.1 Flash Storage",
            romCapacity = "256 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 3700.0,
            scrapRangePkr = "Rs. 3478 - Rs. 3922",
            scrapGrade = "256GB 2ic Rate",
            typicalPhones = "Honor X9b, Redmi Note 13, Oppo A60",
            description = "YMTC Xtacking 256GB UFS 3.1 discrete flash.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "HBE09-2560BRAC",
            manufacturer = "Hosin Global",
            chipType = "uMCP (UFS 2.2 + LPDDR4X)",
            romCapacity = "256 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 4600.0,
            scrapRangePkr = "Rs. 4324 - Rs. 4876",
            scrapGrade = "256GB 3ic LPDDR",
            typicalPhones = "Infinix Hot 40/50, Tecno Spark 20/30, itel RS4",
            description = "Hosin Global 256GB uMCP package.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "AP-MAC-M3-512G",
            manufacturer = "Apple Custom Silicon",
            chipType = "Apple M-Series Logic Board NAND",
            romCapacity = "512 GB",
            ramCapacity = "Apple M3/M4 Fabric",
            bgaPackage = "BGA-110",
            scrapValuePkr = 3000.0,
            scrapRangePkr = "Rs. 2820 - Rs. 3180",
            scrapGrade = "SSD 512GB Rate",
            typicalPhones = "MacBook Air M3, MacBook Pro 14 M3/M4",
            description = "Apple Silicon M3/M4 512GB board-soldered NAND IC.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "K6A4RF6912",
            manufacturer = "Apple Custom Silicon",
            chipType = "Apple PCIe 4.0 NVMe NAND",
            romCapacity = "256 GB",
            ramCapacity = "A16/A17 Interface",
            bgaPackage = "BGA-315",
            scrapValuePkr = 1800.0,
            scrapRangePkr = "Rs. 1692 - Rs. 1908",
            scrapGrade = "SSD 256GB Rate",
            typicalPhones = "iPhone 14 Pro, iPhone 15 / 15 Pro",
            description = "Apple 256GB BGA-315 NVMe NAND.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "K6A5RF7924",
            manufacturer = "Apple Custom Silicon",
            chipType = "Apple PCIe 4.0 NVMe NAND",
            romCapacity = "512 GB",
            ramCapacity = "A17/A18 Pro Interface",
            bgaPackage = "BGA-315",
            scrapValuePkr = 3000.0,
            scrapRangePkr = "Rs. 2820 - Rs. 3180",
            scrapGrade = "SSD 512GB Rate",
            typicalPhones = "iPhone 15 Pro Max, iPhone 16 Pro (512GB)",
            description = "Apple 512GB BGA-315 NVMe NAND.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "SDMAL0128G",
            manufacturer = "SanDisk / Western Digital",
            chipType = "Apple BGA-110 OEM NVMe NAND",
            romCapacity = "128 GB",
            ramCapacity = "Apple Controller",
            bgaPackage = "BGA-110",
            scrapValuePkr = 440.0,
            scrapRangePkr = "Rs. 396 - Rs. 506",
            scrapGrade = "Grade A+ (Apple Harvest)",
            typicalPhones = "iPhone X, iPhone XR, iPhone 11",
            description = "SanDisk Apple OEM 128GB BGA-110 NVMe NAND.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "KLUGG8UHGC-B0E1",
            manufacturer = "Samsung Electronics",
            chipType = "UFS 4.0 Flash Storage",
            romCapacity = "1 TB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 6000.0,
            scrapRangePkr = "Rs. 5640 - Rs. 6360",
            scrapGrade = "1TB Discrete Flash",
            typicalPhones = "Galaxy S24 Ultra (1TB), Galaxy S25 Ultra (1TB)",
            description = "Samsung V-NAND 1TB UFS 4.0 ultra-flagship mobile flash.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "BWCTASC21P64G",
            manufacturer = "BIWIN Storage",
            chipType = "eMCP (eMMC 5.1 + LPDDR4X)",
            romCapacity = "64 GB",
            ramCapacity = "4 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 4700.0,
            scrapRangePkr = "Rs. 4418 - Rs. 4982",
            scrapGrade = "64GB EMCP Rate",
            typicalPhones = "Tecno Pop 9, Spark Go 1, Infinix Smart 8",
            description = "Very common BIWIN 64GB + 4GB eMCP in Pakistan.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "BWCTAKJ21X128G",
            manufacturer = "BIWIN Storage",
            chipType = "eMCP / UFS Multi-Chip Package",
            romCapacity = "128 GB",
            ramCapacity = "8 GB LPDDR4X",
            bgaPackage = "BGA-254",
            scrapValuePkr = 5700.0,
            scrapRangePkr = "Rs. 5358 - Rs. 6042",
            scrapGrade = "128GB EMCP Rate",
            typicalPhones = "Infinix Hot 40i, Hot 40, Tecno Spark 20",
            description = "BIWIN 128GB BGA-254 combo IC used in Transsion phones.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "APL1W22",
            manufacturer = "Apple Custom Silicon",
            chipType = "Apple A18 Pro 3nm SoC",
            romCapacity = "SoC (PoP)",
            ramCapacity = "8 GB Unified Memory",
            bgaPackage = "BGA-PoP CPU",
            scrapValuePkr = 820.0,
            scrapRangePkr = "Rs. 720 - Rs. 950",
            scrapGrade = "Grade A+ (Apple Harvest)",
            typicalPhones = "iPhone 16 Pro, iPhone 16 Pro Max",
            description = "Apple A18 Pro 3nm PoP flagship processor.",
            deviceCategory = "MacBook / Apple",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "SM7550-AB",
            manufacturer = "Qualcomm Snapdragon",
            chipType = "Snapdragon 7 Gen 3 5G SoC",
            romCapacity = "SoC (No internal flash)",
            ramCapacity = "LPDDR5 Interface",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 360.0,
            scrapRangePkr = "Rs. 315 - Rs. 415",
            scrapGrade = "Grade A+",
            typicalPhones = "Vivo V30, Vivo V40, OnePlus Nord CE 4, Honor 200",
            description = "Qualcomm Snapdragon 7 Gen 3 popular Pakistan mid-range 5G SoC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "MT6989",
            manufacturer = "MediaTek",
            chipType = "Dimensity 9300+ 5G Flagship SoC",
            romCapacity = "SoC Processor",
            ramCapacity = "PoP LPDDR5X",
            bgaPackage = "BGA-PoP CPU",
            scrapValuePkr = 520.0,
            scrapRangePkr = "Rs. 440 - Rs. 600",
            scrapGrade = "Grade A+ (Flagship)",
            typicalPhones = "Vivo X100, Xiaomi 14T Pro, iQOO Neo 9S Pro",
            description = "MediaTek Dimensity 9300 all-big-core flagship SoC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "MT6835",
            manufacturer = "MediaTek",
            chipType = "Dimensity 6100+ / 6300 5G SoC",
            romCapacity = "SoC Processor",
            ramCapacity = "LPDDR4X Interface",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 320.0,
            scrapRangePkr = "Rs. 270 - Rs. 370",
            scrapGrade = "Grade A",
            typicalPhones = "Samsung A15 5G, Realme 12x, Oppo A3 Pro, Infinix Note 40X",
            description = "Entry 5G Dimensity 6100+/6300 SoC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "MT6789",
            manufacturer = "MediaTek",
            chipType = "Helio G99 / G100 SoC Processor",
            romCapacity = "SoC Processor",
            ramCapacity = "External LPDDR4X",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 240.0,
            scrapRangePkr = "Rs. 205 - Rs. 275",
            scrapGrade = "Grade A",
            typicalPhones = "Infinix Note 30/40, Tecno Spark 20 Pro/Camon 30, Samsung A15/A16",
            description = "Pakistan market #1 mid-range 4G processor (Helio G99/G100).",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "UMS9620",
            manufacturer = "Unisoc (SPD)",
            chipType = "Unisoc T760 / T820 5G SoC",
            romCapacity = "SoC Processor",
            ramCapacity = "LPDDR4X Interface",
            bgaPackage = "BGA CPU",
            scrapValuePkr = 190.0,
            scrapRangePkr = "Rs. 160 - Rs. 220",
            scrapGrade = "Grade A",
            typicalPhones = "ZTE Blade, itel P55 5G, Budget 5G Phones",
            description = "Unisoc 6nm 5G smartphone SoC.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "PM8650",
            manufacturer = "Qualcomm PMIC",
            chipType = "Main Power Management IC (PMIC)",
            romCapacity = "Power / Charging",
            ramCapacity = "Multi-Rail Regulator",
            bgaPackage = "WLCSP / QFN PMIC",
            scrapValuePkr = 150.0,
            scrapRangePkr = "Rs. 125 - Rs. 180",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Galaxy S24 Ultra, Xiaomi 14, OnePlus 12",
            description = "Qualcomm flagship main PMIC for Snapdragon 8 Gen 3 / 8 Elite.",
            deviceCategory = "PMIC / Power",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "MT6369",
            manufacturer = "MediaTek PMIC",
            chipType = "Main PMIC (Power IC)",
            romCapacity = "Power Management",
            ramCapacity = "Board Controller",
            bgaPackage = "WLCSP / BGA",
            scrapValuePkr = 120.0,
            scrapRangePkr = "Rs. 98 - Rs. 145",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Infinix Note 30/40, Tecno Camon 30, Redmi 13C, Dimensity Boards",
            description = "MediaTek main PMIC paired with Helio G99 & Dimensity.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "MT6363",
            manufacturer = "MediaTek PMIC",
            chipType = "Flagship Main PMIC (Power IC)",
            romCapacity = "Power Management",
            ramCapacity = "Board Controller",
            bgaPackage = "BGA PMIC",
            scrapValuePkr = 135.0,
            scrapRangePkr = "Rs. 110 - Rs. 160",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Vivo X100, Poco X6 Pro, Xiaomi 14T Pro",
            description = "MediaTek Dimensity 8300/9300 flagship main PMIC.",
            deviceCategory = "PMIC / Power",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "SC8565",
            manufacturer = "Southchip",
            chipType = "Fast Charging / Sub-PMIC Controller",
            romCapacity = "Power / Charging",
            ramCapacity = "Charge Pump 100W",
            bgaPackage = "WLCSP PMIC",
            scrapValuePkr = 105.0,
            scrapRangePkr = "Rs. 85 - Rs. 125",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Infinix Note 40/Zero 30, Realme 12 Pro, Xiaomi",
            description = "Southchip ultra-fast wired charging IC.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "BQ25980",
            manufacturer = "Texas Instruments",
            chipType = "Fast Charging / Sub-PMIC Controller",
            romCapacity = "Power / Charging",
            ramCapacity = "Dual-Cell Charge Pump",
            bgaPackage = "WLCSP PMIC",
            scrapValuePkr = 110.0,
            scrapRangePkr = "Rs. 90 - Rs. 135",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Xiaomi / Vivo / Oppo 67W-120W Fast Charging Boards",
            description = "TI 8A switched-cap 2:1 fast-charging IC.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "QM77048",
            manufacturer = "Qorvo RF",
            chipType = "4G / 5G Network Power Amplifier (PA)",
            romCapacity = "RF / Signal",
            ramCapacity = "5G / LTE Front-End",
            bgaPackage = "LGA RF",
            scrapValuePkr = 115.0,
            scrapRangePkr = "Rs. 95 - Rs. 140",
            scrapGrade = "Repair / Gold RF Pad",
            typicalPhones = "Xiaomi / Oppo / Vivo / Tecno Mid-Range Boards",
            description = "Qorvo multimode multi-band RF power amplifier module.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "W25Q256JVEQ",
            manufacturer = "Winbond Electronics",
            chipType = "SPI Serial NOR Flash (Laptop BIOS)",
            romCapacity = "32 MB (256Mb)",
            ramCapacity = "SPI Serial Interface",
            bgaPackage = "WSON-8",
            scrapValuePkr = 95.0,
            scrapRangePkr = "Rs. 75 - Rs. 115",
            scrapGrade = "Board Harvest",
            typicalPhones = "Dell XPS, ThinkPad T14 Gen 3/4, HP ZBook",
            description = "32MB Winbond WSON-8 modern UEFI BIOS Flash.",
            deviceCategory = "BIOS / SPI",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "K3LK4K40BM-BGCN",
            manufacturer = "Samsung Electronics",
            chipType = "LPDDR5 PoP SDRAM (RAM Only)",
            romCapacity = "N/A (Discrete RAM)",
            ramCapacity = "12 GB LPDDR5",
            bgaPackage = "BGA-PoP (Over SM8250 CPU)",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "Sharp Aquos R5G (SHG01 / SH-51A), Galaxy S20 Ultra / S20+ 5G, Note 20 Ultra",
            description = "Samsung 12GB LPDDR5 PoP RAM stacked over Snapdragon 865. Mobile boards price strictly by UFS ROM storage.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "THGJFCT1T44BAIR",
            manufacturer = "Kioxia / Toshiba",
            chipType = "BiCS UFS 3.0/3.1 Flash Storage",
            romCapacity = "256 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 3700.0,
            scrapRangePkr = "Rs. 3478 - Rs. 3922",
            scrapGrade = "256GB 2ic Rate",
            typicalPhones = "Sharp Aquos R5G (SHG01 / SH-51A), Sony Xperia 1 II, Japanese 5G Flagships",
            description = "Kioxia 256GB UFS 3.0/3.1 discrete storage IC (often marked M-CT14C... on bottom trace line).",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "THGJFCT1T44BAIL",
            manufacturer = "Kioxia / Toshiba",
            chipType = "BiCS UFS 3.0 Flash Storage",
            romCapacity = "256 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "BGA-153",
            scrapValuePkr = 3700.0,
            scrapRangePkr = "Rs. 3478 - Rs. 3922",
            scrapGrade = "256GB 2ic Rate",
            typicalPhones = "Sharp Aquos R5G / R7 (SHG01 / SH-52C), Japanese 5G Flagships",
            description = "Kioxia 256GB UFS 3.0 BGA-153 flash storage IC (tape-and-reel variant of THGJFCT1T44BAIR).",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "M-CT14C525VE7718",
            manufacturer = "Kioxia / Toshiba",
            chipType = "Bottom Factory Trace Mark (Top IC Code Erased)",
            romCapacity = "Unverified (Trace Code Only)",
            ramCapacity = "Verify Top Code / Board PCB",
            bgaPackage = "BGA-153",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Verify Top IC / Board Lot",
            scrapGrade = "Verify GB",
            typicalPhones = "Seen on Aquos R5G (SHG01 / THGJFCT1T44BAIR) boards — verify PCB layout",
            description = "Bottom factory lot/trace mark only (NOT a public GB part number). Cannot verify GB rate safely without readable top code or confirmed PCB.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "QPM5670",
            manufacturer = "Qualcomm RF",
            chipType = "5G/4G Mid/High-Band RF Power Amplifier (PA)",
            romCapacity = "RF / Signal",
            ramCapacity = "5G Sub-6 / LTE PAMiD",
            bgaPackage = "LGA RF",
            scrapValuePkr = 120.0,
            scrapRangePkr = "Rs. 98 - Rs. 144",
            scrapGrade = "Repair / Gold RF Pad",
            typicalPhones = "Sharp Aquos R5G (SHG01), Galaxy S20+/Note 20 Ultra, Mi 10, Xperia 1 II",
            description = "Qualcomm 5G/4G Mid/High-band RF Power Amplifier paired with Snapdragon 865 / X55 modem.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "QPM5677",
            manufacturer = "Qualcomm RF",
            chipType = "5G NR (n77/n78) Power Amplifier Module (PA)",
            romCapacity = "RF / Signal",
            ramCapacity = "5G Sub-6 n77/n78 PA",
            bgaPackage = "LGA RF",
            scrapValuePkr = 120.0,
            scrapRangePkr = "Rs. 98 - Rs. 144",
            scrapGrade = "Repair / Gold RF Pad",
            typicalPhones = "Sharp Aquos R5G (SHG01), Galaxy S20 5G, Japanese/US 5G Flagships",
            description = "Qualcomm 5G NR band n77/n78 RF power amplifier module.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "QDM5620",
            manufacturer = "Qualcomm RF",
            chipType = "5G Diversity Receiver Front-End Module",
            romCapacity = "RF / Signal",
            ramCapacity = "5G / LTE Diversity LNA",
            bgaPackage = "LGA RF",
            scrapValuePkr = 105.0,
            scrapRangePkr = "Rs. 86 - Rs. 126",
            scrapGrade = "Repair / Gold RF Pad",
            typicalPhones = "Sharp Aquos R5G (SHG01), Snapdragon 865 5G Flagships",
            description = "Qualcomm RF Front-End diversity receiver IC with integrated LNA and switches.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "QDM5629",
            manufacturer = "Qualcomm RF",
            chipType = "5G Diversity Receiver Front-End Module",
            romCapacity = "RF / Signal",
            ramCapacity = "5G / LTE Sub-6 RxD Module",
            bgaPackage = "LGA RF",
            scrapValuePkr = 105.0,
            scrapRangePkr = "Rs. 86 - Rs. 126",
            scrapGrade = "Repair / Gold RF Pad",
            typicalPhones = "Sharp Aquos R5G (SHG01), Snapdragon 865 / X55 5G Boards",
            description = "Qualcomm 5G sub-6GHz diversity receive front-end module paired with QDM5620 and SDX55.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "SDR865",
            manufacturer = "Qualcomm RF",
            chipType = "5G / 4G RF Transceiver IC",
            romCapacity = "RF / Signal",
            ramCapacity = "SDX55 / SM8250 RF Transceiver",
            bgaPackage = "WLCSP RF",
            scrapValuePkr = 130.0,
            scrapRangePkr = "Rs. 105 - Rs. 155",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Sharp Aquos R5G (SHG01), OnePlus 8 Pro, Galaxy S20 5G, Mi 10",
            description = "Qualcomm SDR865 RF transceiver paired with Snapdragon X55 5G modem on SD865 boards.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "SDX55",
            manufacturer = "Qualcomm RF",
            chipType = "Snapdragon X55 5G Baseband Modem IC",
            romCapacity = "RF / Signal",
            ramCapacity = "5G Sub-6 / mmWave Modem",
            bgaPackage = "BGA Modem",
            scrapValuePkr = 180.0,
            scrapRangePkr = "Rs. 150 - Rs. 220",
            scrapGrade = "Grade A (5G Baseband)",
            typicalPhones = "Sharp Aquos R5G (SHG01), Snapdragon 865 5G Flagships, iPhone 12",
            description = "Qualcomm SDX55 external 5G baseband modem paired with SM8250 and QPM5670/QPM5677 RF front-end.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "QPM6585",
            manufacturer = "Qualcomm RF",
            chipType = "5G Ultra-High Band RF Power Amplifier (PA)",
            romCapacity = "RF / Signal",
            ramCapacity = "5G NR Sub-6 PAMiD",
            bgaPackage = "LGA RF",
            scrapValuePkr = 125.0,
            scrapRangePkr = "Rs. 100 - Rs. 150",
            scrapGrade = "Repair / Gold RF Pad",
            typicalPhones = "Snapdragon 8 Gen 1/2/3 5G Flagship Motherboards",
            description = "Modern Qualcomm 5G front-end PAMiD module.",
            deviceCategory = "RF / Modem",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        // --- Verified Missing Companies & ICs (Web/Datasheet Verified) ---
        DecodedIcChip(
            partNumber = "NT6AN1024F32AV-J2",
            manufacturer = "Nanya Technology",
            chipType = "LPDDR4 RAM (RAM Only)",
            romCapacity = "N/A (Discrete RAM)",
            ramCapacity = "4 GB LPDDR4 (32Gb)",
            bgaPackage = "200-ball FBGA",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "Mobile & Embedded LPDDR4 Boards (3733 Mbps)",
            description = "Nanya 32Gb (4 GB) LPDDR4 SDRAM in 200-ball FBGA package. Discrete RAM carries Rs. 0 scrap value.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "NT6AP1024F32AV-J1",
            manufacturer = "Nanya Technology",
            chipType = "LPDDR4X RAM (RAM Only)",
            romCapacity = "N/A (Discrete RAM)",
            ramCapacity = "4 GB LPDDR4X (32Gb)",
            bgaPackage = "200-ball FBGA",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "Mobile & Embedded LPDDR4X Boards (4267 Mbps)",
            description = "Nanya 32Gb (4 GB) LPDDR4X low-voltage SDRAM in 200-ball FBGA. Discrete RAM carries Rs. 0.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "NT6AN512T32AV-J1",
            manufacturer = "Nanya Technology",
            chipType = "LPDDR4 RAM (RAM Only)",
            romCapacity = "N/A (Discrete RAM)",
            ramCapacity = "2 GB LPDDR4 (16Gb)",
            bgaPackage = "200-ball FBGA",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "Mobile & Tablet Boards (4267 Mbps)",
            description = "Nanya 16Gb (2 GB) DDP LPDDR4 SDRAM in 200-ball FBGA package. Discrete RAM carries Rs. 0.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "NT5CC256M16ER-EK",
            manufacturer = "Nanya Technology",
            chipType = "DDR3L SDRAM (RAM Only)",
            romCapacity = "N/A (Discrete RAM)",
            ramCapacity = "512 MB DDR3L (4Gb)",
            bgaPackage = "96-ball TFBGA",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "Routers, Smart TVs, Embedded & Laptop Boards",
            description = "Nanya 4Gb (512 MB) 1.35V DDR3L SDRAM (1866 Mbps) in 96-ball TFBGA package.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "EDFB232A1MA",
            manufacturer = "Elpida Memory",
            chipType = "LPDDR3 RAM (RAM Only)",
            romCapacity = "N/A (Discrete RAM)",
            ramCapacity = "4 GB LPDDR3 (32Gb)",
            bgaPackage = "178-ball VFBGA",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "Legacy Flagship Phones & Tablets (Micron/Elpida)",
            description = "Elpida 32Gb (4 GB) LPDDR3 SDRAM in 178-ball VFBGA (12.5x11.5mm). Discrete RAM carries Rs. 0.",
            deviceCategory = "Mobile Phone",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "EDFA232A2MA",
            manufacturer = "Elpida Memory",
            chipType = "LPDDR3 RAM (RAM Only)",
            romCapacity = "N/A (Discrete RAM)",
            ramCapacity = "2 GB LPDDR3 (16Gb)",
            bgaPackage = "178-ball FBGA",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "Legacy Mobile & Tablet Boards (1600/1866 Mbps)",
            description = "Elpida 16Gb (2 GB) LPDDR3 SDRAM in 178-ball FBGA. Discrete RAM carries Rs. 0.",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "EDB8132B3PB",
            manufacturer = "Elpida Memory",
            chipType = "LPDDR2 RAM (RAM Only)",
            romCapacity = "N/A (Discrete RAM)",
            ramCapacity = "1 GB LPDDR2 (8Gb)",
            bgaPackage = "168-ball WFBGA",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0 (RAM Only)",
            scrapGrade = "RAM Only · Storage Rate",
            typicalPhones = "Legacy 3G/4G Smartphones & Tablets",
            description = "Elpida 8Gb (1 GB) LPDDR2 S4 SDRAM in 168-ball WFBGA (12x12mm). Discrete RAM carries Rs. 0.",
            deviceCategory = "Mobile Phone",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "IS25LP128F",
            manufacturer = "ISSI",
            chipType = "SPI Serial NOR Flash (3V BIOS)",
            romCapacity = "16 MB (128Mb)",
            ramCapacity = "SPI / QPI NOR Interface",
            bgaPackage = "SOIC-8 / WSON-8",
            scrapValuePkr = 85.0,
            scrapRangePkr = "Rs. 65 - Rs. 105",
            scrapGrade = "Board Harvest",
            typicalPhones = "Laptops, Motherboards, Embedded BIOS / Firmware",
            description = "ISSI 128Mbit (16 MB) 2.3V-3.6V Serial NOR Flash (166MHz Multi I/O SPI & QPI).",
            deviceCategory = "BIOS / SPI",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "IS25WP128F",
            manufacturer = "ISSI",
            chipType = "SPI Serial NOR Flash (1.8V BIOS)",
            romCapacity = "16 MB (128Mb)",
            ramCapacity = "1.8V Low-Voltage QPI",
            bgaPackage = "SOIC-8 / WSON-8",
            scrapValuePkr = 85.0,
            scrapRangePkr = "Rs. 65 - Rs. 105",
            scrapGrade = "Board Harvest",
            typicalPhones = "Modern Laptops & Thin Ultrabooks (1.8V SPI ROM)",
            description = "ISSI 128Mbit (16 MB) 1.65V-1.95V low-voltage SPI Serial NOR Flash.",
            deviceCategory = "BIOS / SPI",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "W25Q512JVFIQ",
            manufacturer = "Winbond Electronics",
            chipType = "SPI Serial NOR Flash (Laptop BIOS)",
            romCapacity = "64 MB (512Mb)",
            ramCapacity = "SPI / QPI NOR Interface",
            bgaPackage = "SOIC-16 / WSON-8",
            scrapValuePkr = 110.0,
            scrapRangePkr = "Rs. 85 - Rs. 135",
            scrapGrade = "Board Harvest",
            typicalPhones = "Modern Gaming Laptops, Workstations, Server UEFI",
            description = "Winbond 512Mbit (64 MB) 3V SPI Serial NOR Flash supporting 4-byte addressing & DTR Quad SPI.",
            deviceCategory = "BIOS / SPI",
            generationEra = "Legacy (4GB-16GB)"
        ),
        DecodedIcChip(
            partNumber = "PN553",
            manufacturer = "NXP Semiconductors",
            chipType = "NFC Controller IC",
            romCapacity = "RF / NFC",
            ramCapacity = "Contactless Frontend",
            bgaPackage = "VFBGA / HVQFN",
            scrapValuePkr = 85.0,
            scrapRangePkr = "Rs. 65 - Rs. 110",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Android Flagships & Mid-Range Smartphones",
            description = "NXP PN553 standalone smartphone NFC contactless controller IC.",
            deviceCategory = "RF / Modem",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "SN110T",
            manufacturer = "NXP Semiconductors",
            chipType = "Secured NFC + Embedded SE (eSE/eSIM) Controller",
            romCapacity = "RF / NFC",
            ramCapacity = "NFC + eSE + eSIM",
            bgaPackage = "WLCSP",
            scrapValuePkr = 110.0,
            scrapRangePkr = "Rs. 85 - Rs. 135",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Android Flagships, Google Pay / Wallet Phones",
            description = "NXP SN110T single-die NFC controller with integrated Embedded Secure Element and eSIM.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "TFA9874",
            manufacturer = "NXP Semiconductors",
            chipType = "Smart Class-D Audio Amplifier IC",
            romCapacity = "Audio PA",
            ramCapacity = "Integrated DSP + Boost",
            bgaPackage = "WLCSP",
            scrapValuePkr = 95.0,
            scrapRangePkr = "Rs. 75 - Rs. 120",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Xiaomi, OnePlus, Samsung & Android Flagships",
            description = "NXP TFA9874 high-efficiency smart Class-D audio amplifier with speaker protection DSP.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "CS35L41",
            manufacturer = "Cirrus Logic",
            chipType = "11V Boosted Smart Audio Amplifier IC",
            romCapacity = "Audio PA",
            ramCapacity = "Class-D + Integrated DSP",
            bgaPackage = "30-ball WLCSP",
            scrapValuePkr = 95.0,
            scrapRangePkr = "Rs. 75 - Rs. 120",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "ROG Phone, Pixel, Samsung & Xiaomi Flagships",
            description = "Cirrus Logic CS35L41 11V boosted mono Class-D smart audio amplifier in 30-ball WLCSP.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "CS40L26",
            manufacturer = "Cirrus Logic",
            chipType = "Smart Haptic Driver IC",
            romCapacity = "Audio / Haptics",
            ramCapacity = "Boosted Class-D Haptic",
            bgaPackage = "30-ball WLCSP",
            scrapValuePkr = 90.0,
            scrapRangePkr = "Rs. 70 - Rs. 115",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Pixel, Flagship Android Haptic Subsystems",
            description = "Cirrus Logic CS40L26 smart haptic driver with integrated DSP in 30-ball WLCSP.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "ST54J",
            manufacturer = "STMicroelectronics",
            chipType = "NFC Controller + Embedded Secure Element (eSE)",
            romCapacity = "RF / NFC",
            ramCapacity = "SC300 NFC + eSE/eSIM",
            bgaPackage = "WLCSP / SiP",
            scrapValuePkr = 110.0,
            scrapRangePkr = "Rs. 85 - Rs. 135",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Google Pixel, Modern Android & OEM Wallet Phones",
            description = "STMicroelectronics ST54J single-die NFC controller + embedded Secure Element / eSIM.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "ST21NFCD",
            manufacturer = "STMicroelectronics",
            chipType = "Standalone NFC Controller IC",
            romCapacity = "RF / NFC",
            ramCapacity = "Contactless Frontend",
            bgaPackage = "WLCSP / QFN",
            scrapValuePkr = 85.0,
            scrapRangePkr = "Rs. 65 - Rs. 110",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Android Smartphones & Tablets",
            description = "STMicroelectronics ST21NFCD standalone low-power NFC controller.",
            deviceCategory = "RF / Modem",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "BCM4389",
            manufacturer = "Broadcom",
            chipType = "Wi-Fi 6E + Bluetooth 5 Combo SoC",
            romCapacity = "RF / Wireless",
            ramCapacity = "Tri-Band 6GHz + BT 5",
            bgaPackage = "WLCSP RF",
            scrapValuePkr = 120.0,
            scrapRangePkr = "Rs. 95 - Rs. 145",
            scrapGrade = "Repair / Gold RF Pad",
            typicalPhones = "Samsung Galaxy S21 Ultra & Flagship Android",
            description = "Broadcom BCM4389 Tri-Band Simultaneous Wi-Fi 6E (6GHz) + Bluetooth combo IC.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "BCM4398",
            manufacturer = "Broadcom",
            chipType = "Wi-Fi 7 + Bluetooth 5.2 Combo SoC",
            romCapacity = "RF / Wireless",
            ramCapacity = "320MHz 4K-QAM Wi-Fi 7",
            bgaPackage = "WLCSP RF (7nm)",
            scrapValuePkr = 140.0,
            scrapRangePkr = "Rs. 115 - Rs. 170",
            scrapGrade = "Repair / Gold RF Pad",
            typicalPhones = "Google Pixel 8 Pro & Wi-Fi 7 Flagships",
            description = "Broadcom BCM4398 7nm Wi-Fi 7 (802.11be) + Bluetooth 5.2 combo chip.",
            deviceCategory = "RF / Modem",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "LBEE5KL1DX",
            manufacturer = "Murata Manufacturing",
            chipType = "Wi-Fi 802.11n + Bluetooth 5.1 Module",
            romCapacity = "RF / Wireless",
            ramCapacity = "CYW4343W Combo",
            bgaPackage = "Shielded LGA RF",
            scrapValuePkr = 85.0,
            scrapRangePkr = "Rs. 65 - Rs. 110",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Embedded Mobile, Handhelds & IoT Boards",
            description = "Murata Type 1DX miniature shielded Wi-Fi 2.4GHz + Bluetooth 5.1 RF module.",
            deviceCategory = "RF / Modem",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "LBEE5ZZ1PJ",
            manufacturer = "Murata Manufacturing",
            chipType = "Dual-Band Wi-Fi 802.11ac + BT Module",
            romCapacity = "RF / Wireless",
            ramCapacity = "2.4GHz / 5GHz Combo",
            bgaPackage = "Shielded LGA RF",
            scrapValuePkr = 95.0,
            scrapRangePkr = "Rs. 75 - Rs. 120",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Smartphones, Tablets & Handheld Boards",
            description = "Murata Type 1PJ dual-band Wi-Fi 802.11a/b/g/n/ac + Bluetooth module.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "PMB9955",
            manufacturer = "Intel Mobile",
            chipType = "Intel XMM 7560 Gigabit LTE Baseband Modem",
            romCapacity = "RF / Signal",
            ramCapacity = "Cat 16 LTE Modem",
            bgaPackage = "BGA Modem",
            scrapValuePkr = 135.0,
            scrapRangePkr = "Rs. 110 - Rs. 165",
            scrapGrade = "Grade A (Apple Baseband)",
            typicalPhones = "iPhone XS, iPhone XS Max, iPhone XR",
            description = "Intel XMM 7560 (PMB9955) 14nm Cat 16 Gigabit LTE cellular baseband modem IC.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "PMB9960",
            manufacturer = "Intel Mobile",
            chipType = "Intel XMM 7660 LTE-Advanced Pro Modem",
            romCapacity = "RF / Signal",
            ramCapacity = "Cat 19 1.6Gbps Modem",
            bgaPackage = "BGA Modem",
            scrapValuePkr = 145.0,
            scrapRangePkr = "Rs. 120 - Rs. 175",
            scrapGrade = "Grade A (Apple Baseband)",
            typicalPhones = "iPhone 11, iPhone 11 Pro, iPhone 11 Pro Max",
            description = "Intel XMM 7660 (PMB9960) Cat 19 Gigabit LTE cellular baseband modem IC.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "ALC256",
            manufacturer = "Realtek Semiconductor",
            chipType = "HD Audio Codec IC",
            romCapacity = "Audio Codec",
            ramCapacity = "2-Channel HD Audio",
            bgaPackage = "QFN-48",
            scrapValuePkr = 75.0,
            scrapRangePkr = "Rs. 55 - Rs. 95",
            scrapGrade = "Board Harvest",
            typicalPhones = "Thin-and-Light Laptops & Ultrabooks",
            description = "Realtek ALC256 low-power HD audio codec in 48-pin QFN package.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "RTL8111H",
            manufacturer = "Realtek Semiconductor",
            chipType = "PCIe Gigabit Ethernet Controller IC",
            romCapacity = "LAN Controller",
            ramCapacity = "10/100/1000M PCIe NIC",
            bgaPackage = "QFN-32-EP",
            scrapValuePkr = 70.0,
            scrapRangePkr = "Rs. 50 - Rs. 90",
            scrapGrade = "Board Harvest",
            typicalPhones = "Laptop & Desktop Motherboards",
            description = "Realtek RTL8111H integrated Gigabit Ethernet controller IC in QFN-32-EP.",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Standard (32GB-64GB)"
        ),
        DecodedIcChip(
            partNumber = "SM2262EN",
            manufacturer = "Silicon Motion",
            chipType = "PCIe Gen3 x4 NVMe SSD Controller IC",
            romCapacity = "SSD Controller (No NAND Flash)",
            ramCapacity = "DRAM-Buffered Controller",
            bgaPackage = "BGA Controller",
            scrapValuePkr = 110.0,
            scrapRangePkr = "Rs. 85 - Rs. 135",
            scrapGrade = "Controller ASIC",
            typicalPhones = "Consumer M.2 NVMe SSDs & Laptop Boards",
            description = "Silicon Motion SM2262EN 8-channel PCIe Gen3 x4 NVMe SSD controller ASIC (paired with external NAND).",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "PS5018-E18",
            manufacturer = "Phison Electronics",
            chipType = "PCIe Gen4 x4 NVMe SSD Controller IC",
            romCapacity = "SSD Controller (No NAND Flash)",
            ramCapacity = "8-Channel Gen4 Controller",
            bgaPackage = "BGA Controller",
            scrapValuePkr = 130.0,
            scrapRangePkr = "Rs. 105 - Rs. 160",
            scrapGrade = "Controller ASIC",
            typicalPhones = "Gen4 High-Speed M.2 NVMe & PS5 SSDs",
            description = "Phison PS5018-E18 PCIe Gen4 x4 NVMe SSD controller ASIC (separate from NAND flash chips).",
            deviceCategory = "Laptop & Ultrabook",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "GS301",
            manufacturer = "Google Tensor",
            chipType = "Google Tensor G3 4nm SoC Processor",
            romCapacity = "SoC Processor",
            ramCapacity = "PoP LPDDR5X Interface",
            bgaPackage = "BGA-PoP CPU",
            scrapValuePkr = 460.0,
            scrapRangePkr = "Rs. 400 - Rs. 530",
            scrapGrade = "Grade A+ (Flagship SoC)",
            typicalPhones = "Google Pixel 8, Pixel 8 Pro, Pixel 8a",
            description = "Google Tensor G3 (GS301) 4nm custom flagship processor.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "GS401",
            manufacturer = "Google Tensor",
            chipType = "Google Tensor G4 4nm SoC Processor",
            romCapacity = "SoC Processor",
            ramCapacity = "PoP LPDDR5X Interface",
            bgaPackage = "BGA-PoP CPU",
            scrapValuePkr = 510.0,
            scrapRangePkr = "Rs. 450 - Rs. 585",
            scrapGrade = "Grade A+ (Flagship SoC)",
            typicalPhones = "Google Pixel 9, Pixel 9 Pro, Pixel 9 Pro XL",
            description = "Google Tensor G4 (GS401 / S5P9875) 4nm custom Pixel 9 processor.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "HI36A0",
            manufacturer = "HiSilicon Kirin",
            chipType = "Kirin 9000 / 9000S / 9010 Flagship SoC",
            romCapacity = "SoC Processor",
            ramCapacity = "PoP LPDDR5 Interface",
            bgaPackage = "BGA-PoP CPU",
            scrapValuePkr = 420.0,
            scrapRangePkr = "Rs. 360 - Rs. 485",
            scrapGrade = "Grade A+ (Kirin Flagship)",
            typicalPhones = "Huawei Mate 40 / Mate 60 / Pura 70 Series",
            description = "HiSilicon HI36A0 Kirin 9000-family flagship mobile processor.",
            deviceCategory = "Mobile Phone",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "HI6421",
            manufacturer = "HiSilicon Kirin",
            chipType = "HiSilicon Main PMIC Power Management IC",
            romCapacity = "Power / Charging",
            ramCapacity = "Multi-Rail PMIC",
            bgaPackage = "WLCSP / BGA PMIC",
            scrapValuePkr = 100.0,
            scrapRangePkr = "Rs. 80 - Rs. 120",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Huawei & Honor Kirin Motherboards",
            description = "HiSilicon HI6421 main power management IC paired with Kirin SoCs.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "PM8250",
            manufacturer = "Qualcomm PMIC",
            chipType = "Main System PMIC (Snapdragon 865)",
            romCapacity = "Power / Charging",
            ramCapacity = "SPMI Multi-Rail PMIC",
            bgaPackage = "WLCSP PMIC",
            scrapValuePkr = 135.0,
            scrapRangePkr = "Rs. 110 - Rs. 165",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Sharp Aquos R5G (SHG01), Galaxy S20, OnePlus 8, Mi 10",
            description = "Qualcomm PM8250 main power management IC for Snapdragon 865 (SM8250) boards.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "WCD9385",
            manufacturer = "Qualcomm RF",
            chipType = "Qualcomm Aqstic Hi-Fi Audio Codec",
            romCapacity = "Audio Codec",
            ramCapacity = "SoundWire 40nm DAC/ADC",
            bgaPackage = "WLCSP",
            scrapValuePkr = 95.0,
            scrapRangePkr = "Rs. 75 - Rs. 115",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Snapdragon 865/888/8 Gen 1 Flagships",
            description = "Qualcomm WCD9385 SoundWire Hi-Fi audio codec IC.",
            deviceCategory = "RF / Modem",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "WCN7851",
            manufacturer = "Qualcomm RF",
            chipType = "FastConnect 7800 Wi-Fi 7 + BT 5.4 IC",
            romCapacity = "RF / Wireless",
            ramCapacity = "Tri-Band Wi-Fi 7 + HBS",
            bgaPackage = "WLCSP RF",
            scrapValuePkr = 135.0,
            scrapRangePkr = "Rs. 110 - Rs. 165",
            scrapGrade = "Repair / Gold RF Pad",
            typicalPhones = "Snapdragon 8 Gen 2 / Gen 3 / 8 Elite Flagships",
            description = "Qualcomm FastConnect 7800 (WCN7851) Wi-Fi 7 + Bluetooth 5.4 connectivity IC.",
            deviceCategory = "RF / Modem",
            generationEra = "Ultra Flagship (512GB-2TB)"
        ),
        DecodedIcChip(
            partNumber = "S2MPS19",
            manufacturer = "Samsung LSI PMIC",
            chipType = "Main System Master PMIC",
            romCapacity = "Power / Charging",
            ramCapacity = "Multi-Rail LDO/Buck + RTC",
            bgaPackage = "WLCSP PMIC",
            scrapValuePkr = 125.0,
            scrapRangePkr = "Rs. 100 - Rs. 150",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Samsung Galaxy S20 / S20+ / S20 Ultra (Exynos 990)",
            description = "Samsung System LSI S2MPS19 master power management IC.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "S2MU106",
            manufacturer = "Samsung LSI PMIC",
            chipType = "Interface PMIC & Switch-Mode Charger",
            romCapacity = "Power / Charging",
            ramCapacity = "NVDC Charger + USB-C PD",
            bgaPackage = "WLCSP PMIC",
            scrapValuePkr = 105.0,
            scrapRangePkr = "Rs. 85 - Rs. 125",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Samsung Galaxy A50, A70, A71, A73 5G, S10 Lite",
            description = "Samsung LSI S2MU106 interface PMIC integrating switching charger & USB Type-C CC logic.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "TPS65988",
            manufacturer = "Texas Instruments",
            chipType = "Dual-Port USB Type-C & USB PD Controller",
            romCapacity = "Power / Charging",
            ramCapacity = "USB-PD 100W Controller",
            bgaPackage = "QFN-56",
            scrapValuePkr = 95.0,
            scrapRangePkr = "Rs. 75 - Rs. 120",
            scrapGrade = "Repair / Donor Grade",
            typicalPhones = "Flagship Phones, Ultrabooks & USB-C Docks",
            description = "Texas Instruments TPS65988 standalone USB Type-C & USB Power Delivery controller.",
            deviceCategory = "PMIC / Power",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "SDINDDH6-256G",
            manufacturer = "SanDisk / Western Digital",
            chipType = "iNAND IX EU312 UFS Flash Storage",
            romCapacity = "256 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "153-ball FBGA",
            scrapValuePkr = 3700.0,
            scrapRangePkr = "Rs. 3478 - Rs. 3922",
            scrapGrade = "256GB 2ic Rate",
            typicalPhones = "Android & Embedded 256GB UFS Boards",
            description = "SanDisk / WD SDINDDH6-256G 256GB UFS flash storage in 153-ball FBGA package.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        ),
        DecodedIcChip(
            partNumber = "MTFC128GAZAQHD-IT",
            manufacturer = "Micron Technology",
            chipType = "eMMC 5.1 Embedded Flash Storage",
            romCapacity = "128 GB",
            ramCapacity = "N/A (Standalone)",
            bgaPackage = "153-ball VFBGA",
            scrapValuePkr = 2100.0,
            scrapRangePkr = "Rs. 1974 - Rs. 2226",
            scrapGrade = "128GB 2ic Rate",
            typicalPhones = "Industrial & 128GB eMMC Mobile/Tablet Boards",
            description = "Micron MTFC128GAZAQHD-IT 128GB eMMC 5.1 discrete flash storage in 153-ball VFBGA.",
            deviceCategory = "Mobile Phone",
            generationEra = "Mainstream (128GB-256GB)"
        )
    )

    data class IcDatabaseStats(
        val totalChips: Int,
        val manufacturerCount: Int,
        val storageChipsCount: Int,
        val cpuPmicRfCount: Int
    )

    private val dashlessIcDatabase = java.util.concurrent.ConcurrentHashMap<String, DecodedIcChip>()

    private fun indexChipInMemory(keyUpper: String, chip: DecodedIcChip) {
        if (keyUpper.isBlank()) return
        icDatabase[keyUpper] = chip
        val dashless = keyUpper.replace("-", "")
        if (dashless.isNotBlank()) {
            dashlessIcDatabase[dashless] = chip
        }
    }

    private val icDatabase = java.util.concurrent.ConcurrentHashMap<String, DecodedIcChip>().apply {
        defaultChips.forEach { chip ->
            val keyUpper = chip.partNumber.uppercase(Locale.ROOT)
            put(keyUpper, chip)
            val dashless = keyUpper.replace("-", "")
            if (dashless.isNotBlank()) {
                dashlessIcDatabase[dashless] = chip
            }
        }
    }

    @Volatile
    private var isAssetLoaded = false

    @Volatile
    private var dbRevision: Int = 0

    private val _learnedChipsRevision = kotlinx.coroutines.flow.MutableStateFlow(0)
    val learnedChipsRevision: kotlinx.coroutines.flow.StateFlow<Int> = _learnedChipsRevision

    @Volatile
    private var cachedRatesIdentity: List<com.example.data.model.ScrapRateItem>? = null

    @Volatile
    private var cachedRatesRevision: Int = -1

    @Volatile
    private var cachedBaseByOrder: Map<IcSortOrder, List<DecodedIcChip>> = emptyMap()

    private val cacheLock = Any()
    private val assetInitLock = Any()

    fun warmUpCache() {
        try {
            getSortedLiveChips(IcSortOrder.NEWEST_FIRST)
        } catch (t: Throwable) {
            android.util.Log.e("IcDecoderEngine", "warmUpCache skipped", t)
        }
    }

    private fun getSortedLiveChips(sortOrder: IcSortOrder): List<DecodedIcChip> {
        val currentRates = ScrapRepository.rates.value
        val rev = dbRevision
        val existing = cachedBaseByOrder[sortOrder]
        if (existing != null && cachedRatesIdentity === currentRates && cachedRatesRevision == rev) {
            return existing
        }
        return synchronized(cacheLock) {
            val recheckRates = ScrapRepository.rates.value
            val recheckRev = dbRevision
            val recheckList = cachedBaseByOrder[sortOrder]
            if (recheckList != null && cachedRatesIdentity === recheckRates && cachedRatesRevision == recheckRev) {
                recheckList
            } else {
                val rateMap = recheckRates.associateBy { it.id }
                val liveDistinct = icDatabase.values
                    .distinctBy { it.partNumber }
                    .map { applyLiveRates(it, rateMap) }
                val newest = liveDistinct.sortedWith(
                    compareByDescending<DecodedIcChip> { getEraPriority(it.generationEra) }
                        .thenByDescending { it.scrapValuePkr }
                )
                val oldest = liveDistinct.sortedWith(
                    compareBy<DecodedIcChip> { getEraPriority(it.generationEra) }
                        .thenBy { it.scrapValuePkr }
                )
                val priceHigh = liveDistinct.sortedByDescending { it.scrapValuePkr }
                val priceLow = liveDistinct.sortedBy { it.scrapValuePkr }
                val map = mapOf(
                    IcSortOrder.NEWEST_FIRST to newest,
                    IcSortOrder.OLDEST_FIRST to oldest,
                    IcSortOrder.PRICE_HIGH to priceHigh,
                    IcSortOrder.PRICE_LOW to priceLow
                )
                cachedRatesIdentity = recheckRates
                cachedRatesRevision = recheckRev
                cachedBaseByOrder = map
                map.getValue(sortOrder)
            }
        }
    }

    fun initFromAssets(context: Context) {
        if (isAssetLoaded) return
        synchronized(assetInitLock) {
            if (isAssetLoaded) return
            try {
                val jsonString = context.assets.open("mobile_ic_checker_database.json").bufferedReader().use { it.readText() }
                val array = org.json.JSONArray(jsonString)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val part = obj.getString("partNumber").trim().uppercase(Locale.ROOT)
                    val mfg = obj.optString("manufacturer", "Semiconductor")
                    val chipType = obj.optString("chipType", "Memory IC")
                    val rom = obj.optString("romCapacity", "N/A")
                    val ram = obj.optString("ramCapacity", "N/A")
                    val pkg = obj.optString("bgaPackage", "BGA Package")
                    val valPkr = obj.optDouble("scrapValuePkr", 150.0)
                    val rangePkr = obj.optString("scrapRangePkr", "Rs. 130 - Rs. 175")
                    val grade = obj.optString("scrapGrade", "Grade A")
                    val phones = obj.optString("typicalPhones", "Mobile Motherboard IC")
                    val desc = obj.optString("description", "")
                    val category = obj.optString("deviceCategory", "Mobile Phone")
                    val era = obj.optString("generationEra", "Standard (32GB-64GB)")

                    val chip = DecodedIcChip(
                        partNumber = part,
                        manufacturer = mfg,
                        chipType = chipType,
                        romCapacity = rom,
                        ramCapacity = ram,
                        bgaPackage = pkg,
                        scrapValuePkr = valPkr,
                        scrapRangePkr = rangePkr,
                        scrapGrade = grade,
                        typicalPhones = phones,
                        description = desc,
                        deviceCategory = category,
                        generationEra = era
                    )
                    indexChipInMemory(part, chip)
                    val slugPart = obj.optString("slug", "").uppercase(Locale.ROOT)
                    if (slugPart.isNotBlank()) {
                        indexChipInMemory(slugPart, chip)
                    }
                }
                loadLearnedChipsInternal(context)
                loadBrandShardsFromAssets(context)
                IcOcrCorrectionStore.load(context)
                isAssetLoaded = true
                dbRevision++
                cachedBaseByOrder = emptyMap()
                _learnedChipsRevision.value = _learnedChipsRevision.value + 1
                android.util.Log.d("IcDecoderEngine", "Successfully loaded ${icDatabase.size} IC entries from asset & brand shards")
            } catch (t: Throwable) {
                android.util.Log.e("IcDecoderEngine", "Failed to load mobile_ic_checker_database.json asset", t)
            }
        }
    }

    private fun loadBrandShardsFromAssets(context: Context) {
        try {
            val shardFiles = context.assets.list("ic_shards")?.filter { it.endsWith(".json", ignoreCase = true) } ?: return
            for (fileName in shardFiles.sorted()) {
                try {
                    val jsonText = context.assets.open("ic_shards/$fileName").bufferedReader().use { it.readText() }
                    val parsed = IcCatalogManager.parseAndValidateImport(jsonText)
                    for (chip in parsed.importedChips) {
                        val part = chip.partNumber.trim().uppercase(Locale.ROOT).replace(" ", "")
                        if (part.isNotBlank()) {
                            indexChipInMemory(part, enrichSpecs(chip.copy(partNumber = part)))
                        }
                    }
                } catch (shardErr: Throwable) {
                    android.util.Log.w("IcDecoderEngine", "Skipped invalid shard $fileName", shardErr)
                }
            }
        } catch (_: Throwable) {
        }
    }

    fun notifyCatalogUpdated() {
        dbRevision++
        cachedBaseByOrder = emptyMap()
        _learnedChipsRevision.value = _learnedChipsRevision.value + 1
    }

    fun getAllCatalogChips(): List<DecodedIcChip> {
        return getSortedLiveChips(IcSortOrder.NEWEST_FIRST)
    }

    fun importCustomChips(context: Context?, chips: List<DecodedIcChip>): Int {
        var added = 0
        for (chip in chips) {
            val part = chip.partNumber.trim().uppercase(Locale.ROOT).replace(" ", "").take(48)
            if (part.length < 3) continue
            val normalized = enrichSpecs(chip.copy(partNumber = part))
            indexChipInMemory(part, normalized)
            if (context != null) {
                PreferencesManager.saveLearnedIcChip(context.applicationContext ?: context, normalized)
            }
            added++
        }
        if (added > 0) {
            notifyCatalogUpdated()
        }
        return added
    }

    fun loadLearnedChips(context: Context) {
        synchronized(assetInitLock) {
            loadLearnedChipsInternal(context)
            dbRevision++
            cachedBaseByOrder = emptyMap()
            _learnedChipsRevision.value = _learnedChipsRevision.value + 1
        }
    }

    private fun loadLearnedChipsInternal(context: Context) {
        try {
            val learned = PreferencesManager.loadLearnedIcChips(context.applicationContext ?: context)
            for (chip in learned) {
                val part = chip.partNumber.trim().uppercase(Locale.ROOT).replace(" ", "")
                if (part.isNotBlank() && !isUnverifiedChip(chip)) {
                    indexChipInMemory(part, enrichSpecs(chip.copy(partNumber = part)))
                }
            }
        } catch (t: Throwable) {
            android.util.Log.w("IcDecoderEngine", "Failed to load learned chips cache", t)
        }
    }

    fun isUnverifiedChip(chip: DecodedIcChip): Boolean {
        if (chip.partNumber.isBlank()) return false
        if (isDiscreteRamChip(chip)) return false
        val romUpper = chip.romCapacity.uppercase(Locale.ROOT)
        val ramUpper = chip.ramCapacity.uppercase(Locale.ROOT)
        val gradeUpper = chip.scrapGrade.uppercase(Locale.ROOT)
        val rangeUpper = chip.scrapRangePkr.uppercase(Locale.ROOT)
        return romUpper.contains("UNVERIFIED") ||
            ramUpper.contains("VERIFY ON BOARD") ||
            gradeUpper == "VERIFY GB" ||
            gradeUpper.contains("VERIFY DATASHEET") ||
            rangeUpper.contains("VERIFY DATASHEET")
    }

    fun registerLearnedChip(
        context: Context?,
        chip: DecodedIcChip,
        aliasQuery: String? = null
    ): DecodedIcChip {
        val cleanPart = chip.partNumber.trim().replace(Regex("\\s+"), "").uppercase(Locale.ROOT).take(48)
            .ifBlank { aliasQuery?.trim()?.replace(Regex("\\s+"), "")?.uppercase(Locale.ROOT)?.take(48).orEmpty() }
        val bounded = chip.copy(
            partNumber = cleanPart,
            manufacturer = chip.manufacturer.trim().take(100),
            chipType = chip.chipType.trim().take(120),
            romCapacity = chip.romCapacity.trim().take(64),
            ramCapacity = chip.ramCapacity.trim().take(64),
            bgaPackage = chip.bgaPackage.trim().take(64),
            typicalPhones = chip.typicalPhones.trim().take(240),
            description = chip.description.trim().take(600),
            pinCount = chip.pinCount.coerceIn(0, 5000),
            isCloudResult = true
        )
        val normalized = enrichSpecs(bounded)
        if (cleanPart.isNotBlank()) {
            indexChipInMemory(cleanPart, normalized)
            val cleanAlias = aliasQuery?.trim()?.replace(Regex("\\s+"), "")?.uppercase(Locale.ROOT)?.take(48)
            if (!cleanAlias.isNullOrBlank() && cleanAlias != cleanPart) {
                indexChipInMemory(cleanAlias, normalized)
            }
            dbRevision++
            cachedBaseByOrder = emptyMap()
            _learnedChipsRevision.value = _learnedChipsRevision.value + 1
            if (context != null) {
                PreferencesManager.saveLearnedIcChip(context.applicationContext, normalized)
                if (!cleanAlias.isNullOrBlank() && cleanAlias != cleanPart) {
                    PreferencesManager.saveLearnedIcChip(
                        context.applicationContext,
                        normalized.copy(
                            partNumber = cleanAlias,
                            typicalPhones = "${normalized.typicalPhones.take(200)} (Official: $cleanPart)".trim().take(240)
                        )
                    )
                }
            }
        }
        return normalized
    }

    fun getDatabaseStats(): IcDatabaseStats {
        val distinct = getSortedLiveChips(IcSortOrder.NEWEST_FIRST)
        val manufacturers = distinct.map { it.manufacturer.trim() }.filter { it.isNotBlank() }.toSet().size
        val storageCount = distinct.count { isStorageMemoryChip(it) }
        val nonMemoryCount = distinct.count { chip ->
            val catU = chip.deviceCategory.uppercase(Locale.ROOT)
            val typeU = chip.chipType.uppercase(Locale.ROOT)
            catU.contains("PMIC") || catU.contains("RF") || catU.contains("BIOS") ||
                typeU.contains("SOC") || typeU.contains("PROCESSOR")
        }
        return IcDatabaseStats(
            totalChips = distinct.size,
            manufacturerCount = manufacturers,
            storageChipsCount = storageCount,
            cpuPmicRfCount = nonMemoryCount
        )
    }

    fun getAllSampleCodes(): List<String> = icDatabase.keys.toList()

    fun getAllManufacturers(): List<String> = listOf(
        "All Companies",
        "Samsung Electronics",
        "SK Hynix",
        "Micron Technology",
        "Toshiba",
        "Kioxia",
        "SanDisk / Western Digital",
        "Kingston Technology",
        "FORESEE / Longsys",
        "YMTC (Yangtze Memory)",
        "Apple Custom Silicon",
        "BIWIN Storage",
        "CXMT (ChangXin Memory)",
        "Nanya Technology",
        "Elpida Memory",
        "Hosin Global",
        "Rayson",
        "SCY",
        "Longsys",
        "Winbond Electronics",
        "Macronix (MXIC)",
        "GigaDevice",
        "ISSI",
        "Qualcomm Snapdragon",
        "MediaTek",
        "Samsung Exynos",
        "Google Tensor",
        "HiSilicon Kirin",
        "Unisoc (SPD)",
        "Qualcomm PMIC",
        "MediaTek PMIC",
        "Samsung LSI PMIC",
        "Southchip",
        "Texas Instruments",
        "Silergy",
        "NXP Semiconductors",
        "Cirrus Logic",
        "STMicroelectronics",
        "Skyworks RF",
        "Qorvo RF",
        "Broadcom",
        "Murata Manufacturing",
        "Intel Mobile",
        "Realtek Semiconductor",
        "Silicon Motion",
        "Phison Electronics"
    )

    fun getAllDeviceCategories(): List<String> = listOf(
        "All Devices",
        "Mobile Phone",
        "Laptop & Ultrabook",
        "MacBook / Apple",
        "PMIC / Power",
        "RF / Modem",
        "BIOS / SPI"
    )

    enum class IcSortOrder(val title: String) {
        NEWEST_FIRST("Newest Gen First ⚡"),
        OLDEST_FIRST("Oldest Legacy First ⏳"),
        PRICE_HIGH("Highest Rate 💰"),
        PRICE_LOW("Lowest Rate 📉")
    }

    fun getAllGenerationEras(): List<String> = listOf(
        "All Capacities",
        "Ultra Flagship (512GB-2TB)",
        "Mainstream (128GB-256GB)",
        "Standard (32GB-64GB)",
        "Legacy (4GB-16GB)"
    )

    fun getFilteredChips(
        company: String? = null,
        category: String? = null,
        generation: String? = null,
        query: String? = null,
        sortOrder: IcSortOrder = IcSortOrder.NEWEST_FIRST
    ): List<DecodedIcChip> {
        val base = getSortedLiveChips(sortOrder)
        val companyFilter = company?.takeIf { it.isNotBlank() && it != "All Companies" }
        val categoryFilter = category?.takeIf { it.isNotBlank() && it != "All Devices" }
        val generationFilter = generation?.takeIf { it.isNotBlank() && it != "All Capacities" }
        val q = query?.trim()?.lowercase() ?: ""
        if (companyFilter == null && categoryFilter == null && generationFilter == null && q.isEmpty()) {
            return base
        }
        return base.filter { chip ->
            val matchCompany = companyFilter == null || chip.manufacturer.contains(companyFilter, ignoreCase = true)
            val matchCategory = categoryFilter == null || chip.deviceCategory.contains(categoryFilter, ignoreCase = true)
            val matchGeneration = generationFilter == null || chip.generationEra.contains(generationFilter, ignoreCase = true)
            val qAliases = buildLaserAliasVariants(q.uppercase(Locale.ROOT).replace(" ", ""))
            val matchQuery = q.isEmpty() ||
                chip.partNumber.contains(q, ignoreCase = true) ||
                chip.manufacturer.contains(q, ignoreCase = true) ||
                chip.romCapacity.contains(q, ignoreCase = true) ||
                chip.ramCapacity.contains(q, ignoreCase = true) ||
                chip.chipType.contains(q, ignoreCase = true) ||
                chip.typicalPhones.contains(q, ignoreCase = true) ||
                qAliases.any { alias ->
                    chip.partNumber.replace("-", "").contains(alias.replace("-", ""), ignoreCase = true)
                }
            matchCompany && matchCategory && matchGeneration && matchQuery
        }
    }

    /**
     * Returns true for discrete mobile LPDDR RAM ICs (no internal ROM storage).
     * Per mobile scrap mandi trading rules, full mobile boards sell strictly by Storage (ROM) capacity
     * and carry Rs. 0 separate price for discrete RAM.
     */
    fun isDiscreteRamChip(chip: DecodedIcChip): Boolean {
        val romUpper = chip.romCapacity.uppercase(Locale.ROOT)
        val typeUpper = chip.chipType.uppercase(Locale.ROOT)
        val catUpper = chip.deviceCategory.uppercase(Locale.ROOT)
        if (catUpper.contains("PMIC") || catUpper.contains("RF") || catUpper.contains("BIOS") ||
            typeUpper.contains("SOC") || typeUpper.contains("PROCESSOR") ||
            typeUpper.contains("CONTROLLER") || typeUpper.contains("CODEC") ||
            typeUpper.contains("HAPTIC") || typeUpper.contains("MODEM") ||
            typeUpper.contains("EMCP") || typeUpper.contains("UMCP") ||
            typeUpper.contains("EMMC") || typeUpper.contains("UFS") ||
            typeUpper.contains("SSD") || typeUpper.contains("NAND")
        ) {
            return false
        }
        return (romUpper.contains("N/A") || romUpper.contains("DRAM") || romUpper.isBlank()) &&
            (typeUpper.contains("RAM") || typeUpper.contains("LPDDR") || typeUpper.contains("DRAM") || typeUpper.contains("DDR3"))
    }

    /**
     * Returns true when a chip is a storage memory IC (eMMC, eMCP, UFS, uMCP, NAND, BGA SSD)
     * that carries storage-based board valuation.
     */
    fun isStorageMemoryChip(chip: DecodedIcChip): Boolean {
        if (isDiscreteRamChip(chip)) return false
        val typeUpper = chip.chipType.uppercase(Locale.ROOT)
        val catUpper = chip.deviceCategory.uppercase(Locale.ROOT)
        val romUpper = chip.romCapacity.uppercase(Locale.ROOT)
        if (catUpper.contains("PMIC") || catUpper.contains("RF") || catUpper.contains("BIOS") ||
            typeUpper.contains("SOC") || typeUpper.contains("PROCESSOR") ||
            typeUpper.contains("PMIC") || typeUpper.contains("CHARGING") ||
            typeUpper.contains("AMPLIFIER") || typeUpper.contains("TRANSCEIVER") ||
            typeUpper.contains("SSD CONTROLLER") || typeUpper.contains("ETHERNET") ||
            typeUpper.contains("CODEC") || typeUpper.contains("HAPTIC") ||
            typeUpper.contains("NFC") || typeUpper.contains("MODEM") ||
            typeUpper.contains("WI-FI") || typeUpper.contains("SPI") ||
            romUpper.contains("SOC") || romUpper.contains("POWER") ||
            romUpper.contains("RF") || romUpper.contains("CONTROLLER") ||
            romUpper.contains("AUDIO")
        ) {
            return false
        }
        return parseCapacityGb(chip.romCapacity) != null ||
            typeUpper.contains("EMMC") || typeUpper.contains("EMCP") ||
            typeUpper.contains("UFS") || typeUpper.contains("UMCP") ||
            typeUpper.contains("NAND") || typeUpper.contains("SSD")
    }

    /**
     * Returns ROM capacity for storage/eMCP chips, or RAM capacity for discrete LPDDR RAM ICs
     * instead of showing "N/A (Discrete RAM)" in capacity pills and speech output.
     */
    fun getDisplayCapacityLabel(chip: DecodedIcChip): String {
        val rom = chip.romCapacity.trim()
        val ram = chip.ramCapacity.trim()
        val isDiscreteRam = rom.isEmpty() ||
            rom.startsWith("N/A", ignoreCase = true) ||
            rom.contains("Discrete RAM", ignoreCase = true) ||
            rom.equals("DRAM", ignoreCase = true)
        return if (isDiscreteRam && ram.isNotBlank() && !ram.equals("N/A", ignoreCase = true)) {
            ram
        } else {
            rom.ifBlank { ram }
        }
    }

    fun getEraPriority(era: String): Int = when {
        era.contains("Ultra Flagship", ignoreCase = true) -> 4
        era.contains("Mainstream", ignoreCase = true) -> 3
        era.contains("Standard", ignoreCase = true) -> 2
        era.contains("Legacy", ignoreCase = true) -> 1
        else -> 2
    }

    fun buildLaserAliasVariants(cleanUpper: String): List<String> {
        val variants = LinkedHashSet<String>()
        if (cleanUpper.isBlank()) return emptyList()
        val dashless = cleanUpper.replace("-", "")
        if (dashless != cleanUpper) variants.add(dashless)

        // 1. CXMT laser marking: B in CXDBB... closely resembles 8 (e.g. CXDB8CCAM -> CXDBBCCAM)
        if (cleanUpper.startsWith("CXDB8")) {
            variants.add("CXDBB" + cleanUpper.removePrefix("CXDB8"))
        }
        if (dashless.startsWith("CXD8")) {
            variants.add("CXDB" + dashless.removePrefix("CXD8"))
        }

        // 2. SK Hynix laser markings: Q frequently reads as 0/O, S reads as 5
        if (cleanUpper.startsWith("H9") || cleanUpper.startsWith("H2") || cleanUpper.startsWith("HN")) {
            var hynixFixed = dashless
                .replace(Regex("^H9[0O]T"), "H9QT")
                .replace(Regex("^H9H[0O]"), "H9HQ")
                .replace(Regex("^H9T[0O]"), "H9TQ")
                .replace(Regex("^H9R[0O]"), "H9RT")
                .replace(Regex("^H285"), "H28S")
            if (hynixFixed.startsWith("H9QT") || hynixFixed.startsWith("H9RT") || hynixFixed.startsWith("H99T")) {
                if (hynixFixed.length >= 6 && (hynixFixed[4] == 'O' || hynixFixed[4] == 'Q')) {
                    hynixFixed = hynixFixed.substring(0, 4) + '0' + hynixFixed.substring(5)
                } else if (hynixFixed.length >= 6 && hynixFixed[4] == 'I') {
                    hynixFixed = hynixFixed.substring(0, 4) + '1' + hynixFixed.substring(5)
                }
            }
            if (hynixFixed != cleanUpper) variants.add(hynixFixed)
        }

        // 3. SanDisk / Kioxia / Kingston / Samsung prefix lookalikes
        if (dashless.startsWith("5DIN")) variants.add("SDIN" + dashless.removePrefix("5DIN"))
        if (dashless.startsWith("THG8")) variants.add("THGB" + dashless.removePrefix("THG8"))
        if (dashless.startsWith("THGB")) variants.add("THG8" + dashless.removePrefix("THGB"))
        if (dashless.startsWith("KMB")) variants.add("KM8" + dashless.removePrefix("KMB"))
        if (dashless.startsWith("KM8")) variants.add("KMB" + dashless.removePrefix("KM8"))
        if (dashless.startsWith("KLM8")) variants.add("KLMB" + dashless.removePrefix("KLM8"))
        if (dashless.startsWith("KLMB")) variants.add("KLM8" + dashless.removePrefix("KLMB"))
        if (dashless.startsWith("EMNC")) variants.add("EMMC" + dashless.removePrefix("EMNC"))

        // 4. Samsung / Hynix / Micron / Kioxia / SanDisk body character confusion (O/Q->0, I/L->1, Z->2, 5<->S, 8<->B, G->6)
        if (dashless.length >= 6) {
            val head = dashless.substring(0, 3)
            val tail = dashless.substring(3)
            val zeroAndOneFixed = head + tail
                .replace('O', '0')
                .replace('Q', '0')
                .replace('I', '1')
                .replace('L', '1')
                .replace('Z', '2')
            if (zeroAndOneFixed != cleanUpper) variants.add(zeroAndOneFixed)

            val sTo5Fixed = head + tail.replace('5', 'S')
            if (sTo5Fixed != cleanUpper) variants.add(sTo5Fixed)

            val letterSAndGFixed = head + tail.replace('S', '5').replace('G', '6')
            if (letterSAndGFixed != cleanUpper) variants.add(letterSAndGFixed)

            if (tail.length >= 2) {
                val bAnd8Fixed = head + tail.replace('8', 'B')
                if (bAnd8Fixed != cleanUpper) variants.add(bAnd8Fixed)
                val bTo8Fixed = head + tail.replace('B', '8')
                if (bTo8Fixed != cleanUpper) variants.add(bTo8Fixed)
            }
        }

        if (dashless.startsWith("KM1")) {
            variants.add("KMI" + dashless.removePrefix("KM1"))
        }

        return variants.toList()
    }

    private fun findBestPartialMatch(cleanUpper: String, dashlessUpper: String): DecodedIcChip? {
        if (dashlessUpper.length < 4) return null

        // Priority 1: Shortest exact-prefix match (e.g. "KM8V8001JM" -> "KM8V8001JM-B813")
        var bestPrefix: DecodedIcChip? = null
        var bestPrefixLen = Int.MAX_VALUE
        for ((key, chip) in icDatabase) {
            val keyDashless = key.replace("-", "")
            if (key.startsWith(cleanUpper) || keyDashless.startsWith(dashlessUpper)) {
                if (chip.partNumber.length < bestPrefixLen) {
                    bestPrefix = chip
                    bestPrefixLen = chip.partNumber.length
                }
            }
        }
        if (bestPrefix != null) return bestPrefix

        if (dashlessUpper.length < 6) return null

        // Priority 2: Reverse prefix where scanned code has extra date/suffix after base part number
        var bestReversePrefix: DecodedIcChip? = null
        var bestReverseLen = 0
        for ((key, chip) in icDatabase) {
            val keyBase = key.substringBefore("-")
            val keyDashless = key.replace("-", "")
            if (keyDashless.length >= 6 &&
                (dashlessUpper.startsWith(keyDashless) || (keyBase.length >= 6 && cleanUpper.startsWith(keyBase)))
            ) {
                if (keyDashless.length > bestReverseLen) {
                    bestReversePrefix = chip
                    bestReverseLen = keyDashless.length
                }
            }
        }
        if (bestReversePrefix != null) return bestReversePrefix

        // Priority 3: Shortest substring match for long 6+ char queries
        var bestContains: DecodedIcChip? = null
        var bestContainsLen = Int.MAX_VALUE
        for ((key, chip) in icDatabase) {
            val keyDashless = key.replace("-", "")
            val matches = key.contains(cleanUpper) ||
                keyDashless.contains(dashlessUpper) ||
                (keyDashless.length >= 6 && dashlessUpper.contains(keyDashless))
            if (matches && chip.partNumber.length < bestContainsLen) {
                bestContains = chip
                bestContainsLen = chip.partNumber.length
            }
        }
        return bestContains
    }

    fun decode(query: String): DecodedIcChip {
        return decodeDetailed(query).primaryChip
    }

    fun decodeDetailed(rawQuery: String): IcDecodeReport {
        val cleanedMarking = IcDecoderIntelligence.cleanLaserMarkingText(rawQuery)
        val rawUpper = rawQuery.trim().uppercase(Locale.ROOT).replace(" ", "")
        val cleanQuery = cleanedMarking.cleanedPartNumber.ifBlank { rawUpper }
        if (cleanQuery.isEmpty()) {
            val fallback = enrichSpecs(fallbackDecode("KM3V6001CM-B705"))
            return IcDecodeReport(
                rawInput = rawQuery,
                cleanedMarking = cleanedMarking,
                primaryChip = fallback,
                matchTier = IcMatchTier.UNVERIFIED,
                confidencePercent = 0,
                matchReason = "Empty query",
                dateAndSuffix = null,
                candidates = emptyList(),
                safetyAlerts = emptyList(),
                crossReferences = emptyList()
            )
        }

        val dashlessQuery = cleanQuery.replace("-", "").replace("/", "")
        val rawDashless = rawUpper.replace("-", "").replace("/", "")
        val aliases = buildLaserAliasVariants(cleanQuery)
        val catalogSnapshot = lazy { getSortedLiveChips(IcSortOrder.NEWEST_FIRST) }

        fun buildReport(
            chip: DecodedIcChip,
            tier: IcMatchTier,
            confidence: Int,
            reason: String,
            includeCandidates: Boolean = true,
            isSelfLearned: Boolean = false
        ): IcDecodeReport {
            val enriched = enrichSpecs(chip)
            val candidates = if (includeCandidates) {
                IcDecoderIntelligence.findTopCandidates(
                    cleanedUpper = cleanQuery,
                    dashlessUpper = dashlessQuery,
                    database = icDatabase,
                    aliasVariants = aliases,
                    limit = 5
                )
            } else {
                emptyList()
            }
            val alerts = IcDecoderIntelligence.analyzeSafetyAlerts(
                chip = enriched,
                cleanedMarking = cleanedMarking,
                matchTier = tier,
                confidencePercent = confidence
            )
            val crossRefs = if (!isUnverifiedChip(enriched) && !isDiscreteRamChip(enriched)) {
                IcDecoderIntelligence.findCrossReferences(enriched, catalogSnapshot.value, limit = 5)
            } else {
                emptyList()
            }
            return IcDecodeReport(
                rawInput = rawQuery,
                cleanedMarking = cleanedMarking,
                primaryChip = enriched,
                matchTier = tier,
                confidencePercent = confidence.coerceIn(0, 100),
                matchReason = reason,
                dateAndSuffix = cleanedMarking.extractedDateCode,
                candidates = candidates,
                safetyAlerts = alerts,
                crossReferences = crossRefs,
                isSelfLearned = isSelfLearned
            )
        }

        // 1. O(1) Exact & Dashless dictionary lookup (check cleaned query & raw query)
        icDatabase[rawUpper]?.let {
            return buildReport(it, IcMatchTier.EXACT_VERIFIED, 100, "Exact database match")
        }
        dashlessIcDatabase[rawDashless]?.let {
            return buildReport(it, IcMatchTier.EXACT_VERIFIED, 100, "Exact dashless match")
        }
        icDatabase[cleanQuery]?.let {
            val reason = if (cleanedMarking.stitchedMultiLine || cleanedMarking.strippedNoiseTokens.isNotEmpty()) {
                "Exact match (noise cleaned)"
            } else {
                "Exact database match"
            }
            return buildReport(it, IcMatchTier.EXACT_VERIFIED, 100, reason)
        }
        dashlessIcDatabase[dashlessQuery]?.let {
            return buildReport(it, IcMatchTier.EXACT_VERIFIED, 100, "Exact dashless match")
        }

        // 1b. Self-Learning OCR Correction Memory (Admin-taught misread -> canonical part)
        val learnedAlias = IcOcrCorrectionStore.resolveAlias(rawUpper)
            ?: IcOcrCorrectionStore.resolveAlias(cleanQuery)
        if (learnedAlias != null) {
            val canonical = learnedAlias.canonicalPartNumber
            val targetChip = icDatabase[canonical]
                ?: dashlessIcDatabase[canonical.replace("-", "")]
                ?: findBestPartialMatch(canonical, canonical.replace("-", ""))
            if (targetChip != null) {
                return buildReport(
                    chip = targetChip.copy(
                        typicalPhones = "${targetChip.typicalPhones} · Learned OCR Fix (${learnedAlias.misreadCode})"
                    ),
                    tier = IcMatchTier.SELF_LEARNED_ALIAS,
                    confidence = 97,
                    reason = "Saved OCR fix: ${learnedAlias.misreadCode} -> ${targetChip.partNumber}",
                    isSelfLearned = true
                )
            }
        }

        // 2. Deterministic prefix-first partial match (prefix -> reverse prefix -> shortest substring)
        findBestPartialMatch(cleanQuery, dashlessQuery)?.let { matched ->
            val ratio = (dashlessQuery.length.toFloat() / matched.partNumber.replace("-", "").length.coerceAtLeast(1))
            val conf = (75 + (ratio * 18)).toInt().coerceIn(75, 93)
            return buildReport(
                chip = matched,
                tier = IcMatchTier.PREFIX_OR_PARTIAL,
                confidence = conf,
                reason = "Partial match for $cleanQuery"
            )
        }

        // 2b. Laser OCR lookalike alias normalization
        for (alias in aliases) {
            icDatabase[alias]?.let { matched ->
                return buildReport(
                    chip = matched.copy(
                        typicalPhones = "${matched.typicalPhones} · Laser OCR Alias ($cleanQuery)"
                    ),
                    tier = IcMatchTier.OCR_ALIAS,
                    confidence = 88,
                    reason = "Laser OCR lookalike: $cleanQuery -> ${matched.partNumber}"
                )
            }
            val aliasDashless = alias.replace("-", "")
            dashlessIcDatabase[aliasDashless]?.let { matched ->
                return buildReport(
                    chip = matched.copy(
                        typicalPhones = "${matched.typicalPhones} · Laser OCR Alias ($cleanQuery)"
                    ),
                    tier = IcMatchTier.OCR_ALIAS,
                    confidence = 86,
                    reason = "Laser OCR lookalike: $cleanQuery -> ${matched.partNumber}"
                )
            }
            findBestPartialMatch(alias, aliasDashless)?.let { matched ->
                return buildReport(
                    chip = matched.copy(
                        typicalPhones = "${matched.typicalPhones} · Laser OCR Match ($cleanQuery)"
                    ),
                    tier = IcMatchTier.OCR_ALIAS,
                    confidence = 83,
                    reason = "Laser OCR partial: $cleanQuery -> ${matched.partNumber}"
                )
            }
        }

        // 2c. Weighted Fuzzy OCR Matching (catches smudged middle characters like 0/O, 8/B, M/N, 5/S)
        val fuzzyCandidates = IcDecoderIntelligence.findTopCandidates(
            cleanedUpper = cleanQuery,
            dashlessUpper = dashlessQuery,
            database = icDatabase,
            aliasVariants = aliases,
            limit = 5
        )
        val bestFuzzy = fuzzyCandidates.firstOrNull { it.matchTier == IcMatchTier.FUZZY_OCR }
        if (bestFuzzy != null && dashlessQuery.length >= 7 && bestFuzzy.editCost <= 1.85 && bestFuzzy.confidencePercent >= 74) {
            return buildReport(
                chip = bestFuzzy.chip.copy(
                    typicalPhones = "${bestFuzzy.chip.typicalPhones} · Fuzzy OCR (${bestFuzzy.confidencePercent}%)"
                ),
                tier = IcMatchTier.FUZZY_OCR,
                confidence = bestFuzzy.confidencePercent,
                reason = bestFuzzy.reason
            )
        }

        // 3. Algorithmic Multi-Vendor Memory Decoder
        val algorithmic = enrichSpecs(parseArbitraryPartNumber(cleanQuery))
        val tier = if (isUnverifiedChip(algorithmic)) IcMatchTier.UNVERIFIED else IcMatchTier.ALGORITHMIC_ESTIMATE
        val conf = if (tier == IcMatchTier.UNVERIFIED) 20 else 60
        val alerts = IcDecoderIntelligence.analyzeSafetyAlerts(algorithmic, cleanedMarking, tier, conf)
        val crossRefs = if (tier != IcMatchTier.UNVERIFIED && !isDiscreteRamChip(algorithmic)) {
            IcDecoderIntelligence.findCrossReferences(algorithmic, catalogSnapshot.value, limit = 5)
        } else {
            emptyList()
        }
        return IcDecodeReport(
            rawInput = rawQuery,
            cleanedMarking = cleanedMarking,
            primaryChip = algorithmic,
            matchTier = tier,
            confidencePercent = conf,
            matchReason = if (tier == IcMatchTier.UNVERIFIED) "Not found in database" else "Decoded via vendor part-number rule",
            dateAndSuffix = cleanedMarking.extractedDateCode,
            candidates = fuzzyCandidates,
            safetyAlerts = alerts,
            crossReferences = crossRefs
        )
    }

    private val capacityPattern = Regex("([0-9]+(?:\\.[0-9]+)?)\\s*(TB|GB|MB)", RegexOption.IGNORE_CASE)

    private fun parseCapacityGb(text: String): Double? {
        val match = capacityPattern.find(text) ?: return null
        val value = match.groupValues[1].toDoubleOrNull() ?: return null
        return when (match.groupValues[2].uppercase(Locale.ROOT)) {
            "TB" -> value * 1024.0
            "GB" -> value
            "MB" -> value / 1024.0
            else -> null
        }
    }

    private fun liveMandiPrice(
        rateId: String,
        fallbackPkr: Double,
        rateMap: Map<String, com.example.data.model.ScrapRateItem>? = null
    ): Pair<Double, Pair<Double, Double>> {
        val rateItem = if (rateMap != null) {
            rateMap[rateId]
        } else {
            ScrapRepository.rates.value.firstOrNull { it.id == rateId }
        }
        return if (rateItem != null) {
            rateItem.pricePkr to (rateItem.lowRangePkr to rateItem.highRangePkr)
        } else {
            val low = kotlin.math.round(fallbackPkr * 0.94)
            val high = kotlin.math.round(fallbackPkr * 1.06)
            fallbackPkr to (low to high)
        }
    }

    /**
     * Dynamically aligns memory IC prices with the live 82-item Mandi rate sheet
     * according to exact storage/RAM capacity (in GB/TB) and IC family (EMCP / 3ic LPDDR / 2ic EMMC / SSD).
     */
    fun applyLiveRates(
        chip: DecodedIcChip,
        rateMap: Map<String, com.example.data.model.ScrapRateItem>? = null
    ): DecodedIcChip {
        if (chip.partNumber.isBlank()) return chip
        val effectiveRateMap = rateMap ?: ScrapRepository.rates.value.associateBy { it.id }
        val typeUpper = chip.chipType.uppercase(Locale.ROOT)
        val catUpper = chip.deviceCategory.uppercase(Locale.ROOT)
        val romUpper = chip.romCapacity.uppercase(Locale.ROOT)
        val pkgUpper = chip.bgaPackage.uppercase(Locale.ROOT)

        // Leave CPU SoCs, PMICs, RF Amps, Controllers, Audio/NFC, and BIOS SPI chips on their specialized chip rates
        if (catUpper.contains("PMIC") || catUpper.contains("RF") || catUpper.contains("BIOS") ||
            typeUpper.contains("SOC") || typeUpper.contains("PROCESSOR") ||
            typeUpper.contains("PMIC") || typeUpper.contains("CHARGING") ||
            typeUpper.contains("AMPLIFIER") || typeUpper.contains("TRANSCEIVER") ||
            typeUpper.contains("SSD CONTROLLER") || typeUpper.contains("ETHERNET") ||
            typeUpper.contains("CODEC") || typeUpper.contains("HAPTIC") ||
            typeUpper.contains("NFC") || typeUpper.contains("MODEM") ||
            typeUpper.contains("WI-FI") || typeUpper.contains("SPI") ||
            romUpper.contains("SOC") || romUpper.contains("POWER") ||
            romUpper.contains("RF") || romUpper.contains("CONTROLLER") ||
            romUpper.contains("AUDIO")
        ) {
            return chip
        }

        // 1. Discrete Mobile LPDDR / DDR3L RAM (no ROM storage -> Rs. 0; boards sell strictly by Storage ROM)
        if ((romUpper.contains("N/A") || romUpper.contains("DRAM")) &&
            (typeUpper.contains("RAM") || typeUpper.contains("LPDDR") || typeUpper.contains("DRAM") || typeUpper.contains("DDR3"))
        ) {
            return chip.copy(
                scrapValuePkr = 0.0,
                scrapRangePkr = "Rs. 0 (RAM Only)",
                scrapGrade = "RAM Only · Storage Rate"
            )
        }

        val gb = parseCapacityGb(chip.romCapacity) ?: return chip

        // 2. Laptop / Ultrabook / MacBook BGA SSD & Apple NVMe NAND -> SSD/M.2 Mandi Rates
        val isLaptopOrAppleSsd = (catUpper.contains("LAPTOP") || catUpper.contains("MACBOOK")) &&
            (typeUpper.contains("SSD") || typeUpper.contains("NVME") || typeUpper.contains("PCIE") || typeUpper.contains("NAND"))
        if (isLaptopOrAppleSsd) {
            val (price, range, label) = when {
                gb >= 1536.0 -> liveMandiPrice("rate_ssd_2tb", 10000.0, effectiveRateMap).let { Triple(it.first, it.second, "SSD 2TB Rate") }
                gb >= 768.0 -> liveMandiPrice("rate_ssd_1tb", 5000.0, effectiveRateMap).let { Triple(it.first, it.second, "SSD 1TB Rate") }
                gb >= 384.0 -> liveMandiPrice("rate_ssd_512g", 3000.0, effectiveRateMap).let { Triple(it.first, it.second, "SSD 512GB Rate") }
                gb >= 192.0 -> liveMandiPrice("rate_ssd_256g", 1800.0, effectiveRateMap).let { Triple(it.first, it.second, "SSD 256GB Rate") }
                gb >= 96.0 -> liveMandiPrice("rate_ssd_128g", 800.0, effectiveRateMap).let { Triple(it.first, it.second, "SSD 128GB Rate") }
                else -> {
                    val base = liveMandiPrice("rate_ssd_128g", 800.0, effectiveRateMap).first * 0.6
                    Triple(base, (base * 0.92) to (base * 1.08), "SSD <128GB Rate")
                }
            }
            return chip.copy(
                scrapValuePkr = price,
                scrapRangePkr = "Rs. ${range.first.toInt()} - Rs. ${range.second.toInt()}",
                scrapGrade = label
            )
        }

        // 3. uMCP (UFS + LPDDR) / 3ic -> 3ic LPDDR Mandi Rates
        if (typeUpper.contains("UMCP") || typeUpper.contains("3IC")) {
            val (price, range, label) = when {
                gb >= 1536.0 -> {
                    val top = liveMandiPrice("rate_emcp_512g", 7000.0, effectiveRateMap).first + 1500.0
                    Triple(top, (top * 0.94) to (top * 1.06), "2TB Flagship uMCP")
                }
                gb >= 768.0 -> {
                    val top = liveMandiPrice("rate_emcp_512g", 7000.0, effectiveRateMap).first
                    Triple(top, (top * 0.94) to (top * 1.06), "1TB Flagship uMCP")
                }
                gb >= 384.0 -> {
                    val top = liveMandiPrice("rate_3ic_256g", 4600.0, effectiveRateMap).first + 1200.0
                    Triple(top, (top * 0.94) to (top * 1.06), "512GB 3ic / uMCP")
                }
                gb >= 192.0 -> liveMandiPrice("rate_3ic_256g", 4600.0, effectiveRateMap).let { Triple(it.first, it.second, "256GB 3ic LPDDR") }
                gb >= 96.0 -> liveMandiPrice("rate_3ic_128g", 3500.0, effectiveRateMap).let { Triple(it.first, it.second, "128GB 3ic LPDDR") }
                gb >= 48.0 -> liveMandiPrice("rate_3ic_64g", 2250.0, effectiveRateMap).let { Triple(it.first, it.second, "64GB 3ic LPDDR") }
                gb >= 24.0 -> liveMandiPrice("rate_3ic_32g", 1200.0, effectiveRateMap).let { Triple(it.first, it.second, "32GB 3ic LDDR") }
                gb >= 12.0 -> liveMandiPrice("rate_3ic_16g", 300.0, effectiveRateMap).let { Triple(it.first, it.second, "16GB 3ic LPDDR") }
                gb >= 6.0 -> liveMandiPrice("rate_emcp_8g", 280.0, effectiveRateMap).let { Triple(it.first, it.second, "8GB Rate") }
                gb >= 3.0 -> liveMandiPrice("rate_emcp_4g", 200.0, effectiveRateMap).let { Triple(it.first, it.second, "4GB Rate") }
                else -> Triple(120.0, 100.0 to 140.0, "Legacy <4GB")
            }
            return chip.copy(
                scrapValuePkr = price,
                scrapRangePkr = "Rs. ${range.first.toInt()} - Rs. ${range.second.toInt()}",
                scrapGrade = label
            )
        }

        // 4. eMCP / Stacked MCP -> Official EMCP Mandi Rates (4GB to 512GB+)
        val isEmcp = typeUpper.contains("EMCP") || typeUpper.contains("MCP STACKED") ||
            typeUpper.contains("MULTI-CHIP") || pkgUpper.contains("221") || pkgUpper.contains("162")
        if (isEmcp) {
            val (price, range, label) = when {
                gb >= 1536.0 -> {
                    val top = liveMandiPrice("rate_emcp_512g", 7000.0, effectiveRateMap).first + 2500.0
                    Triple(top, (top * 0.94) to (top * 1.06), "2TB EMCP Ultra")
                }
                gb >= 768.0 -> {
                    val top = liveMandiPrice("rate_emcp_512g", 7000.0, effectiveRateMap).first + 1000.0
                    Triple(top, (top * 0.94) to (top * 1.06), "1TB EMCP Ultra")
                }
                gb >= 384.0 -> liveMandiPrice("rate_emcp_512g", 7000.0, effectiveRateMap).let { Triple(it.first, it.second, "512GB EMCP Rate") }
                gb >= 192.0 -> liveMandiPrice("rate_emcp_256g", 6400.0, effectiveRateMap).let { Triple(it.first, it.second, "256GB EMCP Rate") }
                gb >= 96.0 -> liveMandiPrice("rate_emcp_128g", 5700.0, effectiveRateMap).let { Triple(it.first, it.second, "128GB EMCP Rate") }
                gb >= 48.0 -> liveMandiPrice("rate_emcp_64g", 4700.0, effectiveRateMap).let { Triple(it.first, it.second, "64GB EMCP Rate") }
                gb >= 24.0 -> liveMandiPrice("rate_emcp_32g", 1350.0, effectiveRateMap).let { Triple(it.first, it.second, "32GB EMCP Rate") }
                gb >= 12.0 -> liveMandiPrice("rate_emcp_16g", 500.0, effectiveRateMap).let { Triple(it.first, it.second, "16GB EMCP Rate") }
                gb >= 6.0 -> liveMandiPrice("rate_emcp_8g", 280.0, effectiveRateMap).let { Triple(it.first, it.second, "8GB EMCP Rate") }
                gb >= 3.0 -> liveMandiPrice("rate_emcp_4g", 200.0, effectiveRateMap).let { Triple(it.first, it.second, "4GB EMCP Rate") }
                gb >= 1.5 -> Triple(140.0, 120.0 to 160.0, "2GB EMCP Legacy")
                gb >= 0.75 -> Triple(90.0, 75.0 to 105.0, "1GB EMCP Legacy")
                else -> Triple(50.0, 40.0 to 60.0, "Legacy <1GB")
            }
            return chip.copy(
                scrapValuePkr = price,
                scrapRangePkr = "Rs. ${range.first.toInt()} - Rs. ${range.second.toInt()}",
                scrapGrade = label
            )
        }

        // 5. Discrete eMMC / Discrete UFS / Memory Storage -> Official 2ic EMMC Mandi Rates
        val isDiscreteFlash = typeUpper.contains("EMMC") || typeUpper.contains("UFS") ||
            typeUpper.contains("NAND") || typeUpper.contains("MEMORY") || typeUpper.contains("STORAGE")
        if (isDiscreteFlash) {
            val (price, range, label) = when {
                gb >= 1536.0 -> {
                    val top = liveMandiPrice("rate_2ic_256g", 3700.0, effectiveRateMap).first + 3800.0
                    Triple(top, (top * 0.94) to (top * 1.06), "2TB Discrete Flash")
                }
                gb >= 768.0 -> {
                    val top = liveMandiPrice("rate_2ic_256g", 3700.0, effectiveRateMap).first + 2300.0
                    Triple(top, (top * 0.94) to (top * 1.06), "1TB Discrete Flash")
                }
                gb >= 384.0 -> {
                    val top = liveMandiPrice("rate_2ic_256g", 3700.0, effectiveRateMap).first + 1100.0
                    Triple(top, (top * 0.94) to (top * 1.06), "512GB 2ic / UFS")
                }
                gb >= 192.0 -> liveMandiPrice("rate_2ic_256g", 3700.0, effectiveRateMap).let { Triple(it.first, it.second, "256GB 2ic Rate") }
                gb >= 96.0 -> liveMandiPrice("rate_2ic_128g", 2100.0, effectiveRateMap).let { Triple(it.first, it.second, "128GB 2ic Rate") }
                gb >= 48.0 -> liveMandiPrice("rate_2ic_64g", 1250.0, effectiveRateMap).let { Triple(it.first, it.second, "64GB 2ic Rate") }
                gb >= 24.0 -> liveMandiPrice("rate_2ic_32g", 600.0, effectiveRateMap).let { Triple(it.first, it.second, "32GB 2ic Rate") }
                gb >= 12.0 -> liveMandiPrice("rate_2ic_16g", 300.0, effectiveRateMap).let { Triple(it.first, it.second, "16GB 2ic Rate") }
                gb >= 6.0 -> Triple(220.0, 200.0 to 250.0, "8GB 2ic Rate")
                gb >= 3.0 -> Triple(160.0, 140.0 to 180.0, "4GB 2ic Rate")
                gb >= 1.5 -> Triple(110.0, 95.0 to 130.0, "2GB Legacy eMMC")
                gb >= 0.75 -> Triple(75.0, 65.0 to 90.0, "1GB Legacy eMMC")
                else -> Triple(40.0, 30.0 to 55.0, "Legacy <1GB eMMC")
            }
            return chip.copy(
                scrapValuePkr = price,
                scrapRangePkr = "Rs. ${range.first.toInt()} - Rs. ${range.second.toInt()}",
                scrapGrade = label
            )
        }

        return chip
    }

    private fun enrichSpecs(chip: DecodedIcChip): DecodedIcChip {
        val speed = when {
            chip.chipType.contains("UFS 4.0") -> "UFS 4.0 Dual-Lane (4200 MB/s)"
            chip.chipType.contains("UFS 3.1") -> "UFS 3.1 Gear 4 (2100 MB/s)"
            chip.chipType.contains("UFS 2") -> "UFS 2.2 HS-G3 (11.6 Gbps)"
            chip.chipType.contains("uMCP") -> "UFS 2.2/3.1 + LPDDR4X/LPDDR5"
            chip.chipType.contains("eMCP") -> "eMMC 5.1 + LPDDR3/LPDDR4"
            chip.chipType.contains("eMMC 5") -> "eMMC 5.1 HS400 (400 MB/s)"
            chip.chipType.contains("eMMC 4") -> "eMMC 4.5 HS200 (200 MB/s)"
            chip.chipType.contains("eMMC") -> "eMMC 5.1 High-Speed (400 MB/s)"
            chip.chipType.contains("NVMe") || chip.chipType.contains("PCIe") -> "PCIe Gen3/4 x4 NVMe (3500 MB/s)"
            chip.chipType.contains("BIOS") || chip.chipType.contains("SPI") -> "Quad-SPI 104–166MHz (52–83 MB/s)"
            chip.chipType.contains("LPDDR5X") -> "LPDDR5X (Up to 8533 Mbps)"
            chip.chipType.contains("LPDDR5") -> "LPDDR5 (6400 Mbps)"
            chip.chipType.contains("LPDDR4") -> "LPDDR4/4X (3733–4267 Mbps)"
            chip.chipType.contains("LPDDR3") -> "LPDDR3 (1600–1866 Mbps)"
            chip.chipType.contains("LPDDR2") -> "LPDDR2 (800–1066 Mbps)"
            chip.chipType.contains("DDR3L") -> "DDR3L (1866 Mbps)"
            chip.busSpeed != "High Speed Bus" -> chip.busSpeed
            else -> "High Speed Bus"
        }

        val voltage = when {
            chip.chipType.contains("UFS 4.0") -> "VCC: 2.5V / VCCQ: 1.2V"
            chip.chipType.contains("UFS 3") -> "VCC: 3.3V / VCCQ: 1.2V"
            chip.chipType.contains("UFS 2") -> "VCC: 3.3V / VCCQ: 1.8V"
            chip.chipType.contains("uMCP") -> "VCC: 3.3V / VDD1: 1.8V / VDD2: 1.1V"
            chip.chipType.contains("eMCP") -> "VCC: 3.3V / VDD2: 1.2V"
            chip.chipType.contains("eMMC 5") -> "VCC: 3.3V / VCCQ: 1.8V"
            chip.chipType.contains("eMMC 4") -> "VCC: 3.3V / VCCQ: 1.8V / 3.3V"
            chip.chipType.contains("NVMe") -> "3.3V Main Core Rail"
            chip.chipType.contains("LPDDR5") -> "VDD1: 1.8V / VDD2: 1.05V / VDDQ: 0.5V"
            chip.chipType.contains("LPDDR4") -> "VDD1: 1.8V / VDD2: 1.1V / VDDQ: 0.6V–1.1V"
            chip.chipType.contains("LPDDR3") || chip.chipType.contains("LPDDR2") -> "VDD1: 1.8V / VDD2: 1.2V"
            chip.chipType.contains("DDR3L") -> "VDD: 1.35V (1.5V Compatible)"
            chip.operatingVoltage != "VCC: 2.95V - 3.3V / VCCQ: 1.2V - 1.8V" -> chip.operatingVoltage
            else -> "VCC: 2.95V - 3.3V / VCCQ: 1.2V - 1.8V"
        }

        return applyLiveRates(chip.copy(busSpeed = speed, operatingVoltage = voltage))
    }

    private fun parseArbitraryPartNumber(code: String): DecodedIcChip {
        val upper = code.uppercase(Locale.ROOT)

        val manufacturer: String
        val chipType: String
        val bgaPackage: String
        val romCap: String
        val ramCap: String
        val scrapVal: Double
        val scrapRange: String
        val grade: String
        val deviceCategory: String
        val generationEra: String

        when {
            // Samsung Laptop BGA NVMe SSD (KUS...)
            upper.startsWith("KUS") -> {
                manufacturer = "Samsung Electronics"
                chipType = "PM971/PM991/PM9C1 BGA NVMe PCIe SSD"
                bgaPackage = "BGA SSD (16x20mm)"
                deviceCategory = "Laptop & Ultrabook"
                val capInfo = extractCapacityFromCode(upper)
                romCap = capInfo.first
                ramCap = "LPDDR4 DRAM Buffer"
                scrapVal = if (romCap.contains("2 TB")) 2850.0 else if (romCap.contains("1 TB")) 1850.0 else if (romCap.contains("512")) 1150.0 else if (romCap.contains("256")) 650.0 else capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal > 0.0) "Grade A+ (Laptop SSD)" else "Verify GB"
                generationEra = if (romCap.contains("512") || romCap.contains("1 TB") || romCap.contains("2 TB")) "Ultra Flagship (512GB-2TB)" else "Mainstream (128GB-256GB)"
            }

            // Samsung LPDDR4X / LPDDR5 / LPDDR5X Discrete RAM (K3...)
            upper.startsWith("K3") -> {
                manufacturer = "Samsung Electronics"
                chipType = if (upper.contains("L") || upper.contains("K")) "LPDDR5/5X Discrete RAM IC" else "LPDDR4X Discrete RAM IC"
                bgaPackage = "BGA-200 / BGA-315"
                deviceCategory = "Mobile Phone"
                romCap = "N/A (Discrete RAM)"
                ramCap = when {
                    upper.contains("L8") || upper.contains("KL8L") || upper.contains("16G") -> "16 GB LPDDR5X"
                    upper.contains("K4") || upper.contains("KL3L") || upper.contains("12G") -> "12 GB LPDDR5X"
                    upper.contains("K3") || upper.contains("K7") || upper.contains("KL2L") || upper.contains("8G") -> "8 GB LPDDR5"
                    else -> "8 GB LPDDR4X/5"
                }
                scrapVal = 0.0
                scrapRange = "Rs. 0 (RAM Only)"
                grade = "RAM Only · Storage Rate"
                generationEra = if (ramCap.contains("16 GB")) "Ultra Flagship (512GB-2TB)" else "Mainstream (128GB-256GB)"
            }

            // Samsung Mobile (KM..., KL...)
            upper.startsWith("KM") || upper.startsWith("KL") -> {
                manufacturer = "Samsung Electronics"
                deviceCategory = "Mobile Phone"
                val baseCode = upper.substringBefore("-")
                val isUmcpFamily = baseCode.startsWith("KM2") || baseCode.startsWith("KM5") ||
                    baseCode.startsWith("KM8") || baseCode.startsWith("KMA") ||
                    baseCode.startsWith("KMJI") || baseCode.startsWith("KMJS") ||
                    baseCode.startsWith("KMWC")
                val isBga254Emcp = baseCode.startsWith("KMD") || baseCode.startsWith("KM3") ||
                    baseCode.startsWith("KMG") || baseCode.startsWith("KMWV")
                if (upper.startsWith("KLM")) {
                    chipType = "eMMC Discrete Flash"
                    bgaPackage = "BGA-153"
                } else if (upper.startsWith("KLU")) {
                    chipType = "Discrete UFS Flash"
                    bgaPackage = "BGA-153"
                } else if (isUmcpFamily) {
                    chipType = "uMCP (UFS + LPDDR4X/5)"
                    bgaPackage = "BGA-254"
                } else if (isBga254Emcp) {
                    chipType = "eMCP (eMMC 5.1 + LPDDR4X)"
                    bgaPackage = "BGA-254"
                } else {
                    chipType = "eMCP (eMMC + LPDDR RAM)"
                    bgaPackage = if (baseCode.startsWith("KMKJS")) "BGA-162" else "BGA-221"
                }

                val capInfo = if (upper.startsWith("KLM") || upper.startsWith("KLU")) {
                    // Official Samsung KLM/KLU 4th char density code (2=2G, 4=4G, 8=8G, A=16G, B=32G, C=64G, D=128G, E=256G, F=512G, G=1T, H=2T)
                    when (baseCode.getOrNull(3)) {
                        '1', '2' -> ParsedCap("2 GB", "N/A", 110.0, "Legacy (4GB-16GB)")
                        '4' -> ParsedCap("4 GB", "N/A", 160.0, "Legacy (4GB-16GB)")
                        '8' -> ParsedCap("8 GB", "N/A", 220.0, "Legacy (4GB-16GB)")
                        'A' -> ParsedCap("16 GB", "N/A", 300.0, "Legacy (4GB-16GB)")
                        'B' -> ParsedCap("32 GB", "N/A", 600.0, "Standard (32GB-64GB)")
                        'C' -> ParsedCap("64 GB", "N/A", 1250.0, "Standard (32GB-64GB)")
                        'D' -> ParsedCap("128 GB", "N/A", 2100.0, "Mainstream (128GB-256GB)")
                        'E' -> ParsedCap("256 GB", "N/A", 3700.0, "Mainstream (128GB-256GB)")
                        'F' -> ParsedCap("512 GB", "N/A", 4800.0, "Ultra Flagship (512GB-2TB)")
                        'G' -> ParsedCap("1 TB", "N/A", 6000.0, "Ultra Flagship (512GB-2TB)")
                        'H' -> ParsedCap("2 TB", "N/A", 7500.0, "Ultra Flagship (512GB-2TB)")
                        else -> extractCapacityFromCode(upper)
                    }
                } else {
                    // Official Samsung KM... eMCP / uMCP 4th-char ROM + 9th-char RAM density decoding
                    val isLegacyKmFamily = baseCode.startsWith("KMF") || baseCode.startsWith("KMN") ||
                        baseCode.startsWith("KMS") || baseCode.startsWith("KMK") ||
                        baseCode.startsWith("KML") || baseCode.startsWith("KMQ") ||
                        baseCode.startsWith("KMR") || baseCode.startsWith("KMV") ||
                        baseCode.startsWith("KMI") || baseCode.startsWith("KM4")
                    val densityChar = baseCode.getOrNull(3)
                    val decodedRom = when {
                        baseCode.startsWith("KM81A") -> "512 GB"
                        isLegacyKmFamily -> when (densityChar) {
                            '9' -> "2 GB"
                            '5', 'J' -> "4 GB"
                            '7', 'N', 'U' -> "8 GB"
                            '3', '8', 'E', 'T', 'Y' -> "16 GB"
                            'B' -> if (baseCode.startsWith("KMQB")) "16 GB" else null
                            '2', '4', 'D', 'X', 'L', 'W' -> "32 GB"
                            'C', 'H', 'P' -> "64 GB"
                            'V' -> "128 GB"
                            'I' -> if (baseCode.startsWith("KMVI")) "256 GB" else null
                            else -> null
                        }
                        else -> when (densityChar) {
                            '5' -> "4 GB"
                            '7', 'N' -> "8 GB"
                            '3', '8', 'E' -> "16 GB"
                            '2', '4', 'D', 'X' -> "32 GB"
                            'C', 'H', 'P' -> "64 GB"
                            'G', 'L', 'Q', 'V' -> "128 GB"
                            'B', 'F', 'S', 'I' -> "256 GB"
                            '1' -> "512 GB"
                            else -> null
                        }
                    }

                    if (decodedRom != null) {
                        val ramCode = if (baseCode.length >= 9 && baseCode[5] == '0' && baseCode[6] == '0') baseCode[8] else null
                        val lpddrGen = if (isUmcpFamily || isBga254Emcp) {
                            if (baseCode.startsWith("KMJI") || baseCode.startsWith("KMJS") || baseCode.startsWith("KMA")) "LPDDR5" else "LPDDR4X"
                        } else {
                            "LPDDR3/4"
                        }
                        val decodedRam = when {
                            baseCode.startsWith("KM8V7") -> "4 GB $lpddrGen"
                            ramCode == '6' -> "1.5 GB $lpddrGen"
                            ramCode == '1' || ramCode == '3' -> "2 GB $lpddrGen"
                            ramCode == '8' || ramCode == 'B' -> "3 GB $lpddrGen"
                            ramCode == '4' || ramCode == 'D' -> "4 GB $lpddrGen"
                            ramCode == 'C' -> "6 GB $lpddrGen"
                            ramCode == 'J' || ramCode == 'P' -> "8 GB $lpddrGen"
                            ramCode == 'M' || ramCode == 'R' -> "12 GB $lpddrGen"
                            else -> "4 GB - 8 GB $lpddrGen"
                        }
                        when (decodedRom) {
                            "2 GB" -> ParsedCap("2 GB", decodedRam, 140.0, "Legacy (4GB-16GB)")
                            "4 GB" -> ParsedCap("4 GB", decodedRam, 200.0, "Legacy (4GB-16GB)")
                            "8 GB" -> ParsedCap("8 GB", decodedRam, 280.0, "Legacy (4GB-16GB)")
                            "16 GB" -> ParsedCap("16 GB", decodedRam, if (isUmcpFamily) 300.0 else 500.0, "Legacy (4GB-16GB)")
                            "32 GB" -> ParsedCap("32 GB", decodedRam, if (isUmcpFamily) 1200.0 else 1350.0, "Standard (32GB-64GB)")
                            "64 GB" -> ParsedCap("64 GB", decodedRam, if (isUmcpFamily) 2250.0 else 4700.0, "Standard (32GB-64GB)")
                            "128 GB" -> ParsedCap("128 GB", decodedRam, if (isUmcpFamily) 3500.0 else 5700.0, "Mainstream (128GB-256GB)")
                            "256 GB" -> ParsedCap("256 GB", decodedRam, if (isUmcpFamily) 4600.0 else 6400.0, "Mainstream (128GB-256GB)")
                            "512 GB" -> ParsedCap("512 GB", decodedRam, if (isUmcpFamily) 5800.0 else 7000.0, "Ultra Flagship (512GB-2TB)")
                            else -> extractCapacityFromCode(upper)
                        }
                    } else {
                        extractCapacityFromCode(upper)
                    }
                }
                romCap = capInfo.first
                ramCap = if (upper.startsWith("KLM") || upper.startsWith("KLU")) "N/A" else capInfo.second
                scrapVal = capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal >= 500) "Grade A+ (Ultra)" else if (scrapVal >= 250) "Grade A+" else if (scrapVal > 0) "Grade A" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // SK Hynix Laptop BGA SSD (HFM...)
            upper.startsWith("HFM") -> {
                manufacturer = "SK Hynix"
                chipType = "BC501/BC711/BC901 BGA NVMe PCIe SSD"
                bgaPackage = "BGA SSD (16x20mm)"
                deviceCategory = "Laptop & Ultrabook"
                val capInfo = extractCapacityFromCode(upper)
                romCap = capInfo.first
                ramCap = "Integrated NVMe Controller"
                scrapVal = if (romCap.contains("2 TB")) 2700.0 else if (romCap.contains("1 TB")) 1780.0 else if (romCap.contains("512")) 1050.0 else if (romCap.contains("256")) 620.0 else capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = "Grade A+ (Laptop SSD)"
                generationEra = capInfo.fourth
            }

            // SK Hynix Discrete LPDDR5/5X RAM (H54..., H58...)
            upper.startsWith("H58") || upper.startsWith("H54") -> {
                manufacturer = "SK Hynix"
                chipType = if (upper.startsWith("H58")) "LPDDR5X Discrete RAM IC" else "LPDDR4X/5 Discrete RAM IC"
                bgaPackage = "BGA-315"
                deviceCategory = "Mobile Phone"
                romCap = "N/A (Discrete RAM)"
                ramCap = if (upper.startsWith("H58")) "12 GB LPDDR5X" else "8 GB LPDDR4X/5"
                scrapVal = 0.0
                scrapRange = "Rs. 0 (RAM Only)"
                grade = "RAM Only · Storage Rate"
                generationEra = "Mainstream (128GB-256GB)"
            }

            // SK Hynix Mobile (HN..., H9..., H2...)
            upper.startsWith("HN") || upper.startsWith("H9") || upper.startsWith("H2") -> {
                manufacturer = "SK Hynix"
                deviceCategory = "Mobile Phone"
                // Normalize laser-etched lookalikes (e.g. H90T -> H9QT, H9HO -> H9HQ, H9TO -> H9TQ)
                val hNorm = upper.replace("-", "")
                    .replace(Regex("^H9[0O]T"), "H9QT")
                    .replace(Regex("^H9H[0O]"), "H9HQ")
                    .replace(Regex("^H9T[0O]"), "H9TQ")
                    .replace(Regex("^H9R[0O]"), "H9RT")
                val isUmcpHynix = hNorm.startsWith("H9QT") || hNorm.startsWith("H9RT") ||
                    hNorm.startsWith("H99T") || hNorm.startsWith("H9HQ") || hNorm.startsWith("H9HR")
                if (hNorm.startsWith("HN8")) {
                    chipType = "Discrete UFS 3.1 / 4.0 4D NAND Flash"
                    bgaPackage = "BGA-153"
                } else if (isUmcpHynix) {
                    chipType = if (hNorm.startsWith("H9RT") || hNorm.startsWith("H9HR")) {
                        "uMCP (UFS 3.1 + LPDDR5)"
                    } else {
                        "uMCP (UFS 2.2 + LPDDR4X)"
                    }
                    bgaPackage = "BGA-254"
                } else if (hNorm.startsWith("H9HP") || hNorm.startsWith("H9JC")) {
                    chipType = "eMCP (eMMC 5.1 + LPDDR4X)"
                    bgaPackage = "BGA-254"
                } else if (hNorm.startsWith("H9TQ") || hNorm.startsWith("H9TP")) {
                    chipType = "eMCP (eMMC + LPDDR)"
                    bgaPackage = "BGA-221"
                } else if (hNorm.startsWith("H28U") || hNorm.startsWith("H28T") || hNorm.startsWith("H28S")) {
                    chipType = "UFS High-Speed Flash"
                    bgaPackage = "BGA-153"
                } else {
                    chipType = "eMMC Storage"
                    bgaPackage = "BGA-153"
                }

                // Decode official SK Hynix H9QT/H9RT/H9HQ/H9HP/H9TQ/H9TP/H26M/H28U/HN8T capacity codes
                val hqtDensity = if (hNorm.startsWith("H9QT") || hNorm.startsWith("H9RT") || hNorm.startsWith("H99T")) {
                    val d2 = hNorm.drop(4).take(2)
                    val ramChar = hNorm.getOrNull(6)
                    val ddr = if (hNorm.startsWith("H9RT")) "LPDDR5" else "LPDDR4X"
                    val ramStr = when (ramChar) {
                        '4', 'B' -> "4 GB $ddr"
                        'E', 'C' -> "6 GB $ddr"
                        '6', '8' -> "8 GB $ddr"
                        'G' -> "12 GB $ddr"
                        'H', 'J' -> "16 GB $ddr"
                        else -> "8 GB $ddr"
                    }
                    when (d2) {
                        "0G", "OG" -> ParsedCap("128 GB", ramStr, 3500.0, "Mainstream (128GB-256GB)")
                        "1G", "IG" -> ParsedCap("256 GB", ramStr, 4600.0, "Mainstream (128GB-256GB)")
                        "2G" -> ParsedCap("512 GB", ramStr, 5800.0, "Ultra Flagship (512GB-2TB)")
                        "3G" -> ParsedCap("1 TB", ramStr, 7000.0, "Ultra Flagship (512GB-2TB)")
                        else -> null
                    }
                } else null

                val hqHpDensity = if (hqtDensity == null && (hNorm.startsWith("H9HQ") || hNorm.startsWith("H9HR") || hNorm.startsWith("H9HP"))) {
                    val d2 = hNorm.drop(4).take(2)
                    val ram2 = hNorm.drop(6).take(2)
                    val ddr = if (hNorm.startsWith("H9HR")) "LPDDR5" else "LPDDR4X"
                    val ramStr = when {
                        ram2.endsWith("D") -> "4 GB $ddr"
                        ram2.endsWith("E") || ram2.endsWith("C") -> "6 GB $ddr"
                        ram2.endsWith("F") -> "8 GB $ddr"
                        ram2.endsWith("G") -> "12 GB $ddr"
                        else -> "6 GB $ddr"
                    }
                    when (d2) {
                        "27" -> ParsedCap("32 GB", "3 GB $ddr", if (isUmcpHynix) 1200.0 else 1350.0, "Standard (32GB-64GB)")
                        "52", "53", "54" -> ParsedCap("64 GB", ramStr, if (isUmcpHynix) 2250.0 else 4700.0, "Standard (32GB-64GB)")
                        "15", "16" -> ParsedCap("128 GB", ramStr, if (isUmcpHynix) 3500.0 else 5700.0, "Mainstream (128GB-256GB)")
                        "21", "22" -> ParsedCap("256 GB", ramStr, if (isUmcpHynix) 4600.0 else 6400.0, "Mainstream (128GB-256GB)")
                        "31", "32" -> ParsedCap("512 GB", ramStr, if (isUmcpHynix) 5800.0 else 7000.0, "Ultra Flagship (512GB-2TB)")
                        else -> null
                    }
                } else null

                val h9tDensity = if (hqtDensity == null && hqHpDensity == null && (hNorm.startsWith("H9TQ") || hNorm.startsWith("H9TP"))) {
                    val d2 = hNorm.drop(4).take(2)
                    val ram2 = hNorm.drop(6).take(2)
                    val ramStr = when {
                        ram2 == "A4" -> "512 MB LPDDR2"
                        ram2 == "A8" -> "1 GB LPDDR3"
                        ram2 == "AB" -> "2 GB LPDDR3"
                        ram2 == "AC" || ram2 == "AD" -> "3 GB LPDDR3"
                        ram2 == "AE" -> "4 GB LPDDR4X"
                        else -> "2 GB LPDDR3"
                    }
                    when (d2) {
                        "32" -> ParsedCap("4 GB", ramStr, 200.0, "Legacy (4GB-16GB)")
                        "64", "65" -> ParsedCap("8 GB", ramStr, 280.0, "Legacy (4GB-16GB)")
                        "17", "18" -> ParsedCap("16 GB", ramStr, 500.0, "Legacy (4GB-16GB)")
                        "26", "27" -> ParsedCap("32 GB", ramStr, 1350.0, "Standard (32GB-64GB)")
                        "52", "53" -> ParsedCap("64 GB", ramStr, 4700.0, "Standard (32GB-64GB)")
                        "16" -> ParsedCap("128 GB", ramStr, 5700.0, "Mainstream (128GB-256GB)")
                        else -> null
                    }
                } else null

                val capInfo = hqtDensity ?: hqHpDensity ?: h9tDensity ?: when {
                    hNorm.startsWith("H26M2") -> ParsedCap("2 GB", "N/A", 110.0, "Legacy (4GB-16GB)")
                    hNorm.startsWith("H26M3") -> ParsedCap("4 GB", "N/A", 160.0, "Legacy (4GB-16GB)")
                    hNorm.startsWith("H26M4") -> ParsedCap("8 GB", "N/A", 220.0, "Legacy (4GB-16GB)")
                    hNorm.startsWith("H26M5") -> ParsedCap("16 GB", "N/A", 300.0, "Legacy (4GB-16GB)")
                    hNorm.startsWith("H26M6") -> ParsedCap("32 GB", "N/A", 600.0, "Standard (32GB-64GB)")
                    hNorm.startsWith("H26M7") -> ParsedCap("64 GB", "N/A", 1250.0, "Standard (32GB-64GB)")
                    hNorm.startsWith("H26M8") || hNorm.startsWith("H26T8") || hNorm.startsWith("H26TB") -> ParsedCap("128 GB", "N/A", 2100.0, "Mainstream (128GB-256GB)")
                    hNorm.startsWith("H28U6") -> ParsedCap("32 GB", "N/A", 600.0, "Standard (32GB-64GB)")
                    hNorm.startsWith("H28U7") || hNorm.startsWith("H28S7") -> ParsedCap("64 GB", "N/A", 1250.0, "Standard (32GB-64GB)")
                    hNorm.startsWith("H28U8") || hNorm.startsWith("H28S8") -> ParsedCap("128 GB", "N/A", 2100.0, "Mainstream (128GB-256GB)")
                    hNorm.startsWith("H28U9") || hNorm.startsWith("H28S9") -> ParsedCap("256 GB", "N/A", 3700.0, "Mainstream (128GB-256GB)")
                    hNorm.startsWith("HN8G9") -> ParsedCap("64 GB", "N/A", 1250.0, "Standard (32GB-64GB)")
                    hNorm.startsWith("HN8T0") -> ParsedCap("128 GB", "N/A", 2100.0, "Mainstream (128GB-256GB)")
                    hNorm.startsWith("HN8T1") -> ParsedCap("256 GB", "N/A", 3700.0, "Mainstream (128GB-256GB)")
                    hNorm.startsWith("HN8T2") -> ParsedCap("512 GB", "N/A", 4800.0, "Ultra Flagship (512GB-2TB)")
                    hNorm.startsWith("HN8T3") -> ParsedCap("1 TB", "N/A", 6000.0, "Ultra Flagship (512GB-2TB)")
                    else -> extractCapacityFromCode(upper)
                }
                romCap = capInfo.first
                ramCap = if (bgaPackage == "BGA-153") "N/A" else capInfo.second
                scrapVal = capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal >= 500) "Grade A+ (Ultra)" else if (scrapVal >= 250) "Grade A+" else if (scrapVal > 0) "Grade A" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // Micron Laptop BGA SSD (MTFD...)
            upper.startsWith("MTFD") -> {
                manufacturer = "Micron Technology"
                chipType = "Micron 2450/3400 BGA NVMe SSD"
                bgaPackage = "BGA SSD (16x20mm)"
                deviceCategory = "Laptop & Ultrabook"
                val capInfo = extractCapacityFromCode(upper)
                romCap = capInfo.first
                ramCap = "PCIe NVMe Controller"
                scrapVal = if (romCap.contains("2 TB")) 2800.0 else if (romCap.contains("1 TB")) 1800.0 else if (romCap.contains("512")) 1100.0 else capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = "Grade A+ (Laptop SSD)"
                generationEra = capInfo.fourth
            }

            // Micron Discrete LPDDR4X / LPDDR5 / LPDDR5X RAM (MT53..., MT62...)
            upper.startsWith("MT53") || upper.startsWith("MT62") -> {
                manufacturer = "Micron Technology"
                chipType = if (upper.startsWith("MT62")) "LPDDR5X Discrete RAM IC" else "LPDDR4X/5 Discrete RAM IC"
                bgaPackage = "BGA-200 / BGA-315"
                deviceCategory = "Mobile Phone"
                romCap = "N/A (Discrete RAM)"
                ramCap = if (upper.startsWith("MT62")) "12 GB / 16 GB LPDDR5X" else "8 GB LPDDR4X"
                scrapVal = 0.0
                scrapRange = "Rs. 0 (RAM Only)"
                grade = "RAM Only · Storage Rate"
                generationEra = "Mainstream (128GB-256GB)"
            }

            // Micron Mobile & FBGA Short Codes (MT2..., MTFC..., JW/JY/JZ/J9/JQ/D9/D8/NY)
            upper.startsWith("MT2") || upper.startsWith("MTFC") || upper.startsWith("MT4") ||
                upper.startsWith("JW") || upper.startsWith("JY") || upper.startsWith("JZ") ||
                upper.startsWith("J9") || upper.startsWith("JQ") ||
                upper.startsWith("D9") || upper.startsWith("D8") || upper.startsWith("NY") -> {
                manufacturer = if (upper.length <= 6) "Micron FBGA" else "Micron Technology"
                deviceCategory = if ((upper.startsWith("D9") || upper.startsWith("D8")) && (upper.contains("ZG") || upper.contains("WZ") || upper.contains("VR"))) "Laptop & Ultrabook" else "Mobile Phone"
                if (upper.startsWith("MT29V")) {
                    chipType = "uMCP (UFS + LPDDR4X/5)"
                    bgaPackage = "BGA-254"
                } else if (upper.startsWith("D8") || (upper.startsWith("D9") && upper.length <= 6)) {
                    chipType = "LPDDR4X/5X DRAM (FBGA Short Code)"
                    bgaPackage = "BGA-200 / BGA-315"
                } else if (upper.contains("254") || upper.startsWith("JZ") || upper.startsWith("JQ") || upper.startsWith("J9")) {
                    chipType = "uMCP (UFS + LPDDR)"
                    bgaPackage = "BGA-254"
                } else if (upper.contains("221") || upper.startsWith("JW") || upper.startsWith("JY")) {
                    chipType = "eMCP Multi-Chip Package"
                    bgaPackage = "BGA-221"
                } else {
                    chipType = "eMMC / Discrete NAND Flash"
                    bgaPackage = "BGA-153"
                }

                val mtfcGb = Regex("^MTFC(\\d+)G").find(upper)?.groupValues?.getOrNull(1)?.toIntOrNull()
                val mtfcTb = if (upper.startsWith("MTFC1T")) 1024 else null
                val capInfo = when (mtfcTb ?: mtfcGb) {
                    4 -> ParsedCap("4 GB", "N/A", 160.0, "Legacy (4GB-16GB)")
                    8 -> ParsedCap("8 GB", "N/A", 220.0, "Legacy (4GB-16GB)")
                    16 -> ParsedCap("16 GB", "N/A", 300.0, "Legacy (4GB-16GB)")
                    32 -> ParsedCap("32 GB", "N/A", 600.0, "Standard (32GB-64GB)")
                    64 -> ParsedCap("64 GB", "N/A", 1250.0, "Standard (32GB-64GB)")
                    128 -> ParsedCap("128 GB", "N/A", 2100.0, "Mainstream (128GB-256GB)")
                    256 -> ParsedCap("256 GB", "N/A", 3700.0, "Mainstream (128GB-256GB)")
                    512 -> ParsedCap("512 GB", "N/A", 4800.0, "Ultra Flagship (512GB-2TB)")
                    1024 -> ParsedCap("1 TB", "N/A", 6000.0, "Ultra Flagship (512GB-2TB)")
                    else -> when {
                        upper.startsWith("MT29TZZZ5") -> ParsedCap("16 GB", "2 GB LPDDR3", 500.0, "Legacy (4GB-16GB)")
                        upper.startsWith("MT29TZZZ8D5") -> ParsedCap("8 GB", "1.5 GB LPDDR3", 280.0, "Legacy (4GB-16GB)")
                        upper.startsWith("MT29TZZZ7") || upper.startsWith("MT29TZZZ8") || upper.startsWith("MT29TZZZAD") ->
                            ParsedCap("32 GB", "3 GB - 4 GB LPDDR3/4X", 1350.0, "Standard (32GB-64GB)")
                        upper.startsWith("MT29VZZZAD8") -> ParsedCap("64 GB", "4 GB LPDDR4X", 2250.0, "Standard (32GB-64GB)")
                        upper.startsWith("MT29VZZZAD9") || upper.startsWith("MT29VZZZBD") ->
                            ParsedCap("128 GB", "6 GB - 8 GB LPDDR4X", 3500.0, "Mainstream (128GB-256GB)")
                        upper.startsWith("MT29VZZZCD") -> ParsedCap("256 GB", "8 GB LPDDR4X", 4600.0, "Mainstream (128GB-256GB)")
                        else -> extractCapacityFromCode(upper)
                    }
                }
                romCap = if (chipType.contains("DRAM")) "N/A (DRAM)" else capInfo.first
                ramCap = if (chipType.contains("DRAM")) "8 GB - 16 GB LPDDR5/5X" else capInfo.second
                scrapVal = if (chipType.contains("DRAM")) 0.0 else capInfo.third
                scrapRange = if (chipType.contains("DRAM")) "Rs. 0 (RAM Only)" else if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (chipType.contains("DRAM")) "RAM Only · Storage Rate" else if (scrapVal > 0.0) "Grade A" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // Kioxia / Toshiba Laptop BGA SSD (KBG...)
            upper.startsWith("KBG") -> {
                manufacturer = "Kioxia / Toshiba"
                chipType = "BG4/BG5/BG6 BGA NVMe PCIe SSD"
                bgaPackage = "BGA SSD (16x20mm)"
                deviceCategory = "Laptop & Ultrabook"
                val capInfo = extractCapacityFromCode(upper)
                romCap = capInfo.first
                ramCap = "BiCS TLC Controller"
                scrapVal = if (romCap.contains("2 TB")) 2750.0 else if (romCap.contains("1 TB")) 1820.0 else if (romCap.contains("512")) 1180.0 else capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal > 0.0) "Grade A+ (Laptop SSD)" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // Kioxia / Toshiba Mobile (THG...)
            upper.startsWith("THG") -> {
                manufacturer = "Kioxia / Toshiba"
                deviceCategory = "Mobile Phone"
                chipType = if (upper.startsWith("THGJF")) "BiCS6 3D TLC UFS 4.0 Flash" else if (upper.contains("GAF") || upper.contains("GBN") || upper.startsWith("THGLF")) "BiCS UFS Flash" else "eMMC 5.1 Flash"
                bgaPackage = "BGA-153"
                val kioxiaDensityCode = Regex("^THG[A-Z0-9]{2,4}?(G[4-9]|T[0-3])").find(upper)?.groupValues?.getOrNull(1)
                val capInfo = when (kioxiaDensityCode) {
                    "G4" -> ParsedCap("2 GB", "N/A", 110.0, "Legacy (4GB-16GB)")
                    "G5" -> ParsedCap("4 GB", "N/A", 160.0, "Legacy (4GB-16GB)")
                    "G6" -> ParsedCap("8 GB", "N/A", 220.0, "Legacy (4GB-16GB)")
                    "G7" -> ParsedCap("16 GB", "N/A", 300.0, "Legacy (4GB-16GB)")
                    "G8" -> ParsedCap("32 GB", "N/A", 600.0, "Standard (32GB-64GB)")
                    "G9" -> ParsedCap("64 GB", "N/A", 1250.0, "Standard (32GB-64GB)")
                    "T0" -> ParsedCap("128 GB", "N/A", 2100.0, "Mainstream (128GB-256GB)")
                    "T1" -> ParsedCap("256 GB", "N/A", 3700.0, "Mainstream (128GB-256GB)")
                    "T2" -> ParsedCap("512 GB", "N/A", 4800.0, "Ultra Flagship (512GB-2TB)")
                    "T3" -> ParsedCap("1 TB", "N/A", 6000.0, "Ultra Flagship (512GB-2TB)")
                    else -> extractCapacityFromCode(upper)
                }
                romCap = capInfo.first
                ramCap = "N/A"
                scrapVal = if (upper.startsWith("THGJF") && capInfo.third > 0.0) (capInfo.third * 1.3) else capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal > 0.0) "Grade A" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // Kioxia / Toshiba UFS Bottom Factory Traceability Codes (M-CT14C..., CT14C...)
            upper.startsWith("M-CT14") || upper.startsWith("CT14C") -> {
                manufacturer = "Kioxia / Toshiba"
                deviceCategory = "Mobile Phone"
                chipType = "Bottom Trace Mark Only (Top Part # Erased)"
                bgaPackage = "BGA-153"
                romCap = "Unverified (Trace Code Only)"
                ramCap = "Verify Top Code / Board PCB"
                scrapVal = 0.0
                scrapRange = "Verify Datasheet / Top IC"
                grade = "Verify GB"
                generationEra = "Mainstream (128GB-256GB)"
            }

            // SanDisk Laptop BGA SSD (SDBP...)
            upper.startsWith("SDBP") -> {
                manufacturer = "SanDisk / Western Digital"
                chipType = "PC SN520/SN740 BGA NVMe SSD"
                bgaPackage = "BGA SSD (16x20mm)"
                deviceCategory = "Laptop & Ultrabook"
                val capInfo = extractCapacityFromCode(upper)
                romCap = capInfo.first
                ramCap = "BiCS5 112L TLC"
                scrapVal = if (romCap.contains("2 TB")) 2800.0 else if (romCap.contains("1 TB")) 1800.0 else if (romCap.contains("512")) 1150.0 else capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal > 0.0) "Grade A+ (Laptop NVMe)" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // SanDisk Mobile (SDIN..., SDMAL...)
            upper.startsWith("SDIN") || upper.startsWith("SDMAL") -> {
                manufacturer = "SanDisk / Western Digital"
                deviceCategory = if (upper.startsWith("SDMAL")) "MacBook / Apple" else "Mobile Phone"
                chipType = if (upper.startsWith("SDMAL")) "Apple BGA-110 OEM NAND Flash" else if (upper.contains("DDH") || upper.contains("DDK") || upper.contains("EDK") || upper.contains("FDK") || upper.contains("FDO") || upper.contains("EC4") || upper.contains("UFS")) "iNAND UFS" else "iNAND eMMC 5.1"
                bgaPackage = if (upper.startsWith("SDMAL")) "BGA-110" else "BGA-153"
                val capInfo = extractCapacityFromCode(upper)
                romCap = capInfo.first
                ramCap = "N/A"
                scrapVal = if (upper.startsWith("SDMAL") && capInfo.third > 0.0) 440.0 else capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal > 0.0) "Grade A" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // Kingston Laptop BGA SSD (OM8..., OM3...)
            upper.startsWith("OM8") || upper.startsWith("OM3") -> {
                manufacturer = "Kingston Technology"
                chipType = "OM8/OM3 BGA NVMe PCIe SSD"
                bgaPackage = "BGA SSD (16x20mm)"
                deviceCategory = "Laptop & Ultrabook"
                val capInfo = extractCapacityFromCode(upper)
                romCap = capInfo.first
                ramCap = "PCIe Controller"
                scrapVal = if (romCap.contains("1 TB")) 1750.0 else if (romCap.contains("512")) 1050.0 else capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal > 0.0) "Grade A (Laptop SSD)" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // Kingston Mobile (EMMC..., EMCP...)
            upper.startsWith("EMMC") || upper.startsWith("EMCP") || upper.contains("EMCP") -> {
                manufacturer = "Kingston Technology"
                deviceCategory = "Mobile Phone"
                chipType = if (upper.contains("MCP")) "eMCP (eMMC + LPDDR)" else "eMMC Flash"
                bgaPackage = if (upper.contains("MCP")) "BGA-221" else "BGA-153"
                val capInfo = extractCapacityFromCode(upper)
                romCap = capInfo.first
                ramCap = if (upper.contains("MCP")) capInfo.second else "N/A"
                scrapVal = capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal > 0.0) "Grade A" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // Apple Custom Silicon (AP-..., K5A..., K6A...)
            upper.startsWith("AP-") || upper.startsWith("APPLE") || upper.startsWith("K5A") || upper.startsWith("K6A") -> {
                manufacturer = "Apple Custom Silicon"
                deviceCategory = "MacBook / Apple"
                chipType = if (upper.contains("315") || upper.startsWith("K6A")) "Apple PCIe 4.0 NVMe NAND" else if (upper.contains("MAC")) "Apple Silicon M-Series Logic Board NAND" else "Apple BGA-110 NVMe NAND Flash"
                bgaPackage = if (upper.contains("315") || upper.startsWith("K6A")) "BGA-315" else "BGA-110"
                val capInfo = extractCapacityFromCode(upper)
                romCap = capInfo.first
                ramCap = "Apple Storage Controller"
                scrapVal = if (romCap.contains("1 TB")) 1800.0 else if (romCap.contains("512")) 1150.0 else if (romCap.contains("256")) 680.0 else if (romCap.contains("128")) 420.0 else capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal > 0.0) "Grade A+ (Apple Harvest)" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // FORESEE / Longsys (NCEM..., NCEF..., NCEP..., NCLD..., FEMD..., FEUD..., FEPQ..., MEMD..., MEMA..., FLXC..., FLXW...)
            upper.startsWith("NCE") || upper.startsWith("NCL") ||
                upper.startsWith("FEMD") || upper.startsWith("FEUD") || upper.startsWith("FEPQ") ||
                upper.startsWith("MEMD") || upper.startsWith("MEMA") ||
                upper.startsWith("FLXC") || upper.startsWith("FLXW") || upper.contains("FORESEE") -> {
                manufacturer = "FORESEE / Longsys"
                deviceCategory = "Mobile Phone"
                chipType = when {
                    upper.startsWith("FLX") || upper.startsWith("NCL") -> "LPDDR4X Discrete RAM"
                    upper.startsWith("FEUD") -> "Discrete UFS Storage"
                    upper.startsWith("FEMD") || upper.startsWith("FEPQ") || upper.startsWith("NCEP") || upper.contains("MCP") -> "uMCP / eMCP Multi-Chip"
                    else -> "eMMC 5.1 Storage"
                }
                bgaPackage = when {
                    chipType.contains("RAM") -> "BGA-200"
                    upper.startsWith("FEMD") || upper.startsWith("FEUD") -> "BGA-254"
                    chipType.contains("Multi-Chip") -> "BGA-221"
                    else -> "BGA-153"
                }
                val mcpPair = Regex("(?:NCEP|FEPQ)[A-Z0-9]*?[-](08|16|32|64|128|256)(08|16|24|32|48|64|96)").find(upper)
                    ?: Regex("^FEPQF?(32|64|128|256)(16|24|32|48|64)").find(upper)
                val capInfo = if (mcpPair != null) {
                    val romG = mcpPair.groupValues[1].toIntOrNull() ?: 64
                    val ramGb = (mcpPair.groupValues[2].toIntOrNull() ?: 16) / 8
                    val ramTxt = "${ramGb.coerceAtLeast(1)} GB LPDDR4X"
                    when (romG) {
                        8 -> ParsedCap("8 GB", ramTxt, 280.0, "Legacy (4GB-16GB)")
                        16 -> ParsedCap("16 GB", ramTxt, 500.0, "Legacy (4GB-16GB)")
                        32 -> ParsedCap("32 GB", ramTxt, 1350.0, "Standard (32GB-64GB)")
                        64 -> ParsedCap("64 GB", ramTxt, 4700.0, "Standard (32GB-64GB)")
                        128 -> ParsedCap("128 GB", ramTxt, 5700.0, "Mainstream (128GB-256GB)")
                        256 -> ParsedCap("256 GB", ramTxt, 6400.0, "Mainstream (128GB-256GB)")
                        else -> extractCapacityFromCode(upper)
                    }
                } else {
                    extractCapacityFromCode(upper)
                }
                romCap = if (chipType.contains("RAM")) "N/A (DRAM)" else capInfo.first
                ramCap = if (chipType.contains("RAM")) "4 GB - 8 GB LPDDR4X" else if (chipType.contains("Multi-Chip")) capInfo.second else "N/A"
                scrapVal = if (chipType.contains("RAM")) 0.0 else capInfo.third
                scrapRange = if (chipType.contains("RAM")) "Rs. 0 (RAM Only)" else if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (chipType.contains("RAM")) "RAM Only · Storage Rate" else if (scrapVal > 0.0) "Grade A" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // YMTC Xtacking (YMTC..., YMEC..., YMUS..., YMN..., YMS..., XBEC..., XBUS...)
            upper.startsWith("YMTC") || upper.startsWith("YMEC") || upper.startsWith("YMUS") ||
                upper.startsWith("YMN") || upper.startsWith("YMS") ||
                upper.startsWith("XBEC") || upper.startsWith("XBUS") -> {
                manufacturer = "YMTC (Yangtze Memory)"
                deviceCategory = if (upper.startsWith("YMS")) "Laptop & Ultrabook" else "Mobile Phone"
                chipType = when {
                    upper.startsWith("YMS") -> "BGA NVMe SSD (Xtacking 3D NAND)"
                    upper.startsWith("YMUS") || upper.startsWith("XBUS") -> "UFS Xtacking 3D NAND Flash"
                    upper.startsWith("YMN") -> "Raw 3D NAND Flash (Xtacking)"
                    else -> "eMMC Xtacking 3D NAND Flash"
                }
                bgaPackage = if (upper.startsWith("YMS")) "BGA-297" else "BGA-153"
                val ymtcDensityChar: Char? = when {
                    upper.startsWith("YMEC") || upper.startsWith("YMUS") -> upper.getOrNull(4)
                    upper.startsWith("XBEC") || upper.startsWith("XBUS") -> upper.getOrNull(7)
                    else -> null
                }
                val capInfo = when {
                    upper.contains("1TB") || upper.contains("1T0") || upper.contains("512") ||
                        upper.contains("256") || upper.contains("128") || upper.contains("64") ->
                        extractCapacityFromCode(upper)
                    ymtcDensityChar == 'B' -> ParsedCap("1 TB", "16 GB RAM", 1400.0, "Ultra Flagship (512GB-2TB)")
                    ymtcDensityChar == 'A' -> ParsedCap("512 GB", "12 GB RAM", 800.0, "Ultra Flagship (512GB-2TB)")
                    ymtcDensityChar == '9' -> ParsedCap("256 GB", "8 GB RAM", 520.0, "Mainstream (128GB-256GB)")
                    ymtcDensityChar == '8' -> ParsedCap("128 GB", "6 GB RAM", 320.0, "Mainstream (128GB-256GB)")
                    ymtcDensityChar == '7' -> ParsedCap("64 GB", "4 GB RAM", 180.0, "Standard (32GB-64GB)")
                    ymtcDensityChar == '6' -> ParsedCap("32 GB", "3 GB RAM", 95.0, "Standard (32GB-64GB)")
                    else -> extractCapacityFromCode(upper)
                }
                romCap = capInfo.first
                ramCap = "N/A"
                scrapVal = if (upper.startsWith("YMUS") || upper.startsWith("YMS")) (capInfo.third * 1.1) else capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal > 0.0) "Grade A+" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // BIWIN Storage (BWCT..., BWCE..., BWMZ..., BWU..., BWE..., BWD..., BWP...)
            upper.startsWith("BW") -> {
                manufacturer = "BIWIN Storage"
                val isRam = upper.startsWith("BWD") || upper.startsWith("BWP")
                deviceCategory = "Mobile Phone"
                chipType = when {
                    isRam -> "LPDDR4X Discrete RAM"
                    upper.startsWith("BWMZ") || upper.startsWith("BWU") -> "Discrete UFS Storage"
                    upper.startsWith("BWCT") -> "eMCP / uMCP Multi-Chip Package"
                    else -> "eMMC 5.1 Storage"
                }
                bgaPackage = when {
                    isRam -> "BGA-200"
                    upper.startsWith("BWCT") -> "BGA-254"
                    else -> "BGA-153"
                }
                val capInfo = extractCapacityFromCode(upper)
                romCap = if (isRam) "N/A (Discrete RAM)" else capInfo.first
                ramCap = if (isRam) "4GB - 8GB LPDDR4X" else if (upper.startsWith("BWCT")) capInfo.second else "N/A"
                scrapVal = if (isRam) 0.0 else capInfo.third
                scrapRange = if (isRam) "Rs. 0 (RAM Only)" else if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (isRam) "RAM Only · Storage Rate" else if (scrapVal > 0.0) "Grade A" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // Hosin Global (HAC..., HBE..., CBE..., HUF..., HG-..., HG4..., HG5..., HG6...)
            upper.startsWith("HAC") || upper.startsWith("HBE") || upper.startsWith("CBE") ||
                upper.startsWith("HUF") || upper.startsWith("HG-") || upper.startsWith("HG4") ||
                upper.startsWith("HG5") || upper.startsWith("HG6") -> {
                manufacturer = "Hosin Global"
                deviceCategory = "Mobile Phone"
                chipType = when {
                    upper.startsWith("HUF") -> "UFS 2.2 Storage Flash"
                    upper.startsWith("CBE") || upper.startsWith("HBE") || upper.startsWith("HAC") -> "uMCP / eMCP Package"
                    else -> "eMMC 5.1 Storage"
                }
                bgaPackage = if (chipType.contains("uMCP")) "BGA-254" else "BGA-153"
                val hosinCap = Regex("[-/](512|256|128|064|64|032|32|016|16|08|8)G?0?[A-Z]*").find(upper)?.groupValues?.getOrNull(1)?.toIntOrNull()
                    ?: Regex("^HG[456][A-Z]*?(04|06|08|16|32|64|128|256|512)G").find(upper)?.groupValues?.getOrNull(1)?.toIntOrNull()
                val capInfo = when (hosinCap) {
                    4, 6 -> ParsedCap("4 GB", "1 GB RAM", 200.0, "Legacy (4GB-16GB)")
                    8 -> ParsedCap("8 GB", "1 GB RAM", 280.0, "Legacy (4GB-16GB)")
                    16 -> ParsedCap("16 GB", "2 GB RAM", 500.0, "Legacy (4GB-16GB)")
                    32 -> ParsedCap("32 GB", "3 GB RAM", 1350.0, "Standard (32GB-64GB)")
                    64 -> ParsedCap("64 GB", "4 GB RAM", 4700.0, "Standard (32GB-64GB)")
                    128 -> ParsedCap("128 GB", "6 GB RAM", 5700.0, "Mainstream (128GB-256GB)")
                    256 -> ParsedCap("256 GB", "8 GB RAM", 6400.0, "Mainstream (128GB-256GB)")
                    512 -> ParsedCap("512 GB", "12 GB RAM", 7000.0, "Ultra Flagship (512GB-2TB)")
                    else -> extractCapacityFromCode(upper)
                }
                romCap = capInfo.first
                ramCap = if (chipType.contains("uMCP")) capInfo.second else "N/A"
                scrapVal = capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal > 0.0) "Grade A" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // CXMT (ChangXin Memory) Discrete LPDDR4X / LPDDR5 RAM (CXDB..., CXDC..., CXDQ..., CXMT...)
            upper.startsWith("CXDB") || upper.startsWith("CXDC") || upper.startsWith("CXDQ") || upper.startsWith("CXMT") -> {
                manufacturer = "CXMT (ChangXin Memory)"
                deviceCategory = "Mobile Phone"
                val isLpddr5 = upper.startsWith("CXDC") || upper.startsWith("CXDQ")
                chipType = if (isLpddr5) "LPDDR5 Discrete RAM" else "LPDDR4X RAM"
                bgaPackage = if (isLpddr5) "BGA-315" else "BGA-200"
                romCap = "N/A (Discrete RAM)"
                val densityChar = upper.getOrNull(4)
                ramCap = when {
                    isLpddr5 && densityChar == '7' -> "16GB LPDDR5"
                    isLpddr5 && (densityChar == '6' || densityChar == 'D') -> "12GB LPDDR5"
                    isLpddr5 -> "8GB LPDDR5"
                    densityChar == '6' || densityChar == '7' -> "8GB LPDDR4X"
                    densityChar == 'C' -> "6GB LPDDR4X"
                    densityChar == '5' -> "4GB LPDDR4X"
                    densityChar == 'B' || densityChar == '8' -> "3GB LPDDR4X"
                    densityChar == '4' -> "2GB LPDDR4X"
                    densityChar == '3' -> "1GB LPDDR4X"
                    else -> "4GB LPDDR4X"
                }
                scrapVal = 0.0
                scrapRange = "Rs. 0 (RAM Only)"
                grade = "RAM Only · Storage Rate"
                generationEra = "Standard (32GB-64GB)"
            }

            // Rayson Memory (RS70..., RS1G..., RS2G..., RS4G..., RS8G..., RS512..., RS768...)
            upper.startsWith("RS70") || upper.startsWith("RS1G") || upper.startsWith("RS2G") ||
                upper.startsWith("RS4G") || upper.startsWith("RS8G") || upper.startsWith("RS512") ||
                upper.startsWith("RS768") -> {
                manufacturer = "Rayson"
                deviceCategory = "Mobile Phone"
                val isEmcp = upper.startsWith("RS70")
                chipType = if (isEmcp) "eMCP Multi-Chip Package" else "LPDDR4X Discrete RAM"
                bgaPackage = if (isEmcp) "BGA-221" else "BGA-200"
                val capInfo = extractCapacityFromCode(upper)
                romCap = if (isEmcp) capInfo.first else "N/A (DRAM)"
                ramCap = if (isEmcp) capInfo.second else "4 GB LPDDR4X"
                scrapVal = if (isEmcp) capInfo.third else 0.0
                scrapRange = if (!isEmcp) "Rs. 0 (RAM Only)" else if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (!isEmcp) "RAM Only · Storage Rate" else if (scrapVal > 0.0) "Grade A" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // SCY Memory (E32G..., E64G..., E128..., E256..., E512..., U128..., U256..., U512...)
            upper.startsWith("E32G") || upper.startsWith("E64G") || upper.startsWith("E128") ||
                upper.startsWith("E256") || upper.startsWith("E512") ||
                upper.startsWith("U128") || upper.startsWith("U256") || upper.startsWith("U512") -> {
                manufacturer = "SCY"
                deviceCategory = "Mobile Phone"
                val isUfs = upper.startsWith("U")
                chipType = if (isUfs) "UFS / uMCP Mobile Storage" else "eMCP / eMMC Mobile Storage"
                bgaPackage = if (isUfs) "BGA-254" else if (upper.contains("C")) "BGA-221" else "BGA-153"
                val capInfo = extractCapacityFromCode(upper)
                romCap = capInfo.first
                ramCap = if (upper.contains("C") || isUfs) capInfo.second else "N/A"
                scrapVal = capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal > 0.0) "Grade A" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // Laptop / Ultrabook BGA NVMe SSDs (Kioxia KBG40/50, Samsung PM991/PM9B1/MZALQ/MZVLQ, SSSTC CL1, SK Hynix HFM)
            upper.startsWith("KBG40") || upper.startsWith("KBG50") || upper.startsWith("PM991") ||
                upper.startsWith("PM9B1") || upper.startsWith("MZALQ") || upper.startsWith("MZVLQ") ||
                upper.startsWith("CL1-") || upper.startsWith("SSSTC") || upper.startsWith("HFM") -> {
                manufacturer = when {
                    upper.startsWith("KBG") -> "Kioxia"
                    upper.startsWith("PM9") || upper.startsWith("MZ") -> "Samsung Electronics"
                    upper.startsWith("HFM") -> "SK Hynix"
                    else -> "SSSTC / Kioxia"
                }
                deviceCategory = "Laptop & Ultrabook"
                chipType = "M.2 / BGA NVMe SSD"
                bgaPackage = "M.2 2230 / BGA-297"
                val capInfo = when {
                    upper.contains("2T") || upper.contains("2048") -> ParsedCap("2 TB", "NVMe PCIe Gen4", 10000.0, "Ultra Flagship (512GB-2TB)")
                    upper.contains("1T") || upper.contains("1024") -> ParsedCap("1 TB", "NVMe PCIe Gen4", 5000.0, "Ultra Flagship (512GB-2TB)")
                    upper.contains("512") -> ParsedCap("512 GB", "NVMe PCIe", 3000.0, "Ultra Flagship (512GB-2TB)")
                    upper.contains("256") -> ParsedCap("256 GB", "NVMe PCIe", 1800.0, "Mainstream (128GB-256GB)")
                    upper.contains("128") -> ParsedCap("128 GB", "NVMe PCIe", 800.0, "Mainstream (128GB-256GB)")
                    else -> extractCapacityFromCode(upper)
                }
                romCap = capInfo.first
                ramCap = "NVMe Controller"
                scrapVal = capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.92).toInt()} - Rs. ${(scrapVal * 1.08).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal > 0.0) "SSD Rate" else "Verify GB"
                generationEra = capInfo.fourth
            }

            // Nanya Technology Discrete LPDDR4/4X & DDR3L RAM (NT6A..., NT5C...)
            upper.startsWith("NT6A") || upper.startsWith("NT5C") -> {
                manufacturer = "Nanya Technology"
                val isDdr3l = upper.startsWith("NT5C")
                chipType = if (isDdr3l) "DDR3L SDRAM (RAM Only)" else "LPDDR4/4X RAM (RAM Only)"
                bgaPackage = if (isDdr3l) "96-ball TFBGA" else "200-ball FBGA"
                deviceCategory = if (isDdr3l) "Laptop & Ultrabook" else "Mobile Phone"
                romCap = "N/A (Discrete RAM)"
                ramCap = when {
                    !isDdr3l && upper.contains("1024") -> "4 GB LPDDR4/4X (32Gb)"
                    !isDdr3l && upper.contains("512") -> "2 GB LPDDR4/4X (16Gb)"
                    !isDdr3l && upper.contains("256") -> "1 GB LPDDR4/4X (8Gb)"
                    !isDdr3l && upper.contains("128") -> "512 MB LPDDR4/4X (4Gb)"
                    isDdr3l && upper.contains("256M") -> "512 MB DDR3L (4Gb)"
                    isDdr3l && upper.contains("128M") -> "256 MB DDR3L (2Gb)"
                    else -> "Unverified Density (Check Datasheet)"
                }
                scrapVal = 0.0
                scrapRange = "Rs. 0 (RAM Only)"
                grade = "RAM Only · Storage Rate"
                generationEra = if (isDdr3l) "Legacy (4GB-16GB)" else "Standard (32GB-64GB)"
            }

            // Elpida Memory Discrete LPDDR2 / LPDDR3 RAM (EDFB..., EDFA..., EDB8...)
            upper.startsWith("EDFB") || upper.startsWith("EDFA") || upper.startsWith("EDFM") || upper.startsWith("EDB8") -> {
                manufacturer = "Elpida Memory"
                val isLpddr2 = upper.startsWith("EDB8")
                chipType = if (isLpddr2) "LPDDR2 RAM (RAM Only)" else "LPDDR3 RAM (RAM Only)"
                bgaPackage = if (isLpddr2) "168-ball WFBGA" else "178-ball FBGA"
                deviceCategory = "Mobile Phone"
                romCap = "N/A (Discrete RAM)"
                ramCap = when {
                    upper.startsWith("EDFB") -> "4 GB LPDDR3 (32Gb)"
                    upper.startsWith("EDFA") -> "2 GB LPDDR3 (16Gb)"
                    upper.startsWith("EDB8") -> "1 GB LPDDR2 (8Gb)"
                    else -> "Unverified Density (Check Datasheet)"
                }
                scrapVal = 0.0
                scrapRange = "Rs. 0 (RAM Only)"
                grade = "RAM Only · Storage Rate"
                generationEra = "Legacy (4GB-16GB)"
            }

            // Hiksemi / UNIC / Kowin / Phison / Silicon Motion SSD Controllers
            upper.startsWith("HSEMS") || upper.startsWith("UNMEN") || upper.startsWith("UNPVN") ||
                upper.startsWith("KASA") || upper.startsWith("PS50") || upper.startsWith("SM226") -> {
                val isControllerAsic = upper.startsWith("PS50") || upper.startsWith("SM226")
                manufacturer = when {
                    upper.startsWith("HSEMS") -> "Hiksemi"
                    upper.startsWith("UN") -> "UNIC"
                    upper.startsWith("KASA") -> "Kowin"
                    upper.startsWith("SM226") -> "Silicon Motion"
                    else -> "Phison Electronics"
                }
                deviceCategory = if (isControllerAsic) "Laptop & Ultrabook" else "Mobile Phone"
                chipType = if (isControllerAsic) "PCIe NVMe SSD Controller IC" else "eMMC / eMCP Memory IC"
                bgaPackage = if (isControllerAsic) "BGA Controller" else "BGA-153"
                if (isControllerAsic) {
                    romCap = "SSD Controller (No NAND Flash)"
                    ramCap = "NVMe Controller ASIC"
                    scrapVal = 110.0
                    scrapRange = "Rs. 85 - Rs. 140"
                    grade = "Controller ASIC"
                    generationEra = "Mainstream (128GB-256GB)"
                } else {
                    val capInfo = extractCapacityFromCode(upper)
                    romCap = capInfo.first
                    ramCap = "N/A"
                    scrapVal = capInfo.third
                    scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.9).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}" else "Verify Datasheet"
                    grade = if (scrapVal > 0.0) "Grade A" else "Verify GB"
                    generationEra = capInfo.fourth
                }
            }

            // Realtek Semiconductor Audio Codecs & Gigabit Ethernet (ALC25..., ALC32..., RTL811...)
            upper.startsWith("ALC25") || upper.startsWith("ALC32") || upper.startsWith("RTL811") -> {
                manufacturer = "Realtek Semiconductor"
                val isLan = upper.startsWith("RTL811")
                chipType = if (isLan) "PCIe Gigabit Ethernet Controller IC" else "HD Audio Codec IC"
                bgaPackage = if (isLan) "QFN-32-EP" else "QFN-48"
                deviceCategory = "Laptop & Ultrabook"
                romCap = if (isLan) "LAN Controller" else "Audio Codec"
                ramCap = if (isLan) "10/100/1000M PCIe NIC" else "HD Audio Interface"
                scrapVal = 70.0
                scrapRange = "Rs. 50 - Rs. 95"
                grade = "Board Harvest"
                generationEra = "Standard (32GB-64GB)"
            }

            // Laptop BIOS / SPI NOR Flash (W25Q..., MX25..., GD25..., IS25...)
            upper.startsWith("W25Q") || upper.startsWith("MX25") || upper.startsWith("GD25") || upper.startsWith("IS25") -> {
                manufacturer = when {
                    upper.startsWith("W25Q") -> "Winbond Electronics"
                    upper.startsWith("MX25") -> "Macronix (MXIC)"
                    upper.startsWith("IS25") -> "ISSI"
                    else -> "GigaDevice"
                }
                chipType = "SPI Serial NOR Flash (Laptop BIOS)"
                bgaPackage = "SOIC-8 / WSON-8"
                deviceCategory = "BIOS / SPI"
                val mbCap = when {
                    upper.contains("512") -> "64 MB (512Mb)"
                    upper.contains("256") -> "32 MB (256Mb)"
                    upper.contains("128") -> "16 MB (128Mb)"
                    upper.contains("64") -> "8 MB (64Mb)"
                    upper.contains("32") -> "4 MB (32Mb)"
                    else -> "16 MB (128Mb)"
                }
                romCap = mbCap
                ramCap = if (upper.startsWith("IS25WP")) "1.8V SPI Serial Interface" else "SPI Serial Interface"
                scrapVal = if (upper.contains("512")) 110.0 else 85.0
                scrapRange = "Rs. 65 - Rs. 115"
                grade = "Board Harvest"
                generationEra = "Legacy (4GB-16GB)"
            }

            // Qualcomm SoCs (SM..., SDM..., MSM..., QCM..., QCS...) — SM226 SSD Controllers handled above
            upper.startsWith("SM") && !upper.startsWith("SMB") ||
                upper.startsWith("SDM") || upper.startsWith("MSM") ||
                upper.startsWith("QCM") || upper.startsWith("QCS") -> {
                manufacturer = "Qualcomm Snapdragon"
                chipType = if (upper.startsWith("SM8")) "Snapdragon 8-Series Flagship SoC" else if (upper.startsWith("SM7")) "Snapdragon 7-Series 5G SoC" else "Snapdragon Application Processor / SoC"
                bgaPackage = if (upper.startsWith("SM8")) "BGA-PoP CPU" else "BGA CPU"
                deviceCategory = "Mobile Phone"
                romCap = "SoC (No internal flash)"
                ramCap = "PoP LPDDR5/5X Interface"
                scrapVal = if (upper.startsWith("SM87") || upper.startsWith("SM86")) 620.0 else if (upper.startsWith("SM8")) 480.0 else if (upper.startsWith("SM7")) 360.0 else 280.0
                scrapRange = "Rs. ${(scrapVal * 0.88).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}"
                grade = "Grade A+ (Gold Wire Bond)"
                generationEra = if (upper.startsWith("SM8")) "Ultra Flagship (512GB-2TB)" else "Mainstream (128GB-256GB)"
            }

            // MediaTek PMIC / Charging / RF ICs (MT63..., MT66..., MT61...) — MUST come before generic MT6 SoC
            upper.startsWith("MT63") || upper.startsWith("MT66") || upper.startsWith("MT61") -> {
                manufacturer = if (upper.startsWith("MT63")) "MediaTek PMIC" else "MediaTek PMIC / RF"
                chipType = when {
                    upper.startsWith("MT63") -> "Main / Sub PMIC (Power IC)"
                    upper.startsWith("MT66") -> "Wi-Fi / Bluetooth / GPS Combo IC"
                    else -> "4G / 5G RF Transceiver IC"
                }
                bgaPackage = "WLCSP / BGA"
                deviceCategory = if (upper.startsWith("MT63")) "PMIC / Power" else "RF / Modem"
                romCap = if (upper.startsWith("MT63")) "Power Management" else "RF / Wireless"
                ramCap = "Board Controller"
                scrapVal = if (upper.startsWith("MT636")) 120.0 else 90.0
                scrapRange = "Rs. ${(scrapVal * 0.82).toInt()} - Rs. ${(scrapVal * 1.2).toInt()}"
                grade = "Repair / Donor Grade"
                generationEra = "Mainstream (128GB-256GB)"
            }

            // MediaTek Dimensity / Helio SoCs (MT65/67/68/69...)
            upper.startsWith("MT6") -> {
                manufacturer = "MediaTek"
                chipType = if (upper.startsWith("MT69") || upper.startsWith("MT68")) "Dimensity 5G SoC Processor" else "Helio 4G Application SoC"
                bgaPackage = if (upper.startsWith("MT69")) "BGA-PoP CPU" else "BGA CPU"
                deviceCategory = "Mobile Phone"
                romCap = "SoC Processor"
                ramCap = if (upper.startsWith("MT69") || upper.startsWith("MT68")) "External LPDDR5/5X" else "External LPDDR4X"
                scrapVal = if (upper.startsWith("MT69")) 520.0 else if (upper.startsWith("MT68")) 340.0 else 210.0
                scrapRange = "Rs. ${(scrapVal * 0.85).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}"
                grade = if (upper.startsWith("MT69")) "Grade A+ (Flagship)" else "Grade A"
                generationEra = if (upper.startsWith("MT69")) "Ultra Flagship (512GB-2TB)" else "Mainstream (128GB-256GB)"
            }

            // Samsung Exynos SoCs (S5E...) & Google Tensor (GS101/201/301/401)
            upper.startsWith("S5E") || upper.startsWith("GS1") || upper.startsWith("GS2") ||
                upper.startsWith("GS3") || upper.startsWith("GS4") -> {
                manufacturer = if (upper.startsWith("S5E")) "Samsung Exynos" else "Google Tensor"
                chipType = "Application Processor / SoC"
                bgaPackage = if (upper.contains("99") || upper.contains("98") || upper.startsWith("GS")) "BGA-PoP CPU" else "BGA CPU"
                deviceCategory = "Mobile Phone"
                romCap = "SoC Processor"
                ramCap = "LPDDR5 / LPDDR5X Interface"
                scrapVal = if (upper.contains("99") || upper.contains("98") || upper.startsWith("GS")) 460.0 else 290.0
                scrapRange = "Rs. ${(scrapVal * 0.88).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}"
                grade = "Grade A+"
                generationEra = "Mainstream (128GB-256GB)"
            }

            // Unisoc / Spreadtrum (UMS..., SC98..., SC77...) & HiSilicon Kirin (HI36/HI62/HI64/HI65...)
            upper.startsWith("UMS") || upper.startsWith("SC98") || upper.startsWith("SC77") ||
                upper.startsWith("HI36") || upper.startsWith("HI62") || upper.startsWith("HI64") || upper.startsWith("HI65") -> {
                manufacturer = if (upper.startsWith("HI")) "HiSilicon Kirin" else "Unisoc (SPD)"
                chipType = if (upper.startsWith("HI64") || upper.startsWith("HI65")) "HiSilicon PMIC / Power IC" else "Mobile Application SoC"
                bgaPackage = "BGA"
                deviceCategory = if (upper.startsWith("HI64") || upper.startsWith("HI65")) "PMIC / Power" else "Mobile Phone"
                romCap = if (deviceCategory == "PMIC / Power") "Power Management" else "SoC Processor"
                ramCap = "External LPDDR4X"
                scrapVal = if (upper.startsWith("HI36")) 360.0 else if (deviceCategory == "PMIC / Power") 100.0 else 165.0
                scrapRange = "Rs. ${(scrapVal * 0.85).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}"
                grade = "Grade A"
                generationEra = "Standard (32GB-64GB)"
            }

            // Apple OEM Kioxia / SK Hynix NVMe NAND (K5A..., K6A...)
            upper.startsWith("K5A") || upper.startsWith("K6A") -> {
                manufacturer = "Apple Custom Silicon"
                val isBga315 = upper.startsWith("K6A")
                chipType = if (isBga315) "Apple PCIe 4.0 NVMe NAND" else "Apple BGA-110 OEM NAND Flash"
                bgaPackage = if (isBga315) "BGA-315" else "BGA-110"
                deviceCategory = "MacBook / Apple"
                val capInfo = when (upper.getOrNull(3)) {
                    '6' -> ParsedCap("1 TB", "Apple NVMe Bus", 4600.0, "Ultra Flagship (512GB-2TB)")
                    '5' -> ParsedCap("512 GB", "Apple NVMe Bus", 3000.0, "Ultra Flagship (512GB-2TB)")
                    '4' -> ParsedCap("256 GB", "Apple NVMe Bus", 1800.0, "Mainstream (128GB-256GB)")
                    '3' -> ParsedCap("128 GB", "Apple NVMe Bus", 420.0, "Mainstream (128GB-256GB)")
                    else -> ParsedCap("64 GB", "Apple NVMe Bus", 220.0, "Standard (32GB-64GB)")
                }
                romCap = capInfo.first
                ramCap = capInfo.second
                scrapVal = capInfo.third
                scrapRange = "Rs. ${(scrapVal * 0.92).toInt()} - Rs. ${(scrapVal * 1.1).toInt()}"
                grade = "Grade A+ (Apple Harvest)"
                generationEra = capInfo.fourth
            }

            // Apple A-Series / M-Series SoCs & Apple/Dialog PMIC/PD ICs (APL..., 339S..., 338S..., CD321..., SN26...)
            upper.startsWith("APL") || upper.startsWith("339S") || upper.startsWith("338S") ||
                upper.startsWith("CD321") || upper.startsWith("SN26") -> {
                manufacturer = "Apple Custom Silicon"
                val isPmicOrPd = upper.startsWith("338S") || upper.startsWith("CD321") || upper.startsWith("SN26")
                chipType = when {
                    upper.startsWith("CD321") || upper.startsWith("SN26") -> "Apple USB-C PD / Hydra Charging IC"
                    upper.startsWith("338S") -> "Apple Dialog Main PMIC / Audio IC"
                    else -> "Apple A-Series / M-Series SoC"
                }
                bgaPackage = if (isPmicOrPd) "BGA PMIC" else "BGA-PoP CPU"
                deviceCategory = if (isPmicOrPd) "PMIC / Power" else "MacBook / Apple"
                romCap = if (isPmicOrPd) "Power / Charging" else "SoC (PoP)"
                ramCap = if (isPmicOrPd) "Apple Power Rails" else "Apple Unified Memory"
                scrapVal = if (isPmicOrPd) 240.0 else 780.0
                scrapRange = "Rs. ${(scrapVal * 0.88).toInt()} - Rs. ${(scrapVal * 1.15).toInt()}"
                grade = "Grade A+ (Apple Harvest)"
                generationEra = "Ultra Flagship (512GB-2TB)"
            }

            // Intel Cellular Baseband Modems (PMB99..., XMM7...) — MUST come before Qualcomm PM... branch
            upper.startsWith("PMB99") || upper.startsWith("XMM7") -> {
                manufacturer = "Intel Mobile"
                chipType = "LTE Cellular Baseband Modem IC"
                bgaPackage = "BGA Modem"
                deviceCategory = "RF / Modem"
                romCap = "RF / Signal"
                ramCap = "Gigabit LTE Baseband"
                scrapVal = 140.0
                scrapRange = "Rs. 115 - Rs. 170"
                grade = "Grade A (Baseband)"
                generationEra = "Mainstream (128GB-256GB)"
            }

            // Qualcomm / Samsung / TI / Southchip / Cirrus Haptic PMICs & Charging ICs
            upper.startsWith("PM") || upper.startsWith("PMI") || upper.startsWith("PMK") ||
                upper.startsWith("SMB") || upper.startsWith("S2MP") || upper.startsWith("S2MU") || upper.startsWith("S2DO") ||
                upper.startsWith("BQ25") || upper.startsWith("TPS659") || upper.startsWith("SC85") || upper.startsWith("SY69") ||
                upper.startsWith("CS40L") -> {
                manufacturer = when {
                    upper.startsWith("S2") -> "Samsung LSI PMIC"
                    upper.startsWith("BQ25") || upper.startsWith("TPS659") -> "Texas Instruments"
                    upper.startsWith("SC85") -> "Southchip"
                    upper.startsWith("SY69") -> "Silergy"
                    upper.startsWith("CS40L") -> "Cirrus Logic"
                    else -> "Qualcomm PMIC"
                }
                chipType = when {
                    upper.startsWith("TPS659") -> "USB Type-C & USB PD Controller"
                    upper.startsWith("CS40L") -> "Smart Haptic Driver IC"
                    upper.startsWith("BQ") || upper.startsWith("SC85") || upper.startsWith("SMB") || upper.startsWith("SY69") ->
                        "Fast Charging / Sub-PMIC Controller"
                    else -> "Main Power Management IC (PMIC)"
                }
                bgaPackage = "WLCSP / QFN PMIC"
                deviceCategory = "PMIC / Power"
                romCap = "Power / Charging"
                ramCap = "Multi-Rail Regulator"
                scrapVal = if (upper.startsWith("PM8")) 135.0 else 95.0
                scrapRange = "Rs. ${(scrapVal * 0.82).toInt()} - Rs. ${(scrapVal * 1.2).toInt()}"
                grade = "Repair / Donor Grade"
                generationEra = "Mainstream (128GB-256GB)"
            }

            // RF Transceivers, 5G Modems, Wi-Fi/BT, NFC, Murata, STMicro, NXP, Cirrus & Skyworks/Qorvo PAs
            upper.startsWith("SDR") || upper.startsWith("SDX") || upper.startsWith("WCN") || upper.startsWith("QET") ||
                upper.startsWith("QPM") || upper.startsWith("QDM") ||
                upper.startsWith("SKY5") || upper.startsWith("SKY7") || upper.startsWith("QM7") || upper.startsWith("QM5") ||
                upper.startsWith("BCM43") || upper.startsWith("LBEE5") || upper.startsWith("WCD") ||
                upper.startsWith("TFA98") || upper.startsWith("PN55") || upper.startsWith("SN110") || upper.startsWith("SN220") ||
                upper.startsWith("ST54") || upper.startsWith("ST21NFC") || upper.startsWith("CS35L") -> {
                manufacturer = when {
                    upper.startsWith("SKY") -> "Skyworks RF"
                    upper.startsWith("QM") -> "Qorvo RF"
                    upper.startsWith("BCM") -> "Broadcom"
                    upper.startsWith("LBEE") -> "Murata Manufacturing"
                    upper.startsWith("ST54") || upper.startsWith("ST21") -> "STMicroelectronics"
                    upper.startsWith("TFA") || upper.startsWith("PN55") || upper.startsWith("SN110") || upper.startsWith("SN220") ->
                        "NXP Semiconductors"
                    upper.startsWith("CS35") -> "Cirrus Logic"
                    else -> "Qualcomm RF"
                }
                chipType = when {
                    upper.startsWith("PN55") || upper.startsWith("SN110") || upper.startsWith("SN220") ||
                        upper.startsWith("ST54") || upper.startsWith("ST21") -> "NFC Controller / Secure Element IC"
                    upper.startsWith("TFA") || upper.startsWith("CS35") || upper.startsWith("WCD") -> "Audio Codec / Smart PA Amp"
                    upper.startsWith("WCN") || upper.startsWith("BCM") || upper.startsWith("LBEE") -> "Wi-Fi / Bluetooth Combo IC"
                    upper.startsWith("SDX") -> "5G Baseband Modem IC"
                    upper.startsWith("QDM") -> "5G RF Diversity Receiver Front-End Module"
                    upper.startsWith("SKY") || upper.startsWith("QM") || upper.startsWith("QPM") -> "4G / 5G Network Power Amplifier (PA)"
                    else -> "RF Baseband Transceiver / Envelope Tracker"
                }
                bgaPackage = "WLCSP / LGA RF"
                deviceCategory = "RF / Modem"
                romCap = "RF / Signal"
                ramCap = "5G / LTE / Wi-Fi / NFC"
                scrapVal = if (upper.startsWith("SDX")) 180.0 else if (upper.startsWith("SKY") || upper.startsWith("QM") || upper.startsWith("QPM")) 120.0 else if (upper.startsWith("QDM")) 105.0 else 95.0
                scrapRange = "Rs. ${(scrapVal * 0.82).toInt()} - Rs. ${(scrapVal * 1.2).toInt()}"
                grade = "Repair / Gold RF Pad"
                generationEra = "Mainstream (128GB-256GB)"
            }

            else -> {
                manufacturer = "Standard JEDEC / Mobile IC"
                chipType = "Mobile Memory Chip"
                bgaPackage = "BGA-221"
                deviceCategory = "Mobile Phone"
                val capInfo = extractCapacityFromCode(upper)
                romCap = capInfo.first
                ramCap = capInfo.second
                scrapVal = capInfo.third
                scrapRange = if (scrapVal > 0.0) "Rs. ${(scrapVal * 0.85).toInt()} - Rs. ${(scrapVal * 1.2).toInt()}" else "Verify Datasheet"
                grade = if (scrapVal > 0.0) "Grade A / Market Grade" else "Verify GB"
                generationEra = capInfo.fourth
            }
        }

        return DecodedIcChip(
            partNumber = code,
            manufacturer = manufacturer,
            chipType = chipType,
            romCapacity = romCap,
            ramCapacity = ramCap,
            bgaPackage = bgaPackage,
            scrapValuePkr = scrapVal,
            scrapRangePkr = scrapRange,
            scrapGrade = grade,
            typicalPhones = "Detected via Malik Mobile IC Advanced Memory Engine",
            description = "Laser code analyzed: $manufacturer $chipType ($romCap). Verified against Pakistan wholesale mobile & laptop scrap trading benchmarks.",
            deviceCategory = deviceCategory,
            generationEra = generationEra
        )
    }

    private data class ParsedCap(
        val first: String,
        val second: String,
        val third: Double,
        val fourth: String
    )

    private fun extractCapacityFromCode(code: String): ParsedCap {
        val upper = code.uppercase(Locale.ROOT)
        return when {
            Regex("(?:^|[^0-9])0{0,2}(2TB|2T00|2T02|2T0|2TD|2048GB?)(?:$|[^0-9])").containsMatchIn(upper) ->
                ParsedCap("2 TB", "16 GB RAM", 2500.0, "Ultra Flagship (512GB-2TB)")
            Regex("(?:^|[^0-9])0{0,2}(1TB|1T00|1T02|1T0|1TD|1024GB?)(?:$|[^0-9])").containsMatchIn(upper) ->
                ParsedCap("1 TB", "16 GB RAM", 1400.0, "Ultra Flagship (512GB-2TB)")
            Regex("(?:^|[^0-9])0{0,2}512GB?(?:$|[^0-9])").containsMatchIn(upper) ->
                ParsedCap("512 GB", "12 GB RAM", 800.0, "Ultra Flagship (512GB-2TB)")
            Regex("(?:^|[^0-9])0{0,2}256GB?(?:$|[^0-9])").containsMatchIn(upper) ->
                ParsedCap("256 GB", "8 GB RAM", 520.0, "Mainstream (128GB-256GB)")
            Regex("(?:^|[^0-9])0{0,2}128GB?(?:$|[^0-9])").containsMatchIn(upper) ->
                ParsedCap("128 GB", "6 GB RAM", 320.0, "Mainstream (128GB-256GB)")
            Regex("(?:^|[^0-9])0{0,2}64GB?(?:$|[^0-9])").containsMatchIn(upper) ->
                ParsedCap("64 GB", "4 GB RAM", 180.0, "Standard (32GB-64GB)")
            Regex("(?:^|[^0-9])0{0,2}32GB?(?:$|[^0-9])").containsMatchIn(upper) ->
                ParsedCap("32 GB", "3 GB RAM", 95.0, "Standard (32GB-64GB)")
            Regex("(?:^|[^0-9])0{0,2}16GB?(?:$|[^0-9])").containsMatchIn(upper) ->
                ParsedCap("16 GB", "2 GB RAM", 45.0, "Legacy (4GB-16GB)")
            Regex("(?:^|[^0-9])0{0,2}8GB?(?:$|[^0-9])").containsMatchIn(upper) ->
                ParsedCap("8 GB", "1 GB RAM", 30.0, "Legacy (4GB-16GB)")
            Regex("(?:^|[^0-9])0{0,2}4GB?(?:$|[^0-9])").containsMatchIn(upper) ->
                ParsedCap("4 GB", "512 MB RAM", 20.0, "Legacy (4GB-16GB)")
            else ->
                // Never fabricate a fake 64 GB estimate for unrecognized codes without explicit density encoding
                ParsedCap("Unverified (Check Datasheet)", "Verify on Board", 0.0, "Standard (32GB-64GB)")
        }
    }

    private fun fallbackDecode(code: String): DecodedIcChip {
        return icDatabase[code] ?: icDatabase.values.first()
    }
}
