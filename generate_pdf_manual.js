const fs = require('fs');
const path = require('path');
const PDFDocument = require('pdfkit');

function createPdfGuide() {
    const doc = new PDFDocument({
        margin: 40,
        size: 'A4',
        info: {
            Title: 'Malik Mobile IC Scrap Dealers - Complete User Manual & Feature Guide',
            Author: 'Malik Mobile IC Scrap Dealers Pakpattan',
            Subject: 'Complete Application Features and Operational Guide',
            Keywords: 'Malik Mobile IC, Scrap Rates, EMMC, UFS, Pakpattan Mandi, Calculator'
        }
    });

    const outputPath = path.join(__dirname, 'Malik_Mobile_IC_App_Complete_Guide.pdf');
    const publicPath = path.join(__dirname, 'public', 'Malik_Mobile_IC_App_Complete_Guide.pdf');
    const assetPath = path.join(__dirname, 'app', 'src', 'main', 'assets', 'Malik_Mobile_IC_App_Complete_Guide.pdf');

    const stream = fs.createWriteStream(outputPath);
    doc.pipe(stream);

    // Color Palette
    const emeraldPrimary = '#059669';
    const darkSlate = '#0F172A';
    const secondaryGray = '#475569';
    const accentGold = '#D97706';
    const lightBg = '#F8FAFC';
    const borderGray = '#CBD5E1';

    // Helper: Draw Header Bar
    function drawHeader() {
        doc.rect(40, 30, 515, 4)
           .fill(emeraldPrimary);
    }

    // Helper: Draw Footer with Page Number
    function drawFooter(pageNum) {
        doc.fontSize(8)
           .fillColor(secondaryGray)
           .text('Malik Mobile IC Scrap Dealers • Eid Gah Road, Pakpattan Mandi • Ph: 0301-4243420 / 0305-7377774', 40, 790, {
               align: 'left',
               width: 400
           });
        doc.fontSize(8)
           .fillColor(emeraldPrimary)
           .text(`Page ${pageNum}`, 440, 790, {
               align: 'right',
               width: 115
           });
    }

    let currentPage = 1;

    // ==========================================
    // PAGE 1: TITLE & EXECUTIVE SUMMARY
    // ==========================================
    drawHeader();

    doc.moveDown(1.5);
    doc.fontSize(22).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('MALIK MOBILE IC SCRAP DEALERS', { align: 'center' });
    
    doc.fontSize(14).font('Helvetica-Bold').fillColor(darkSlate)
       .text('PAKPATTAN SCRAP MANDI (ملک موبائل آئی سی سکریپ ڈیلرز)', { align: 'center' });

    doc.moveDown(0.5);
    doc.fontSize(11).font('Helvetica').fillColor(accentGold)
       .text('COMPLETE APPLICATION USER MANUAL & TECHNICAL FEATURE GUIDE', { align: 'center' });

    doc.moveDown(0.8);
    // Contact & Details Box
    doc.rect(40, doc.y, 515, 65).fillAndStroke(lightBg, borderGray);
    const boxY = doc.y + 8;
    doc.fontSize(9.5).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('Central Scrap Mandi Office: ', 55, boxY, { continued: true })
       .font('Helvetica').fillColor(darkSlate)
       .text('Near Bank Alfalah Islamic, Eid Gah Road, Pakpattan, Punjab');

    doc.fontSize(9.5).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('Authorized Partners & Hotline: ', 55, boxY + 16, { continued: true })
       .font('Helvetica').fillColor(darkSlate)
       .text('Ali Malik (0301-4243420) | Ali Shan (0305-7377774) | Malik Rizwan (0309-6990628)');

    doc.fontSize(9.5).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('App Edition & Version: ', 55, boxY + 32, { continued: true })
       .font('Helvetica').fillColor(darkSlate)
       .text('v3.1 (Build 9) (Multi-Mandi, AI Chip Scanner, 1,776 ICs Database, Firestore Sync)');

    doc.y = boxY + 52;
    doc.moveDown(1);

    // Section 1: Overview
    doc.fontSize(14).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('1. Overview & Purpose (ایپ کا مقصد اور تعارف)');
    doc.moveDown(0.3);
    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           'This application is the official digital scrap valuation and trading platform for Malik Mobile IC Scrap Dealers, Pakpattan. ' +
           'It connects local dealers, repair technicians, kabari partners, and wholesale buyers with accurate, transparent daily market prices ' +
           'for smartphone motherboards, memory ICs (eMMC, eMCP, uMCP, UFS), dead laptop boards, processors, batteries, and precious metals. ' +
           'It provides live offline-first calculation, thermal receipt generation, 30-day historical price trends, and dual AI chip scanning.',
           { align: 'justify', lineGap: 3 }
       );

    doc.moveDown(0.8);
    // Section 2: Core Architecture & Tabs
    doc.fontSize(14).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('2. App Navigation & Core Tabs (بنیادی مینیو اور ٹیبز)');
    doc.moveDown(0.3);

    const tabs = [
        { name: 'Rates Tab (ریٹس بورڈ):', desc: 'Real-time scrap prices across 6 major categories with live Mandi city multiplier, daily fluctuation range, and instant WhatsApp inquiry.' },
        { name: '30D Trends Tab (قیمتوں کے رجحانات):', desc: 'Interactive 7, 15, and 30-day historical chart analysis for Mobile, Laptop, CPU, RAM, and Metal scrap with high/low bands.' },
        { name: 'Lot Calc Tab (لاٹ کیلکولیٹر):', desc: 'Dynamic POS purchase calculator with automatic dirt/shield deduction, ledger/khata balance, and printable 58mm/80mm thermal receipts.' },
        { name: 'IC Decoder Tab (آئی سی چیکر):', desc: 'Instant identification of 1,776 mobile & laptop chips (Samsung, Hynix, Micron, etc.) with exact GB size, RAM specs, and scrap value.' },
        { name: 'Malik IC Tab (ملک آئی سی ڈیلرز):', desc: 'Direct access to dealer profiles, Pakpattan Mandi live rates, shop location, WhatsApp deal locking, and phone hotlines.' },
        { name: 'Admin Panel (ایڈمن کنٹرول سنٹر):', desc: 'Protected by verified Admin Google Sign-In (Firebase Authentication & server allowlist) allowing dealers to update daily rates, city multipliers, and live Mandi announcements.' }
    ];

    tabs.forEach(t => {
        doc.fontSize(9.5).font('Helvetica-Bold').fillColor(emeraldPrimary)
           .text('• ' + t.name + ' ', { continued: true })
           .font('Helvetica').fillColor(darkSlate)
           .text(t.desc, { lineGap: 2 });
    });

    drawFooter(currentPage++);

    // ==========================================
    // PAGE 2: RATES BOARD & MULTI-MANDI SYSTEM
    // ==========================================
    doc.addPage();
    drawHeader();
    doc.moveDown(1);

    doc.fontSize(15).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('3. Scrap Rates Board & Multi-Mandi System (ریٹس بورڈ کی تفصیلات)');
    doc.moveDown(0.4);

    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           'The Rates Board is the primary landing screen of the app. It provides verified wholesale purchase rates updated daily ' +
           'according to local and international metal market fluctuations.',
           { align: 'justify', lineGap: 3 }
       );

    doc.moveDown(0.6);
    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('A. Six Hardware Scrap Categories:');
    doc.moveDown(0.2);

    const categories = [
        { title: '1. Mobile Motherboards (موبائل بورڈ):', text: '5G Flagship UFS 3.1/4.0 boards (Rs. 1,200 - 1,800/pc), 4G Android boards (Rs. 500 - 850/pc), iPhone logic boards, 3G/Keypad dead boards (Rs. 45 - 95/pc).' },
        { title: '2. Laptops & MacBooks (لیپ ٹاپ مدر بورڈ):', text: 'Core i3/i5/i7/i9 motherboards, Apple M1/M2 logic boards with gold bonding, Server multi-socket boards, slim ultrabook PCBs.' },
        { title: '3. CPUs & Processors (سی پی یو پروسیسر):', text: 'Ceramic Gold-Top (486/Pentium Pro high gold yield), Green/Black fiber desktop CPUs, Server Xeon/EPYC multi-core arrays.' },
        { title: '4. RAM & Memory ICs (ریم اور فلیش آئی سی):', text: 'Server ECC Gold Fingers RAM, DDR4/DDR5 laptop modules, harvested UFS 3.1/4.0 chips, eMMC 5.1/eMCP combos.' },
        { title: '5. LCD & OLED Panels (موبائل اسکرین و گلاس):', text: 'Samsung Super AMOLED dead displays with gold flex bonding, iPhone OLED screens, Tablet touch digitizers.' },
        { title: '6. Power & Precious Metals (قیمتی دھاتیں و بیٹریاں):', text: 'Lithium-Cobalt phone batteries (per KG), High-grade gold wire bonding pins, Palladium multilayer ceramic capacitors, Bare copper coils.' }
    ];

    categories.forEach(c => {
        doc.fontSize(9).font('Helvetica-Bold').fillColor(emeraldPrimary)
           .text(c.title + ' ', { continued: true })
           .font('Helvetica').fillColor(darkSlate)
           .text(c.text, { lineGap: 2 });
    });

    doc.moveDown(0.6);
    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('B. Supported Mandi Cities & Real-Time Price Multipliers:');
    doc.moveDown(0.2);

    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           'Scrap rates vary by region due to transport costs, local refinery access, and volume demand. ' +
           'The app incorporates an automatic multiplier engine covering 8 major Pakistani markets:',
           { lineGap: 2 }
       );
    doc.moveDown(0.2);

    const cities = [
        '• Pakpattan (Base 1.00x) - Direct local purchasing at Malik Mobile IC main hub',
        '• Lahore Hall Road (1.02x) - Wholesale hub benchmark with +2% premium for high-grade volume',
        '• Karachi Saddar (1.04x) - Port import & refinery export proximity with +4% premium',
        '• Gujranwala Gondlanwala (1.01x) - Industrial metal recycling center',
        '• Rawalpindi Raja Bazar (0.99x) - Northern Punjab wholesale distribution',
        '• Faisalabad Katchery Bazar (1.01x) - Central industrial textile and electronic recycling',
        '• Multan Gol Bagh (0.99x) - Southern Punjab collection point',
        '• Peshawar Karkhano (0.97x) - Border clearance lot benchmark'
    ];

    cities.forEach(city => {
        doc.fontSize(9).font('Helvetica').fillColor(darkSlate).text(city, { lineGap: 1.5 });
    });

    doc.moveDown(0.6);
    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('C. Daily High-Low Spread & One-Tap Actions:');
    doc.moveDown(0.2);
    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text('• Daily Spread: Every card displays the high and low trading band (e.g. Rs. 1400 - Rs. 1650) to protect dealers during market shifts.\n' +
             '• Add to Lot Button: Instantly transfers the item into the POS Lot Calculator with 1 tap.\n' +
             '• WhatsApp Deal Button: Opens pre-formatted WhatsApp chat with Ali Malik or Ali Shan quoting the exact item and price.\n' +
             '• Favorites Bookmark: Tap the heart icon on any scrap part to pin it to your quick-access favorites list.', { lineGap: 2 });

    drawFooter(currentPage++);

    // ==========================================
    // PAGE 3: CLOUD SYNC & 30-DAY PRICE TRENDS
    // ==========================================
    doc.addPage();
    drawHeader();
    doc.moveDown(1);

    doc.fontSize(15).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('4. Firestore Cloud Sync & 30-Day Trends (کلاؤڈ سنک اور ریٹس ٹرینڈز)');
    doc.moveDown(0.4);

    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('A. Real-Time Firebase Firestore Cloud Sync:');
    doc.moveDown(0.2);
    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           'The app connects to Google Firebase Cloud Firestore, enabling instant synchronization between the shop administration ' +
           'and thousands of connected dealer devices across Pakistan without requiring manual app updates from app stores.\n\n' +
           '• Live Connection Indicator: Header displays green cloud icon when synced and real-time timestamp.\n' +
           '• Offline Persistence: If internet is unavailable in remote scrap yards, the app utilizes on-device SQLite & memory cache.\n' +
           '• Instant Refresh: Tap the Cloud icon in the top header to manually fetch latest rates in less than 1 second.',
           { align: 'justify', lineGap: 2.5 }
       );

    doc.moveDown(0.6);
    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('B. 30-Day Historical Trends & High/Low Analytics:');
    doc.moveDown(0.2);
    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           'The Trends screen provides professional stock-market grade price chart analysis for electronic scrap traders. ' +
           'It tracks daily price movements across all categories over 30 days.\n\n' +
           '• Interactive Chart: Smooth cubic curve visualizing price evolution with filled gradient area.\n' +
           '• Timeframe Filters: Toggle between 7 Days (Short term), 15 Days (Bi-weekly), and 30 Days (Monthly).\n' +
           '• 30-Day High, Low, and Net Change: Instantly shows the monthly peak and trough prices for timing bulk inventory liquidation.\n' +
           '• Share WhatsApp Trend Report: Generates a neatly formatted professional SMS/WhatsApp summary report of current market trends ' +
           'complete with dealer contacts and city multipliers to broadcast to wholesale suppliers.',
           { align: 'justify', lineGap: 2.5 }
       );

    doc.moveDown(0.6);
    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('C. Precious Metals Recovery Calculator:');
    doc.moveDown(0.2);
    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           'Integrated inside the Trends and Calculator modules is an advanced Precious Metals Yield Estimator. ' +
           'Based on chemical refinery assay averages, it calculates expected pure Gold, Silver, Palladium, and Copper recovery ' +
           'from your exact lot weight (e.g. 50 KG of mobile boards yields approx. 12.5g Gold, 100g Silver, and 4.2g Palladium).',
           { align: 'justify', lineGap: 2.5 }
       );

    drawFooter(currentPage++);

    // ==========================================
    // PAGE 4: POS LOT CALCULATOR & THERMAL RECEIPT
    // ==========================================
    doc.addPage();
    drawHeader();
    doc.moveDown(1);

    doc.fontSize(15).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('5. Smart Scrap Lot Calculator & Invoicing (لاٹ کیلکولیٹر اور رسید سازی)');
    doc.moveDown(0.4);

    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           'The Lot Calculator is the primary operational tool used during physical scrap purchasing at the shop counter or field purchases. ' +
           'It eliminates calculation errors, handles scrap contamination deductions, and produces verifiable invoices.',
           { align: 'justify', lineGap: 3 }
       );

    doc.moveDown(0.6);
    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('A. Dynamic Cart & Deduction Engine (نقص / کٹوتی):');
    doc.moveDown(0.2);
    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           '• Add Any Item: Select from verified rate list or enter custom scrap parts with custom quantities and unit prices.\n' +
           '• Automatic Weight & Piece Counting: Supports Pieces, Kilograms (KG), and Grams.\n' +
           '• Contamination Deduction (کٹوتی): In real scrap trading, motherboards often carry heavy steel shields, dust, or missing chips. ' +
           'The app features a dedicated deduction percentage slider (0% to 50%) that automatically subtracts waste weight from the gross total.\n' +
           '• Net Payable Calculation: Instantly updates Gross Total, Total Deductions, and Net Cash Payable.',
           { lineGap: 2.5 }
       );

    doc.moveDown(0.6);
    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('B. Customer Ledger & Khata Management (کھاتہ اور بقایا جات):');
    doc.moveDown(0.2);
    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           '• Customer Profiles: Store regular scrap sellers and technicians with Name, Mobile Number, City, and Shop Name.\n' +
           '• Khata Balance Tracking: Record cash paid, advance deposits, and outstanding credit balances (بقایا رقم).\n' +
           '• Transaction History: Invoices are permanently logged on-device with timestamps and itemized breakdowns.',
           { lineGap: 2.5 }
       );

    doc.moveDown(0.6);
    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('C. Printable Thermal Receipt Dialog (تھرمل پرنٹر رسید):');
    doc.moveDown(0.2);
    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           'Tap "Generate Receipt" to open a realistic, monospace thermal invoice preview tailored for standard 58mm and 80mm Bluetooth printers.\n' +
           '• Features Shop Branding: Malik Mobile IC Scrap Dealers header with Eid Gah Road Pakpattan address and contact numbers.\n' +
           '• Itemized Table: Lists Qty, Item Description, Deduction %, and Total PKR.\n' +
           '• Verification QR Code: Generates a scanned verification stamp containing the invoice ID and date.\n' +
           '• 1-Tap Share to WhatsApp: Sends a formatted text receipt directly to the seller\'s phone number.',
           { lineGap: 2.5 }
       );

    drawFooter(currentPage++);

    // ==========================================
    // PAGE 5: 1,776 IC DATABASE & CAMERA SCANNER
    // ==========================================
    doc.addPage();
    drawHeader();
    doc.moveDown(1);

    doc.fontSize(15).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('6. Mobile IC Database (1,776 Chips) & AI Camera Scanner (آئی سی چیکر)');
    doc.moveDown(0.4);

    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('A. Complete 1,776 IC Offline Database:');
    doc.moveDown(0.2);
    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           'The app includes the complete memory specification catalog extracted from mobileicchecker.com/ic/ bundled directly ' +
           'inside the app assets (1,673 entries in mobile_ic_checker_database.json, 8 in ic_shards, plus built-in entries for 1,776 distinct chips across 15+ manufacturers):\n\n' +
           '• Brands Included: Samsung, SK Hynix, Micron/SpecTek, SanDisk/WD, Toshiba/Kioxia, Kingston, Foresee, YMTC, Biwin, CXMT, Longsys, Rayson, SCY, Hosin Global, Apple Custom Silicon.\n' +
           '• Storage Capacities: From legacy 128MB/512MB/1GB up to modern 16GB, 32GB, 64GB, 128GB, 256GB, 512GB, 1TB, and 2TB UFS 4.0.\n' +
           '• Package Footprints: BGA-153 (eMMC/UFS), BGA-162, BGA-221 (eMCP), BGA-254 (uMCP combo with LPDDR), BGA-110 (Apple NVMe), BGA-499 (Laptop SSD).\n' +
           '• Instant Value Assessment: Displays verified scrap value in PKR based on gold wire density and flash memory generation.',
           { align: 'justify', lineGap: 2.5 }
       );

    doc.moveDown(0.6);
    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('B. Camera Chip Scanner with Dual AI & Heuristic Validation:');
    doc.moveDown(0.2);
    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           'Located on both the Rates screen and IC Checker screen, the camera scanner allows instant part number recognition:\n\n' +
           '1. On-Device ML Kit OCR: Reads laser-etched micro-text on the top surface of the IC chip in real time.\n' +
           '2. Dual AI Fallback (Gemini 4 Hydrogen / 3.5 Flash-Lite): When chips have solder flux, thermal paste residue, or partial scratches, ' +
           'the multimodal engine analyzes the visual chip shape, pin arrangement, and legible text fragments.\n' +
           '3. Zero False-Positive Noise Filter: Motherboard text (e.g. "MAIN PCB", "REV 1.0", "MADE IN CHINA", resistor codes) ' +
           'is strictly rejected. The scanner only accepts verified manufacturer part number structures (e.g. KM..., KL..., H9..., MT..., THG...).',
           { align: 'justify', lineGap: 2.5 }
       );

    drawFooter(currentPage++);

    // ==========================================
    // PAGE 6: ADMIN, THEMES, I18N & CONTACTS
    // ==========================================
    doc.addPage();
    drawHeader();
    doc.moveDown(1);

    doc.fontSize(15).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('7. Admin Panel, Day/Night Theme & Customization (ایڈمن، تھیم اور سیٹنگز)');
    doc.moveDown(0.4);

    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('A. Admin Control Center & Google Sign-In Protection:');
    doc.moveDown(0.2);
    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           '• Authorized Access: Admin panel is protected by verified Google Sign-In (Firebase Authentication & server-side admin allowlist). No static PINs are used. Customers use all live rates & IC tools without signing in.\n' +
           '• Live Price Editor: Update base rates, change PKR fluctuations, and edit high-low price spread bands.\n' +
           '• Broadcast Banner: Post live announcement messages to all app users (e.g. "Special high rates for 5G boards today!").\n' +
           '• Add Custom Scrap Items: Add newly emerging scrap products to the master catalog with custom names and grades.',
           { lineGap: 2.5 }
       );

    doc.moveDown(0.6);
    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('B. Day & Night Mode (ڈے اور نائٹ موڈ):');
    doc.moveDown(0.2);
    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           '• Day Mode (☀️ Light Theme): High-contrast crisp white background with emerald branding, optimized for outdoor daylight trading in Mandi yards.\n' +
           '• Night Mode (🌙 Dark Theme): Deep obsidian and slate background with neon accents, reducing eye fatigue during evening testing.\n' +
           '• 1-Tap Toggle: Switch themes instantly via the sun/moon icon in the top header or via the dedicated cards in Settings.',
           { lineGap: 2.5 }
       );

    doc.moveDown(0.6);
    doc.fontSize(11).font('Helvetica-Bold').fillColor(accentGold)
       .text('C. Bilingual Urdu & English Localization (اردو و انگلش زبان):');
    doc.moveDown(0.2);
    doc.fontSize(9.5).font('Helvetica').fillColor(darkSlate)
       .text(
           '• Instant Language Toggle: Switch the entire app interface between English and Urdu with one tap in the top header.\n' +
           '• Dual Names Subtitles: Option in Settings to show both English and Urdu names simultaneously on every scrap card (e.g. "5G Motherboards - فائیو جی اسمارٹ بورڈ").\n' +
           '• Compact Rate Formatting: Option to format figures (e.g. Rs. 18.5k instead of 18,500).',
           { lineGap: 2.5 }
       );

    doc.moveDown(0.8);
    // Footer Box with Contact Details
    doc.rect(40, doc.y, 515, 60).fillAndStroke('#FEF3C7', accentGold);
    const contactBoxY = doc.y + 8;
    doc.fontSize(10).font('Helvetica-Bold').fillColor('#92400E')
       .text('Direct Dealer Trade Contact (ملک موبائل آئی سی سکریپ ڈیلرز رابطہ):', 55, contactBoxY);
    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text('• Ali Malik: 0301-4243420 (Call & WhatsApp) | Ali Shan: 0305-7377774 (Call & WhatsApp)\n' +
             '• Malik Rizwan: 0309-6990628 | Address: Near Bank Alfalah Islamic, Eid Gah Road, Pakpattan\n' +
             '• For bulk dead motherboard lots, IC harvesting, and daily Mandi locking, contact us directly.', 55, contactBoxY + 14);

    drawFooter(currentPage);

    doc.end();

    stream.on('finish', () => {
        console.log('PDF successfully created at:', outputPath);
        // Copy to public and assets folder so it can be served or bundled
        try {
            if (!fs.existsSync(path.dirname(publicPath))) {
                fs.mkdirSync(path.dirname(publicPath), { recursive: true });
            }
            fs.copyFileSync(outputPath, publicPath);
            console.log('Copied to:', publicPath);

            if (!fs.existsSync(path.dirname(assetPath))) {
                fs.mkdirSync(path.dirname(assetPath), { recursive: true });
            }
            fs.copyFileSync(outputPath, assetPath);
            console.log('Copied to:', assetPath);
        } catch (e) {
            console.error('Error copying PDF:', e.message);
        }
    });
}

createPdfGuide();
