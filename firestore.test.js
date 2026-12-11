const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

const serverTimestamp = () => new Date(Date.now() - 1000);

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_aminashan";
const ADMIN_EMAIL = "aminashan052@gmail.com";
const PARTNER_UID = "partner_ali";
const REGULAR_USER_UID = "user_regular";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function getVerifiedAdminDb() {
  return testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

// --- 1. CUSTOMER PUBLIC CATALOG READS VS PRIVATE BLOCKS ---

test("Unauthenticated customer: can read public catalog, denied on all writes and private collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  // Public read allowed for customers (no login required)
  await assertSucceeds(unauthDb.collection("scrap_rates").get());
  await assertSucceeds(unauthDb.collection("dealer_profile").get());
  await assertSucceeds(unauthDb.collection("city_multipliers").get());
  await assertSucceeds(unauthDb.collection("ic_specifications").get());

  // Unauthenticated writes to public catalog denied
  await assertFails(
    unauthDb.collection("scrap_rates").doc("board_5g_ufs").set({
      id: "board_5g_ufs",
      name: "5G Motherboards",
      category: "MOBILES",
      pricePkr: 1450,
      unit: "Piece",
      changePkr: 0,
      lowRangePkr: 1300,
      highRangePkr: 1600,
      isHotDemand: true,
      isFeatured: true,
      updatedAt: serverTimestamp(),
    })
  );
  await assertFails(
    unauthDb.collection("city_multipliers").doc("ratios").set({
      PAKPATTAN: 1.0,
      updatedAt: serverTimestamp(),
    })
  );

  // Private collections remain strictly denied when unauthenticated
  await assertFails(unauthDb.collection("admins").doc(ADMIN_UID).get());
  await assertFails(unauthDb.collection("users").doc(ADMIN_UID).get());
  await assertFails(unauthDb.collection("users").doc(ADMIN_UID).collection("customers").get());
  await assertFails(unauthDb.collection("users").doc(ADMIN_UID).collection("invoices").get());
  await assertFails(unauthDb.collection("users").doc(ADMIN_UID).collection("ic_history").get());
  await assertFails(unauthDb.collection("app_installations").get());
});

// --- 2. ADMIN AUTHORIZATION & SPOOF PREVENTION ---

test("Admin role enforcement: non-admin & unverified spoofed admin blocked; verified admin & delegated partner allowed", async () => {
  const regularDb = testEnv
    .authenticatedContext(REGULAR_USER_UID, {
      email: "customer@gmail.com",
      email_verified: true,
    })
    .firestore();

  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();

  const verifiedAdminDb = getVerifiedAdminDb();

  const validRate = {
    id: "board_5g_ufs",
    name: "5G Motherboards",
    urduName: "فائیو جی بورڈ",
    category: "MOBILES",
    pricePkr: 1450,
    unit: "Piece",
    changePkr: 50,
    lowRangePkr: 1350,
    highRangePkr: 1600,
    purityOrGrade: "Grade A+",
    description: "Clean 5G board",
    isHotDemand: true,
    isFeatured: true,
    updatedAt: serverTimestamp(),
  };

  // Non-admin user and unverified email spoof must fail
  await assertFails(regularDb.collection("scrap_rates").doc("board_5g_ufs").set(validRate));
  await assertFails(spoofedAdminDb.collection("scrap_rates").doc("board_5g_ufs").set(validRate));
  await assertFails(
    regularDb.collection("admins").doc(REGULAR_USER_UID).set({
      uid: REGULAR_USER_UID,
      role: "owner",
      addedBy: REGULAR_USER_UID,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    })
  );

  // Verified bootstrapped admin succeeds
  await assertSucceeds(
    verifiedAdminDb.collection("scrap_rates").doc("board_5g_ufs").set(validRate)
  );

  // Verified bootstrapped admin adds a partner admin UID
  await assertSucceeds(
    verifiedAdminDb.collection("admins").doc(PARTNER_UID).set({
      uid: PARTNER_UID,
      email: "alimalik@gmail.com",
      label: "Ali Malik Partner",
      role: "partner_admin",
      addedBy: ADMIN_UID,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    })
  );

  // Partner admin can now manage rates & read own admin record
  const partnerDb = testEnv
    .authenticatedContext(PARTNER_UID, {
      email: "alimalik@gmail.com",
      email_verified: true,
    })
    .firestore();
  await assertSucceeds(partnerDb.collection("admins").doc(PARTNER_UID).get());
  await assertSucceeds(
    partnerDb.collection("scrap_rates").doc("board_5g_ufs").set(
      { pricePkr: 1550, updatedAt: serverTimestamp() },
      { merge: true }
    )
  );

  // Ghost fields & poisoned values still blocked even for Admin
  await assertFails(
    verifiedAdminDb.collection("scrap_rates").doc("board_5g_ufs").set(
      { hacked: true, updatedAt: serverTimestamp() },
      { merge: true }
    )
  );
  await assertFails(
    verifiedAdminDb.collection("city_multipliers").doc("ratios").set({
      LAHORE: 999.0,
      updatedAt: serverTimestamp(),
    })
  );
});

