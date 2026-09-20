import test from "node:test";
import assert from "node:assert/strict";

import { profileTarget, resolveMeasurementProfile } from "../src/measurementProfiles.mjs";

test("resolve regras regionais especificas do perfil australiano", () => {
  const profile = resolveMeasurementProfile("AU_METRIC");

  assert.equal(profile.tablespoon_ml, 20);
  assert.equal(profileTarget(profile, "en-US").culinary_equivalences.cup_ml, 250);
});

test("mantem a xicara japonesa e a xicara de arroz como regras distintas", () => {
  const profile = resolveMeasurementProfile("JP_METRIC");
  const target = profileTarget(profile, "en-US");

  assert.equal(target.culinary_equivalences.cup_ml, 200);
  assert.equal(target.culinary_equivalences.rice_cup_ml, 180);
});

test("nao expoe imperial legado como destino selecionavel", () => {
  assert.equal(resolveMeasurementProfile("IMPERIAL_LEGACY"), null);
  assert.equal(resolveMeasurementProfile("br_metric"), null);
});
