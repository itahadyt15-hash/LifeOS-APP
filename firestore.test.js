const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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

test("Unauthenticated user cannot read or write any LifeOS user subcollection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/tasks`).get());
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/tasks`).doc("t1").set({
      userId: ALICE_UID,
      title: "Unauthorized task",
      priority: "HIGH",
      status: "TODO",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/security_scans`).get());
});

test("Owner can create, list, partially update, and delete tasks; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/tasks`).doc("task_1").set({
      userId: ALICE_UID,
      title: "Review syllabus",
      subject: "CS 101",
      priority: "HIGH",
      status: "TODO",
      dueDateLabel: "Friday",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/tasks`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/tasks`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/tasks`).doc("task_1").get());

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/tasks`).doc("task_1").update({
      status: "DONE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/tasks`).doc("task_2").set({
      id: "task_2",
      userId: ALICE_UID,
      title: "Ghost ID",
      priority: "LOW",
      status: "TODO",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/tasks`).doc("task_3").set({
      userId: ALICE_UID,
      title: "Future task",
      priority: "LOW",
      status: "TODO",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Security scans enforce bounded confidenceScore and feedback-only updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/security_scans`).doc("scan_1").set({
      userId: ALICE_UID,
      sourceText: "Urgent verify your account at http://192.168.1.1/login",
      sender: "Bank Alert",
      senderAddress: "alerts@suspicious-bank.example",
      url: "http://192.168.1.1/login",
      riskLevel: "HIGH_RISK",
      confidenceScore: 92,
      identitySummary: "Sender domain unverified.",
      contentSummary: "Urgent credential request with raw IP URL.",
      indicators: ["Raw IP address URL", "Urgent language"],
      userFeedback: "NONE",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/security_scans`).doc("scan_1").update({
      userFeedback: "CONFIRMED_THREAT",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cannot tamper with riskLevel after scan creation
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/security_scans`).doc("scan_1").update({
      riskLevel: "VERIFIED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject out-of-range confidenceScore
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/security_scans`).doc("scan_bad").set({
      userId: ALICE_UID,
      sourceText: "Test",
      riskLevel: "UNVERIFIED",
      confidenceScore: 150,
      userFeedback: "NONE",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Messages are append-only and preferences isolate by user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/messages`).doc("m1").set({
      userId: ALICE_UID,
      role: "user",
      text: "Help me organize my week",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/messages`).doc("m1").update({
      text: "Tampered",
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/preferences`).doc("profile").set({
      userId: ALICE_UID,
      darkMode: true,
      useHebrewRtl: false,
      languageCode: "ja",
      reducedMotion: false,
      localFirstOnly: true,
      allowCloudAiFallback: true,
      interests: ["Productivity", "Security"],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/preferences`).doc("profile").update({
      languageCode: "xx-invalid",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(bobDb.collection(`users/${ALICE_UID}/preferences`).doc("profile").get());
});