// --- 3. USER PROFILE ISOLATION & SCHEMA SAFETY ---

test("User profile: owner create & update succeed; cross-user & ghost fields fail", async () => {
  const adminDb = getVerifiedAdminDb();
  const otherDb = testEnv.authenticatedContext(PARTNER_UID).firestore();

  await assertSucceeds(
    adminDb.collection("users").doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      displayName: "Ali Malik",
      email: ADMIN_EMAIL,
      shopName: "Malik Scrap",
      phone: "03014243420",
      preferredCity: "PAKPATTAN",
      preferredLanguage: "ur",
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    })
  );

  await assertSucceeds(
    adminDb.collection("users").doc(ADMIN_UID).set(
      {
        preferredCity: "LAHORE",
        updatedAt: serverTimestamp(),
      },
      { merge: true }
    )
  );

  await assertFails(otherDb.collection("users").doc(ADMIN_UID).get());
  await assertFails(
    otherDb.collection("users").doc(ADMIN_UID).set(
      { preferredCity: "KARACHI", updatedAt: serverTimestamp() },
      { merge: true }
    )
  );
  await assertFails(
    adminDb.collection("users").doc(ADMIN_UID).set(
      { isAdmin: true, updatedAt: serverTimestamp() },
      { merge: true }
    )
  );
  await assertFails(
    adminDb.collection("users").doc(ADMIN_UID).set(
      { createdAt: serverTimestamp(), updatedAt: serverTimestamp() },
      { merge: true }
    )
  );
});

// --- 4. CUSTOMER KHATA SUBCOLLECTION ISOLATION ---

test("Customers subcollection: owner CRUD allowed, cross-user & negative balance denied", async () => {
  const ownerDb = getVerifiedAdminDb();
  const otherDb = testEnv.authenticatedContext(PARTNER_UID).firestore();

  const custRef = ownerDb.collection("users").doc(ADMIN_UID).collection("customers").doc("cust_1");

  await assertSucceeds(
    custRef.set({
      name: "Haji Mobile",
      phone: "03001112233",
      city: "Pakpattan",
      shopName: "Haji Telecom",
      totalPurchasedPkr: 15000,
      balanceDuePkr: 2500,
      notes: "Trusted customer",
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    })
  );

  await assertSucceeds(ownerDb.collection("users").doc(ADMIN_UID).collection("customers").get());
  await assertSucceeds(
    custRef.set({ balanceDuePkr: 0, updatedAt: serverTimestamp() }, { merge: true })
  );

  await assertFails(otherDb.collection("users").doc(ADMIN_UID).collection("customers").get());
  await assertFails(otherDb.collection("users").doc(ADMIN_UID).collection("customers").doc("cust_1").get());
  await assertFails(otherDb.collection("users").doc(ADMIN_UID).collection("customers").doc("cust_1").delete());

  await assertFails(
    custRef.set({ balanceDuePkr: -500, updatedAt: serverTimestamp() }, { merge: true })
  );

  await assertSucceeds(custRef.delete());
});

// --- 5. APPEND-ONLY POS INVOICES ---

