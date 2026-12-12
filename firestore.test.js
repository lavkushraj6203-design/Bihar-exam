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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("attempts").get());
  await assertFails(unauthDb.collection("leaderboard").where("visibility", "==", "public").get());
  await assertFails(
    unauthDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauth",
      targetExam: "BPSC",
      testsCompleted: 1,
      bestScorePercent: 80,
      averageScorePercent: 80,
      totalPoints: 80,
      visibility: "public",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("UserProfile: owner create & partial update succeed; shadow/immutable/cross-user writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Kumar",
      targetExam: "BPSC",
      roleLabel: "Student",
      testsCompleted: 0,
      bestScorePercent: 0,
      averageScorePercent: 0,
      totalCorrect: 0,
      totalAnswered: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      targetExam: "Bihar Daroga",
      testsCompleted: 1,
      bestScorePercent: 88,
      averageScorePercent: 88,
      totalCorrect: 22,
      totalAnswered: 25,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow extra field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp fails
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      targetExam: "BPSC",
      roleLabel: "Student",
      testsCompleted: 0,
      bestScorePercent: 0,
      averageScorePercent: 0,
      totalCorrect: 0,
      totalAnswered: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("TestAttempts: owner create & list succeed; update & cross-user access fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_1").set({
      userId: ALICE_UID,
      testId: "daily_practice",
      testTitle: "Daily Practice Test",
      examCategory: "Bihar Police",
      subject: "सामान्य ज्ञान",
      totalQuestions: 10,
      correctCount: 8,
      wrongCount: 1,
      skippedCount: 1,
      scorePercent: 80,
      durationSeconds: 320,
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").get()
  );

  // Attempting to include @DocumentId `id` field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_2").set({
      id: "att_2",
      userId: ALICE_UID,
      testId: "daily_practice",
      testTitle: "Daily Practice Test",
      examCategory: "Bihar Police",
      subject: "सामान्य ज्ञान",
      totalQuestions: 10,
      correctCount: 8,
      wrongCount: 1,
      skippedCount: 1,
      scorePercent: 80,
      durationSeconds: 320,
      createdAt: now,
    })
  );

  // Attempting to mutate attempt fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_1").update({
      scorePercent: 100,
    })
  );

  // Cross-user attempt list/get fails
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("attempts").get()
  );
});

test("CustomQuestions: owner create (with & without optional explanation) & list succeed; invalid payload fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_questions").doc("q_1").set({
      userId: ALICE_UID,
      examCategory: "BPSC",
      subject: "इतिहास",
      questionText: "प्राचीन नालंदा विश्वविद्यालय की स्थापना किसने की थी?",
      options: ["कुमारगुप्त प्रथम", "चन्द्रगुप्त मौर्य", "अशोक", "हर्षवर्धन"],
      correctIndex: 0,
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_questions").doc("q_2").set({
      userId: ALICE_UID,
      examCategory: "Bihar Daroga",
      subject: "भूगोल",
      questionText: "बिहार का शोक किस नदी को कहा जाता है?",
      options: ["गंगा", "कोसी", "सोन", "गंडक"],
      correctIndex: 1,
      explanation: "कोसी नदी बार-बार मार्ग बदलने और बाढ़ के कारण बिहार का शोक कहलाती है।",
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_questions").get()
  );

  // Invalid options length fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_questions").doc("q_bad").set({
      userId: ALICE_UID,
      examCategory: "BPSC",
      subject: "इतिहास",
      questionText: "Valid question text?",
      options: ["Only two", "Options"],
      correctIndex: 0,
      createdAt: now,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("custom_questions").get()
  );
});

test("Leaderboard: filtered public query succeeds; unfiltered query & cross-user write fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Kumar",
      targetExam: "BPSC",
      testsCompleted: 2,
      bestScorePercent: 92,
      averageScorePercent: 86,
      totalPoints: 184,
      visibility: "public",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered query matching rule succeeds
  await assertSucceeds(
    bobDb.collection("leaderboard").where("visibility", "==", "public").get()
  );

  // Unfiltered query must fail
  await assertFails(
    bobDb.collection("leaderboard").get()
  );

  // Cross-user update fails
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      totalPoints: 9999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
