package com.example.data.model

import com.example.BuildConfig

data class AppChangelogRelease(
    val versionCode: Int,
    val versionName: String,
    val releaseDate: String,
    val titleEn: String,
    val titleUr: String,
    val highlightsEn: List<String>,
    val highlightsUr: List<String>
)

data class RemoteAppReleaseConfig(
    val latestVersionCode: Int = BuildConfig.VERSION_CODE,
    val latestVersionName: String = BuildConfig.VERSION_NAME,
    val updateMessage: String = "",
    val updateDownloadUrl: String = "",
    val isForceUpdate: Boolean = false,
    val hideIcSearchRatesForCustomers: Boolean = true
) {
    fun isUpdateAvailable(currentVersionCode: Int = BuildConfig.VERSION_CODE): Boolean =
        latestVersionCode > currentVersionCode
}

object AppReleaseCatalog {

    val releases: List<AppChangelogRelease> = listOf(
        AppChangelogRelease(
            versionCode = 9,
            versionName = "3.1",
            releaseDate = "Dec 2026",
            titleEn = "10 Mandi Pro Features, UI Polish & Release Audit",
            titleUr = "10 نئے منڈی فیچرز، جدید ڈیزائن اور فائنل آڈٹ",
            highlightsEn = listOf(
                "Batch IC Tray Scanner (Photo Picker + on-device OCR), Safe Margin Buy Limit with Earbud Whisper, and Lot Photo Proof Archive per bill",
                "2-Hour Rate-Lock Deal Tokens (MLK-XXXX), 1-Tap Overdue Udhaar WhatsApp Reminders, and Saved Scrap Bundles for instant re-quotes",
                "Admin Audit Log with 1-Tap Undo Last Batch Update, Morning Mandi Opening Broadcast Poster, Full JSON Backup/Restore, and Daily Cash Drawer Closing Summary",
                "UI & Audit Polish: Centralized theme colors across dark/light mode, AutoMirrored icons, cleaner Khata/RateCard spacing, and 48dp accessible touch targets"
            ),
            highlightsUr = listOf(
                "ٹرے فوٹو سے بیچ آئی سی اسکینر، خفیہ سیف بائے لِمٹ (ایئربڈز وائس کے ساتھ) اور ہر بل کے ساتھ تصویری ثبوت محفوظ کریں",
                "2 گھنٹے ریٹ لاک ٹوکن، بقایا ادھار کی 1-ٹیپ واٹس ایپ یاد دہانی اور محفوظ اسکریپ بنڈلز",
                "ایڈمن آڈٹ لاگ و 1-ٹیپ اَنڈو، صبح منڈی پوسٹر، مکمل JSON بیک اپ/ریسٹور اور روزانہ کیش ڈراور رپورٹ",
                "ڈارک اور لائٹ موڈ کے بہتر رنگ، آٹو مرر آئیکنز، صاف کھاتہ و ریٹ کارڈ ڈیزائن اور مکمل سیکیورٹی آڈٹ"
            )
        ),
        AppChangelogRelease(
            versionCode = 8,
            versionName = "3.0",
            releaseDate = "Dec 2026",
            titleEn = "Full-Screen IC Camera UI Fix, Distance Analytics & Audit Hardening",
            titleUr = "فل سکرین کیمرہ بٹن فکس، کسٹمر فاصلہ اور سیکیورٹی آڈٹ",
            highlightsEn = listOf(
                "Fixed full-screen transparent IC Camera Scanner bottom controls to sit cleanly above 3-button and gesture navigation bars",
                "Positioned live IC match banner & fast verify status directly above the glowing laser scan box",
                "Added customer distance tracking from Pakpattan Mandi & verified missing IC datasheet entries",
                "Completed Play Policy, notification permission & Quick Tile API compatibility hardening"
            ),
            highlightsUr = listOf(
                "کیمرہ سکینر کے نیچے والے بٹن اب ہر فون کے نیویگیشن بار سے اوپر بالکل واضح نظر آتے ہیں",
                "لائیو آئی سی میچ کارڈ کو سبز لیزر باکس کے اوپر منتقل کر کے فل سکرین کیمرہ شفاف بنا دیا گیا",
                "کسٹمرز کا پاکپتن منڈی سے فاصلہ اور نئے تصدیق شدہ آئی سی کوڈز شامل کر دیے گئے",
                "پلے اسٹور پالیسی اور نوٹیفکیشن پرمیشن سیکیورٹی آڈٹ مکمل"
            )
        ),
        AppChangelogRelease(
            versionCode = 7,
            versionName = "2.9",
            releaseDate = "Dec 2026",
            titleEn = "Startup Reliability Fix & Safe Mode Crash Recovery",
            titleUr = "ایپ اسٹارٹ اپ فکس اور محفوظ ریکوری موڈ",
            highlightsEn = listOf(
                "Fixed Release APK startup crash on Android devices by preserving all SDK classes & resources",
                "Added early Application-level crash guard with standalone Safe Mode recovery screen",
                "Removed debug App Check registrar from Release builds for clean production launch"
            ),
            highlightsUr = listOf(
                "اینڈرائیڈ فونز پر Release APK اوپن ہونے کا مسئلہ مکمل طور پر حل کر دیا گیا",
                "ایپ کے بالکل شروع میں کریش گارڈ اور محفوظ ریکوری اسکرین شامل کر دی گئی",
                "ریلیز بلڈ سے ڈیبگ ایپ چیک ہٹا کر اسٹارٹ اپ کو مستحکم بنا دیا گیا"
            )
        ),
        AppChangelogRelease(
            versionCode = 6,
            versionName = "2.8",
            releaseDate = "Nov 2026",
            titleEn = "Seller Photo Quote, Live Mandi Bulletin, VIP Loyalty Card & Smaller APK",
            titleUr = "بورڈ تصویر و ریٹ کوٹ، لائیو منڈی بلیٹن، VIP کارڈ اور ہلکا APK",
            highlightsEn = listOf(
                "Seller Photo + Instant Quote: Pick a board/IC photo with zero storage permission & share calculated estimate on WhatsApp",
                "Persistent Live Mandi Bulletin Strip on Rates Board + 1-Tap Admin Buying Notice Presets",
                "Customer VIP Loyalty Card (Standard / Silver +1.5% / Gold VIP +3.0%) visible right on Malik IC & Lot Calculator",
                "Store-ready Privacy Policy in Settings & R8 Shrinking enabled for faster downloads on mobile data"
            ),
            highlightsUr = listOf(
                "بورڈ تصویر + فوری ریٹ کوٹ: بغیر اسٹوریج پرمیشن تصویر منتخب کریں اور تخمینے کے ساتھ واٹس ایپ کریں",
                "ریٹس بورڈ پر مستقل لائیو منڈی بلیٹن پٹی اور ایڈمن کے لیے 1-ٹیپ فوری خریداری پیغامات",
                "کسٹمر VIP لائلٹی کارڈ (سلور +1.5% اور گولڈ +3.0% بونس) ملک آئی سی اور کیلکولیٹر میں دستیاب",
                "اسٹور اپ لوڈ کے لیے پرائیویسی پالیسی اور چھوٹا APK سائز (R8)"
            )
        ),
        AppChangelogRelease(
            versionCode = 5,
            versionName = "2.7",
            releaseDate = "Nov 2026",
            titleEn = "WhatsApp Status QR Posters, Auto Background Rate Sync & Gallery Save",
            titleUr = "واٹس ایپ سٹیٹس QR پوسٹر، بیک گراؤنڈ آٹو ریٹ چیک اور گیلری سیو",
            highlightsEn = listOf(
                "9:16 WhatsApp Status Rate Posters with scannable App QR Code & 1-tap Notice Presets",
                "Zero-permission 'Save to Gallery' + Share App QR Invite card for rapid shopkeeper reach",
                "WorkManager Background Rate Check (auto-checks rates, broadcasts, updates & target alerts even when closed)",
                "Instant 'Run Background Check Now' trigger & live sync timestamp in Settings",
                "Full security, accessibility (48dp touch targets), and data-bounds hardening"
            ),
            highlightsUr = listOf(
                "واٹس ایپ سٹیٹس (9:16) ریٹ پوسٹر مع سکین ایبل QR کوڈ اور فوری نوٹس پری سیٹس",
                "بغیر اضافی پرمیشن کے پوسٹر گیلری میں سیو کریں اور ایپ QR لنک شیئر کریں",
                "ایپ بند ہونے پر بھی بیک گراؤنڈ آٹو ریٹ، اعلان اور ٹارگٹ الرٹ چیک",
                "سیٹنگز میں فوری بیک گراؤنڈ چیک بٹن اور لائیو سنک وقت کی تفصیل",
                "بہتر سیکیورٹی، 48dp ٹچ بٹنز اور محفوظ کلاؤڈ ڈیٹا ویلیڈیشن"
            )
        ),
        AppChangelogRelease(
            versionCode = 4,
            versionName = "2.6",
            releaseDate = "Nov 2026",
            titleEn = "Pro Typography, Market Pulse, Pull-to-Refresh & Batch IC Valuator",
            titleUr = "پرو فونٹس، مارکیٹ پلس، پل ٹو ریفریش اور بیچ آئی سی ریٹ",
            highlightsEn = listOf(
                "Bundled Plus Jakarta Sans & JetBrains Mono typography with crisp tabular price alignment",
                "Live Mandi Market Pulse strip & Swipe Pull-to-Refresh on Rates Board",
                "Storage Capacity filter pills (16GB to 512GB+) and Batch IC List Valuator in IC Decoder",
                "Adaptive 2-column Rate Grid & Navigation Rail for tablets and foldables",
                "Snappy 120–170ms EaseOut & GPU-accelerated animations across all screens"
            ),
            highlightsUr = listOf(
                "نیا پروفیشنل فونٹ (Plus Jakarta Sans و JetBrains Mono) اور صاف قیمتوں کی ترتیب",
                "لائیو منڈی مارکیٹ پلس اور نیچے کھینچ کر ریٹس ریفریش کرنے کی سہولت",
                "آئی سی چیکر میں 16GB سے 512GB+ فلٹر اور بیچ آئی سی لسٹ کیلکولیٹر",
                "بڑی اسکرینز اور ٹیبلٹس کے لیے 2 کالم ریٹ گرڈ اور سائیڈ نیویگیشن",
                "تمام اسکرینز پر انتہائی تیز 120–170ms رسپانسیو اینیمیشنز"
            )
        ),
        AppChangelogRelease(
            versionCode = 3,
            versionName = "2.5",
            releaseDate = "Nov 2026",
            titleEn = "WhatsApp Posters, Board Grader, Voice Billing & Pro Ledger",
            titleUr = "واٹس ایپ پوسٹر، بورڈ گریڈر، وائس بل اور پرافٹ لیجر",
            highlightsEn = listOf(
                "1080p WhatsApp Rate Card Poster Generator for Status & buyer groups",
                "Dead Board Lot Grader (Fresh 100%, Stripped/Missing-IC & Water-Burnt cuts)",
                "Hands-Free Voice-to-Bill supporting English & Roman-Urdu lot quantities",
                "Target Rate Watchlist Alerts with instant WhatsApp deal lock",
                "Admin Parcel Bilty Tracker, Purchase-vs-Resale Profit Ledger & VIP Gold/Silver Tiers",
                "App Version card & What's New Changelog notes in Settings"
            ),
            highlightsUr = listOf(
                "واٹس ایپ سٹیٹس اور گروپس کے لیے 1080p ریٹ کارڈ پوسٹر",
                "ڈیڈ بورڈ گریڈر (فریش، نکلا آئی سی اور واٹر ڈیمیج کٹوتی حساب)",
                "اردو و انگلش آواز سے فوری پی او ایس بل (Voice-to-Bill)",
                "مطلوبہ منڈی ریٹ الرٹس اور فوری واٹس ایپ سودا لاک",
                "ایڈمن بلٹی پارسل ٹریکر، خالص منافع کھاتہ اور VIP گولڈ/سلور بونس",
                "سیٹنگز میں ایپ ورژن اور نئی اپڈیٹس کی مکمل تفصیل"
            )
        ),
        AppChangelogRelease(
            versionCode = 2,
            versionName = "2.4",
            releaseDate = "Oct 2026",
            titleEn = "Multi-Chip Board Valuation & Phone Model IC Lookup",
            titleUr = "ملٹی چپ بورڈ ریٹ اور موبائل ماڈل آئی سی سرچ",
            highlightsEn = listOf(
                "Multi-Chip Board Scan summing Storage IC value only (RAM & CPU excluded per Mandi rule)",
                "Phone Model → Inside Storage IC Lookup across 40+ Infinix, Tecno, Redmi, Vivo & Samsung models",
                "82-item official Pakpattan Mandi catalog with 30-day market trend charts"
            ),
            highlightsUr = listOf(
                "مکمل بورڈ سکین میں صرف میموری (Storage) کا ریٹ، ریم اور سی پی یو صفر",
                "40 سے زائد موبائل ماڈلز کے اندر موجود آئی سی اور ریٹ کی تلاش",
                "پاکپتن منڈی کے 82 سرکاری ریٹس اور 30 دن کے مارکیٹ ٹرینڈز"
            )
        ),
        AppChangelogRelease(
            versionCode = 1,
            versionName = "2.3",
            releaseDate = "Sep 2026",
            titleEn = "Core Offline IC Decoder, Cloud Sync & POS Billing",
            titleUr = "آف لائن آئی سی ڈیکوڈر، کلاؤڈ ریٹس اور پی او ایس بلنگ",
            highlightsEn = listOf(
                "Offline Datasheet Decoder covering 1,500+ eMCP, uMCP, UFS & eMMC chips",
                "Verified Google Admin Login with encrypted Khata, 58mm Thermal & PDF receipts",
                "Live 5-city Mandi rates & bilingual Urdu / English support"
            ),
            highlightsUr = listOf(
                "1,500 سے زائد میموری آئی سی نمبرز کا آف لائن ڈیٹاشیٹ ڈیکوڈر",
                "تصدیق شدہ ایڈمن کھاتہ، 58mm تھرمل پرنٹ اور پی ڈی ایف رسید",
                "5 شہروں کے لائیو منڈی ریٹس اور مکمل اردو و انگلش انٹرفیس"
            )
        )
    )

