const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_nuetron_1";
const BOB_UID = "bob_nuetron_2";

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

function validProfilePayload(uid) {
  const past = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Alice NUETRON",
    email: "alice@example.com",
    preferredLanguageCode: "kn-UK",
    autoDetectLanguage: true,
    voiceGender: "FEMALE",
    wakePhraseEnabled: false,
    premiumStatus: "FREE",
    ageConfirmed: true,
    guardianConsentConfirmed: false,
    voluntaryInfoConsent: false,
    createdAt: past,
    updatedAt: past,
  };
}

test("Unauthenticated requests are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("messages").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("transactions").get());
});

test("Owner can create, read, and update profile without escalating premiumStatus", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(profileRef.get());

  // Valid language & voice update
  await assertSucceeds(
    profileRef.update({
      preferredLanguageCode: "kn",
      voiceGender: "MALE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt tamper
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject unauthorized client-side premium unlock
  await assertFails(
    profileRef.update({
      premiumStatus: "ACTIVE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user access to profiles and subcollections is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("messages").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("reminders").doc("r1").set({
      userId: ALICE_UID,
      title: "Hijack",
      scheduleText: "Now",
      completed: false,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and query messages, reminders, paperTrades, and sandbox transactions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Chat message
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("messages").doc("m1").set({
      userId: ALICE_UID,
      role: "USER",
      text: "Namaskara NUETRON",
      languageCode: "kn-UK",
      mode: "CHAT",
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("messages").orderBy("createdAt", "asc").get()
  );

  // Reminder
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("rem1").set({
      userId: ALICE_UID,
      title: "Study Kannada",
      scheduleText: "7 PM",
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Paper Trade
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("paperTrades").doc("pt1").set({
      userId: ALICE_UID,
      symbol: "BTC",
      side: "BUY",
      quantity: 0.1,
      entryPriceUsd: 90000.0,
      note: "Educational paper trade",
      createdAt: now,
    })
  );

  // Sandbox Transaction (cannot be forged as VERIFIED from client)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("NTR-ABC123").set({
      userId: ALICE_UID,
      referenceId: "NTR-ABC123",
      txType: "UPI_SANDBOX_INTENT",
      amountInr: 5.0,
      status: "PENDING_SERVER_VERIFICATION",
      upiApp: "Google Pay",
      note: "Sandbox payment initiated",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("NTR-ABC123").update({
      status: "VERIFIED",
      note: "Client forged success",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
