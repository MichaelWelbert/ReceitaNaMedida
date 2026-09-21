import { HttpsError, onCall } from "firebase-functions/v2/https";
import { defineBool, defineSecret, defineString, defineInt } from "firebase-functions/params";
import { initializeApp } from "firebase-admin/app";
import { getFirestore } from "firebase-admin/firestore";
import { getRemoteConfig } from "firebase-admin/remote-config";

import { adaptRecipeWithGemini } from "./src/gemini.mjs";
import { validateRecipeContract } from "./src/schema.mjs";
import { handleAdaptRecipe } from "./src/handler.mjs";
import { createRateLimiter } from "./src/rateLimiter.mjs";
import { createQuotaManager, DEFAULT_QUOTA_POLICY, resolveQuotaPolicy } from "./src/quotaManager.mjs";
import { resolveLimits } from "./src/limits.mjs";

const geminiApiKey = defineSecret("GEMINI_API_KEY");
const geminiModels = defineString("GEMINI_MODELS", { default: "gemini-3.5-flash-lite" });
const maxPerApp = defineInt("TECHNICAL_MAX_ADAPTATIONS_PER_APP_PER_HOUR", { default: 500 });
const maxInputChars = defineInt("MAX_INPUT_CHARS", { default: 6000 });
const allowDebugEntitlements = defineBool("ALLOW_DEBUG_ENTITLEMENTS", { default: false });

initializeApp();
const db = getFirestore();
const collection = db.collection("rate_limits");
const usageCollection = db.collection("usage");
const entitlementCollection = db.collection("entitlements");

export const adaptRecipe = onCall(
  {
    region: "southamerica-east1",
    enforceAppCheck: true,
    secrets: [geminiApiKey],
    timeoutSeconds: 120,
    memory: "512MiB",
    maxInstances: 10
  },
  async request => {
    // gemini.mjs le a configuracao de process.env global, e o valor do secret
    // so resolve em runtime; por isso a atribuicao fica dentro do handler.
    process.env.GEMINI_API_KEY = geminiApiKey.value();
    process.env.GEMINI_MODELS = geminiModels.value();

    const remote = await remoteValues();
    const fallback = { perApp: maxPerApp.value() };
    const limits = resolveLimits(remote, fallback);

    const limiter = createRateLimiter({
      runTransaction: fn => db.runTransaction(tx => fn({
        get: ref => tx.get(ref),
        set: (ref, value) => tx.set(ref, value)
      })),
      docRef: id => collection.doc(id),
      limits,
      now: () => new Date()
    });
    const quota = createQuotaManager({
      runTransaction: fn => db.runTransaction(tx => fn({
        get: ref => tx.get(ref),
        set: (ref, value) => tx.set(ref, value)
      })),
      usageRef: uid => usageCollection.doc(uid),
      entitlementRef: uid => entitlementCollection.doc(uid),
      now: () => new Date(),
      policy: resolveQuotaPolicy(remote, DEFAULT_QUOTA_POLICY)
    });

    return handleAdaptRecipe(
      request.data,
      { uid: request.auth?.uid },
      {
        adapt: adaptRecipeWithGemini,
        validate: validateRecipeContract,
        limiter,
        quota,
        maxInputChars: maxInputChars.value()
      }
    );
  }
);

export const getUsage = onCall(
  { region: "southamerica-east1", enforceAppCheck: true },
  async request => {
    if (!request.auth?.uid) throw new Error("Sessao obrigatoria.");
    const quota = await quotaForRequest();
    return { usage: await quota.getUsage(request.auth.uid) };
  }
);

export const claimRewardedCredit = onCall(
  { region: "southamerica-east1", enforceAppCheck: true },
  async request => {
    if (!request.auth?.uid) throw new Error("Sessao obrigatoria.");
    const quota = await quotaForRequest();
    try {
      return { usage: await quota.grantRewardedCredit(request.auth.uid, request.data?.rewardEventId) };
    } catch (error) {
      if (error instanceof RateLimitError) {
        throw new HttpsError("resource-exhausted", error.message, { scope: error.scope, limit: error.limit });
      }
      throw new HttpsError("invalid-argument", "Recompensa invalida.");
    }
  }
);

// Disponivel apenas em ambientes de desenvolvimento. O parametro precisa ser
// habilitado explicitamente no deploy, portanto um APK de producao nao consegue
// promover a propria conta.
export const setDebugPlan = onCall(
  { region: "southamerica-east1", enforceAppCheck: true },
  async request => {
    if (!request.auth?.uid) throw new HttpsError("unauthenticated", "Sessao obrigatoria.");
    if (!allowDebugEntitlements.value()) {
      throw new HttpsError("permission-denied", "Modo de depuracao indisponivel.");
    }
    const plan = request.data?.plan;
    if (plan !== "FREE" && plan !== "PREMIUM") {
      throw new HttpsError("invalid-argument", "Plano de depuracao invalido.");
    }
    const uid = request.auth.uid;
    await Promise.all([
      entitlementCollection.doc(uid).set(
        plan === "PREMIUM"
          ? { plan, premiumExpiresAt: Date.now() + 365 * 24 * 60 * 60 * 1000, source: "DEBUG" }
          : { plan, premiumExpiresAt: 0, source: "DEBUG" }
      ),
      usageCollection.doc(uid).delete()
    ]);
    const quota = await quotaForRequest();
    return { usage: await quota.getUsage(uid) };
  }
);

async function quotaForRequest() {
  const remote = await remoteValues();
  return createQuotaManager({
    runTransaction: fn => db.runTransaction(tx => fn({ get: ref => tx.get(ref), set: (ref, value) => tx.set(ref, value) })),
    usageRef: uid => usageCollection.doc(uid),
    entitlementRef: uid => entitlementCollection.doc(uid),
    now: () => new Date(),
    policy: resolveQuotaPolicy(remote, DEFAULT_QUOTA_POLICY)
  });
}

const TEMPLATE_TTL_MS = 5 * 60 * 1000;
let cachedTemplate = null;
let cachedTemplateAt = 0;

async function getCachedServerTemplate() {
  const now = Date.now();
  if (cachedTemplate && now - cachedTemplateAt < TEMPLATE_TTL_MS) {
    return cachedTemplate;
  }
  const template = await getRemoteConfig().getServerTemplate();
  cachedTemplate = template;
  cachedTemplateAt = now;
  return template;
}

async function remoteValues() {
  try {
    const template = await getCachedServerTemplate();
    const config = template.evaluate();
    return {
      max_per_app: config.getNumber("max_per_app"),
      free_daily_base: config.getNumber("free_daily_base"),
      rewarded_bonus_limit: config.getNumber("rewarded_bonus_limit"),
      premium_monthly_limit: config.getNumber("premium_monthly_limit"),
      free_saved_recipes_limit: config.getNumber("free_saved_recipes_limit")
    };
  } catch (error) {
    // Uma indisponibilidade de configuracao nao pode deixar a Function sem limite.
    console.error("remote_config_fallback", error);
    return null;
  }
}
