const fs = require('fs');
const path = require('path');
const PDFDocument = require('pdfkit');

function createHinglishPdf() {
    const doc = new PDFDocument({
        margin: 40,
        size: 'A4',
        info: {
            Title: 'Malik Mobile IC Scrap Dealers - Complete Feature & User Manual (Hinglish)',
            Author: 'Malik Mobile IC Scrap Dealers Pakpattan',
            Subject: 'Complete App Features and How They Work Guide in Roman Urdu / Hinglish'
        }
    });

    const artifactDir = '/.aistudio/artifacts/brain/56539724-2e21-4155-9dde-454f5bc7a698';
    if (!fs.existsSync(artifactDir)) {
        fs.mkdirSync(artifactDir, { recursive: true });
    }

    const artifactPath = path.join(artifactDir, 'Malik_Mobile_IC_App_Complete_Guide_Hinglish.pdf');
    const rootPath = path.join(__dirname, 'Malik_Mobile_IC_App_Complete_Guide_Hinglish.pdf');
    const publicPath = path.join(__dirname, 'public', 'Malik_Mobile_IC_App_Complete_Guide_Hinglish.pdf');

    const stream = fs.createWriteStream(rootPath);
    doc.pipe(stream);

    // Color Theme
    const emeraldPrimary = '#059669';
    const darkSlate = '#0F172A';
    const secondaryGray = '#475569';
    const accentGold = '#D97706';
    const lightBg = '#F8FAFC';
    const borderGray = '#CBD5E1';

    function drawHeader() {
        doc.rect(40, 30, 515, 4).fill(emeraldPrimary);
    }

    function drawFooter(pageNum) {
        doc.fontSize(8).fillColor(secondaryGray)
           .text('Malik Mobile IC Scrap Dealers • Eid Gah Road, Pakpattan Mandi • Contacts: 0301-4243420 / 0305-7377774', 40, 792, {
               align: 'left',
               width: 420
           });
        doc.fontSize(8).fillColor(emeraldPrimary)
           .text(`Page ${pageNum}`, 450, 792, {
               align: 'right',
               width: 105
           });
    }

    let pageNum = 1;

    // ==========================================
    // PAGE 1: TITLE & INTRODUCTION
    // ==========================================
    drawHeader();
    doc.moveDown(1.2);

    doc.fontSize(20).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('MALIK MOBILE IC SCRAP DEALERS PAKPATTAN', { align: 'center' });
    
    doc.fontSize(12).font('Helvetica-Bold').fillColor(darkSlate)
       .text('App Ka Mukammal User Manual Aur Tamam Features Ki Guide (Hinglish / Roman Urdu)', { align: 'center' });

    doc.moveDown(0.3);
    doc.fontSize(10).font('Helvetica').fillColor(accentGold)
       .text('Har Feature Kaise Kaam Karta Hai - Complete A to Z Detail Guide', { align: 'center' });

    doc.moveDown(0.6);

    // Profile Box
    doc.rect(40, doc.y, 515, 60).fillAndStroke(lightBg, borderGray);
    const boxY = doc.y + 7;
    doc.fontSize(9).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('Markazi Dukan & Mandi: ', 50, boxY, { continued: true })
       .font('Helvetica').fillColor(darkSlate)
       .text('Near Bank Alfalah Islamic, Eid Gah Road, Pakpattan Mandi, Punjab');

    doc.fontSize(9).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('Shop Owners & Deal Hotline: ', 50, boxY + 14, { continued: true })
       .font('Helvetica').fillColor(darkSlate)
       .text('Ali Malik (0301-4243420) | Ali Shan (0305-7377774) | Malik Rizwan (0309-6990628)');

    doc.fontSize(9).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('App Version & Features: ', 50, boxY + 28, { continued: true })
       .font('Helvetica').fillColor(darkSlate)
       .text('v3.1 (Build 9) - 1,776 ICs Database, Live Mandi Rates, AI Camera Scanner, Lot Calculator & Receipts');

    doc.y = boxY + 45;
    doc.moveDown(0.8);

    // Chapter 1: Introduction
    doc.fontSize(13).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('1. App Ka Taruf Aur Maqsad (Introduction & Overview)');
    doc.moveDown(0.2);
    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           'Yeh application khas tor par Pakistan ki Mobile Scrap Market, repair technicians, kabaar dealers aur lot khareedaron k liye design ki gai hai. ' +
           'Is app ka maqsad hai k mobile k dead motherboards, memory ICs (eMMC, eMCP, uMCP, UFS), laptop boards, processors aur qeemti metals k bilkul accurate wholesale rates ' +
           'har dealer ko har waqt live aur offline dastiyab hon. Is k sath sath counter par baith kar laakhon rupay k saude k waqt lot calculation, katoti (deductions) aur ' +
           'pukhta thermal receipt banana nihayat aasan ho jata hai.',
           { align: 'justify', lineGap: 2.5 }
       );

    doc.moveDown(0.6);
    // Chapter 2: Navigation
    doc.fontSize(13).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('2. App K Main 5 Tabs Aur Unka Istemal (Core Navigation)');
    doc.moveDown(0.2);

    const mainTabs = [
        { name: '1. Rates Tab (Rates Board):', desc: 'Is tab me tamam dead mobile motherboards, ICs, laptops, processors aur metals k taaza tareen khareed rates milte hain. Yahan se 1 tap se item lot calculator me shamil hoti hai aur dealer ko WhatsApp message bheja ja sakta hai.' },
        { name: '2. 30D Trends Tab (30 Rozah Rates Trends):', desc: 'Is tab me har item ka pichlay 30 din ka rate graph dikhaya jata hai. Market oper gai ya neechay, kab maal bechna faidamand hai, sab live charts se pata chalta hai.' },
        { name: '3. Center Green Floating Button (Lot Calculator):', desc: 'Neechay center me glowing button hai. Is par click karne se Lot Calculator khul jata hai jahan par khareedari ka hisaab, katoti aur slip banti hai.' },
        { name: '4. IC Decoder Tab (IC Checker):', desc: 'Mobile aur laptop ki memory chip ka number likhein ya camera se scan karein, yeh foran chip ki exact GB capacity (128MB se 2TB), RAM aur scrap qeemat batata hai.' },
        { name: '5. Malik IC Tab (Malik Mobile IC Profile):', desc: 'Pakpattan mandi k dealers Ali Malik aur Ali Shan k phone numbers, WhatsApp, shop location aur direct rate inquiry k liye ye tab hai.' }
    ];

    mainTabs.forEach(tab => {
        doc.fontSize(8.8).font('Helvetica-Bold').fillColor(emeraldPrimary)
           .text(tab.name + ' ', { continued: true })
           .font('Helvetica').fillColor(darkSlate)
           .text(tab.desc, { lineGap: 2 });
    });

    drawFooter(pageNum++);

    // ==========================================
    // PAGE 2: RATES BOARD & MANDI CITIES
    // ==========================================
    doc.addPage();
    drawHeader();
    doc.moveDown(1);

    doc.fontSize(14).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('3. Rates Board Aur Multi-Mandi System (Rates Kaise Dekhein)');
    doc.moveDown(0.3);

    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           'Rates Board par aate hi sab se oper Search Box milta hai jahan koi b motherboard ya IC ka naam likh kar search kiya ja sakta hai. ' +
           'Is k neechay 6 main categories hain jin par click kar k mukhtalif parts filter kiye ja sakte hain:',
           { align: 'justify', lineGap: 2.5 }
       );

    doc.moveDown(0.4);
    doc.fontSize(10.5).font('Helvetica-Bold').fillColor(accentGold)
       .text('A. 6 Hardware Scrap Categories:');
    doc.moveDown(0.2);

    const cats = [
        { t: '1. Mobile Boards:', d: '5G Android flagships (Rs. 1200 - 1800/piece), 4G Android boards (Rs. 500 - 850/piece), iPhone logic boards, China/Keypad boards (Rs. 45 - 95/piece).' },
        { t: '2. Laptops & MacBooks:', d: 'Core i3/i5/i7/i9 motherboards, Apple M1/M2 silicon boards, Server heavy PCBs jin me gold bonding zyada hoti hai.' },
        { t: '3. CPUs & Processors:', d: 'Ceramic Gold Top (Pentium Pro, 486 jin me gold yield bohat high hoti hai), Desktop green/black fiber CPUs, Server Xeon processors.' },
        { t: '4. RAM & Memory ICs:', d: 'Server ECC Gold Fingers RAM, DDR4/DDR5 laptop modules, khali memory ICs (UFS 3.1/4.0, eMMC).' },
        { t: '5. LCD & OLED Panels:', d: 'Samsung Super AMOLED dead displays, iPhone broken OLEDs jin ki flex cables par gold hota hai.' },
        { t: '6. Power & Precious Metals:', d: 'Dead Lithium phone batteries (Per KG rate), Gold wire bonding pins, Palladium MLCC capacitors, Copper wire.' }
    ];

    cats.forEach(c => {
        doc.fontSize(8.8).font('Helvetica-Bold').fillColor(emeraldPrimary)
           .text(c.t + ' ', { continued: true })
           .font('Helvetica').fillColor(darkSlate)
           .text(c.d, { lineGap: 2 });
    });

    doc.moveDown(0.5);
    doc.fontSize(10.5).font('Helvetica-Bold').fillColor(accentGold)
       .text('B. 8 Mandi Shehar Aur Price Multiplier (Apne Shehar Ka Rate):');
    doc.moveDown(0.2);

    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           'Har shehar me transport aur refinery k faaslay ki waja se scrap ka rate mukhtalif hota hai. ' +
           'App me shehar select karne se poori app k rates foran us shehar k mutabiq auto-adjust ho jate hain:\n' +
           '• Pakpattan (1.00x): Malik Mobile IC ka markazi rate (Base Benchmark).\n' +
           '• Lahore Hall Road (1.02x): +2% izafa (Bari wholesale mandi).\n' +
           '• Karachi Saddar (1.04x): +4% izafa (Bandaar-gaah aur refinery nazdeeq).\n' +
           '• Gujranwala Gondlanwala (1.01x): +1% izafa (Industrial metal hub).\n' +
           '• Rawalpindi Raja Bazar (0.99x): Northern market benchmark.\n' +
           '• Faisalabad Katchery Bazar (1.01x): Industrial collection rate.\n' +
           '• Multan Gol Bagh (0.99x): Southern Punjab collection.\n' +
           '• Peshawar Karkhano (0.97x): Border market rate.',
           { lineGap: 2.2 }
       );

    doc.moveDown(0.4);
    doc.fontSize(10.5).font('Helvetica-Bold').fillColor(accentGold)
       .text('C. High-Low Spread Aur Quick Buttons:');
    doc.moveDown(0.2);
    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           '• Price Spread (Kam se Zyada Range): Har card par "Rs. 1350 - Rs. 1600" likha hota hai taakay aapko pata ho market me kam se kam aur zyada se zyada kia chal raha hai.\n' +
           '• "Add to Lot" Button: 1 click karne se wo item Lot Calculator me jama ho jati hai.\n' +
           '• "WhatsApp Deal" Button: Is par click karne se foran Ali Malik ya Ali Shan ka WhatsApp khul jata hai jis me item ka naam aur rate pehle se likha hota hai.',
           { lineGap: 2.2 }
       );

    drawFooter(pageNum++);

    // ==========================================
    // PAGE 3: LOT CALCULATOR & INVOICING
    // ==========================================
    doc.addPage();
    drawHeader();
    doc.moveDown(1);

    doc.fontSize(14).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('4. Lot Calculator Aur Thermal Receipt (Hisaab Kitab Aur Slip)');
    doc.moveDown(0.3);

    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           'Jab b koi customer ya technician dukan par dead boards ya ICs bechne aata hai, to Lot Calculator me uska mukammal hisaab banta hai. ' +
           'Is feature ko chalane ka tareeqa nihayat aasan hai:',
           { align: 'justify', lineGap: 2.5 }
       );

    doc.moveDown(0.4);
    doc.fontSize(10.5).font('Helvetica-Bold').fillColor(accentGold)
       .text('A. Step-by-Step Lot Kaise Banayein:');
    doc.moveDown(0.2);

    const steps = [
        { s: 'Step 1: Item Shamil Karein:', d: 'Rates board se "Add to Lot" dabayein ya Calculator me ja kar "Add Custom Scrap Item" par click karein.' },
        { s: 'Step 2: Tadad (Quantity) Darj Karein:', d: 'Pieces (nug), Kilograms (KG), ya Grams me tadad likhein. Unit price khud ba khud Mandi rate se uth kar aati hai.' },
        { s: 'Step 3: Katoti / Nuqs Percentage (Deduction %):', d: 'Agar board par lohay ki patryan, jala hua hissa ya matti lagi ho to slider se 5%, 10% ya 15% katoti select karein. Calculator foran katoti minus kar k Net Total bana de ga.' },
        { s: 'Step 4: Customer Details Aur Khata:', d: 'Customer ka naam aur phone number likhein. Agar us ka pichla balance ya advance raqam ho to wo b darj ho jati hai.' },
        { s: 'Step 5: Generate Receipt:', d: 'Neechay "Generate Thermal Receipt" ka button dabayein.' }
    ];

    steps.forEach(st => {
        doc.fontSize(8.8).font('Helvetica-Bold').fillColor(emeraldPrimary)
           .text(st.s + ' ', { continued: true })
           .font('Helvetica').fillColor(darkSlate)
           .text(st.d, { lineGap: 2 });
    });

    doc.moveDown(0.5);
    doc.fontSize(10.5).font('Helvetica-Bold').fillColor(accentGold)
       .text('B. Thermal Receipt (Pukhta Slip) Ke Khusoosiyat:');
    doc.moveDown(0.2);
    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           '• Standard 58mm / 80mm Printer Format: Dukan k Bluetooth thermal printer par print karne k liye bilkul standard receipt banti hai.\n' +
           '• Dukan Ka Naam Aur Number: Malik Mobile IC Scrap Dealers, Eid Gah Road Pakpattan ka header aur contact numbers aate hain.\n' +
           '• Itemized Breakdown: Har item ki tadad, rate, katoti aur total raqam saaf likhi hoti hai.\n' +
           '• Verification QR Code: Receipt par verification QR code print hota hai jis se sauda tasdeeq shuda rehta hai.\n' +
           '• 1-Tap Share to WhatsApp: Receipt ki picture ya text message customer k WhatsApp par 1 click se send ho jata hai.',
           { lineGap: 2.2 }
       );

    doc.moveDown(0.5);
    doc.fontSize(10.5).font('Helvetica-Bold').fillColor(accentGold)
       .text('C. Gold & Precious Metals Yield Estimator:');
    doc.moveDown(0.2);
    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           'Calculator k andar ek qeemti calculator mojood hai jo aapke lot k wazan (maslan 20 KG ya 50 KG boards) se batata hai k ' +
           'chemical refinery se kitnay gram khalis Sona (Gold), Chandi (Silver), Palladium aur Taanba (Copper) nikalne ki umeed hai. ' +
           'Is se lot ki asal qeemat ka andaza foran ho jata hai.',
           { lineGap: 2.2 }
       );

    drawFooter(pageNum++);

    // ==========================================
    // PAGE 4: 1,776 IC DATABASE & CAMERA SCANNER
    // ==========================================
    doc.addPage();
    drawHeader();
    doc.moveDown(1);

    doc.fontSize(14).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('5. 1,776 Mobile IC Database Aur Camera Scanner (IC Checker)');
    doc.moveDown(0.3);

    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           'Aksar technicians aur kabaar walon ko dead board par lagi chip ka number dekh kar pata nahi chalta k yeh kitne GB ki hai ' +
           'aur is ka kabaar me kia rate hona chahiye. Malik Mobile IC App ne yeh masla mukammal hal kar diya hai.',
           { align: 'justify', lineGap: 2.5 }
       );

    doc.moveDown(0.4);
    doc.fontSize(10.5).font('Helvetica-Bold').fillColor(accentGold)
       .text('A. 1,776 ICs Ki Offline Database (mobileicchecker.com + Built-in):');
    doc.moveDown(0.2);
    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           'App me 1,776 distinct ICs pack ki gai hain (1,673 mobile_ic_checker_database.json + 8 ic_shards + built-in entries):\n' +
           '• 15+ Mashhoor Brands: Samsung, SK Hynix, Micron, SanDisk, Toshiba/Kioxia, Kingston, Foresee, YMTC, Biwin, CXMT, Longsys, Rayson, SCY, Apple Silicon.\n' +
           '• Mukammal GB Capacity: 128MB, 512MB, 1GB se le kar 16GB, 32GB, 64GB, 128GB, 256GB, 512GB, 1TB aur 2TB UFS 4.0 tak bilkul exact capacity.\n' +
           '• BGA Pin Package: BGA-153, BGA-162, BGA-221, BGA-254 (uMCP combo with RAM), BGA-110 (Apple NVMe), BGA-499 (Laptop SSD).\n' +
           '• Scrap Rate: Chip k gold wire aur flash generation k mutabiq Pakistani Rupay (PKR) me verified rate.',
           { lineGap: 2.2 }
       );

    doc.moveDown(0.5);
    doc.fontSize(10.5).font('Helvetica-Bold').fillColor(accentGold)
       .text('B. AI Camera Chip Scanner (Camera Se IC Scan Karein):');
    doc.moveDown(0.2);
    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           'IC Checker ya Rates tab par mojood Camera icon par click karein:\n' +
           '1. Camera Chip Par Rakhein: Camera IC k oper likhe laser number ko automatic detect karta hai.\n' +
           '2. ML Kit OCR Scanner: On-device scan kar k KM..., KL..., H9..., MT... jaise part numbers nikalta hai.\n' +
           '3. Gemini 4 Hydrogen / 3.5 Flash-Lite AI Engine: Agar chip gandi ho, flux laga ho ya number aadha mita ho, to server-side AI chip ki shape aur bachay hue hissay ko pehchan kar sahi model nikalta hai.\n' +
           '4. Zero False-Positive Filter: Motherboard par likhe aam alfaaz (maslan "MAIN PCB", "MADE IN CHINA", "REV 1.0") ko scanner reject kar deta hai taakay ghalat result na aaye.\n' +
           '5. Foran Result: Chip detect hote hi screen par chip ki company, exact GB, RAM, aur scrap rate saamne aa jata hai.',
           { lineGap: 2.2 }
       );

    doc.moveDown(0.5);
    doc.fontSize(10.5).font('Helvetica-Bold').fillColor(accentGold)
       .text('C. Manual Search Ka Tareeqa:');
    doc.moveDown(0.2);
    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           'Agar camera istemal na karna ho to search box me chip k pehle 4-5 huroof likhein (maslan "KM8V" ya "KLUDG" ya "H9HP"). ' +
           'App foran matching chips ki list dikha de gi jis par click kar k mukammal details dekhi ja sakti hain.',
           { lineGap: 2.2 }
       );

    drawFooter(pageNum++);

    // ==========================================
    // PAGE 5: 30D TRENDS, ADMIN, DAY/NIGHT & SETTINGS
    // ==========================================
    doc.addPage();
    drawHeader();
    doc.moveDown(1);

    doc.fontSize(14).font('Helvetica-Bold').fillColor(emeraldPrimary)
       .text('6. 30-Day Trends, Admin Panel, Day/Night Theme & Settings');
    doc.moveDown(0.3);

    doc.fontSize(10.5).font('Helvetica-Bold').fillColor(accentGold)
       .text('A. 30-Day Market Trends (Price Charts):');
    doc.moveDown(0.2);
    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           'Trends tab me ja kar aap Mobile, Laptop, CPU, RAM ya Metals ka graph dekh sakte hain:\n' +
           '• 7 Days, 15 Days, 30 Days k button se timeframe tabdeel karein.\n' +
           '• Monthly High aur Monthly Low dekh kar andaza lagayein k rate barh raha hai ya gir raha hai.\n' +
           '• "Share WhatsApp Trend Report" dabayein: Ek professional market summary text ban kar foran WhatsApp par share ho jata hai.',
           { lineGap: 2.2 }
       );

    doc.moveDown(0.5);
    doc.fontSize(10.5).font('Helvetica-Bold').fillColor(accentGold)
       .text('B. Admin Control Center (Dukan Ka Rate Badalna):');
    doc.moveDown(0.2);
    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           'Admin panel sirf authorized dealers k liye hai aur verified Google Sign-In (Firebase Authentication & server allowlist) se mehfooz hai:\n' +
           '• Koi static PIN nahi hai — sirf authorized Admin Google account se login hota hai. Customers ko login ki zaroorat nahi.\n' +
           '• Rate Tabdeel Karein: Kisi b item ka base price, low range, high range aur change (+/-) edit karein.\n' +
           '• Mandi Announcement: Screen par aane wala ailan (Broadcast message) edit karein (maslan "Aaj 5G boards ka special rate hai!").\n' +
           '• Naya Item Add Karein: Naye scrap parts aur unka rate add karein.',
           { lineGap: 2.2 }
       );

    doc.moveDown(0.5);
    doc.fontSize(10.5).font('Helvetica-Bold').fillColor(accentGold)
       .text('C. Day & Night Mode (Theme Selection):');
    doc.moveDown(0.2);
    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           '• Day Mode (☀️ Light Theme): Dukan par ya din ki dhoop me saaf dekhne k liye roshan white aur emerald theme.\n' +
           '• Night Mode (🌙 Dark Theme): Raat k waqt aankhon k aaraam k liye deep dark slate theme.\n' +
           '• Top Header me Suraj/Chand ka icon dabayein ya Settings me ja kar Day/Night card select karein. Setting hamesha mehfooz rehti hai.',
           { lineGap: 2.2 }
       );

    doc.moveDown(0.5);
    doc.fontSize(10.5).font('Helvetica-Bold').fillColor(accentGold)
       .text('D. Language (Urdu / English) & Display Settings:');
    doc.moveDown(0.2);
    doc.fontSize(9).font('Helvetica').fillColor(darkSlate)
       .text(
           '• Header me "EN / اردو" button se foran poori app ki zuban tabdeel ho jati hai.\n' +
           '• Settings me "Dual Subtitles" on karne se har part par English aur Urdu dono naam aate hain.\n' +
           '• "Compact Numbers" on karne se 18,500 ki jagah 18.5k likha nazar aata hai.',
           { lineGap: 2.2 }
       );

    doc.moveDown(0.6);
    // Final Dealer Contacts Box
    doc.rect(40, doc.y, 515, 55).fillAndStroke('#FEF3C7', accentGold);
    const endBoxY = doc.y + 6;
    doc.fontSize(9.5).font('Helvetica-Bold').fillColor('#92400E')
       .text('Malik Mobile IC Scrap Dealers Pakpattan - Direct Trade Hotline:', 50, endBoxY);
    doc.fontSize(8.5).font('Helvetica').fillColor(darkSlate)
       .text('• Ali Malik: 0301-4243420 (Call & WhatsApp) | Ali Shan: 0305-7377774 (Call & WhatsApp)\n' +
             '• Malik Rizwan: 0309-6990628 | Dukan Address: Near Bank Alfalah Islamic, Eid Gah Road, Pakpattan Mandi\n' +
             '• Kisi b qisam k dead mobile motherboards, bulk IC lots ya scrap inquiry k liye hum se rabta karein.', 50, endBoxY + 13);

    drawFooter(pageNum);

    doc.end();

    stream.on('finish', () => {
        console.log('Hinglish PDF generated successfully at:', rootPath);
        try {
            fs.copyFileSync(rootPath, artifactPath);
            console.log('Copied to artifact:', artifactPath);
            fs.copyFileSync(rootPath, publicPath);
            console.log('Copied to public:', publicPath);
        } catch (e) {
            console.error('Copy error:', e.message);
        }
    });
}

createHinglishPdf();
