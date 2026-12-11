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
        "Apple iPhone",
        "Sharp Aquos"
    )

    val models: List<PhoneModelIcEntry> = listOf(
        // ==========================================
        // INFINIX (Pakistan High Volume 2021-2026)
        // ==========================================
        PhoneModelIcEntry("inf_smart7", "Infinix", "Infinix Smart 7 / Smart 8", "Unisoc SC9863A / T606", "KMRH60014A-B614", "64GB eMCP", "eMCP", "4GB RAM (Board priced by Storage only)"),
        PhoneModelIcEntry("inf_smart8pro", "Infinix", "Infinix Smart 8 Pro / Smart 9", "Helio G36 / G81", "KMWV6001DM-B620", "128GB eMCP", "eMCP", "4GB / 8GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_hot10", "Infinix", "Infinix Hot 10 / Hot 10 Play", "Helio G70 / G25", "KMRH60014A-B614", "64GB eMCP", "eMCP", "4GB LPDDR3/4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_hot11s", "Infinix", "Infinix Hot 11 / Hot 11s", "Helio G88", "KMDV6001DA-B620", "128GB eMCP", "eMCP", "4GB / 6GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_hot12", "Infinix", "Infinix Hot 12 / Hot 12i", "Helio G85 / A22", "KM3V6001CM-B705", "128GB eMCP", "eMCP", "6GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_hot30", "Infinix", "Infinix Hot 30 / Hot 30i", "Helio G88 / G37", "KM8V8001JM-B813", "128GB uMCP / UFS", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_hot40i", "Infinix", "Infinix Hot 40i / Hot 40", "Unisoc T606 / Helio G88", "BWCTAKJ21X128G", "128GB eMMC / UFS", "eMMC", "8GB Discrete RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_hot40pro", "Infinix", "Infinix Hot 40 Pro / Hot 50 Pro+", "Helio G99 / G100", "HBE09-2560BRAC", "256GB uMCP / UFS", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_hot50", "Infinix", "Infinix Hot 50 / Hot 50i", "Helio G100 / G81", "FEMDNN128G-C2E04", "128GB uMCP", "uMCP", "6GB / 8GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_note12", "Infinix", "Infinix Note 12 / Note 12 G96", "Helio G88 / G96", "KM8V8001JM-B813", "128GB uMCP", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_note30", "Infinix", "Infinix Note 30 / Note 40", "Helio G99 (MT6789)", "KLUEG8UHDB-C2D1", "256GB UFS 2.2/3.1", "UFS", "8GB Discrete LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_note40pro", "Infinix", "Infinix Note 40 Pro 4G / 5G", "Helio G99 Ult / Dim 7020", "KM8B9001JM-B813", "256GB uMCP", "uMCP", "8GB / 12GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_note30vip", "Infinix", "Infinix Note 30 VIP 5G", "Dimensity 8050", "BWMZ7XX256G", "256GB UFS 3.1", "UFS", "12GB Discrete LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_gt20pro", "Infinix", "Infinix GT 10 Pro / GT 20 Pro", "Dimensity 8050 / 8200 Ult", "KMJIA001CM-B515", "256GB uMCP5", "uMCP", "8GB / 12GB LPDDR5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_zero30", "Infinix", "Infinix Zero 30 / Zero 40 5G", "Dimensity 8020 / 8200 Ult", "KM8F9001JM-B813", "256GB uMCP / UFS 3.1", "uMCP", "12GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("inf_zero40_512", "Infinix", "Infinix Zero 40 5G (512GB Variant)", "Dimensity 8200 Ultimate", "BWMZ8XX512G", "512GB UFS 3.1", "UFS", "12GB LPDDR5 (RAM Rs. 0 extra)"),

        // ==========================================
        // TECNO
        // ==========================================
        PhoneModelIcEntry("tec_pop7", "Tecno", "Tecno Pop 7 / Pop 8", "Unisoc T606 / SC9863A", "KMRH60014A-B614", "64GB eMCP", "eMCP", "2GB / 4GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_pop9", "Tecno", "Tecno Pop 9 / Spark Go 1", "Unisoc T615 / G50", "BWCTASC21P64G", "64GB eMCP", "eMCP", "3GB / 4GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_spark8c", "Tecno", "Tecno Spark 8C / Spark Go 2023", "Unisoc T606 / Helio A22", "KMRH60014A-B614", "64GB eMCP", "eMCP", "3GB / 4GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_spark10", "Tecno", "Tecno Spark 10 / Spark 10C", "Helio G37 / Unisoc T606", "KMDV6001DM-B620", "128GB eMCP", "eMCP", "4GB / 8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_spark20", "Tecno", "Tecno Spark 20 / Spark 20C", "Helio G85 / G36", "KLUDG4U1EA-B0C1", "128GB eMMC / UFS", "UFS", "8GB CXMT CXDB6CCDM-MA RAM (RAM Rs. 0)"),
        PhoneModelIcEntry("tec_spark20pro", "Tecno", "Tecno Spark 20 Pro / Pro+", "Helio G99 Ultra", "KM8F9001JM-B813", "256GB uMCP / UFS 2.2", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_spark30pro", "Tecno", "Tecno Spark 30 / Spark 30 Pro", "Helio G91 / G100", "HBE09-2560BRAC", "256GB uMCP", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_camon19", "Tecno", "Tecno Camon 19 / Camon 20", "Helio G85", "KLUDG4U1EA-B0C1", "128GB eMMC / UFS", "eMMC", "8GB Discrete LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_camon20pro", "Tecno", "Tecno Camon 20 Pro / Premier", "Helio G99 / Dimensity 8050", "KLUEG8UHDB-C2D1", "256GB UFS", "UFS", "8GB Discrete RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_camon30", "Tecno", "Tecno Camon 30 / Camon 30S", "Helio G99 Ultimate / G100", "KM8B9001JM-B813", "256GB uMCP", "uMCP", "8GB / 12GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_camon30pre", "Tecno", "Tecno Camon 30 Premier 5G", "Dimensity 8200 Ultimate", "BWMZ8XX512G", "512GB UFS 3.1", "UFS", "12GB LPDDR5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_pova4", "Tecno", "Tecno Pova 4 / Pova 5", "Helio G99", "KM8V8001JM-B813", "128GB uMCP", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("tec_pova6", "Tecno", "Tecno Pova 6 / Pova 6 Pro 5G", "Helio G99 Ult / Dim 6080", "FEPQ25664-C2E08", "256GB uMCP", "uMCP", "8GB / 12GB RAM (RAM Rs. 0 extra)"),

        // ==========================================
        // ITEL
        // ==========================================
        PhoneModelIcEntry("itl_a60", "itel", "itel A60 / A70", "Unisoc T603 / SC9832E", "KMRH60014A-B614", "64GB eMCP", "eMCP", "2GB / 4GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("itl_a70_128", "itel", "itel A70 / A50 (128GB)", "Unisoc T603", "KMWV6001DM-B620", "128GB eMCP", "eMCP", "4GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("itl_s23", "itel", "itel S23 / P55", "Unisoc T606", "KM3V6001CM-B705", "128GB eMCP / UFS", "eMCP", "4GB / 8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("itl_s24", "itel", "itel S24 / S23+", "Helio G91 / T616", "FEMDNN128G-C2E04", "128GB uMCP", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("itl_rs4", "itel", "itel RS4 / P55+ (256GB)", "Helio G99 Ultimate", "HBE09-2560BRAC", "256GB uMCP", "uMCP", "8GB / 12GB RAM (RAM Rs. 0 extra)"),

        // ==========================================
        // XIAOMI / REDMI / POCO
        // ==========================================
        PhoneModelIcEntry("red_9a", "Xiaomi / Redmi", "Redmi 9A / 9C / 10A", "Helio G25 / G35", "KMRX1000BM-B614", "32GB eMCP", "eMCP", "2GB / 3GB LPDDR3 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_a3", "Xiaomi / Redmi", "Redmi A2 / Redmi A3", "Helio G36", "KMRH60014A-B614", "64GB eMCP", "eMCP", "3GB / 4GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_10c", "Xiaomi / Redmi", "Redmi 10C / Redmi 12C", "Snapdragon 680 / Helio G85", "KLMCG8GE4A-A001", "64GB eMMC", "eMMC", "4GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_12", "Xiaomi / Redmi", "Redmi 12 4G / Redmi 13C", "Helio G88 / G85", "KLUDG4U1EA-B0C1", "128GB eMMC / UFS", "UFS", "4GB / 8GB CXMT/Micron RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_14c", "Xiaomi / Redmi", "Redmi 13 4G / Redmi 14C", "Helio G91 Ult / G81 Ult", "KM8B9001JM-B813", "256GB uMCP", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_12_5g", "Xiaomi / Redmi", "Redmi 12 5G / Poco M6 Pro", "Snapdragon 4 Gen 2", "KM8V8001JM-B813", "128GB UFS 2.2 uMCP", "uMCP", "6GB / 8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_n10", "Xiaomi / Redmi", "Redmi Note 10 / Note 11", "Snapdragon 678 / 680", "KM8V8001JM-B813", "128GB uMCP (UFS 2.2)", "uMCP", "4GB / 6GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_n12", "Xiaomi / Redmi", "Redmi Note 12 / Note 13 4G", "Snapdragon 685", "KLUDG4U1EA-B0C1", "128GB UFS 2.2", "UFS", "6GB / 8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_n13_256", "Xiaomi / Redmi", "Redmi Note 13 4G / Note 14 (256GB)", "Snapdragon 685 / Helio G99", "YMUS9A4TB3A2C1", "256GB UFS 2.2/3.1", "UFS", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_n13pro", "Xiaomi / Redmi", "Redmi Note 13 Pro / Note 14 Pro", "SD 7s Gen 2 / Helio G100", "KLUEG8UHDB-C2D1", "256GB UFS 2.2/3.1", "UFS", "8GB / 12GB LPDDR5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("red_n13proplus", "Xiaomi / Redmi", "Redmi Note 13 Pro+ 5G (512GB)", "Dimensity 7200 Ultra", "H9RT2G88BCMPR", "512GB uMCP5", "uMCP", "12GB LPDDR5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("poc_x3pro", "Xiaomi / Redmi", "Poco X3 Pro / F3", "Snapdragon 860 / 870", "KLUEG8UHDB-C2D1", "256GB UFS 3.1", "UFS", "6GB / 8GB LPDDR4X/5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("poc_x6pro", "Xiaomi / Redmi", "Poco X6 Pro 5G / Poco X7 Pro", "Dimensity 8300 / 8400 Ult", "H9RT1G66ABMPR", "256GB uMCP5 (UFS 4.0 class)", "uMCP", "12GB LPDDR5X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("poc_f6", "Xiaomi / Redmi", "Poco F6 / Xiaomi 14T", "SD 8s Gen 3 / Dim 8300", "HN8T26DEHK", "512GB UFS 4.0", "UFS", "12GB LPDDR5X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("xia_14", "Xiaomi / Redmi", "Xiaomi 14 / 14 Ultra", "Snapdragon 8 Gen 3", "KLUFG8RHHD-B0G1", "512GB UFS 4.0", "UFS", "12GB / 16GB LPDDR5X (RAM Rs. 0 extra)"),

        // ==========================================
        // SAMSUNG GALAXY
        // ==========================================
        PhoneModelIcEntry("sam_a03", "Samsung", "Samsung Galaxy A03 / A04", "Unisoc T606 / Helio P35", "KMRH60014A-B614", "64GB eMCP", "eMCP", "3GB / 4GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_a05", "Samsung", "Samsung Galaxy A05 / A05s / A06", "Helio G85 / SD 680", "KMWV6001DM-B620", "128GB eMCP", "eMCP", "4GB / 6GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_a12", "Samsung", "Samsung Galaxy A12 / A13", "Helio P35 / Exynos 850", "KLMCG8GE4A-A001", "64GB eMMC", "eMMC", "4GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_a14", "Samsung", "Samsung Galaxy A14 4G / 5G", "Helio G80 / Dimensity 700", "KM8V8001JM-B813", "128GB uMCP / UFS", "uMCP", "4GB / 6GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_a15", "Samsung", "Samsung Galaxy A15 / A16 / A24", "Helio G99 / Dim 6100+", "KM8F9001JM-B813", "256GB uMCP / UFS 2.2", "uMCP", "6GB / 8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_a25", "Samsung", "Samsung Galaxy A25 / A35 5G", "Exynos 1280 / Exynos 1380", "KM8B9001JM-B813", "256GB uMCP", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_a32", "Samsung", "Samsung Galaxy A32 / A52", "Helio G80 / Snapdragon 720G", "KM3V6001CM-B705", "128GB eMCP", "eMCP", "6GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_a54", "Samsung", "Samsung Galaxy A54 / A34 5G", "Exynos 1380 / Dim 1080", "KM8F9001JM-B813", "256GB uMCP / UFS 3.1", "uMCP", "8GB LPDDR4X/5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_a55", "Samsung", "Samsung Galaxy A55 5G", "Exynos 1480 (S5E8845)", "KLUEG8UHGC-B0E1", "256GB UFS 3.1/4.0", "UFS", "8GB / 12GB LPDDR5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_s21fe", "Samsung", "Samsung Galaxy S21 FE / S22", "Exynos 2100 / SD 8 Gen 1", "KLUEG8UHDB-C2D1", "256GB UFS 3.1", "UFS", "8GB PoP LPDDR5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_s23u", "Samsung", "Samsung Galaxy S23 / S24 Ultra (256GB)", "SD 8 Gen 2 / Gen 3", "KLUEG8UHDB-C2D1", "256GB UFS 4.0", "UFS", "12GB PoP LPDDR5X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_s24u_512", "Samsung", "Samsung Galaxy S24 / S25 Ultra (512GB)", "SD 8 Gen 3 / 8 Elite", "KLUFG8RHHD-B0G1", "512GB UFS 4.0", "UFS", "12GB PoP LPDDR5X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("sam_s24u_1tb", "Samsung", "Samsung Galaxy S24 / S25 Ultra (1TB)", "SD 8 Gen 3 / 8 Elite", "KLUGG8UHGC-B0E1", "1TB UFS 4.0", "UFS", "12GB / 16GB LPDDR5X (RAM Rs. 0 extra)"),

        // ==========================================
        // VIVO
        // ==========================================
        PhoneModelIcEntry("viv_y15s", "Vivo", "Vivo Y15s / Y02 / Y03", "Helio P35 / G85", "KMRH60014A-B614", "64GB eMCP", "eMCP", "3GB / 4GB LPDDR3/4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("viv_y17s", "Vivo", "Vivo Y17s / Y18 / Y27", "Helio G85", "KMDV6001DA-B620", "128GB eMCP", "eMCP", "6GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("viv_y20", "Vivo", "Vivo Y20 / Y21 / Y22", "Snapdragon 460 / Helio G70", "KMDP6001AM-B425", "64GB eMCP", "eMCP", "4GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("viv_y28", "Vivo", "Vivo Y28 / Y36 / Y100", "Helio G85 / SD 685", "KLUEG8UHDB-C2D1", "256GB UFS 2.2", "UFS", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("viv_y35", "Vivo", "Vivo Y35 / Y36 (128GB)", "Snapdragon 680", "KM8V8001JM-B813", "128GB uMCP", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("viv_v27", "Vivo", "Vivo V27 / V29 5G", "Dimensity 7200 / SD 778G", "KM8F9001JM-B813", "256GB uMCP / UFS 3.1", "uMCP", "8GB / 12GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("viv_v30_v40", "Vivo", "Vivo V30 / V40 5G", "Snapdragon 7 Gen 3", "KMJIA001CM-B515", "256GB uMCP5", "uMCP", "12GB LPDDR5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("viv_x100", "Vivo", "Vivo X100 / X200 Pro", "Dimensity 9300 / 9400", "HN8T26DEHK", "512GB UFS 4.0", "UFS", "16GB LPDDR5X (RAM Rs. 0 extra)"),

        // ==========================================
        // OPPO
        // ==========================================
        PhoneModelIcEntry("opp_a16", "Oppo", "Oppo A16 / A17 / A18", "Helio G35 / G85", "KMRH60014A-B614", "64GB eMCP", "eMCP", "4GB LPDDR3/4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("opp_a38", "Oppo", "Oppo A38 / A3x (128GB)", "Helio G85 / SD 6s Gen 1", "KMWV6001DM-B620", "128GB eMCP", "eMCP", "4GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("opp_a57", "Oppo", "Oppo A57 / A58 / A78", "Helio G35 / G85 / SD 680", "KMDV6001DM-B620", "128GB eMCP", "eMCP", "4GB / 8GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("opp_a60", "Oppo", "Oppo A60 / A79 5G", "Snapdragon 680 / Dim 6020", "YMUS9A4TB3A2C1", "256GB UFS 2.2/3.1", "UFS", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("opp_reno8", "Oppo", "Oppo Reno 8 / Reno 10 / 11", "Dimensity 1300 / 7050", "KM8F9001JM-B813", "256GB uMCP / UFS 3.1", "uMCP", "8GB / 12GB LPDDR4X/5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("opp_reno12", "Oppo", "Oppo Reno 12 / Reno 12 Pro 5G", "Dimensity 7300 / 9200+", "HN8T26DEHK", "512GB UFS 3.1/4.0", "UFS", "12GB LPDDR5X (RAM Rs. 0 extra)"),

        // ==========================================
        // REALME
        // ==========================================
        PhoneModelIcEntry("rlm_c33", "Realme", "Realme C33 / C51 / C53", "Unisoc T612", "KLMCG8GE4A-A001", "64GB eMMC", "eMMC", "4GB / 6GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("rlm_c61", "Realme", "Realme C61 / Note 50 / Note 60", "Unisoc T612", "KMWV6001DM-B620", "128GB eMCP", "eMCP", "4GB / 6GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("rlm_c55", "Realme", "Realme C55 / C63 / C67", "Helio G88 / SD 685", "KLUDG4U1EA-B0C1", "128GB eMMC / UFS", "UFS", "6GB / 8GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("rlm_c65", "Realme", "Realme C65 / Realme 12 4G", "Helio G85 / SD 685", "FEPQ25664-C2E08", "256GB uMCP", "uMCP", "8GB LPDDR4X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("rlm_11pro", "Realme", "Realme 11 Pro / 12 Pro+", "Dimensity 7050 / SD 7s Gen 2", "KLUEG8UHDB-C2D1", "256GB UFS 3.1", "UFS", "8GB / 12GB RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("rlm_13plus", "Realme", "Realme 13+ 5G / GT 6", "Dimensity 7300 / SD 8s Gen 3", "H9RT2G88BCMPR", "512GB uMCP5", "uMCP", "12GB LPDDR5 (RAM Rs. 0 extra)"),

        // ==========================================
        // APPLE IPHONE
        // ==========================================
        PhoneModelIcEntry("iph_11", "Apple iPhone", "iPhone X / XR / 11", "Apple A11 / A12 / A13", "SDMAL0128G", "128GB BGA-110 NVMe", "Apple NVMe", "3GB / 4GB On-SoC RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("iph_12_13", "Apple iPhone", "iPhone 12 / 13 Series", "Apple A14 / A15 Bionic", "K5A3RF5864", "128GB BGA-110 NAND", "Apple NVMe", "4GB / 6GB PoP RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("iph_14_15", "Apple iPhone", "iPhone 14 Pro / 15 Series (256GB)", "Apple A16 / A17 Pro", "K6A4RF6912", "256GB BGA-315 NVMe", "Apple NVMe", "6GB / 8GB PoP LPDDR5 (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("iph_15pm_16", "Apple iPhone", "iPhone 15 Pro Max / 16 Pro (512GB)", "Apple A17 Pro / A18 Pro", "K6A5RF7924", "512GB BGA-315 NVMe", "Apple NVMe", "8GB PoP LPDDR5X (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("iph_16_1tb", "Apple iPhone", "iPhone 15 / 16 Pro Max (1TB)", "Apple A17 Pro / A18 Pro", "AP-IP16-1TB-NVME", "1TB NVMe NAND", "Apple NVMe", "8GB PoP LPDDR5X (RAM Rs. 0 extra)"),

        // ==========================================
        // SHARP AQUOS (Japanese Kit / Mandi R1-R3 & R5G)
        // ==========================================
        PhoneModelIcEntry("aqu_r1", "Sharp Aquos", "Aquos R1 / Aquos R (SH-03J / 605SH / R1)", "Snapdragon 835 (MSM8998)", "KLUCG4J1ED-B0C1", "64GB UFS 2.1 (R1)", "UFS", "4GB LPDDR4X RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("aqu_r2", "Sharp Aquos", "Aquos R2 (SH-03K / 706SH / SHV42 / R2)", "Snapdragon 845 (SDM845)", "KLUCG4J1ED-B0C1", "64GB UFS 2.1 (R2)", "UFS", "4GB LPDDR4X RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("aqu_r3", "Sharp Aquos", "Aquos R3 (SH-04L / 808SH / SHV44 / R3)", "Snapdragon 855 (SM8150)", "THGAF8T0T43BAIR", "128GB UFS 2.1 (R3)", "UFS", "6GB LPDDR4X RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("aqu_r5g", "Sharp Aquos", "Aquos R5G (SHG01 / SH-51A / 908SH / au)", "Snapdragon 865 (SM8250)", "THGJFCT1T44BAIR", "256GB UFS 3.0 (Kioxia M-CT14C)", "UFS", "12GB K3LK4K40BM-BGCN LPDDR5 PoP (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("aqu_r6", "Sharp Aquos", "Aquos R6 (SH-51B / A101SH)", "Snapdragon 888 (SM8350)", "THGAF8T0T43BAIR", "128GB UFS 3.1", "UFS", "12GB LPDDR5 RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("aqu_r7", "Sharp Aquos", "Aquos R7 (SH-52C / A202SH)", "Snapdragon 8 Gen 1 (SM8450)", "THGJFCT1T44BAIR", "256GB UFS 3.1", "UFS", "12GB LPDDR5 RAM (RAM Rs. 0 extra)"),
        PhoneModelIcEntry("aqu_r8", "Sharp Aquos", "Aquos R8 / R8 Pro (SH-52D / SH-51D)", "Snapdragon 8 Gen 2 (SM8550)", "KLUEG8UHDB-C2D1", "256GB UFS 4.0", "UFS", "8GB / 12GB LPDDR5X (RAM Rs. 0 extra)")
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