test("Invoices subcollection: create allowed, update & delete denied (append-only)", async () => {
  const ownerDb = getVerifiedAdminDb();
  const otherDb = testEnv.authenticatedContext(PARTNER_UID).firestore();

  const invRef = ownerDb.collection("users").doc(ADMIN_UID).collection("invoices").doc("MLK_1001");
  await assertSucceeds(
    invRef.set({
      invoiceId: "MLK-1001",
      customerName: "Walk-in",
      customerPhone: "03001234567",
      customerCity: "Pakpattan",
      transactionType: "Purchase",
      paymentStatus: "Paid Cash",
      timestamp: 1700000000000,
      grossTotalPkr: 4500,
      totalDeductionPkr: 100,
      netPayablePkr: 4400,
      amountPaidPkr: 4400,
      balanceDuePkr: 0,
      itemsSummary: "5G Motherboards x3",
      itemCount: 1,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    })
  );

  await assertFails(invRef.set({ netPayablePkr: 1 }, { merge: true }));
  await assertFails(invRef.delete());
  await assertFails(otherDb.collection("users").doc(ADMIN_UID).collection("invoices").doc("MLK_1001").get());
});

// --- 6. IC HISTORY & INSTALLATIONS ---

test("IC history & App installations: strict owner isolation & query filter enforcement", async () => {
  const ownerDb = getVerifiedAdminDb();
  const otherDb = testEnv.authenticatedContext(REGULAR_USER_UID).firestore();

  const histRef = ownerDb.collection("users").doc(ADMIN_UID).collection("ic_history").doc("SM8750_AB");
  await assertSucceeds(
    histRef.set({
      partNumber: "SM8750-AB",
      manufacturer: "Qualcomm Snapdragon",
      chipType: "Snapdragon 8 Elite SoC",
      scrapValuePkr: 520,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    })
  );
  await assertFails(otherDb.collection("users").doc(ADMIN_UID).collection("ic_history").get());

  await assertSucceeds(
    ownerDb.collection("app_installations").doc("admin_dev1").set({
      userId: ADMIN_UID,
      deviceId: "dev1",
      deviceModel: "Samsung S24",
      appVersion: "2.5",
      city: "Pakpattan",
      language: "ur",
      networkInfo: "Jazz 4G",
      customerPhone: "03014243420",
      customerName: "Ali Malik",
      notificationsEnabled: true,
      notificationPermissionGranted: true,
      alertsSwitchEnabled: true,
      lastNotificationAt: 1700000000000,
      lastActiveAt: 1700000000000,
      lastActiveDate: "2026-01-01",
      platform: "Android",
      updatedAt: serverTimestamp(),
    })
  );

  // Guest (unauthenticated) customer installation + notification heartbeat succeeds under strict guest_<deviceId> scoping
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const guestDeviceId = "dev_abc123456789";
  await assertSucceeds(
    unauthDb.collection("app_installations").doc(guestDeviceId).set({
      userId: "guest_" + guestDeviceId,
      deviceId: guestDeviceId,
      deviceModel: "Tecno Spark 20",
      appVersion: "2.5",
      city: "Lahore",
      language: "ur",
      networkInfo: "Zong 4G",
      customerPhone: "",
      customerName: "",
      notificationsEnabled: true,
      notificationPermissionGranted: true,
      alertsSwitchEnabled: true,
      lastNotificationAt: 0,
      lastActiveAt: 1700000000100,
      lastActiveDate: "2026-01-01",
      platform: "Android",
      updatedAt: serverTimestamp(),
    })
  );

  // Guest heartbeat update (SetOptions.merge equivalent) updates lastActiveAt & notification fields cleanly
  await assertSucceeds(
    unauthDb.collection("app_installations").doc(guestDeviceId).set(
      {
        userId: "guest_" + guestDeviceId,
        deviceId: guestDeviceId,
        deviceModel: "Tecno Spark 20",
        appVersion: "2.5",
        city: "Multan",
        language: "ur",
        networkInfo: "Zong 4G",
        customerPhone: "",
        customerName: "",
        notificationsEnabled: false,
        notificationPermissionGranted: true,
        alertsSwitchEnabled: false,
        lastNotificationAt: 1700000000200,
        lastActiveAt: 1700000000300,
        lastActiveDate: "2026-01-01",
        platform: "Android",
        updatedAt: serverTimestamp(),
      },
      { merge: true }
    )
  );

  // Guest cannot spoof another userId, cannot read/list installations, and cannot overwrite admin doc
  await assertFails(
    unauthDb.collection("app_installations").doc("guest_spoof_123456").set({
      userId: ADMIN_UID,
      deviceId: "guest_spoof_123456",
      deviceModel: "Evil",
      lastActiveAt: 1700000000100,
      updatedAt: serverTimestamp(),
    })
  );
  await assertFails(
    unauthDb.collection("app_installations").doc("short_dev_123").set({
      userId: "guest_short_dev_123",
      deviceId: "short_dev_123",
      deviceModel: "Evil",
      lastActiveAt: 1700000000100,
      updatedAt: serverTimestamp(),
    })
  );
  await assertFails(
    unauthDb.collection("app_installations").doc("admin_dev1").set(
      { city: "Hacked", updatedAt: serverTimestamp() },
      { merge: true }
    )
  );
  await assertFails(unauthDb.collection("app_installations").doc(guestDeviceId).get());

  // Verified Admin can list ALL guest + signed-in installations; regular user cannot list other installations
  await assertSucceeds(ownerDb.collection("app_installations").get());
  await assertSucceeds(
    ownerDb.collection("app_installations").where("userId", "==", ADMIN_UID).get()
  );
  await assertFails(otherDb.collection("app_installations").doc("admin_dev1").get());
  await assertFails(otherDb.collection("app_installations").get());

  // Signed-in user claims their own >=12 char device, then cleanly detaches it back to guest_<deviceId> before sign-out
  const regularDeviceId = "dev_reg123456789";
  await assertSucceeds(
    otherDb.collection("app_installations").doc(regularDeviceId).set({
      userId: REGULAR_USER_UID,
      deviceId: regularDeviceId,
      deviceModel: "Samsung A54",
      lastActiveAt: 1700000000400,
      updatedAt: serverTimestamp(),
    })
  );
  // Attacker / unauthenticated user cannot downgrade or hijack another signed-in user's device
  await assertFails(
    unauthDb.collection("app_installations").doc(regularDeviceId).set(
      { userId: "guest_" + regularDeviceId, updatedAt: serverTimestamp() },
      { merge: true }
    )
  );
  await assertFails(
    ownerDb.collection("app_installations").doc(regularDeviceId).set(
      { userId: "guest_" + regularDeviceId, updatedAt: serverTimestamp() },
      { merge: true }
    )
  );
  // Owner themselves can detach back to guest_<deviceId> while authenticated, then guest heartbeats resume cleanly
  await assertSucceeds(
    otherDb.collection("app_installations").doc(regularDeviceId).set(
      { userId: "guest_" + regularDeviceId, lastActiveAt: 1700000000500, updatedAt: serverTimestamp() },
      { merge: true }
    )
  );
  await assertSucceeds(
    unauthDb.collection("app_installations").doc(regularDeviceId).set(
      { userId: "guest_" + regularDeviceId, lastActiveAt: 1700000000600, updatedAt: serverTimestamp() },
      { merge: true }
    )
  );
});

