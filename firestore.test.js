const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_warrior_1";
const BOB_UID = "bob_warrior_2";
const ADMIN_EMAIL = "godsredeemedwarrior@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
}

// 1. USER PROFILE & PRIVILEGE ESCALATION TESTS
test("User profile: owner can create FREE_WARRIOR profile and update allowed preferences, cannot self-upgrade tier", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Warrior",
      email: "alice@example.com",
      focusAreas: ["Boundaries", "Confidence"],
      personalGoal: "Rebuild my peace",
      faithContentEnabled: true,
      aiMemoryConsent: true,
      notificationsEnabled: true,
      onboardingCompleted: true,
      subscriptionTier: "FREE_WARRIOR",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner updates allowed preference fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      personalGoal: "Speak with confidence",
      faithContentEnabled: false,
      updatedAt: pastDate(1000),
    })
  );

  // Reject self-upgrade to WARRIOR_ELITE
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      subscriptionTier: "WARRIOR_ELITE",
      updatedAt: pastDate(500),
    })
  );

  // Reject ghost field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject cross-user read
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("User profile: unauthenticated denied and future timestamps denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      focusAreas: [],
      personalGoal: "",
      faithContentEnabled: false,
      aiMemoryConsent: true,
      notificationsEnabled: false,
      onboardingCompleted: false,
      subscriptionTier: "FREE_WARRIOR",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

// 2. PRIVATE HEALING JOURNAL TESTS (Strictly Owner Only - even Admin cannot read)
test("Private journal: owner CRUD succeeds, other user AND admin cannot read or write", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid", { email: ADMIN_EMAIL, email_verified: true }).firestore();

  const created = pastDate(10000);
  const entryRef = aliceDb.collection("users").doc(ALICE_UID).collection("journal_entries").doc("entry_1");

  await assertSucceeds(
    entryRef.set({
      userId: ALICE_UID,
      category: "CHECK_IN",
      title: "Morning Breath",
      content: "Taking one peaceful breath today.",
      mood: "Hopeful",
      moodIntensity: 4,
      gratitudeNote: "Quiet morning",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner list & partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("journal_entries").get()
  );
  await assertSucceeds(
    entryRef.update({
      content: "Updated peaceful reflection.",
      updatedAt: pastDate(1000),
    })
  );

  // Reject @DocumentId `id` field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("journal_entries").doc("entry_2").set({
      id: "entry_2",
      userId: ALICE_UID,
      category: "GRATITUDE",
      title: "Bad payload",
      content: "Should fail",
      mood: "Calm",
      moodIntensity: 3,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject Bob and even Admin from reading Alice's private journal
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("journal_entries").doc("entry_1").get()
  );
  await assertFails(
    adminDb.collection("users").doc(ALICE_UID).collection("journal_entries").doc("entry_1").get()
  );
  await assertFails(
    adminDb.collection("users").doc(ALICE_UID).collection("journal_entries").get()
  );
});

// 3. COURSE PROGRESS TESTS
test("Course progress: owner can save and update progress", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);
  const progressRef = aliceDb.collection("users").doc(ALICE_UID).collection("course_progress").doc("course_1");

  await assertSucceeds(
    progressRef.set({
      userId: ALICE_UID,
      courseId: "course_1",
      completedLessonIds: ["c1_l1"],
      lastLessonId: "c1_l1",
      lastQuizScore: 100,
      reflectionNotes: "Learning to recognize my emotions.",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    progressRef.update({
      completedLessonIds: ["c1_l1", "c1_l2"],
      lastLessonId: "c1_l2",
      updatedAt: pastDate(1000),
    })
  );
});

// 4. AI MESSAGES & BLOCKED USERS
test("AI messages & blocked users: strictly owner scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_messages").doc("msg_1").set({
      userId: ALICE_UID,
      toolId: "COMPANION",
      sender: "USER",
      text: "Help me set a gentle boundary.",
      safetyFlagged: false,
      createdAt: pastDate(2000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("blocked_users").doc(BOB_UID).set({
      blockedUserId: BOB_UID,
      createdAt: pastDate(2000),
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("ai_messages").get()
  );
});

// 5. OHANA COMMUNITY POSTS & MODERATION REPORTS
test("Community posts: aligned ACTIVE query succeeds, unfiltered query fails, hearts increment by 1 only, admin moderates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();

  const created = pastDate(10000);
  await assertSucceeds(
    aliceDb.collection("community_posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorDisplayName: "Warrior Sister",
      anonymousPost: true,
      board: "ENCOURAGEMENT",
      title: "You are worthy",
      content: "Keep going one day at a time.",
      status: "ACTIVE",
      heartCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Query aligned with rule (status == ACTIVE)
  await assertSucceeds(
    bobDb.collection("community_posts").where("status", "==", "ACTIVE").get()
  );

  // Unfiltered query must fail
  await assertFails(bobDb.collection("community_posts").get());

  // Heart increment by +1 succeeds; jumping by +5 fails
  await assertSucceeds(
    bobDb.collection("community_posts").doc("post_1").update({
      heartCount: 1,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("community_posts").doc("post_1").update({
      heartCount: 5,
      updatedAt: pastDate(500),
    })
  );

  // Spoofed unverified admin cannot hide post
  await assertFails(
    spoofedAdminDb.collection("community_posts").doc("post_1").update({
      status: "HIDDEN",
      updatedAt: pastDate(500),
    })
  );

  // Verified admin can hide post
  await assertSucceeds(
    adminDb.collection("community_posts").doc("post_1").update({
      status: "HIDDEN",
      updatedAt: pastDate(500),
    })
  );
});

// 6. ADMIN COURSES & APP SETTINGS
test("Admin courses & settings: verified admin manages, non-admin cannot write, email spoofing rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();

  const created = pastDate(10000);

  await assertFails(
    aliceDb.collection("app_config").doc("settings").set({
      warriorPlusMonthlyPrice: 0.0,
      warriorEliteMonthlyPrice: 0.0,
      paymentsActive: false,
      aiSystemToneNote: "hacked",
      dailyWelcomeBanner: "hacked",
      updatedAt: created,
    })
  );

  await assertFails(
    spoofDb.collection("app_config").doc("settings").set({
      warriorPlusMonthlyPrice: 19.0,
      warriorEliteMonthlyPrice: 49.0,
      paymentsActive: false,
      aiSystemToneNote: "spoof",
      dailyWelcomeBanner: "spoof",
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("app_config").doc("settings").set({
      warriorPlusMonthlyPrice: 19.99,
      warriorEliteMonthlyPrice: 49.99,
      paymentsActive: false,
      aiSystemToneNote: "Warm, trauma-informed sanctuary tone.",
      dailyWelcomeBanner: "You are allowed to heal at your own pace.",
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("app_config").doc("settings").get()
  );

  await assertSucceeds(
    adminDb.collection("courses").doc("course_custom_1").set({
      title: "Walking in Peace",
      subtitle: "Gentle daily practices",
      description: "A restorative workshop.",
      orderIndex: 5,
      requiredTier: "FREE_WARRIOR",
      published: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("courses").where("published", "==", true).get()
  );
});

// 7. PAYPAL BILLING SETTINGS & VERIFICATION QUEUE
test("PayPal billing: enforces HTTPS PayPal URLs, prevents user self-approval, allows admin atomic activation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const created = pastDate(10000);

  // Alice profile starts FREE_WARRIOR
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Warrior",
      email: "alice@example.com",
      focusAreas: ["Boundaries"],
      personalGoal: "Peace",
      faithContentEnabled: true,
      aiMemoryConsent: true,
      notificationsEnabled: true,
      onboardingCompleted: true,
      subscriptionTier: "FREE_WARRIOR",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Admin cannot save non-PayPal or insecure HTTP URLs
  await assertFails(
    adminDb.collection("app_config").doc("settings").set({
      warriorPlusMonthlyPrice: 19.99,
      warriorEliteMonthlyPrice: 49.99,
      paymentsActive: true,
      paypalBusinessHandle: "@RedeemedWarrior",
      paypalPlusCheckoutUrl: "https://evil.example.com/pay",
      paypalEliteCheckoutUrl: "http://www.paypal.com/insecure",
      paypalManageUrl: "https://www.paypal.com/myaccount/autopay/",
      aiSystemToneNote: "Warm tone",
      dailyWelcomeBanner: "Welcome",
      updatedAt: created,
    })
  );

  // Admin saves valid PayPal checkout URLs
  await assertSucceeds(
    adminDb.collection("app_config").doc("settings").set({
      warriorPlusMonthlyPrice: 19.99,
      warriorEliteMonthlyPrice: 49.99,
      paymentsActive: true,
      paypalBusinessHandle: "@RedeemedWarrior",
      paypalPlusCheckoutUrl: "https://www.paypal.com/webapps/billing/plans/subscribe?plan_id=P-123",
      paypalEliteCheckoutUrl: "https://paypal.me/redeemedwarrior/49.99",
      paypalManageUrl: "https://www.paypal.com/myaccount/autopay/",
      aiSystemToneNote: "Warm tone",
      dailyWelcomeBanner: "Welcome",
      updatedAt: created,
    })
  );

  const reqRef = aliceDb.collection("billing_requests").doc("req_alice_1");

  // Alice cannot pre-approve her own request
  await assertFails(
    reqRef.set({
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      userDisplayName: "Alice Warrior",
      requestedTier: "WARRIOR_PLUS",
      paypalReference: "I-PAYPAL12345",
      amountUsd: 19.99,
      status: "APPROVED",
      adminNote: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice submits a valid PENDING PayPal reference
  await assertSucceeds(
    reqRef.set({
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      userDisplayName: "Alice Warrior",
      requestedTier: "WARRIOR_PLUS",
      paypalReference: "I-PAYPAL12345",
      amountUsd: 19.99,
      status: "PENDING",
      adminNote: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice can list her own billing requests, Bob cannot read Alice's request or list all
  await assertSucceeds(aliceDb.collection("billing_requests").where("userId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("billing_requests").doc("req_alice_1").get());
  await assertFails(bobDb.collection("billing_requests").get());

  // Alice cannot self-approve her PENDING billing request
  await assertFails(
    reqRef.update({
      status: "APPROVED",
      adminNote: "self",
      updatedAt: pastDate(1000),
    })
  );

  // Verified admin can atomically approve request and upgrade Alice's tier
  const batch = adminDb.batch();
  batch.update(adminDb.collection("billing_requests").doc("req_alice_1"), {
    status: "APPROVED",
    adminNote: "Verified in PayPal",
    updatedAt: pastDate(500),
  });
  batch.update(adminDb.collection("users").doc(ALICE_UID), {
    subscriptionTier: "WARRIOR_PLUS",
    updatedAt: pastDate(500),
  });
  await assertSucceeds(batch.commit());
});

