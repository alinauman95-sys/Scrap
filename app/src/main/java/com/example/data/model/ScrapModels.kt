package com.example.data.model

enum class ScrapCategory(
    val displayName: String,
    val urduName: String,
    val iconEmoji: String
) {
    ALL("All Scrap", "تمام کباڑ ریٹس", "🌐"),
    MOBILES("Mobiles", "موبائل مدر بورڈز", "📱"),
    LAPTOPS("Laptops", "لیپ ٹاپ و میک بک", "💻"),
    CPU("CPUs / Processors", "سی پی یو پروسیسر", "🔲"),
    RAM("RAM & Memory", "ریم و میموری چپس", "💾"),
    LCD_PANELS("LCD Panels", "ایل سی ڈی پینلز", "🖥️"),
    POWER_METALS("Batteries & Metals", "بیٹریاں اور تانبا / میٹل", "🔋");

    companion object {
        val MOBILE_BOARDS get() = MOBILES
        val MEMORY_ICS get() = RAM
        val KEYPAD_BOARDS get() = MOBILES
        val APPLE_TABLETS get() = MOBILES
        val PRECIOUS_PARTS get() = POWER_METALS
        val GENERAL_METALS get() = POWER_METALS
    }
}

enum class MandiCity(val cityName: String, val marketName: String) {
    PAKPATTAN("Pakpattan", "Eid Gah Road (Near Bank Alfalah)"),
    LAHORE("Lahore", "Hall Road / Shah Alam"),
    KARACHI("Karachi", "Saddar / Star City"),
    GUJRANWALA("Gujranwala", "Gondlanwala Scrap Mandi"),
    RAWALPINDI("Rawalpindi", "Imperial Market / Raja Bazar"),
    FAISALABAD("Faisalabad", "Katchery Bazar"),
    MULTAN("Multan", "Gulgasht / Bohar Gate"),
    PESHAWAR("Peshawar", "Karkhano / Saddar")
}

enum class AppLanguage(val code: String, val englishName: String, val urduName: String) {
    ENGLISH("en", "English", "انگریزی"),
    URDU("ur", "Urdu", "اردو")
}

enum class PreferredDealer(
    val id: String,
    val title: String,
    val urduTitle: String,
    val phone: String,
    val whatsapp: String
) {
    MALIK_RIZWAN("MALIK_RIZWAN", "Malik Rizwan", "ملک رضوان", "03096990628", "923096990628"),
    ALI_MALIK("ALI_MALIK", "Ali Malik", "علی ملک", "03014243420", "923014243420"),
    ALI_SHAN("ALI_SHAN", "Ali Shan", "علی شان", "03057377774", "923057377774")
}

data class ScrapRateItem(
    val id: String,
    val name: String,
    val urduName: String,
    val category: ScrapCategory,
    val pricePkr: Double,
    val unit: String, // "Piece", "KG", "Mann (40kg)"
    val changePkr: Double, // e.g. +20.0 or -15.0 or 0.0
    val lowRangePkr: Double,
    val highRangePkr: Double,
    val purityOrGrade: String,
    val description: String,
    val isFeatured: Boolean = false,
    val isHotDemand: Boolean = false
)

data class DecodedIcChip(
    val partNumber: String,
    val manufacturer: String,
    val chipType: String, // e.g. "UFS 3.1", "eMMC 5.1", "eMCP", "uMCP", "Laptop BGA NVMe", "Apple BGA NAND"
    val romCapacity: String, // e.g. "128 GB"
    val ramCapacity: String, // e.g. "6 GB LPDDR4X" or "N/A"
    val bgaPackage: String, // "BGA-254", "BGA-221", "BGA-153", "BGA-297", "BGA-110", "BGA-315", "SOIC-8"
    val scrapValuePkr: Double,
    val scrapRangePkr: String,
    val scrapGrade: String, // "Grade A+ (Premium)", "Grade A", "Grade B", "Bulk"
    val typicalPhones: String, // Typical phones or laptops
    val description: String,
    val pinCount: Int = 254,
    val deviceCategory: String = "Mobile Phone", // "Mobile Smartphone", "Laptop & Ultrabook", "MacBook / Apple", "Tablet", "BIOS / SPI"
    val generationEra: String = "Standard", // "Legacy (4GB-16GB)", "Standard (32GB-64GB)", "Mainstream (128GB-256GB)", "Ultra Flagship (512GB-2TB)"
    val busSpeed: String = "High Speed Bus",
    val operatingVoltage: String = "VCC: 2.95V - 3.3V / VCCQ: 1.2V - 1.8V",
    val isCloudResult: Boolean = false
)

data class ScrapLotItem(
    val id: String,
    val name: String,
    val unit: String,
    val unitPricePkr: Double,
    val quantity: Double,
    val deductionPercent: Double = 0.0,
    val notes: String = ""
) {
    val grossTotal: Double get() = quantity * unitPricePkr
    val deductionAmount: Double get() = grossTotal * (deductionPercent / 100.0)
    val netTotal: Double get() = grossTotal - deductionAmount
}

data class Customer(
    val id: String,
    val name: String,
    val phone: String,
    val city: String = "Pakpattan",
    val shopName: String = "",
    val totalPurchasedPkr: Double = 0.0,
    val balanceDuePkr: Double = 0.0,
    val notes: String = ""
)

data class CustomerItemRateRecord(
    val customerKey: String,
    val itemKey: String,
    val itemName: String,
    val unit: String = "Piece",
    val lastRatePkr: Double,
    val lastDeductionPercent: Double = 0.0,
    val lastQuantity: Double = 1.0,
    val updatedAt: Long = System.currentTimeMillis()
)