// --- 7. DEALER PROFILE WITH PARTNER 3 SUPPORT ---

test("Dealer profile: Admin can create and update Partner 1/2/3 fields; non-admin denied", async () => {
  const adminDb = getVerifiedAdminDb();
  const regularDb = testEnv.authenticatedContext(REGULAR_USER_UID).firestore();

  const profilePayload = {
    dealerName: "Malik Mobile IC Scrap Dealers",
    dealerOwner1: "Ali Malik",
    dealerPhone1: "03014243420",
    dealerPhone1Wa: "923014243420",
    dealerOwner2: "Ali Shan",
    dealerPhone2: "03018725511",
    dealerPhone2Wa: "923018725511",
    dealerOwner3: "Malik Rizwan",
    dealerPhone3: "03018757007",
    dealerPhone3Wa: "923018757007",
    dealerLocation: "Eid Gah Road, Near Bank Alfalah Islamic, Pakpattan",
    dealerSpecialty: "All Mobile & Laptop Motherboards Scrap & ICs",
    announcementText: "Live Pakpattan Rates",
    isAnnouncementEnabled: true,
    updatedAt: serverTimestamp(),
  };

  await assertFails(regularDb.collection("dealer_profile").doc("profile").set(profilePayload));
  await assertSucceeds(adminDb.collection("dealer_profile").doc("profile").set(profilePayload));
  await assertSucceeds(
    adminDb.collection("dealer_profile").doc("profile").set(
      {
        dealerOwner3: "Malik Rizwan Desk",
        dealerPhone3: "03001112233",
        dealerPhone3Wa: "923001112233",
        updatedAt: serverTimestamp(),
      },
      { merge: true }
    )
  );
});

// --- 8. DISPATCHES & PROFIT LEDGER SUBCOLLECTIONS ---

