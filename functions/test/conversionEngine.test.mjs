import test from "node:test";
import assert from "node:assert/strict";

import { applyDeterministicConversion } from "../src/conversionEngine.mjs";
import { profileTarget, resolveMeasurementProfile } from "../src/measurementProfiles.mjs";

function target(profileId) {
  return profileTarget(resolveMeasurementProfile(profileId), "en");
}

function recipe({ sourceProfile, quantity, unit, original = `${quantity} ${unit} flour` }) {
  return {
    schema_version: "recipe-ai-v1",
    title: "Test recipe",
    source_measurement: { profile_id: sourceProfile, confidence: "high" },
    groups: [{
      name: "Ingredients",
      items: [{
        id: "1",
        original_text: original,
        name: "flour",
        normalized_quantity: quantity,
        normalized_unit: unit,
        converted_quantity: 999,
        converted_unit: "wrong",
        approximate: false,
        optional: false,
        alternatives: [],
        confidence: "high"
      }]
    }],
    preparation: null,
    metadata: null
  };
}

function item(result) {
  return result.groups[0].items[0];
}

test("converte cup americano para mililitros brasileiros", () => {
  const result = applyDeterministicConversion(recipe({ sourceProfile: "US_CUSTOMARY", quantity: 1, unit: "cup" }), target("BR_METRIC"));

  assert.equal(item(result).converted_quantity, 236.59);
  assert.equal(item(result).converted_unit, "mL");
  assert.equal(result.source_measurement.profile_id, "US_CUSTOMARY");
});

test("preserva a colher australiana de vinte mililitros", () => {
  const result = applyDeterministicConversion(recipe({ sourceProfile: "AU_METRIC", quantity: 1, unit: "tbsp" }), target("BR_METRIC"));

  assert.equal(item(result).converted_quantity, 20);
  assert.equal(item(result).converted_unit, "mL");
});

test("preserva a colher neozelandesa de quinze mililitros", () => {
  const result = applyDeterministicConversion(recipe({ sourceProfile: "NZ_METRIC", quantity: 1, unit: "tbsp" }), target("AU_METRIC"));

  assert.equal(item(result).converted_quantity, 15);
  assert.equal(item(result).converted_unit, "mL");
});

test("converte a cup japonesa para o destino metrico", () => {
  const result = applyDeterministicConversion(recipe({ sourceProfile: "JP_METRIC", quantity: 1, unit: "cup" }), target("BR_METRIC"));

  assert.equal(item(result).converted_quantity, 200);
  assert.equal(item(result).converted_unit, "mL");
});

test("converte medidas metricas para cup americana", () => {
  const result = applyDeterministicConversion(recipe({ sourceProfile: "METRIC_INTL", quantity: 250, unit: "mL" }), target("US_CUSTOMARY"));

  assert.equal(item(result).converted_quantity, 1.06);
  assert.equal(item(result).converted_unit, "cup");
});

test("interpreta volume imperial legado", () => {
  const result = applyDeterministicConversion(recipe({ sourceProfile: "IMPERIAL_LEGACY", quantity: 1, unit: "pint", original: "1 imperial pint milk" }), target("UK_METRIC"));

  assert.equal(item(result).converted_quantity, 568.26);
  assert.equal(item(result).converted_unit, "mL");
  assert.equal(result.source_measurement.profile_id, "IMPERIAL_LEGACY");
});

test("nao mantem uma conversao inventada pelo modelo quando a origem e ambigua", () => {
  const result = applyDeterministicConversion(recipe({ sourceProfile: null, quantity: 1, unit: "cup" }), target("BR_METRIC"));

  assert.equal(item(result).converted_quantity, null);
  assert.equal(item(result).converted_unit, null);
});

test("converte temperatura usando os campos estruturados de origem", () => {
  const source = recipe({ sourceProfile: "US_CUSTOMARY", quantity: 1, unit: "cup", original: "1 cup milk at 350 F" });
  source.metadata = { source_oven_temperature: 350, source_oven_temperature_unit: "F" };

  const result = applyDeterministicConversion(source, target("BR_METRIC"));

  assert.equal(result.metadata.oven_temperature_c, 177);
  assert.equal(result.metadata.oven_temperature_value, 176.67);
  assert.equal(result.metadata.oven_temperature_unit, "C");
});
