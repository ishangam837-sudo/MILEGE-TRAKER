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

function validTripPayload(uid, overrides = {}) {
  const now = Date.now();
  return {
    userId: uid,
    mode: "WALK",
    distanceMeters: 2450.5,
    durationSeconds: 1800,
    avgSpeedMps: 1.36,
    startTimeMillis: now - 1800000,
    endTimeMillis: now,
    manualEntry: false,
    routePoints: [
      { lat: 37.7749, lng: -122.4194 },
      { lat: 37.7760, lng: -122.4180 },
    ],
    createdAt: new Date(now - 2000),
    updatedAt: new Date(now - 2000),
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write trips", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("trips").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("trips").doc("trip_1").set(
      validTripPayload(ALICE_UID)
    )
  );
});

test("Authenticated owner can create, list, update note, and delete valid trips", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const tripsCol = aliceDb.collection("users").doc(ALICE_UID).collection("trips");

  // Empty list query succeeds
  await assertSucceeds(tripsCol.orderBy("startTimeMillis", "desc").get());

  // Create WALK trip (with optional note omitted)
  await assertSucceeds(tripsCol.doc("trip_walk_1").set(validTripPayload(ALICE_UID)));

  // Create VEHICLE trip with optional note
  await assertSucceeds(
    tripsCol.doc("trip_car_1").set(
      validTripPayload(ALICE_UID, {
        mode: "VEHICLE",
        distanceMeters: 18400.0,
        durationSeconds: 1200,
        avgSpeedMps: 15.33,
        note: "Morning commute",
      })
    )
  );

  // Partial update on note + updatedAt succeeds
  await assertSucceeds(
    tripsCol.doc("trip_walk_1").update({
      note: "Evening park loop",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // List query matching Kotlin repository succeeds
  await assertSucceeds(tripsCol.orderBy("startTimeMillis", "desc").get());

  // Delete trip succeeds
  await assertSucceeds(tripsCol.doc("trip_walk_1").delete());
});

test("Authenticated user cannot read, write, update, or delete another user's trips", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("trips")
      .doc("bob_trip_1")
      .set(validTripPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobTrips = aliceDb.collection("users").doc(BOB_UID).collection("trips");

  await assertFails(bobTrips.get());
  await assertFails(bobTrips.doc("bob_trip_1").get());
  await assertFails(bobTrips.doc("bob_trip_2").set(validTripPayload(ALICE_UID)));
  await assertFails(
    bobTrips.doc("bob_trip_1").update({
      note: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobTrips.doc("bob_trip_1").delete());
});

test("Security rules reject invalid payloads, ghost fields, immutable edits, and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const tripsCol = aliceDb.collection("users").doc(ALICE_UID).collection("trips");

  // Reject @DocumentId "id" field inside document body
  await assertFails(
    tripsCol.doc("trip_bad_id").set(validTripPayload(ALICE_UID, { id: "trip_bad_id" }))
  );

  // Reject ghost field
  await assertFails(
    tripsCol.doc("trip_ghost").set(validTripPayload(ALICE_UID, { isVerified: true }))
  );

  // Reject invalid mode
  await assertFails(
    tripsCol.doc("trip_bad_mode").set(validTripPayload(ALICE_UID, { mode: "FLIGHT" }))
  );

  // Reject negative distance
  await assertFails(
    tripsCol.doc("trip_neg_dist").set(validTripPayload(ALICE_UID, { distanceMeters: -10 }))
  );

  // Reject future timestamp
  await assertFails(
    tripsCol.doc("trip_future").set(
      validTripPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Reject mismatched userId
  await assertFails(
    tripsCol.doc("trip_spoof").set(validTripPayload(BOB_UID))
  );

  // Create valid doc, then verify immutable fields cannot be updated
  await assertSucceeds(tripsCol.doc("trip_immut").set(validTripPayload(ALICE_UID)));
  await assertFails(
    tripsCol.doc("trip_immut").update({
      distanceMeters: 99999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    tripsCol.doc("trip_immut").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
