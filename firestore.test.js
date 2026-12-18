const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_pk_1";
const BOB_UID = "bob_pk_2";
const ADMIN_UID = "admin_taha_1";
const ADMIN_EMAIL = "tawrk403@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

function validProfile(uid, ts) {
  return {
    userId: uid,
    fullName: "Ahmed Khan",
    email: "ahmed@example.com",
    homeProvince: "Punjab",
    role: "user",
    accountStatus: "active",
    voiceLanguage: "en",
    units: "metric",
    preferredMapType: "standard",
    historyRecordingEnabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, past)));
  await assertFails(db.collection("community_submissions").get());
  await assertFails(db.collection("road_reports").get());
  await assertFails(db.collection("app_config").get());
});

test("User profile: owner can create/update own non-RBAC fields, cannot escalate role or read another user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const past = new Date(Date.now() - 5000);

  // Self-assigning admin role on create must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfile(ALICE_UID, past),
      role: "admin",
    })
  );

  // Valid create succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, past)));

  // Partial update of user preferences succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      voiceLanguage: "ur",
      preferredMapType: "3d",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner cannot escalate role or change accountStatus
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow field injection fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read Alice's PII profile or list users
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("Saved places & location history subcollections enforce owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_places").doc("faisal_mosque").set({
      userId: ALICE_UID,
      name: "Faisal Mosque",
      address: "Shah Faisal Ave, Islamabad",
      category: "Mosque",
      listName: "Favourites",
      province: "Islamabad Capital Territory",
      latitude: 33.7295,
      longitude: 73.0372,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("saved_places").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saved_places").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("location_history").doc("hist_1").set({
      userId: ALICE_UID,
      placeName: "Minar-e-Pakistan",
      address: "Greater Iqbal Park, Lahore",
      category: "Landmark",
      actionType: "visited",
      latitude: 31.5925,
      longitude: 74.3095,
      createdAt: past,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("location_history").get());
});

test("Community submissions: low-risk auto-approval vs moderation and query alignment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const past = new Date(Date.now() - 5000);

  // User cannot submit directly as "approved"
  await assertFails(
    aliceDb.collection("community_submissions").doc("sub_bad").set({
      userId: ALICE_UID,
      authorName: "Alice",
      submissionType: "road_closure",
      title: "Fake Closure",
      description: "Testing privilege bypass",
      category: "Road",
      province: "Punjab",
      latitude: 31.5204,
      longitude: 74.3587,
      status: "approved",
      validationRisk: "high",
      createdAt: past,
      updatedAt: past,
    })
  );

  // High-risk road closure goes to pending
  await assertSucceeds(
    aliceDb.collection("community_submissions").doc("sub_1").set({
      userId: ALICE_UID,
      authorName: "Alice",
      submissionType: "road_closure",
      title: "Mall Road Underpass Repair",
      description: "Temporary lane closure near GPO",
      category: "Road",
      province: "Punjab",
      latitude: 31.5656,
      longitude: 74.3142,
      status: "pending",
      validationRisk: "high",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Low-risk missing place can auto_approve
  await assertSucceeds(
    aliceDb.collection("community_submissions").doc("sub_2").set({
      userId: ALICE_UID,
      authorName: "Alice",
      submissionType: "missing_place",
      title: "Quetta Chai Cafe",
      description: "Popular tea spot in F-10 Markaz",
      category: "Restaurant",
      province: "Islamabad Capital Territory",
      latitude: 33.6946,
      longitude: 73.0124,
      status: "auto_approved",
      validationRisk: "low",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Unfiltered list fails for regular users (cannot read Bob/Alice pending items)
  await assertFails(bobDb.collection("community_submissions").get());

  // Filtered query for own submissions succeeds
  await assertSucceeds(aliceDb.collection("community_submissions").where("userId", "==", ALICE_UID).get());
  // Filtered query for approved submissions succeeds
  await assertSucceeds(bobDb.collection("community_submissions").where("status", "==", "approved").get());

  // Regular user cannot approve pending submission
  await assertFails(
    aliceDb.collection("community_submissions").doc("sub_1").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bootstrapped verified admin can list all and approve
  await assertSucceeds(adminDb.collection("community_submissions").get());
  await assertSucceeds(
    adminDb.collection("community_submissions").doc("sub_1").update({
      status: "approved",
      moderatorNote: "Verified with city traffic feed",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Admin security: unverified email spoofing fails, non-admin cannot write config or audit logs", async () => {
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_1", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const regularDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const past = new Date(Date.now() - 5000);

  // Spoofed unverified admin email must be rejected
  await assertFails(
    spoofedAdminDb.collection("app_config").doc("cfg_1").set({
      configType: "announcement",
      title: "Fake Notice",
      subtitle: "Spoof",
      value: "Test",
      enabled: true,
      updatedBy: "spoof_1",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Regular user cannot write app_config or read/write audit logs
  await assertFails(regularDb.collection("admin_audit_logs").get());
  await assertFails(
    regularDb.collection("app_config").doc("cfg_1").set({
      configType: "announcement",
      title: "Unauthorized",
      subtitle: "No",
      value: "No",
      enabled: true,
      updatedBy: ALICE_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Verified admin succeeds & audit logs are immutable
  await assertSucceeds(
    adminDb.collection("app_config").doc("cfg_1").set({
      configType: "announcement",
      title: "Northern Areas Map v2.4",
      subtitle: "Gilgit-Baltistan & KKH updated",
      value: "Available in Map Manager",
      enabled: true,
      updatedBy: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    adminDb.collection("admin_audit_logs").doc("log_1").set({
      adminId: ADMIN_UID,
      adminEmail: ADMIN_EMAIL,
      action: "PUBLISH_ANNOUNCEMENT",
      targetPath: "app_config/cfg_1",
      summary: "Published Northern Areas update notice",
      createdAt: past,
    })
  );
  await assertFails(adminDb.collection("admin_audit_logs").doc("log_1").delete());
  await assertFails(adminDb.collection("admin_audit_logs").doc("log_1").update({ summary: "Tampered" }));
});
