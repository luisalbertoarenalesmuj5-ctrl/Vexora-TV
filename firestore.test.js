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

  // Allow owner to repair a legacy profile missing createdAt/userId while keeping ghost fields blocked
  const LEGACY_UID = "legacy_user_789";
  const legacyDb = testEnv.authenticatedContext(LEGACY_UID).firestore();
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(LEGACY_UID).set({
      email: "legacy@example.com",
      displayName: "Legacy",
    });
  });
  await assertSucceeds(
    legacyDb.collection("users").doc(LEGACY_UID).update({
      userId: LEGACY_UID,
      email: "legacy@example.com",
      displayName: "Legacy TV",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    legacyDb.collection("users").doc(LEGACY_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 200),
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

test("Admin RBAC prevents self-escalation, unverified spoofing, and unauthorized emails while granting equal permissions to both official admins", async () => {
  const ADMIN1_UID = "admin_mguate";
  const ADMIN2_UID = "admin_luisalberto";
  const SPOOF_UID = "spoof_999";
  const OLD_EMAIL_UID = "old_email_071";
  const ts = new Date(Date.now() - 5000);

  const regularDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  const unverifiedSpoofDb = testEnv.authenticatedContext(SPOOF_UID, {
    email: "mguate764@gmail.com",
    email_verified: false,
  }).firestore();

  const oldEmailDb = testEnv.authenticatedContext(OLD_EMAIL_UID, {
    email: "arenalesmujluisalberto071@gmail.com",
    email_verified: true,
  }).firestore();

  const admin1Db = testEnv.authenticatedContext(ADMIN1_UID, {
    email: "mguate764@gmail.com",
    email_verified: true,
  }).firestore();

  const admin2Db = testEnv.authenticatedContext(ADMIN2_UID, {
    email: "Luisalbertoarenalesmuj5@gmail.com",
    email_verified: true,
  }).firestore();

  // Regular user, unverified spoof, and old email cannot self-escalate or write admin collections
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
      email: "mguate764@gmail.com",
      role: "ADMIN",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    oldEmailDb.collection("admins").doc(OLD_EMAIL_UID).set({
      userId: OLD_EMAIL_UID,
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

  // Admin 1 and Admin 2 both have identical full permissions
  await assertSucceeds(
    admin1Db.collection("admins").doc(ADMIN1_UID).set({
      userId: ADMIN1_UID,
      email: "mguate764@gmail.com",
      role: "ADMIN",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    admin2Db.collection("admins").doc(ADMIN2_UID).set({
      userId: ADMIN2_UID,
      email: "luisalbertoarenalesmuj5@gmail.com",
      role: "ADMIN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    admin1Db.collection("admin_catalog").doc("ch_vexora_sports").set({
      createdBy: ADMIN1_UID,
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

  // Admin 2 can update/publish banners, announcements, and user_roles equally
  await assertSucceeds(
    admin2Db.collection("admin_banners").doc("banner_main").set({
      createdBy: ADMIN2_UID,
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
    admin2Db.collection("admin_announcements").doc("ann_1").set({
      createdBy: ADMIN2_UID,
      title: "Novedad Vexora",
      body: "Nuevo calendario deportivo activo.",
      category: "NOVEDAD",
      pinned: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    admin1Db.collection("user_roles").doc(ALICE_UID).set({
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

  await assertSucceeds(regularDb.collection("admin_catalog").get());
  await assertSucceeds(regularDb.collection("admin_banners").get());
  await assertSucceeds(regularDb.collection("admin_announcements").get());
  await assertSucceeds(regularDb.collection("user_roles").doc(ALICE_UID).get());
  await assertFails(regularDb.collection("user_roles").get());
  await assertFails(testEnv.unauthenticatedContext().firestore().collection("admin_catalog").get());
});

test("VEXORA TV STUDIO enforces equal admin access, immutable audit logs, backups, AI repairs, and HTTPS/SHA-256 app_releases", async () => {
  const ADMIN1_UID = "admin_mguate";
  const ADMIN2_UID = "admin_luisalberto";
  const ts = new Date(Date.now() - 5000);
  const validSha = "a".repeat(64);

  const regularDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const unverifiedAdminDb = testEnv.authenticatedContext("spoof_u", {
    email: "Luisalbertoarenalesmuj5@gmail.com",
    email_verified: false,
  }).firestore();
  const admin1Db = testEnv.authenticatedContext(ADMIN1_UID, {
    email: "mguate764@gmail.com",
    email_verified: true,
  }).firestore();
  const admin2Db = testEnv.authenticatedContext(ADMIN2_UID, {
    email: "Luisalbertoarenalesmuj5@gmail.com",
    email_verified: true,
  }).firestore();

  // 1. studio_config: Admin 1 creates, Admin 2 updates, regular user reads only
  await assertSucceeds(
    admin1Db.collection("studio_config").doc("global_config").set({
      updatedByUid: ADMIN1_UID,
      updatedByEmail: "mguate764@gmail.com",
      themePresetId: "OBSIDIAN_PRO",
      heroTitle: "VEXORA TV",
      heroSubtitle: "Streaming Pro",
      heroBadgeText: "ULTRA PRO",
      heroCtaLabel: "Ver Ahora",
      showSportsRail: true,
      showMoviesRail: true,
      showSeriesRail: true,
      showLiveTvRail: true,
      maintenanceNoticeEnabled: false,
      maintenanceNoticeText: "",
      revision: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    admin2Db.collection("studio_config").doc("global_config").update({
      updatedByUid: ADMIN2_UID,
      updatedByEmail: "luisalbertoarenalesmuj5@gmail.com",
      themePresetId: "ELECTRIC_VIOLET",
      revision: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(regularDb.collection("studio_config").doc("global_config").get());
  await assertFails(unauthDb.collection("studio_config").doc("global_config").get());
  await assertFails(
    regularDb.collection("studio_config").doc("global_config").update({
      updatedByUid: ALICE_UID,
      updatedByEmail: "alice@example.com",
      themePresetId: "CYBER_BLUE",
      revision: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(admin1Db.collection("studio_config").doc("global_config").delete());

  // 2. studio_backups: admin-only read/create/delete, no updates
  await assertSucceeds(
    admin1Db.collection("studio_backups").doc("bkp_1").set({
      createdByUid: ADMIN1_UID,
      createdByEmail: "mguate764@gmail.com",
      label: "Backup inicial",
      themePresetId: "OBSIDIAN_PRO",
      heroTitle: "VEXORA TV",
      heroSubtitle: "Streaming Pro",
      heroBadgeText: "ULTRA PRO",
      heroCtaLabel: "Ver Ahora",
      showSportsRail: true,
      showMoviesRail: true,
      showSeriesRail: true,
      showLiveTvRail: true,
      revision: 1,
      createdAt: ts,
    })
  );
  await assertSucceeds(admin2Db.collection("studio_backups").get());
  await assertFails(regularDb.collection("studio_backups").get());
  await assertFails(admin2Db.collection("studio_backups").doc("bkp_1").update({ label: "Tampered" }));

  // 3. studio_audit_logs: admin create/read, strictly immutable (no update/delete by anyone)
  await assertSucceeds(
    admin1Db.collection("studio_audit_logs").doc("log_1").set({
      actorUid: ADMIN1_UID,
      actorEmail: "mguate764@gmail.com",
      actionType: "SECURITY_CHECK",
      targetId: "studio_security",
      summary: "Chequeo de seguridad ejecutado",
      createdAt: ts,
    })
  );
  await assertSucceeds(admin2Db.collection("studio_audit_logs").get());
  await assertFails(regularDb.collection("studio_audit_logs").get());
  await assertFails(admin1Db.collection("studio_audit_logs").doc("log_1").update({ summary: "Edit" }));
  await assertFails(admin2Db.collection("studio_audit_logs").doc("log_1").delete());

  // 4. studio_ai_repairs: admin 1 creates proposal, admin 2 approves it; non-admin blocked
  await assertSucceeds(
    admin1Db.collection("studio_ai_repairs").doc("rep_1").set({
      createdByUid: ADMIN1_UID,
      createdByEmail: "mguate764@gmail.com",
      issueSummary: "Buffer lento en canal HD",
      diagnosis: "Timeout corto",
      proposedSolution: "Ajustar retry",
      proposedCodePatch: "// patch",
      severity: "MEDIUM",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    admin2Db.collection("studio_ai_repairs").doc("rep_1").update({
      status: "APPROVED",
      reviewedByEmail: "luisalbertoarenalesmuj5@gmail.com",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(regularDb.collection("studio_ai_repairs").get());

  // 5. app_releases: reject HTTP and bad SHA-256; allow HTTPS + valid SHA-256; Admin 2 can mark old release not latest
  await assertFails(
    admin1Db.collection("app_releases").doc("rel_http").set({
      publishedByUid: ADMIN1_UID,
      publishedByEmail: "mguate764@gmail.com",
      versionName: "2.1.0",
      versionCode: 20,
      releaseName: "Insecure HTTP",
      changelog: "Test",
      apkUrl: "http://example.com/vexora.apk",
      minSdk: 24,
      targetSdk: 36,
      compatibilityNote: "Android 7+",
      fileSizeLabel: "45 MB",
      isLatest: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    admin1Db.collection("app_releases").doc("rel_bad_sha").set({
      publishedByUid: ADMIN1_UID,
      publishedByEmail: "mguate764@gmail.com",
      versionName: "2.1.0",
      versionCode: 20,
      releaseName: "Bad SHA",
      changelog: "Test",
      apkUrl: "https://example.com/vexora.apk",
      sha256Hash: "not-a-valid-sha",
      minSdk: 24,
      targetSdk: 36,
      compatibilityNote: "Android 7+",
      fileSizeLabel: "45 MB",
      isLatest: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    unverifiedAdminDb.collection("app_releases").doc("rel_spoof").set({
      publishedByUid: "spoof_u",
      publishedByEmail: "luisalbertoarenalesmuj5@gmail.com",
      versionName: "2.1.0",
      versionCode: 20,
      releaseName: "Spoof",
      changelog: "Test",
      apkUrl: "https://example.com/vexora.apk",
      minSdk: 24,
      targetSdk: 36,
      compatibilityNote: "Android 7+",
      fileSizeLabel: "45 MB",
      isLatest: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    admin1Db.collection("app_releases").doc("rel_2_1_0_20").set({
      publishedByUid: ADMIN1_UID,
      publishedByEmail: "mguate764@gmail.com",
      versionName: "2.1.0",
      versionCode: 20,
      releaseName: "Vexora Studio Launch",
      changelog: "Nuevo Studio y servidor oficial",
      apkUrl: "https://github.com/luisalbertoarenalesmuj5-ctrl/Vexora-TV/releases/download/v2.1.0/app-debug.apk",
      sha256Hash: validSha,
      minSdk: 24,
      targetSdk: 36,
      compatibilityNote: "Android 7.0+",
      fileSizeLabel: "48 MB",
      isLatest: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    admin2Db.collection("app_releases").doc("rel_2_1_0_20").update({
      isLatest: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(regularDb.collection("app_releases").get());
  await assertFails(unauthDb.collection("app_releases").get());
  await assertFails(regularDb.collection("app_releases").doc("rel_2_1_0_20").delete());
});


