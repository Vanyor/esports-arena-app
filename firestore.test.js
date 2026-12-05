const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const ADMIN_UID = "admin_uid_999";
const SPOOF_UID = "spoof_uid_000";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    uid,
    name: "ProStriker",
    email: "player@example.com",
    ffUid: "1948273610",
    bgmiId: "5123498761",
    depositedBalance: 150,
    winningBalance: 100,
    profileCompleted: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validMatchPayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    gameType: "Free Fire",
    title: "Solo Custom Room #1",
    map: "Bermuda",
    mode: "Solo",
    perspective: "Classic",
    dateTime: "Today, 8:00 PM",
    entryFee: 10,
    prizePool: 500,
    perKill: 8,
    totalSlots: 48,
    filledSlots: 36,
    adminInGameId: "7700112299",
    adminInGameName: "ArenaHostFF",
    status: "upcoming",
    matchStartTime: new Date(Date.now() + 3600000),
    sortOrder: 1,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: "shyambabaghee@gmail.com",
    email_verified: true,
  });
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

test("Unauthenticated & global fallback: denied across all collections and unknown paths", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("matches").get());
  await assertFails(unauthDb.collection("matches").where("status", "in", ["upcoming", "live"]).get());
  await assertFails(unauthDb.collection("joined_matches").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("admins").doc(ADMIN_UID).get());
  await assertFails(unauthDb.collection("notification_requests").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Global fallback blocks writes/reads on unlisted collections even for signed-in users
  await assertFails(aliceDb.collection("unknown_collection").doc("doc_1").set({ foo: "bar" }));
  await assertFails(aliceDb.collection("unknown_collection").get());
});

test("Admins collection: role-based access, email verification guard, and self-escalation blocked", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofDb = testEnv.authenticatedContext(SPOOF_UID, {
    email: "shyambabaghee@gmail.com",
    email_verified: false,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Regular player & unverified email spoof CANNOT grant themselves admin access
  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "attacker@example.com",
      role: "super_admin",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    spoofDb.collection("admins").doc(SPOOF_UID).set({
      uid: SPOOF_UID,
      email: "shyambabaghee@gmail.com",
      role: "super_admin",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(aliceDb.collection("admins").get());

  // Verified admin can register another admin doc & list admins
  await assertSucceeds(
    adminDb.collection("admins").doc(BOB_UID).set({
      uid: BOB_UID,
      email: "mod@example.com",
      name: "Arena Mod",
      role: "moderator",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(adminDb.collection("admins").get());

  // Bob (now in /admins/{uid}) can read own admin doc, but Alice cannot read Bob's
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(bobDb.collection("admins").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("admins").doc(BOB_UID).get());
});

test("Users collection: owner CRUD, profile update, balance update, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Reject ghost field on create
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, { isAdmin: true }))
  );

  // Reject future timestamp
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // Owner read & profile update succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      name: "GhostRiderOP",
      ffUid: "9988776655",
      bgmiId: "5544332211",
      profileCompleted: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner can update FCM device token
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fcmToken: "fcm_token_sample_xyz_123",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Cross-user read & update rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fcmToken: "hijacked_token",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      depositedBalance: 99999,
      winningBalance: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Transactions subcollection: owner read/create succeeds; invalid type, cross-user, and update fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      type: "deposit",
      title: "Wallet Deposit via UPI",
      subtitle: "UPI Ref: EA123456",
      referenceId: "EA123456",
      amountInr: 100,
      credit: true,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_bad").set({
      userId: ALICE_UID,
      type: "hacked_credit",
      title: "Invalid",
      subtitle: "Bad type",
      amountInr: 100,
      credit: true,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({
      amountInr: 9999,
    })
  );

  const adminDb = adminContext().firestore();
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_prize_1").set({
      userId: ALICE_UID,
      type: "match_winnings",
      title: "Match Winnings / Prize",
      subtitle: "Solo Custom Room #1 • 1st Place",
      referenceId: "ff_solo_1",
      amountInr: 500,
      credit: true,
      createdAt: new Date(Date.now() - 500),
    })
  );
});

