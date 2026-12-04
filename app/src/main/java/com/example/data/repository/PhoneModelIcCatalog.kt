package com.example.data.repository

data class PhoneModelIcEntry(
    val id: String,
    val brand: String,
    val modelName: String,
    val cpuSoc: String,
    val storagePartNumber: String,
    val storageSpec: String,
    val storageFamily: String,
    val ramNote: String
)

data class ResolvedPhoneIcModel(
    val entry: PhoneModelIcEntry,
    val boardStorageValuePkr: Double
)

/**
 * Curated Pakistan Smartphone Motherboard -> Inside Storage IC Lookup Catalog.
 * Strict Mandi Rule: Full mobile boards are priced ONLY by internal Storage (ROM) chip value.
 * Discrete RAM carries Rs. 0 separate price.
 */
object PhoneModelIcCatalog {

    val brands: List<String> = listOf(
        "All Brands",
        "Infinix",
        "Tecno",
        "itel",
        "Xiaomi / Redmi",
        "Samsung",
        "Vivo",
        "Oppo",
        "Realme",
        "Apple iPhone"
    )

    val models: List<PhoneModelIcEntry> = listOf(
        // Infinix (Pakistan High Volume)
        PhoneModelIcEntry("inf_smart7", "Infinix", "Infinix Smart 7 / Smart 8", "Unisoc SC9863A / T606", "KMRH60014A-B614", "64GB eMCP", "eMCP", "4GB RAM (Board priced by Storage only)"),
        PhoneModelIcEntry("inf_hot10", "Infinix", "Infinix Hot 10 / Hot 10 Play", "Helio G70 / G25", "KMRH60014A-B614", "64GB eMCP", "eMCP", "4GB LPDDR3/4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_hot12", "Infinix", "Infinix Hot 12 / Hot 12i", "Helio G85 / A22", "KM3V6001CM-B705", "128GB eMCP", "eMCP", "6GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_hot30", "Infinix", "Infinix Hot 30 / Hot 30i", "Helio G88 / G37", "KM8V8001JM-B813", "128GB uMCP / UFS", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_hot40i", "Infinix", "Infinix Hot 40i / Hot 40", "Unisoc T606 / Helio G88", "BWCTAKJ21X128G", "128GB eMMC / UFS", "eMMC", "8GB Discrete RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_note12", "Infinix", "Infinix Note 12 / Note 12 G96", "Helio G88 / G96", "KM8V8001JM-B813", "128GB uMCP", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_note30", "Infinix", "Infinix Note 30 / Note 40", "Helio G99 (MT6789)", "KLUEG8UHDB-C2D1", "256GB UFS 2.2/3.1", "UFS", "8GB Discrete LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_note30vip", "Infinix", "Infinix Note 30 VIP 5G", "Dimensity 8050", "BWMZ7XX256G", "256GB UFS 3.1", "UFS", "12GB Discrete LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_zero30", "Infinix", "Infinix Zero 30 4G / 5G", "Helio G99 / Dimensity 8020", "KM8F9001JM-B813", "256GB uMCP / UFS 3.1", "uMCP", "8GB / 12GB RAM (RAM Rs. 0 extra)"),

        // Tecno
        PhoneModelIcEntry("tec_pop7", "Tecno", "Tecno Pop 7 / Pop 8", "Unisoc T606 / SC9863A", "KMRH60014A-B614", "64GB eMCP", "eMCP", "2GB / 4GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_spark8c", "Tecno", "Tecno Spark 8C / Spark Go 2023", "Unisoc T606 / Helio A22", "KMRH60014A-B614", "64GB eMCP", "eMCP", "3GB / 4GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_spark10", "Tecno", "Tecno Spark 10 / Spark 10C", "Helio G37 / Unisoc T606", "KMDV6001DM-B620", "128GB eMCP", "eMCP", "4GB / 8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_spark20", "Tecno", "Tecno Spark 20 / Spark 20C", "Helio G85 / G36", "KLUDG4U1EA-B0C1", "128GB eMMC / UFS", "UFS", "8GB CXMT CXDB6CCDM-MA RAM (RAM Rs. 0)"),
        PhoneModelIcEntry("tec_spark20pro", "Tecno", "Tecno Spark 20 Pro / Pro+", "Helio G99 Ultra", "KM8F9001JM-B813", "256GB uMCP / UFS 2.2", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_camon19", "Tecno", "Tecno Camon 19 / Camon 20", "Helio G85", "KLUDG4U1EA-B0C1", "128GB eMMC / UFS", "eMMC", "8GB Discrete LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_camon20pro", "Tecno", "Tecno Camon 20 Pro / Premier", "Helio G99 / Dimensity 8050", "KLUEG8UHDB-C2D1", "256GB UFS", "UFS", "8GB Discrete RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_pova4", "Tecno", "Tecno Pova 4 / Pova 5", "Helio G99", "KM8V8001JM-B813", "128GB uMCP", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),

        // itel
        PhoneModelIcEntry("itl_a60", "itel", "itel A60 / A70", "Unisoc T603 / SC9832E", "KMRH60014A-B614", "64GB eMCP", "eMCP", "2GB / 4GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("itl_s23", "itel", "itel S23 / P55", "Unisoc T606", "KM3V6001CM-B705", "128GB eMCP / UFS", "eMCP", "4GB / 8GB LPDDR4X (RAM Rs. 0 extra)"),

        // Xiaomi / Redmi / Poco
        PhoneModelIcEntry("red_9a", "Xiaomi / Redmi", "Redmi 9A / 9C / 10A", "Helio G25 / G35", "KMRX1000BM-B614", "32GB eMCP", "eMCP", "2GB / 3GB LPDDR3 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_10c", "Xiaomi / Redmi", "Redmi 10C / Redmi 12C", "Snapdragon 680 / Helio G85", "KLMCG8GE4A-A001", "64GB eMMC", "eMMC", "4GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_12", "Xiaomi / Redmi", "Redmi 12 4G / Redmi 13C", "Helio G88 / G85", "KLUDG4U1EA-B0C1", "128GB eMMC / UFS", "UFS", "4GB / 8GB CXMT/Micron RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_12_5g", "Xiaomi / Redmi", "Redmi 12 5G / Poco M6 Pro", "Snapdragon 4 Gen 2", "KM8V8001JM-B813", "128GB UFS 2.2 uMCP", "uMCP", "6GB / 8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_n10", "Xiaomi / Redmi", "Redmi Note 10 / Note 11", "Snapdragon 678 / 680", "KM8V8001JM-B813", "128GB uMCP (UFS 2.2)", "uMCP", "4GB / 6GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_n12", "Xiaomi / Redmi", "Redmi Note 12 / Note 13 4G", "Snapdragon 685", "KLUDG4U1EA-B0C1", "128GB UFS 2.2", "UFS", "6GB / 8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_n13pro", "Xiaomi / Redmi", "Redmi Note 13 Pro / Pro+", "Snapdragon 7s Gen 2 / Dim 7200", "KLUEG8UHDB-C2D1", "256GB UFS 2.2/3.1", "UFS", "8GB / 12GB LPDDR5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("poc_x3pro", "Xiaomi / Redmi", "Poco X3 Pro / F3", "Snapdragon 860 / 870", "KLUEG8UHDB-C2D1", "256GB UFS 3.1", "UFS", "6GB / 8GB LPDDR4X/5 (RAM Rs. 0 extra)"),

        // Samsung
        PhoneModelIcEntry("sam_a03", "Samsung", "Samsung Galaxy A03 / A04", "Unisoc T606 / Helio P35", "KMRH60014A-B614", "64GB eMCP", "eMCP", "3GB / 4GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_a12", "Samsung", "Samsung Galaxy A12 / A13", "Helio P35 / Exynos 850", "KLMCG8GE4A-A001", "64GB eMMC", "eMMC", "4GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_a14", "Samsung", "Samsung Galaxy A14 4G / 5G", "Helio G80 / Dimensity 700", "KM8V8001JM-B813", "128GB uMCP / UFS", "uMCP", "4GB / 6GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_a15", "Samsung", "Samsung Galaxy A15 / A24", "Helio G99", "KM8F9001JM-B813", "256GB uMCP / UFS 2.2", "uMCP", "6GB / 8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_a32", "Samsung", "Samsung Galaxy A32 / A52", "Helio G80 / Snapdragon 720G", "KM3V6001CM-B705", "128GB eMCP", "eMCP", "6GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_a54", "Samsung", "Samsung Galaxy A54 / A34 5G", "Exynos 1380 / Dim 1080", "KM8F9001JM-B813", "256GB uMCP / UFS 3.1", "uMCP", "8GB LPDDR4X/5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_s21fe", "Samsung", "Samsung Galaxy S21 FE / S22", "Exynos 2100 / SD 8 Gen 1", "KLUEG8UHDB-C2D1", "256GB UFS 3.1", "UFS", "8GB PoP LPDDR5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_s23u", "Samsung", "Samsung Galaxy S23 / S24 Ultra", "Snapdragon 8 Gen 2 / Gen 3", "KLUEG8UHDB-C2D1", "256GB UFS 4.0", "UFS", "12GB PoP LPDDR5X (RAM Rs. 0 extra)"),

        // Vivo
        PhoneModelIcEntry("viv_y15s", "Vivo", "Vivo Y15s / Y02 / Y16", "Helio P35", "KMRH60014A-B614", "64GB eMCP", "eMCP", "3GB / 4GB LPDDR3/4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("viv_y20", "Vivo", "Vivo Y20 / Y21 / Y22", "Snapdragon 460 / Helio G70", "KMDP6001AM-B425", "64GB eMCP", "eMCP", "4GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("viv_y35", "Vivo", "Vivo Y35 / Y36", "Snapdragon 680", "KM8V8001JM-B813", "128GB uMCP", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("viv_v27", "Vivo", "Vivo V27 / V29 / V30", "Dimensity 7200 / SD 778G", "KM8F9001JM-B813", "256GB uMCP / UFS 3.1", "uMCP", "8GB / 12GB RAM (RAM Rs. 0 extra)"),

        // Oppo
        PhoneModelIcEntry("opp_a16", "Oppo", "Oppo A16 / A17 / A18", "Helio G35 / G85", "KMRH60014A-B614", "64GB eMCP", "eMCP", "4GB LPDDR3/4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("opp_a57", "Oppo", "Oppo A57 / A58 / A78", "Helio G35 / G85 / SD 680", "KMDV6001DM-B620", "128GB eMCP", "eMCP", "4GB / 8GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("opp_reno8", "Oppo", "Oppo Reno 8 / Reno 10 / 11", "Dimensity 1300 / 7050", "KM8F9001JM-B813", "256GB uMCP / UFS 3.1", "uMCP", "8GB / 12GB LPDDR4X/5 (RAM Rs. 0 extra)"),

        // Realme
        PhoneModelIcEntry("rlm_c33", "Realme", "Realme C33 / C51 / C53", "Unisoc T612", "KLMCG8GE4A-A001", "64GB eMMC", "eMMC", "4GB / 6GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("rlm_c55", "Realme", "Realme C55 / C67", "Helio G88 / SD 685", "KLUDG4U1EA-B0C1", "128GB eMMC / UFS", "UFS", "6GB / 8GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("rlm_11pro", "Realme", "Realme 11 Pro / 12 Pro+", "Dimensity 7050 / SD 7s Gen 2", "KLUEG8UHDB-C2D1", "256GB UFS 3.1", "UFS", "8GB / 12GB RAM (RAM Rs. 0 extra)"),

        // Apple iPhone
        PhoneModelIcEntry("iph_11", "Apple iPhone", "iPhone X / XR / 11", "Apple A11 / A12 / A13", "SDMAL0128G", "128GB BGA-110 NVMe", "Apple NVMe", "3GB / 4GB On-SoC RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("iph_12_13", "Apple iPhone", "iPhone 12 / 13 Series", "Apple A14 / A15 Bionic", "K5A3RF5864", "128GB BGA-110 NAND", "Apple NVMe", "4GB / 6GB PoP RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("iph_14_15", "Apple iPhone", "iPhone 14 Pro / 15 Pro Max", "Apple A16 / A17 Pro", "AP-IP16-1TB-NVME", "1TB NVMe NAND", "Apple NVMe", "6GB / 8GB PoP LPDDR5 (RAM Rs. 0 extra)")
    )

    fun searchModels(brand: String, query: String): List<ResolvedPhoneIcModel> {
        val q = query.trim().lowercase()
        return models.filter { entry ->
            val matchBrand = brand == "All Brands" || entry.brand.equals(brand, ignoreCase = true)
            val matchQuery = q.isEmpty() ||
                entry.modelName.lowercase().contains(q) ||
                entry.brand.lowercase().contains(q) ||
                entry.cpuSoc.lowercase().contains(q) ||
                entry.storagePartNumber.lowercase().contains(q) ||
                entry.storageSpec.lowercase().contains(q)
            matchBrand && matchQuery
        }.map { entry ->
            val decoded = IcDecoderEngine.decode(entry.storagePartNumber)
            ResolvedPhoneIcModel(
                entry = entry,
                boardStorageValuePkr = decoded.scrapValuePkr
            )
        }
    }
}
