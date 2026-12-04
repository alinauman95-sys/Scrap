package com.example.ui.i18n

object AppStrings {

    fun tr(isUrdu: Boolean, en: String, ur: String): String {
        return if (isUrdu) ur else en
    }

    // App Navigation
    fun tabRates(isUrdu: Boolean) = tr(isUrdu, "Rates", "ریٹس بورڈ")
    fun tabLiveCloud(isUrdu: Boolean) = tr(isUrdu, "Live Cloud", "لائیو کلاؤڈ")
    fun tabTrends(isUrdu: Boolean) = tr(isUrdu, "30D Trends", "ریٹس ٹرینڈز")
    fun tabCalculator(isUrdu: Boolean) = tr(isUrdu, "Lot Calc", "لاٹ کیلکولیٹر")
    fun tabIcChecker(isUrdu: Boolean) = tr(isUrdu, "IC Decoder", "آئی سی ڈیکوڈر")
    fun tabMalikIc(isUrdu: Boolean) = tr(isUrdu, "Malik IC", "ملک آئی سی")
    fun tabAdmin(isUrdu: Boolean) = tr(isUrdu, "Admin", "ایڈمن")

    // Header
    fun appTitle(isUrdu: Boolean) = tr(isUrdu, "MALIK MOBILE IC", "ملک موبائل آئی سی")
    fun appSubtitle(isUrdu: Boolean) = tr(isUrdu, "PAKPATAN SCRAP MANDI", "پاکپتن موبائل کباڑ منڈی")

    // Settings & Customization
    fun settingsTitle(isUrdu: Boolean) = tr(isUrdu, "Settings & Customization", "سیٹنگز اور ترتیبات")
    fun settingsSubtitle(isUrdu: Boolean) = tr(isUrdu, "Personalize language, Mandi city, and rate options", "زبان، پسندیدہ منڈی اور ریٹس کی ترتیبات تبدیل کریں")
    fun sectionTheme(isUrdu: Boolean) = tr(isUrdu, "Day & Night Mode (دن اور رات کا موڈ)", "دن اور رات کا موڈ (تھیم)")
    fun themeDesc(isUrdu: Boolean) = tr(isUrdu, "Switch between crisp Light Day mode and eye-comfort Dark Night mode", "صاف ڈے موڈ یا آنکھوں کے لیے پرسکون ڈارک نائٹ موڈ منتخب کریں")
    fun modeDay(isUrdu: Boolean) = tr(isUrdu, "Day Mode (Light)", "ڈے موڈ (لائٹ)")
    fun modeDayDesc(isUrdu: Boolean) = tr(isUrdu, "Crisp White & Emerald", "روشن سفید و زمردی")
    fun modeNight(isUrdu: Boolean) = tr(isUrdu, "Night Mode (Dark)", "نائٹ موڈ (ڈارک)")
    fun modeNightDesc(isUrdu: Boolean) = tr(isUrdu, "Deep Slate & Mint", "پرسکون گہرا و نیون")
    fun sectionLanguage(isUrdu: Boolean) = tr(isUrdu, "App Language (زبان کی تبدیلی)", "ایپ کی زبان (زبان تبدیل کریں)")
    fun languageDesc(isUrdu: Boolean) = tr(isUrdu, "Toggle all screens, rates, and navigation between Urdu & English", "تمام اسکرینز، ریٹس اور مینیو اردو یا انگریزی میں تبدیل کریں")
    fun sectionMandi(isUrdu: Boolean) = tr(isUrdu, "Default Mandi City (پسندیدہ منڈی)", "مرکزی کباڑ منڈی")
    fun mandiDesc(isUrdu: Boolean) = tr(isUrdu, "Select your primary scrap market for instant price loading", "روزانہ ریٹس دیکھنے کے لیے اپنا شہر منتخب کریں")
    fun sectionDisplay(isUrdu: Boolean) = tr(isUrdu, "Display & Rate Formatting (ڈسپلے ترتیبات)", "ریٹس اور ڈسپلے فارمیٹ")
    fun dualNames(isUrdu: Boolean) = tr(isUrdu, "Show Urdu Subtitles on Scrap Parts", "پرزوں پر اردو نام دکھائیں")
    fun priceSpread(isUrdu: Boolean) = tr(isUrdu, "Show Daily High-Low Price Range", "کم اور زیادہ قیمت کی رینج دکھائیں")
    fun compactNumbers(isUrdu: Boolean) = tr(isUrdu, "Compact Numbers (e.g. 18.5k instead of 18,500)", "مختصر نمبر فارمیٹ (مثلاً 18.5k)")
    fun sectionContact(isUrdu: Boolean) = tr(isUrdu, "Primary Dealer Contact (مرکزی ڈیلر رابطہ)", "ترجیحی رابطہ نمبر")
    fun contactDesc(isUrdu: Boolean) = tr(isUrdu, "Select default partner for 1-tap WhatsApp deals & inquiries", "واٹس ایپ سودا اور کال کے لیے بنیادی ڈیلر منتخب کریں")
    fun sectionFeedback(isUrdu: Boolean) = tr(isUrdu, "Haptic & Sound Feedback (وائبریشن فیڈ بیک)", "وائبریشن اور الرٹس")
    fun hapticFeedback(isUrdu: Boolean) = tr(isUrdu, "Vibrate on adding scrap items to lot", "لاٹ میں آئٹم شامل کرنے پر وائبریشن")
    fun priceAlerts(isUrdu: Boolean) = tr(isUrdu, "High Demand & Rate Fluctuation Alerts", "تیز منڈی اور ریٹ تبدیلی کی اطلاعات")
    fun sectionCloud(isUrdu: Boolean) = tr(isUrdu, "Firestore Cloud & Data (کلاؤڈ سنک)", "کلاؤڈ ڈیٹا و کیشے")
    fun forceSync(isUrdu: Boolean) = tr(isUrdu, "Sync Cloud Firestore Rates Now", "کلاؤڈ ریٹس ابھی سنک کریں")
    fun resetDefaults(isUrdu: Boolean) = tr(isUrdu, "Reset Local Changes to Mandi Defaults", "تمام ریٹس فیکٹری ری سیٹ کریں")
    fun sectionAdmin(isUrdu: Boolean) = tr(isUrdu, "Admin Control Center (ایڈمن کنٹرول سنٹر)", "ایڈمن کنٹرول سنٹر")
    fun openAdminPanel(isUrdu: Boolean) = tr(isUrdu, "Open Full Admin Panel (Google Sign-In)", "ایڈمن کنٹرول پینل کھولیں (گوگل لاگ ان)")

    // Common Actions
    fun addToLot(isUrdu: Boolean) = tr(isUrdu, "Add to Lot", "لاٹ میں شامل کریں")
    fun whatsAppDeal(isUrdu: Boolean) = tr(isUrdu, "WhatsApp Deal", "واٹس ایپ سودا")
    fun searchPlaceholder(isUrdu: Boolean) = tr(isUrdu, "Search scrap parts & ICs...", "موبائل کباڑ و آئی سی تلاش کریں...")
    fun filterAll(isUrdu: Boolean) = tr(isUrdu, "All Parts", "تمام پرزے")
    fun close(isUrdu: Boolean) = tr(isUrdu, "Close", "بند کریں")
    fun applySettings(isUrdu: Boolean) = tr(isUrdu, "Save & Apply", "محفوظ کریں")
}