test("Matches, root joined_matches, and matches/{matchId}/joined_matches subcollection: admin & player rules", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Non-admin CANNOT create or modify admin host details on matches
  await assertFails(aliceDb.collection("matches").doc("ff_solo_1").set(validMatchPayload()));

  // Admin creates match cleanly without roomId/roomPassword
  await assertSucceeds(adminDb.collection("matches").doc("ff_solo_1").set(validMatchPayload()));

  // Non-admin CANNOT update adminInGameId/status
  await assertFails(
    aliceDb.collection("matches").doc("ff_solo_1").update({
      adminInGameId: "HACKED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin CAN update official In-Game ID / Name & status updates
  await assertSucceeds(
    adminDb.collection("matches").doc("ff_solo_1").update({
      adminInGameId: "9988776655",
      adminInGameName: "OfficialArenaAdmin",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Signed-in players CAN list matches
  await assertSucceeds(aliceDb.collection("matches").get());
  await assertSucceeds(
    aliceDb.collection("matches").where("status", "in", ["upcoming", "live", "completed"]).get()
  );

  // Root joined_matches: unfiltered query fails; user-scoped query succeeds
  await assertFails(aliceDb.collection("joined_matches").get());
  await assertSucceeds(
    aliceDb.collection("joined_matches").where("userId", "==", ALICE_UID).get()
  );

  // Joining /joined_matches without inGameId must fail
  await assertFails(
    aliceDb.collection("joined_matches").doc(`ff_solo_1_${ALICE_UID}`).set({
      userId: ALICE_UID,
      matchId: "ff_solo_1",
      gameType: "Free Fire",
      matchTitle: "Solo Custom Room #1",
      ign: "GhostRiderOP",
      inGameName: "GhostRiderOP",
      slotNumber: 37,
      entryFeePaid: 10,
      joinedAt: new Date(Date.now() - 350),
    })
  );

  // Atomic batch/transaction joining match (mirrors Kotlin joinMatchTransaction)
  const batch = aliceDb.batch();
  const joinNow = new Date(Date.now() - 300);
  batch.update(aliceDb.collection("users").doc(ALICE_UID), {
    depositedBalance: 140,
    winningBalance: 100,
    updatedAt: joinNow,
  });
  batch.update(aliceDb.collection("matches").doc("ff_solo_1"), {
    filledSlots: 37,
    updatedAt: joinNow,
  });
  batch.set(aliceDb.collection("joined_matches").doc(`ff_solo_1_${ALICE_UID}`), {
    userId: ALICE_UID,
    matchId: "ff_solo_1",
    gameType: "Free Fire",
    matchTitle: "Solo Custom Room #1",
    ign: "GhostRiderOP",
    inGameName: "GhostRiderOP",
    inGameId: "1948273610",
    slotNumber: 37,
    entryFeePaid: 10,
    joinedAt: joinNow,
  });
  batch.set(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_join_1"), {
    userId: ALICE_UID,
    type: "match_entry",
    title: "Joined Solo Custom Room #1",
    subtitle: "Free Fire • Bermuda",
    amountInr: 10,
    credit: false,
    createdAt: joinNow,
  });
  await assertSucceeds(batch.commit());

  // Nested subcollection matches/{matchId}/joined_matches/{participantId} ownership & admin rules
  await assertSucceeds(
    aliceDb.collection("matches").doc("ff_solo_1").collection("joined_matches").doc(ALICE_UID).set({
      userId: ALICE_UID,
      matchId: "ff_solo_1",
      gameType: "Free Fire",
      matchTitle: "Solo Custom Room #1",
      ign: "GhostRiderOP",
      inGameName: "GhostRiderOP",
      inGameId: "1948273610",
      slotNumber: 37,
      entryFeePaid: 10,
      joinedAt: joinNow,
    })
  );
  // Bob cannot list all participants or read Alice's participant doc, nor spoof Alice's UID
  await assertFails(
    bobDb.collection("matches").doc("ff_solo_1").collection("joined_matches").get()
  );
  await assertFails(
    bobDb.collection("matches").doc("ff_solo_1").collection("joined_matches").doc(ALICE_UID).get()
  );
  // Admin CAN list all participants in the match subcollection
  await assertSucceeds(
    adminDb.collection("matches").doc("ff_solo_1").collection("joined_matches").get()
  );

  // Admin CAN mark match completed and declare winner
  await assertSucceeds(
    adminDb.collection("matches").doc("ff_solo_1").update({
      status: "completed",
      winnerId: ALICE_UID,
      winnerName: "GhostRiderOP",
      winnerPrize: 500,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Notification requests queue: admin-only read/create/update with match integrity; non-admins denied", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(adminDb.collection("matches").doc("ff_solo_1").set(validMatchPayload()));

  // Regular user cannot queue or read push notification requests
  await assertFails(
    aliceDb.collection("notification_requests").doc("notif_1").set({
      matchId: "ff_solo_1",
      topic: "match_ff_solo_1",
      title: "Room Ready",
      body: "ID: 4829104 Pass: FF800",
      createdBy: ALICE_UID,
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(aliceDb.collection("notification_requests").get());

  // Admin cannot enqueue for non-existent match
  await assertFails(
    adminDb.collection("notification_requests").doc("notif_missing_match").set({
      matchId: "nonexistent_match",
      topic: "match_nonexistent",
      title: "Room Ready",
      body: "Test",
      createdBy: ADMIN_UID,
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin can enqueue & update delivery status cleanly
  await assertSucceeds(
    adminDb.collection("notification_requests").doc("notif_1").set({
      matchId: "ff_solo_1",
      topic: "match_ff_solo_1",
      title: "Room ID & Password Live",
      body: "Join Room 4829104 / Pass FF800",
      createdBy: ADMIN_UID,
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("notification_requests").doc("notif_1").update({
      status: "sent",
      sentCount: 36,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(adminDb.collection("notification_requests").get());

  // Non-admin still cannot read queued notification body containing room password
  await assertFails(aliceDb.collection("notification_requests").doc("notif_1").get());
});

test("Withdrawal requests & walletBalance sync: atomic payout deduction, admin approval, and cross-user isolation", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, { walletBalance: 250 }))
  );

  // Admin can update walletBalance directly
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      walletBalance: 400,
      updatedAt: now,
    })
  );

  // Below minimum ₹50 & spoofed status rejected
  await assertFails(
    aliceDb.collection("withdrawal_requests").doc("wd_low").set({
      userId: ALICE_UID,
      amount: 25,
      upiId: "prostriker@paytm",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("withdrawal_requests").doc("wd_spoof").set({
      userId: ALICE_UID,
      amount: 50,
      upiId: "prostriker@okaxis",
      status: "approved",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Atomic withdrawal batch matching Kotlin withdrawWinnings (400 - 80 = 320)
  const batch = aliceDb.batch();
  batch.update(aliceDb.collection("users").doc(ALICE_UID), {
    depositedBalance: 220,
    winningBalance: 100,
    walletBalance: 320,
    updatedAt: now,
  });
  batch.set(aliceDb.collection("withdrawal_requests").doc("wd_valid_1"), {
    userId: ALICE_UID,
    amount: 80,
    upiId: "pro.striker-1@paytm",
    status: "pending",
    createdAt: now,
    updatedAt: now,
  });
  batch.set(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_wd_1"), {
    userId: ALICE_UID,
    type: "withdrawal",
    title: "Withdrawal Request",
    subtitle: "UPI: pro.striker-1@paytm • Pending Admin Approval",
    amountInr: 80,
    credit: false,
    createdAt: now,
  });
  await assertSucceeds(batch.commit());

  const updatedUserSnap = await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  assert.equal(updatedUserSnap.data().walletBalance, 320);

  const wdListSnap = await assertSucceeds(
    aliceDb.collection("withdrawal_requests").where("userId", "==", ALICE_UID).get()
  );
  assert.equal(wdListSnap.size, 1);
  assert.equal(wdListSnap.docs[0].data().amount, 80);
  assert.equal(wdListSnap.docs[0].data().upiId, "pro.striker-1@paytm");
  assert.equal(wdListSnap.docs[0].data().status, "pending");

  await assertFails(aliceDb.collection("withdrawal_requests").get());
  await assertFails(bobDb.collection("withdrawal_requests").doc("wd_valid_1").get());

  // Player cannot approve own withdrawal, Admin CAN approve
  await assertFails(
    aliceDb.collection("withdrawal_requests").doc("wd_valid_1").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    adminDb.collection("withdrawal_requests").doc("wd_valid_1").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Payments collection: authenticated owner/admin access, schema validation, and terminal state lock", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  const validPayment = {
    transactionId: "TXN_EA_99887766",
    userId: ALICE_UID,
    amount: 250,
    qrCodeUrl: "upi://pay?pa=esportsarena@icici&am=250.00&tr=TXN_EA_99887766",
    verificationStatus: "pending",
    createdAt: now,
    updatedAt: now,
  };

  // Unauthenticated reads and writes must fail
  await assertFails(unauthDb.collection("payments").get());
  await assertFails(unauthDb.collection("payments").doc("pay_unauth").set(validPayment));

  // Self-verifying or invalid QR URL or spoofed userId or extra ghost fields must fail
  await assertFails(
    aliceDb.collection("payments").doc("pay_self_verified").set({
      ...validPayment,
      verificationStatus: "verified",
    })
  );
  await assertFails(
    aliceDb.collection("payments").doc("pay_bad_qr").set({
      ...validPayment,
      qrCodeUrl: "javascript:alert(1)",
    })
  );
  await assertFails(
    aliceDb.collection("payments").doc("pay_spoof").set({
      ...validPayment,
      userId: BOB_UID,
    })
  );
  await assertFails(
    aliceDb.collection("payments").doc("pay_ghost").set({
      ...validPayment,
      isApproved: true,
    })
  );

  // Authenticated payer creates valid pending payment
  await assertSucceeds(aliceDb.collection("payments").doc("pay_1").set(validPayment));

  // Filtered query by owner succeeds; unfiltered list by regular user fails
  await assertSucceeds(aliceDb.collection("payments").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("payments").get());

  // Cross-user read & update rejected
  await assertFails(bobDb.collection("payments").doc("pay_1").get());
  await assertFails(
    bobDb.collection("payments").doc("pay_1").update({
      qrCodeUrl: "https://evil.example.com/qr.png",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner can refresh QR code URL while pending, but cannot self-verify or alter amount/transactionId
  await assertSucceeds(
    aliceDb.collection("payments").doc("pay_1").update({
      qrCodeUrl: "https://storage.googleapis.com/tournamentapp/qr/pay_1.png",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    aliceDb.collection("payments").doc("pay_1").update({
      verificationStatus: "verified",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    aliceDb.collection("payments").doc("pay_1").update({
      amount: 99999,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Admin can list all payments and verify pending payment
  await assertSucceeds(adminDb.collection("payments").get());
  await assertSucceeds(
    adminDb.collection("payments").doc("pay_1").update({
      verificationStatus: "verified",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Terminal state lock: once verified, no further updates or deletes allowed
  await assertFails(
    adminDb.collection("payments").doc("pay_1").update({
      verificationStatus: "rejected",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(aliceDb.collection("payments").doc("pay_1").delete());

  // Deposit request with Amount + Transaction ID / UTR only (qrCodeUrl omitted) also succeeds
  await assertSucceeds(
    aliceDb.collection("payments").doc("pay_utr_only").set({
      transactionId: "UTR412345678901",
      userId: ALICE_UID,
      amount: 500,
      verificationStatus: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User block enforcement: admin can block/unblock, user cannot self-block or mutate while blocked", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // User cannot create account pre-blocked or update isBlocked themselves
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, { isBlocked: true }))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isBlocked: true,
      updatedAt: now,
    })
  );

  // Admin blocks Alice
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      isBlocked: true,
      updatedAt: now,
    })
  );

  // While blocked, Alice can still read her user doc (so app detects isBlocked == true) but cannot update it
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      name: "StillBlocked",
      ffUid: "11223344",
      bgmiId: "55667788",
      profileCompleted: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin unblocks Alice
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      isBlocked: false,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

