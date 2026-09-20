import { resolveMeasurementProfile } from "./measurementProfiles.mjs";

const PROFILE_IDS = new Set([
  "BR_METRIC",
  "US_CUSTOMARY",
  "CA_METRIC_MIXED",
  "UK_METRIC",
  "AU_METRIC",
  "NZ_METRIC",
  "JP_METRIC",
  "METRIC_INTL",
  "IMPERIAL_LEGACY"
]);

export function detectSourceProfile(recipe) {
  const text = collectRecipeEvidence(recipe).toLowerCase();
  const evidence = [];

  if (/\bgas\s*mark\b|\bimperial\s+(?:pint|quart|gallon|fl\.?\s*oz)\b/.test(text)) {
    evidence.push("imperial_legacy_unit");
    return detected("IMPERIAL_LEGACY", "high", evidence);
  }
  if (/(?:\b\d+\s*°?\s*f\b|\bfahrenheit\b|\bfl\.?\s*oz\b|\bus\s*cup\b|\bpounds?\b|\blbs?\b)/.test(text)) {
    evidence.push("us_customary_unit");
    return detected("US_CUSTOMARY", "high", evidence);
  }
  if (/(?:gō|\bgo\b|rice\s+cup|japanese\s+cup|japon(?:ese|ês|es))/.test(text)) {
    evidence.push("japanese_culinary_unit");
    return detected("JP_METRIC", "high", evidence);
  }
  if (/\b(?:australian\s+tablespoon|australiana\s+colher\s+de\s+sopa|20\s*m[lℓ]\s*(?:tbsp|tablespoon))\b/.test(text)) {
    evidence.push("australian_tablespoon");
    return detected("AU_METRIC", "high", evidence);
  }

  const declared = recipe.source_measurement?.profile_id;
  if (PROFILE_IDS.has(declared) && (declared === "IMPERIAL_LEGACY" || resolveMeasurementProfile(declared))) {
    evidence.push("model_declared_profile");
    return detected(declared, normalizeConfidence(recipe.source_measurement?.confidence), evidence);
  }

  return detected(null, "low", evidence);
}

function collectRecipeEvidence(recipe) {
  return [
    ...recipe.groups.flatMap(group => group.items.map(item => `${item.original_text ?? ""} ${item.normalized_unit ?? ""}`)),
    recipe.preparation?.adapted_text ?? "",
    recipe.metadata?.source_oven_temperature_unit ?? ""
  ].join("\n");
}

function normalizeConfidence(value) {
  return ["high", "medium", "low"].includes(value) ? value : "low";
}

function detected(profileId, confidence, evidence) {
  return {
    profile_id: profileId,
    confidence,
    evidence
  };
}
