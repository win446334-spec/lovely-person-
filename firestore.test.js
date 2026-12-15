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

test("Unauthenticated user: cannot read, list, or write birthdayWishes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("birthdayWishes").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("birthdayWishes")
      .doc("wish_1")
      .set({
        userId: ALICE_UID,
        recipientName: "Aanya",
        personalMessage: "Happy Birthday!",
        senderName: "Bushra",
        candlesBlown: false,
        poppedBalloons: 0,
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Authenticated owner: valid Kotlin create, partial update, list, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("birthdayWishes");

  // Create payload mirroring Kotlin repository (no @DocumentId `id` field)
  await assertSucceeds(
    col.doc("active_wish").set({
      userId: ALICE_UID,
      recipientName: "Aanya",
      personalMessage: "Wishing you a magical birthday!",
      senderName: "Bushra",
      candlesBlown: false,
      poppedBalloons: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // List query matching Kotlin repository
  await assertSucceeds(col.get());

  // Partial update mirroring Kotlin repository (preserving createdAt and userId)
  await assertSucceeds(
    col.doc("active_wish").update({
      candlesBlown: true,
      poppedBalloons: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    col.doc("active_wish").update({
      recipientName: "Aanya Sharma",
      personalMessage: "May all your dreams come true!",
      senderName: "With love",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    col.doc("active_wish").update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject ghost field / @DocumentId `id` field on create
  await assertFails(
    col.doc("ghost_wish").set({
      id: "ghost_wish",
      userId: ALICE_UID,
      recipientName: "Aanya",
      personalMessage: "Happy Birthday!",
      senderName: "Bushra",
      candlesBlown: false,
      poppedBalloons: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp (> request.time)
  await assertFails(
    col.doc("future_wish").set({
      userId: ALICE_UID,
      recipientName: "Aanya",
      personalMessage: "Happy Birthday!",
      senderName: "Bushra",
      candlesBlown: false,
      poppedBalloons: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject oversized recipientName (> 40 chars)
  await assertFails(
    col.doc("oversized_wish").set({
      userId: ALICE_UID,
      recipientName: "A".repeat(41),
      personalMessage: "Happy Birthday!",
      senderName: "Bushra",
      candlesBlown: false,
      poppedBalloons: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Delete succeeds for owner
  await assertSucceeds(col.doc("active_wish").delete());
});

test("Cross-user isolation: user cannot read, list, create, update, or delete another user's wishes", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("birthdayWishes")
      .doc("bob_wish")
      .set({
        userId: BOB_UID,
        recipientName: "Bob",
        personalMessage: "Happy Birthday Bob!",
        senderName: "Friend",
        candlesBlown: false,
        poppedBalloons: 1,
        createdAt: created,
        updatedAt: created,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobCol = aliceDb.collection("users").doc(BOB_UID).collection("birthdayWishes");

  await assertFails(bobCol.get());
  await assertFails(bobCol.doc("bob_wish").get());
  await assertFails(
    bobCol.doc("bob_wish").update({
      personalMessage: "Hijacked!",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobCol.doc("bob_wish").delete());
  await assertFails(
    bobCol.doc("spoof_wish").set({
      userId: ALICE_UID,
      recipientName: "Spoof",
      personalMessage: "Spoofed under Bob path",
      senderName: "Alice",
      candlesBlown: false,
      poppedBalloons: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
});
