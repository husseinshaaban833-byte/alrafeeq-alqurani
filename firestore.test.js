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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("reading_progress").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
});

test("Owner can create and update user profile and reading_progress", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "أحمد محمد",
      email: "ahmed@example.com",
      khatmahTargetDays: 30,
      preferredReciterId: "ar.alafasy",
      readerTheme: "DARK_LUXURY",
      fontSizeSp: 24,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      readerTheme: "SEPIA_PARCHMENT",
      fontSizeSp: 26,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field & immutable createdAt overwrite
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  await assertSucceeds(
    aliceDb.collection("reading_progress").doc(ALICE_UID).set({
      userId: ALICE_UID,
      lastSurahNumber: 2,
      lastSurahName: "البقرة",
      lastAyahNumber: 286,
      lastPageNumber: 49,
      khatmahTargetDays: 30,
      khatmahProgressPercent: 65,
      surahProgressPercent: 100,
      pagesReadToday: 12,
      totalPagesRead: 392,
      streakCount: 7,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("reading_progress").doc(ALICE_UID).update({
      lastSurahNumber: 3,
      lastSurahName: "آل عمران",
      lastAyahNumber: 1,
      lastPageNumber: 50,
      khatmahProgressPercent: 66,
      surahProgressPercent: 1,
      pagesReadToday: 13,
      totalPagesRead: 393,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can manage favorites and notes while cross-user access is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("2_255").set({
      userId: ALICE_UID,
      surahNumber: 2,
      surahName: "البقرة",
      ayahNumber: 255,
      pageNumber: 42,
      ayahText: "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ",
      bookmarkType: "TADABBUR",
      note: "آية الكرسي للتدبر اليومي",
      colorTag: "YELLOW",
      pageLevel: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("2_255").update({
      colorTag: "GREEN",
      bookmarkType: "HIFZ",
      note: "مراجعة حفظ آية الكرسي",
      pageLevel: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("2_255").update({
      colorTag: "INVALID_COLOR",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_2_255").set({
      userId: ALICE_UID,
      surahNumber: 2,
      surahName: "البقرة",
      ayahNumber: 255,
      ayahText: "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ",
      noteText: "أعظم آية في كتاب الله، تبعث السكينة والطمأنينة.",
      tag: "تدبر",
      createdAt: now,
      updatedAt: now,
    })
  );

  // List subcollections allowed for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").get());

  // Bob cannot read or write Alice's documents
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("reading_progress").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_2_255").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_hijack").set({
      userId: BOB_UID,
      surahNumber: 1,
      surahName: "الفاتحة",
      ayahNumber: 1,
      ayahText: "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
      noteText: "Hijack",
      tag: "عام",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject @DocumentId `id` field in payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("1_1").set({
      id: "1_1",
      userId: ALICE_UID,
      surahNumber: 1,
      surahName: "الفاتحة",
      ayahNumber: 1,
      pageNumber: 1,
      ayahText: "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
      bookmarkType: "WIRD",
      createdAt: now,
      updatedAt: now,
    })
  );
});
