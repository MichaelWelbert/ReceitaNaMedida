import { onCall } from "firebase-functions/v2/https";
import { defineSecret, defineString } from "firebase-functions/params";

import { adaptRecipeWithGemini } from "./src/gemini.mjs";
import { validateRecipeContract } from "./src/schema.mjs";
import { handleAdaptRecipe } from "./src/handler.mjs";

const geminiApiKey = defineSecret("GEMINI_API_KEY");
const geminiModels = defineString("GEMINI_MODELS", { default: "gemini-3.6-flash" });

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
    // gemini.mjs le a chave e os modelos de process.env; o secret so existe em runtime.
    process.env.GEMINI_API_KEY = geminiApiKey.value();
    process.env.GEMINI_MODELS = geminiModels.value();

    return handleAdaptRecipe(request.data, {
      adapt: adaptRecipeWithGemini,
      validate: validateRecipeContract
    });
  }
);
