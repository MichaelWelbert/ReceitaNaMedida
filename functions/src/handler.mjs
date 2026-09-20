import { HttpsError } from "firebase-functions/v2/https";

import { RateLimitError } from "./rateLimiter.mjs";
import { resolveMeasurementProfile } from "./measurementProfiles.mjs";

export async function handleAdaptRecipe(data, context, deps) {
  if (!context?.uid) {
    throw new HttpsError("unauthenticated", "Sessao obrigatoria.");
  }

  const request = normalizePayload(parsePayload(data));

  if (!request.input_text || typeof request.input_text !== "string") {
    throw new HttpsError("invalid-argument", "input_text e obrigatorio.");
  }

  assertWithinLimit(request, deps.maxInputChars);

  const { reserved, remaining } = await reserve(deps.limiter, context.uid);

  let recipe;
  try {
    recipe = await deps.adapt(request);
  } catch (error) {
    // O detalhe do Gemini pode conter id de projeto e nome de modelo; fica so no log.
    console.error("Falha ao adaptar receita:", error);
    // So devolve se a reserva foi efetivada; senao o contador cairia abaixo do uso real.
    if (reserved) await releaseQuietly(deps.limiter, context.uid);
    throw new HttpsError(codeForAdaptError(error), "Nao foi possivel adaptar a receita agora.");
  }

  const errors = deps.validate(recipe);
  if (errors.length > 0) {
    // O Gemini respondeu e a cota ja foi gasta. Devolver o credito aqui permitiria
    // reenviar sem limite uma entrada que reproduz a falha.
    console.error("Resposta fora do contrato:", errors);
    throw new HttpsError("internal", "Resposta da IA fora do contrato.");
  }

  return { payload: JSON.stringify(recipe), remaining };
}

const LIMITED_FIELDS = ["input_text", "item_name_text", "quantity_text"];

function assertWithinLimit(request, maxInputChars) {
  for (const field of LIMITED_FIELDS) {
    const value = request[field];
    if (typeof value === "string" && value.length > maxInputChars) {
      throw new HttpsError("invalid-argument", "Texto da receita acima do limite.", {
        limit: maxInputChars
      });
    }
  }
}

async function reserve(limiter, uid) {
  try {
    const result = await limiter.reserve(uid);
    return { reserved: true, remaining: result?.remaining ?? null };
  } catch (error) {
    if (error instanceof RateLimitError) {
      throw new HttpsError("resource-exhausted", error.message, {
        scope: error.scope,
        limit: error.limit
      });
    }
    // Chave estavel para alertar separadamente: contencao sob rajada chega como
    // ABORTED, e e quando o limitador desiste justamente sob carga.
    const reason = isContentionError(error) ? "rate_limiter_contention" : "rate_limiter_unavailable";
    console.error(`${reason}: Falha ao contabilizar uso.`, error);
    return { reserved: false, remaining: null };
  }
}

function isContentionError(error) {
  return error?.code === 10 || error?.code === "aborted" || /aborted/i.test(String(error?.code ?? ""));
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

function normalizePayload(payload) {
  // Compatibilidade temporaria com versoes anteriores do APK durante a distribuicao
  // gradual. Normalizamos tambem o alvo legado para que ele nao chegue invalido ao
  // adaptador. O app atual sempre envia um dos contratos v2 abaixo.
  if (typeof payload.input_text === "string") {
    return {
      ...payload,
      target: normalizeLegacyTarget(payload.target, payload.input_type),
      language_tag: typeof payload.language_tag === "string" ? payload.language_tag : "pt-BR"
    };
  }

  if (payload.contract_version === "recipe-adaptation-v2") {
    const text = payload.input?.text;
    const profileId = payload.output?.measurement_profile_id;
    const languageTag = payload.output?.language_tag;
    if (typeof text !== "string" || typeof profileId !== "string" || typeof languageTag !== "string") {
      throw new HttpsError("invalid-argument", "Payload de adaptacao incompleto.");
    }
    if (!resolveMeasurementProfile(profileId)) {
      throw new HttpsError("invalid-argument", "INVALID_MEASUREMENT_PROFILE");
    }
    return {
      input_text: text,
      input_type: "recipe",
      target: { profile_id: profileId },
      language_tag: languageTag
    };
  }

  if (payload.contract_version === "measure-conversion-v2") {
    const input = payload.input ?? {};
    const languageTag = payload.output?.language_tag;
    const targetUnit = payload.output?.unit;
    if (typeof languageTag !== "string" || typeof targetUnit !== "string" || !targetUnit.trim()) {
      throw new HttpsError("invalid-argument", "Payload de conversao incompleto.");
    }
    return {
      input_text: input.fallback_text ?? "",
      input_type: "single_item",
      item_name_text: input.ingredient_text ?? null,
      quantity_text: input.quantity_text ?? null,
      target: { specific_unit: targetUnit },
      language_tag: languageTag
    };
  }

  throw new HttpsError("invalid-argument", "Versao de contrato nao suportada.");
}

function normalizeLegacyTarget(target, inputType) {
  if (inputType === "single_item" && typeof target?.specific_unit === "string") {
    return { specific_unit: target.specific_unit };
  }

  const legacyProfile = {
    br_metric: "BR_METRIC",
    es_metric: "METRIC_INTL",
    us_culinary: "US_CUSTOMARY",
    us_culinary_with_scale: "US_CUSTOMARY"
  }[target?.profile];

  return { profile_id: legacyProfile ?? "BR_METRIC" };
}

function codeForAdaptError(error) {
  const message = error?.message ?? "";
  if (/GEMINI_API_KEY/.test(message)) return "internal";
  return "unavailable";
}
