const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

function validProfilePayload(uid, overrides = {}) {
  const ts = new Date(Date.now() - 1000);
  return {
    userId: uid,
    displayName: "Болд Батбаяр",
    email: "bold@example.mn",
    shareAssessmentWithAi: true,
    preferredLanguage: "mn",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validAssessmentPayload(uid, overrides = {}) {
  const ts = new Date(Date.now() - 1000);
  return {
    userId: uid,
    ageYears: 45,
    genderCode: 2,
    heightCm: 175,
    weightKg: 78.5,
    systolicBp: 135,
    diastolicBp: 85,
    cholesterolLevel: 2,
    glucoseLevel: 1,
    smoking: 0,
    alcohol: 0,
    active: 1,
    bmi: 25.6,
    predictedClass: 1,
    probability: 0.62,
    riskCategory: "MODERATE",
    modelName: "XGBoost Cardio Demo (Kaggle 70k)",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validChatPayload(uid, overrides = {}) {
  return {
    userId: uid,
    role: "user",
    content: "Миний үр дүн юу гэсэн үг вэ?",
    usedAssessmentContext: true,
    sourceIds: ["who_cvd_2021"],
    createdAt: new Date(Date.now() - 1000),
    ...overrides,
  };
}

test("Unauthenticated user cannot read or write profiles, assessments, or chats", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("assessments").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("chat_messages").get());
});

test("Owner can create, update, read, and delete own user profile; cross-user and ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update allowed fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      shareAssessmentWithAi: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject shadow/ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject cross-user read or write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).delete());
  // Reject listing root /users collection
  await assertFails(aliceDb.collection("users").get());
});

test("Owner can create, list, and delete assessments; invalid clinical bounds and @DocumentId id key fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // List empty subcollection succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("assessments").get()
  );

  // Create valid assessment
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("assessments").doc("assess_1")
      .set(validAssessmentPayload(ALICE_UID))
  );

  // Reject @DocumentId 'id' field in payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("assessments").doc("assess_2")
      .set(validAssessmentPayload(ALICE_UID, { id: "assess_2" }))
  );

  // Reject out-of-range cholesterolLevel
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("assessments").doc("assess_3")
      .set(validAssessmentPayload(ALICE_UID, { cholesterolLevel: 5 }))
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("assessments").doc("assess_4")
      .set(validAssessmentPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // Cross-user access denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("assessments").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("assessments").doc("assess_1").delete()
  );

  // Owner can delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("assessments").doc("assess_1").delete()
  );
});

test("Owner can create, list, and delete chat messages; cross-user and invalid role fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").doc("msg_1")
      .set(validChatPayload(ALICE_UID))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").get()
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").doc("msg_2")
      .set(validChatPayload(ALICE_UID, { role: "system" }))
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("chat_messages").get()
  );
});
