import { HttpsError } from "firebase-functions/v2/https";

import { RateLimitError } from "./rateLimiter.mjs";

export async function handleAdaptRecipe(data, context, deps) {
  if (!context?.uid) {
    throw new HttpsError("unauthenticated", "Sessao obrigatoria.");
  }

  const request = parsePayload(data);

  if (!request.input_text || typeof request.input_text !== "string") {
    throw new HttpsError("invalid-argument", "input_text e obrigatorio.");
  }

  if (request.input_text.length > deps.maxInputChars) {
    throw new HttpsError("invalid-argument", "Texto da receita acima do limite.", {
      limit: deps.maxInputChars
    });
  }

  await reserve(deps.limiter, context.uid);

  let recipe;
  try {
    recipe = await deps.adapt(request);
  } catch (error) {
    // O detalhe do Gemini pode conter id de projeto e nome de modelo; fica so no log.
    console.error("Falha ao adaptar receita:", error);
    await releaseQuietly(deps.limiter, context.uid);
    throw new HttpsError(codeForAdaptError(error), "Nao foi possivel adaptar a receita agora.");
  }

  const errors = deps.validate(recipe);
  if (errors.length > 0) {
    console.error("Resposta fora do contrato:", errors);
    await releaseQuietly(deps.limiter, context.uid);
    throw new HttpsError("internal", "Resposta da IA fora do contrato.");
  }

  return { payload: JSON.stringify(recipe) };
}

async function reserve(limiter, uid) {
  try {
    await limiter.reserve(uid);
  } catch (error) {
    if (error instanceof RateLimitError) {
      throw new HttpsError("resource-exhausted", error.message, {
        scope: error.scope,
        limit: error.limit
      });
    }
    // Uma indisponibilidade do contador nao pode derrubar o app inteiro.
    console.error("Falha ao contabilizar uso:", error);
  }
}

async function releaseQuietly(limiter, uid) {
  try {
    await limiter.release(uid);
  } catch (error) {
    console.error("Falha ao devolver credito:", error);
  }
}

function parsePayload(data) {
  if (!data || typeof data.payload !== "string") {
    throw new HttpsError("invalid-argument", "payload e obrigatorio.");
  }
  try {
    const parsed = JSON.parse(data.payload);
    if (parsed === null || typeof parsed !== "object" || Array.isArray(parsed)) {
      throw new HttpsError("invalid-argument", "payload deve ser um objeto JSON.");
    }
    return parsed;
  } catch (error) {
    if (error instanceof HttpsError) throw error;
    throw new HttpsError("invalid-argument", "payload nao e um JSON valido.");
  }
}

function codeForAdaptError(error) {
  const message = error?.message ?? "";
  if (/GEMINI_API_KEY/.test(message)) return "internal";
  return "unavailable";
}
