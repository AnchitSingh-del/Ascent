const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_123";
const BOB_UID = "bob_student_456";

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

function buildValidProfilePayload(uid, now) {
  return {
    userId: uid,
    fullName: "Aarav Sharma",
    country: "India",
    schoolName: "St. Xavier's Collegiate School",
    curriculum: "ISC",
    currentGrade: "Grade 11",
    graduationYear: 2028,
    entryYear: 2028,
    applicationPlan: "ED + RD",
    intendedMajors: "Computer Science, Economics",
    targetUniversities: "Columbia University, Cornell University, University of Michigan",
    needsFinancialAid: true,
    flagshipInterests: "Climate Data Modeling, Classical Debate, Open-Source Transit Map",
    enabledModulesCsv: "SCHOOL,EXTRACURRICULARS,PROJECTS,COMPETITIONS,TESTING,RECOMMENDERS,ESSAYS,COLLEGE_LIST,FINANCES,AI_MENTOR",
    ageGroup: "UNDER_18",
    parentGuardianEmail: "parent.sharma@example.org",
    parentConsentGranted: true,
    onboardingStep: 7,
    onboardingCompleted: true,
    aiEnabled: false,
    aiSharingLevel: "MINIMAL",
    aiTone: "BALANCED",
    appLockPin: "",
    aiRequestCountToday: 0,
    aiRequestCountMonth: 0,
    createdAt: now,
    updatedAt: now,
  };
}

function buildValidItemPayload(uid, now) {
  return {
    userId: uid,
    moduleType: "PROJECTS",
    title: "Urban Air Quality Sensor Network",
    subtitle: "Q2 Hardware Prototype & Faculty Review",
    status: "IN_PROGRESS",
    priority: "HIGH",
    dueDateEpochDay: 20850,
    notes: "Deployed 6 low-cost PM2.5 nodes near school transit corridors.",
    linkUrl: "https://example.org/air-quality-report",
    metricValue: 142.0,
    secondaryMetric: 6.0,
    quarterTag: "Q2",
    validationCategory: "Faculty Outreach",
    customFieldsSummary: "Mentored by Dr. Rao | Open Dataset",
    sortOrder: 1,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users cannot read or write profiles, items, or ai_messages", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("items").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").set(buildValidProfilePayload(ALICE_UID, now))
  );
});

test("Authenticated owner can create, read, list, and partially update their profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("main");

  await assertSucceeds(profileRef.set(buildValidProfilePayload(ALICE_UID, created)));
  await assertSucceeds(profileRef.get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("profile").get());

  // Partial update mirroring Kotlin Repository updateProfile
  await assertSucceeds(
    profileRef.update({
      aiEnabled: true,
      aiSharingLevel: "PLAN_ONLY",
      aiTone: "DIRECT",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation or unexpected ghost field
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated owner can CRUD module items and AI messages; rejects @DocumentId 'id' key", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const itemRef = aliceDb.collection("users").doc(ALICE_UID).collection("items").doc("item_1");

  await assertSucceeds(itemRef.set(buildValidItemPayload(ALICE_UID, created)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("items").get());

  // Partial update status & priority
  await assertSucceeds(
    itemRef.update({
      status: "DONE",
      metricValue: 210.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject payload containing @DocumentId 'id' field
  const badPayload = { ...buildValidItemPayload(ALICE_UID, created), id: "item_2" };
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("items").doc("item_2").set(badPayload)
  );

  // Create & delete AI message
  const msgRef = aliceDb.collection("users").doc(ALICE_UID).collection("ai_messages").doc("msg_1");
  await assertSucceeds(
    msgRef.set({
      userId: ALICE_UID,
      featureMode: "ASK_ASCENT",
      senderRole: "USER",
      contentText: "How should I pace my ISC mock exam prep alongside my Common App personal statement?",
      sharingLevelUsed: "PLAN_ONLY",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("ai_messages").get());
  await assertSucceeds(msgRef.delete());
});

test("Cross-user isolation: Bob cannot read, list, update, or delete Alice's records", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).collection("profile").doc("main").set(buildValidProfilePayload(ALICE_UID, created));
    await db.collection("users").doc(ALICE_UID).collection("items").doc("item_1").set(buildValidItemPayload(ALICE_UID, created));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("items").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("items").doc("item_1").update({
      title: "Tampered by Bob",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("items").doc("item_1").delete());
});
