const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_EMAIL = "888healthcaresystems@gmail.com";
const ADMIN_UID = "admin_parent_uid";
const ALICE_UID = "alice_user_uid";
const ALICE_EMAIL = "alice@example.com";
const BOB_UID = "bob_user_uid";
const BOB_EMAIL = "bob@example.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function userContext(uid, email, emailVerified = true) {
  return testEnv.authenticatedContext(uid, {
    email,
    email_verified: emailVerified,
  });
}

function sampleSharedChart(uid, email, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: uid,
    ownerEmail: email,
    ownerName: "Test User",
    localChartId: 1,
    name: "Rohan Verma",
    year: 1994,
    month: 5,
    day: 10,
    hour: 9,
    minute: 30,
    utcOffsetMinutes: 330,
    latitude: 28.6139,
    longitude: 77.209,
    locationName: "New Delhi, Delhi, India",
    notes: "",
    seenByParent: false,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function sampleMasterDbEntry(uid, email, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: uid,
    ownerEmail: email,
    personName: "Rohan Verma",
    birthDetails: "10 May 1994 · New Delhi",
    packageId: "starter",
    packageTitle: "1. Starter Pack · 2 Weeks",
    priceLabel: "Rs 200",
    durationDays: 14,
    phoneNumber: "",
    whatsappNumber: "",
    emailAddress: "",
    concernsSummary: "Career",
    notes: "",
    paymentReference: "Ref: 435612345678",
    gpayNumber: "9855892912",
    paymentConfirmed: false,
    paymentConfirmedAtMillis: 0,
    confirmed: false,
    confirmedAtMillis: 0,
    registeredAtMillis: Date.now() - 5000,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("shared_charts").get());
  await assertFails(db.collection("master_db").get());
  await assertFails(db.collection("manual_upi_records").get());
  await assertFails(db.collection("shared_charts").doc("c1").set(sampleSharedChart(ALICE_UID, ALICE_EMAIL)));
});

test("User can create and read own shared chart, cannot read other user's or list all", async () => {
  const aliceDb = userContext(ALICE_UID, ALICE_EMAIL).firestore();
  const bobDb = userContext(BOB_UID, BOB_EMAIL).firestore();

  await assertSucceeds(
    aliceDb.collection("shared_charts").doc(`${ALICE_UID}_1`).set(sampleSharedChart(ALICE_UID, ALICE_EMAIL))
  );

  // Scoped own query succeeds
  await assertSucceeds(
    aliceDb.collection("shared_charts").where("userId", "==", ALICE_UID).get()
  );

  // Unfiltered list query denied for regular user
  await assertFails(aliceDb.collection("shared_charts").get());

  // Cross-user read denied
  await assertFails(bobDb.collection("shared_charts").doc(`${ALICE_UID}_1`).get());

  // User cannot spoof seenByParent = true on create
  await assertFails(
    bobDb.collection("shared_charts").doc(`${BOB_UID}_2`).set(
      sampleSharedChart(BOB_UID, BOB_EMAIL, { seenByParent: true })
    )
  );
});

