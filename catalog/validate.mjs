import { readFileSync } from "node:fs";
import assert from "node:assert/strict";

const data = JSON.parse(readFileSync(new URL("./research/catalog.v0.1.json", import.meta.url), "utf8"));
const seedText = readFileSync(new URL("./seed/mvp_catalog.v1.json", import.meta.url), "utf8");
const appSeedText = readFileSync(new URL("../app/src/main/assets/catalog/mvp_catalog.v1.json", import.meta.url), "utf8");
const seed = JSON.parse(seedText);
const uniqueIds = (items, label) => {
  const ids = items.map((item) => item.id);
  assert.equal(new Set(ids).size, ids.length, label + ": duplicate IDs");
  return new Set(ids);
};
const ingredients = uniqueIds(data.ingredients, "ingredients");
const sources = uniqueIds(data.sources, "sources");
const profiles = uniqueIds(data.measureProfiles, "profiles");
const references = uniqueIds(data.references, "references");
assert.equal(data.status, "research_not_production");
for (const item of data.ingredients) {
  assert.match(item.id, /^[a-z][a-z0-9_]*$/);
  for (const locale of data.languages) assert.ok(item.names[locale]?.trim(), item.id + ": missing name");
  assert.ok(["g", "ml", "unit"].includes(item.preferredUnit));
  assert.equal(item.preserveCountAndPackaging, true);
}
for (const alias of data.aliases) {
  assert.ok(ingredients.has(alias.ingredientId));
  assert.ok(data.languages.includes(alias.language));
  assert.ok(alias.text.trim());
  assert.equal(alias.automaticMatchEnabled, false);
}
for (const ambiguity of data.ambiguities) {
  assert.ok(ambiguity.candidates.length > 1);
  for (const id of ambiguity.candidates) assert.ok(ingredients.has(id), id);
}
for (const ref of data.references) {
  assert.ok(ingredients.has(ref.ingredientId));
  assert.ok(sources.has(ref.sourceId));
  assert.ok(ref.state);
  assert.ok(ref.sourceLocator);
  assert.equal(ref.productionReady, false);
  assert.ok(ref.blockers.length);
  const source = data.sources.find((item) => item.id === ref.sourceId);
  if (source.releaseBlocked) {
    assert.ok(ref.blockers.includes(source.releaseBlocker), "Restricted source requires explicit release blocker");
  }
  if (ref.quantity) {
    assert.ok(profiles.has(ref.quantity.profileId));
    assert.ok(ref.quantity.amount > 0);
    assert.ok(ref.equivalent.amount > 0);
    assert.equal(ref.equivalent.unit, "g");
    assert.equal(ref.densityGramsPerMl, null, "Unresolved source volume cannot imply density");
  } else {
    assert.ok(Number.isFinite(ref.densityGramsPerMl) && ref.densityGramsPerMl > 0);
  }
}
for (const profile of data.measureProfiles) {
  if (profile.sourceId) assert.ok(sources.has(profile.sourceId));
  if (profile.capacityMl) for (const value of Object.values(profile.capacityMl)) assert.ok(value > 0);
  assert.equal(profile.automaticLocaleAssignment, false);
}
assert.equal(data.referenceSelection.status, "research_policy_not_seed");
assert.ok(profiles.has(data.referenceSelection.householdMeasureResolution.defaultProfileId));
assert.equal(data.referenceSelection.fillResolution.status, "mvp_policy_candidate");
for (const kind of ["level", "full", "heaped", "packed", "unspecified"]) {
  assert.ok(data.referenceSelection.fillResolution.inputFillKinds.includes(kind), "missing input fill " + kind);
}
for (const kind of ["level", "full", "heaped", "packed", "not_reported"]) {
  assert.ok(data.referenceSelection.fillResolution.sourceFillKinds.includes(kind), "missing source fill " + kind);
}
assert.ok(profiles.has(data.referenceSelection.labelServingResolution.profileId));
assert.equal(data.referenceSelection.labelServingResolution.status, "mvp_policy_candidate");
assert.equal(data.referenceSelection.mvpLabelApproximationDecisions.status, "decided_for_mvp_spec");
for (const item of data.referenceSelection.mvpLabelApproximationDecisions.approved) {
  assert.ok(ingredients.has(item.ingredientId), item.ingredientId);
  assert.ok(profiles.has(item.sourceProfileId), item.sourceProfileId);
  for (const id of item.referenceIds) assert.ok(references.has(id), id);
  assert.equal(item.inputFill, "unspecified");
  assert.ok(item.equivalence.amount > 0);
  assert.ok(item.equivalence.equivalentAmount > 0);
}
for (const item of data.referenceSelection.mvpLabelApproximationDecisions.rejectedForAutomaticMvp) {
  assert.ok(ingredients.has(item.ingredientId), item.ingredientId);
  for (const id of item.referenceIds) assert.ok(references.has(id), id);
  assert.ok(item.decision);
  assert.ok(item.fallback);
}
assert.equal(data.referenceSelection.mvpDirectEquivalenceDecisions.status, "decided_for_mvp_spec");
for (const item of data.referenceSelection.mvpDirectEquivalenceDecisions.approved) {
  assert.ok(ingredients.has(item.ingredientId), item.ingredientId);
  for (const id of item.referenceIds) assert.ok(references.has(id), id);
  assert.equal(item.resultQualifier, "direct_reference");
  assert.ok(item.appliesWhen);
  assert.ok(item.doesNotApplyWhen);
}
for (const item of data.referenceSelection.mvpDirectEquivalenceDecisions.deferred) {
  assert.ok(ingredients.has(item.ingredientId), item.ingredientId);
  for (const id of item.referenceIds) assert.ok(references.has(id), id);
  assert.ok(item.decision);
  assert.ok(item.fallback);
}
assert.equal(data.referenceSelection.mvpDerivedEquivalenceDecisions.status, "decided_for_mvp_spec");
for (const item of data.referenceSelection.mvpDerivedEquivalenceDecisions.approved) {
  assert.ok(ingredients.has(item.ingredientId), item.ingredientId);
  assert.ok(references.has(item.baseReferenceId), item.baseReferenceId);
  assert.ok(profiles.has(item.derivationProfileId), item.derivationProfileId);
  assert.ok(item.equivalence.amount > 0);
  assert.ok(item.equivalence.equivalentAmount > 0);
  assert.equal(item.displayQualifier, "aprox.");
}
assert.ok(data.referenceSelection.mvpDerivedEquivalenceDecisions.forbiddenWithoutExplicitDecision.length);
for (const group of [
  ...data.referenceSelection.primaryCandidates,
  ...data.referenceSelection.deferredSelections
]) {
  assert.ok(ingredients.has(group.ingredientId), group.ingredientId);
  for (const id of group.referenceIds) assert.ok(references.has(id), id);
  assert.ok(group.status);
}
assert.deepEqual(JSON.parse(appSeedText), seed, "Android asset seed must match catalog seed");
assert.equal(seed.status, "mvp_contract_seed");
assert.equal(seed.catalogVersion, "mvp-1");
const seedIngredientIds = new Set(seed.ingredients.map((item) => item.id));
assert.equal(seedIngredientIds.size, seed.ingredients.length, "seed ingredients: duplicate IDs");
for (const item of seed.ingredients) assert.ok(ingredients.has(item.id), item.id);
for (const alias of seed.aliases) assert.ok(seedIngredientIds.has(alias.ingredientId), alias.ingredientId);
for (const item of seed.directEquivalences) {
  assert.ok(seedIngredientIds.has(item.ingredientId), item.ingredientId);
  assert.ok(item.amount > 0);
  assert.ok(item.grams > 0);
  assert.ok(references.has(item.sourceRef), item.sourceRef);
}
for (const item of seed.derivedEquivalences) {
  assert.ok(seedIngredientIds.has(item.ingredientId), item.ingredientId);
  assert.ok(item.amount > 0);
  assert.ok(item.grams > 0);
  assert.ok(references.has(item.sourceRef), item.sourceRef);
}
for (const item of seed.labelApproximations) {
  assert.ok(seedIngredientIds.has(item.ingredientId), item.ingredientId);
  assert.ok(item.amount > 0);
  assert.ok(item.grams > 0);
  for (const id of item.sourceRefs) assert.ok(references.has(id), id);
}
for (const id of seed.preserveVolumeToMass) {
  assert.ok(seedIngredientIds.has(id), id);
}
console.log(JSON.stringify({
  ingredients: ingredients.size,
  localizedNames: data.ingredients.length * data.languages.length,
  regionalAliases: data.aliases.length,
  verifiedReferences: data.references.length,
  mvpSeedIngredients: seed.ingredients.length,
  mvpSeedAliases: seed.aliases.length,
  primaryReferenceCandidates: data.referenceSelection.primaryCandidates.length,
  deferredReferenceSelections: data.referenceSelection.deferredSelections.length,
  approvedMvpLabelApproximations: data.referenceSelection.mvpLabelApproximationDecisions.approved.length,
  rejectedMvpLabelApproximations: data.referenceSelection.mvpLabelApproximationDecisions.rejectedForAutomaticMvp.length,
  approvedMvpDirectEquivalences: data.referenceSelection.mvpDirectEquivalenceDecisions.approved.length,
  deferredMvpDirectEquivalences: data.referenceSelection.mvpDirectEquivalenceDecisions.deferred.length,
  approvedMvpDerivedEquivalences: data.referenceSelection.mvpDerivedEquivalenceDecisions.approved.length,
  productionReady: data.references.filter((ref) => ref.productionReady).length,
  validation: "structural_only_not_culinary_or_linguistic"
}, null, 2));
