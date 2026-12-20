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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user is denied on all PROMPTYAR paths", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("prompts").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("contextProfiles").get());
});

test("Cross-user isolation blocks Bob from reading or writing Alice's data", async () => {
  const now = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").set({
      userId: ALICE_UID,
      name: "Alice Architecture Studio",
      primaryDomainId: "architecture",
      defaultToolId: "gemini",
      pinned: true,
      promptCount: 1,
      createdAt: now,
      updatedAt: now,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").update({
      name: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create, list, and partially update projects, context, prompts, versions, and logs", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      preferredLanguage: "EN",
      themeMode: "LIGHT",
      defaultOutputLanguage: "BILINGUAL",
      defaultWorkflowMode: "GUIDED",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("contextProfiles").doc("prof_1").set({
      userId: ALICE_UID,
      name: "Architecture Studio",
      categoryLabel: "Architecture",
      description: "Minimalist timber standards",
      archived: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("contextItems").doc("item_1").set({
      userId: ALICE_UID,
      profileId: "prof_1",
      itemType: "STYLE",
      label: "Lighting Style",
      content: "Soft overcast northern daylight with crisp shadows.",
      archived: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").set({
      userId: ALICE_UID,
      name: "Villa Renders",
      primaryDomainId: "architecture",
      defaultToolId: "midjourney",
      pinned: false,
      promptCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").update({
      pinned: true,
      promptCount: 1,
      updatedAt: updated,
    })
  );

  // Reject ghost field and future timestamp and immutable createdAt overwrite
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("projects").doc("proj_bad").set({
      id: "proj_bad",
      userId: ALICE_UID,
      name: "Extra id key",
      primaryDomainId: "architecture",
      defaultToolId: "midjourney",
      pinned: false,
      promptCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("projects").doc("proj_future").set({
      userId: ALICE_UID,
      name: "Future clock",
      primaryDomainId: "architecture",
      defaultToolId: "midjourney",
      pinned: false,
      promptCount: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: created,
    })
  );
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("prompts").doc("prompt_1").set({
      userId: ALICE_UID,
      title: "Nordic Timber Villa",
      rawIdea: "Modern timber courtyard house at dusk",
      domainId: "architecture",
      subcategoryId: "arch_vis",
      destinationToolId: "midjourney",
      detailLevel: "EXPERT",
      outputLanguage: "BILINGUAL",
      projectId: "proj_1",
      contextProfileId: "prof_1",
      activeVersionNumber: 1,
      qualityScore: 91,
      favorite: true,
      lastSummary: "Structured architectural render prompt",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("prompts").doc("prompt_1").collection("versions").doc("v1").set({
      userId: ALICE_UID,
      versionNumber: 1,
      promptEnglish: "## Role\nSenior Architectural Visualizer",
      promptPersian: "## نقش\nمتخصص تصویرسازی معماری",
      approvedContextIds: ["item_1"],
      approvedContextLabels: ["Lighting Style"],
      assumptions: ["Camera focal length assumed 35mm"],
      warnings: [],
      qualityScore: 91,
      dimensionScores: { clarity: 92, specificity: 90, completeness: 90 },
      suggestions: ["Add target aspect ratio"],
      providerId: "gemini",
      modelId: "gemini-4-hydrogen",
      workflowMode: "GUIDED",
      stagesExecuted: ["Orchestrator", "Domain Expert", "Prompt Engineer"],
      createdAt: created,
    })
  );

  // Versions are immutable
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("prompts").doc("prompt_1").collection("versions").doc("v1").update({
      qualityScore: 100,
    })
  );

  await assertSucceeds(db.collection("users").doc(ALICE_UID).collection("prompts").get());
  await assertSucceeds(db.collection("users").doc(ALICE_UID).collection("contextItems").get());
});