test("Parent admin (verified email) can list all shared charts and mark seenByParent true", async () => {
  const aliceDb = userContext(ALICE_UID, ALICE_EMAIL).firestore();
  const adminDb = adminContext().firestore();
  const spoofedAdminDb = userContext("spoof_uid", ADMIN_EMAIL, false).firestore();

  await assertSucceeds(
    aliceDb.collection("shared_charts").doc(`${ALICE_UID}_1`).set(sampleSharedChart(ALICE_UID, ALICE_EMAIL))
  );

  // Spoofed unverified admin email rejected
  await assertFails(spoofedAdminDb.collection("shared_charts").get());

  // Verified Parent admin lists all and marks chart as seen
  await assertSucceeds(adminDb.collection("shared_charts").get());
  await assertSucceeds(
    adminDb.collection("shared_charts").doc(`${ALICE_UID}_1`).update({
      seenByParent: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Master DB isolates regular users from admin & other users", async () => {
  const aliceDb = userContext(ALICE_UID, ALICE_EMAIL).firestore();
  const bobDb = userContext(BOB_UID, BOB_EMAIL).firestore();
  const adminDb = adminContext().firestore();

  // User can create own pending entry
  await assertSucceeds(
    aliceDb.collection("master_db").doc("entry_1").set(sampleMasterDbEntry(ALICE_UID, ALICE_EMAIL))
  );

  // User cannot self-confirm payment or package
  await assertFails(
    aliceDb.collection("master_db").doc("entry_2").set(
      sampleMasterDbEntry(ALICE_UID, ALICE_EMAIL, { paymentConfirmed: true, paymentConfirmedAtMillis: 12345 })
    )
  );
  await assertFails(
    aliceDb.collection("master_db").doc("entry_1").update({
      paymentConfirmed: true,
      paymentConfirmedAtMillis: 12345,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // User cannot list entire master_db or read another user's entry
  await assertFails(aliceDb.collection("master_db").get());
  await assertFails(bobDb.collection("master_db").doc("entry_1").get());

  // User can query own entry only
  await assertSucceeds(aliceDb.collection("master_db").where("userId", "==", ALICE_UID).get());

  // Parent admin can list all, update payment/confirmation, and delete
  await assertSucceeds(adminDb.collection("master_db").get());
  await assertSucceeds(
    adminDb.collection("master_db").doc("entry_1").update({
      paymentConfirmed: true,
      paymentConfirmedAtMillis: Date.now() - 2000,
      confirmed: true,
      confirmedAtMillis: Date.now() - 1000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(adminDb.collection("master_db").doc("entry_1").delete());
});

test("Client reads admin-created record matching registered emailAddress across devices", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = userContext(ALICE_UID, ALICE_EMAIL).firestore();
  const bobDb = userContext(BOB_UID, BOB_EMAIL).firestore();

  await assertSucceeds(
    adminDb.collection("master_db").doc("admin_for_alice").set(
      sampleMasterDbEntry(ADMIN_UID, ADMIN_EMAIL, { emailAddress: ALICE_EMAIL })
    )
  );

  // Alice can query & read her record by registered emailAddress even though admin created it
  await assertSucceeds(
    aliceDb.collection("master_db").where("emailAddress", "==", ALICE_EMAIL).get()
  );
  await assertSucceeds(aliceDb.collection("master_db").doc("admin_for_alice").get());

  // Bob cannot read Alice's admin-created record
  await assertFails(bobDb.collection("master_db").doc("admin_for_alice").get());
  await assertFails(
    bobDb.collection("master_db").where("emailAddress", "==", ALICE_EMAIL).get()
  );

  // Admin can backfill/normalize ownerEmail on existing records
  await assertSucceeds(
    adminDb.collection("master_db").doc("admin_for_alice").update({
      ownerEmail: ALICE_EMAIL,
      emailAddress: ALICE_EMAIL,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Manual UPI records are strictly Parent admin only", async () => {
  const aliceDb = userContext(ALICE_UID, ALICE_EMAIL).firestore();
  const adminDb = adminContext().firestore();
  const ts = new Date(Date.now() - 2000);

  const rec = {
    upiReference: "435612345678",
    normalizedRef: "435612345678",
    payerName: "Rohan",
    amountLabel: "200",
    paymentDate: "20 Dec 2026",
    sourcePdfName: "gpay.pdf",
    createdAt: ts,
  };

  await assertFails(aliceDb.collection("manual_upi_records").doc("rec_1").set(rec));
  await assertSucceeds(adminDb.collection("manual_upi_records").doc("rec_1").set(rec));
  await assertFails(aliceDb.collection("manual_upi_records").get());
  await assertSucceeds(adminDb.collection("manual_upi_records").get());
});

test("Master control commands are strictly Parent admin only and validated", async () => {
  const aliceDb = userContext(ALICE_UID, ALICE_EMAIL).firestore();
  const adminDb = adminContext().firestore();
  const ts = new Date(Date.now() - 1000);

  const cmd = {
    commandId: "cmd_12345_test",
    action: "CLEAR_ALL",
    issuedBy: "WEBSITE",
    issuedAtMillis: Date.now() - 1000,
    note: "Cross-platform clear",
    updatedAt: ts,
  };

  await assertFails(aliceDb.collection("master_control").doc("latest_command").set(cmd));
  await assertFails(aliceDb.collection("master_control").doc("latest_command").get());
  await assertSucceeds(adminDb.collection("master_control").doc("latest_command").set(cmd));
  await assertSucceeds(adminDb.collection("master_control").doc("latest_command").get());
  await assertFails(
    adminDb.collection("master_control").doc("latest_command").set({
      ...cmd,
      action: "INVALID_CMD",
    })
  );
});
