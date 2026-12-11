package com.example.data.repository

import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapRateItem
import kotlin.math.roundToInt

object MandiRateCatalog {

    private fun item(
        id: String,
        name: String,
        urduName: String,
        category: ScrapCategory,
        pricePkr: Double,
        unit: String,
        changePkr: Double,
        grade: String,
        description: String,
        isFeatured: Boolean = false,
        isHotDemand: Boolean = false,
        lowRangePkr: Double? = null,
        highRangePkr: Double? = null
    ): ScrapRateItem {
        val computedLow = lowRangePkr ?: (pricePkr * 0.94).roundToInt().toDouble().coerceAtLeast(1.0)
        val computedHigh = highRangePkr ?: (pricePkr * 1.06).roundToInt().toDouble()
        return ScrapRateItem(
            id = id,
            name = name,
            urduName = urduName,
            category = category,
            pricePkr = pricePkr,
            unit = unit,
            changePkr = changePkr,
            lowRangePkr = computedLow,
            highRangePkr = computedHigh,
            purityOrGrade = grade,
            description = description,
            isFeatured = isFeatured,
            isHotDemand = isHotDemand
        )
    }

    val officialRates: List<ScrapRateItem> = listOf(
        // ============================================================
        // 1. Mobile Motherboards & ICs (EMCPs / 2ic / 3ic / Numbering / Series)
        // ============================================================
        item(
            id = "rate_emcp_128g",
            name = "128GB EMCP",
            urduName = "128 جی بی ای ایم سی پی (موبائل مدر بورڈ)",
            category = ScrapCategory.MOBILES,
            pricePkr = 5700.0,
            unit = "Piece",
            changePkr = 100.0,
            grade = "EMCPs, mobile motherboards",
            description = "128GB EMCP mobile motherboards & memory scrap.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_emcp_64g",
            name = "64GB EMCP",
            urduName = "64 جی بی ای ایم سی پی (موبائل مدر بورڈ)",
            category = ScrapCategory.MOBILES,
            pricePkr = 4700.0,
            unit = "Piece",
            changePkr = 150.0,
            grade = "EMCPs, mobile motherboards",
            description = "64GB EMCP mobile motherboards & memory scrap.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_emcp_4g",
            name = "4GB EMCP",
            urduName = "4 جی بی ای ایم سی پی (موبائل مدر بورڈ)",
            category = ScrapCategory.MOBILES,
            pricePkr = 200.0,
            unit = "Piece",
            changePkr = 20.0,
            grade = "EMCPs, mobile motherboards",
            description = "4GB EMCP mobile motherboards & memory scrap."
        ),
        item(
            id = "rate_emcp_8g",
            name = "8GB EMCP",
            urduName = "8 جی بی ای ایم سی پی (موبائل مدر بورڈ)",
            category = ScrapCategory.MOBILES,
            pricePkr = 280.0,
            unit = "Piece",
            changePkr = -20.0,
            grade = "EMCPs, mobile motherboards",
            description = "8GB EMCP mobile motherboards & memory scrap."
        ),
        item(
            id = "rate_emcp_16g",
            name = "16GB EMCP",
            urduName = "16 جی بی ای ایم سی پی (موبائل مدر بورڈ)",
            category = ScrapCategory.MOBILES,
            pricePkr = 500.0,
            unit = "Piece",
            changePkr = 100.0,
            grade = "EMCPs, mobile motherboards",
            description = "16GB EMCP mobile motherboards & memory scrap."
        ),
        item(
            id = "rate_emcp_32g",
            name = "32GB EMCP",
            urduName = "32 جی بی ای ایم سی پی (موبائل مدر بورڈ)",
            category = ScrapCategory.MOBILES,
            pricePkr = 1350.0,
            unit = "Piece",
            changePkr = 250.0,
            grade = "EMCPs, mobile motherboards",
            description = "32GB EMCP mobile motherboards & memory scrap.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_emcp_256g",
            name = "256GB EMCP",
            urduName = "256 جی بی ای ایم سی پی (موبائل مدر بورڈ)",
            category = ScrapCategory.MOBILES,
            pricePkr = 6400.0,
            unit = "Piece",
            changePkr = 200.0,
            grade = "EMCPs, mobile motherboards",
            description = "256GB EMCP mobile motherboards & memory scrap.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_emcp_512g",
            name = "512GB (EMCPs)",
            urduName = "512 جی بی ای ایم سی پی",
            category = ScrapCategory.MOBILES,
            pricePkr = 7000.0,
            unit = "Piece",
            changePkr = 0.0,
            grade = "EMCPs",
            description = "512GB EMCP flagship memory & motherboard scrap.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_3ic_128g",
            name = "128GB 3ic LPDDR",
            urduName = "128 جی بی 3 آئی سی ایل پی ڈی ڈی آر",
            category = ScrapCategory.MOBILES,
            pricePkr = 3500.0,
            unit = "Piece",
            changePkr = 250.0,
            grade = "3ic emmc, mobile motherboards",
            description = "128GB 3ic LPDDR / eMMC mobile motherboard scrap.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_3ic_64g",
            name = "64GB 3ic LPDDR",
            urduName = "64 جی بی 3 آئی سی ایل پی ڈی ڈی آر",
            category = ScrapCategory.MOBILES,
            pricePkr = 2250.0,
            unit = "Piece",
            changePkr = 100.0,
            grade = "3ic emmc, mobile motherboards",
            description = "64GB 3ic LPDDR / eMMC mobile motherboard scrap.",
            isFeatured = true
        ),
        item(
            id = "rate_3ic_256g",
            name = "256GB 3ic LPDDR",
            urduName = "256 جی بی 3 آئی سی ایل پی ڈی ڈی آر",
            category = ScrapCategory.MOBILES,
            pricePkr = 4600.0,
            unit = "Piece",
            changePkr = 200.0,
            grade = "3ic emmc, mobile motherboards",
            description = "256GB 3ic LPDDR / eMMC mobile motherboard scrap.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_3ic_32g",
            name = "32GB 3ic LDDR",
            urduName = "32 جی بی 3 آئی سی ایل ڈی ڈی آر",
            category = ScrapCategory.MOBILES,
            pricePkr = 1200.0,
            unit = "Piece",
            changePkr = 100.0,
            grade = "3ic emmc, mobile motherboards",
            description = "32GB 3ic LDDR / eMMC mobile motherboard scrap."
        ),
        item(
            id = "rate_3ic_16g",
            name = "16GB 3ic LPDDR",
            urduName = "16 جی بی 3 آئی سی ایل پی ڈی ڈی آر",
            category = ScrapCategory.MOBILES,
            pricePkr = 300.0,
            unit = "Piece",
            changePkr = -300.0,
            grade = "3ic emmc, mobile motherboards",
            description = "16GB 3ic LPDDR / eMMC mobile motherboard scrap."
        ),
        item(
            id = "rate_2ic_128g",
            name = "128GB 2ic",
            urduName = "128 جی بی 2 آئی سی (ای ایم ایم سی)",
            category = ScrapCategory.MOBILES,
            pricePkr = 2100.0,
            unit = "Piece",
            changePkr = -100.0,
            grade = "2ic EMMC, mobile motherboards",
            description = "128GB 2ic EMMC mobile motherboard scrap.",
            isFeatured = true
        ),
        item(
            id = "rate_2ic_64g",
            name = "64GB 2ic",
            urduName = "64 جی بی 2 آئی سی (ای ایم ایم سی)",
            category = ScrapCategory.MOBILES,
            pricePkr = 1250.0,
            unit = "Piece",
            changePkr = 150.0,
            grade = "2ic EMMC, mobile motherboards",
            description = "64GB 2ic EMMC mobile motherboard scrap."
        ),
        item(
            id = "rate_2ic_32g",
            name = "32GB 2ic",
            urduName = "32 جی بی 2 آئی سی (ای ایم ایم سی)",
            category = ScrapCategory.MOBILES,
            pricePkr = 600.0,
            unit = "Piece",
            changePkr = 50.0,
            grade = "2ic EMMC, mobile motherboards",
            description = "32GB 2ic EMMC mobile motherboard scrap."
        ),
        item(
            id = "rate_2ic_256g",
            name = "256GB 2ic",
            urduName = "256 جی بی 2 آئی سی (ای ایم ایم سی)",
            category = ScrapCategory.MOBILES,
            pricePkr = 3700.0,
            unit = "Piece",
            changePkr = 100.0,
            grade = "2ic EMMC, mobile motherboards",
            description = "256GB 2ic EMMC mobile motherboard scrap.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_2ic_16g",
            name = "16GB 2ic",
            urduName = "16 جی بی 2 آئی سی (ای ایم ایم سی)",
            category = ScrapCategory.MOBILES,
            pricePkr = 300.0,
            unit = "Piece",
            changePkr = -50.0,
            grade = "2ic EMMC, mobile motherboards",
            description = "16GB 2ic EMMC mobile motherboard scrap."
        ),
        item(
            id = "rate_nokia_pc",
            name = "Nokia",
            urduName = "نوکیا بورڈ (فی دانہ)",
            category = ScrapCategory.MOBILES,
            pricePkr = 400.0,
            unit = "Piece",
            changePkr = -20.0,
            grade = "Nokia",
            description = "Original Nokia mobile board scrap per piece."
        ),
        item(
            id = "rate_china_nokia",
            name = "China Nokia",
            urduName = "چائنا نوکیا بورڈ (فی دانہ)",
            category = ScrapCategory.MOBILES,
            pricePkr = 80.0,
            unit = "Piece",
            changePkr = 5.0,
            grade = "China",
            description = "China Nokia keypad mobile board scrap per piece."
        ),
        item(
            id = "rate_nokia_kg",
            name = "Nokia in KG",
            urduName = "نوکیا بورڈ لاٹ (فی کلو)",
            category = ScrapCategory.MOBILES,
            pricePkr = 25500.0,
            unit = "KG",
            changePkr = -500.0,
            grade = "Nokia",
            description = "Clean sorted Nokia mobile boards by kilogram.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_iphone",
            name = "iPHONE",
            urduName = "آئی فون مدر بورڈ (فی دانہ)",
            category = ScrapCategory.MOBILES,
            pricePkr = 650.0,
            unit = "Piece",
            changePkr = 50.0,
            grade = "mobile motherboards, Iphone",
            description = "iPhone scrap motherboard per piece.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_num_6531e",
            name = "6531E",
            urduName = "نمبرنگ 6531E بورڈ",
            category = ScrapCategory.MOBILES,
            pricePkr = 185.0,
            unit = "Piece",
            changePkr = 5.0,
            grade = "Numbering",
            description = "6531E numbering keypad mobile board."
        ),
        item(
            id = "rate_num_6533g",
            name = "6533G",
            urduName = "نمبرنگ 6533G بورڈ",
            category = ScrapCategory.MOBILES,
            pricePkr = 100.0,
            unit = "Piece",
            changePkr = 0.0,
            grade = "Numbering",
            description = "6533G numbering keypad mobile board."
        ),
        item(
            id = "rate_num_6260",
            name = "6260 Rda",
            urduName = "نمبرنگ 6260 آر ڈی اے بورڈ",
            category = ScrapCategory.MOBILES,
            pricePkr = 80.0,
            unit = "Piece",
            changePkr = 0.0,
            grade = "Numbering",
            description = "6260 Rda numbering keypad mobile board."
        ),
        item(
            id = "rate_num_6261",
            name = "6261",
            urduName = "نمبرنگ 6261 بورڈ",
            category = ScrapCategory.MOBILES,
            pricePkr = 170.0,
            unit = "Piece",
            changePkr = 10.0,
            grade = "Numbering",
            description = "6261 numbering keypad mobile board."
        ),
        item(
            id = "rate_h_6h",
            name = "6H",
            urduName = "6 ایچ سیریز مدر بورڈ",
            category = ScrapCategory.MOBILES,
            pricePkr = 600.0,
            unit = "Piece",
            changePkr = -200.0,
            grade = "mobile motherboards, H series",
            description = "6H series mobile motherboard scrap."
        ),
        item(
            id = "rate_h_7h",
            name = "7H",
            urduName = "7 ایچ سیریز مدر بورڈ",
            category = ScrapCategory.MOBILES,
            pricePkr = 1000.0,
            unit = "Piece",
            changePkr = -100.0,
            grade = "mobile motherboards, H series",
            description = "7H series mobile motherboard scrap."
        ),
        item(
            id = "rate_note_5",
            name = "Note 5",
            urduName = "نوٹ 5 سیریز مدر بورڈ",
            category = ScrapCategory.MOBILES,
            pricePkr = 800.0,
            unit = "Piece",
            changePkr = -200.0,
            grade = "mobile motherboards, Note Series",
            description = "Note 5 series mobile motherboard scrap."
        ),
        item(
            id = "rate_note_8",
            name = "Note 8",
            urduName = "نوٹ 8 سیریز مدر بورڈ",
            category = ScrapCategory.MOBILES,
            pricePkr = 1300.0,
            unit = "Piece",
            changePkr = -200.0,
            grade = "mobile motherboards, Note Series",
            description = "Note 8 series mobile motherboard scrap."
        ),
        item(
            id = "rate_note_9",
            name = "Note 9",
            urduName = "نوٹ 9 سیریز مدر بورڈ",
            category = ScrapCategory.MOBILES,
            pricePkr = 1350.0,
            unit = "Piece",
            changePkr = -300.0,
            grade = "mobile motherboards, Note Series",
            description = "Note 9 series mobile motherboard scrap."
        ),
        item(
            id = "rate_note_10",
            name = "Note 10",
            urduName = "نوٹ 10 سیریز مدر بورڈ",
            category = ScrapCategory.MOBILES,
            pricePkr = 1800.0,
            unit = "Piece",
            changePkr = -100.0,
            grade = "mobile motherboards, Note Series",
            description = "Note 10 series mobile motherboard scrap.",
            isFeatured = true
        ),
        item(
            id = "rate_r_series",
            name = "R series",
            urduName = "آر 1 / آر سیریز (Aquos R1) مدر بورڈ",
            category = ScrapCategory.MOBILES,
            pricePkr = 300.0,
            unit = "Piece",
            changePkr = -250.0,
            grade = "mobile motherboards, R series",
            description = "R1 / R series (Sharp Aquos R / SH-03J 64GB) mobile motherboard scrap."
        ),
        item(
            id = "rate_r2",
            name = "R2",
            urduName = "آر 2 سیریز (Aquos R2) مدر بورڈ",
            category = ScrapCategory.MOBILES,
            pricePkr = 1300.0,
            unit = "Piece",
            changePkr = -250.0,
            grade = "mobile motherboards, R series",
            description = "R2 (Sharp Aquos R2 / SH-03K 64GB UFS) mobile motherboard scrap."
        ),
        item(
            id = "rate_r3",
            name = "R3",
            urduName = "آر 3 سیریز (Aquos R3) مدر بورڈ",
            category = ScrapCategory.MOBILES,
            pricePkr = 1700.0,
            unit = "Piece",
            changePkr = -400.0,
            grade = "mobile motherboards, R series",
            description = "R3 (Sharp Aquos R3 / SH-04L 128GB UFS) mobile motherboard scrap."
        ),

        // ============================================================
        // 2. Mobile Scrap, Cameras & Batteries
        // ============================================================
        item(
            id = "rate_mob_panel",
            name = "Mobile panel",
            urduName = "موبائل پینل سکریپ (فی کلو)",
            category = ScrapCategory.LCD_PANELS,
            pricePkr = 400.0,
            unit = "KG",
            changePkr = -50.0,
            grade = "mobile scrap",
            description = "Sorted mobile panel scrap per kilogram."
        ),
        item(
            id = "rate_mob_lcd",
            name = "Mobile LCD",
            urduName = "موبائل ایل سی ڈی سکریپ (فی کلو)",
            category = ScrapCategory.LCD_PANELS,
            pricePkr = 750.0,
            unit = "KG",
            changePkr = -50.0,
            grade = "mobile scrap",
            description = "Mobile LCD scrap per kilogram.",
            isFeatured = true
        ),
        item(
            id = "rate_cam_android",
            name = "Android Camera",
            urduName = "اینڈرائڈ موبائل کیمرہ سکریپ (فی کلو)",
            category = ScrapCategory.MOBILES,
            pricePkr = 20000.0,
            unit = "KG",
            changePkr = 0.0,
            grade = "Mobile Scrap Camera",
            description = "Sorted Android mobile scrap cameras per kilogram.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_cam_keypad",
            name = "Keypad Camera",
            urduName = "کی پیڈ موبائل کیمرہ سکریپ (فی کلو)",
            category = ScrapCategory.MOBILES,
            pricePkr = 45000.0,
            unit = "KG",
            changePkr = 0.0,
            grade = "Mobile Scrap Camera",
            description = "High gold-yield keypad mobile cameras per kilogram.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_bat_keypad",
            name = "Keypad Battery",
            urduName = "کی پیڈ موبائل بیٹری (فی کلو)",
            category = ScrapCategory.POWER_METALS,
            pricePkr = 200.0,
            unit = "KG",
            changePkr = -50.0,
            grade = "Battery",
            description = "Dead keypad phone batteries per kilogram."
        ),
        item(
            id = "rate_bat_android",
            name = "Android Mobile Battery",
            urduName = "اینڈرائڈ موبائل بیٹری (فی کلو)",
            category = ScrapCategory.POWER_METALS,
            pricePkr = 400.0,
            unit = "KG",
            changePkr = -300.0,
            grade = "Battery",
            description = "Dry dead Android mobile batteries per kilogram."
        ),
        item(
            id = "rate_bat_cell",
            name = "Cell",
            urduName = "سیل بیٹری سکریپ (فی کلو)",
            category = ScrapCategory.POWER_METALS,
            pricePkr = 150.0,
            unit = "KG",
            changePkr = 0.0,
            grade = "Battery",
            description = "Battery cell scrap per kilogram."
        ),

        // ============================================================
        // 3. Computer & Laptop Scrap
        // ============================================================
        item(
            id = "rate_comp_laptop_green",
            name = "Laptop Green IC",
            urduName = "لیپ ٹاپ گرین آئی سی والا بورڈ (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 9000.0,
            unit = "KG",
            changePkr = -500.0,
            grade = "Computer Scrap",
            description = "Laptop boards with Green IC intact per kilogram.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_comp_laptop_nogreen",
            name = "Laptop Without Green IC",
            urduName = "لیپ ٹاپ بغیر گرین آئی سی (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 3000.0,
            unit = "KG",
            changePkr = -500.0,
            grade = "Computer Scrap",
            description = "Laptop boards without Green IC per kilogram."
        ),
        item(
            id = "rate_comp_vga_cdrom",
            name = "VGA Card + CDROOM Card",
            urduName = "وی جی اے کارڈ + سی ڈی روم کارڈ (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 5000.0,
            unit = "KG",
            changePkr = -1000.0,
            grade = "Computer Scrap",
            description = "VGA graphics cards & CD-ROM cards per kilogram."
        ),
        item(
            id = "rate_comp_pati_kaf",
            name = "Panel Pati Kaf wali",
            urduName = "پینل پتی کف والی (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 6500.0,
            unit = "KG",
            changePkr = -300.0,
            grade = "Computer Scrap",
            description = "Panel Pati Kaf wali PCB strips per kilogram."
        ),
        item(
            id = "rate_comp_pati_bigger",
            name = "Panel Pati bigger Kaf",
            urduName = "پینل پتی بڑا کف (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 5500.0,
            unit = "KG",
            changePkr = -500.0,
            grade = "Computer Scrap",
            description = "Panel Pati bigger Kaf strips per kilogram."
        ),
        item(
            id = "rate_comp_charger",
            name = "Mobile Scrap Charger Adapter",
            urduName = "موبائل چارجر اڈاپٹر سکریپ (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 180.0,
            unit = "KG",
            changePkr = -10.0,
            grade = "Computer Scrap",
            description = "Mobile scrap charger & adapter boards per kilogram."
        ),
        item(
            id = "rate_comp_p4",
            name = "P4 Bord",
            urduName = "پی 4 کمپیوٹر بورڈ (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 2900.0,
            unit = "KG",
            changePkr = -100.0,
            grade = "Computer Scrap",
            description = "Pentium 4 computer motherboard scrap per kilogram."
        ),
        item(
            id = "rate_comp_p3",
            name = "P3 Mix",
            urduName = "پی 3 مکس کمپیوٹر بورڈ (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 3700.0,
            unit = "KG",
            changePkr = -100.0,
            grade = "Computer Scrap",
            description = "P3 mix computer motherboard scrap per kilogram."
        ),
        item(
            id = "rate_comp_p2",
            name = "P2",
            urduName = "پی 2 کمپیوٹر بورڈ (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 6000.0,
            unit = "KG",
            changePkr = 0.0,
            grade = "Computer Scrap",
            description = "Pentium 2 computer motherboard scrap per kilogram.",
            isFeatured = true
        ),
        item(
            id = "rate_comp_hardisk",
            name = "Hardisk",
            urduName = "ہارڈ ڈسک سکریپ (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 1150.0,
            unit = "KG",
            changePkr = -50.0,
            grade = "Computer Scrap",
            description = "Dead hard disk scrap per kilogram."
        ),
        item(
            id = "rate_comp_psu_tarwali",
            name = "Power Supply Tarwali",
            urduName = "پاور سپلائی تار والی (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 600.0,
            unit = "KG",
            changePkr = 20.0,
            grade = "Computer Scrap",
            description = "Power supply with wires (Tarwali) per kilogram."
        ),
        item(
            id = "rate_comp_londi_supply",
            name = "Londi Supply",
            urduName = "لونڈی سپلائی بغیر تار (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 420.0,
            unit = "KG",
            changePkr = 0.0,
            grade = "Computer Scrap",
            description = "Londi power supply without wire harness per kilogram."
        ),
        item(
            id = "rate_comp_green_supply",
            name = "Green Supply",
            urduName = "گرین سپلائی (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 700.0,
            unit = "KG",
            changePkr = -50.0,
            grade = "Computer Scrap",
            description = "Green PCB power supply scrap per kilogram."
        ),
        item(
            id = "rate_comp_sata_cdrom",
            name = "Sata CDROOM.",
            urduName = "ساٹا سی ڈی روم (فی دانہ)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 200.0,
            unit = "Piece",
            changePkr = 0.0,
            grade = "Computer Scrap",
            description = "SATA CD-ROM drive scrap per piece."
        ),
        item(
            id = "rate_comp_id_room",
            name = "ID Room",
            urduName = "آئی ڈی روم ڈرائیو (فی دانہ)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 350.0,
            unit = "Piece",
            changePkr = 0.0,
            grade = "Computer Scrap",
            description = "ID / IDE CD-ROM drive scrap per piece."
        ),
        item(
            id = "rate_comp_golden_ram",
            name = "Golden Ram",
            urduName = "گولڈن ریم (فی دانہ)",
            category = ScrapCategory.RAM,
            pricePkr = 400.0,
            unit = "Piece",
            changePkr = -50.0,
            grade = "Computer Scrap",
            description = "Golden RAM stick scrap per piece.",
            isFeatured = true
        ),
        item(
            id = "rate_comp_plan_ram",
            name = "Plan Ram",
            urduName = "پلین ریم (فی دانہ)",
            category = ScrapCategory.RAM,
            pricePkr = 200.0,
            unit = "Piece",
            changePkr = -50.0,
            grade = "Computer Scrap",
            description = "Plain RAM stick scrap per piece."
        ),
        item(
            id = "rate_comp_lcd",
            name = "Computer LCD",
            urduName = "کمپیوٹر ایل سی ڈی (فی کلو)",
            category = ScrapCategory.LCD_PANELS,
            pricePkr = 220.0,
            unit = "KG",
            changePkr = -10.0,
            grade = "Computer Scrap",
            description = "Scrap computer LCD screen per kilogram."
        ),
        item(
            id = "rate_comp_panel",
            name = "Computer Panel",
            urduName = "کمپیوٹر پینل (فی کلو)",
            category = ScrapCategory.LCD_PANELS,
            pricePkr = 250.0,
            unit = "KG",
            changePkr = -20.0,
            grade = "Computer Scrap",
            description = "Scrap computer display panel per kilogram."
        ),
        item(
            id = "rate_comp_lcdcard",
            name = "LcdCard",
            urduName = "ایل سی ڈی کارڈ (فی کلو)",
            category = ScrapCategory.LCD_PANELS,
            pricePkr = 1850.0,
            unit = "KG",
            changePkr = -50.0,
            grade = "Computer Scrap",
            description = "LCD controller circuit cards per kilogram."
        ),
        item(
            id = "rate_comp_dvdcard",
            name = "Dvdcard",
            urduName = "ڈی وی ڈی کارڈ (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 3300.0,
            unit = "KG",
            changePkr = -200.0,
            grade = "Computer Scrap",
            description = "DVD controller circuit cards per kilogram."
        ),
        item(
            id = "rate_comp_salalight",
            name = "Salalight Sheet",
            urduName = "سالالائٹ شیٹ (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 220.0,
            unit = "KG",
            changePkr = 0.0,
            grade = "Computer Scrap",
            description = "Salalight PCB sheet scrap per kilogram."
        ),
        item(
            id = "rate_comp_paka_circuit",
            name = "Paka Circuit",
            urduName = "پکا سرکٹ بورڈ (فی کلو)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 1200.0,
            unit = "KG",
            changePkr = -50.0,
            grade = "Computer Scrap",
            description = "Paka circuit PCB scrap per kilogram."
        ),

        // ============================================================
        // 4. DDR4 RAMs, SSDs & Complete PCs
        // ============================================================
        item(
            id = "rate_pc4_4g",
            name = "PC4 4GB",
            urduName = "ڈی ڈی آر 4 ریم 4 جی بی (فی دانہ)",
            category = ScrapCategory.RAM,
            pricePkr = 1000.0,
            unit = "Piece",
            changePkr = -200.0,
            grade = "DDR4 Scrap Rams",
            description = "PC4 DDR4 4GB scrap RAM per piece."
        ),
        item(
            id = "rate_pc4_8g",
            name = "PC4 8GB",
            urduName = "ڈی ڈی آر 4 ریم 8 جی بی (فی دانہ)",
            category = ScrapCategory.RAM,
            pricePkr = 2000.0,
            unit = "Piece",
            changePkr = -500.0,
            grade = "DDR4 Scrap Rams",
            description = "PC4 DDR4 8GB scrap RAM per piece.",
            isFeatured = true
        ),
        item(
            id = "rate_pc4_16g",
            name = "PC4 16GB",
            urduName = "ڈی ڈی آر 4 ریم 16 جی بی (فی دانہ)",
            category = ScrapCategory.RAM,
            pricePkr = 3500.0,
            unit = "Piece",
            changePkr = -1000.0,
            grade = "DDR4 Scrap Rams",
            description = "PC4 DDR4 16GB scrap RAM per piece.",
            isFeatured = true
        ),
        item(
            id = "rate_ssd_128g",
            name = "SSD 128GB",
            urduName = "ایس ایس ڈی 128 جی بی (فی دانہ)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 800.0,
            unit = "Piece",
            changePkr = -100.0,
            grade = "SSD/M'2",
            description = "128GB SSD / M.2 drive scrap per piece."
        ),
        item(
            id = "rate_ssd_256g",
            name = "SSD 256GB",
            urduName = "ایس ایس ڈی 256 جی بی (فی دانہ)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 1800.0,
            unit = "Piece",
            changePkr = -500.0,
            grade = "SSD/M'2",
            description = "256GB SSD / M.2 drive scrap per piece."
        ),
        item(
            id = "rate_ssd_512g",
            name = "SSD 512GB",
            urduName = "ایس ایس ڈی 512 جی بی (فی دانہ)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 3000.0,
            unit = "Piece",
            changePkr = -500.0,
            grade = "SSD/M'2",
            description = "512GB SSD / M.2 drive scrap per piece.",
            isFeatured = true
        ),
        item(
            id = "rate_ssd_1tb",
            name = "SSD 1TB",
            urduName = "ایس ایس ڈی 1 ٹی بی (فی دانہ)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 5000.0,
            unit = "Piece",
            changePkr = -2000.0,
            grade = "SSD/M'2",
            description = "1TB SSD / M.2 drive scrap per piece.",
            isFeatured = true
        ),
        item(
            id = "rate_ssd_2tb",
            name = "SSD 2TB",
            urduName = "ایس ایس ڈی 2 ٹی بی (فی دانہ)",
            category = ScrapCategory.LAPTOPS,
            pricePkr = 10000.0,
            unit = "Piece",
            changePkr = -4000.0,
            grade = "SSD/M'2",
            description = "2TB SSD / M.2 drive scrap per piece.",
            isFeatured = true,
            isHotDemand = true
        ),
        item(
            id = "rate_pc_iseries",
            name = "Complete Cpu Iseries",
            urduName = "مکمل آئی سیریز سی پی یو سسٹم (فی دانہ)",
            category = ScrapCategory.CPU,
            pricePkr = 3500.0,
            unit = "Piece",
            changePkr = 0.0,
            grade = "Complete PC",
            description = "Complete Core i-Series desktop CPU unit per piece."
        ),
        item(
            id = "rate_pc_c2d",
            name = "Complete Cpu Core to du",
            urduName = "مکمل کور ٹو ڈو سی پی یو سسٹم (فی دانہ)",
            category = ScrapCategory.CPU,
            pricePkr = 4500.0,
            unit = "Piece",
            changePkr = 0.0,
            grade = "Complete PC",
            description = "Complete Core 2 Duo desktop CPU unit per piece."
        ),

        // ============================================================
        // 5. Other Scrap, ICs & Gold
        // ============================================================
        item(
            id = "rate_other_ppr",
            name = "PPR Pipe",
            urduName = "پی پی آر گرین پائپ سکریپ (فی کلو)",
            category = ScrapCategory.POWER_METALS,
            pricePkr = 240.0,
            unit = "KG",
            changePkr = 0.0,
            grade = "PPR Green Pipes",
            description = "PPR green pipe scrap per kilogram."
        ),
        item(
            id = "rate_other_xray",
            name = "XRayScrap",
            urduName = "ایکس رے فلم سکریپ (فی کلو)",
            category = ScrapCategory.POWER_METALS,
            pricePkr = 1200.0,
            unit = "KG",
            changePkr = -300.0,
            grade = "XRayScrap",
            description = "X-Ray film scrap per kilogram."
        ),
        item(
            id = "rate_other_gold",
            name = "Gold per Tola",
            urduName = "سونا فی تولہ ریٹ",
            category = ScrapCategory.POWER_METALS,
            pricePkr = 400000.0,
            unit = "Piece",
            changePkr = -20000.0,
            grade = "Gold",
            description = "Gold per Tola rate (daily drop -20,000 / -30,000 PKR).",
            isFeatured = true,
            isHotDemand = true,
            lowRangePkr = 390000.0,
            highRangePkr = 430000.0
        ),
        item(
            id = "rate_other_kachi_mal",
            name = "Kachi kit Malwali",
            urduName = "کچی کٹ مال والی (فی کلو)",
            category = ScrapCategory.POWER_METALS,
            pricePkr = 420.0,
            unit = "KG",
            changePkr = 10.0,
            grade = "Kachi Kit",
            description = "Kachi kit Malwali PCB scrap per kilogram."
        ),
        item(
            id = "rate_other_kachi_bighar",
            name = "Kachi Bighar Malwali",
            urduName = "کچی بغیر مال والی (فی کلو)",
            category = ScrapCategory.POWER_METALS,
            pricePkr = 350.0,
            unit = "KG",
            changePkr = 0.0,
            grade = "Kachi Kit",
            description = "Kachi Bighar Malwali PCB scrap per kilogram."
        ),
        item(
            id = "rate_ic_transistor",
            name = "Transistor IC",
            urduName = "ٹرانزسٹر آئی سی سکریپ (فی کلو)",
            category = ScrapCategory.CPU,
            pricePkr = 1800.0,
            unit = "KG",
            changePkr = 0.0,
            grade = "Scrap IC",
            description = "Transistor scrap IC lot per kilogram."
        ),
        item(
            id = "rate_ic_kakda",
            name = "Kakda IC",
            urduName = "کاکڑا آئی سی سکریپ (فی کلو)",
            category = ScrapCategory.CPU,
            pricePkr = 7000.0,
            unit = "KG",
            changePkr = 0.0,
            grade = "Scrap IC",
            description = "Kakda scrap IC lot per kilogram.",
            isFeatured = true,
            isHotDemand = true
        )
    )

    val officialIds: Set<String> by lazy { officialRates.map { it.id }.toSet() }
    val officialOrder: Map<String, Int> by lazy {
        officialRates.withIndex().associate { it.value.id to it.index }
    }
}
