const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_skillora_123";
const BOB_UID = "bob_skillora_456";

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

test("Unauthenticated user cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("enrollments").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("enrollments")
      .doc("kotlin_compose")
      .set({
        userId: ALICE_UID,
        courseId: "kotlin_compose",
        courseTitle: "Jetpack Compose Mastery",
        completedLessonIds: [],
        lastLessonId: "kc_1",
        quizBestScore: 0,
        quizAttempts: 0,
        progressPercent: 0,
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("User profile create, partial update, and security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Sharma",
      email: "aarav@example.com",
      dailyGoalMinutes: 30,
      streakDays: 3,
      totalMinutesLearned: 95,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalMinutes: 45,
      totalMinutesLearned: 120,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow field injection rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Out-of-bounds dailyGoalMinutes rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalMinutes: 500,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalMinutes: 20,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Immutable createdAt change rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Course enrollment create, list, update, and @DocumentId parity", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const enrollmentsRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("enrollments");

  await assertSucceeds(
    enrollmentsRef.doc("kotlin_compose").set({
      userId: ALICE_UID,
      courseId: "kotlin_compose",
      courseTitle: "Jetpack Compose Mastery",
      completedLessonIds: ["kc_1"],
      lastLessonId: "kc_2",
      quizBestScore: 0,
      quizAttempts: 0,
      progressPercent: 12,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Subcollection list without filter succeeds for owner
  await assertSucceeds(enrollmentsRef.get());

  // Partial progress + quiz update succeeds
  await assertSucceeds(
    enrollmentsRef.doc("kotlin_compose").update({
      completedLessonIds: ["kc_1", "kc_2"],
      lastLessonId: "kc_3",
      quizBestScore: 100,
      quizAttempts: 1,
      progressPercent: 25,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject extra `id` field (breaks @DocumentId)
  await assertFails(
    enrollmentsRef.doc("ui_systems").set({
      id: "ui_systems",
      userId: ALICE_UID,
      courseId: "ui_systems",
      courseTitle: "Design Systems",
      completedLessonIds: [],
      lastLessonId: "ds_1",
      quizBestScore: 0,
      quizAttempts: 0,
      progressPercent: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject courseId mismatch
  await assertFails(
    enrollmentsRef.doc("ui_systems").set({
      userId: ALICE_UID,
      courseId: "other_course",
      courseTitle: "Design Systems",
      completedLessonIds: [],
      lastLessonId: "ds_1",
      quizBestScore: 0,
      quizAttempts: 0,
      progressPercent: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Bookmarks create, list, delete succeed; update rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const bookmarksRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("bookmarks");

  await assertSucceeds(
    bookmarksRef.doc("kotlin_compose").set({
      userId: ALICE_UID,
      courseId: "kotlin_compose",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(bookmarksRef.get());
  await assertFails(
    bookmarksRef.doc("kotlin_compose").update({
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(bookmarksRef.doc("kotlin_compose").delete());
});

test("Study notes create, update, list, delete and length bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const notesRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("notes");

  await assertSucceeds(
    notesRef.doc("note_1").set({
      userId: ALICE_UID,
      courseId: "kotlin_compose",
      courseTitle: "Jetpack Compose Mastery",
      lessonId: "kc_1",
      lessonTitle: "Declarative Mental Model",
      content: "Remember to hoist state out of reusable UI components.",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(notesRef.get());

  await assertSucceeds(
    notesRef.doc("note_1").update({
      content: "State hoisting keeps composables stateless and testable.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Empty content rejected
  await assertFails(
    notesRef.doc("note_1").update({
      content: "",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable lessonId change rejected
  await assertFails(
    notesRef.doc("note_1").update({
      lessonId: "kc_2",
      content: "Updated",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(notesRef.doc("note_1").delete());
});

test("Cross-user isolation blocks Bob from reading or modifying Alice data", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    const now = new Date(Date.now() - 10000);
    await adminDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      dailyGoalMinutes: 20,
      streakDays: 1,
      totalMinutesLearned: 15,
      createdAt: now,
      updatedAt: now,
    });
    await adminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("n1")
      .set({
        userId: ALICE_UID,
        courseId: "kotlin_compose",
        courseTitle: "Jetpack Compose Mastery",
        lessonId: "kc_1",
        lessonTitle: "Intro",
        content: "Private study note",
        createdAt: now,
        updatedAt: now,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("n1").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("n1")
      .delete()
  );
});
