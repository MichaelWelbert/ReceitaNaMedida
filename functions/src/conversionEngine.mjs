import { resolveMeasurementProfile } from "./measurementProfiles.mjs";
import { detectSourceProfile } from "./sourceProfileDetector.mjs";

const MASS_GRAMS = {
  mg: 0.001,
  g: 1,
  kg: 1000,
  oz: 28.349523125,
  lb: 453.59237
};

const UNIT_ALIASES = new Map([
  ["mg", "mg"], ["g", "g"], ["gram", "g"], ["grams", "g"], ["grama", "g"], ["gramas", "g"],
  ["kg", "kg"], ["kilogram", "kg"], ["kilograms", "kg"], ["quilo", "kg"], ["quilos", "kg"],
  ["oz", "oz"], ["ounce", "oz"], ["ounces", "oz"], ["onça", "oz"], ["onças", "oz"],
  ["lb", "lb"], ["lbs", "lb"], ["pound", "lb"], ["pounds", "lb"],
  ["ml", "mL"], ["milliliter", "mL"], ["milliliters", "mL"], ["mililitro", "mL"], ["mililitros", "mL"],
  ["l", "L"], ["liter", "L"], ["liters", "L"], ["litro", "L"], ["litros", "L"],
  ["cup", "cup"], ["cups", "cup"], ["xicara", "cup"], ["xícara", "cup"], ["xicaras", "cup"], ["xícaras", "cup"], ["taza", "cup"], ["tazas", "cup"],
  ["tbsp", "tbsp"], ["tablespoon", "tbsp"], ["tablespoons", "tbsp"], ["colher de sopa", "tbsp"], ["cucharada", "tbsp"],
  ["tsp", "tsp"], ["teaspoon", "tsp"], ["teaspoons", "tsp"], ["colher de chá", "tsp"], ["cucharadita", "tsp"],
  ["fl oz", "fl oz"], ["floz", "fl oz"], ["fluid ounce", "fl oz"], ["fluid ounces", "fl oz"],
  ["pint", "pint"], ["pints", "pint"], ["quart", "quart"], ["quarts", "quart"], ["gallon", "gallon"], ["gallons", "gallon"]
]);

export function applyDeterministicConversion(recipe, target) {
  const sourceMeasurement = detectSourceProfile(recipe);
  const sourceProfile = sourceMeasurement.profile_id
    ? resolveProfileIncludingLegacy(sourceMeasurement.profile_id)
    : null;
  const targetProfile = target.profile === "specific_unit" ? null : resolveMeasurementProfile(target.profile);

  const converted = {
    ...recipe,
    target,
    source_measurement: sourceMeasurement,
    groups: recipe.groups.map(group => ({
      ...group,
      items: group.items.map(item => convertItem(item, sourceProfile, targetProfile, target))
    }))
  };

  return convertTemperature(converted, target);
}

function convertItem(item, sourceProfile, targetProfile, target) {
  const sourceUnit = canonicalUnit(item.normalized_unit);
  const sourceQuantity = item.normalized_quantity;
  if (!sourceUnit || !Number.isFinite(sourceQuantity) || sourceQuantity < 0) {
    return clearModelConversion(item);
  }

  const source = toBase(sourceQuantity, sourceUnit, sourceProfile);
  const destinationUnit = target.specific_unit ? canonicalUnit(target.specific_unit) : preferredUnit(source?.dimension, targetProfile);
  if (!source || !destinationUnit) return clearModelConversion(item);

  const quantity = fromBase(source.value, source.dimension, destinationUnit, targetProfile);
  if (quantity == null) return clearModelConversion(item);

  return {
    ...item,
    converted_quantity: rounded(quantity),
    converted_unit: displayUnit(destinationUnit),
    approximate: Boolean(item.approximate)
  };
}

function clearModelConversion(item) {
  return {
    ...item,
    converted_quantity: null,
    converted_unit: null
  };
}

function toBase(quantity, unit, profile) {
  if (MASS_GRAMS[unit]) return { dimension: "mass", value: quantity * MASS_GRAMS[unit] };
  const milliliters = volumeMilliliters(unit, profile);
  return milliliters == null ? null : { dimension: "volume", value: quantity * milliliters };
}

function fromBase(value, dimension, unit, profile) {
  if (dimension === "mass") return MASS_GRAMS[unit] ? value / MASS_GRAMS[unit] : null;
  const milliliters = volumeMilliliters(unit, profile);
  return milliliters == null ? null : value / milliliters;
}

function preferredUnit(dimension, profile) {
  if (!profile) return null;
  if (dimension === "mass") return profile.id === "US_CUSTOMARY" ? "oz" : "g";
  return profile.id === "US_CUSTOMARY" ? "cup" : "mL";
}

function volumeMilliliters(unit, profile) {
  if (unit === "mL") return 1;
  if (unit === "L") return 1000;
  if (!profile) return null;
  if (unit === "cup") return profile.cup_ml;
  if (unit === "tbsp") return profile.tablespoon_ml;
  if (unit === "tsp") return profile.teaspoon_ml;
  if (unit === "fl oz") return profile.id === "IMPERIAL_LEGACY" ? 28.4130625 : 29.5735295625;
  if (unit === "pint") return profile.id === "IMPERIAL_LEGACY" ? 568.26125 : 473.176473;
  if (unit === "quart") return profile.id === "IMPERIAL_LEGACY" ? 1136.5225 : 946.352946;
  if (unit === "gallon") return profile.id === "IMPERIAL_LEGACY" ? 4546.09 : 3785.411784;
  return null;
}

function convertTemperature(recipe, target) {
  const source = recipe.metadata?.source_oven_temperature;
  const sourceUnit = recipe.metadata?.source_oven_temperature_unit;
  if (!Number.isFinite(source) || !["C", "F"].includes(sourceUnit)) return recipe;
  const valueC = sourceUnit === "F" ? (source - 32) * 5 / 9 : source;
  const value = target.temperature === "fahrenheit" ? valueC * 9 / 5 + 32 : valueC;
  return {
    ...recipe,
    metadata: {
      ...recipe.metadata,
      oven_temperature_c: Math.round(valueC),
      oven_temperature_value: rounded(value),
      oven_temperature_unit: target.temperature === "fahrenheit" ? "F" : "C"
    }
  };
}

function resolveProfileIncludingLegacy(id) {
  if (id === "IMPERIAL_LEGACY") {
    return { id, cup_ml: 284.131, tablespoon_ml: 17.7582, teaspoon_ml: 5.91939 };
  }
  return resolveMeasurementProfile(id);
}

function canonicalUnit(value) {
  if (typeof value !== "string") return null;
  return UNIT_ALIASES.get(value.trim().toLowerCase().replace(/\.$/, "")) ?? null;
}

function displayUnit(unit) {
  return unit === "mL" ? "mL" : unit;
}

function rounded(value) {
  return Math.round((value + Number.EPSILON) * 100) / 100;
}
