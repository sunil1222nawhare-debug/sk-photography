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

// --- ENQUIRIES SECURITY & PARITY TESTS ---

test("Unauthenticated user cannot read or write enquiries", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("enquiries").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("enquiries")
      .doc("enq_1")
      .set({
        userId: ALICE_UID,
        customerName: "Guest",
        phone: "9359827107",
        serviceCategory: "Wedding Photography",
        estimatedAmountInr: 0,
        status: "PENDING",
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("Authenticated owner: valid Kotlin enquiry create, update, cancel & terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const enqRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("enquiries")
    .doc("enq_1");

  // Valid create matching Kotlin StudioRepository.submitEnquiry payload (no @DocumentId id)
  await assertSucceeds(
    enqRef.set({
      userId: ALICE_UID,
      customerName: "Aarav Sharma",
      phone: "9876543210",
      email: "aarav@example.com",
      serviceCategory: "Karizma Album Photography",
      eventDate: "2027-02-14",
      albumSheets: 40,
      estimatedAmountInr: 24000,
      message: "Need metallic velvet Karizma album.",
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List own enquiries succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("enquiries").get()
  );

  // Partial update of message & sheet count succeeds
  await assertSucceeds(
    enqRef.update({
      albumSheets: 50,
      estimatedAmountInr: 30000,
      message: "Updated to 50 sheets.",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Immutable field tamper (createdAt) rejected
  await assertFails(
    enqRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field shadow update rejected
  await assertFails(
    enqRef.update({
      isVerified: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cancel transitions to terminal CANCELLED
  await assertSucceeds(
    enqRef.update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Subsequent update after CANCELLED is blocked (terminal state lock)
  await assertFails(
    enqRef.update({
      message: "Trying to reopen cancelled enquiry",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Enquiry rejects @DocumentId id field, future timestamp, and cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Reject extra @DocumentId 'id' field on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("enquiries")
      .doc("enq_bad_id")
      .set({
        id: "enq_bad_id",
        userId: ALICE_UID,
        customerName: "Aarav",
        phone: "9876543210",
        serviceCategory: "Wedding Photography",
        estimatedAmountInr: 0,
        status: "PENDING",
        createdAt: now,
        updatedAt: now,
      })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("enquiries")
      .doc("enq_future")
      .set({
        userId: ALICE_UID,
        customerName: "Aarav",
        phone: "9876543210",
        serviceCategory: "Wedding Photography",
        estimatedAmountInr: 0,
        status: "PENDING",
        createdAt: new Date(Date.now() + 60000),
        updatedAt: now,
      })
  );

  // Seed Bob's enquiry and verify Alice cannot read or modify it
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("enquiries")
      .doc("bob_enq")
      .set({
        userId: BOB_UID,
        customerName: "Bob",
        phone: "9111122222",
        serviceCategory: "Parties Photography",
        estimatedAmountInr: 0,
        status: "PENDING",
        createdAt: now,
        updatedAt: now,
      });
  });

  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("enquiries").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("enquiries")
      .doc("bob_enq")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("enquiries")
      .doc("enq_spoof")
      .set({
        userId: ALICE_UID,
        customerName: "Spoof",
        phone: "9111122222",
        serviceCategory: "Wedding Photography",
        estimatedAmountInr: 0,
        status: "PENDING",
        createdAt: now,
        updatedAt: now,
      })
  );
});

// --- CLOUD GALLERY ITEMS TESTS ---

test("Authenticated owner: valid gallery_items CRUD & validation bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);
  const itemRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("gallery_items")
    .doc("photo_1");

  await assertSucceeds(
    itemRef.set({
      userId: ALICE_UID,
      title: "Royal Mandap Portrait",
      category: "Wedding",
      imageUrl: "https://images.example.com/wedding-01.jpg",
      caption: "Captured at twilight.",
      createdAt: now,
      updatedAt: now,
    })
  );

  // List succeeds for owner, fails for Bob
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("gallery_items").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("gallery_items").get()
  );

  // Invalid URL scheme rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("gallery_items")
      .doc("photo_bad_url")
      .set({
        userId: ALICE_UID,
        title: "Bad URL",
        category: "Wedding",
        imageUrl: "javascript:alert(1)",
        createdAt: now,
        updatedAt: now,
      })
  );

  // Delete succeeds for owner
  await assertSucceeds(itemRef.delete());
});

// --- STUDIO SETTINGS (MAPS ADDRESS) TESTS ---

test("Authenticated owner: studio_settings create, update & isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);
  const locRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("studio_settings")
    .doc("location");

  await assertSucceeds(
    locRef.set({
      userId: ALICE_UID,
      addressLine: "Shop 12, Royal Plaza, MG Road",
      city: "Pune, Maharashtra",
      mapsQuery: "SK Photography Studio, MG Road, Pune",
      studioHours: "10:00 AM - 9:00 PM",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    locRef.update({
      addressLine: "Studio 24, Gold Square, FC Road",
      mapsQuery: "SK Photography Studio, FC Road, Pune",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("studio_settings")
      .doc("location")
      .get()
  );
});