test("Dispatches & Profit Ledger: owner CRUD succeeds; cross-user & invalid status/amount fail", async () => {
  const ownerDb = getVerifiedAdminDb();
  const otherDb = testEnv.authenticatedContext(REGULAR_USER_UID).firestore();

  const dispatchRef = ownerDb.collection("users").doc(ADMIN_UID).collection("dispatches").doc("LOT_201");
  await assertSucceeds(
    dispatchRef.set({
      lotCode: "LOT-201",
      biltyNumber: "BLT-881",
      transportAdda: "Daewoo Express Cargo",
      destinationCity: "Lahore",
      recipientName: "Hall Road Buyer",
      recipientPhone: "03001234567",
      bagCount: 4,
      weightKg: 38.5,
      declaredValuePkr: 145000,
      status: "IN_TRANSIT",
      notes: "Sealed 5G lot bags",
      timestamp: 1700000000000,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    })
  );

  // Invalid status blocked
  await assertFails(
    dispatchRef.set({ status: "HACKED", updatedAt: serverTimestamp() }, { merge: true })
  );
  // Cross-user blocked
  await assertFails(otherDb.collection("users").doc(ADMIN_UID).collection("dispatches").get());

  const profitRef = ownerDb.collection("users").doc(ADMIN_UID).collection("profit_entries").doc("PR_101");
  await assertSucceeds(
    profitRef.set({
      title: "Lahore Lot 5G Resale",
      category: "Boards",
      entryType: "RESALE",
      amountPkr: 162000,
      notes: "Cleared via Meezan Bank",
      timestamp: 1700000000000,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    })
  );

  // Negative amount & invalid entryType blocked
  await assertFails(
    profitRef.set({ amountPkr: -50, updatedAt: serverTimestamp() }, { merge: true })
  );
  await assertFails(otherDb.collection("users").doc(ADMIN_UID).collection("profit_entries").get());
});

// --- 9. REMOTE APP RELEASE CONFIG (PUBLIC READ, ADMIN WRITE, HTTPS VALIDATION) ---

test("App release config: public read allowed; non-admin & non-HTTPS links blocked; admin publish & clear succeed", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const regularDb = testEnv.authenticatedContext(REGULAR_USER_UID).firestore();
  const adminDb = getVerifiedAdminDb();

  const validRelease = {
    latestVersionCode: 4,
    latestVersionName: "2.6",
    updateMessage: "Live 2026 Mandi AI Grader & WhatsApp Slip",
    updateDownloadUrl: "https://play.google.com/store/apps/details?id=com.aistudio.apscraprates.oappee",
    isForceUpdate: false,
    updatedAt: serverTimestamp(),
  };

  // Customers & unauthenticated users cannot write or spoof release alerts
  await assertFails(unauthDb.collection("app_config").doc("release").set(validRelease));
  await assertFails(regularDb.collection("app_config").doc("release").set(validRelease));

  // Admin cannot publish insecure http://, userInfo phishing @, bare https://, or invalid version code
  await assertFails(
    adminDb.collection("app_config").doc("release").set({
      ...validRelease,
      updateDownloadUrl: "http://insecure.example.com/app.apk",
    })
  );
  await assertFails(
    adminDb.collection("app_config").doc("release").set({
      ...validRelease,
      updateDownloadUrl: "https://play.google.com@evil.example/app.apk",
    })
  );
  await assertFails(
    adminDb.collection("app_config").doc("release").set({
      ...validRelease,
      updateDownloadUrl: "https://",
    })
  );
  await assertFails(
    adminDb.collection("app_config").doc("release").set({
      ...validRelease,
      latestVersionCode: 0,
    })
  );

  // Verified Admin publish with valid HTTPS URL succeeds
  await assertSucceeds(adminDb.collection("app_config").doc("release").set(validRelease));

  // Verified Admin update with empty URL (WhatsApp APK fallback) also succeeds
  await assertSucceeds(
    adminDb.collection("app_config").doc("release").set(
      {
        latestVersionCode: 5,
        latestVersionName: "2.7",
        updateMessage: "Urgent rate fix",
        updateDownloadUrl: "",
        isForceUpdate: true,
        updatedAt: serverTimestamp(),
      },
      { merge: true }
    )
  );

  // Unauthenticated & customer reads succeed
  await assertSucceeds(unauthDb.collection("app_config").doc("release").get());
  await assertSucceeds(regularDb.collection("app_config").get());

  // Customer cannot delete; Admin can delete/clear
  await assertFails(regularDb.collection("app_config").doc("release").delete());
  await assertSucceeds(adminDb.collection("app_config").doc("release").delete());
});

