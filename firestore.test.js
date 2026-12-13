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

function makeInitialBoardCells() {
  const cells = Array(30).fill("EMPTY");
  cells[0] = "PATISSERIE:1";
  cells[1] = "PATISSERIE:1";
  cells[5] = "TEA:1";
  cells[6] = "GIFT:1";
  return cells;
}

function makeValidProfile(uid, ts) {
  return {
    userId: uid,
    storeName: "Mochi Dream Store",
    themeId: "strawberry_cream",
    coins: 150,
    gems: 10,
    charmScore: 30,
    storeLevel: 1,
    storeXp: 0,
    energy: 40,
    ordersCompleted: 0,
    boardCells: makeInitialBoardCells(),
    unlockedThemes: ["strawberry_cream"],
    unlockedDecorIds: [
      "counter_pastel_wood",
      "shelf_berry_stand",
      "seating_cloud_bistro",
      "window_scallop_awning",
      "plush_bunny_basket",
      "lighting_warm_pendant",
    ],
    slotCounter: "counter_pastel_wood",
    slotShelf: "shelf_berry_stand",
    slotSeating: "seating_cloud_bistro",
    slotWindow: "window_scallop_awning",
    slotPlush: "plush_bunny_basket",
    slotLighting: "lighting_warm_pendant",
    mochiLevel: 1,
    matchaLevel: 0,
    berryLevel: 0,
    mochiAccessory: "pink_bow",
    matchaAccessory: "mint_bowtie",
    berryAccessory: "berry_beret",
    createdAt: ts,
    updatedAt: ts,
  };
}

function makeValidOrder(uid, ts) {
  return {
    userId: uid,
    customerName: "Mimi",
    customerSpecies: "BUNNY",
    itemChain: "PATISSERIE",
    itemTier: 2,
    rewardCoins: 45,
    rewardXp: 20,
    status: "ACTIVE",
    createdAt: ts,
    updatedAt: ts,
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write store profiles or orders", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").set(makeValidOrder(ALICE_UID, ts))
  );
});

test("Authenticated owner can create, read, and partially update ShopProfile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, created))
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update matching Kotlin repository updates
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      storeName: "Berry Ribbon Cafe",
      coins: 220,
      energy: 38,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid board size or future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      boardCells: ["EMPTY"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 300,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Authenticated owner can create, list, and complete StoreOrders with terminal locking", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const ordersRef = aliceDb.collection("users").doc(ALICE_UID).collection("orders");

  // List on empty subcollection must succeed
  await assertSucceeds(ordersRef.get());

  await assertSucceeds(ordersRef.doc("ord_1").set(makeValidOrder(ALICE_UID, created)));
  await assertSucceeds(ordersRef.where("status", "==", "ACTIVE").get());

  // Reject writing explicit @DocumentId `id` field
  await assertFails(
    ordersRef.doc("ord_2").set({
      id: "ord_2",
      ...makeValidOrder(ALICE_UID, created),
    })
  );

  // Transition ACTIVE -> COMPLETED
  await assertSucceeds(
    ordersRef.doc("ord_1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: cannot transition COMPLETED again
  await assertFails(
    ordersRef.doc("ord_1").update({
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation: Bob cannot read, list, or mutate Alice's store or orders", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, created));
    await db.collection("users").doc(ALICE_UID).collection("orders").doc("ord_alice").set(makeValidOrder(ALICE_UID, created));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ coins: 9999, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_alice").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_alice").update({
      status: "DISMISSED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
