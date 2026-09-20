import test from "node:test";
import assert from "node:assert/strict";

import { detectSourceProfile } from "../src/sourceProfileDetector.mjs";

function recipe(text, declared = null) {
  return {
    source_measurement: { profile_id: declared, confidence: "medium" },
    groups: [{ items: [{ original_text: text, normalized_unit: null }] }],
    preparation: null,
    metadata: null
  };
}

test("detecta evidencias fortes de medidas americanas", () => {
  const result = detectSourceProfile(recipe("Bake at 350 F with 2 fl oz milk"));
  assert.deepEqual(result, {
    profile_id: "US_CUSTOMARY",
    confidence: "high",
    evidence: ["us_customary_unit"]
  });
});

test("detecta medidas japonesas e imperial legado", () => {
  assert.equal(detectSourceProfile(recipe("1 gō rice")).profile_id, "JP_METRIC");
  assert.equal(detectSourceProfile(recipe("Bake at Gas Mark 4")).profile_id, "IMPERIAL_LEGACY");
});

test("mantem a origem desconhecida quando nao ha evidencia", () => {
  const result = detectSourceProfile(recipe("1 cup flour"));
  assert.equal(result.profile_id, null);
  assert.equal(result.confidence, "low");
});
