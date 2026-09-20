import { readFileSync } from "node:fs";

const document = JSON.parse(readFileSync(new URL("./generated/measurement-profiles-v1.json", import.meta.url), "utf8"));
const profiles = new Map(document.profiles.map(profile => [profile.id, { ...profile, version: document.version }]));

export function resolveMeasurementProfile(id) {
  const profile = profiles.get(id);
  return profile?.user_selectable ? profile : null;
}

export function profileTarget(profile, outputLanguageTag) {
  return {
    profile: profile.id,
    profile_version: profile.version,
    dry_ingredients: profile.id === "US_CUSTOMARY" ? "cups_tbsp_tsp_oz_lb" : "grams_kilograms",
    liquids: profile.id === "US_CUSTOMARY" ? "cups_fl_oz" : "milliliters_liters",
    temperature: profile.temperature === "F" ? "fahrenheit" : "celsius",
    pan_size: profile.pan_size === "in" ? "inches" : "centimeters",
    output_language_tag: outputLanguageTag,
    culinary_equivalences: {
      cup_ml: profile.cup_ml,
      tablespoon_ml: profile.tablespoon_ml,
      teaspoon_ml: profile.teaspoon_ml,
      rice_cup_ml: profile.rice_cup_ml ?? null
    },
    specific_unit: null
  };
}
