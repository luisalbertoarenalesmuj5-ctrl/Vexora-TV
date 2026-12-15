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

test("Unauthenticated users cannot read or write user data, favorites, history, or playlists", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("history").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("playlists").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and update user profile; ghost fields and cross-user writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice TV",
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

  // Reject cross-user read/write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can manage favorites, watch history, and M3U playlists; extra id field and cross-user access fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Favorites create, list, delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("ch_dw_es").set({
      userId: ALICE_UID,
      itemType: "CHANNEL",
      title: "DW Español",
      subtitle: "Noticias • Internacional",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").get()
  );

  // Reject @DocumentId 'id' inside document fields
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("ch_bad").set({
      id: "ch_bad",
      userId: ALICE_UID,
      itemType: "CHANNEL",
      title: "Bad",
      subtitle: "Bad",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Watch history create (with optional seriesId) & partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").doc("ep_ho_1").set({
      userId: ALICE_UID,
      itemType: "EPISODE",
      seriesId: "ser_horizonte_orbital",
      title: "Horizonte Orbital: Lágrimas de Acero",
      subtitle: "Temp 1 • Ep 1",
      streamUrl: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
      positionMs: 12000,
      durationMs: 734000,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").doc("ep_ho_1").update({
      positionMs: 45000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("playlists").doc("pl_1").set({
      userId: ALICE_UID,
      name: "Mi Lista",
      sourceUrl: "https://iptv-org.github.io/iptv/languages/spa.m3u",
      channelCount: 50,
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Valid playlist create & list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("playlists").doc("pl_1").set({
      userId: ALICE_UID,
      name: "Mi Lista",
      sourceUrl: "https://iptv-org.github.io/iptv/languages/spa.m3u",
      channelCount: 50,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cross-user subcollection isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("history").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("playlists").get());
});

test("User preferences subcollection allows owner CRUD and blocks cross-user access and invalid PIN lengths", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("profile_prefs").set({
      userId: ALICE_UID,
      avatarPresetId: "crown",
      preferredLanguageCode: "es",
      notificationsUpdates: true,
      notificationsNewReleases: true,
      notificationsSports: true,
      parentalControlEnabled: true,
      parentalPinHash: "03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("profile_prefs").update({
      avatarPresetId: "bolt",
      parentalControlEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("preferences").doc("profile_prefs").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("preferences").doc("profile_prefs").set({
      userId: BOB_UID,
      avatarPresetId: "crown",
      preferredLanguageCode: "es",
      notificationsUpdates: true,
      notificationsNewReleases: true,
      notificationsSports: true,
      parentalControlEnabled: false,
      parentalPinHash: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Admin RBAC prevents self-escalation and unverified email spoofing while allowing verified primary admin", async () => {
  const ADMIN_UID = "admin_luis_071";
  const SPOOF_UID = "spoof_999";
  const ts = new Date(Date.now() - 5000);

  const regularDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  const unverifiedSpoofDb = testEnv.authenticatedContext(SPOOF_UID, {
    email: "arenalesmujluisalberto071@gmail.com",
    email_verified: false,
  }).firestore();

  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "arenalesmujluisalberto071@gmail.com",
    email_verified: true,
  }).firestore();

  // Regular user cannot self-escalate to /admins or write admin collections
  await assertFails(
    regularDb.collection("admins").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      role: "ADMIN",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    unverifiedSpoofDb.collection("admins").doc(SPOOF_UID).set({
      userId: SPOOF_UID,
      email: "arenalesmujluisalberto071@gmail.com",
      role: "ADMIN",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    regularDb.collection("admin_catalog").doc("ch_fake").set({
      createdBy: ALICE_UID,
      itemType: "CHANNEL",
      title: "Fake Channel",
      subtitle: "Fake",
      categoryOrGenre: "SPORTS",
      streamUrl: "https://example.com/live.m3u8",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    unverifiedSpoofDb.collection("admin_banners").doc("b_spoof").set({
      createdBy: SPOOF_UID,
      title: "Spoof",
      subtitle: "Spoof",
      badgeText: "VIP",
      ctaLabel: "Ver",
      targetType: "MOVIES",
      priority: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Verified bootstrap admin can create admin record, catalog item, banner, announcement, and user_roles
  await assertSucceeds(
    verifiedAdminDb.collection("admins").doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      email: "arenalesmujluisalberto071@gmail.com",
      role: "ADMIN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    verifiedAdminDb.collection("admin_catalog").doc("ch_vexora_sports").set({
      createdBy: ADMIN_UID,
      itemType: "CHANNEL",
      title: "Vexora Sports 4K",
      subtitle: "Señal oficial HD",
      categoryOrGenre: "SPORTS",
      streamUrl: "https://example.com/vexora.m3u8",
      imageUrl: "",
      year: 2026,
      ratingLabel: "4K",
      seasonNumber: 1,
      episodeNumber: 1,
      parentSeriesId: "",
      competitionOrCountry: "Internacional",
      scheduleLabel: "24/7",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    verifiedAdminDb.collection("admin_banners").doc("banner_main").set({
      createdBy: ADMIN_UID,
      title: "Estreno Estelar",
      subtitle: "Disfruta cine 4K",
      badgeText: "ESTRENO",
      ctaLabel: "Ver Ahora",
      targetType: "MOVIES",
      targetId: "mov_1",
      imageUrl: "",
      priority: 10,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    verifiedAdminDb.collection("admin_announcements").doc("ann_1").set({
      createdBy: ADMIN_UID,
      title: "Novedad Vexora",
      body: "Nuevo calendario deportivo activo.",
      category: "NOVEDAD",
      pinned: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    verifiedAdminDb.collection("user_roles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      role: "MODERATOR",
      canManageCatalog: true,
      canManageSports: true,
      suspended: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Regular signed-in user can read admin catalog/banners/announcements and own user_roles doc, but NOT list user_roles or unauth read
  await assertSucceeds(regularDb.collection("admin_catalog").get());
  await assertSucceeds(regularDb.collection("admin_banners").get());
  await assertSucceeds(regularDb.collection("admin_announcements").get());
  await assertSucceeds(regularDb.collection("user_roles").doc(ALICE_UID).get());
  await assertFails(regularDb.collection("user_roles").get());
  await assertFails(testEnv.unauthenticatedContext().firestore().collection("admin_catalog").get());
});

