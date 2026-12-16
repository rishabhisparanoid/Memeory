const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_upsc_1";
const BOB_UID = "bob_upsc_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function baselinePublicProfile(uid, overrides = {}) {
  const past = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Aarav Sharma",
    username: "aarav_sharma",
    bio: "UPSC CSE 2027 aspirant | Polity & Economy",
    examsPreparing: ["UPSC CSE", "UPPCS"],
    daysStudied: 1,
    currentlyStudying: "GS-2 Parliament & Federalism",
    studyMinutesToday: 0,
    totalStudyMinutes: 0,
    lastStudyDate: "2026-12-16",
    lastStudyRecordedAt: past,
    points: 0,
    readCount: 0,
    quizzesAnswered: 0,
    streakDays: 1,
    rankTitle: "Prelims Rookie",
    completedAffairIds: [],
    completedAffairTitles: [],
    avatarIndex: 2,
    avatarBase64: "",
    discoverable: true,
    createdAt: past,
    updatedAt: past,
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

test("Unauthenticated access is denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("publicProfiles").where("discoverable", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("publicProfiles").doc(ALICE_UID).set(baselinePublicProfile(ALICE_UID)));
});

test("Private user PII document is strictly owner-only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ email: "hijack@example.com", updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      id: ALICE_UID,
      userId: ALICE_UID,
      email: "alice@example.com",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("PublicProfile locks study stats on create and profile edit, allows identity edit and activity completion", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Creating with inflated study stats or XP is rejected
  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).set(
      baselinePublicProfile(ALICE_UID, { totalStudyMinutes: 300, daysStudied: 50 })
    )
  );
  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).set(
      baselinePublicProfile(ALICE_UID, { lastStudyRecordedAt: new Date(Date.now() - 3600000) })
    )
  );

  await assertSucceeds(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).set(baselinePublicProfile(ALICE_UID))
  );
  await assertSucceeds(
    bobDb.collection("publicProfiles").doc(BOB_UID).set(
      baselinePublicProfile(BOB_UID, { displayName: "Diya Nair", username: "diya_nair" })
    )
  );

  // Identity-only edit succeeds
  await assertSucceeds(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      displayName: "Aarav S.",
      username: "aarav.upsc",
      bio: "Focused on GS-3 & Mains Answer Writing",
      examsPreparing: ["UPSC CSE"],
      currentlyStudying: "Monetary Policy & Inflation",
      avatarBase64: "dGVzdF9hdmF0YXJfYmFzZTY0",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Profile edit attempting to alter daysStudied or studyMinutesToday or totalStudyMinutes is rejected
  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      displayName: "Aarav S.",
      daysStudied: 99,
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      displayName: "Aarav S.",
      studyMinutesToday: 400,
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      totalStudyMinutes: 600,
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Invalid uppercase/spaces username fails
  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      username: "Bad Name!",
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Activity completion updates XP & readCount without touching study hours
  await assertSucceeds(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      points: 25,
      readCount: 1,
      rankTitle: "Prelims Rookie",
      completedAffairIds: ["rbi_mpc_2026"],
      completedAffairTitles: ["RBI MPC Holds Repo at 6.5%"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user write rejected
  await assertFails(
    bobDb.collection("publicProfiles").doc(ALICE_UID).update({
      points: 9999,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Filtered query succeeds, unfiltered query fails
  await assertSucceeds(aliceDb.collection("publicProfiles").where("discoverable", "==", true).get());
  await assertFails(aliceDb.collection("publicProfiles").get());
});

test("Verified study time recording enforces real server-clock elapsed time and monotonic dates", async () => {
  // Seed Alice profile whose lastStudyRecordedAt was 125 seconds ago
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("publicProfiles").doc(ALICE_UID).set(
      baselinePublicProfile(ALICE_UID, {
        totalStudyMinutes: 10,
        studyMinutesToday: 10,
        daysStudied: 2,
        streakDays: 2,
        lastStudyDate: "2026-12-16",
        lastStudyRecordedAt: new Date(Date.now() - 125000),
      })
    );
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Claiming +5 minutes when only ~2 minutes elapsed fails
  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      totalStudyMinutes: 15,
      studyMinutesToday: 15,
      daysStudied: 2,
      streakDays: 2,
      lastStudyDate: "2026-12-16",
      lastStudyRecordedAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Claiming +2 minutes after 125s elapsed succeeds
  await assertSucceeds(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      totalStudyMinutes: 12,
      studyMinutesToday: 12,
      daysStudied: 2,
      streakDays: 2,
      lastStudyDate: "2026-12-16",
      lastStudyRecordedAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immediately claiming another +1 minute (< 45s later) fails
  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      totalStudyMinutes: 13,
      studyMinutesToday: 13,
      daysStudied: 2,
      streakDays: 2,
      lastStudyDate: "2026-12-16",
      lastStudyRecordedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Re-seed with 125s elapsed so elapsed-time passes, then verify lastStudyDate spoofing forward is rejected
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("publicProfiles").doc(ALICE_UID).update({
      lastStudyRecordedAt: new Date(Date.now() - 125000),
    });
  });

  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      totalStudyMinutes: 13,
      studyMinutesToday: 1,
      daysStudied: 3,
      streakDays: 3,
      lastStudyDate: "2099-01-01",
      lastStudyRecordedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("User subcollections (following, readAffairs, quizAttempts, studySessions) enforce owner isolation and immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("following").doc(BOB_UID).set({
      userId: ALICE_UID,
      targetUserId: BOB_UID,
      targetName: "Diya Nair",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("readAffairs").doc("rbi_mpc_2026").set({
      userId: ALICE_UID,
      affairId: "rbi_mpc_2026",
      title: "RBI MPC Holds Repo at 6.5%",
      paper: "GS-3",
      xpEarned: 25,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("attempt_1").set({
      userId: ALICE_UID,
      quizId: "daily_2026_12_16",
      score: 4,
      totalQuestions: 5,
      xpEarned: 80,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studySessions").doc("session_1").set({
      userId: ALICE_UID,
      minutes: 1,
      studyDate: "2026-12-16",
      topic: "GS-2 Polity & Current Affairs",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Study sessions, readAffairs, quizAttempts cannot be altered or deleted after recording
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("studySessions").doc("session_1").update({ minutes: 5 })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("studySessions").doc("session_1").delete()
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("following").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("readAffairs").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("studySessions").get());

  // Cross-user subcollection reads/writes fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("following").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("readAffairs").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("studySessions").get());
});
