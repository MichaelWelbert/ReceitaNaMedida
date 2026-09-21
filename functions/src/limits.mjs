export function resolveLimits(values, fallback) {
  return {
    perApp: positiveInt(values?.max_per_app) ?? fallback.perApp
  };
}

function positiveInt(value) {
  return Number.isInteger(value) && value > 0 ? value : null;
}
