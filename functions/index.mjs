import { onCall } from "firebase-functions/v2/https";
import { defineSecret, defineString, defineInt } from "firebase-functions/params";
import { initializeApp } from "firebase-admin/app";
import { getFirestore } from "firebase-admin/firestore";
import { getRemoteConfig } from "firebase-admin/remote-config";

import { adaptRecipeWithGemini } from "./src/gemini.mjs";
import { validateRecipeContract } from "./src/schema.mjs";
import { handleAdaptRecipe } from "./src/handler.mjs";
import { createRateLimiter } from "./src/rateLimiter.mjs";
import { resolveLimits } from "./src/limits.mjs";

const geminiApiKey = defineSecret("GEMINI_API_KEY");
const geminiModels = defineString("GEMINI_MODELS", { default: "gemini-3.5-flash-lite" });
const maxPerUser = defineInt("MAX_ADAPTATIONS_PER_USER", { default: 10 });
const maxPerApp = defineInt("MAX_ADAPTATIONS_PER_APP", { default: 500 });
const maxInputChars = defineInt("MAX_INPUT_CHARS", { default: 6000 });

initializeApp();
const db = getFirestore();
const collection = db.collection("rate_limits");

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

    const fallback = { perUser: maxPerUser.value(), perApp: maxPerApp.value() };
    const limits = resolveLimits(await remoteValues(), fallback);

    const limiter = createRateLimiter({
      runTransaction: fn => db.runTransaction(tx => fn({
        get: ref => tx.get(ref),
        set: (ref, value) => tx.set(ref, value)
      })),
      docRef: id => collection.doc(id),
      limits,
      now: () => new Date()
    });

    return handleAdaptRecipe(
      request.data,
      { uid: request.auth?.uid },
      {
        adapt: adaptRecipeWithGemini,
        validate: validateRecipeContract,
        limiter,
        maxInputChars: maxInputChars.value()
      }
    );
  }
);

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
      max_per_user: config.getNumber("max_per_user"),
      max_per_app: config.getNumber("max_per_app")
    };
  } catch (error) {
    // Uma indisponibilidade de configuracao nao pode deixar a Function sem limite.
    console.error("remote_config_fallback", error);
    return null;
  }
}