    fun latestRelease(): AppChangelogRelease {
        return releases.firstOrNull { it.versionCode == BuildConfig.VERSION_CODE }
            ?: releases.first()
    }

    fun hasUnseenUpdate(
        lastSeenVersionCode: Int,
        currentVersionCode: Int = BuildConfig.VERSION_CODE
    ): Boolean = lastSeenVersionCode < currentVersionCode

    private val HOST_LABEL_REGEX = Regex("^[a-z0-9-]+$")
    private val IPV4_REGEX = Regex("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$")

    fun sanitizeHttpsUpdateUrl(raw: String): String {
        val trimmed = raw.trim().take(500)
        if (trimmed.isEmpty()) return ""
        if (trimmed.any { it.isWhitespace() || it.code < 0x20 || it.code == 0x7F }) return ""
        if (!trimmed.startsWith("https://", ignoreCase = true)) return ""
        return try {
            val uri = java.net.URI(trimmed)
            val scheme = uri.scheme ?: return ""
            if (!scheme.equals("https", ignoreCase = true)) return ""
            if (uri.rawUserInfo != null || uri.userInfo != null || uri.authority?.contains('@') == true) return ""
            val host = uri.host?.lowercase(java.util.Locale.US) ?: return ""
            if (host.isBlank() || !host.contains('.') || host.startsWith('.') || host.endsWith('.') || host.contains("..")) return ""
            if (host == "localhost") return ""
            val labels = host.split('.')
            if (labels.any { it.isEmpty() || it.startsWith('-') || it.endsWith('-') || !HOST_LABEL_REGEX.matches(it) }) {
                return ""
            }
            val ipv4 = IPV4_REGEX.matchEntire(host)
            if (ipv4 != null) {
                val a = ipv4.groupValues[1].toIntOrNull() ?: return ""
                val b = ipv4.groupValues[2].toIntOrNull() ?: return ""
                val c = ipv4.groupValues[3].toIntOrNull() ?: return ""
                val d = ipv4.groupValues[4].toIntOrNull() ?: return ""
                if (a !in 0..255 || b !in 0..255 || c !in 0..255 || d !in 0..255) return ""
                val isPrivateOrReserved = a == 0 || a == 10 || a == 127 ||
                    (a == 169 && b == 254) ||
                    (a == 172 && b in 16..31) ||
                    (a == 192 && b == 168) ||
                    a >= 224
                if (isPrivateOrReserved) return ""
            }
            if (uri.port != -1 && uri.port !in 1..65535) return ""
            "https://" + trimmed.substring(8)
        } catch (_: Exception) {
            ""
        }
    }
}
