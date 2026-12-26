(function () {
  "use strict";

  const DATA = window.MALIK_DATA || {
    appVersion: "3.1",
    buildNumber: 9,
    dealers: [],
    cities: [],
    rates: [],
    ics: [],
    location: "Near Bank Alfalah Islamic, Eid Gah Road, Pakpattan",
    locationUr: "نزد بینک الفلاح اسلامک، عید گاہ روڈ، پاکپتن"
  };

  const I18N = {
    en: {
      brandPrefix: "MALIK",
      brandSuffix: "IC",
      navRates: "Rates",
      navIc: "IC Search",
      navCalc: "Calculator",
      navApp: "App v3.1",
      navContact: "Contact",
      heroBadge: "Pakpattan Mandi · App v3.1 Now Available",
      heroTitle: "Simple, Honest Mobile Scrap Rates & IC Checker",
      heroSubtitle: "Check daily mobile motherboard, eMCP, UFS & laptop scrap rates, verify 1,400+ memory IC part numbers in seconds, and estimate your lot payout right from your phone.",
      heroDownload: "Get Android App v3.1",
      heroViewRates: "Check Scrap Rates",
      statRates: "Scrap Items",
      statIcs: "ICs in App",
      statCities: "Mandi Cities",
      shopFull: "Malik Mobile IC Scrap Dealers",
      heroWa: "WhatsApp",
      ratesHeading: "Scrap Rate List",
      ratesNote: "Reference rates from Pakpattan Mandi catalog. For today's live updated rates & bulk deals, install the app or message on WhatsApp.",
      rateSearchPlaceholder: "Search boards, eMCP, laptop, battery...",
      noRatesFound: "No scrap items match your search.",
      icHeading: "Quick IC Part Lookup",
      icSub: "Search 1,421 verified eMMC, eMCP, UFS & uMCP part numbers to check specs, storage GB, RAM & BGA package. Ask today's buying rate directly on WhatsApp.",
      icRateHiddenBadge: "Rates confirmed on WhatsApp",
      icSearchPlaceholder: "Type IC code (e.g. KMQE, KM8V, H9HQ, MT29, 128GB)...",
      loadMore: "Show More ICs",
      calcHeading: "Easy Lot Calculator",
      calcSub: "Tap \"+ Add\" on any rate above or add items manually below to get an instant PKR estimate and send it on WhatsApp.",
      clearLot: "Clear Lot",
      addBtn: "+ Add",
      lotEmpty: "Your lot is empty. Select an item above or tap \"+ Add\" on any scrap rate card.",
      estimatedTotal: "Estimated Total",
      totalItems: "Items",
      sendLotWa: "Send Estimate on WhatsApp",
      finalRateNote: "Final payable amount is confirmed after physical board/IC inspection.",
      appBadge: "Android App · v3.1 (Build 9)",
      appHeading: "Simple Like AP Scrap — Powerful Like a Pro Desk",
      appSub: "Built especially for mobile repair shops and scrap dealers across Pakistan. Turn on Simple View for a calm, effortless rate list — or switch to full tools anytime.",
      feat1Title: "Live Cloud Rates & Alerts",
      feat1Desc: "Instant updates for Pakpattan, Lahore, Karachi, Multan & more.",
      feat2Title: "Camera IC Scanner (1,776+ Chips)",
      feat2Desc: "Point your camera at laser-etched eMMC/UFS chips for offline decoding.",
      feat3Title: "Simple Mode & Easy Lot Hisab",
      feat3Desc: "Clean screen with zero clutter, bilingual Urdu & English support.",
      feat4Title: "30-Day Trends & Direct WhatsApp",
      feat4Desc: "Track price movement and send board photos directly to dealers.",
      downloadApkBtn: "Request Latest APK on WhatsApp",
      githubBtn: "GitHub Releases",
      step1Title: "Get the APK",
      step1Desc: "Request the official Malik Mobile IC v3.1 APK on WhatsApp or download from GitHub Releases.",
      step2Title: "Allow Install",
      step2Desc: "Tap the downloaded file and allow \"Install from this source\" when Android asks.",
      step3Title: "Check Live Rates",
      step3Desc: "Open the app in clean Simple View — choose English or Urdu and start checking rates.",
      contactHeading: "Contact Our Desk",
      footerTagline: "Wholesale Mobile Motherboard & IC Scrap Dealers · Pakpattan, Pakistan",
      privacyLink: "Privacy Policy",
      allRights: "All rights reserved.",
      sellWa: "Sell / Rate",
      askRateWa: "Ask Rate on WhatsApp",
      callBtn: "Call",
      whatsappBtn: "WhatsApp",
      addedToast: "Added to Lot Calculator",
      clearedToast: "Lot cleared",
      emptyLotToast: "Add at least one item first",
      categories: {
        ALL: "All",
        MOBILES: "Mobiles",
        LAPTOPS: "Laptops",
        CPU: "CPUs",
        RAM: "RAM & ICs",
        LCD_PANELS: "LCD Panels",
        POWER_METALS: "Batteries & Metals"
      }
    },
    ur: {
      brandPrefix: "ملک",
      brandSuffix: "آئی سی",
      navRates: "ریٹس",
      navIc: "آئی سی سرچ",
      navCalc: "حساب",
      navApp: "ایپ v3.1",
      navContact: "رابطہ",
      heroBadge: "پاکپتن منڈی · ایپ v3.1 دستیاب ہے",
      heroTitle: "سادہ اور آسان موبائل کباڑ ریٹس اور آئی سی چیکر",
      heroSubtitle: "موبائل مدر بورڈ، ای ایم سی پی، یو ایف ایس اور لیپ ٹاپ کے روزانہ ریٹس دیکھیں، 1,400 سے زائد آئی سی نمبرز کی تفصیل چیک کریں اور فوراً لاٹ کا حساب لگائیں۔",
      heroDownload: "اینڈرائیڈ ایپ v3.1 حاصل کریں",
      heroViewRates: "کباڑ ریٹس دیکھیں",
      statRates: "کباڑ آئٹمز",
      statIcs: "ایپ میں آئی سیز",
      statCities: "منڈی شہر",
      shopFull: "ملک موبائل آئی سی اسکریپ ڈیلرز",
      heroWa: "واٹس ایپ",
      ratesHeading: "کباڑ ریٹ لسٹ",
      ratesNote: "یہ پاکپتن منڈی کے حوالہ جاتی ریٹس ہیں۔ آج کے تازہ لائیو ریٹس اور بلک ڈیلز کے لیے ایپ انسٹال کریں یا واٹس ایپ پر رابطہ کریں۔",
      rateSearchPlaceholder: "بورڈ، eMCP، لیپ ٹاپ، بیٹری تلاش کریں...",
      noRatesFound: "کوئی آئٹم نہیں ملا۔",
      icHeading: "آئی سی پارٹ نمبر چیکر",
      icSub: "1,421 ویریفائیڈ eMMC، eMCP، UFS اور uMCP آئی سیز کی GB، RAM اور BGA تفصیل دیکھیں۔ تازہ ریٹ واٹس ایپ پر پوچھیں۔",
      icRateHiddenBadge: "ریٹ واٹس ایپ پر معلوم کریں",
      icSearchPlaceholder: "آئی سی کوڈ لکھیں (مثلاً KMQE, KM8V, H9HQ, 128GB)...",
      loadMore: "مزید آئی سیز دکھائیں",
      calcHeading: "آسان لاٹ کیلکولیٹر",
      calcSub: "اوپر کسی بھی ریٹ پر \"+ Add\" دبائیں یا نیچے آئٹم شامل کریں اور اندازاً رقم نکال کر واٹس ایپ پر بھیجیں۔",
      clearLot: "لاٹ صاف کریں",
      addBtn: "+ شامل کریں",
      lotEmpty: "لاٹ خالی ہے۔ اوپر سے آئٹم منتخب کریں یا ریٹ کارڈ پر \"+ Add\" دبائیں۔",
      estimatedTotal: "اندازاً کل رقم",
      totalItems: "آئٹمز",
      sendLotWa: "تخمینہ واٹس ایپ پر بھیجیں",
      finalRateNote: "حتمی رقم مال کی فزیکل چیکنگ کے بعد طے ہو گی۔",
      appBadge: "اینڈرائیڈ ایپ · v3.1 (بلڈ 9)",
      appHeading: "AP Scrap کی طرح سادہ — ہر دکاندار کے لیے آسان",
      appSub: "پاکستان بھر کے موبائل ریپیئررز اور کباڑ ڈیلرز کے لیے تیار کردہ۔ سادہ ویو آن رکھیں یا ضرورت پر فل ٹولز استعمال کریں۔",
      feat1Title: "لائیو کلاؤڈ ریٹس اور الرٹس",
      feat1Desc: "پاکپتن، لاہور، کراچی، ملتان اور دیگر شہروں کی فوری اپڈیٹس۔",
      feat2Title: "کیمرہ آئی سی اسکینر (1,776+ چپس)",
      feat2Desc: "آئی سی کی تصویر لیں اور آف لائن GB و تفصیل معلوم کریں۔",
      feat3Title: "سادہ موڈ اور آسان حساب",
      feat3Desc: "بغیر کسی الجھن کے صاف اسکرین، اردو اور انگریزی دونوں میں۔",
      feat4Title: "30 دن کے ٹرینڈز اور واٹس ایپ رابطہ",
      feat4Desc: "مارکیٹ کی حرکت دیکھیں اور براہ راست مال کی تصویر بھیجیں۔",
      downloadApkBtn: "واٹس ایپ پر تازہ APK منگوائیں",
      githubBtn: "GitHub Releases",
      step1Title: "APK حاصل کریں",
      step1Desc: "واٹس ایپ یا GitHub Releases سے Malik Mobile IC v3.1 APK ڈاؤنلوڈ کریں۔",
      step2Title: "انسٹال کی اجازت دیں",
      step2Desc: "فائل کھولیں اور اینڈرائیڈ پوچھنے پر Install کی اجازت دیں۔",
      step3Title: "لائیو ریٹس دیکھیں",
      step3Desc: "سادہ ویو میں ایپ کھولیں، زبان منتخب کریں اور ریٹس چیک کریں۔",
      contactHeading: "ہمارے ڈیسک سے رابطہ کریں",
      footerTagline: "ہول سیل موبائل مدر بورڈ اور آئی سی اسکریپ ڈیلرز · پاکپتن، پاکستان",
      privacyLink: "پرائیویسی پالیسی",
      allRights: "تمام حقوق محفوظ ہیں۔",
      sellWa: "بیچیں / ریٹ",
      askRateWa: "واٹس ایپ پر ریٹ پوچھیں",
      callBtn: "کال",
      whatsappBtn: "واٹس ایپ",
      addedToast: "لاٹ کیلکولیٹر میں شامل ہو گیا",
      clearedToast: "لاٹ صاف ہو گیا",
      emptyLotToast: "پہلے کم از کم ایک آئٹم شامل کریں",
      categories: {
        ALL: "تمام",
        MOBILES: "موبائل بورڈز",
        LAPTOPS: "لیپ ٹاپ",
        CPU: "سی پی یو",
        RAM: "ریم و آئی سی",
        LCD_PANELS: "ایل سی ڈی",
        POWER_METALS: "بیٹری و میٹل"
      }
    }
  };

  let state = {
    lang: localStorage.getItem("malik_lang") || "en",
    theme: localStorage.getItem("malik_theme") || "light",
    cityId: "PAKPATTAN",
    category: "ALL",
    rateQuery: "",
    icQuery: "",
    icLimit: 18,
    lot: loadLot()
  };

  function loadLot() {
    try {
      const parsed = JSON.parse(localStorage.getItem("malik_lot") || "[]");
      return Array.isArray(parsed) ? parsed : [];
    } catch (_) {
      return [];
    }
  }

  function saveLot() {
    try {
      localStorage.setItem("malik_lot", JSON.stringify(state.lot));
    } catch (_) {}
  }

  function t(key) {
    return (I18N[state.lang] && I18N[state.lang][key]) || I18N.en[key] || key;
  }

  function formatPkr(value) {
    const n = Number.isFinite(value) ? Math.round(value) : 0;
    return "Rs. " + n.toLocaleString("en-PK");
  }

  function buildWaUrl(waNumber, message) {
    const cleanNum = String(waNumber || "923014243420").replace(/[^\d]/g, "");
    return "https://wa.me/" + cleanNum + "?text=" + encodeURIComponent(message);
  }

  function primaryWa() {
    const d = DATA.dealers && DATA.dealers[1] ? DATA.dealers[1] : DATA.dealers[0];
    return d ? d.wa : "923014243420";
  }

  function currentCityName() {
    const c = (DATA.cities || []).find((x) => x.id === state.cityId);
    if (!c) return "Pakpattan";
    return state.lang === "ur" ? c.urduName : c.name;
  }

  function showToast(msg) {
    const el = document.getElementById("toast");
    if (!el) return;
    el.textContent = msg;
    el.hidden = false;
    clearTimeout(showToast._timer);
    showToast._timer = setTimeout(() => {
      el.hidden = true;
    }, 2200);
  }

  function applyTheme() {
    document.documentElement.setAttribute("data-theme", state.theme);
    const sun = document.getElementById("themeIconSun");
    const moon = document.getElementById("themeIconMoon");
    if (sun && moon) {
      sun.hidden = state.theme === "dark";
      moon.hidden = state.theme !== "dark";
    }
  }

  function applyLanguage() {
    document.documentElement.lang = state.lang;
    document.documentElement.dir = state.lang === "ur" ? "rtl" : "ltr";

    const langBtn = document.getElementById("langToggle");
    if (langBtn) langBtn.textContent = state.lang === "ur" ? "EN" : "اردو";

    document.querySelectorAll("[data-i18n]").forEach((el) => {
      const k = el.getAttribute("data-i18n");
      el.textContent = t(k);
    });
    document.querySelectorAll("[data-i18n-placeholder]").forEach((el) => {
      const k = el.getAttribute("data-i18n-placeholder");
      el.setAttribute("placeholder", t(k));
    });

    const locText = state.lang === "ur" ? DATA.locationUr : DATA.location;
    const heroLoc = document.getElementById("heroLocationText");
    const contactAddr = document.getElementById("contactAddress");
    if (heroLoc) heroLoc.textContent = locText;
    if (contactAddr) contactAddr.textContent = locText;

    const heroWa = document.getElementById("heroWaBtn");
    if (heroWa) {
      heroWa.href = buildWaUrl(primaryWa(), "Salam Malik Mobile IC! Please share today's live scrap rates.");
    }
    const apkWa = document.getElementById("apkRequestWaBtn");
    if (apkWa) {
      apkWa.href = buildWaUrl(primaryWa(), "Salam Malik Mobile IC! Please send the latest Android App v3.1 APK link.");
    }

    renderCitySelect();
    renderCategoryChips();
    renderRates();
    renderIcs();
    renderCalcSelect();
    renderLot();
    renderDealers();
  }

  function renderCitySelect() {
    const sel = document.getElementById("citySelect");
    if (!sel) return;
    sel.textContent = "";
    (DATA.cities || []).forEach((city) => {
      const opt = document.createElement("option");
      opt.value = city.id;
      opt.textContent = state.lang === "ur" ? `${city.urduName} منڈی` : `${city.name} Mandi`;
      if (city.id === state.cityId) opt.selected = true;
      sel.appendChild(opt);
    });
  }

  function renderCategoryChips() {
    const row = document.getElementById("categoryChips");
    if (!row) return;
    row.textContent = "";
    const cats = ["ALL", "MOBILES", "LAPTOPS", "CPU", "RAM", "LCD_PANELS", "POWER_METALS"];
    cats.forEach((cat) => {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "cat-chip" + (state.category === cat ? " active" : "");
      btn.textContent = (I18N[state.lang].categories && I18N[state.lang].categories[cat]) || cat;
      btn.addEventListener("click", () => {
        state.category = cat;
        renderCategoryChips();
        renderRates();
      });
      row.appendChild(btn);
    });
  }

  function renderRates() {
    const grid = document.getElementById("ratesGrid");
    const empty = document.getElementById("ratesEmpty");
    const statCount = document.getElementById("statRateCount");
    if (!grid) return;

    const all = DATA.rates || [];
    if (statCount) statCount.textContent = String(all.length);

    const q = state.rateQuery.trim().toLowerCase();
    const filtered = all.filter((item) => {
      const matchCat = state.category === "ALL" || item.category === state.category;
      const matchQ =
        !q ||
        item.name.toLowerCase().includes(q) ||
        (item.urduName || "").toLowerCase().includes(q) ||
        (item.grade || "").toLowerCase().includes(q);
      return matchCat && matchQ;
    });

    grid.textContent = "";
    if (empty) empty.hidden = filtered.length > 0;

    filtered.forEach((item) => {
      const card = document.createElement("article");
      card.className = "rate-card" + (item.hot ? " hot" : "");

      const top = document.createElement("div");
      top.className = "rate-top";
      const titleBox = document.createElement("div");
      const nameEl = document.createElement("div");
      nameEl.className = "rate-name";
      nameEl.textContent = item.name;
      titleBox.appendChild(nameEl);
      if (item.urduName) {
        const urduEl = document.createElement("div");
        urduEl.className = "rate-urdu";
        urduEl.textContent = item.urduName;
        titleBox.appendChild(urduEl);
      }
      top.appendChild(titleBox);
      if (item.hot) {
        const badge = document.createElement("span");
        badge.className = "hot-tag";
        badge.textContent = "HOT";
        top.appendChild(badge);
      }
      card.appendChild(top);

      const priceRow = document.createElement("div");
      priceRow.className = "rate-price-row";
      const priceWrap = document.createElement("div");
      const priceEl = document.createElement("span");
      priceEl.className = "rate-price";
      priceEl.textContent = formatPkr(item.pricePkr);
      const unitEl = document.createElement("span");
      unitEl.className = "rate-unit";
      unitEl.textContent = " / " + item.unit;
      priceWrap.appendChild(priceEl);
      priceWrap.appendChild(unitEl);
      priceRow.appendChild(priceWrap);

      const trend = document.createElement("span");
      if (item.changePkr > 0) {
        trend.className = "trend-pill trend-up";
        trend.textContent = `+Rs. ${item.changePkr}`;
      } else if (item.changePkr < 0) {
        trend.className = "trend-pill trend-down";
        trend.textContent = `-Rs. ${Math.abs(item.changePkr)}`;
      } else {
        trend.className = "trend-pill trend-flat";
        trend.textContent = state.lang === "ur" ? "مستحکم" : "Stable";
      }
      priceRow.appendChild(trend);
      card.appendChild(priceRow);

      const actions = document.createElement("div");
      actions.className = "rate-actions";

      const addBtn = document.createElement("button");
      addBtn.type = "button";
      addBtn.className = "mini-btn";
      addBtn.textContent = t("addBtn");
      addBtn.addEventListener("click", () => {
        addToLot(item, 1);
      });

      const waLink = document.createElement("a");
      waLink.className = "mini-btn wa";
      waLink.target = "_blank";
      waLink.rel = "noopener noreferrer";
      waLink.textContent = t("sellWa");
      waLink.href = buildWaUrl(
        primaryWa(),
        `Salam Malik Mobile IC!\nCity: ${currentCityName()}\nItem: ${item.name}\nReference rate: ${formatPkr(item.pricePkr)} / ${item.unit}\nPlease share today's live buying rate.`
      );

      actions.appendChild(addBtn);
      actions.appendChild(waLink);
      card.appendChild(actions);

      grid.appendChild(card);
    });
  }

  function renderIcs() {
    const grid = document.getElementById("icGrid");
    const countEl = document.getElementById("icResultCount");
    const moreBtn = document.getElementById("icLoadMoreBtn");
    if (!grid) return;

    const q = state.icQuery.trim().toLowerCase();
    const all = DATA.ics || [];
    const matched = !q
      ? all
      : all.filter(
          (ic) =>
            ic.p.toLowerCase().includes(q) ||
            ic.m.toLowerCase().includes(q) ||
            ic.t.toLowerCase().includes(q) ||
            ic.r.toLowerCase().includes(q) ||
            ic.pkg.toLowerCase().includes(q)
        );

    const visible = matched.slice(0, state.icLimit);
    if (countEl) {
      countEl.textContent =
        state.lang === "ur"
          ? `${visible.length} / ${matched.length} آئی سی دکھائے جا رہے ہیں`
          : `Showing ${visible.length} of ${matched.length} verified ICs`;
    }
    if (moreBtn) {
      moreBtn.hidden = visible.length >= matched.length;
    }

    grid.textContent = "";
    visible.forEach((ic) => {
      const card = document.createElement("article");
      card.className = "ic-card";

      const code = document.createElement("div");
      code.className = "ic-code";
      code.textContent = ic.p;
      card.appendChild(code);

      const mfg = document.createElement("div");
      mfg.className = "ic-mfg";
      mfg.textContent = `${ic.m} · ${ic.t}`;
      card.appendChild(mfg);

      const specs = document.createElement("div");
      specs.className = "ic-specs";
      const cap = document.createElement("span");
      cap.className = "spec-pill cap";
      cap.textContent = ic.r;
      specs.appendChild(cap);

      if (ic.ram && ic.ram !== "N/A") {
        const ram = document.createElement("span");
        ram.className = "spec-pill";
        ram.textContent = `RAM: ${ic.ram}`;
        specs.appendChild(ram);
      }
      if (ic.pkg) {
        const pkg = document.createElement("span");
        pkg.className = "spec-pill";
        pkg.textContent = ic.pkg;
        specs.appendChild(pkg);
      }
      card.appendChild(specs);

      const waBtn = document.createElement("a");
      waBtn.className = "mini-btn wa";
      waBtn.target = "_blank";
      waBtn.rel = "noopener noreferrer";
      waBtn.textContent = t("askRateWa");
      waBtn.href = buildWaUrl(
        primaryWa(),
        `Salam Malik Mobile IC!\nPlease confirm today's rate for IC: ${ic.p} (${ic.r}${ic.ram && ic.ram !== "N/A" ? ", " + ic.ram : ""}, ${ic.pkg}).`
      );
      card.appendChild(waBtn);

      grid.appendChild(card);
    });
  }

  function renderCalcSelect() {
    const sel = document.getElementById("calcItemSelect");
    if (!sel) return;
    const prev = sel.value;
    sel.textContent = "";
    (DATA.rates || []).forEach((item) => {
      const opt = document.createElement("option");
      opt.value = item.id;
      opt.textContent = `${item.name} — ${formatPkr(item.pricePkr)}/${item.unit}`;
      sel.appendChild(opt);
    });
    if (prev) sel.value = prev;
  }

  function addToLot(item, qty) {
    const cleanQty = Number(qty);
    if (!Number.isFinite(cleanQty) || cleanQty <= 0) return;
    const existing = state.lot.find((x) => x.id === item.id);
    if (existing) {
      existing.qty = Math.round((existing.qty + cleanQty) * 100) / 100;
    } else {
      state.lot.push({
        id: item.id,
        name: item.name,
        unit: item.unit,
        pricePkr: item.pricePkr,
        qty: Math.round(cleanQty * 100) / 100
      });
    }
    saveLot();
    renderLot();
    showToast(t("addedToast"));
  }

  function renderLot() {
    const list = document.getElementById("lotList");
    const empty = document.getElementById("lotEmpty");
    const totalEl = document.getElementById("lotTotal");
    const countEl = document.getElementById("lotItemCount");
    const navCount = document.getElementById("navCartCount");
    const cityNote = document.getElementById("lotCityNote");

    if (!list) return;
    list.textContent = "";

    let total = 0;
    state.lot.forEach((row, idx) => {
      const lineTotal = row.qty * row.pricePkr;
      total += lineTotal;

      const el = document.createElement("div");
      el.className = "lot-row";

      const info = document.createElement("div");
      const title = document.createElement("strong");
      title.textContent = row.name;
      const meta = document.createElement("small");
      meta.textContent = `${formatPkr(row.pricePkr)} / ${row.unit}`;
      info.appendChild(title);
      info.appendChild(meta);

      const stepper = document.createElement("div");
      stepper.className = "qty-stepper";
      const minus = document.createElement("button");
      minus.type = "button";
      minus.textContent = "−";
      minus.setAttribute("aria-label", "Decrease quantity");
      minus.addEventListener("click", () => {
        if (row.qty <= 1) {
          state.lot.splice(idx, 1);
        } else {
          row.qty = Math.round((row.qty - 1) * 100) / 100;
        }
        saveLot();
        renderLot();
      });
      const qtyTxt = document.createElement("span");
      qtyTxt.textContent = String(row.qty);
      const plus = document.createElement("button");
      plus.type = "button";
      plus.textContent = "+";
      plus.setAttribute("aria-label", "Increase quantity");
      plus.addEventListener("click", () => {
        row.qty = Math.round((row.qty + 1) * 100) / 100;
        saveLot();
        renderLot();
      });
      stepper.appendChild(minus);
      stepper.appendChild(qtyTxt);
      stepper.appendChild(plus);

      const sub = document.createElement("strong");
      sub.textContent = formatPkr(lineTotal);

      const del = document.createElement("button");
      del.type = "button";
      del.className = "icon-btn";
      del.textContent = "✕";
      del.setAttribute("aria-label", "Remove item");
      del.addEventListener("click", () => {
        state.lot.splice(idx, 1);
        saveLot();
        renderLot();
      });

      el.appendChild(info);
      el.appendChild(stepper);
      el.appendChild(sub);
      el.appendChild(del);
      list.appendChild(el);
    });

    if (empty) empty.hidden = state.lot.length > 0;
    if (totalEl) totalEl.textContent = formatPkr(total);
    if (countEl) countEl.textContent = String(state.lot.length);
    if (navCount) navCount.textContent = String(state.lot.length);
    if (cityNote) {
      cityNote.textContent =
        state.lang === "ur"
          ? `${currentCityName()} منڈی تخمینہ (حوالہ جاتی ریٹس)`
          : `${currentCityName()} Mandi Reference Estimate`;
    }
  }

  function renderDealers() {
    const grid = document.getElementById("dealersGrid");
    if (!grid) return;
    grid.textContent = "";

    (DATA.dealers || []).forEach((d) => {
      const card = document.createElement("article");
      card.className = "dealer-card";

      const title = document.createElement("h3");
      title.textContent = state.lang === "ur" ? d.urduName : d.name;
      card.appendChild(title);

      const phone = document.createElement("div");
      phone.className = "dealer-phone";
      phone.textContent = d.phone;
      card.appendChild(phone);

      const row = document.createElement("div");
      row.className = "rate-actions";

      const call = document.createElement("a");
      call.className = "mini-btn";
      call.href = "tel:" + String(d.phone).replace(/[^\d+]/g, "");
      call.textContent = t("callBtn");

      const wa = document.createElement("a");
      wa.className = "mini-btn wa";
      wa.target = "_blank";
      wa.rel = "noopener noreferrer";
      wa.href = buildWaUrl(d.wa, `Salam ${d.name} bhai (Malik Mobile IC)! I want to sell scrap / ask today's rate.`);
      wa.textContent = t("whatsappBtn");

      row.appendChild(call);
      row.appendChild(wa);
      card.appendChild(row);
      grid.appendChild(card);
    });
  }

  function wireEvents() {
    document.getElementById("themeToggle")?.addEventListener("click", () => {
      state.theme = state.theme === "dark" ? "light" : "dark";
      localStorage.setItem("malik_theme", state.theme);
      applyTheme();
    });

    document.getElementById("langToggle")?.addEventListener("click", () => {
      state.lang = state.lang === "en" ? "ur" : "en";
      localStorage.setItem("malik_lang", state.lang);
      applyLanguage();
    });

    document.getElementById("citySelect")?.addEventListener("change", (e) => {
      state.cityId = e.target.value;
      renderRates();
      renderLot();
    });

    document.getElementById("rateSearch")?.addEventListener("input", (e) => {
      state.rateQuery = e.target.value || "";
      renderRates();
    });

    document.getElementById("icSearchInput")?.addEventListener("input", (e) => {
      state.icQuery = e.target.value || "";
      state.icLimit = 18;
      renderIcs();
    });

    document.getElementById("icLoadMoreBtn")?.addEventListener("click", () => {
      state.icLimit += 24;
      renderIcs();
    });

    document.getElementById("calcAddBtn")?.addEventListener("click", () => {
      const sel = document.getElementById("calcItemSelect");
      const qtyInput = document.getElementById("calcQtyInput");
      const item = (DATA.rates || []).find((x) => x.id === sel.value);
      if (item) {
        addToLot(item, qtyInput.value || 1);
      }
    });

    document.getElementById("clearLotBtn")?.addEventListener("click", () => {
      state.lot = [];
      saveLot();
      renderLot();
      showToast(t("clearedToast"));
    });

    document.getElementById("sendLotWaBtn")?.addEventListener("click", () => {
      if (!state.lot.length) {
        showToast(t("emptyLotToast"));
        return;
      }
      let total = 0;
      const lines = state.lot.map((r) => {
        const sub = r.qty * r.pricePkr;
        total += sub;
        return `• ${r.name} × ${r.qty} ${r.unit} = ${formatPkr(sub)}`;
      });
      const msg =
        `Salam Malik Mobile IC!\nCity: ${currentCityName()}\n\nLot Estimate:\n` +
        lines.join("\n") +
        `\n\nEstimated Total: ${formatPkr(total)}\nPlease confirm final live rate.`;
      window.open(buildWaUrl(primaryWa(), msg), "_blank", "noopener,noreferrer");
    });

    const mobileBtn = document.getElementById("mobileMenuBtn");
    const drawer = document.getElementById("mobileDrawer");
    mobileBtn?.addEventListener("click", () => {
      drawer.hidden = !drawer.hidden;
    });
    drawer?.querySelectorAll("a").forEach((a) => {
      a.addEventListener("click", () => {
        drawer.hidden = true;
      });
    });

    const privacyModal = document.getElementById("privacyModal");
    document.getElementById("openPrivacyBtn")?.addEventListener("click", () => {
      privacyModal.hidden = false;
    });
    document.getElementById("closePrivacyBtn")?.addEventListener("click", () => {
      privacyModal.hidden = true;
    });
    privacyModal?.addEventListener("click", (e) => {
      if (e.target === privacyModal) privacyModal.hidden = true;
    });

    const yearEl = document.getElementById("yearSpan");
    if (yearEl) yearEl.textContent = String(new Date().getFullYear());
  }

  applyTheme();
  wireEvents();
  applyLanguage();
})();