data class PosInvoice(
    val invoiceId: String,
    val customerName: String,
    val customerPhone: String,
    val customerCity: String,
    val transactionType: String = "Purchase (خریداری)", // "Purchase (خریداری)" or "Sale (فروخت)"
    val paymentStatus: String = "Paid Cash (نقد ادا)", // "Paid Cash (نقد ادا)", "Udhaar (ادھار)", "Online (آنلائن)"
    val timestamp: Long = System.currentTimeMillis(),
    val items: List<ScrapLotItem>,
    val grossTotalPkr: Double,
    val totalDeductionPkr: Double,
    val netPayablePkr: Double,
    val amountPaidPkr: Double = netPayablePkr,
    val balanceDuePkr: Double = 0.0,
    val previousKhataBalancePkr: Double = 0.0,
    val totalKhataBalancePkr: Double = balanceDuePkr,
    val isAdminVerified: Boolean = true
) {
    fun isOfficialVerified(): Boolean =
        isAdminVerified && !invoiceId.startsWith("EST-", ignoreCase = true)

    fun verificationCode(): String {
        if (!isOfficialVerified()) return "UNVERIFIED"
        val canonical = listOf(
            invoiceId.trim(),
            customerName.trim(),
            netPayablePkr.toInt().toString(),
            amountPaidPkr.toInt().toString(),
            totalKhataBalancePkr.toInt().toString(),
            timestamp.toString()
        ).joinToString("|")
        return try {
            val digest = java.security.MessageDigest.getInstance("SHA-256")
                .digest(canonical.toByteArray(Charsets.UTF_8))
            val hex = digest.take(4).joinToString("") { "%02X".format(it) }
            "CHK-$hex"
        } catch (_: Exception) {
            val code = kotlin.math.abs(canonical.hashCode()).toString(16).uppercase().padStart(6, '0').take(6)
            "CHK-$code"
        }
    }

    fun buildVerificationQrPayload(): String {
        if (!isOfficialVerified()) return ""
        return buildString {
            append("MALIK-IC-VERIFIED-BILL\n")
            append("ID:").append(invoiceId.trim()).append('\n')
            append("SEAL:").append(verificationCode()).append('\n')
            append("CUST:").append(customerName.trim().take(36)).append('\n')
            append("NET:Rs.").append(netPayablePkr.toInt()).append('\n')
            append("PAID:Rs.").append(amountPaidPkr.toInt()).append('\n')
            append("KHATA:Rs.").append(totalKhataBalancePkr.toInt())
        }
    }
}

data class PcbMetalGrade(
    val id: String,
    val name: String,
    val urduName: String,
    val goldMgPerKg: Double, // milligrams of pure gold per 1 KG of board
    val copperPercent: Double, // percentage of copper content
    val typicalRatePkrPerKg: Double,
    val description: String,
    val iconEmoji: String
) {
    companion object {
        val ALL_GRADES = listOf(
            PcbMetalGrade(
                id = "android_4g_5g",
                name = "4G / 5G Android Smartphone Boards",
                urduName = "اینڈرائڈ فور جی و فائیو جی مدر بورڈ",
                goldMgPerKg = 320.0,
                copperPercent = 22.0,
                typicalRatePkrPerKg = 7500.0,
                description = "High-density multi-layer smartphone PCBs with BGA gold pads and copper planes.",
                iconEmoji = "📱"
            ),
            PcbMetalGrade(
                id = "apple_iphone",
                name = "Apple iPhone Logic Boards (Heavy Gold)",
                urduName = "آئی فون مدر بورڈ (بھاری گولڈ پلیٹنگ)",
                goldMgPerKg = 550.0,
                copperPercent = 28.0,
                typicalRatePkrPerKg = 13500.0,
                description = "Electroless Nickel Immersion Gold (ENIG) logic boards with heavy plating.",
                iconEmoji = "🍏"
            ),
            PcbMetalGrade(
                id = "keypad_mobile",
                name = "Keypad / Button Phone Boards",
                urduName = "بٹن والے موبائل بورڈز (چین و نوکیا)",
                goldMgPerKg = 160.0,
                copperPercent = 15.0,
                typicalRatePkrPerKg = 3800.0,
                description = "Standard 2G/3G feature phone boards with gold key contact pads.",
                iconEmoji = "☎️"
            ),
            PcbMetalGrade(
                id = "server_ram",
                name = "Computer & Server RAM (Gold Fingers)",
                urduName = "کمپیوٹر ریم گولڈ فنگرز",
                goldMgPerKg = 480.0,
                copperPercent = 12.0,
                typicalRatePkrPerKg = 11000.0,
                description = "Thick electrolytic hard gold edge connectors on DDR3/DDR4 server memory.",
                iconEmoji = "💾"
            ),
            PcbMetalGrade(
                id = "ceramic_cpu",
                name = "Ceramic Processors (Intel / AMD CPU)",
                urduName = "سیرامک سی پی یو پروسیسر (سب سے زیادہ سونا)",
                goldMgPerKg = 2100.0,
                copperPercent = 5.0,
                typicalRatePkrPerKg = 45000.0,
                description = "Highest concentration gold-pin ceramic CPUs with gold bonding wires.",
                iconEmoji = "🔲"
            ),
            PcbMetalGrade(
                id = "telecom_station",
                name = "Telecom Base Station & Router Scrap",
                urduName = "ٹیلی کام راؤٹر و ٹاور بورڈز",
                goldMgPerKg = 620.0,
                copperPercent = 34.0,
                typicalRatePkrPerKg = 14500.0,
                description = "Heavy industrial RF amplifier boards with solid gold plating and high copper.",
                iconEmoji = "📡"
            )
        )
    }
}