// --- 10. LIVE CUSTOMER ACTIVITY, ADMIN TAGS/NOTES & TARGETED OFFERS ---

test("Live Customer Insights: guest telemetry updates work; non-admins cannot spoof adminTag/directOffer; /device_offers locked down", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const regularDb = testEnv.authenticatedContext(REGULAR_USER_UID).firestore();
  const adminDb = getVerifiedAdminDb();
  const devId = "dev_live_upgrade_987654";

  // Guest writes new telemetry fields (screen, lastSearchedIc, quotes, sessions)
  await assertSucceeds(
    unauthDb.collection("app_installations").doc(devId).set({
      userId: "guest_" + devId,
      deviceId: devId,
      deviceModel: "Xiaomi Redmi Note 13",
      appVersion: "2.6",
      city: "Pakpattan",
      language: "ur",
      networkInfo: "Jazz 4G/5G",
      customerPhone: "03001234567",
      customerName: "Haji Mobile",
      notificationsEnabled: true,
      notificationPermissionGranted: true,
      alertsSwitchEnabled: true,
      lastNotificationAt: 0,
      lastActiveAt: 1700000001000,
      lastActiveDate: "2026-12-08",
      platform: "Android",
      currentScreen: "IC Decoder",
      lastSearchedIc: "KMQE10013M-B318",
      lastViewedCategory: "Memory ICs (eMMC/UFS)",
      quotesCount: 3,
      lastQuoteTotalPkr: 45000,
      firstSeenAt: 1699000000000,
      sessionCount: 12,
      updatedAt: serverTimestamp(),
    })
  );

  // Guest cannot spoof Admin VIP tag, note, or direct offer on create or update
  await assertFails(
    unauthDb.collection("app_installations").doc(devId).set(
      { adminTag: "VIP Dealer", updatedAt: serverTimestamp() },
      { merge: true }
    )
  );
  await assertFails(
    regularDb.collection("app_installations").doc(devId).set(
      { adminNote: "Fake discount", directOfferActive: true, updatedAt: serverTimestamp() },
      { merge: true }
    )
  );

  // Admin can set VIP tag, note, and targeted direct offer on customer installation doc
  await assertSucceeds(
    adminDb.collection("app_installations").doc(devId).update({
      adminTag: "VIP Dealer",
      adminNote: "Buys 5G boards weekly",
      directOfferText: "Special +Rs.150/pc bonus today!",
      directOfferUpdatedAt: 1700000002000,
      directOfferActive: true,
      updatedAt: serverTimestamp(),
    })
  );

  // Subsequent guest heartbeat update MUST NOT overwrite Admin fields and still succeeds
  await assertSucceeds(
    unauthDb.collection("app_installations").doc(devId).set(
      {
        userId: "guest_" + devId,
        deviceId: devId,
        deviceModel: "Xiaomi Redmi Note 13",
        currentScreen: "Lot Calculator",
        quotesCount: 4,
        lastActiveAt: 1700000003000,
        updatedAt: serverTimestamp(),
      },
      { merge: true }
    )
  );

  // /device_offers: only Admin can create/update/list; guests/users can fetch single known offer doc by ID
  const validOffer = {
    offerId: devId,
    targetType: "DEVICE",
    targetValue: devId,
    title: "Special VIP Rate Offer",
    message: "Bring your 5G lot today for +Rs.150/pc extra!",
    active: true,
    sentAt: 1700000002000,
    sentByEmail: "admin@malikic.pk",
    updatedAt: serverTimestamp(),
  };

  await assertFails(unauthDb.collection("device_offers").doc(devId).set(validOffer));
  await assertFails(regularDb.collection("device_offers").doc(devId).set(validOffer));
  await assertSucceeds(adminDb.collection("device_offers").doc(devId).set(validOffer));

  // Unauth/regular can `get` exact offer doc, cannot `list` entire collection
  await assertSucceeds(unauthDb.collection("device_offers").doc(devId).get());
  await assertSucceeds(regularDb.collection("device_offers").doc(devId).get());
  await assertFails(unauthDb.collection("device_offers").get());
  await assertFails(regularDb.collection("device_offers").get());
  await assertSucceeds(adminDb.collection("device_offers").get());
});
